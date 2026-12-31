package fr.nuagine;

import com.google.gson.Gson;
import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;

/** Métiers, quêtes et améliorations : données de chaque joueur et règles. */
final class Progression implements Listener {
    static final int MAX = 50;
    enum Metier {
        MINEUR("Mineur", Material.DIAMOND_PICKAXE, "Casse de la pierre et des minerais."), BUCHERON("Bûcheron", Material.DIAMOND_AXE, "Coupe des arbres."), FERMIER("Fermier", Material.WHEAT, "Récolte des cultures mûres."),
        ELEVEUR("Éleveur", Material.SHEARS, "Élève, tonds et chasse les animaux."), CHASSEUR("Chasseur", Material.DIAMOND_SWORD, "Bats des monstres."), PECHEUR("Pêcheur", Material.FISHING_ROD, "Pêche dans l'eau.");
        final String nom, detail; final Material icone; Metier(String n, Material i, String d) { nom = n; icone = i; detail = d; }
        static Metier de(String s) { for (Metier m : values()) if (m.name().equalsIgnoreCase(s) || m.nom.equalsIgnoreCase(s)) return m; return null; }
    }
    record Quete(String type, int but, int gain, Material icone, String texte) {}
    /** Les cinq premières sont faisables dès le départ. */
    static final List<Quete> JOUR = List.of(new Quete("MINER", 300, 250, Material.COBBLESTONE, "Mine 300 blocs de pierre"), new Quete("BOIS", 60, 250, Material.OAK_LOG, "Coupe 60 bûches"), new Quete("RECOLTE", 100, 250, Material.WHEAT, "Récolte 100 cultures mûres"),
        new Quete("CHASSE", 15, 300, Material.IRON_SWORD, "Bats 15 monstres"), new Quete("VENTE", 400, 200, Material.EMERALD, "Vends pour 400 ✿ à la boutique"),
        new Quete("MINERAI", 40, 300, Material.IRON_ORE, "Mine 40 minerais"), new Quete("PECHE", 10, 300, Material.FISHING_ROD, "Pêche 10 fois"), new Quete("ELEVAGE", 6, 300, Material.EGG, "Fais naître 6 animaux"), new Quete("CUISSON", 48, 250, Material.FURNACE, "Cuis 48 objets au four"));
    static final int BONUS = 300;
    static final List<Quete> AVENTURE = List.of(new Quete("BOIS", 5, 50, Material.CHERRY_LOG, "Coupe 5 bûches"), new Quete("MINER", 30, 50, Material.COBBLESTONE, "Mine 30 blocs de pierre"), new Quete("VENTE", 30, 50, Material.EMERALD, "Vends pour 30 ✿ avec /vendre"),
        new Quete("RECOLTE", 15, 75, Material.WHEAT, "Récolte 15 cultures mûres"), new Quete("MINER", 200, 100, Material.STONE_PICKAXE, "Mine 200 blocs de pierre"), new Quete("CUISSON", 16, 100, Material.FURNACE, "Cuis 16 objets au four"),
        new Quete("NIVEAU", 2, 250, Material.GRASS_BLOCK, "Île au niveau 2 (/ile niveau)"), new Quete("AMELIORATION", 1, 250, Material.LIME_DYE, "Achète une amélioration d'île"), new Quete("CHASSE", 10, 200, Material.IRON_SWORD, "Bats 10 monstres"),
        new Quete("MINERAI", 50, 250, Material.IRON_ORE, "Mine 50 minerais"), new Quete("METIER", 5, 300, Material.DIAMOND_PICKAXE, "Un métier au niveau 5"), new Quete("PECHE", 10, 300, Material.FISHING_ROD, "Pêche 10 fois"),
        new Quete("ELEVAGE", 5, 400, Material.EGG, "Fais naître 5 animaux"), new Quete("NIVEAU", 10, 750, Material.DIAMOND, "Île au niveau 10"), new Quete("VENTE", 5000, 750, Material.GOLD_INGOT, "Vends pour 5 000 ✿ à la boutique"),
        new Quete("METIER", 15, 1000, Material.DIAMOND_SWORD, "Un métier au niveau 15"), new Quete("AMELIORATION", 6, 1500, Material.EMERALD, "6 améliorations sur ton île"), new Quete("NIVEAU", 30, 5000, Material.NETHER_STAR, "Île au niveau 30"));

