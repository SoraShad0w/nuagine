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

/** Matières, fabrications et données. Au pire d'une coupure, un objet manque et le journal le dit ; jamais un objet en double.
 * Ce qui entre dans la base en échange d'un objet attend la sauvegarde du monde ; ce qui en sort est effacé et confirmé avant que l'objet soit donné. */
final class Jeu implements Listener, TabExecutor {
    record Recette(String quoi, long prix, int minutes, Map<String, Integer> ilFaut) {}
    final NuagineObjets pl; Api api; private Donnees donnees; FileConfiguration cfg; private final Gson gson = new Gson();
    final Objets objets = new Objets(this); Forge forge; private MenuObjets menu;
    private final Map<UUID, Joueur> joueurs = new HashMap<>(); private final Set<UUID> sales = new HashSet<>();
    Jeu(NuagineObjets pl) { this.pl = pl; }

    void demarrer() {
        api = Api.get(); donnees = api.donnees(pl); charger(); forge = new Forge(this); menu = new MenuObjets(this);
        donnees.tout().forEach((k, v) -> { if (k.startsWith("j:")) remplir(de(UUID.fromString(k.substring(2))), gson.fromJson(v, Joueur.class)); else if (k.startsWith("fab:")) de(UUID.fromString(k.substring(4))).fab = gson.fromJson(v, Joueur.Fab.class); else if (k.startsWith("i:")) forge.lire(Integer.parseInt(k.substring(2)), v); });
        var hache = new Hache(this); var pm = pl.getServer().getPluginManager(); for (Listener l : new Listener[]{this, objets, forge, new Pioche(this), hache, new Outils(this, hache), new Canne(this)}) pm.registerEvents(l, pl);
        api.brancher(pl, "objets", new Bouton("Objets magiques", Material.AMETHYST_CLUSTER, p -> List.of("La Forge de l'aube et ses outils", CLIC + "ouvrir"), menu::ouvrir));
        forge.demarrer(); pl.getServer().getScheduler().runTaskTimer(pl, this::sauver, 600, 600); pl.getServer().getScheduler().runTaskTimer(pl, () -> { for (Player p : Bukkit.getOnlinePlayers()) if (!de(p.getUniqueId()).du.isEmpty()) livrer(p.getUniqueId()); }, 60, 60);
    }
    void arreter() { if (donnees == null) return; sauver(); forge.arreter(); }
    private void charger() { pl.reloadConfig(); cfg = pl.getConfig(); }
    @EventHandler public void recharger(RechargerEvent e) { charger(); }

    // ---------- données ----------
    Joueur de(UUID u) { return joueurs.computeIfAbsent(u, k -> new Joueur()); }
    private Ecriture ligne(UUID u) { sales.remove(u); return donnees.ligne("j:" + u, gson.toJson(de(u))); }
    private Ecriture ligneFab(UUID u) { var f = de(u).fab; return donnees.ligne("fab:" + u, f == null ? null : gson.toJson(f)); }
    private static void remplir(Joueur j, Joueur lu) { j.jour = lu.jour; if (lu.semaine != null) j.semaine = lu.semaine; if (lu.matin != null) j.matin = lu.matin; if (lu.hebdo != null) j.hebdo = lu.hebdo; j.jauge = lu.jauge; j.recu = lu.recu; j.du = lu.du; j.deja = lu.deja; j.muet = lu.muet; }
    Ecriture ligneIle(int id, Object site) { return donnees.ligne("i:" + id, site == null ? null : gson.toJson(site)); }
    <T> T lire(String json, Class<T> t) { return gson.fromJson(json, t); }
    void ecrire(Ecriture... l) { donnees.ecrire(l); }
    void confirmer(Consumer<Boolean> apres, Ecriture... l) { donnees.ecrire(apres, l); }
    private void sauver() { ecrire(List.copyOf(sales).stream().map(this::ligne).toArray(Ecriture[]::new)); }
    void noter(String s, Object... a) { pl.getLogger().info(String.format(s, a)); }
    void muet(Player p) { var j = de(p.getUniqueId()); j.muet = !j.muet; sales.add(p.getUniqueId()); }

