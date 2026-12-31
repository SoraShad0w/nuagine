package fr.nuagine;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.*;

/** Pétales des joueurs, prix de la boutique, achats et ventes. */
final class Economie implements Listener {
    static final long MAX = 999_999_999_999L;
    private static final class Compte { String nom; long valide, attente, gains; int ventes; }   // valide : dans la base ; attente : gagné contre des objets, écrit au prochain point
    record Article(Material type, long achat, long vente) {}
    record Rayon(String cle, String nom, Material icone, String detail, List<Article> articles) {}

    private final Nuagine pl; private final Map<UUID, Compte> comptes = new HashMap<>();
    final List<Rayon> rayons = new ArrayList<>(); final Map<Material, Article> articles = new EnumMap<>(Material.class);

    Economie(Nuagine pl) throws SQLException {
        this.pl = pl;
        try (Statement s = pl.iles.db.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS comptes(uuid TEXT PRIMARY KEY, nom TEXT NOT NULL, solde INTEGER NOT NULL, gains INTEGER NOT NULL, ventes INTEGER NOT NULL)");
            try (ResultSet r = s.executeQuery("SELECT * FROM comptes")) { while (r.next()) { var c = new Compte(); c.nom = r.getString("nom"); c.valide = Math.max(0, r.getLong("solde")); c.gains = r.getLong("gains"); c.ventes = r.getInt("ventes"); comptes.put(UUID.fromString(r.getString("uuid")), c); } }
        }
        charger();
    }

    // ---------- comptes ----------
    static String f(long n) { return fr.nuagine.api.Textes.petales(n); }
    /** Version courte pour les fonds de menu : 12,3 M. */
    static String court(long n) {
        if (n < 10_000_000) return String.format(Locale.ROOT, "%,d", n).replace(',', ' ');
        boolean g = n >= 1_000_000_000; long d = n / (g ? 100_000_000 : 100_000); return d / 10 + "," + d % 10 + (g ? " Md" : " M");
    }
    /** Nombre entier positif, ou -1. */
    static long lire(String s) { s = s.replaceAll("[ _\u00a0\u202f]", ""); return s.matches("[0-9]{1,12}") ? Long.parseLong(s) : -1; }
    private Compte compte(UUID u) { return comptes.computeIfAbsent(u, k -> { var c = new Compte(); String n = Bukkit.getOfflinePlayer(u).getName(); c.nom = n == null ? "?" : n; c.valide = Math.max(0, pl.cfg("economie.depart")); return c; }); }
    long solde(UUID u) { var c = comptes.get(u); return c == null ? 0 : c.valide + c.attente; }
    String nom(UUID u) { return compte(u).nom; }
    UUID parNom(String n) { for (var e : comptes.entrySet()) if (e.getValue().nom.equalsIgnoreCase(n)) return e.getKey(); return null; }
    private String[] ligne(UUID u) { var c = compte(u); return new String[]{"INSERT OR REPLACE INTO comptes(uuid,nom,solde,gains,ventes) VALUES(?,?,?,?,?)", u.toString(), c.nom, "" + c.valide, "" + c.gains, "" + c.ventes}; }
    /** Fixe le solde. Les pétales en attente restent en attente si le nouveau solde les contient. */
    void definir(UUID u, long v) {
        var c = compte(u); v = Math.clamp(v, 0, MAX); if (v < c.attente) { pl.point.oublier(u); c.attente = 0; }
        c.valide = v - c.attente; pl.iles.ensemble(List.<String[]>of(ligne(u)));
    }

    // ---------- pétales en attente (voir Point) ----------
    List<String[]> lignes(Collection<UUID> l) { var r = new ArrayList<String[]>(); for (UUID u : l) r.add(ligne(u)); return r; }
    void valider(Map<UUID, Long> credits) { credits.forEach((u, n) -> { var c = compte(u); c.attente -= n; c.valide += n; }); }
    void annuler(Map<UUID, Long> credits) { credits.forEach((u, n) -> { var c = compte(u); c.valide -= n; c.attente += n; }); }
    /** Ajoute n pétales gagnés contre des objets : écrits, avec les lignes en plus, une fois le monde enregistré. Faux, et rien ne change, si le compte est plein. */
    boolean gagnerContre(UUID u, long n, List<String[]> enPlus, Runnable confirme) {
        if (n < 0) throw new IllegalArgumentException("montant négatif"); if (solde(u) + n > MAX) return false;
        if (n > 0) { compte(u).attente += n; pl.point.crediter(u, n); } pl.point.ensuite(enPlus); if (confirme != null) pl.point.ensuite(null, confirme); return true;
    }
    /** Vrai si ces pétales peuvent être dépensés. S'ils sont encore en attente, essaie de tout enregistrer d'abord. */
    boolean disponible(UUID u, long n) { var c = compte(u); return c.valide >= n || c.valide + c.attente >= n && pl.point.immediat() && c.valide >= n; }
    /** Dit pourquoi ce prix ne peut pas être payé. */
    void refuser(Player p, long prix) { long m = prix - solde(p.getUniqueId()); if (m > 0) Msg.non(p, "Il te manque %s.", f(m)); else Msg.non(p, "Tes ventes s'enregistrent, réessaie dans quelques secondes."); }

