package fr.nuagine.arbre;

import com.google.gson.Gson;
import fr.nuagine.api.*;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.io.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * L'Arbre-cœur : un cerisier magique par île, ses quatre branches (les améliorations) et l'esprit qui l'habite.
 * La base fait foi ; ce qu'on voit est posé quand un joueur approche ({@link Vue}). Aucun bloc n'est jamais changé.
 */
public final class NuagineArbre extends JavaPlugin implements Listener {
    /** Cadeau reçu en arrivant à l'âge 1, 2... et clé de l'ambiance offerte, s'il y en a une. */
    static final String[] CADEAUX = {null, "ambiance Pluie de cerisier", "ses quatre branches", "ambiance Nuit des lucioles", "ambiance Premiers flocons", "ambiance Aube éternelle", "les lueurs magiques"};
    private static final String[] AMBIANCES = {null, "cerisier", null, "lucioles", "flocons", "aube", null};
    private static final double POSER = 128 * 128, RETIRER = 144 * 144, PRES = 24 * 24;
    private static final NamespacedKey BULLES = new NamespacedKey("nuagine", "reglage_esprit"), PASSAGE = new NamespacedKey("nuagine_arbre", "passage");

    Api api; Modeles modeles; Voisins voisins; Placement placement; Offrandes offrandes; private MenuArbre menu; Donnees donnees; private final Gson gson = new Gson();
    private final Map<Integer, Arbre> arbres = new HashMap<>(); private final Map<Integer, Vue> vues = new HashMap<>(); private final Map<UUID, Integer> clics = new HashMap<>(); private int temps;