    static final class Fiche { Map<String, Long> xp = new HashMap<>(); String jour = ""; int[] quetes = {0, 0, 0}, fait = {0, 0, 0}; int etape, avance; transient boolean sale; }
    record Palier(int valeur, long prix, int niveau) {}

    private final Nuagine pl; private final Gson gson = new Gson(); private final Map<UUID, Fiche> fiches = new HashMap<>();
    final Map<String, List<Palier>> paliers = new HashMap<>(); final List<LinkedHashMap<Material, Double>> generateur = new ArrayList<>();
    final Map<Material, Integer> points = new EnumMap<>(Material.class); int autres, maximum; private double facteur, puissance;

    Progression(Nuagine pl) throws SQLException {
        this.pl = pl;
        try (Statement s = pl.iles.db.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS progres(uuid TEXT PRIMARY KEY, json TEXT NOT NULL)");
            try (ResultSet r = s.executeQuery("SELECT uuid,json FROM progres")) { while (r.next()) fiches.put(UUID.fromString(r.getString(1)), gson.fromJson(r.getString(2), Fiche.class)); }
        }
        charger(); Bukkit.getScheduler().runTaskTimer(pl, this::sauverTout, 600, 600);
    }
    void charger() {
        File f = new File(pl.getDataFolder(), "progression.yml"); if (!f.exists()) pl.saveResource("progression.yml", false);
        var y = YamlConfiguration.loadConfiguration(f); paliers.clear(); generateur.clear(); points.clear();
        for (String k : List.of("zone", "equipe", "generateur", "cultures")) {
            var l = new ArrayList<Palier>();
            for (String s : y.getStringList("ameliorations." + k)) try { String[] m = s.trim().split("\\s+"); l.add(new Palier(Integer.parseInt(m[0]), Math.max(0, Long.parseLong(m[1])), Integer.parseInt(m[2]))); } catch (RuntimeException e) { pl.getLogger().warning("progression.yml, amélioration ignorée : " + s); }
            paliers.put(k, l);
        }
        for (String s : y.getStringList("generateur")) {
            var g = new LinkedHashMap<Material, Double>(); String[] m = s.trim().split("\\s+"); double t = 0;
            for (int k = 0; k + 1 < m.length; k += 2) try { Material x = Material.matchMaterial(m[k]); double v = Double.parseDouble(m[k + 1]); if (x == null || !x.isBlock() || v < 0 || (t += v) > 100) throw new IllegalArgumentException(); g.put(x, v); } catch (RuntimeException e) { pl.getLogger().warning("progression.yml, minerai ignoré : " + m[k]); }
            generateur.add(g);
        }
        for (String s : y.getStringList("niveau.blocs")) try { String[] m = s.trim().split("\\s+"); points.put(Objects.requireNonNull(Material.matchMaterial(m[0])), Math.max(0, Integer.parseInt(m[1]))); } catch (RuntimeException e) { pl.getLogger().warning("progression.yml, bloc ignoré : " + s); }
        autres = Math.max(0, y.getInt("niveau.autres", 1)); maximum = Math.max(1, y.getInt("niveau.maximum", 2000)); facteur = Math.max(1, y.getDouble("niveau.facteur", 40)); puissance = Math.max(.5, y.getDouble("niveau.puissance", 1.6));
    }

    // ---------- île ----------
    long pointsPour(int n) { return Math.round(facteur * Math.pow(n, puissance)); }
    int niveauPour(long pts) { int n = 0; while (n < 100_000 && pointsPour(n + 1) <= pts) n++; return n; }
    int valeur(Ile i, String k, int depart) { int n = Math.min(i.amelioration(k), paliers.get(k).size()); return n == 0 ? depart : paliers.get(k).get(n - 1).valeur; }
    int membresMax(Ile i) { int d = pl.cfg("ile.membres-max"); return Math.min(21, Math.max(d, valeur(i, "equipe", d))); }
    LinkedHashMap<Material, Double> minerais(Ile i) { return generateur.isEmpty() ? new LinkedHashMap<>() : generateur.get(Math.clamp(valeur(i, "generateur", 0), 0, generateur.size() - 1)); }

