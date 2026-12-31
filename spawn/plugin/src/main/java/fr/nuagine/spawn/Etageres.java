package fr.nuagine.spawn;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.bukkit.*;
import org.bukkit.block.Shelf;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** Remplit les étagères des quatre bâtiments : etageres.txt, écrit par spawn.py (x y z puis trois objets). À chaque démarrage, seulement ce qui diffère. */
final class Etageres {
    private Etageres() {}

    static void remplir(Plugin pl, World w) {
        try (var r = new BufferedReader(new InputStreamReader(pl.getResource("etageres.txt"), StandardCharsets.UTF_8))) {
            for (String l; (l = r.readLine()) != null; ) {
                if (l.isBlank() || l.startsWith("#")) continue;
                String[] m = l.split(" "); int x = Integer.parseInt(m[0]), y = Integer.parseInt(m[1]), z = Integer.parseInt(m[2]);
                w.getChunkAtAsync(x >> 4, z >> 4).thenAccept(c -> { if (pl.isEnabled() && w.getBlockAt(x, y, z).getState(false) instanceof Shelf s) for (int i = 0; i < 3 && i + 3 < m.length; i++) poser(s, i, m[i + 3]); });
            }
        } catch (IOException | NumberFormatException e) { pl.getLogger().warning("Étagères non remplies : " + e.getMessage()); }
    }
    private static void poser(Shelf s, int i, String nom) {
        Material o = Material.getMaterial(nom); if (o == null) return;
        ItemStack ici = s.getInventory().getItem(i); if (ici == null || ici.getType() != o || ici.getAmount() != 1) s.getInventory().setItem(i, new ItemStack(o));
    }
}
