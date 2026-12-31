package fr.nuagine;

import java.util.*;
import java.util.concurrent.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

/** Niveau des îles : compte les blocs sans ralentir le jeu, quelques morceaux par tick, le reste hors du thread principal. */
final class Niveaux implements Listener {
    private final Nuagine pl; private final Set<Integer> encours = new HashSet<>(); private final Map<Integer, Long> dernier = new HashMap<>();
    Niveaux(Nuagine pl) {
        this.pl = pl;          // les îles des joueurs connectés sont recomptées régulièrement, pour un classement honnête
        Bukkit.getScheduler().runTaskTimer(pl, () -> { var l = new LinkedHashSet<Ile>(); for (Player p : Bukkit.getOnlinePlayers()) { Ile i = pl.iles.de(p); if (i != null && i.ay != 0) l.add(i); } int k = 0; for (Ile i : l) Bukkit.getScheduler().runTaskLater(pl, () -> calculer(i, null), 100L * k++); }, 12_000, 12_000);
    }
    /** Classement, meilleure île d'abord. */
    List<Ile> classement() { var l = new ArrayList<>(pl.iles.toutes()); l.removeIf(i -> i.points <= 0); l.sort(Comparator.comparingLong((Ile i) -> i.points).reversed().thenComparingInt(i -> i.id)); return l; }

    void demander(Player p) {
        Ile i = pl.iles.de(p); if (i == null || i.ay == 0) { Msg.non(p, "Tu n'as pas encore d'île."); return; }
        long s = (dernier.getOrDefault(i.id, 0L) + 30_000 - System.currentTimeMillis() + 999) / 1000; if (s > 0) { Msg.non(p, "Attends encore %s s avant de recalculer.", s); return; }
        Msg.ok(p, "Je compte les blocs de ton île..."); calculer(i, p);
    }
    void calculer(Ile i, Player demandeur) {
        if (!pl.iles.existe(i) || !encours.add(i.id)) return; dernier.put(i.id, System.currentTimeMillis());
        int d = i.taille / 2, x0 = i.x - d, z0 = i.z - d, x1 = i.x + d - 1, z1 = i.z + d - 1; var f = new ArrayDeque<int[]>(); var total = new ConcurrentHashMap<Material, Integer>(); var taches = new ArrayList<CompletableFuture<?>>();
        for (int x = x0 >> 4; x <= x1 >> 4; x++) for (int z = z0 >> 4; z <= z1 >> 4; z++) f.add(new int[]{x, z});
        new BukkitRunnable() { @Override public void run() {
            int[] q; int vus = 0;
            while (vus < 8 && (q = f.poll()) != null) {
                if (!pl.monde.isChunkGenerated(q[0], q[1])) continue; vus++; int cx = q[0], cz = q[1];
                taches.add(pl.monde.getChunkAtAsync(cx, cz, false).thenCompose(c -> { if (c == null) return CompletableFuture.completedFuture(null); var s = c.getChunkSnapshot(false, false, false); return CompletableFuture.runAsync(() -> compter(s, x0, z0, x1, z1, total)); }));
            }
            if (!f.isEmpty()) return; cancel();
            CompletableFuture.allOf(taches.toArray(CompletableFuture[]::new)).whenComplete((v, e) -> { if (pl.isEnabled()) Bukkit.getScheduler().runTask(pl, () -> { encours.remove(i.id); if (e != null) pl.getLogger().warning("Niveau de l'île " + i.id + " non calculé : " + e); else if (pl.iles.existe(i)) finir(i, total, demandeur); }); });
        }}.runTaskTimer(pl, 1, 1);
    }
    private void compter(ChunkSnapshot s, int x0, int z0, int x1, int z1, Map<Material, Integer> total) {
        var m = new EnumMap<Material, Integer>(Material.class); int bas = pl.monde.getMinHeight(), haut = pl.monde.getMaxHeight();
        for (int n = 0; n < (haut - bas) / 16; n++) {
            if (s.isSectionEmpty(n)) continue; int b = bas + n * 16;
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { int bx = s.getX() * 16 + x, bz = s.getZ() * 16 + z; if (bx < x0 || bx > x1 || bz < z0 || bz > z1) continue; for (int y = b; y < b + 16; y++) { Material t = s.getBlockType(x, y, z); if (!t.isAir()) m.merge(t, 1, Integer::sum); } }
        }
        m.forEach((k, v) -> total.merge(k, v, Integer::sum));
    }
    int vaut(Material m) { Integer v = pl.prog.points.get(m); return v != null ? v : m.isOccluding() ? pl.prog.autres : 0; }
    private void finir(Ile i, Map<Material, Integer> total, Player p) {
        long pts = 0; var l = new ArrayList<Map.Entry<Material, Integer>>(); for (var e : total.entrySet()) { long v = (long) vaut(e.getKey()) * Math.min(e.getValue(), pl.prog.maximum); if (v > 0) { pts += v; l.add(e); } }
        l.sort(Comparator.comparingLong((Map.Entry<Material, Integer> e) -> (long) vaut(e.getKey()) * Math.min(e.getValue(), pl.prog.maximum)).reversed()); i.blocs.clear(); for (var e : l.subList(0, Math.min(36, l.size()))) i.blocs.put(e.getKey().name(), e.getValue());
        int a = i.niveau; i.points = pts; i.niveau = pl.prog.niveauPour(pts); pl.iles.sauver(i);
        if (i.niveau > a) pl.iles.annoncer(i, "Ton île passe au <#ff9fc0>niveau %s</#ff9fc0> !", i.niveau); else if (p != null && p.isOnline()) Msg.ok(p, "Ton île est au <#ff9fc0>niveau %s</#ff9fc0>.", i.niveau);
        for (UUID u : i.tous()) { Player j = Bukkit.getPlayer(u); if (j != null) pl.prog.avancer(j); }
        if (p != null && p.isOnline() && p.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu m && m.fond.equals("niveau")) MenusProg.niveau(pl, p);
    }
}
