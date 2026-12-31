package fr.nuagine.niveaux;

import com.google.gson.Gson;
import fr.nuagine.api.*;
import java.util.*;
import java.util.concurrent.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/** Niveau des îles : compte les blocs sans ralentir le jeu (quelques morceaux par tick, le reste hors du thread principal), et classement. */
public final class NuagineNiveaux extends JavaPlugin implements Listener {
    /** Dernier calcul d'une île, avec ses blocs les plus précieux. */
    static final class Compte { long points; Map<String, Integer> blocs = new LinkedHashMap<>(); }

    Api api; private Donnees donnees; private Menus menus; private final Gson gson = new Gson();
    private final Map<Integer, Compte> comptes = new HashMap<>(); private final Set<Integer> encours = new HashSet<>(); private final Map<Integer, Long> dernier = new HashMap<>();
    private final Map<Material, Integer> valeurs = new EnumMap<>(Material.class); int maximum; private int autres; private double facteur, puissance;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> comptes.put(Integer.parseInt(k), gson.fromJson(v, Compte.class)));
        saveDefaultConfig(); charger(); menus = new Menus(this); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "niveau", new Bouton("Niveau de l'île", Material.EXPERIENCE_BOTTLE, p -> List.of(Textes.CLIC + "voir le détail"), menus::niveau));
        api.brancher(this, "classement", new Bouton("Classement des îles", Material.GOLD_BLOCK, p -> List.of(Textes.CLIC + "ouvrir"), menus::classement));
        api.fournir(this, "RANG", u -> { IleInfo i = api.ile(u); return i == null ? 0 : rang(i); });
        api.commandeIle(this, "niveau", (p, a) -> menus.niveau(p));
        // les îles des joueurs connectés sont recomptées toutes les 10 minutes, pour un classement honnête
        getServer().getScheduler().runTaskTimer(this, () -> {
            var l = new LinkedHashMap<Integer, IleInfo>(); for (Player p : Bukkit.getOnlinePlayers()) { IleInfo i = api.ile(p.getUniqueId()); if (i != null && i.prete()) l.put(i.id(), i); }
            int k = 0; for (IleInfo i : l.values()) getServer().getScheduler().runTaskLater(this, () -> calculer(i, null), 100L * k++);
        }, 12_000, 12_000);
    }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { if (s instanceof Player p) menus.classement(p); else s.sendMessage("Commande réservée aux joueurs."); return true; }
    @EventHandler public void recharger(RechargerEvent e) { reloadConfig(); charger(); }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { rangs = null; if (comptes.remove(e.id()) != null) donnees.ecrire(donnees.ligne("" + e.id(), null)); }

    private void charger() {
        var y = getConfig(); valeurs.clear();
        for (String s : y.getStringList("blocs")) try { String[] m = s.trim().split("\\s+"); valeurs.put(Objects.requireNonNull(Material.matchMaterial(m[0])), Math.max(0, Integer.parseInt(m[1]))); } catch (RuntimeException e) { getLogger().warning("config.yml, bloc ignoré : " + s); }
        autres = Math.max(0, y.getInt("autres", 1)); maximum = Math.max(1, y.getInt("maximum", 2000)); facteur = Math.max(1, y.getDouble("facteur", 40)); puissance = Math.max(.5, y.getDouble("puissance", 1.6));
    }

    // ---------- règles ----------
    long pointsPour(int n) { return Math.round(facteur * Math.pow(n, puissance)); }
    int niveauPour(long pts) { int n = 0; while (n < 100_000 && pointsPour(n + 1) <= pts) n++; return n; }
    int vaut(Material m) { Integer v = valeurs.get(m); return v != null ? v : m.isOccluding() ? autres : 0; }
    Compte compte(IleInfo i) { return comptes.getOrDefault(i.id(), new Compte()); }
    /** Meilleure île d'abord. */
    List<IleInfo> classement() { var l = new ArrayList<>(api.iles()); l.removeIf(i -> compte(i).points <= 0); l.sort(Comparator.comparingLong((IleInfo i) -> compte(i).points).reversed().thenComparingInt(IleInfo::id)); return l; }

    private Map<Integer, Integer> rangs;      // place de chaque île, refaite seulement quand le classement a pu changer
    /** Place au classement à partir de 1, ou 0 si l'île n'est pas classée. */
    int rang(IleInfo i) { if (rangs == null) { rangs = new HashMap<>(); for (IleInfo x : classement()) rangs.put(x.id(), rangs.size() + 1); } return rangs.getOrDefault(i.id(), 0); }

    // ---------- calcul ----------
    void demander(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); if (i == null || !i.prete()) { Textes.non(p, "Tu n'as pas encore d'île."); return; }
        long s = (dernier.getOrDefault(i.id(), 0L) + 30_000 - System.currentTimeMillis() + 999) / 1000; if (s > 0) { Textes.non(p, "Attends encore %s s avant de recalculer.", s); return; }
        Textes.ok(p, "Je compte les blocs de ton île..."); calculer(i, p);
    }
    private void calculer(IleInfo i, Player demandeur) {
        if (!i.existe() || !encours.add(i.id())) return; dernier.put(i.id(), System.currentTimeMillis()); World w = api.monde();
        int d = i.taille() / 2, x0 = i.centreX() - d, z0 = i.centreZ() - d, x1 = i.centreX() + d - 1, z1 = i.centreZ() + d - 1;
        var f = new ArrayDeque<int[]>(); var total = new ConcurrentHashMap<Material, Integer>(); var taches = new ArrayList<CompletableFuture<?>>();
        for (int x = x0 >> 4; x <= x1 >> 4; x++) for (int z = z0 >> 4; z <= z1 >> 4; z++) f.add(new int[]{x, z});
        new BukkitRunnable() { @Override public void run() {
            int[] q; int vus = 0;
            while (vus < 8 && (q = f.poll()) != null) {
                if (!w.isChunkGenerated(q[0], q[1])) continue; vus++;
                taches.add(w.getChunkAtAsync(q[0], q[1], false).thenCompose(c -> { if (c == null) return CompletableFuture.completedFuture(null); var s = c.getChunkSnapshot(false, false, false); return CompletableFuture.runAsync(() -> compter(w, s, x0, z0, x1, z1, total)); }));
            }
            if (!f.isEmpty()) return; cancel();
            CompletableFuture.allOf(taches.toArray(CompletableFuture[]::new)).whenComplete((v, e) -> { if (isEnabled()) Bukkit.getScheduler().runTask(NuagineNiveaux.this, () -> { encours.remove(i.id()); if (e != null) getLogger().warning("Niveau de l'île " + i.id() + " non calculé : " + e); else if (i.existe()) finir(i, total, demandeur); }); });
        }}.runTaskTimer(this, 1, 1);
    }
    private static void compter(World w, ChunkSnapshot s, int x0, int z0, int x1, int z1, Map<Material, Integer> total) {
        var m = new EnumMap<Material, Integer>(Material.class); int bas = w.getMinHeight(), haut = w.getMaxHeight();
        for (int n = 0; n < (haut - bas) / 16; n++) {
            if (s.isSectionEmpty(n)) continue; int b = bas + n * 16;
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { int bx = s.getX() * 16 + x, bz = s.getZ() * 16 + z; if (bx < x0 || bx > x1 || bz < z0 || bz > z1) continue; for (int y = b; y < b + 16; y++) { Material t = s.getBlockType(x, y, z); if (!t.isAir()) m.merge(t, 1, Integer::sum); } }
        }
        m.forEach((k, v) -> total.merge(k, v, Integer::sum));
    }
    long total(Material m, int n) { return (long) vaut(m) * Math.min(n, maximum); }
    private void finir(IleInfo i, Map<Material, Integer> total, Player p) {
        var c = new Compte(); var l = new ArrayList<>(total.entrySet()); l.removeIf(e -> total(e.getKey(), e.getValue()) <= 0);
        l.sort(Comparator.comparingLong((Map.Entry<Material, Integer> e) -> total(e.getKey(), e.getValue())).reversed().thenComparing(Map.Entry::getKey));
        for (var e : l) { c.points += total(e.getKey(), e.getValue()); if (c.blocs.size() < 36) c.blocs.put(e.getKey().name(), e.getValue()); }
        comptes.put(i.id(), c); rangs = null; donnees.ecrire(donnees.ligne("" + i.id(), gson.toJson(c))); int avant = i.niveau(), n = niveauPour(c.points);
        if (n > avant) i.annoncer("Ton île passe au <#ff9fc0>niveau %s</#ff9fc0> !", n); else if (p != null && p.isOnline()) Textes.ok(p, "Ton île est au <#ff9fc0>niveau %s</#ff9fc0>.", n);
        i.niveau(n); if (p != null && p.isOnline() && Menus.NIVEAU.equals(api.ouvert(p))) menus.niveau(p);
    }
}