    /** Transfert entre deux joueurs, enregistré d'un bloc avec les écritures en plus. Faux, et rien ne change, si le solde ne suffit pas ou si le compte d'arrivée est plein. « fin » dit si c'est écrit ; sinon tout est remis. */
    boolean transferer(UUID de, UUID a, long prix, long recu, boolean vente, Consumer<Boolean> fin, String[]... enPlus) {
        var x = compte(de); var y = compte(a); if (prix < 1 || recu < 0 || recu > prix || de.equals(a) || solde(a) + recu > MAX || !disponible(de, prix)) return false;
        boolean absent = vente && Bukkit.getPlayer(a) == null; x.valide -= prix; y.valide += recu; if (absent) { y.gains += recu; y.ventes++; }
        var l = new ArrayList<String[]>(List.of(ligne(de), ligne(a))); l.addAll(Arrays.asList(enPlus));
        pl.iles.ensemble(l, ok -> {
            if (!ok) { x.valide += prix; y.valide -= recu; if (absent && y.ventes > 0) { y.gains -= recu; y.ventes--; } pl.iles.ensemble(lignes(List.of(de, a))); }
            fin.accept(ok);
        }); return true;
    }
    /** Retire n et enregistre le reste dans la même écriture. Faux si le solde ne suffit pas. */
    boolean depenser(UUID u, long n, List<String[]> enPlus) { return depenser(u, n, enPlus, null); }
    /** Même chose ; « fin » dit si c'est écrit. Sinon les pétales sont remis. */
    boolean depenser(UUID u, long n, List<String[]> enPlus, Consumer<Boolean> fin) {
        if (n < 0 || !disponible(u, n)) return false; var c = compte(u); c.valide -= n;
        avec(u, enPlus, fin == null ? null : ok -> { if (!ok) { c.valide += n; pl.iles.ensemble(List.<String[]>of(ligne(u))); } fin.accept(ok); }); return true;
    }
    void gagner(UUID u, long n, List<String[]> enPlus) { var c = compte(u); c.valide += Math.min(n, MAX - c.valide - c.attente); avec(u, enPlus, null); }
    private void avec(UUID u, List<String[]> enPlus, Consumer<Boolean> fin) { var l = new ArrayList<String[]>(); l.add(ligne(u)); l.addAll(enPlus); pl.iles.ensemble(l, fin); }
    void payer(Player p, UUID a, long n) {
        if (n < 1) { Msg.non(p, "Ce montant n'est pas valable."); return; } if (a.equals(p.getUniqueId())) { Msg.non(p, "Tu ne peux pas te payer toi-même."); return; }
        if (!disponible(p.getUniqueId(), n)) { refuser(p, n); return; }
        if (!transferer(p.getUniqueId(), a, n, n, false, ok -> payee(p, a, n, ok))) Msg.non(p, "Paiement impossible.");
    }
    private void payee(Player p, UUID a, long n, boolean ok) {
        if (!ok) { Msg.non(p, "Paiement impossible pour l'instant, tes pétales sont rendus."); return; }
        pl.getLogger().info("Paiement : " + p.getName() + " -> " + nom(a) + " " + n);
        Msg.ok(p, "Tu as donné <#ffd9a8>%s</#ffd9a8> à %s.", f(n), nom(a)); Player j = Bukkit.getPlayer(a);
        if (j != null) { Msg.ok(j, "%s t'a donné <#ffd9a8>%s</#ffd9a8>.", p.getName(), f(n)); j.playSound(j, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .6f, 1.4f); }
    }
    @EventHandler public void arrivee(PlayerJoinEvent e) {
        Player p = e.getPlayer(); var c = compte(p.getUniqueId()); c.nom = p.getName();
        if (c.ventes > 0) { int n = c.ventes; long g = c.gains; c.ventes = 0; c.gains = 0; Bukkit.getScheduler().runTaskLater(pl, () -> Msg.ok(p, "Pendant ton absence, %s au marché : <#ffd9a8>+%s</#ffd9a8>", n > 1 ? n + " objets vendus" : "1 objet vendu", f(g)), 40); }
        pl.iles.ensemble(List.<String[]>of(ligne(p.getUniqueId())));
    }

