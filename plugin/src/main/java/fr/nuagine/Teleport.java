package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.*;

final class Teleport {
    private final Nuagine pl; private final Map<UUID, BukkitTask> encours = new HashMap<>();
    Teleport(Nuagine pl) { this.pl = pl; }

    void direct(Player p, Location l) {
        annuler(p); if (p.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu) p.closeInventory(); p.leaveVehicle();
        Location s = sur(l);
        p.setFallDistance(0); p.setVelocity(new org.bukkit.util.Vector());
        p.teleportAsync(s, PlayerTeleportEvent.TeleportCause.PLUGIN).thenAccept(ok -> { if (ok) { p.setFallDistance(0); p.playSound(p, Sound.ENTITY_ENDERMAN_TELEPORT, .4f, 1.5f); } });
    }
    /** Avec attente : bouger annule. */
    void vers(Player p, Location l) {
        annuler(p); int s = p.hasPermission("nuagine.admin") ? 0 : pl.cfg("teleportation");
        if (s <= 0) { direct(p, l); return; }
        Location d = p.getLocation();
        encours.put(p.getUniqueId(), new BukkitRunnable() { int n = s; @Override public void run() {
            if (!p.isOnline()) { annuler(p); return; }
            if (p.getWorld() != d.getWorld() || p.getLocation().distanceSquared(d) > .5) { annuler(p); p.sendActionBar(Msg.mm("<#ff8a80>Téléportation annulée : tu as bougé.")); return; }
            if (n == 0) { direct(p, l); return; }
            p.sendActionBar(Msg.mm("<#ffe9dc>Téléportation dans <#ff9fc0>%s</#ff9fc0>...", n)); p.playSound(p, Sound.BLOCK_NOTE_BLOCK_HAT, .5f, 1.4f); n--;
        }}.runTaskTimer(pl, 0, 20));
    }
    void annuler(Player p) { var t = encours.remove(p.getUniqueId()); if (t != null) t.cancel(); }

    /** Cherche un appui dans la colonne ; pose un bloc de secours s'il n'y a que du vide. */
    private Location sur(Location l) {
        World w = l.getWorld(); int x = l.getBlockX(), z = l.getBlockZ(), y = l.getBlockY();
        for (int d = 0; d < 60; d++) for (int s : new int[]{y - d, y + d}) {
            if (s <= w.getMinHeight() + 1 || s >= w.getMaxHeight() - 2) continue;
            var sol = w.getBlockAt(x, s - 1, z); var ici = w.getBlockAt(x, s, z);
            boolean appui = sol.isSolid() && sol.getType() != Material.MAGMA_BLOCK && sol.getType() != Material.CACTUS || ici.isSolid() && ici.getBoundingBox().getHeight() < .9 && sol.isSolid();
            if (appui && ici.getBoundingBox().getHeight() < .9 && !ici.isLiquid() && w.getBlockAt(x, s + 1, z).isPassable() && !w.getBlockAt(x, s + 1, z).isLiquid() && ici.getType() != Material.FIRE) {
                Location r = l.clone(); if (d > 0) r.setY(s); return r;
            }
        }
        w.getBlockAt(x, y - 1, z).setType(Material.CHERRY_PLANKS); w.getBlockAt(x, y, z).setType(Material.AIR); w.getBlockAt(x, y + 1, z).setType(Material.AIR);
        return l;
    }
}
