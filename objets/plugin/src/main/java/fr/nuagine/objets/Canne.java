package fr.nuagine.objets;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.*;
import org.bukkit.util.Vector;

/** Pêche normalement. En ramenant le fil, attire aussi les objets au sol autour du bouchon. */
final class Canne implements Listener {
    private final Jeu jeu; private final Map<UUID, Integer> dernier = new HashMap<>();
    Canne(Jeu jeu) { this.jeu = jeu; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void ramener(PlayerFishEvent e) {
        switch (e.getState()) { case REEL_IN, IN_GROUND, CAUGHT_FISH, CAUGHT_ENTITY -> { } default -> { return; } }
        Player p = e.getPlayer(); EquipmentSlot main = e.getHand(); if (main == null || p.getGameMode() != GameMode.SURVIVAL) return; ItemStack o = p.getInventory().getItem(main); if (!Objets.est(o, "canne") || Outils.reste(o) < 1) return;
        int t = Bukkit.getCurrentTick(); if (t - dernier.getOrDefault(p.getUniqueId(), -99) < 20) return; Location h = e.getHook().getLocation(); if (!Outils.chezLui(jeu, p, h)) return; dernier.put(p.getUniqueId(), t);
        double r = Math.clamp(jeu.cfg.getDouble("canne.rayon", 5), 1, 8); int max = Math.clamp(jeu.cfg.getInt("canne.piles", 32), 1, 64); var l = new ArrayList<Item>();
        for (Item i : h.getNearbyEntitiesByType(Item.class, r)) if (i != e.getCaught() && libre(p, i)) l.add(i);
        if (l.isEmpty()) return; l.sort(Comparator.comparingDouble(i -> i.getLocation().distanceSquared(h))); if (l.size() > max) l.subList(max, l.size()).clear();
        for (Item i : l) { Vector d = p.getLocation().toVector().subtract(i.getLocation().toVector()); i.setVelocity(new Vector(d.getX() * .1, d.getY() * .1 + Math.sqrt(d.length()) * .08, d.getZ() * .1)); Outils.petales(jeu, i.getLocation()); }
        // le jeu n'use pas la canne quand rien n'est au bout du fil
        String n = Outils.numero(o); if (e.getState() == PlayerFishEvent.State.REEL_IN) Bukkit.getScheduler().runTask(jeu.pl, () -> Outils.user(jeu, p, n));
        // ce qui s'est coincé en route finit aux pieds du joueur
        Bukkit.getScheduler().runTaskLater(jeu.pl, () -> { if (!p.isOnline() || p.isDead() || !Outils.chezLui(jeu, p, p.getLocation())) return; for (Item i : l) if (i.isValid() && libre(p, i) && i.getLocation().distanceSquared(p.getLocation()) > 2) { i.setVelocity(new Vector()); i.teleport(p.getLocation()); } }, 30);
    }
    /** Jamais l'objet réservé à quelqu'un, qu'un autre vient de jeter, ou qu'un plugin interdit de ramasser. */
    private boolean libre(Player p, Item i) {
        if (!i.canPlayerPickup() || i.getPickupDelay() > 200 || i.getOwner() != null && !i.getOwner().equals(p.getUniqueId())) return false;
        return (i.getThrower() == null || i.getThrower().equals(p.getUniqueId()) || i.getTicksLived() >= 200) && Outils.chezLui(jeu, p, i.getLocation());
    }
    @EventHandler public void depart(org.bukkit.event.player.PlayerQuitEvent e) { dernier.remove(e.getPlayer().getUniqueId()); }
}
