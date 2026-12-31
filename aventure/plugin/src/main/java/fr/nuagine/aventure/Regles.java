package fr.nuagine.aventure;

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.*;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.bukkit.inventory.EquipmentSlot;

/** Dans le monde du donjon, tout est interdit sauf marcher et toucher ce que la partie a prévu. Aucune affaire ne peut s'y perdre ni s'y gagner. */
final class Regles implements Listener {
    private final NuagineAventure pl; private final Map<UUID, Integer> touche = new HashMap<>(); Regles(NuagineAventure pl) { this.pl = pl; }
    private boolean ici(World w) { return pl.monde != null && w == pl.monde.w; }
    private <E extends Event & Cancellable> void non(World w, E e) { if (ici(w)) e.setCancelled(true); }

    // ---------- toucher : cloches, brumes, Kitsu ----------
    @EventHandler(priority = EventPriority.LOWEST) public void clic(PlayerInteractEntityEvent e) { toucher(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void clicPrecis(PlayerInteractAtEntityEvent e) { toucher(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void coup(PrePlayerAttackEntityEvent e) { toucher(e.getPlayer(), e.getAttacked(), e); }
    private void toucher(Player p, Entity c, Cancellable e) {
        var a = pl.clics.get(c.getUniqueId()); if (a == null) { if (ici(c.getWorld())) e.setCancelled(true); return; }
        e.setCancelled(true); int t = Bukkit.getCurrentTick(); Integer d = touche.put(p.getUniqueId(), t); if (d == null || t - d > 2) pl.proteger(ici(c.getWorld()) ? pl.partie(p) : null, () -> a.accept(p)); // un clic envoie plusieurs événements
    }
    @EventHandler(priority = EventPriority.LOWEST) public void main(PlayerInteractEvent e) {
        if (!ici(e.getPlayer().getWorld())) return; e.setCancelled(true); if (e.getHand() != EquipmentSlot.HAND || e.getClickedBlock() == null) return;
        Partie g = pl.partie(e.getPlayer()); if (g != null) pl.proteger(g, () -> g.toucheBloc(e.getPlayer(), e.getClickedBlock()));
    }

    // ---------- rien ne se perd, rien ne se gagne ----------
    @EventHandler(priority = EventPriority.LOWEST) public void casser(BlockBreakEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void poser(BlockPlaceEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void vider(PlayerBucketEmptyEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void remplir(PlayerBucketFillEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void jeter(PlayerDropItemEvent e) { non(e.getPlayer().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void consommer(PlayerItemConsumeEvent e) { non(e.getPlayer().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void user(PlayerItemDamageEvent e) { non(e.getPlayer().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void porter(PlayerArmorStandManipulateEvent e) { non(e.getPlayer().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void faim(FoodLevelChangeEvent e) { if (e.getFoodLevel() < e.getEntity().getFoodLevel()) non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void degats(EntityDamageEvent e) { non(e.getEntity().getWorld(), e); }      // la partie compte elle-même les coups
    @EventHandler(priority = EventPriority.LOWEST) public void regain(EntityRegainHealthEvent e) { non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void tirer(ProjectileLaunchEvent e) { non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void planer(EntityToggleGlideEvent e) { if (e.isGliding()) non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void objet(ItemSpawnEvent e) { non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void naitre(CreatureSpawnEvent e) { if (e.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM) non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void vehicule(VehicleCreateEvent e) { non(e.getVehicle().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void accrocher(HangingPlaceEvent e) { non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void exploser(EntityExplodeEvent e) { non(e.getEntity().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void exploser(BlockExplodeEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void couler(BlockFromToEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void feuille(LeavesDecayEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void pousser(BlockGrowEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void repandre(BlockSpreadEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void bouger(BlockPhysicsEvent e) { non(e.getBlock().getWorld(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void pietiner(EntityChangeBlockEvent e) { non(e.getBlock().getWorld(), e); }
    /** Perle, chorus... : refusés. Les plugins et les commandes passent. */
    @EventHandler(priority = EventPriority.LOWEST) public void teleporter(PlayerTeleportEvent e) {
        if (ici(e.getFrom().getWorld())) switch (e.getCause()) { case PLUGIN, COMMAND, UNKNOWN, SPECTATE -> {} default -> e.setCancelled(true); }
    }
    /** Une vraie mort ne devrait pas arriver ici. Si elle arrive (commande d'un admin), rien n'est perdu. */
    @EventHandler(priority = EventPriority.HIGHEST) public void mort(PlayerDeathEvent e) { if (ici(e.getPlayer().getWorld())) { e.setKeepInventory(true); e.getDrops().clear(); e.setKeepLevel(true); e.setDroppedExp(0); } }

    // ---------- sorties ----------
    @EventHandler public void change(PlayerChangedWorldEvent e) { if (ici(e.getFrom())) pl.sorti(e.getPlayer()); }
    @EventHandler public void quitte(PlayerQuitEvent e) { touche.remove(e.getPlayer().getUniqueId()); pl.parti(e.getPlayer()); }
    @EventHandler public void arrive(PlayerJoinEvent e) { pl.arrive(e.getPlayer()); }
}