    // ---------- donner sans risque de double ----------
    /** L'objet reste « dû » dans la base ; il est donné quand le disque confirme qu'il ne l'est plus. Sans place, il attend : jamais rien par terre. */
    void livrer(UUID u) {
        Player p = Bukkit.getPlayer(u); var j = de(u); if (j.du.isEmpty()) return; sales.add(u); if (p == null || p.isDead() || !recoit(p) || j.occupe) return;
        var l = new HashMap<String, Integer>(); j.du.forEach((k, n) -> { int m = Math.min(n, place(p, k)); if (m > 0) l.put(k, m); });
        if (l.isEmpty()) { if (!j.plein) { j.plein = true; non(p, "Ton inventaire est plein : tes objets magiques attendent une place libre."); } return; }
        l.forEach((k, n) -> j.du.computeIfPresent(k, (x, m) -> m > n ? m - n : null)); j.occupe = true; j.plein = false; boolean grand = l.keySet().stream().anyMatch(k -> Objets.outil(k) || k.equals("forge"));
        confirmer(ok -> {
            j.occupe = false; Player q = Bukkit.getPlayer(u);
            if (!ok || q == null || q.isDead()) { l.forEach((k, n) -> j.du.merge(k, n, Integer::sum)); if (ok) ecrire(ligne(u)); else sales.add(u); return; }
            l.forEach((k, n) -> { int donne = 0; while (donne < n) {
                ItemStack o = objets.creer(k, 1); int t = Math.min(n - donne, o.getMaxStackSize()); o.setAmount(t); int reste = q.getInventory().addItem(o).values().stream().mapToInt(ItemStack::getAmount).sum(); donne += t - reste;
                if (t > reste) noter("Donné à %s : %d %s%s", q.getName(), t - reste, k, Objets.outil(k) ? " n° " + o.getPersistentDataContainer().get(Objets.NUMERO, org.bukkit.persistence.PersistentDataType.STRING) : ""); if (reste > 0) break; }
                if (donne < n) j.du.merge(k, n - donne, Integer::sum); });
            if (grand) api.demanderPoint(); if (!j.du.isEmpty()) { ecrire(ligne(u)); livrer(u); }
        }, ligne(u));
    }
    /** Combien de ces objets tiennent dans l'inventaire. */
    private int place(Player p, String k) { ItemStack m = objets.creer(k, 1); int n = 0; for (ItemStack o : p.getInventory().getStorageContents()) if (o == null || o.isEmpty()) n += m.getMaxStackSize(); else if (o.isSimilar(m)) n += Math.max(0, o.getMaxStackSize() - o.getAmount()); return n; }
    boolean permis(Player p) { return p.getGameMode() == GameMode.SURVIVAL; }
    /** Recevoir un objet dû : aussi en créatif, pour l'équipe. Acheter, fabriquer, réparer et poser la Forge restent en survie. */
    private boolean recoit(Player p) { return permis(p) || p.getGameMode() == GameMode.CREATIVE; }

