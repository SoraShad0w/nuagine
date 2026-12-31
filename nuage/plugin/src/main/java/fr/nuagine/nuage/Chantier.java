package fr.nuagine.nuage;

import java.io.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.zip.GZIPInputStream;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.*;

/** Met le nuage dans l'état voulu : chaque bloc a un ou plusieurs moments d'apparition (voir nuage.py). */
final class Chantier {
    private record Bloc(int x, int y, int z, int[] moments, BlockData[] etats) {
        /** Le dernier état dont le moment est passé, ou rien si le bloc n'est pas encore concerné. */
        BlockData a(int t) { BlockData d = null; for (int i = 0; i < moments.length && moments[i] <= t; i++) d = etats[i]; return d; }
    }
    private final Plugin pl; private final World w; private final List<Bloc> blocs = new ArrayList<>(); private final Set<Long> chunks = new LinkedHashSet<>();
    private BukkitTask tache; private int tour;

    Chantier(Plugin pl, World w) throws IOException {
        this.pl = pl; this.w = w;
        try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Objects.requireNonNull(pl.getResource("nuage.bin")))))) {
            var pal = new BlockData[in.readInt()]; for (int i = 0; i < pal.length; i++) pal[i] = Bukkit.createBlockData(in.readUTF());
            int n = in.readInt(), px = 0, py = 0, pz = 0; var m = new ArrayList<Integer>(); var e = new ArrayList<BlockData>();
            for (int i = 0; i <= n; i++) {
                int x = 0, y = 0, z = 0, t = 0, b = 0; if (i < n) { x = in.readShort(); y = in.readShort(); z = in.readShort(); t = in.readShort(); b = in.readUnsignedShort(); }
                if (!m.isEmpty() && (i == n || x != px || y != py || z != pz)) {
                    blocs.add(new Bloc(px, py, pz, m.stream().mapToInt(q -> q).toArray(), e.toArray(BlockData[]::new))); chunks.add(Chunk.getChunkKey(px >> 4, pz >> 4)); m.clear(); e.clear();
                }
                px = x; py = y; pz = z; m.add(t); e.add(b < pal.length ? pal[b] : null);
            }
        }
        blocs.sort(Comparator.comparingInt((Bloc b) -> b.moments[b.moments.length - 1]).thenComparingInt(b -> b.y));
    }

    /** Compare tout le nuage au moment t et corrige ce qui diffère, 3 ms par tick au plus. */
    void vers(int t, Runnable fini) {
        if (tache != null) tache.cancel(); int moi = ++tour;
        for (long c : chunks) w.addPluginChunkTicket((int) c, (int) (c >> 32), pl);
        CompletableFuture.allOf(chunks.stream().map(c -> w.getChunkAtAsync((int) (long) c, (int) (c >> 32), true)).toArray(CompletableFuture[]::new)).thenRun(() -> {
            if (moi != tour || !pl.isEnabled()) return;
            tache = new BukkitRunnable() { int i = 0, n = 0; @Override public void run() {
                long fin = System.nanoTime() + 3_000_000L;
                while (i < blocs.size()) {
                    Bloc b = blocs.get(i++); BlockData d = b.a(t); if (d == null) d = Material.AIR.createBlockData();
                    var ici = w.getBlockAt(b.x, b.y, b.z);
                    if (!ici.getBlockData().equals(d)) { ici.setBlockData(d, false); n++; }
                    if ((i & 63) == 0 && System.nanoTime() > fin) return;
                }
                cancel(); tache = null; w.removePluginChunkTickets(pl);
                for (Player p : w.getPlayers()) if (dedans(p.getLocation()) && (p.getEyeLocation().getBlock().isSolid() || p.getLocation().getBlock().getType().isOccluding())) p.teleportAsync(NuagineNuage.arrivee(w));
                if (n > 0) pl.getLogger().info("Nuage au moment " + t + " : " + n + " blocs changés.");
                if (fini != null) fini.run();
            }}.runTaskTimer(pl, 1, 1);
        });
    }
    static boolean dedans(Location l) { return Math.abs(l.getX()) < 45 && l.getZ() > 44 && l.getZ() < 130 && l.getY() > 60 && l.getY() < 160; }
}
