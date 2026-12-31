package fr.nuagine.ameliorations;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.plugin.java.JavaPlugin;

/** Améliorations d'île : zone, équipe, générateur de minerais, cultures. */
public final class NuagineAmeliorations extends JavaPlugin implements Listener {
    enum Type {
        ZONE("Zone", "Zone de l'île", Material.GRASS_BLOCK), EQUIPE("Équipe", "Taille de l'équipe", Material.PLAYER_HEAD), GENERATEUR("Minerais", "Générateur de minerais", Material.DIAMOND_ORE), CULTURES("Cultures", "Cultures rapides", Material.WHEAT);
        final String nom, titre; final Material icone; Type(String n, String t, Material i) { nom = n; titre = t; icone = i; }
        String cle() { return name().toLowerCase(Locale.ROOT); }
    }
    record Palier(int valeur, long prix, int niveau) {}

    Api api; private Donnees donnees; private final Gson gson = new Gson(); private final Map<Integer, Map<String, Integer>> niveaux = new HashMap<>();
    final Map<Type, List<Palier>> paliers = new EnumMap<>(Type.class); final List<Map<Material, Double>> generateur = new ArrayList<>();

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> niveaux.put(Integer.parseInt(k), gson.fromJson(v, new TypeToken<HashMap<String, Integer>>() {}.getType())));
        saveDefaultConfig(); charger(); var menu = new MenuAmeliorations(this); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "ameliorer", new Bouton("Améliorer", Material.LIME_DYE, p -> List.of("Agrandis ta zone, ton équipe,", "ton générateur et tes cultures.", Textes.CLIC + "ouvrir"), menu::ouvrir));
        api.commandeIle(this, "ameliorer", (p, a) -> menu.ouvrir(p));
        api.fournir(this, "AMELIORATION", u -> { IleInfo i = api.ile(u); return i == null ? 0 : niveaux.getOrDefault(i.id(), Map.of()).values().stream().mapToInt(Integer::intValue).sum(); });
    }
    @EventHandler public void recharger(RechargerEvent e) { reloadConfig(); charger(); }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { if (niveaux.remove(e.id()) != null) donnees.ecrire(donnees.ligne("" + e.id(), null)); }

    private void charger() {
        var y = getConfig(); paliers.clear(); generateur.clear();
        for (Type t : Type.values()) {
            var l = new ArrayList<Palier>(); paliers.put(t, l);
            for (String s : y.getStringList("ameliorations." + t.cle())) try { String[] m = s.trim().split("\\s+"); l.add(new Palier(Integer.parseInt(m[0]), Math.max(0, Long.parseLong(m[1])), Integer.parseInt(m[2]))); } catch (RuntimeException e) { getLogger().warning("config.yml, amélioration ignorée : " + s); }
        }
        for (String s : y.getStringList("generateur")) {
            var g = new LinkedHashMap<Material, Double>(); String[] m = s.trim().split("\\s+"); double t = 0;
            for (int k = 0; k + 1 < m.length; k += 2) try { Material x = Material.matchMaterial(m[k]); double v = Double.parseDouble(m[k + 1]); if (x == null || !x.isBlock() || !(v >= 0) || (t += v) > 100) throw new IllegalArgumentException(); g.put(x, v); } catch (RuntimeException e) { getLogger().warning("config.yml, minerai ignoré : " + m[k]); }
            generateur.add(g);
        }
        if (generateur.isEmpty()) generateur.add(Map.of());
        for (int id : niveaux.keySet()) { IleInfo i = api.ileParId(id); if (i != null) appliquer(i); }      // reprend aussi un achat interrompu ou un réglage changé
    }

    int niveau(IleInfo i, Type t) { return niveaux.getOrDefault(i.id(), Map.of()).getOrDefault(t.cle(), 0); }
    /** Valeur du palier acheté, ou « depart » si rien n'est acheté. */
    int valeur(IleInfo i, Type t, int depart) { int n = Math.min(niveau(i, t), paliers.get(t).size()); return n == 0 ? depart : paliers.get(t).get(n - 1).valeur; }
    Map<Material, Double> minerais(int ligne) { return generateur.get(Math.clamp(ligne, 0, generateur.size() - 1)); }
    private void appliquer(IleInfo i) { i.agrandir(valeur(i, Type.ZONE, 0)); i.membresMax(valeur(i, Type.EQUIPE, 0)); }

    void acheter(Player p, Type t) {
        UUID u = p.getUniqueId(); IleInfo i = api.ile(u); if (i == null) return; if (!i.chef().equals(u)) { Textes.non(p, "Seul le chef de l'île peut faire ça."); return; }
        var l = paliers.get(t); int n = niveau(i, t); if (n >= l.size()) { Textes.non(p, "Cette amélioration est déjà au maximum."); return; } Palier x = l.get(n);
        if (i.niveau() < x.niveau) { Textes.non(p, "Ton île doit être au niveau %s (elle est au niveau %s).", x.niveau, i.niveau()); return; }
        var m = new HashMap<>(niveaux.getOrDefault(i.id(), Map.of())); m.put(t.cle(), n + 1);
        if (!api.depenser(u, x.prix, donnees.ligne("" + i.id(), gson.toJson(m)))) { long manque = x.prix - api.solde(u); if (manque > 0) Textes.non(p, "Il te manque %s.", Textes.petales(manque)); else Textes.non(p, "Tes ventes s'enregistrent, réessaie dans quelques secondes."); return; }
        niveaux.put(i.id(), m); appliquer(i); getLogger().info(p.getName() + " : " + t.nom + " " + (n + 1) + " pour " + x.prix);
        i.annoncer("Amélioration <#ff9fc0>%s</#ff9fc0> au niveau %s !", t.nom, n + 1); p.playSound(p, Sound.BLOCK_BEACON_POWER_SELECT, .6f, 1.4f);
        for (UUID v : i.joueurs()) { Player j = Bukkit.getPlayer(v); if (j != null) api.action(j, "AMELIORATION", 1); }
    }

    // ---------- effets ----------
    /** Eau + lave : une partie de la pierre devient du minerai. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void generer(BlockFormEvent e) {
        Block b = e.getBlock(); Material t = e.getNewState().getType(); if (b.getWorld() != api.monde() || t != Material.COBBLESTONE && t != Material.STONE || e instanceof EntityBlockFormEvent) return;
        IleInfo i = api.ileEn(b.getLocation()); if (i == null) return; double r = Math.random() * 100;
        for (var x : minerais(valeur(i, Type.GENERATEUR, 0)).entrySet()) if ((r -= x.getValue()) < 0) { e.getNewState().setType(x.getKey()); return; }
    }
    @EventHandler(ignoreCancelled = true) public void grandir(BlockGrowEvent e) {
        if (e.getBlock().getWorld() != api.monde() || !(e.getNewState().getBlockData() instanceof Ageable a) || a.getAge() == 0 || a.getAge() >= a.getMaximumAge()) return; IleInfo i = api.ileEn(e.getBlock().getLocation());
        if (i != null && Math.random() * 100 < valeur(i, Type.CULTURES, 0)) { a.setAge(a.getAge() + 1); e.getNewState().setBlockData(a); }
    }
}