    // ---------- matières ----------
    /** « sans: Plugin » : source de secours, qui ne compte que si ce plugin est absent ou arrêté. */
    private static boolean ouverte(ConfigurationSection s) { String x = s.getString("sans"); return x == null || !Bukkit.getPluginManager().isPluginEnabled(x); }
    /** La soie vient de la pêche tant que le Grand Nuage n'est pas là. */
    boolean soiePechee() { var s = cfg.getConfigurationSection("sources.PECHE"); return s != null && s.contains("donne.soie") && ouverte(s); }
    @EventHandler public void action(ActionEvent e) {
        ConfigurationSection s = cfg.getConfigurationSection("sources." + e.type()); if (s == null || e.nombre() < 1 || !ouverte(s)) return; Player p = e.joueur(); UUID u = p.getUniqueId(); var j = de(u); String t = e.type(); var donne = s.getConfigurationSection("donne"); if (donne == null) return;
        var auj = LocalDate.now(java.time.ZoneId.of("Europe/Paris"));       // même journée que les quêtes et les métiers
        String jour = auj.toString(), sem = auj.with(java.time.DayOfWeek.MONDAY).toString(); if (!jour.equals(j.jour)) { j.jour = jour; j.recu.clear(); j.matin.clear(); } if (!sem.equals(j.semaine)) { j.semaine = sem; j.hebdo.clear(); }
        int max = s.getInt("par-jour", 1), pas = Math.max(1, s.getInt("tous-les", 1)), v = j.jauge.getOrDefault(t, 0) + Math.min(e.nombre(), pas * max); if (j.recu.getOrDefault(t, 0) >= max) return;
        boolean premier = false; var gain = new LinkedHashMap<String, Integer>(); sales.add(u);
        while (j.recu.getOrDefault(t, 0) < max) {
            boolean un = !j.deja.contains(t); int seuil = un ? Math.min(pas, s.getInt("premier", pas)) : pas; if (v < seuil) break; v -= seuil; premier |= un; j.deja.add(t); j.recu.merge(t, 1, Integer::sum);
            for (String k : donne.getKeys(false)) if (Objets.TOUS.contains(k)) {
                int n = Math.min(donne.getInt(k), cfg.getInt("maximum-par-jour." + k, 99) - j.matin.getOrDefault(k, 0)); if (s.contains("par-semaine")) n = Math.min(n, s.getInt("par-semaine." + k, 999) - j.hebdo.getOrDefault(t + ":" + k, 0));
                if (n < 1) continue; j.matin.merge(k, n, Integer::sum); if (s.contains("par-semaine")) j.hebdo.merge(t + ":" + k, n, Integer::sum); j.du.merge(k, n, Integer::sum); gain.merge(k, n, Integer::sum);
            }
        }
        j.jauge.put(t, Math.min(v, pas)); if (gain.isEmpty()) return;
        if (premier && gain.containsKey("eclat") && t.equals("MINER")) ok(p, "Un éclat d'aube ! La Forge saura quoi en faire. <click:run_command:'/objets'><#ffd9a8><b>[Voir]</b></click>");
        else { boolean fini = gain.keySet().stream().allMatch(k -> j.recu.get(t) >= max || j.matin.get(k) >= cfg.getInt("maximum-par-jour." + k, 99)); String l = String.join(", ", gain.entrySet().stream().map(x -> "+" + x.getValue() + " " + Objets.nom(x.getKey())).toList()); if (t.equals("DONJON")) ok(p, "%s", l); else p.sendActionBar(mm("<#ffb4cf>" + l + (fini ? " <#e8cdd6>(c'est tout pour aujourd'hui)" : ""))); }
        if (!j.muet) { p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, .8f, 1.4f); if (e.source() instanceof org.bukkit.event.block.BlockBreakEvent b) p.spawnParticle(Particle.END_ROD, b.getBlock().getLocation().add(.5, .6, .5), 3, .2, .2, .2, .02); }
        // au battement suivant : l'action en cours est finie, et plusieurs gains du même instant partent ensemble
        Bukkit.getScheduler().runTask(pl, () -> livrer(u));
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
        if (cfg.getStringList("bientot").contains(r.quoi) || r.ilFaut.isEmpty()) return "Bientôt disponible.";
        if (!permis(p)) return "Passe en mode survie.";
        if (i == null) return "Il te faut une île : /ile";
        if (j.occupe) return "Un instant...";
        if (r.quoi.equals("forge")) { if (forge.posee(i.id())) return "Ton île a déjà sa Forge."; }
        else if (j.fab != null) return "Tu as déjà une fabrication. Récupère-la d'abord."; else if (!forge.posee(i.id())) return "Pose d'abord une Forge sur ton île."; else if (!forge.pres(p, i.id())) return "Va près de la Forge de ton île.";
        for (var e : r.ilFaut.entrySet()) if (Objets.compter(p, e.getKey()) < e.getValue()) return "Il te manque des matières.";
        long s = api.solde(p.getUniqueId()); return s < r.prix ? "Il te manque " + petales(r.prix - s) + "." : null;
    }
    void lancer(Player p, String quoi) {
        Recette r = recette(quoi); String non = empeche(p, r); if (non != null) { non(p, "%s", non); return; } if (quoi.equals("forge")) { acheter(p, r); return; }
        UUID u = p.getUniqueId(); var j = de(u); r.ilFaut.forEach((k, n) -> Objets.retirer(p, k, n));
        var f = new Joueur.Fab(); f.quoi = quoi; f.debut = System.currentTimeMillis(); f.fin = f.debut + r.minutes * 60_000L; f.attente = true; j.fab = f; j.annonce = false;
        api.gagnerContreObjets(u, 0, () -> f.attente = false, ligneFab(u));
        noter("Fabrication lancée par %s : %s, payé %s", p.getName(), quoi, r.ilFaut);
        ok(p, "%s : prête dans %s, même si tu te déconnectes.", Objets.nom(quoi), r.minutes + (r.minutes > 1 ? " minutes" : " minute")); if (!j.muet) p.playSound(p, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, .5f, 1.6f);
    }
    /** Les pétales d'abord ; une fois confirmés, matières contre Forge dans le même instant. */
    private void acheter(Player p, Recette r) {
        UUID u = p.getUniqueId(); var j = de(u); boolean parti = api.depenser(u, r.prix, ok -> {
            j.occupe = false; Player q = Bukkit.getPlayer(u);
            if (!ok) { if (q != null) non(q, "Achat annulé, tes pétales sont rendus."); return; }
            if (q == null || q.isDead() || !permis(q) || q.getInventory().firstEmpty() < 0 || r.ilFaut.entrySet().stream().anyMatch(e -> Objets.compter(q, e.getKey()) < e.getValue())) { api.gagner(u, r.prix); if (q != null) non(q, "Achat annulé, tes pétales sont rendus."); return; }
            r.ilFaut.forEach((k, n) -> Objets.retirer(q, k, n)); q.getInventory().addItem(objets.creer("forge", 1)); api.demanderPoint(); noter("Forge achetée par %s : %d pétales et %s", q.getName(), r.prix, r.ilFaut);
            ok(q, "Voici ta Forge de l'aube ! Pose-la où tu veux sur ton île."); if (!j.muet) q.playSound(q, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, .8f, 1.2f);
        }, ligne(u));
        if (parti) j.occupe = true; else non(p, "Achat impossible pour l'instant. Réessaie dans quelques secondes.");
    }
    static boolean prete(Joueur j) { return j.fab != null && System.currentTimeMillis() >= j.fab.fin; }
    /** La ligne du joueur avec un objet « dû » en plus. En mémoire, il n'est dû qu'une fois cette écriture confirmée : si elle échoue, aucune autre ne peut le donner. */
    private Ecriture ligneAvec(UUID u, String quoi) { var j = de(u); var avant = j.du; j.du = new HashMap<>(avant); j.du.merge(quoi, 1, Integer::sum); try { return ligne(u); } finally { j.du = avant; } }
    private void devoir(UUID u, String quoi) { de(u).du.merge(quoi, 1, Integer::sum); ecrire(ligne(u)); livrer(u); }
    void retirer(Player p) {
        UUID u = p.getUniqueId(); var j = de(u); if (!prete(j) || j.occupe) return; if (!permis(p)) { non(p, "Passe en mode survie."); return; } if (j.fab.attente) { non(p, "Encore quelques secondes."); return; }
        if (p.getInventory().firstEmpty() < 0) { non(p, "Libère une place dans ton inventaire. Rien n'est perdu, ça t'attend."); return; }
        var f = j.fab; j.fab = null; j.annonce = false; j.occupe = true;          // de « fabriqué » à « dû », en une seule écriture
        confirmer(ok -> {
            j.occupe = false; if (!ok) { j.fab = f; sales.add(u); non(p, "Impossible pour l'instant, ton objet t'attend toujours."); return; }
            noter("Retrait par %s : %s", p.getName(), f.quoi); devoir(u, f.quoi); if (p.isOnline()) { ok(p, "Voici ta %s !", Objets.nom(f.quoi)); if (!j.muet) p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, .8f, 1.2f); }
        }, ligneFab(u), ligneAvec(u, f.quoi));
    }
    /** Rend la Forge au chef : sa place s'efface et l'objet devient « dû » dans la même écriture. */
    void rendreForge(UUID chef, Ecriture efface, Consumer<Boolean> apres) {
        confirmer(ok -> { if (!ok) sales.add(chef); apres.accept(ok); if (ok) devoir(chef, "forge"); }, efface, ligneAvec(chef, "forge"));
    }
    /** Un éclat rend un quart de l'usure ; tout se passe dans l'inventaire, donc en une seule sauvegarde. */
    void reparer(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); if (!permis(p)) return; if (i == null || !forge.pres(p, i.id())) { non(p, "Va près de la Forge de ton île."); return; }
        var inv = p.getInventory(); int k = abimee(inv.getItemInMainHand()) ? inv.getHeldItemSlot() : -1; for (int n = 0; n < 36 && k < 0; n++) if (abimee(inv.getItem(n))) k = n;
        if (k < 0) { non(p, "Aucun outil à réparer dans ton inventaire."); return; } ItemStack o = inv.getItem(k); String id = Objets.id(o), soin = Objets.matiere(id); if (Objets.compter(p, soin) < 1) { non(p, "Il te faut : %s.", Objets.nom(soin)); return; }
        Objets.retirer(p, soin, 1); int max = o.getData(io.papermc.paper.datacomponent.DataComponentTypes.MAX_DAMAGE), d = Math.max(0, Outils.usure(o) - (max + 3) / 4);
        o.editMeta(m -> ((org.bukkit.inventory.meta.Damageable) m).setDamage(d)); objets.etat(o, false); inv.setItem(k, o);
        ok(p, "%s : encore %s %s.", Objets.nom(id), nombre(max - d), Objets.usages(id)); if (!de(p.getUniqueId()).muet) p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, .7f, 1.5f);
    }
    private static boolean abimee(ItemStack o) { return Objets.outil(Objets.id(o)) && Outils.usure(o) > 0; }

    @EventHandler public void arrivee(PlayerJoinEvent e) { UUID u = e.getPlayer().getUniqueId(); Bukkit.getScheduler().runTaskLater(pl, () -> livrer(u), 60); }
    @EventHandler public void depart(PlayerQuitEvent e) { UUID u = e.getPlayer().getUniqueId(); var j = joueurs.get(u); if (j != null) j.annonce = false; if (sales.contains(u)) ecrire(ligne(u)); }

    // ---------- commandes ----------
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        boolean chef = s.hasPermission("nuagine.admin");
        if (chef && a.length > 1 && a[0].equals("donner")) {
            Player j = Bukkit.getPlayerExact(a[1]); int n = a.length > 3 && a[3].matches("[0-9]{1,3}") ? Integer.parseInt(a[3]) : 1;
            if (j == null || a.length < 3 || !Objets.TOUS.contains(a[2]) || n < 1) non(s, "Écris : /objets donner [joueur en ligne] [eclat, soie, petale, forge, pioche, hache ou canne] [nombre]"); else { de(j.getUniqueId()).du.merge(a[2], n, Integer::sum); livrer(j.getUniqueId()); ok(s, "%s : %s × %s.", j.getName(), n, Objets.nom(a[2])); }
        } else if (chef && a.length > 0 && a[0].equals("nettoyer")) { if (a.length > 1 && a[1].equals("confirmer")) ok(s, "%s Forge(s) retirée(s) du monde et rendues à leur chef.", forge.nettoyer()); else non(s, "Retire toutes les Forges du monde, avant d'enlever le plugin. Écris : /objets nettoyer confirmer"); }
        else if (chef && a.length > 0 && a[0].equals("mesure")) s.sendMessage(forge.mesure());
        else if (s instanceof Player p) menu.ouvrir(p); else s.sendMessage("Depuis la console : objets donner [joueur] [objet] [nombre], ou objets nettoyer");
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("nuagine.admin")) return List.of(); if (a.length == 2) return null; return (a.length == 1 ? List.of("donner", "mesure", "nettoyer") : a.length == 3 ? Objets.TOUS : List.<String>of()).stream().filter(x -> x.startsWith(a[a.length - 1].toLowerCase(Locale.ROOT))).toList();
    }
    void menu(Player p) { menu.ouvrir(p); }
}
