package fr.nuagine.spawn;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.zip.GZIPInputStream;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.plugin.Plugin;

/**
 * Donne une fois le climat des cerisiers à tout le spawn : il y pleut, il n'y neige pas.
 * Le monde des îles garde sinon le climat naturel du terrain vide, parfois enneigé : World.setBiome ne fait rien, sans erreur, sur un morceau de monde non chargé.
 * Enlève aussi, une seule fois, la neige en couche et la glace tombées sur le spawn, qui n'en contient pas. Jamais sur le Grand Nuage : sa neige fait partie du décor.
 * Les îles des joueurs commencent à 512 blocs : hors de portée.
 */
final class Climat {
    private static final String VERSION = "1";
    /** Le joueur voit la pluie à une dizaine de blocs de lui et la couleur de l'herbe se mélange aux bords. */
    private static final int MARGE = 32, BAS = 40, HAUT = 200;
    /** Le Grand Nuage touche le spawn au sud : x de -45 à 45, z de 44 à 130 (Chantier.dedans). Même climat, sinon il y neigerait sur une moitié. */
    private static final int NUAGE_X = 45, NUAGE_Z0 = 44, NUAGE_Z = 130;
    private final Plugin pl; private final World w; private final Path fait; private final ArrayDeque<int[]> reste = new ArrayDeque<>(); private int neige, enCours; private boolean perdu;
    private int x0, z0, largeur, longueur;      // le build du spawn

    private Climat(Plugin pl, World w, Path fait) { this.pl = pl; this.w = w; this.fait = fait; }

    static void regler(Plugin pl, World w) {
        Path fait = pl.getDataFolder().toPath().resolve("climat.txt");
        boolean note = false; try { note = Files.exists(fait) && Files.readString(fait).trim().equals(VERSION); } catch (IOException e) { pl.getLogger().warning("climat.txt illisible, le climat est refait : " + e.getMessage()); }
        Climat c = new Climat(pl, w, fait);
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(pl.getResource("spawn.bin")))) { c.x0 = in.readInt(); in.readInt(); c.z0 = in.readInt(); c.largeur = in.readInt(); in.readInt(); c.longueur = in.readInt(); }
        catch (IOException e) { pl.getLogger().warning("Build illisible, climat non réglé : " + e.getMessage()); return; }
        for (int x = (c.x0 - MARGE) >> 4; x <= (c.x0 + c.largeur + MARGE) >> 4; x++) for (int z = (c.z0 - MARGE) >> 4; z <= (c.z0 + c.longueur + MARGE) >> 4; z++) c.reste.add(new int[]{x, z});
        for (int x = -NUAGE_X - MARGE >> 4; x <= NUAGE_X + MARGE >> 4; x++) for (int z = ((c.z0 + c.longueur + MARGE) >> 4) + 1; z <= NUAGE_Z + MARGE >> 4; z++) c.reste.add(new int[]{x, z});
        if (note) c.verifier(); else c.lancer();
    }
    private void lancer() { for (int i = 0; i < 4; i++) suivant(); }

    /** Déjà noté fait : à chaque démarrage, regarde cinq endroits (milieu et bouts du spawn, Grand Nuage). Si l'un a perdu son climat, tout est refait. */
    private void verifier() {
        int[][] p = {{0, 0}, {x0 + 8, 0}, {x0 + largeur - 8, 0}, {0, z0 + 8}, {0, 100}}; var ici = new ArrayList<CompletableFuture<Chunk>>(); for (int[] q : p) ici.add(w.getChunkAtAsync(q[0] >> 4, q[1] >> 4, true));
        for (int i = 0; i < p.length; i++) { int[] q = p[i]; ici.set(i, ici.get(i).thenApply(c -> { if (w.getBiome(q[0], 100, q[1]) != Biome.CHERRY_GROVE) perdu = true; return c; })); }
        CompletableFuture.allOf(ici.toArray(CompletableFuture[]::new)).thenRun(() -> { if (perdu && pl.isEnabled()) { pl.getLogger().warning("Le climat du spawn a été perdu, il est refait."); lancer(); } });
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
            if (!nettoyer(X + x, Z + z)) continue;
            Block b = w.getHighestBlockAt(X + x, Z + z, HeightMap.WORLD_SURFACE);
            if (b.getType() == Material.SNOW) { b.setType(Material.AIR); neige++; }        // avec mise à jour : l'herbe dessous reverdit
            else if (b.getType() == Material.ICE) { b.setType(Material.WATER, false); neige++; }
        }
        w.refreshChunk(c.getX(), c.getZ());
    }

    private boolean nettoyer(int x, int z) { return x >= x0 && x < x0 + largeur && z >= z0 && z < z0 + longueur && !(Math.abs(x) <= NUAGE_X && z >= NUAGE_Z0); }

    private void finir() {
        w.save(true);   // d'abord le monde, attendu jusqu'au disque : une coupure entre les deux ferait croire que c'est fait
        try { Files.createDirectories(fait.getParent()); Files.writeString(fait, VERSION); } catch (IOException e) { pl.getLogger().warning("climat.txt non écrit : " + e.getMessage()); }
        pl.getLogger().info("Climat du spawn réglé, " + neige + " blocs de neige ou de glace enlevés.");
    }
}
