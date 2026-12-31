package fr.nuagine;

import fr.nuagine.api.ActionEvent;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.world.*;
import org.bukkit.persistence.PersistentDataType;

/** Reconnaît les actions utiles des joueurs et les signale aux autres plugins. Un bloc posé par un joueur ne compte pas : sa position est notée dans son morceau de monde. */
final class Actions implements Listener {
    private static final NamespacedKey CLE = new NamespacedKey("nuagine", "poses");
    private static final Set<Material> CULTURES = EnumSet.of(Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS, Material.NETHER_WART, Material.COCOA);
    private static final Set<Material> PIERRES = EnumSet.of(Material.STONE, Material.COBBLESTONE, Material.DEEPSLATE, Material.COBBLED_DEEPSLATE, Material.GRANITE, Material.DIORITE, Material.ANDESITE, Material.TUFF, Material.BASALT, Material.BLACKSTONE, Material.OBSIDIAN, Material.NETHERRACK);
    private static final Set<Material> MINERAIS = EnumSet.noneOf(Material.class);
    static { for (Material m : Material.values()) if (!m.isLegacy() && m.name().endsWith("_ORE")) MINERAIS.add(m); }
    private final Nuagine pl; private final Map<Chunk, Set<Integer>> poses = new HashMap<>(); private final Set<Chunk> sales = new HashSet<>();

    Actions(Nuagine pl) { this.pl = pl; Bukkit.getScheduler().runTaskTimer(pl, () -> ecrire(), 6000, 6000); }

    void signaler(Player p, String type, int n, Event source) { if (n > 0) new ActionEvent(p, type, n, source).callEvent(); }

    // ---------- blocs posés ----------
    private static boolean suivi(Material m) { return PIERRES.contains(m) || MINERAIS.contains(m) || Tag.LOGS.isTagged(m) || m == Material.SUGAR_CANE || m == Material.CACTUS || m == Material.MELON || m == Material.PUMPKIN; }
    private static int pos(Block b) { return (b.getY() + 64) << 8 | (b.getX() & 15) << 4 | b.getZ() & 15; }
    private Set<Integer> de(Chunk c) { return poses.computeIfAbsent(c, k -> { var s = new HashSet<Integer>(); int[] a = k.getPersistentDataContainer().get(CLE, PersistentDataType.INTEGER_ARRAY); if (a != null) for (int v : a) s.add(v); return s; }); }
    private void noter(Block b) { if (de(b.getChunk()).add(pos(b))) sales.add(b.getChunk()); }
    boolean pose(Block b) { return de(b.getChunk()).contains(pos(b)); }
    private boolean oublier(Block b) { boolean o = de(b.getChunk()).remove(pos(b)); if (o) sales.add(b.getChunk()); return o; }
    private void ecrire(Chunk c) { var s = poses.get(c); if (s == null) return; if (s.isEmpty()) c.getPersistentDataContainer().remove(CLE); else c.getPersistentDataContainer().set(CLE, PersistentDataType.INTEGER_ARRAY, s.stream().mapToInt(Integer::intValue).toArray()); }
    void ecrire() { sales.forEach(this::ecrire); sales.clear(); }
    @EventHandler public void decharge(ChunkUnloadEvent e) { if (sales.remove(e.getChunk())) ecrire(e.getChunk()); poses.remove(e.getChunk()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void poser(BlockPlaceEvent e) { if (e.getBlock().getWorld() == pl.monde && suivi(e.getBlock().getType())) noter(e.getBlock()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void pousse(BlockPistonExtendEvent e) { deplacer(e.getBlock(), e.getBlocks(), e.getDirection()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void tire(BlockPistonRetractEvent e) { deplacer(e.getBlock(), e.getBlocks(), e.getDirection()); }
    private void deplacer(Block p, List<Block> l, BlockFace d) { if (p.getWorld() != pl.monde) return; var m = new ArrayList<Block>(); for (Block b : l) if (oublier(b)) m.add(b.getRelative(d)); m.forEach(this::noter); }
    // un bloc apparu tout seul n'a été posé par personne
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void former(BlockFormEvent e) { if (e.getBlock().getWorld() == pl.monde && !(e instanceof EntityBlockFormEvent)) oublier(e.getBlock()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void pousser(BlockGrowEvent e) { if (e.getBlock().getWorld() == pl.monde && suivi(e.getNewState().getType())) oublier(e.getBlock()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void arbre(StructureGrowEvent e) { if (e.getWorld() == pl.monde) for (BlockState b : e.getBlocks()) if (suivi(b.getType())) oublier(b.getBlock()); }

    // ---------- actions ----------
    private boolean compte(Player p) { return p.getWorld() == pl.monde && p.getGameMode() == GameMode.SURVIVAL; }
    /** Miné avec le bon outil : sinon rien ne tombe, donc rien ne compte. */
    private static boolean utile(Block b, Player p) { return b.isPreferredTool(p.getInventory().getItemInMainHand()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void casser(BlockBreakEvent e) {
        Block b = e.getBlock(); Player p = e.getPlayer(); if (b.getWorld() != pl.monde) return;
        Material t = b.getType(); boolean pose = suivi(t) && oublier(b); if (pose || !compte(p)) return;
        if (MINERAIS.contains(t) || PIERRES.contains(t)) { if (!utile(b, p)) return; signaler(p, "MINER", 1, e); if (MINERAIS.contains(t)) signaler(p, "MINERAI", 1, e); }
        else if (Tag.LOGS.isTagged(t)) signaler(p, "BOIS", 1, e);
        else if (CULTURES.contains(t)) { if (b.getBlockData() instanceof Ageable a && a.getAge() < a.getMaximumAge()) return; signaler(p, "RECOLTE", 1, e); }
        else if (t == Material.MELON || t == Material.PUMPKIN) signaler(p, "RECOLTE", 1, e);
        else if (t == Material.SUGAR_CANE || t == Material.CACTUS) { int n = 1; for (Block h = b.getRelative(BlockFace.UP); h.getType() == t; h = h.getRelative(BlockFace.UP)) if (!oublier(h)) n++; signaler(p, "RECOLTE", n, e); }
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void cueillir(PlayerHarvestBlockEvent e) { if (compte(e.getPlayer())) signaler(e.getPlayer(), "RECOLTE", 1, e); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void mort(EntityDeathEvent e) {
        LivingEntity v = e.getEntity(); Player p = v.getKiller(); if (p == null || !compte(p) || v.getWorld() != pl.monde || v instanceof Player) return;
        if (v instanceof Enemy) signaler(p, "CHASSE", 1, e); else if (v instanceof Animals a && a.isAdult()) signaler(p, "ABATTAGE", 1, e);
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void naissance(EntityBreedEvent e) { if (e.getBreeder() instanceof Player p && compte(p)) signaler(p, "NAISSANCE", 1, e); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void apprivoiser(EntityTameEvent e) { if (e.getOwner() instanceof Player p && compte(p)) signaler(p, "DRESSAGE", 1, e); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void tondre(PlayerShearEntityEvent e) { if (compte(e.getPlayer()) && e.getEntity() instanceof Sheep) signaler(e.getPlayer(), "TONTE", 1, e); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void pecher(PlayerFishEvent e) { if (e.getState() == PlayerFishEvent.State.CAUGHT_FISH && compte(e.getPlayer()) && e.getCaught() instanceof Item) signaler(e.getPlayer(), "PECHE", 1, e); }
    @EventHandler(priority = EventPriority.MONITOR) public void cuire(FurnaceExtractEvent e) { if (compte(e.getPlayer())) signaler(e.getPlayer(), "CUISSON", e.getItemAmount(), e); }
}
