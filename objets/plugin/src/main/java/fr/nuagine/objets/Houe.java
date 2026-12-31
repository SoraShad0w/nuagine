package fr.nuagine.objets;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;

/** Clic droit sur une culture mûre : récoltée par la casse normale du jeu, puis replantée avec une graine de la récolte. */
final class Houe implements Listener {
    private static final Map<Material, Material> GRAINES = Map.of(Material.WHEAT, Material.WHEAT_SEEDS, Material.CARROTS, Material.CARROT, Material.POTATOES, Material.POTATO, Material.BEETROOTS, Material.BEETROOT_SEEDS, Material.NETHER_WART, Material.NETHER_WART);
    private final Jeu jeu; private final Map<UUID, Integer> dernier = new HashMap<>(); private Block encours; private Material graine; private boolean prise;
    Houe(Jeu jeu) { this.jeu = jeu; }

    @EventHandler(priority = EventPriority.HIGH) public void recolter(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getHand() != EquipmentSlot.HAND || e.useInteractedBlock() == Event.Result.DENY || e.useItemInHand() == Event.Result.DENY || !Objets.est(e.getItem(), "houe")) return;
        Block b = e.getClickedBlock(); Player p = e.getPlayer(); Material t = b.getType(), g = GRAINES.get(t); if (g == null || p.getGameMode() != GameMode.SURVIVAL || Outils.reste(e.getItem()) < 1 || !Outils.chezLui(jeu, p, b.getLocation())) return;
        if (!(b.getBlockData() instanceof Ageable a) || a.getAge() < a.getMaximumAge()) return; e.setCancelled(true);
        int n = Bukkit.getCurrentTick(); if (n - dernier.getOrDefault(p.getUniqueId(), -99) < Math.max(4, jeu.cfg.getInt("houe.rythme", 10))) return; dernier.put(p.getUniqueId(), n);
        String numero = Outils.numero(e.getItem()); boolean ok; encours = b; graine = g; prise = false; try { ok = p.breakBlock(b); } finally { encours = null; } if (!ok) return;       // refusé par une protection
        if (b.isEmpty() && (prise || deLInventaire(p, g))) b.setType(t); Outils.user(jeu, p, numero); Outils.petales(jeu, b.getLocation().add(.5, .5, .5));
    }
    /** La graine sort de la récolte avant que d'autres plugins ne la doublent ou ne la rangent. */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true) public void butin(BlockDropItemEvent e) {
        if (encours == null || prise || !encours.equals(e.getBlock())) return;
        for (var it = e.getItems().iterator(); it.hasNext(); ) { Item i = it.next(); ItemStack o = i.getItemStack(); if (!o.isSimilar(new ItemStack(graine))) continue; prise = true; if (o.getAmount() > 1) i.setItemStack(o.asQuantity(o.getAmount() - 1)); else it.remove(); return; }
    }
    private static boolean deLInventaire(Player p, Material g) { if (Objets.compter(p, g.name()) < 1) return false; Objets.retirer(p, g.name(), 1); return true; }
    @EventHandler public void depart(PlayerQuitEvent e) { dernier.remove(e.getPlayer().getUniqueId()); }
}
