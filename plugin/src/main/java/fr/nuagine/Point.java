package fr.nuagine;

import java.util.*;
import java.util.function.Supplier;
import java.util.logging.Level;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Point de sauvegarde : mondes, joueurs et base enregistrés ensemble, dans cet ordre.
 * Ce qui entre dans la base en échange d'un objet attend ici que le monde et les joueurs soient vraiment écrits.
 * Ce qui sort de la base (achat, reprise) n'attend pas de point : c'est effacé, confirmé, puis l'objet est donné (voir Iles.ensemble).
 */
final class Point implements Listener {
    static final int DELAI = 160;             // ticks entre la première demande et le début du point
    static final int DEPART = 20;              // après le départ d'un joueur : le jeu vient d'enregistrer son sac, le reste doit suivre vite
    static final int PAR_TICK = 5;            // joueurs enregistrés par tick
    static final long ECART = 10_000;         // au plus un point immédiat pendant cette durée (ms), pour tout le serveur

    /** Une ligne en attente (ou null), et ce qu'il faut faire quand elle est écrite (ou null). */
    static final class Entree { final String[] ligne; final Runnable confirme; private Entree(String[] l, Runnable c) { ligne = l; confirme = c; } }
    private static final class Lot { final Map<UUID, Long> credits = new HashMap<>(); final List<Entree> entrees = new ArrayList<>(); boolean vide() { return credits.isEmpty() && entrees.isEmpty(); } }
    private record Branche(Plugin de, Supplier<Runnable> figer) {}

    private final Nuagine pl; final Disque disque; private final List<Branche> branches = new ArrayList<>();
    /** courant reçoit les opérations ; ferme est celui que le point en cours enregistre (gardé pour le suivant en cas d'échec). */
    private Lot courant = new Lot(), ferme;
    private List<Runnable> figes = List.of();
    private boolean prevu, enCours, encore, presse, ecrit; private int pour; private org.bukkit.scheduler.BukkitTask tache; private int tour; private long immediat = -ECART;

    Point(Nuagine pl) { this.pl = pl; disque = new Disque(pl); }

    // ---------- ce qui attend ----------
    void crediter(UUID u, long n) { courant.credits.merge(u, n, Long::sum); demander(); }
    /** Oublie les pétales en attente de ce joueur. */
    void oublier(UUID u) { courant.credits.remove(u); if (ferme != null && !ecrit) ferme.credits.remove(u); }
    Entree ensuite(String[] ligne, Runnable confirme) { var e = new Entree(ligne, confirme); courant.entrees.add(e); demander(); return e; }
    /** Lignes écrites à la fin du prochain point complet. */
    void ensuite(List<String[]> lignes) { for (String[] l : lignes) ensuite(l, null); }
    /** Retire une ligne qui n'est pas encore écrite. Faux si elle l'est, ou si elle est en train de l'être. */
    boolean retirer(Entree e) { return courant.entrees.remove(e) || ferme != null && !ecrit && ferme.entrees.remove(e); }
    void brancher(Plugin de, Supplier<Runnable> figer) { branches.removeIf(b -> b.de == de); branches.add(new Branche(de, figer)); }

