package fr.nuagine.spawn;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayDeque;
import java.util.zip.GZIPInputStream;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.plugin.Plugin;

/**
 * Donne une fois le climat des cerisiers à tout le spawn : il y pleut, il n'y neige pas.
 * Le monde des îles garde sinon le climat naturel du terrain vide, parfois enneigé : World.setBiome ne fait rien, sans erreur, sur un morceau de monde non chargé.
 * Enlève aussi la neige et la glace déjà tombées ; le build n'en contient pas (la neige en bloc plein n'est pas touchée).
 */
final class Climat {
    private static final String VERSION = "1";
    /** Le joueur voit la pluie à une dizaine de blocs de lui et la couleur de l'herbe se mélange aux bords. */
    private static final int MARGE = 32, BAS = 40, HAUT = 200;
    private final Plugin pl; private final World w; private final Path fait; private final ArrayDeque<int[]> reste = new ArrayDeque<>(); private int neige, enCours;

    private Climat(Plugin pl, World w, Path fait) { this.pl = pl; this.w = w; this.fait = fait; }

    static void regler(Plugin pl, World w) {
        Path fait = pl.getDataFolder().toPath().resolve("climat.txt");
        try { if (Files.exists(fait) && Files.readString(fait).trim().equals(VERSION)) return; } catch (IOException e) { pl.getLogger().warning("climat.txt illisible, le climat est refait : " + e.getMessage()); }
        final int x0, z0, largeur, longueur;
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(pl.getResource("spawn.bin")))) { x0 = in.readInt(); in.readInt(); z0 = in.readInt(); largeur = in.readInt(); in.readInt(); longueur = in.readInt(); }
        catch (IOException e) { pl.getLogger().warning("Build illisible, climat non réglé : " + e.getMessage()); return; }
        Climat c = new Climat(pl, w, fait);
        for (int x = (x0 - MARGE) >> 4; x <= (x0 + largeur + MARGE) >> 4; x++) for (int z = (z0 - MARGE) >> 4; z <= (z0 + longueur + MARGE) >> 4; z++) c.reste.add(new int[]{x, z});
        for (int i = 0; i < 4; i++) c.suivant();
    }

    /** Un morceau à la fois, le suivant au tick d'après : le serveur ne ralentit pas. */
    private void suivant() {
        int[] q = reste.poll();
        if (q == null) { if (enCours == 0) finir(); return; }
        enCours++;
        w.getChunkAtAsync(q[0], q[1], true).whenComplete((c, e) -> {
            if (!pl.isEnabled()) return;
            Throwable t = e;
            if (t == null) try { regler(c); } catch (RuntimeException x) { t = x; }    // tout de suite : au tick suivant, le morceau peut déjà être déchargé
            if (t != null) { pl.getLogger().warning("Climat du spawn non réglé, nouvel essai au prochain démarrage : " + t); reste.clear(); return; }   // enCours reste au-dessus de 0 : rien n'est noté
            Bukkit.getScheduler().runTask(pl, () -> { enCours--; suivant(); });
        });
    }

    private void regler(Chunk c) {
        int X = c.getX() << 4, Z = c.getZ() << 4;
        for (int x = 0; x < 16; x += 4) for (int z = 0; z < 16; z += 4) for (int y = BAS; y < HAUT; y += 4) w.setBiome(X + x, y, Z + z, Biome.CHERRY_GROVE);
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            Block b = w.getHighestBlockAt(X + x, Z + z, HeightMap.WORLD_SURFACE);
            if (b.getType() == Material.SNOW) { b.setType(Material.AIR); neige++; }        // avec mise à jour : l'herbe dessous reverdit
            else if (b.getType() == Material.ICE) { b.setType(Material.WATER, false); neige++; }
        }
        w.refreshChunk(c.getX(), c.getZ());
    }

    private void finir() {
        try { Files.createDirectories(fait.getParent()); Files.writeString(fait, VERSION); } catch (IOException e) { pl.getLogger().warning("climat.txt non écrit : " + e.getMessage()); }
        pl.getLogger().info("Climat du spawn réglé, " + neige + " blocs de neige ou de glace enlevés.");
    }
}