    void ameliorer(Player p, String k) {
        Ile i = pl.iles.de(p); if (i == null || !Menus.chef(pl, p)) return; var l = paliers.get(k); int n = i.amelioration(k);
        if (n >= l.size()) { Msg.non(p, "Cette amélioration est déjà au maximum."); return; } Palier x = l.get(n);
        if (i.niveau < x.niveau) { Msg.non(p, "Ton île doit être au niveau %s (elle est au niveau %s).", x.niveau, i.niveau); return; }
        long s = pl.eco.solde(p.getUniqueId()); if (s < x.prix) { Msg.non(p, "Il te manque %s.", Economie.f(x.prix - s)); return; }
        if (!pl.eco.depenser(p.getUniqueId(), x.prix, () -> { i.ameliorations.put(k, n + 1); if (k.equals("zone")) i.taille = Math.max(i.taille, Math.min(x.valeur, pl.cfg("ile.taille-max"))); return pl.iles.ligne(i); })) return;
        pl.getLogger().info("Amélioration : " + p.getName() + " " + k + " " + (n + 1) + " pour " + x.prix);
        pl.iles.annoncer(i, "Amélioration <#ff9fc0>%s</#ff9fc0> au niveau %s !", switch (k) { case "zone" -> "Zone"; case "equipe" -> "Équipe"; case "generateur" -> "Minerais"; default -> "Cultures"; }, n + 1);
        p.playSound(p, Sound.BLOCK_BEACON_POWER_SELECT, .6f, 1.4f); for (UUID u : i.tous()) { Player j = Bukkit.getPlayer(u); if (j != null) avancer(j); }
    }

    // ---------- métiers ----------
    Fiche fiche(UUID u) { return fiches.computeIfAbsent(u, k -> new Fiche()); }
    /** Points pour passer du niveau n au suivant. */
    static long cout(int n) { return Math.round(50 * Math.pow(n, 1.5)); }
    static int niveau(long xp) { int n = 1; while (n < MAX && xp >= cout(n)) xp -= cout(n++); return n; }
    /** Points déjà gagnés dans le niveau actuel. */
    static long reste(long xp) { int n = 1; while (n < MAX && xp >= cout(n)) xp -= cout(n++); return xp; }
    long xpDe(UUID u, Metier m) { var f = fiches.get(u); return f == null ? 0 : f.xp.getOrDefault(m.name(), 0L); }
    int niveau(UUID u, Metier m) { return niveau(xpDe(u, m)); }
    /** Chances de butin doublé, en pourcentage. */
    static double chance(int niveau) { return niveau * .5; }
    boolean doubler(Player p, Metier m) { return Math.random() * 100 < chance(niveau(p.getUniqueId(), m)); }