    // ---------- déroulement ----------
    /** Un point aura lieu bientôt. Autant de demandes qu'on veut : un seul point les regroupe. */
    void demander() { demander(DELAI); }
    private void demander(int delai) {
        if (enCours) { encore = true; presse |= delai < DELAI; return; } if (!pl.isEnabled()) return;
        int quand = Bukkit.getCurrentTick() + delai; if (prevu) { if (pour <= quand) return; tache.cancel(); }
        prevu = true; pour = quand; tache = Bukkit.getScheduler().runTaskLater(pl, () -> { prevu = false; if (!enCours) commencer(); }, delai);
    }
    private void commencer() {
        int t = ++tour; enCours = true; encore = false; fermer(); var reste = new ArrayDeque<UUID>(); for (Player p : Bukkit.getOnlinePlayers()) reste.add(p.getUniqueId());
        new BukkitRunnable() { @Override public void run() {
            if (t != tour) { cancel(); return; }
            for (int n = 0; n < PAR_TICK && !reste.isEmpty(); n++) { Player p = Bukkit.getPlayer(reste.poll()); if (p != null) p.saveData(); }
            if (!reste.isEmpty()) return; cancel();
            essayer(pl.actions::ecrire); disque.enregistrer(mondes(), ok -> { if (t != tour) return; if (ok) ecrire(); else { pl.getLogger().severe("Le disque ne suit pas : les ventes en cours seront enregistrées au prochain point."); finir(false); } });
        }}.runTaskTimer(pl, 0, 1);
    }
    /** Un monde sans sauvegarde automatique (donjons) n'est pas à garder. */
    private static List<World> mondes() { return Bukkit.getWorlds().stream().filter(World::isAutoSave).toList(); }
    /** Fige ce qui est en attente : la suite va dans un nouveau lot. */
    private void fermer() {
        if (ferme == null) ferme = courant; else { courant.credits.forEach((u, n) -> ferme.credits.merge(u, n, Long::sum)); ferme.entrees.addAll(courant.entrees); } courant = new Lot();
        figes = new ArrayList<>(); for (Branche b : List.copyOf(branches)) if (b.de.isEnabled()) essayer(() -> { Runnable r = b.figer.get(); if (r != null) figes.add(r); });
    }
    private List<String[]> lignes() { pl.eco.valider(ferme.credits); ecrit = true; var l = pl.eco.lignes(ferme.credits.keySet()); for (Entree e : ferme.entrees) if (e.ligne != null) l.add(e.ligne); return l; }
    private void ecrire() { figes(); pl.iles.ensemble(lignes(), ok -> { if (!ok) pl.eco.annuler(ferme.credits); finir(ok); }); }
    /** Fichiers des autres plugins : le monde est enregistré, ils n'ont pas à attendre la base. */
    private void figes() { var f = figes; figes = List.of(); f.forEach(this::essayer); }
    private void finir(boolean ok) {
        ecrit = false; enCours = false; figes = List.of();
        if (ok) { Lot l = ferme; ferme = null; for (Entree e : l.entrees) if (e.confirme != null) essayer(e.confirme); }
        boolean vite = ok && presse; presse = false; if (!ok || encore || !courant.vide()) demander(vite ? DEPART : DELAI);
    }
    private void essayer(Runnable r) { try { r.run(); } catch (RuntimeException e) { pl.getLogger().log(Level.SEVERE, "Erreur pendant un point de sauvegarde", e); } }

    /** Tout enregistrer maintenant, en bloquant le jeu un court instant. Faux si c'est trop tôt après le précédent, ou si l'écriture a échoué. */
    boolean immediat() { long m = System.nanoTime() / 1_000_000; if (m - immediat < ECART && immediat >= 0) return false; immediat = m; return complet(); }
    private boolean complet() {
        pl.iles.attendre();                   // laisse finir une écriture de lot déjà partie
        tour++; enCours = true; encore = false; fermer(); for (Player p : Bukkit.getOnlinePlayers()) p.saveData(); pl.actions.ecrire();
        boolean ok = disque.maintenant(mondes()); if (ok) { figes(); ok = pl.iles.maintenant(lignes()); if (!ok) pl.eco.annuler(ferme.credits); }
        finir(ok); return ok;
    }
    /** À l'arrêt du serveur, avant de fermer la base. */
    void arreter() { if (!complet()) pl.getLogger().severe("Dernière sauvegarde incomplète : les ventes des dernières secondes ne sont pas enregistrées."); pl.iles.attendre(); }

    /** Un joueur qui part est enregistré par le jeu, mais pas les coffres qu'il vient de toucher. */
    @EventHandler(priority = EventPriority.MONITOR) public void depart(PlayerQuitEvent e) { demander(DEPART); }
}
