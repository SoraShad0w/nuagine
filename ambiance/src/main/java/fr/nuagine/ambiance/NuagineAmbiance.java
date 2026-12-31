package fr.nuagine.ambiance;

import static fr.nuagine.api.Textes.*;

import com.google.gson.*;
import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

/** Décor d'une île : l'Arbre-cœur débloque des ambiances, le chef en choisit une, vue par toute personne présente. Rien ne change dans le monde. */
public final class NuagineAmbiance extends JavaPlugin implements Listener {
    /** Ce qu'une île possède, tel qu'enregistré. */
    private static final class Etat { List<String> acquis = new ArrayList<>(); String choix; }
    private static final Fond FOND = new Fond("nuagine_ambiance:ambiance", "Ambiances", false);
    /** Coin de chaque carte (4 × 2 cases), comme dans fonds.py. */
    private static final int[][] CARTES = {{0, 0}, {5, 0}, {0, 3}, {5, 3}};

    private Api api; private Donnees donnees; private final Gson gson = new Gson(); private final Map<Integer, Etat> etats = new HashMap<>();
    /** Ambiance montrée en ce moment à chaque joueur : son heure et sa météo sont à rendre. */
    private final Map<UUID, Ambiance> vues = new HashMap<>(); private int temps;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> etats.put(Integer.parseInt(k), gson.fromJson(v, Etat.class)));
        getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "ambiance", new Bouton("Ambiances", Material.FIREFLY_BUSH, p -> List.of("Choisis le ciel et les", "effets de ton île.", CLIC + "ouvrir"), this::menu)); api.commandeIle(this, "ambiance", (p, a) -> menu(p));
        Bukkit.getScheduler().runTaskTimer(this, this::battre, 20, 4);
    }
    @Override public void onDisable() { for (UUID u : List.copyOf(vues.keySet())) { Player p = Bukkit.getPlayer(u); if (p != null) montrer(p, null); } }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { if (etats.remove(e.id()) != null) donnees.ecrire(donnees.ligne("" + e.id(), null)); }
    @EventHandler public void part(PlayerQuitEvent e) { montrer(e.getPlayer(), null); }

    // ---------- effets ----------
    private void battre() {
        temps++; boolean calcul = temps % 3 == 0, evenement = calcul && evenement();
        for (Player p : Bukkit.getOnlinePlayers()) { if (calcul) montrer(p, evenement ? null : voulue(p)); Ambiance a = vues.get(p.getUniqueId()); if (a != null) a.jouer(p); }
    }
    /** Vrai pendant un événement de NuagineEvenements. */
    private boolean evenement() { for (MetadataValue v : api.monde().getMetadata("nuagine_evenement_en_cours")) if (v.getOwningPlugin() != null && v.getOwningPlugin().isEnabled() && v.asBoolean()) return true; return false; }
    /** Ce que ce joueur doit voir là où il est, ou null. */
    private Ambiance voulue(Player p) {
        IleInfo i = api.ileEn(p.getLocation());
        if (i == null || !Reglage.AMBIANCE.actif(p)) return null; Etat t = etats.get(i.id()); return t == null || t.choix == null ? null : Ambiance.par(t.choix);
    }
    private void montrer(Player p, Ambiance a) {
        Ambiance avant = a == null ? vues.remove(p.getUniqueId()) : vues.put(p.getUniqueId(), a); if (avant == a) return;
        if (a == null) { p.resetPlayerTime(); p.resetPlayerWeather(); } else { p.setPlayerTime(a.heure, false); p.setPlayerWeather(WeatherType.CLEAR); }
    }

    // ---------- débloquer : appelé par l'Arbre-cœur ----------
    /** Les noms courts des ambiances : cerisier, lucioles, flocons, aube. */
    public static List<String> cles() { return Arrays.stream(Ambiance.values()).map(a -> a.cle).toList(); }
    public boolean debloquee(int ile, String cle) { Etat t = etats.get(ile); return t != null && t.acquis.contains(cle); }
    /** Débloque sans annonce, et sans changer l'ambiance choisie. Faux si elle l'était déjà ou si l'île n'existe plus : rappeler ne risque rien. */
    public boolean debloquer(int ile, String cle) {
        if (Ambiance.par(cle) == null) throw new IllegalArgumentException("Ambiance inconnue : " + cle); if (debloquee(ile, cle) || api.ileParId(ile) == null) return false;
        Etat t = copie(ile); t.acquis.add(cle); etats.put(ile, t); donnees.ecrire(ligne(ile, t)); return true;
    }
    private Ecriture ligne(int ile, Etat t) { return donnees.ligne("" + ile, gson.toJson(t)); }

    // ---------- choix ----------
    private boolean possede(IleInfo i, Ambiance a) { return debloquee(i.id(), a.cle); }
    private Ambiance choix(IleInfo i) { Etat t = etats.get(i.id()); return t == null || t.choix == null ? null : Ambiance.par(t.choix); }
    private Etat copie(int ile) { Etat t = etats.get(ile), n = new Etat(); if (t != null) { n.acquis.addAll(t.acquis); n.choix = t.choix; } return n; }
    /** Île dont ce joueur est le chef en ce moment, ou null avec un message. */
    private IleInfo sienne(Player p) { IleInfo i = api.ile(p.getUniqueId()); if (i != null && i.existe() && i.chef().equals(p.getUniqueId())) return i; Textes.non(p, "Seul le chef de l'île peut faire ça."); return null; }

    private void choisir(Player p, Ambiance a) {
        IleInfo i = sienne(p); if (i == null || !possede(i, a)) return; Etat t = copie(i.id()); t.choix = a.cle.equals(t.choix) ? null : a.cle;
        etats.put(i.id(), t); donnees.ecrire(ligne(i.id(), t));
    }

    // ---------- menu ----------
    private void menu(Player p) {
        UUID u = p.getUniqueId(); IleInfo i = api.ile(u); if (i == null) { api.menu(p, "creation"); return; } boolean chef = i.chef().equals(u); Ambiance choix = choix(i);
        Page m = api.page(p, FOND);
        for (Ambiance a : Ambiance.values()) {
            int[] k = CARTES[a.ordinal()]; boolean acquis = possede(i, a); var l = new ArrayList<>(List.of(a.detail)); Consumer<ClickType> clic = null;
            if (!acquis) l.addAll(List.of(GRIS + "Pas encore débloquée", "Offerte par l'Arbre-cœur", "à l'âge " + a.age + "."));
            else { l.add(a == choix ? OUI + "Active en ce moment" : GRIS + "Débloquée"); l.add(chef ? CLIC + (a == choix ? "éteindre" : "choisir") : GRIS + "Seul le chef peut choisir."); if (chef) clic = c -> { choisir(p, a); menu(p); }; }
            String[] t = l.toArray(String[]::new); int c = k[0], r = k[1];
            if (m.illustre()) m.bouton(c, r, 4, 1, a.icone, clic, a.nom, t).bouton(c + 1, r + 1, 3, 1, a.icone, clic, a.nom, t); else m.image(c + 1, r, a.icone, 1, clic, a.nom, t);
            if (acquis) m.icone(c, r + 1, a == choix ? "on" : "off", a == choix ? Material.LIME_DYE : Material.GRAY_DYE, clic, a.nom, t);
            else m.image(c, r + 1, Material.CHERRY_SAPLING, a.age, null, a.nom, t);
        }
        boolean o = Reglage.AMBIANCE.actif(p); Consumer<ClickType> v = c -> { Reglage.AMBIANCE.mettre(p, !Reglage.AMBIANCE.actif(p)); menu(p); }; String[] t = {"Pour toi seulement,", "sur toutes les îles.", o ? OUI + "Activé" : NON + "Désactivé", CLIC + "changer"};
        m.bouton(0, 2, 8, 1, Material.ENDER_EYE, v, "Voir les ambiances", t).icone(8, 2, o ? "on" : "off", o ? Material.LIME_DYE : Material.GRAY_DYE, v, "Voir les ambiances", t);
        m.bas(() -> api.menu(p, "gestion")).ouvrir();
    }
}
