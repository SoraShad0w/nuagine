package fr.nuagine.spawn;

import java.io.*;
import java.nio.file.*;
import java.util.zip.GZIPInputStream;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/** Pose le grand spawn autour de 0,100,0 dans le monde des îles, un peu à chaque tick, puis le note dans pose.txt. Les personnages et les textes sont dans {@link Habitants}. */
public final class NuagineSpawn extends JavaPlugin {
    /** À augmenter quand le build change : le serveur le repose alors une fois. */
    private static final String BUILD = "4";
    private boolean encours;
    private Habitants habitants;

    @Override public void onEnable() {
        habitants = new Habitants(this);
        Path fait = getDataFolder().toPath().resolve("pose.txt");
        try { if (Files.exists(fait)) { String v = Files.readString(fait).trim(); if (v.equals("retire")) return; if (v.equals(BUILD)) { World w = monde(); if (w != null) { habitants.poser(w); Climat.regler(this, w); Etageres.remplir(this, w); } return; } } }
        catch (IOException e) { getLogger().warning("pose.txt illisible, rien n'est posé : " + e.getMessage()); return; }
        Bukkit.getScheduler().runTaskLater(this, () -> lancer(false), 40);
    }

    @Override public void onDisable() { habitants.retirer(); }
    private static World monde() { return Bukkit.getWorld(Bukkit.getPluginManager().getPlugin("Nuagine").getConfig().getString("monde", "nuagine_iles")); }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (a.length != 1 || !(a[0].equals("poser") || a[0].equals("retirer"))) return false;
        s.sendMessage(encours ? "Une construction est déjà en cours." : a[0].equals("poser") ? "Construction du grand spawn..." : "Retrait du grand spawn... Redémarre ensuite pour retrouver le spawn simple.");
        if (!encours) lancer(a[0].equals("retirer"));
        return true;
    }

    private void lancer(boolean retirer) {
        World w = monde();
        if (w == null) { getLogger().severe("Monde des îles introuvable, rien n'est posé."); return; }
        final int x0, y0, z0, W, H, L; final BlockData[] pal; final byte[] d;
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(getResource("spawn.bin")))) {
            x0 = in.readInt(); y0 = in.readInt(); z0 = in.readInt(); W = in.readInt(); H = in.readInt(); L = in.readInt();
            pal = new BlockData[in.readInt()];
            for (int i = 0; i < pal.length; i++) pal[i] = Bukkit.createBlockData(in.readUTF());
            d = in.readAllBytes();
        } catch (IOException | IllegalArgumentException e) { getLogger().severe("Build illisible, rien n'est posé : " + e.getMessage()); return; }
        final boolean nuage = Bukkit.getPluginManager().isPluginEnabled("NuagineNuage");
        encours = true; habitants.retirer(); long debut = System.currentTimeMillis(); BlockData air = Material.AIR.createBlockData();
        getLogger().info(retirer ? "Retrait du grand spawn..." : "Construction du grand spawn...");
        for (int x = x0 >> 4; x <= (x0 + W - 1) >> 4; x++) for (int z = z0 >> 4; z <= (z0 + L - 1) >> 4; z++) w.addPluginChunkTicket(x, z, this);
        new BukkitRunnable() {
            int o = 0, i = 0, n = 0; final int total = W * H * L;
            @Override public void run() {
                long fin = System.nanoTime() + 25_000_000L;
                while (i < total) {
                    int v = 0, k = 0, b; do { b = d[o++]; v |= (b & 127) << k; k += 7; } while (b < 0);
                    BlockData t = retirer ? air : pal[v]; Block c = w.getBlockAt(x0 + i % W, y0 + i / (W * L), z0 + i / W % L); i++;
                    if (nuage && pal[v].getMaterial().isAir() && c.getZ() >= 43 && Math.abs(c.getX()) <= 45) continue;   // la passerelle du Grand Nuage passe là
                    if (!c.getBlockData().equals(t)) { c.setBlockData(t, false); n++; }
                    if ((i & 255) == 0 && System.nanoTime() > fin) return;
                }
                cancel(); encours = false; w.save(true); w.removePluginChunkTickets(NuagineSpawn.this);   // enregistré avant d'être noté fait : une coupure ne laisse pas un spawn incomplet
                try { Files.createDirectories(getDataFolder().toPath()); Files.writeString(getDataFolder().toPath().resolve("pose.txt"), retirer ? "retire" : BUILD); }
                catch (IOException e) { getLogger().warning("pose.txt non écrit : " + e.getMessage()); }
                if (!retirer) for (Player p : w.getPlayers()) { Location q = p.getLocation(); if (q.getX() >= x0 && q.getX() < x0 + W && q.getZ() >= z0 && q.getZ() < z0 + L) p.teleport(new Location(w, .5, 101, 12.5, 180, 0)); }
                if (nuage && Bukkit.getPluginManager().isPluginEnabled("NuagineNuage")) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "nuage admin redessiner");   // là où les deux décors se touchent
                if (!retirer) { habitants.poser(w); Climat.regler(NuagineSpawn.this, w); Etageres.remplir(NuagineSpawn.this, w); }
                getLogger().info((retirer ? "Grand spawn retiré : " : "Grand spawn posé : ") + n + " blocs en " + (System.currentTimeMillis() - debut) / 1000 + " s.");
            }
        }.runTaskTimer(this, 1, 1);
    }
}
