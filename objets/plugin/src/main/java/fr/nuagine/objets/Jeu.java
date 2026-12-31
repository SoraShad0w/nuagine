package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import com.google.gson.Gson;
import fr.nuagine.api.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

/**
 * Matières, fabrications et données.
 * Règle : une dépense est retirée de l'inventaire et enregistrée tout de suite ; un gain est donné seulement une fois son effacement confirmé sur le disque.
 * Au pire d'une coupure, un objet manque et le journal le dit ; jamais un objet en double.
 */
final class Jeu implements Listener, TabExecutor {
    record Recette(String quoi, long prix, int minutes, Map<String, Integer> ilFaut) {}
    final NuagineObjets pl; Api api; private Donnees donnees; FileConfiguration cfg; private final Gson gson = new Gson();
    final Objets objets = new Objets(this); Forge forge; private MenuObjets menu;
    private final Map<UUID, Joueur> joueurs = new HashMap<>(); private final Set<UUID> sales = new HashSet<>();
    Jeu(NuagineObjets pl) { this.pl = pl; }

    void demarrer() {
        api = Api.get(); donnees = api.donnees(pl); charger(); forge = new Forge(this); menu = new MenuObjets(this);
        donnees.tout().forEach((k, v) -> { if (k.startsWith("j:")) joueurs.put(UUID.fromString(k.substring(2)), gson.fromJson(v, Joueur.class)); else if (k.startsWith("i:")) forge.lire(Integer.parseInt(k.substring(2)), v); });
        var pm = pl.getServer().getPluginManager(); for (Listener l : new Listener[]{this, objets, forge, new Pioche(this)}) pm.registerEvents(l, pl);
        api.brancher(pl, "objets", new Bouton("Objets magiques", Material.AMETHYST_CLUSTER, p -> List.of("La Forge de l'aube et ses outils", CLIC + "ouvrir"), menu::ouvrir));
        forge.demarrer(); pl.getServer().getScheduler().runTaskTimer(pl, this::sauver, 600, 600);
    }
    void arreter() { if (donnees == null) return; sauver(); forge.arreter(); }
    private void charger() { pl.reloadConfig(); cfg = pl.getConfig(); }
    @EventHandler public void recharger(RechargerEvent e) { charger(); forge.refaire(); }
    String forge() { return cfg.getString("apparence.forge", "spectacle").equals("sobre") ? "sobre" : "spectacle"; }

    // ---------- données ----------
    Joueur de(UUID u) { return joueurs.computeIfAbsent(u, k -> new Joueur()); }
    private Ecriture ligne(UUID u) { sales.remove(u); return donnees.ligne("j:" + u, gson.toJson(de(u))); }
    Ecriture ligneIle(int id, Object site) { return donnees.ligne("i:" + id, site == null ? null : gson.toJson(site)); }
    <T> T lire(String json, Class<T> t) { return gson.fromJson(json, t); }
    void ecrire(Ecriture... l) { donnees.ecrire(l); }
    void confirmer(Consumer<Boolean> apres, Ecriture... l) { Pont.ecrire(donnees, apres, l); }
    private void sauver() { ecrire(List.copyOf(sales).stream().map(this::ligne).toArray(Ecriture[]::new)); }
    void noter(String s, Object... a) { pl.getLogger().info(String.format(s, a)); }
    void muet(Player p) { var j = de(p.getUniqueId()); j.muet = !j.muet; sales.add(p.getUniqueId()); }

    // ---------- donner sans risque de double ----------
    /** L'objet est « dû » tant que le disque n'a pas confirmé qu'il ne l'est plus. */
    void livrer(UUID u) {
        Player p = Bukkit.getPlayer(u); var j = de(u); if (j.du.isEmpty()) return; sales.add(u); if (p == null || p.isDead() || !permis(p) || j.occupe) return;
        var l = j.du; j.du = new HashMap<>(); j.occupe = true;
        confirmer(ok -> {
            j.occupe = false; Player q = Bukkit.getPlayer(u);
            if (!ok || q == null || q.isDead()) { l.forEach((k, n) -> j.du.merge(k, n, Integer::sum)); if (ok) ecrire(ligne(u)); return; }
            l.forEach((k, n) -> { for (int r = n; r > 0; ) { ItemStack o = objets.creer(k, 1); int t = Math.min(r, o.getMaxStackSize()); r -= t; o.setAmount(t); noter("Donné à %s : %d %s%s", q.getName(), t, k, k.equals("pioche") ? " n° " + o.getPersistentDataContainer().get(Objets.NUMERO, org.bukkit.persistence.PersistentDataType.STRING) : ""); api.ranger(q, o); } });
            q.saveData(); if (!j.du.isEmpty()) livrer(u);
        }, ligne(u));
    }
    boolean permis(Player p) { return p.getGameMode() == GameMode.SURVIVAL; }