    // ---------- boutique ----------
    void charger() {
        File f = new File(pl.getDataFolder(), "boutique.yml"); if (!f.exists()) pl.saveResource("boutique.yml", false); else rafraichir(f);
        var y = YamlConfiguration.loadConfiguration(f); rayons.clear(); articles.clear();
        for (String k : y.getKeys(false)) {
            var l = new ArrayList<Article>();
            for (String t : y.getStringList(k + ".articles")) {
                String[] m = t.trim().split("\\s+"); Material x = Material.matchMaterial(m[0]); long a = m.length > 2 ? lire(m[1]) : -1, v = m.length > 2 ? lire(m[2]) : -1;
                if (x == null || !x.isItem() || x.isAir() || a < 0 || v < 0 || a > 0 && v >= a || articles.containsKey(x)) { pl.getLogger().warning("boutique.yml, ligne ignorée : " + t); continue; }
                var r = new Article(x, a, v); l.add(r); articles.put(x, r);
            }
            Material i = Material.matchMaterial(y.getString(k + ".icone", "")); rayons.add(new Rayon(k, y.getString(k + ".nom", k), i == null ? Material.CHEST : i, y.getString(k + ".detail", ""), l));
        }
        verifierPrix();
    }
    /** Prix d'origine des versions précédentes : un fichier jamais modifié est remplacé par les nouveaux prix, un fichier modifié n'est jamais touché. */
    private static final Set<String> ANCIENS = Set.of("1520e3187b4b7d5d58fb5fdddaea6db34d867918cbc8e92316d308d902489240");
    private void rafraichir(File f) {
        try {
            var d = java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(f.toPath()));
            if (!ANCIENS.contains(HexFormat.of().formatHex(d))) return;
            java.nio.file.Files.copy(f.toPath(), new File(pl.getDataFolder(), "boutique-ancien.yml").toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            pl.saveResource("boutique.yml", true); pl.getLogger().info("boutique.yml : nouveaux prix installés, les anciens sont gardés dans boutique-ancien.yml.");
        } catch (Exception e) { pl.getLogger().log(java.util.logging.Level.WARNING, "boutique.yml : nouveaux prix non installés", e); }
    }
    /** Retire la vente de tout objet qu'on pourrait fabriquer avec des achats moins chers que son prix de vente. */
    private void verifierPrix() {
        var cout = new EnumMap<Material, Double>(Material.class); for (Article a : articles.values()) if (a.achat > 0) cout.put(a.type, (double) a.achat);
        var recettes = new ArrayList<Recipe>(); Bukkit.recipeIterator().forEachRemaining(recettes::add);
        for (boolean change = true; change; ) {
            change = false;
            for (Recipe r : recettes) {
                List<RecipeChoice> c = switch (r) {
                    case ShapedRecipe s -> { var l = new ArrayList<RecipeChoice>(); for (String g : s.getShape()) for (char x : g.toCharArray()) l.add(s.getChoiceMap().get(x)); yield l; }
                    case ShapelessRecipe s -> s.getChoiceList(); case CookingRecipe<?> s -> List.of(s.getInputChoice()); case StonecuttingRecipe s -> List.of(s.getInputChoice()); default -> List.of(); };
                if (c.isEmpty()) continue; double t = 0;
                for (RecipeChoice x : c) if (x instanceof RecipeChoice.MaterialChoice m) { double min = Double.MAX_VALUE; for (Material y : m.getChoices()) min = Math.min(min, cout.getOrDefault(y, Double.MAX_VALUE)); t = min == Double.MAX_VALUE ? min : t + min; if (t == Double.MAX_VALUE) break; } else if (x != null) { t = Double.MAX_VALUE; break; }
                if (t >= Double.MAX_VALUE) continue; t /= r.getResult().getAmount();
                if (t < cout.getOrDefault(r.getResult().getType(), Double.MAX_VALUE) - 1e-6) { cout.put(r.getResult().getType(), t); change = true; }
            }
        }
        for (Rayon y : rayons) y.articles.replaceAll(a -> {
            if (a.vente == 0 || cout.getOrDefault(a.type, Double.MAX_VALUE) >= a.vente) return a;
            pl.getLogger().warning("boutique.yml : " + a.type + " se fabrique pour " + String.format(Locale.ROOT, "%.2f", cout.get(a.type)) + " et se vend " + a.vente + ". Vente retirée pour éviter l'argent infini.");
            var b = new Article(a.type, a.achat, 0); articles.put(a.type, b); return b;
        });
    }

