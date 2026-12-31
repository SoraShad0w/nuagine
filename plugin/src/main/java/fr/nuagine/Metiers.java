package fr.nuagine;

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
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import fr.nuagine.Progression.Metier;

/** Gains des métiers. Un bloc posé par un joueur ne rapporte rien : sa position est notée dans son morceau de monde. */
final class Metiers implements Listener {
    private static final NamespacedKey CLE = new NamespacedKey("nuagine", "poses");
    private static final Map<Chunk, Set<Integer>> POSES = new HashMap<>(); private static final Set<Chunk> SALES = new HashSet<>();
    private static final Set<Material> CULTURES = EnumSet.of(Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS, Material.NETHER_WART, Material.COCOA, Material.TORCHFLOWER_CROP);
    private static final Set<Material> PIERRES = EnumSet.of(Material.STONE, Material.COBBLESTONE, Material.DEEPSLATE, Material.COBBLED_DEEPSLATE, Material.GRANITE, Material.DIORITE, Material.ANDESITE, Material.TUFF, Material.BASALT, Material.BLACKSTONE, Material.OBSIDIAN, Material.NETHERRACK);
    private static final Map<Material, Integer> MINERAIS = new EnumMap<>(Material.class);
    static { for (Material m : Material.values()) if (!m.isLegacy() && m.name().endsWith("_ORE")) MINERAIS.put(m, switch (m.name().replace("DEEPSLATE_", "")) { case "COAL_ORE", "COPPER_ORE", "NETHER_QUARTZ_ORE" -> 3; case "IRON_ORE", "REDSTONE_ORE", "NETHER_GOLD_ORE" -> 5; case "GOLD_ORE", "LAPIS_ORE" -> 8; default -> 20; }); }
    private final Nuagine pl; private Block casse; private Metier metier; private int tick;

    Metiers(Nuagine pl) { this.pl = pl; Bukkit.getScheduler().runTaskTimer(pl, Metiers::toutEcrire, 6000, 6000); }