    // ---------- matières ----------
    @EventHandler public void action(ActionEvent e) {
        ConfigurationSection s = cfg.getConfigurationSection("sources." + e.type()); if (s == null || e.nombre() < 1) return; Player p = e.joueur(); UUID u = p.getUniqueId(); var j = de(u); String quoi = s.getString("donne", ""), t = e.type();
        if (!Objets.TOUS.contains(quoi)) return; String jour = LocalDate.now().toString(); if (!jour.equals(j.jour)) { j.jour = jour; j.recu.clear(); }
        int max = s.getInt("par-jour", 1), pas = Math.max(1, s.getInt("tous-les", 1)); if (j.recu.getOrDefault(t, 0) >= max) return;
        int v = j.jauge.merge(t, Math.min(e.nombre(), pas), Integer::sum); sales.add(u); boolean premier = !j.deja.contains(t); if (v < (premier ? Math.min(pas, s.getInt("premier", pas)) : pas)) return;
        j.jauge.put(t, premier ? 0 : v - pas); j.deja.add(t); j.recu.merge(t, 1, Integer::sum); j.du.merge(quoi, 1, Integer::sum);
        if (premier && quoi.equals("eclat")) ok(p, "Un éclat d'aube ! La Forge saura quoi en faire. <click:run_command:'/objets'><#ffd9a8><b>[Voir]</b></click>"); else p.sendActionBar(mm("<#ffb4cf>+1 " + Objets.nom(quoi) + (j.recu.get(t) >= max ? " <#e8cdd6>(c'est tout pour aujourd'hui)" : "")));
        if (!j.muet) { p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, .8f, 1.4f); if (e.source() instanceof org.bukkit.event.block.BlockBreakEvent b) p.spawnParticle(Particle.END_ROD, b.getBlock().getLocation().add(.5, .6, .5), 3, .2, .2, .2, .02); }
        // au battement suivant : l'action en cours est finie, et plusieurs gains du même instant partent ensemble
        Bukkit.getScheduler().runTask(pl, () -> { if (j.occupe) return; livrer(u); });
    }

    // ---------- fabriquer ----------
    Recette recette(String quoi) {
        var s = cfg.getConfigurationSection("recettes." + quoi); var m = new LinkedHashMap<String, Integer>(); if (s == null) return new Recette(quoi, 0, 0, m);
        var f = s.getConfigurationSection("il-faut"); if (f != null) for (String k : f.getKeys(false)) if (Objets.TOUS.contains(k) || Material.matchMaterial(k) != null) m.put(k, Math.max(1, f.getInt(k))); else pl.getLogger().warning("config.yml, matière inconnue : " + k);
        return new Recette(quoi, Math.max(0, s.getLong("prix")), Math.max(0, s.getInt("minutes")), m);
    }
    /** Ce qui empêche de lancer, ou null. */
    String empeche(Player p, Recette r) {
        var j = de(p.getUniqueId()); IleInfo i = api.ile(p.getUniqueId());
        if (!permis(p)) return "Passe en mode survie.";
        if (i == null) return "Il te faut une île : /ile";
        if (j.fab != null) return "Tu as déjà une fabrication. Récupère-la d'abord.";
        if (r.quoi.equals("forge")) { if (forge.posee(i.id())) return "Ton île a déjà sa Forge."; }
        else if (!forge.posee(i.id())) return "Pose d'abord une Forge sur ton île."; else if (!forge.pres(p, i.id())) return "Va près de la Forge de ton île.";
        for (var e : r.ilFaut.entrySet()) if (Objets.compter(p, e.getKey()) < e.getValue()) return "Il te manque des matières.";
        long s = api.solde(p.getUniqueId()); return s < r.prix ? "Il te manque " + petales(r.prix - s) + "." : null;
    }
    boolean lancer(Player p, String quoi) {
        Recette r = recette(quoi); String non = empeche(p, r); if (non != null) { non(p, "%s", non); return false; } UUID u = p.getUniqueId(); var j = de(u);
        r.ilFaut.forEach((k, n) -> Objets.retirer(p, k, n)); p.saveData();
        j.fab = new Joueur.Fab(); j.fab.quoi = quoi; j.fab.debut = System.currentTimeMillis(); j.fab.fin = j.fab.debut + r.minutes * 60_000L; j.annonce = r.minutes == 0;
        if (r.prix > 0) { if (!api.depenser(u, r.prix, ligne(u))) throw new IllegalStateException("solde changé"); } else ecrire(ligne(u));
        noter("Fabrication lancée par %s : %s, payé %s et %d pétales", p.getName(), quoi, r.ilFaut, r.prix);
        if (r.minutes == 0) retirer(p); else { ok(p, "%s : prête dans %s minutes, même si tu te déconnectes.", Objets.nom(quoi), r.minutes); if (!j.muet) p.playSound(p, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, .5f, 1.6f); }
        return true;
    }
    static boolean prete(Joueur j) { return j.fab != null && System.currentTimeMillis() >= j.fab.fin; }
    void retirer(Player p) {
        UUID u = p.getUniqueId(); var j = de(u); if (!prete(j) || j.occupe) return; if (!permis(p)) { non(p, "Passe en mode survie."); return; }
        if (p.getInventory().firstEmpty() < 0) { non(p, "Libère une place dans ton inventaire. Rien n'est perdu, ça t'attend."); return; }
        String quoi = j.fab.quoi; j.fab = null; j.annonce = false; j.du.merge(quoi, 1, Integer::sum); livrer(u);
        ok(p, quoi.equals("forge") ? "Voici ta %s ! Pose-la où tu veux sur ton île." : "Voici ta %s !", Objets.nom(quoi)); if (!j.muet) p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, .8f, 1.2f);
    }
    /** Un éclat rend un quart de l'usure ; tout se passe dans l'inventaire, donc en une seule sauvegarde. */
    void reparer(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); if (!permis(p)) return; if (i == null || !forge.pres(p, i.id())) { non(p, "Va près de la Forge de ton île."); return; }
        var inv = p.getInventory(); int k = abimee(inv.getItemInMainHand()) ? inv.getHeldItemSlot() : -1; for (int n = 0; n < 36 && k < 0; n++) if (abimee(inv.getItem(n))) k = n;
        if (k < 0) { non(p, "Aucun outil à réparer dans ton inventaire."); return; } if (Objets.compter(p, "eclat") < 1) { non(p, "Il te faut un éclat d'aube."); return; }
        Objets.retirer(p, "eclat", 1); ItemStack o = inv.getItem(k); int max = o.getData(io.papermc.paper.datacomponent.DataComponentTypes.MAX_DAMAGE), d = Math.max(0, usure(o) - (max + 3) / 4);
        o.editMeta(m -> ((org.bukkit.inventory.meta.Damageable) m).setDamage(d)); objets.etat(o, false); inv.setItem(k, o); p.saveData();
        ok(p, "Pioche réparée : encore %s blocs.", nombre(max - d)); if (!de(p.getUniqueId()).muet) p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, .7f, 1.5f);
    }
    static int usure(ItemStack o) { return o.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable d && d.hasDamage() ? d.getDamage() : 0; }
    private static boolean abimee(ItemStack o) { return Objets.est(o, "pioche") && usure(o) > 0; }

    @EventHandler public void arrivee(PlayerJoinEvent e) { UUID u = e.getPlayer().getUniqueId(); Bukkit.getScheduler().runTaskLater(pl, () -> livrer(u), 60); }
    @EventHandler public void depart(PlayerQuitEvent e) { UUID u = e.getPlayer().getUniqueId(); var j = joueurs.get(u); if (j != null) j.annonce = false; if (sales.contains(u)) ecrire(ligne(u)); }

    // ---------- commandes ----------
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        boolean chef = s.hasPermission("nuagine.admin");
        if (chef && a.length > 1 && a[0].equals("donner")) {
            Player j = Bukkit.getPlayerExact(a[1]); int n = a.length > 3 && a[3].matches("[0-9]{1,3}") ? Integer.parseInt(a[3]) : 1;
            if (j == null || a.length < 3 || !Objets.TOUS.contains(a[2]) || n < 1) non(s, "Écris : /objets donner [joueur en ligne] [eclat, petale, forge ou pioche] [nombre]"); else { de(j.getUniqueId()).du.merge(a[2], n, Integer::sum); livrer(j.getUniqueId()); ok(s, "%s : %s × %s.", j.getName(), n, Objets.nom(a[2])); }
        } else if (chef && a.length > 0 && a[0].equals("nettoyer")) { if (a.length > 1 && a[1].equals("confirmer")) ok(s, "%s Forge(s) retirée(s) du monde et rendues à leur chef.", forge.nettoyer()); else non(s, "Retire toutes les Forges du monde, avant d'enlever le plugin. Écris : /objets nettoyer confirmer"); }
        else if (s instanceof Player p) menu.ouvrir(p); else s.sendMessage("Depuis la console : objets donner [joueur] [objet] [nombre], ou objets nettoyer");
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("nuagine.admin")) return List.of(); if (a.length == 2) return null; return (a.length == 1 ? List.of("donner", "nettoyer") : a.length == 3 ? Objets.TOUS : List.<String>of()).stream().filter(x -> x.startsWith(a[a.length - 1].toLowerCase(Locale.ROOT))).toList();
    }
    void menu(Player p) { menu.ouvrir(p); }
}
