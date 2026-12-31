package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.plugin.Plugin;

/**
 * Objets liés à un joueur : ceux qui portent la marque « nuagine:lie », de n'importe quel plugin. Ils restent dans son sac ou son coffre de l'Ender.
 * Règle : tout est refusé, sauf ce qui est permis ici. Les plugins qui les posent sur une île le font à la priorité LOW ; cette garde passe après.
 */
final class Lies implements Listener {
    static final NamespacedKey LIE = new NamespacedKey("nuagine", "lie");
    private static final Set<Material> ATELIERS = EnumSet.of(Material.ENDER_CHEST, Material.CRAFTING_TABLE, Material.ENCHANTING_TABLE, Material.ANVIL, Material.CHIPPED_ANVIL, Material.DAMAGED_ANVIL, Material.SMITHING_TABLE, Material.GRINDSTONE, Material.STONECUTTER, Material.LOOM, Material.CARTOGRAPHY_TABLE, Material.LEVER);
    Lies(Plugin pl) { pl.getServer().getPluginManager().registerEvents(this, pl); }
    static boolean lie(ItemStack i) { return i != null && !i.isEmpty() && i.getPersistentDataContainer().has(LIE); }
    /** Blocs qui s'ouvrent ou s'actionnent sans jamais prendre l'objet tenu. */
    static boolean ouvre(Block b) { Material m = b.getType(); return ATELIERS.contains(m) || Tag.DOORS.isTagged(m) || Tag.TRAPDOORS.isTagged(m) || Tag.FENCE_GATES.isTagged(m) || Tag.BUTTONS.isTagged(m) || b.getState(false) instanceof Container; }

    // ---------- clics dans le monde ----------
    @EventHandler(priority = EventPriority.HIGHEST) public void bloc(PlayerInteractEvent e) {
        Block b = e.getClickedBlock(); Player p = e.getPlayer();
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && b.getType().name().endsWith("_SHELF")) for (int k = 0; k < 9; k++) if (lie(p.getInventory().getItem(k))) { e.setCancelled(true); return; }      // une étagère alimentée échange toute la barre
        if (!lie(e.getItem())) return;
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && !p.isSneaking() && ouvre(b)) e.setUseItemInHand(Event.Result.DENY); else e.setCancelled(true);
    }
    @EventHandler(priority = EventPriority.HIGHEST) public void creature(PlayerInteractEntityEvent e) { if (lie(e.getPlayer().getInventory().getItem(e.getHand()))) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST) public void creaturePrecis(PlayerInteractAtEntityEvent e) { creature(e); }
    @EventHandler(ignoreCancelled = true) public void statue(PlayerArmorStandManipulateEvent e) { if (lie(e.getPlayerItem())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void cadre(PlayerItemFrameChangeEvent e) { if (lie(e.getItemStack())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void poser(BlockPlaceEvent e) { if (lie(e.getItemInHand())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void seau(PlayerBucketEmptyEvent e) { if (lie(e.getPlayer().getInventory().getItem(e.getHand()))) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void manger(PlayerItemConsumeEvent e) { if (lie(e.getItem())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void fleche(PlayerReadyArrowEvent e) { if (lie(e.getArrow())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void tir(EntityShootBowEvent e) { if (lie(e.getBow()) || lie(e.getConsumable())) e.setCancelled(true); }

    // ---------- jamais par terre, ni dans une machine ----------
    @EventHandler(ignoreCancelled = true) public void jeter(PlayerDropItemEvent e) { if (lie(e.getItemDrop().getItemStack())) { e.setCancelled(true); non(e.getPlayer(), "Cet objet est lié à toi. Range-le, il ne se jette pas."); } }
    @EventHandler public void mort(PlayerDeathEvent e) { if (!e.getKeepInventory()) e.getDrops().removeIf(Lies::lie); }
    /** Dernier filet : s'il tombe quand même, il disparaît. Son propriétaire le reprend dans le menu. */
    @EventHandler(ignoreCancelled = true) public void tomber(ItemSpawnEvent e) { if (lie(e.getEntity().getItemStack())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void ramasser(EntityPickupItemEvent e) { if (lie(e.getItem().getItemStack())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void entonnoir(InventoryPickupItemEvent e) { if (lie(e.getItem().getItemStack())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void distributeur(BlockDispenseEvent e) { if (lie(e.getItem())) e.setCancelled(true); }

    // ---------- menus : ni coffre partagé, ni four, ni sac d'objets, ni case de fabrication ----------
    @EventHandler(ignoreCancelled = true) public void fabrique(PrepareItemCraftEvent e) { if (Arrays.stream(e.getInventory().getMatrix()).anyMatch(Lies::lie)) e.getInventory().setResult(null); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void cliquer(InventoryClickEvent e) {
        var h = e.getView().getTopInventory(); ItemStack main = e.getCursor(), la = e.getCurrentItem(); boolean haut = e.getClickedInventory() == h, permis = h.getType() == InventoryType.ENDER_CHEST;
        ItemStack touche = e.getClick() == ClickType.NUMBER_KEY ? e.getWhoClicked().getInventory().getItem(e.getHotbarButton()) : e.getClick() == ClickType.SWAP_OFFHAND ? e.getWhoClicked().getInventory().getItemInOffHand() : null;
        if (haut && !permis && (lie(main) || lie(touche)) || !haut && !permis && e.isShiftClick() && lie(la) && h.getType() != InventoryType.CRAFTING || lie(main) && sac(la) || lie(la) && sac(main)) e.setCancelled(true);
    }
    private static boolean sac(ItemStack i) { return i != null && i.getType().name().endsWith("BUNDLE"); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void etaler(InventoryDragEvent e) { var h = e.getView().getTopInventory(); if (lie(e.getOldCursor()) && h.getType() != InventoryType.ENDER_CHEST && e.getRawSlots().stream().anyMatch(k -> k < h.getSize())) e.setCancelled(true); }
}