    /** Pas de commerce en créatif : les objets y sont gratuits. */
    static boolean permis(Player p) { if (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) return true; Msg.non(p, "Le commerce est réservé au mode survie."); return false; }
    static int place(Player p, ItemStack o) { int n = 0, max = o.getMaxStackSize(); for (ItemStack i : p.getInventory().getStorageContents()) if (i == null || i.isEmpty()) n += max; else if (i.isSimilar(o)) n += Math.max(0, max - i.getAmount()); return n; }
    static void ranger(Player p, ItemStack o) { for (ItemStack r : p.getInventory().addItem(o).values()) p.getWorld().dropItem(p.getLocation(), r, d -> d.setOwner(p.getUniqueId())); }
    /** Objets sans nom, enchantement ni usure : les seuls que la boutique reprend. */
    static Map<Material, Integer> simples(Player p) { var m = new LinkedHashMap<Material, Integer>(); for (ItemStack i : p.getInventory().getStorageContents()) if (i != null && !i.isEmpty() && i.isSimilar(new ItemStack(i.getType()))) m.merge(i.getType(), i.getAmount(), Integer::sum); return m; }

    /** Les pétales sont retirés et enregistrés d'abord, l'objet est donné ensuite (quelques millisecondes). « apres » suit un achat accepté. */
    void acheter(Player p, Material t, int n, Runnable apres) {
        Article a = articles.get(t); if (a == null || a.achat == 0 || !permis(p)) return; UUID u = p.getUniqueId(); long prix = a.achat * n; ItemStack o = new ItemStack(t);
        if (place(p, o) < n) { Msg.non(p, "Ton inventaire est trop plein."); return; }
        if (!depenser(u, prix, List.of(), ok -> { livrer(u, t, n, prix, ok); apres.run(); })) refuser(p, prix);
    }
    private void livrer(UUID u, Material t, int n, long prix, boolean ok) {
        Player p = Bukkit.getPlayer(u); if (p == null) { if (ok) gagner(u, prix, List.of()); return; }   // parti entre-temps : remboursé
        if (!ok) { Msg.non(p, "Achat impossible pour l'instant, tes pétales sont rendus."); return; }
        ItemStack o = new ItemStack(t); for (int r = n; r > 0; ) { int k = Math.min(r, o.getMaxStackSize()); ranger(p, o.asQuantity(k)); r -= k; } pl.point.demander();
        pl.getLogger().info("Achat : " + p.getName() + " " + t.getKey().getKey() + " x" + n + " -" + prix + ", solde " + solde(u));
        Msg.ok(p, "Acheté : %s × %s pour <#ffd9a8>%s</#ffd9a8>.", n, net.kyori.adventure.text.Component.translatable(o), f(prix)); p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .4f, 1.2f);
    }
    /** Vend jusqu'à n objets de ce type ; type null = tout ce que la boutique reprend. */
    void vendre(Player p, Material t, int n) {
        if (!permis(p)) return; long total = 0; int vendus = 0; var detail = new TreeMap<String, Integer>(); ItemStack[] c = p.getInventory().getStorageContents();
        for (int i = 0; i < c.length; i++) {
            ItemStack o = c[i]; if (o == null || o.isEmpty() || t != null && o.getType() != t || !o.isSimilar(new ItemStack(o.getType()))) continue;
            Article a = articles.get(o.getType()); if (a == null || a.vente == 0) continue; int k = Math.min(o.getAmount(), n - vendus); if (k <= 0) break;
            vendus += k; total += k * a.vente; detail.merge(o.getType().getKey().getKey(), k, Integer::sum); c[i] = k == o.getAmount() ? null : o.asQuantity(o.getAmount() - k);
        }
        if (vendus == 0) { Msg.non(p, "Tu n'as rien à vendre ici."); return; }
        UUID u = p.getUniqueId(); long recu = pl.limite.paye(u, total);
        if (recu == 0) { Msg.non(p, "À ce prix, vends-en plus d'un coup."); return; }
        if (solde(u) + recu > MAX) { Msg.non(p, "Ton compte est plein."); return; }
        gagnerContre(u, recu, pl.limite.noter(u, total), null); p.getInventory().setStorageContents(c);
        pl.getLogger().info("Vente : " + p.getName() + " " + detail + " +" + recu + (recu < total ? " (au lieu de " + total + ")" : "") + ", solde " + solde(u));
        Msg.ok(p, "Vendu : %s pour <#ffd9a8>%s</#ffd9a8>." + (recu < total ? " Prix réduits jusqu'à minuit." : ""), fr.nuagine.api.Textes.compte(vendus, "objet"), f(recu)); p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .4f, 1.5f); pl.actions.signaler(p, "VENTE", (int) Math.min(recu, 1_000_000), null);
    }
}