    // ---------- blocs posés ----------
    private static boolean suivi(Material m) { return PIERRES.contains(m) || MINERAIS.containsKey(m) || Tag.LOGS.isTagged(m) || m == Material.SUGAR_CANE || m == Material.CACTUS || m == Material.MELON || m == Material.PUMPKIN; }
    private static int pos(Block b) { return (b.getY() + 64) << 8 | (b.getX() & 15) << 4 | b.getZ() & 15; }
    private static Set<Integer> de(Chunk c) { return POSES.computeIfAbsent(c, k -> { var s = new HashSet<Integer>(); int[] a = k.getPersistentDataContainer().get(CLE, PersistentDataType.INTEGER_ARRAY); if (a != null) for (int v : a) s.add(v); return s; }); }
    private static void noter(Block b) { if (de(b.getChunk()).add(pos(b))) SALES.add(b.getChunk()); }
    private static boolean oublier(Block b) { boolean o = de(b.getChunk()).remove(pos(b)); if (o) SALES.add(b.getChunk()); return o; }
    private static void ecrire(Chunk c) { var s = POSES.get(c); if (s == null) return; if (s.isEmpty()) c.getPersistentDataContainer().remove(CLE); else c.getPersistentDataContainer().set(CLE, PersistentDataType.INTEGER_ARRAY, s.stream().mapToInt(Integer::intValue).toArray()); }
    static void toutEcrire() { SALES.forEach(Metiers::ecrire); SALES.clear(); }
    @EventHandler public void decharge(ChunkUnloadEvent e) { if (SALES.remove(e.getChunk())) ecrire(e.getChunk()); POSES.remove(e.getChunk()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void poser(BlockPlaceEvent e) { if (e.getBlock().getWorld() == pl.monde && suivi(e.getBlock().getType())) noter(e.getBlock()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void pousse(BlockPistonExtendEvent e) { deplacer(e.getBlock(), e.getBlocks(), e.getDirection()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void tire(BlockPistonRetractEvent e) { deplacer(e.getBlock(), e.getBlocks(), e.getDirection()); }
    private void deplacer(Block p, List<Block> l, BlockFace d) { if (p.getWorld() != pl.monde) return; var m = new ArrayList<Block>(); for (Block b : l) if (oublier(b)) m.add(b.getRelative(d)); m.forEach(Metiers::noter); }

    // ---------- générateur ----------
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void generer(BlockFormEvent e) {
        Block b = e.getBlock(); Material t = e.getNewState().getType(); if (b.getWorld() != pl.monde || t != Material.COBBLESTONE && t != Material.STONE || e instanceof EntityBlockFormEvent) return;
        Ile i = pl.iles.a(b.getLocation()); if (i == null) return; oublier(b); double r = Math.random() * 100;
        for (var x : pl.prog.minerais(i).entrySet()) if ((r -= x.getValue()) < 0) { e.getNewState().setType(x.getKey()); return; }
    }
    @EventHandler(ignoreCancelled = true) public void grandir(BlockGrowEvent e) {
        if (e.getBlock().getWorld() != pl.monde || !(e.getNewState().getBlockData() instanceof Ageable a) || a.getAge() >= a.getMaximumAge()) return; Ile i = pl.iles.a(e.getBlock().getLocation());
        if (i != null && Math.random() * 100 < pl.prog.valeur(i, "cultures", 0)) { a.setAge(a.getAge() + 1); e.getNewState().setBlockData(a); }
    }

    // ---------- gains ----------
    private boolean compte(Player p) { return p.getWorld() == pl.monde && p.getGameMode() == GameMode.SURVIVAL; }
    private void gain(Player p, Metier m, int xp, String quete, int n) { pl.prog.xp(p, m, xp); pl.prog.action(p, quete, n); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void casser(BlockBreakEvent e) {
        Block b = e.getBlock(); Player p = e.getPlayer(); casse = null; if (b.getWorld() != pl.monde) return; Material t = b.getType(); boolean pose = suivi(t) && oublier(b); if (pose || !compte(p)) return;
        Metier m;
        if (MINERAIS.containsKey(t)) { m = Metier.MINEUR; if (!utile(b, p)) return; gain(p, m, MINERAIS.get(t), "MINERAI", 1); pl.prog.action(p, "MINER", 1); }
        else if (PIERRES.contains(t)) { m = Metier.MINEUR; if (!utile(b, p)) return; gain(p, m, 1, "MINER", 1); }
        else if (Tag.LOGS.isTagged(t)) gain(p, m = Metier.BUCHERON, 4, "BOIS", 1);
        else if (CULTURES.contains(t)) { if (b.getBlockData() instanceof Ageable a && a.getAge() < a.getMaximumAge()) return; gain(p, m = Metier.FERMIER, 2, "RECOLTE", 1); }
        else if (t == Material.MELON || t == Material.PUMPKIN) gain(p, m = Metier.FERMIER, 3, "RECOLTE", 1);
        else if (t == Material.SUGAR_CANE || t == Material.CACTUS) { int n = 1; for (Block h = b.getRelative(BlockFace.UP); h.getType() == t; h = h.getRelative(BlockFace.UP)) if (!oublier(h)) n++; gain(p, m = Metier.FERMIER, n, "RECOLTE", n); }
        else return;
        casse = b; metier = m; tick = Bukkit.getCurrentTick();
    }
    /** Miné avec le bon outil : sinon rien ne tombe, donc rien n'est gagné. */
    private static boolean utile(Block b, Player p) { return b.isPreferredTool(p.getInventory().getItemInMainHand()); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void butin(BlockDropItemEvent e) {
        if (casse == null || tick != Bukkit.getCurrentTick() || !casse.equals(e.getBlock())) return; casse = null; if (!pl.prog.doubler(e.getPlayer(), metier)) return;
        for (Item i : List.copyOf(e.getItems())) e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), i.getItemStack().clone());
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void cueillir(PlayerHarvestBlockEvent e) { if (compte(e.getPlayer())) gain(e.getPlayer(), Metier.FERMIER, 2, "RECOLTE", 1); }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void mort(EntityDeathEvent e) {
        LivingEntity v = e.getEntity(); Player p = v.getKiller(); if (p == null || !compte(p) || v.getWorld() != pl.monde || v instanceof Player) return; Metier m;
        if (v instanceof Enemy) { var a = v.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH); int xp = Math.clamp(Math.round((a == null ? 4 : a.getBaseValue()) / 4), 1, 60); gain(p, m = Metier.CHASSEUR, v.fromMobSpawner() ? 1 : xp, "CHASSE", 1); }
        else if (v instanceof Animals x && x.isAdult()) pl.prog.xp(p, m = Metier.ELEVEUR, 4); else return;
        if (v instanceof InventoryHolder || !pl.prog.doubler(p, m)) return;
        // on ne double jamais ce que la créature portait : elle a pu ramasser l'objet d'un joueur
        var porte = new ArrayList<ItemStack>(); if (v.getEquipment() != null) { porte.addAll(Arrays.asList(v.getEquipment().getArmorContents())); porte.add(v.getEquipment().getItemInMainHand()); porte.add(v.getEquipment().getItemInOffHand()); }
        for (ItemStack i : List.copyOf(e.getDrops())) if (i.getMaxStackSize() > 1 && !(v instanceof AbstractHorse) && porte.stream().noneMatch(o -> o != null && o.isSimilar(i))) e.getDrops().add(i.clone());
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void naissance(EntityBreedEvent e) { if (e.getBreeder() instanceof Player p && compte(p)) gain(p, Metier.ELEVEUR, 12, "ELEVAGE", 1); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void apprivoiser(EntityTameEvent e) { if (e.getOwner() instanceof Player p && compte(p)) pl.prog.xp(p, Metier.ELEVEUR, 15); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void tondre(PlayerShearEntityEvent e) { if (compte(e.getPlayer()) && e.getEntity() instanceof Sheep) pl.prog.xp(e.getPlayer(), Metier.ELEVEUR, 3); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void pecher(PlayerFishEvent e) {
        Player p = e.getPlayer(); if (e.getState() != PlayerFishEvent.State.CAUGHT_FISH || !compte(p) || !(e.getCaught() instanceof Item i)) return; gain(p, Metier.PECHEUR, 12, "PECHE", 1);
        if (Tag.ITEMS_FISHES.isTagged(i.getItemStack().getType()) && pl.prog.doubler(p, Metier.PECHEUR)) Economie.ranger(p, i.getItemStack().clone());
    }
    @EventHandler(priority = EventPriority.MONITOR) public void cuire(FurnaceExtractEvent e) { if (compte(e.getPlayer())) pl.prog.action(e.getPlayer(), "CUISSON", e.getItemAmount()); }
}