    void xp(Player p, Metier m, int n) {
        if (n <= 0) return; UUID u = p.getUniqueId(); Fiche f = fiche(u); long a = xpDe(u, m), b = a + n; int x = niveau(a), y = niveau(b); f.xp.put(m.name(), b); f.sale = true;
        int k = y >= MAX ? 10 : (int) (reste(b) * 10 / cout(y));
        p.sendActionBar(Msg.mm("<#ffb4cf>" + m.nom + " " + y + "  <#7cc46a>" + "▮".repeat(k) + "<#8a6470>" + "▮".repeat(10 - k) + "  <#ffe9dc>+" + n));
        if (y <= x) return;
        long gain = 0; for (int q = x + 1; q <= y; q++) gain += q * 25L; f.sale = false; pl.eco.gagner(u, gain, ligne(u));
        p.showTitle(Title.title(Msg.mm("<#ff9fc0>" + m.nom + " niveau " + y), Msg.mm("<#ffd9a8>+" + Economie.f(gain) + "<#ffe9dc>, butin doublé : " + pct(chance(y)))));
        p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, .7f, 1.2f); avancer(p);
    }
    static String pct(double d) { return (d == Math.rint(d) ? "" + (long) d : ("" + d).replace('.', ',')) + " %"; }

    // ---------- quêtes ----------
    static String aujourdhui() { return LocalDate.now(ZoneId.of("Europe/Paris")).toString(); }
    /** Trois quêtes par jour, propres au joueur ; les plus avancées arrivent avec l'aventure. */
    List<Quete> duJour(UUID u) {
        Fiche f = fiche(u); String j = aujourdhui();
        if (!f.jour.startsWith(j)) {                       // le tirage est gardé pour toute la journée
            var l = new ArrayList<Integer>(); for (int k = 0; k < (f.etape >= 9 ? JOUR.size() : 5); k++) l.add(k);
            Collections.shuffle(l, new Random(u.hashCode() * 31L + j.hashCode())); f.jour = j + ":" + l.get(0) + "," + l.get(1) + "," + l.get(2); f.quetes = new int[3]; f.fait = new int[3]; f.sale = true;
        }
        var o = new ArrayList<Quete>(); for (String s : f.jour.substring(j.length() + 1).split(",")) o.add(JOUR.get(Math.clamp(Integer.parseInt(s), 0, JOUR.size() - 1))); return o;
    }
    void action(Player p, String type, int n) {
        UUID u = p.getUniqueId(); Fiche f = fiche(u); var l = duJour(u);
        for (int k = 0; k < 3; k++) {
            Quete q = l.get(k); if (f.fait[k] != 0 || !q.type.equals(type)) continue; f.quetes[k] = Math.min(q.but, f.quetes[k] + n); f.sale = true;
            if (f.quetes[k] >= q.but) { f.fait[k] = 1; boolean tout = f.fait[0] + f.fait[1] + f.fait[2] == 3; recompense(p, q.texte, q.gain + (tout ? BONUS : 0)); if (tout) Msg.ok(p, "Les 3 quêtes du jour sont finies : bonus de %s compris !", Economie.f(BONUS)); }
        }
        if (f.etape < AVENTURE.size() && AVENTURE.get(f.etape).type.equals(type)) { f.avance = Math.min(AVENTURE.get(f.etape).but, f.avance + n); f.sale = true; avancer(p); }
    }
    private void recompense(Player p, String texte, long gain) {
        fiche(p.getUniqueId()).sale = false; pl.eco.gagner(p.getUniqueId(), gain, ligne(p.getUniqueId()));
        Msg.ok(p, "<#8fdc7a>Quête réussie</#8fdc7a> : %s. <#ffd9a8>+%s</#ffd9a8>", texte, Economie.f(gain)); p.playSound(p, Sound.UI_TOAST_CHALLENGE_COMPLETE, .4f, 1.4f);
    }
    /** Avancée de l'étape en cours ; niveaux et améliorations se lisent directement. */
    int avance(UUID u) {
        Fiche f = fiche(u); if (f.etape >= AVENTURE.size()) return 0; Quete q = AVENTURE.get(f.etape); Ile i = pl.iles.de(u);
        int v = switch (q.type) { case "NIVEAU" -> i == null ? 0 : i.niveau; case "AMELIORATION" -> i == null ? 0 : i.ameliorations.values().stream().mapToInt(Integer::intValue).sum(); case "METIER" -> Arrays.stream(Metier.values()).mapToInt(m -> niveau(u, m)).max().orElse(0); default -> f.avance; };
        return Math.min(q.but, v);
    }
    void avancer(Player p) {
        UUID u = p.getUniqueId(); Fiche f = fiche(u);
        while (f.etape < AVENTURE.size() && avance(u) >= AVENTURE.get(f.etape).but) { Quete q = AVENTURE.get(f.etape); f.etape++; f.avance = 0; recompense(p, q.texte, q.gain); if (f.etape < AVENTURE.size()) Msg.ok(p, "Étape suivante : %s.", AVENTURE.get(f.etape).texte); else Msg.ok(p, "<#ff9fc0>Tu as terminé toute l'aventure, bravo !"); }
    }

    // ---------- stockage ----------
    private String[] ligne(UUID u) { return new String[]{"INSERT OR REPLACE INTO progres(uuid,json) VALUES(?,?)", u.toString(), gson.toJson(fiche(u))}; }
    private void sauverTout() { var l = new ArrayList<String[]>(); for (var e : fiches.entrySet()) if (e.getValue().sale) { e.getValue().sale = false; l.add(ligne(e.getKey())); } if (!l.isEmpty()) pl.iles.ensemble(l); }
    void fermer() { sauverTout(); Metiers.toutEcrire(); }
    @EventHandler public void depart(PlayerQuitEvent e) { sauverTout(); }
}