    @Override public void onEnable() {
        api = Api.get(); try { modeles = new Modeles(getResource("arbre.json")); } catch (IOException e) { throw new UncheckedIOException(e); }
        donnees = api.donnees(this); donnees.tout().forEach((k, v) -> { if (k.chars().allMatch(Character::isDigit)) arbres.put(Integer.parseInt(k), gson.fromJson(v, Arbre.class)); });
        saveDefaultConfig(); offrandes = new Offrandes(this, donnees.tout()); voisins = new Voisins(this); placement = new Placement(this); menu = new MenuArbre(this); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "arbre", new Bouton("Arbre-cœur", Material.CHERRY_SAPLING, p -> List.of("Le cerisier magique de ton île,", "et l'esprit qui l'habite.", Textes.CLIC + "ouvrir"), menu::ouvrir)); api.commandeIle(this, "arbre", (p, a) -> menu.ouvrir(p));
        Bukkit.getScheduler().runTaskTimer(this, this::ronde, 20, 10); Bukkit.getScheduler().runTaskTimer(this, () -> { temps += 2; for (Vue v : vues.values()) if (v.regarde) v.animer(temps); }, 20, 2);
    }
    @Override public void onDisable() { if (placement != null) placement.toutFinir(); vues.values().forEach(Vue::retirer); vues.clear(); }
    /** Tous les plugins sont là : rattrape ce qui a changé sans l'arbre, sans fête. */
    @EventHandler public void demarrage(ServerLoadEvent e) { for (int id : List.copyOf(arbres.keySet())) { IleInfo i = api.ileParId(id); if (i != null) { verifier(i, false); cadeaux(i); } } offrandes.nettoyer(); }
    @EventHandler public void recharger(RechargerEvent e) { reloadConfig(); }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { Vue v = vues.remove(e.id()); if (v != null) v.retirer(); offrandes.oublier(e.id()); if (arbres.remove(e.id()) != null) donnees.ecrire(donnees.ligne("" + e.id(), null)); }

    // ---------- règles ----------
    Arbre arbre(int ile) { return arbres.get(ile); }
    Vue vue(int ile) { return vues.get(ile); }
    List<String> phrases(String genre) { return getConfig().getStringList("phrases." + genre); }
    static int hasard(int n) { return ThreadLocalRandom.current().nextInt(n); }
    static boolean bulles(Player p) { return p.getPersistentDataContainer().getOrDefault(BULLES, PersistentDataType.BYTE, (byte) 1) != 0; }
    static void bulles(Player p, boolean v) { var d = p.getPersistentDataContainer(); if (v) d.remove(BULLES); else d.set(BULLES, PersistentDataType.BYTE, (byte) 0); }
    /** Âge que donnent les branches : l'arbre a au moins l'âge de ses branches. */
    int ageDes(int[] niveaux) { int n = Arrays.stream(niveaux).sum(), age = 1; for (int x : getConfig().getIntegerList("ages-par-branches")) if (n >= x && age < 6) age++; else break; return age; }
    /** Améliorations à acheter pour l'âge suivant ; 0 si elles ne suffisent plus. */
    int manque(int age, int total) { var l = getConfig().getIntegerList("ages-par-branches"); return age - 1 < Math.min(5, l.size()) ? Math.max(0, l.get(age - 1) - total) : 0; }
    /** Millisecondes avant de pouvoir déplacer l'arbre. */
    long attente(int ile) { Arbre a = arbres.get(ile); return a == null ? 0 : Math.max(0, a.deplace + getConfig().getLong("deplacer-minutes") * 60_000 - System.currentTimeMillis()); }
    /** Île dont ce joueur est le chef en ce moment, ou null avec un message. */
    IleInfo sienne(Player p) { IleInfo i = api.ile(p.getUniqueId()); if (i != null && i.existe() && i.chef().equals(p.getUniqueId())) return i; Textes.non(p, "Seul le chef de l'île peut faire ça."); return null; }
    private void sauver(int ile) { donnees.ecrire(donnees.ligne("" + ile, gson.toJson(arbres.get(ile)))); }
    private void montrer(int ile, float depart) { Vue v = vues.remove(ile); if (v != null) v.retirer(); Arbre a = arbres.get(ile); if (!charge(a)) return; vues.put(ile, v = new Vue(this, ile, a)); v.poser(depart); }
    private boolean charge(Arbre a) { World w = api.monde(); return w.isChunkLoaded(a.x >> 4, a.z >> 4) && w.getChunkAt(a.x >> 4, a.z >> 4).isEntitiesLoaded(); }

    // ---------- planter, déplacer, régler ----------
    /** Appelé par {@link Placement}, qui a vérifié le chef et l'endroit. */
    void planter(Player p, IleInfo i, Block sol) {
        Arbre a = arbres.get(i.id()); boolean neuf = a == null; if (!neuf && attente(i.id()) > 0) return; if (neuf) { a = new Arbre(); a.niveaux = voisins.niveaux(i.id(), a.niveaux); a.age = ageDes(a.niveaux); a.equipe = actifs(i); }
        a.x = sol.getX(); a.y = sol.getY() + 1; a.z = sol.getZ(); var d = p.getLocation().subtract(Vue.pied(this, a)); a.cote = (float) Math.toDegrees(Math.atan2(-d.getX(), d.getZ())); if (!neuf) a.deplace = System.currentTimeMillis();
        arbres.put(i.id(), a); sauver(i.id()); montrer(i.id(), .05f); Vue v = vues.get(i.id()); p.playSound(p, Sound.BLOCK_CHERRY_SAPLING_PLACE, 1, 1); if (!neuf) { Textes.ok(p, "Ton arbre a déménagé."); return; }
        getLogger().info("Arbre planté : île " + i.id() + ", âge " + a.age); i.annoncer("<#ff9fc0>L'Arbre-cœur</#ff9fc0> est planté ! Un petit esprit s'y installe."); cadeaux(i); if (v != null) Bukkit.getScheduler().runTaskLater(this, () -> { if (vues.get(i.id()) == v) { v.joie(); v.dire("rencontre"); } }, 70);
    }
    void tailler(Player p, boolean plus) {
        IleInfo i = sienne(p); Arbre a = i == null ? null : arbres.get(i.id()); if (a == null) return; Vue v = vues.get(i.id()); if (v != null && v.fete) return; int avant = a.affiche(), n = avant + (plus ? 1 : -1); if (n < 1) n = a.age; if (n > a.age) n = 1;
        a.taille = n == a.age ? 0 : n; sauver(i.id()); if (n != avant && v != null) montrer(i.id(), Math.clamp((float) modeles.hauteur(avant) / modeles.hauteur(n), .3f, 2));
    }
    void nommer(Player p, String nom) { IleInfo i = sienne(p); Arbre a = i == null ? null : arbres.get(i.id()); if (a == null || !MenuArbre.NOMS.contains(nom) || nom.equals(a.prenom)) return; a.prenom = nom; sauver(i.id()); i.annoncer("L'esprit de l'arbre s'appelle maintenant <#ff9fc0>%s</#ff9fc0>.", nom); Vue v = vues.get(i.id()); if (v != null) v.joie(); }

    // ---------- grandir ----------
    @EventHandler public void achat(AmeliorationEvent e) { IleInfo i = api.ileParId(e.ile()); if (i != null) verifier(i, true); }
    /** Met l'arbre d'accord avec les améliorations achetées. Rappeler ne change rien de plus. */
    private void verifier(IleInfo i, boolean fete) {
        Arbre a = arbres.get(i.id()); if (a == null) return; int[] avant = a.niveaux, n = voisins.niveaux(i.id(), avant); int age = Math.max(a.age, ageDes(n)), vieux = a.age, affiche = a.affiche(); if (age == vieux && Arrays.equals(n, avant)) return;
        a.niveaux = n; a.age = age; if (age != vieux) a.equipe = actifs(i); sauver(i.id()); Vue v = vues.get(i.id()); if (!fete) { if (v != null) montrer(i.id(), 1); return; }
        if (age == vieux) { if (v != null && v.entiere() && !v.fete) v.pousser(); return; }
        monter(i, a, affiche);
    }
    /** Le cadeau tout de suite ; l'annonce au bon moment de l'animation, même si tout le monde est parti entre-temps. */
    private void monter(IleInfo i, Arbre a, int affiche) {
        Vue v = vues.get(i.id()); int age = a.age; getLogger().info("Arbre de l'île " + i.id() + " : âge " + age); cadeaux(i); boolean anime = v != null && v.entiere() && !v.fete, attendre = anime || v != null && v.fete; if (anime) v.grandir(affiche);
        if (attendre) Bukkit.getScheduler().runTaskLater(this, () -> feter(i, age), Vue.APOGEE); else feter(i, age);
    }
    /** Trois envies comblées et enregistrées : un membre lance la croissance. */
    void nourri(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); Arbre a = i == null ? null : arbres.get(i.id()); if (a == null || a.age >= 7 || offrandes.comblees(i.id(), a) < Offrandes.IL_EN_FAUT) return; Vue v = vues.get(i.id());
        if (offrandes.attend(i.id())) { Textes.non(p, "%s goûte encore. Réessaie dans quelques secondes.", a.prenom); return; } if (v != null && v.fete) return;
        int affiche = a.affiche(); a.age++; a.tour++; a.equipe = actifs(i); sauver(i.id()); offrandes.oublier(i.id()); monter(i, a, affiche);
    }
    /** Membres venus ces sept derniers jours, de 1 à 4. */
    private static int actifs(IleInfo i) { long l = System.currentTimeMillis() - 7 * 86_400_000L; return Math.clamp(i.joueurs().stream().map(Bukkit::getOfflinePlayer).filter(j -> j.isOnline() || j.getLastSeen() > l).count(), 1, 4); }
    private void feter(IleInfo i, int age) {
        if (!i.existe()) return; String c = CADEAUX[age - 1], nom = Arbre.nom(age); i.annoncer("Ton arbre a grandi : <#ff9fc0>%s</#ff9fc0>, âge %s !", nom, age); if (c != null) i.annoncer("Son cadeau : <#ffd9a8>%s</#ffd9a8>.", c);
        var t = Title.title(Textes.mm("<#ff9fc0>" + nom), Textes.mm("<#ffe9dc>Âge " + age + (c == null ? "" : " · " + c)), Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(3000), Duration.ofMillis(700)));
        for (UUID u : i.joueurs()) { Player j = Bukkit.getPlayer(u); if (j != null) j.showTitle(t); } if (age == 7) for (Player j : Bukkit.getOnlinePlayers()) if (!i.estMembre(j.getUniqueId())) Textes.ok(j, "L'<#ff9fc0>Arbre-cœur</#ff9fc0> de l'île de %s a fini de grandir !", i.nomChef());
    }
    /** Offre les ambiances de tous les âges atteints ; celles déjà reçues ne changent pas. */
    private void cadeaux(IleInfo i) { Arbre a = arbres.get(i.id()); if (voisins.ambiances()) for (int k = 0; k < a.age; k++) if (AMBIANCES[k] != null) voisins.debloquer(i.id(), AMBIANCES[k]); }

    // ---------- ce qu'on voit ----------
    /** Deux fois par seconde : pose les arbres proches d'un joueur, retire les autres, et fait vivre les esprits. */
    private void ronde() {
        var joueurs = api.monde().getPlayers();
        arbres.forEach((id, a) -> {
            Vue v = vues.get(id); double min = Double.MAX_VALUE; Player proche = null;
            for (Player p : joueurs) { var l = p.getLocation(); double x = l.getX() - a.x, y = l.getY() - a.y, z = l.getZ() - a.z, d = x * x + y * y + z * z; if (d < min) { min = d; proche = p; } }
            if (min > (v == null ? POSER : RETIRER) || !charge(a)) { if (v != null) { v.retirer(); vues.remove(id); } return; }
            if (v == null || !v.entiere() && !v.fete) { montrer(id, 1); v = vues.get(id); } else if (!v.fete && v.depasse()) { montrer(id, v.depart()); v = vues.get(id); v.joie(); } v.regarde = min < PRES; if (v.regarde) vivre(id, v, proche, joueurs);
        });
    }
    private void vivre(int id, Vue v, Player proche, List<Player> joueurs) {
        v.regarder(v.distance(proche.getLocation()) < 12 * 12 ? proche : null); if (v.fete) return; int t = Bukkit.getCurrentTick(); IleInfo i = api.ileParId(id); if (i == null) return;
        for (Player p : joueurs) {
            if (v.distance(p.getLocation()) > 8 * 8 || p.getGameMode() == GameMode.SPECTATOR) continue; UUID u = p.getUniqueId();
            if (i.estMembre(u)) { long l = System.currentTimeMillis(), avant = p.getPersistentDataContainer().getOrDefault(PASSAGE, PersistentDataType.LONG, l); if (l == avant || l - avant > 600_000) p.getPersistentDataContainer().set(PASSAGE, PersistentDataType.LONG, l); if (l - avant > 86_400_000) { v.joie(); v.dire("retour"); return; } }
            else if (t - v.accueils.getOrDefault(u, t - 12_000) >= 12_000 && t - v.parole > 200) { v.accueils.put(u, t); v.joie(); v.dire("visiteur"); return; }
        }
        if (t - v.parole > getConfig().getInt("bulle-minutes") * 1200 && v.distance(proche.getLocation()) < 12 * 12) { String s = hasard(2) == 0 ? offrandes.idee(id, v.a) : null; if (s == null) v.dire("repos"); else v.dire("envie", s); }
    }

    // ---------- clic sur l'esprit ----------
    @EventHandler(priority = EventPriority.LOWEST) public void clic(PlayerInteractEntityEvent e) { clic(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void coup(PrePlayerAttackEntityEvent e) { clic(e.getPlayer(), e.getAttacked(), e); }
    @EventHandler public void part(PlayerQuitEvent e) { clics.remove(e.getPlayer().getUniqueId()); }
    private void clic(Player p, Entity e, Cancellable x) {
        if (!(e instanceof Interaction)) return; for (var q : vues.entrySet()) {
            Vue v = q.getValue(); if (!v.est(e)) continue; x.setCancelled(true); int t = Bukkit.getCurrentTick(); Integer d = clics.put(p.getUniqueId(), t); if (d != null && t - d < 5) return;
            IleInfo i = api.ileParId(q.getKey()); if (i == null) return; if (i.estMembre(p.getUniqueId())) { menu.ouvrir(p); return; } Textes.ok(p, "<#ff9fc0>%s</#ff9fc0>, l'esprit de l'arbre de %s. %s, âge %s.", v.a.prenom, i.nomChef(), v.a.nom(), v.a.age); v.joie(); return;
        }
    }
}
