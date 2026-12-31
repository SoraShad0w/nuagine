package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.*;
import org.bukkit.block.data.type.Switch;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.*;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.*;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.projectiles.ProjectileSource;

/** Personne ne touche à une île dont il n'est pas membre ; rien ne sort des limites. */
final class Protection implements Listener {
    static final Set<UUID> BYPASS = new HashSet<>();
    static boolean bypass(Player p) { return BYPASS.contains(p.getUniqueId()); }
    private final Nuagine pl; private final Map<UUID, Long> dernier = new HashMap<>();
    Protection(Nuagine pl) { this.pl = pl; }

    private boolean peut(Player p, Location l) { if (l.getWorld() != pl.monde || bypass(p)) return true; Ile i = pl.iles.a(l); return i != null && i.estMembre(p.getUniqueId()); }
    private boolean droit(Player p, Location l, Ile.Droit d) { if (peut(p, l)) return true; Ile i = pl.iles.a(l); return i != null && i.droits.contains(d); }
    private void refus(Player p) {
        long t = System.currentTimeMillis(); if (t - dernier.getOrDefault(p.getUniqueId(), 0L) < 800) return; dernier.put(p.getUniqueId(), t);
        p.sendActionBar(Msg.mm("<#ff8a80>Tu ne peux pas faire ça ici."));
    }
    private void si(Player p, Location l, Cancellable e) { if (!peut(p, l)) { e.setCancelled(true); refus(p); } }
    static Player auteur(Entity e) {
        if (e instanceof Player p) return p;
        if (e instanceof Projectile x) { ProjectileSource s = x.getShooter(); return s instanceof Player p ? p : null; }
        if (e instanceof TNTPrimed t) return t.getSource() instanceof Player p ? p : null;
        if (e instanceof AreaEffectCloud c) return c.getSource() instanceof Player p ? p : null;
        return null;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void casser(BlockBreakEvent e) { si(e.getPlayer(), e.getBlock().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void poser(BlockPlaceEvent e) { si(e.getPlayer(), e.getBlock().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void poserPlusieurs(BlockMultiPlaceEvent e) { for (BlockState s : e.getReplacedBlockStates()) si(e.getPlayer(), s.getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void remplir(PlayerBucketFillEvent e) { si(e.getPlayer(), e.getBlock().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void verser(PlayerBucketEmptyEvent e) { si(e.getPlayer(), e.getBlock().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void panneau(SignChangeEvent e) { si(e.getPlayer(), e.getBlock().getLocation(), e); }

    @EventHandler(priority = EventPriority.LOW) public void interagir(PlayerInteractEvent e) {
        Block b = e.getClickedBlock(); Player p = e.getPlayer(); if (b == null || peut(p, b.getLocation())) return;
        if (e.getAction() == Action.LEFT_CLICK_BLOCK) { if (b.getType() == Material.DRAGON_EGG || b.getType() == Material.NOTE_BLOCK || b.getRelative(e.getBlockFace()).getType() == Material.FIRE) e.setCancelled(true); return; }
        Material t = b.getType(); BlockData d = b.getBlockData(); boolean ok;
        if (e.getAction() == Action.PHYSICAL) { if (t == Material.FARMLAND || t == Material.TURTLE_EGG || !droit(p, b.getLocation(), Ile.Droit.BOUTONS)) e.setCancelled(true); return; }
        if (d instanceof Openable && !(b.getState(false) instanceof org.bukkit.block.Container)) ok = droit(p, b.getLocation(), Ile.Droit.PORTES);
        else if (d instanceof Switch) ok = droit(p, b.getLocation(), Ile.Droit.BOUTONS);
        else if (b.getState(false) instanceof org.bukkit.block.Container) ok = droit(p, b.getLocation(), Ile.Droit.COFFRES);
        else ok = t == Material.CRAFTING_TABLE || t == Material.ENDER_CHEST;
        if (!ok) { e.setUseInteractedBlock(Event.Result.DENY); if (t.isInteractable()) refus(p); }
        // la main reste utilisable pour manger seulement
        if (e.getItem() != null && !e.getItem().getType().isEdible()) e.setUseItemInHand(Event.Result.DENY);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void entite(PlayerInteractEntityEvent e) { entiteCommun(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void entiteA(PlayerInteractAtEntityEvent e) { entiteCommun(e.getPlayer(), e.getRightClicked(), e); }
    private void entiteCommun(Player p, Entity c, Cancellable e) {
        if (c instanceof Player || peut(p, c.getLocation())) return;
        if ((c instanceof Animals || c instanceof AbstractVillager) && droit(p, c.getLocation(), Ile.Droit.ANIMAUX)) return;
        e.setCancelled(true); refus(p);
    }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void presentoir(PlayerArmorStandManipulateEvent e) { si(e.getPlayer(), e.getRightClicked().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void laisse(PlayerLeashEntityEvent e) { si(e.getPlayer(), e.getEntity().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void tondre(PlayerShearEntityEvent e) { si(e.getPlayer(), e.getEntity().getLocation(), e); }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void degats(EntityDamageByEntityEvent e) {
        if (e.getEntity().getWorld() != pl.monde) return; Player a = auteur(e.getDamager()); Entity c = e.getEntity();
        if (c instanceof Player v) { if (a != null && a != v) e.setCancelled(true); return; }      // pas de combat entre joueurs
        if (a != null) { if (!(c instanceof Enemy && pl.iles.a(c.getLocation()) != null)) si(a, c.getLocation(), e); }
        else if (e.getDamager() instanceof TNTPrimed || e.getDamager() instanceof Creeper) { if (!(c instanceof LivingEntity)) e.setCancelled(true); }
    }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void degatsJoueur(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.getWorld() != pl.monde) return;
        if (e.getCause() == EntityDamageEvent.DamageCause.VOID) {
            if (!pl.getConfig().getBoolean("vide-sans-mort")) return; e.setCancelled(true); recuperer(p);
        } else { Ile i = pl.iles.a(p.getLocation()); if (i == null || !i.estMembre(p.getUniqueId())) e.setCancelled(true); } // spawn et visites sans danger
    }
    /** Ramène un joueur tombé dans le vide. */
    void recuperer(Player p) {
        Ile i = pl.iles.a(p.getLocation()), m = pl.iles.de(p);
        boolean ok = i != null && (i.estMembre(p.getUniqueId()) || i.ouverte);
        pl.tp.direct(p, ok ? i.arrivee(pl.monde) : i == null && m != null && Math.max(Math.abs(p.getLocation().getX()), Math.abs(p.getLocation().getZ())) > 256 ? m.arrivee(pl.monde) : pl.spawn);
        p.sendActionBar(Msg.mm("<#ffe9dc>Les nuages t'ont rattrapé !"));
    }
    @EventHandler public void tomber(PlayerMoveEvent e) {
        if (!e.hasChangedBlock()) return; Location t = e.getTo(); Player p = e.getPlayer();
        if (t.getWorld() == pl.monde && t.getY() < pl.monde.getMinHeight() + 20 && e.getFrom().getY() > t.getY() && pl.getConfig().getBoolean("vide-sans-mort") && p.getGameMode() == GameMode.SURVIVAL && pl.monde.getHighestBlockYAt(t) < pl.monde.getMinHeight()) recuperer(p);
    }
    @EventHandler(ignoreCancelled = true) public void faim(FoodLevelChangeEvent e) { if (e.getEntity() instanceof Player p && p.getWorld() == pl.monde && e.getFoodLevel() < p.getFoodLevel()) { Ile i = pl.iles.a(p.getLocation()); if (i == null || !i.estMembre(p.getUniqueId())) e.setCancelled(true); } }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void ramasser(EntityPickupItemEvent e) { if (e.getEntity() instanceof Player p && !p.getUniqueId().equals(e.getItem().getThrower()) && pl.iles.a(p.getLocation()) != null && !droit(p, p.getLocation(), Ile.Droit.OBJETS)) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void fleche(PlayerPickupArrowEvent e) { if (pl.iles.a(e.getPlayer().getLocation()) != null && !droit(e.getPlayer(), e.getPlayer().getLocation(), Ile.Droit.OBJETS)) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void tableau(HangingPlaceEvent e) { if (e.getPlayer() != null) si(e.getPlayer(), e.getEntity().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void tableauCasse(HangingBreakByEntityEvent e) { Player p = auteur(e.getRemover()); if (p != null) si(p, e.getEntity().getLocation(), e); else if (e.getCause() == HangingBreakEvent.RemoveCause.EXPLOSION) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void vehicule(VehicleDamageEvent e) { Player p = e.getAttacker() == null ? null : auteur(e.getAttacker()); if (p != null) si(p, e.getVehicle().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void monter(VehicleEnterEvent e) { if (e.getEntered() instanceof Player p) si(p, e.getVehicle().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void entitePosee(EntityPlaceEvent e) { if (e.getPlayer() != null) si(e.getPlayer(), e.getEntity().getLocation(), e); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void lancer(ProjectileLaunchEvent e) { Player p = auteur(e.getEntity()); if (p != null) si(p, p.getLocation(), e); }

    // ---------- le monde ----------
    @EventHandler(ignoreCancelled = true) public void explosion(EntityExplodeEvent e) { if (e.getLocation().getWorld() == pl.monde) e.blockList().clear(); }
    @EventHandler(ignoreCancelled = true) public void explosionBloc(BlockExplodeEvent e) { if (e.getBlock().getWorld() == pl.monde) e.blockList().clear(); }
    @EventHandler(ignoreCancelled = true) public void change(EntityChangeBlockEvent e) {
        if (e.getBlock().getWorld() != pl.monde) return; Entity x = e.getEntity(); Player p = auteur(x);
        if (x instanceof Enderman || x instanceof Wither || x instanceof Ravager) e.setCancelled(true); else if (p != null) si(p, e.getBlock().getLocation(), e); else if (x instanceof FallingBlock && !(e.getBlock().getType() == x.getLocation().getBlock().getType()) && pl.iles.a(e.getBlock().getLocation()) == null) e.setCancelled(true);
    }
    @EventHandler(ignoreCancelled = true) public void coule(BlockFromToEvent e) { if (e.getBlock().getWorld() == pl.monde && pl.iles.a(e.getBlock().getLocation()) != pl.iles.a(e.getToBlock().getLocation())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void pousse(BlockPistonExtendEvent e) { piston(e.getBlock(), e.getBlocks(), e.getDirection(), e); }
    @EventHandler(ignoreCancelled = true) public void tire(BlockPistonRetractEvent e) { piston(e.getBlock(), e.getBlocks(), e.getDirection(), e); }
    private void piston(Block b, List<Block> l, BlockFace d, Cancellable e) {
        if (b.getWorld() != pl.monde) return; Ile i = pl.iles.a(b.getLocation());
        if (pl.iles.a(b.getRelative(d).getLocation()) != i) { e.setCancelled(true); return; }
        for (Block x : l) if (pl.iles.a(x.getLocation()) != i || pl.iles.a(x.getRelative(d).getLocation()) != i) { e.setCancelled(true); return; }
    }
    @EventHandler(ignoreCancelled = true) public void distribue(BlockDispenseEvent e) { if (e.getBlock().getWorld() == pl.monde && e.getBlock().getBlockData() instanceof Directional d && pl.iles.a(e.getBlock().getLocation()) != pl.iles.a(e.getBlock().getRelative(d.getFacing()).getLocation())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void pousser(StructureGrowEvent e) { if (e.getWorld() == pl.monde) { Ile i = pl.iles.a(e.getLocation()); e.getBlocks().removeIf(s -> pl.iles.a(s.getLocation()) != i); } }
    @EventHandler(ignoreCancelled = true) public void feu(BlockIgniteEvent e) { if (e.getBlock().getWorld() == pl.monde && pl.iles.a(e.getBlock().getLocation()) == null) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void feuilles(org.bukkit.event.block.LeavesDecayEvent e) { if (e.getBlock().getWorld() == pl.monde && pl.iles.a(e.getBlock().getLocation()) == null) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void apparition(CreatureSpawnEvent e) { if (e.getLocation().getWorld() == pl.monde && pl.iles.a(e.getLocation()) == null && e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL) e.setCancelled(true); }
    @EventHandler public void depart(PlayerQuitEvent e) { dernier.remove(e.getPlayer().getUniqueId()); BYPASS.remove(e.getPlayer().getUniqueId()); }
}
