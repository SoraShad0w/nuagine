package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

/** Constructions générées par le code : îles de départ et spawn. */
final class Construction {
    static final Map<String, String> NOMS = new LinkedHashMap<>();
    static { NOMS.put("cerisier", "Cerisier"); NOMS.put("dune", "Dune"); NOMS.put("givre", "Givre"); }

    private final World w; private final Random r;
    private Construction(World w, long g) { this.w = w; r = new Random(g); }
    private void b(int x, int y, int z, Material m) { w.getBlockAt(x, y, z).setType(m, false); }
    private Material un(Material... m) { return m[r.nextInt(m.length)]; }
    private void boite(int x0, int y0, int z0, int x1, int y1, int z1, Material m) { for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) b(x, y, z, m); }

    /** Masse flottante : dessus, terre, roche qui s'effile. Renvoie les colonnes du dessus. */
    private Set<Long> sol(int cx, int cy, int cz, double R, double prof, Material[] haut, Material[] terre, Material[] roche, Material[] minerai, double taux) {
        double a1 = r.nextDouble() * 6.28, a2 = r.nextDouble() * 6.28, a3 = r.nextDouble() * 6.28; var top = new HashSet<Long>();
        int n = (int) (R * 1.3) + 1;
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
            double a = Math.atan2(z, x), rr = R * (1 + .10 * Math.sin(2 * a + a1) + .07 * Math.sin(3 * a + a2) + .04 * Math.sin(5 * a + a3)), d = Math.hypot(x, z);
            if (d > rr) continue;
            int p = (int) Math.max(2, 2 + (1 - Math.pow(d / rr, 1.25)) * R * prof + r.nextDouble() * 2.4 - 1.2 + 1.6 * Math.sin(x * .8 + a3) * Math.cos(z * .9));
            for (int y = 0; y <= p; y++) {
                Material m = y == 0 ? un(haut) : y < 3 + r.nextInt(2) ? un(terre) : r.nextDouble() < taux ? un(minerai) : un(roche);
                b(cx + x, cy - y, cz + z, m);
            }
            top.add(((long) (cx + x) << 32) | ((cz + z) & 0xffffffffL));
        }
        return top;
    }
    private boolean sur(Set<Long> t, int x, int z) { return t.contains(((long) x << 32) | (z & 0xffffffffL)); }

    private void arbre(int x, int y, int z, int h, double R, Material tronc, Material feuille) {
        for (int i = 0; i < h; i++) b(x, y + i, z, tronc);
        boule(x, y + h, z, R, .75, feuille); boule(x + (int) (R * .7), y + h - 1, z - (int) (R * .5), R * .65, .75, feuille);
        for (int i = 0; i < h; i++) b(x, y + i, z, tronc);
        b(x, y + h, z, tronc);
    }
    private void boule(int cx, int cy, int cz, double R, double ap, Material m) {
        int n = (int) R + 1;
        for (int x = -n; x <= n; x++) for (int y = -n; y <= n; y++) for (int z = -n; z <= n; z++) {
            if (x * x + (y / ap) * (y / ap) + z * z > R * R + r.nextDouble() * 1.6 - .8) continue;
            Block k = w.getBlockAt(cx + x, cy + y, cz + z); if (!k.isEmpty()) continue;
            k.setType(m, false);
            if (k.getBlockData() instanceof Leaves l) { l.setDistance(Math.min(6, Math.max(1, Math.abs(x) + Math.abs(y) + Math.abs(z)))); l.setPersistent(R > 3); k.setBlockData(l, false); }
        }
    }

    // ---------- îles de départ ----------
    static Location ile(World w, int x, int y, int z, String type, long graine) {
        Construction c = new Construction(w, graine * 31 + type.hashCode());
        Material[] haut, terre, roche, minerai = {Material.COAL_ORE, Material.COAL_ORE, Material.IRON_ORE}; Material tronc, feuille; Biome bio; Material[] fleurs;
        var coffre = new ArrayList<ItemStack>(List.of(new ItemStack(Material.LAVA_BUCKET), new ItemStack(Material.ICE, 2), new ItemStack(Material.BREAD, 12), new ItemStack(Material.BONE_MEAL, 8), new ItemStack(Material.WHEAT_SEEDS, 4)));
        switch (type) {
            case "dune" -> { haut = new Material[]{Material.SAND}; terre = new Material[]{Material.SAND, Material.SANDSTONE}; roche = new Material[]{Material.SANDSTONE, Material.CUT_SANDSTONE, Material.STONE, Material.TERRACOTTA}; tronc = Material.ACACIA_LOG; feuille = Material.ACACIA_LEAVES; bio = Biome.DESERT; fleurs = new Material[]{Material.DEAD_BUSH, Material.SHORT_DRY_GRASS};
                coffre.addAll(List.of(new ItemStack(Material.CACTUS, 2), new ItemStack(Material.ACACIA_SAPLING, 2), new ItemStack(Material.DIRT, 12), new ItemStack(Material.SUGAR_CANE, 2))); }
            case "givre" -> { haut = new Material[]{Material.SNOW_BLOCK, Material.SNOW_BLOCK, Material.GRASS_BLOCK}; terre = new Material[]{Material.DIRT, Material.COARSE_DIRT}; roche = new Material[]{Material.STONE, Material.ANDESITE, Material.STONE, Material.PACKED_ICE}; tronc = Material.SPRUCE_LOG; feuille = Material.SPRUCE_LEAVES; bio = Biome.SNOWY_TAIGA; fleurs = new Material[]{Material.SNOW};
                coffre.addAll(List.of(new ItemStack(Material.SPRUCE_SAPLING, 2), new ItemStack(Material.SWEET_BERRIES, 6), new ItemStack(Material.PUMPKIN_SEEDS, 2))); }
            default -> { haut = new Material[]{Material.GRASS_BLOCK}; terre = new Material[]{Material.DIRT}; roche = new Material[]{Material.STONE, Material.ANDESITE, Material.STONE, Material.DIORITE}; tronc = Material.CHERRY_LOG; feuille = Material.CHERRY_LEAVES; bio = Biome.CHERRY_GROVE; fleurs = new Material[]{Material.PINK_TULIP, Material.ALLIUM, Material.SHORT_GRASS, Material.OXEYE_DAISY};
                coffre.addAll(List.of(new ItemStack(Material.CHERRY_SAPLING, 2), new ItemStack(Material.SUGAR_CANE, 1), new ItemStack(Material.MELON_SEEDS, 2))); }
        }
        for (int i = -16; i < 16; i += 4) for (int j = -16; j < 16; j += 4) for (int h = y - 24; h < y + 40; h += 4) w.setBiome(x + i, h, z + j, bio);
        var top = c.sol(x, y, z, 7, 1.0, haut, terre, roche, minerai, .03);
        if (type.equals("dune")) for (long k : top) { int X = (int) (k >> 32), Z = (int) k; int l = y; while (w.getBlockAt(X, l - 1, Z).getType() != Material.AIR) l--; c.b(X, l, Z, Material.SANDSTONE); } // le sable ne tombe pas
        c.b(x - 3, y, z - 2, type.equals("dune") ? Material.SAND : Material.DIRT);
        c.arbre(x - 3, y + 1, z - 2, 4, 2.8, tronc, feuille);
        for (int i = 0; i < 26; i++) {
            int a = x + c.r.nextInt(15) - 7, d = z + c.r.nextInt(15) - 7;
            Block k = w.getBlockAt(a, y + 1, d); Material f = c.un(fleurs), s = w.getBlockAt(a, y, d).getType();
            if (c.sur(top, a, d) && k.isEmpty() && Math.abs(a - x - 2) + Math.abs(d - z) > 2 && (type.equals("cerisier") || type.equals("dune") || s == Material.SNOW_BLOCK)) k.setType(f, false);
        }
        c.b(x + 4, y + 1, z + 2, Material.OAK_FENCE); c.b(x + 4, y + 2, z + 2, Material.LANTERN);
        Block k = w.getBlockAt(x + 2, y + 1, z - 3);
        var data = (org.bukkit.block.data.type.Chest) Material.CHEST.createBlockData(); data.setFacing(BlockFace.SOUTH); k.setBlockData(data, false);
        var inv = ((Chest) k.getState()).getBlockInventory(); int slot = 0;
        for (ItemStack it : coffre) { inv.setItem(slot, it); slot += slot % 9 == 8 ? 1 : 2; }
        for (int h = 1; h <= 3; h++) { c.b(x + 2, y + h, z + 1, Material.AIR); c.b(x + 2, y + h, z, Material.AIR); }
        return new Location(w, x + 2.5, y + 1, z + 1.5, 180, 0);
    }

    // ---------- spawn ----------
    static net.kyori.adventure.text.Component accueil() { return Msg.mm("<#ff9fc0><b>" + fr.nuagine.api.Textes.NOM + "</b></#ff9fc0>\n<white>Tape <#ffd9a8>/menu</#ffd9a8> pour commencer"); }
    static void spawn(World w) {
        Construction c = new Construction(w, 2026); int y = 100;
        Material[] herbe = {Material.GRASS_BLOCK}, terre = {Material.DIRT}, roche = {Material.STONE, Material.ANDESITE, Material.DIORITE, Material.STONE, Material.CALCITE}, mine = {Material.AMETHYST_BLOCK, Material.PINK_TERRACOTTA, Material.COAL_ORE};
        for (int x = -64; x < 64; x += 4) for (int z = -64; z < 64; z += 4) for (int h = 60; h < 150; h += 4) w.setBiome(x, h, z, Biome.CHERRY_GROVE);
        var top = c.sol(0, y, 0, 26, .95, herbe, terre, roche, mine, .02);
        // place ronde et allées
        for (int x = -22; x <= 22; x++) for (int z = -22; z <= 22; z++) {
            double d = Math.hypot(x, z); if (!c.sur(top, x, z)) continue;
            if (d <= 9.5) c.b(x, y, z, d > 8.4 ? Material.PINK_TERRACOTTA : ((x + z) & 1) == 0 ? Material.SMOOTH_QUARTZ : Material.CALCITE);
            else if (Math.min(Math.abs(x), Math.abs(z)) <= 1) c.b(x, y, z, c.un(Material.STONE_BRICKS, Material.POLISHED_DIORITE, Material.CALCITE));
        }
        // fontaine
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x, z); if (d <= 4.3) { c.b(x, y, z, Material.SEA_LANTERN); c.b(x, y + 1, z, d > 3.2 ? Material.QUARTZ_BLOCK : Material.WATER); if (d > 3.2) c.b(x, y + 2, z, Material.QUARTZ_SLAB); } }
        c.boite(0, y + 1, 0, 0, y + 4, 0, Material.QUARTZ_PILLAR); c.b(0, y + 5, 0, Material.PEARLESCENT_FROGLIGHT); for (int[] q : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) c.b(q[0], y + 4, q[1], Material.QUARTZ_SLAB);
        // cerisiers
        for (int[] q : new int[][]{{13, 13}, {-13, 13}, {13, -13}, {-14, -12}, {19, 5}, {-19, -5}, {5, -20}, {-6, 19}}) if (c.sur(top, q[0], q[1])) c.arbre(q[0], y + 1, q[1], 5 + c.r.nextInt(2), 3.6, Material.CHERRY_LOG, Material.CHERRY_LEAVES);
        // étals (futurs marchands)
        c.etal(-13, y + 1, -4, Material.PINK_WOOL); c.etal(10, y + 1, -4, Material.RED_WOOL); c.etal(-13, y + 1, 4, Material.ORANGE_WOOL);
        // lanternes
        for (int[] q : new int[][]{{3, 11}, {-3, 11}, {3, -11}, {-3, -11}, {11, 3}, {-11, 3}, {3, 17}, {-3, 17}, {17, -3}, {-17, 3}}) if (c.sur(top, q[0], q[1])) { c.boite(q[0], y + 1, q[1], q[0], y + 2, q[1], Material.CHERRY_FENCE); c.b(q[0], y + 3, q[1], Material.LANTERN); }
        // îlots et ballons
        int[][] il = {{40, 8, 6, 6}, {-38, 5, 18, 7}, {28, 12, -34, 5}, {-30, -4, -32, 6}, {6, 9, 44, 5}};
        for (int[] q : il) { c.sol(q[0], y + q[1], q[2], q[3], 1.1, herbe, terre, roche, mine, .03); c.arbre(q[0], y + q[1] + 1, q[2], 4, 3, Material.CHERRY_LOG, Material.CHERRY_LEAVES); }
        c.ballon(24, y + 14, 20, Material.PINK_WOOL); c.ballon(-26, y + 18, -10, Material.RED_WOOL); c.ballon(-10, y + 22, -34, Material.ORANGE_WOOL);
        // fleurs
        for (int i = 0; i < 260; i++) { int x = c.r.nextInt(53) - 26, z = c.r.nextInt(53) - 26; if (c.sur(top, x, z) && w.getBlockAt(x, y, z).getType() == Material.GRASS_BLOCK && w.getBlockAt(x, y + 1, z).isEmpty()) c.b(x, y + 1, z, c.un(Material.PINK_TULIP, Material.SHORT_GRASS, Material.SHORT_GRASS, Material.OXEYE_DAISY, Material.ALLIUM)); }
        w.getChunkAt(0, 0).load();
        w.spawn(new Location(w, .5, y + 8.2, .5), TextDisplay.class, t -> {
            t.text(accueil()); t.setBillboard(Display.Billboard.CENTER); t.setBackgroundColor(Color.fromARGB(0, 0, 0, 0)); t.setShadowed(true); t.setPersistent(true);
            t.setTransformation(new org.bukkit.util.Transformation(new org.joml.Vector3f(), new org.joml.Quaternionf(), new org.joml.Vector3f(1.8f), new org.joml.Quaternionf()));
        });
    }
    private void etal(int x, int y, int z, Material laine) {
        for (int dx : new int[]{0, 3}) for (int dz : new int[]{0, 2}) boite(x + dx, y, z + dz, x + dx, y + 2, z + dz, Material.CHERRY_FENCE);
        boite(x + 1, y, z + 1, x + 2, y, z + 1, Material.BARREL); boite(x, y, z + 1, x, y, z + 1, Material.CHERRY_PLANKS); boite(x + 3, y, z + 1, x + 3, y, z + 1, Material.CHERRY_PLANKS);
        for (int i = -1; i <= 4; i++) boite(x + i, y + 3, z - 1, x + i, y + 3, z + 3, (i & 1) == 0 ? laine : Material.WHITE_WOOL);
        b(x + 1, y + 2, z + 1, Material.AIR); b(x + 2, y + 2, z + 1, Material.LANTERN);
        var d = (org.bukkit.block.data.type.Lantern) Material.LANTERN.createBlockData(); d.setHanging(true); w.getBlockAt(x + 2, y + 2, z + 1).setBlockData(d, false);
    }
    private void ballon(int x, int y, int z, Material laine) {
        for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) for (int k = -5; k <= 5; k++) { double d = i * i + j * j * .8 + k * k; if (d <= 27 && d > 15) b(x + i, y + j + 9, z + k, ((int) ((Math.atan2(k, i) + Math.PI) / (Math.PI / 4)) & 1) == 0 ? laine : Material.WHITE_WOOL); }
        for (int i : new int[]{-1, 1}) for (int k : new int[]{-1, 1}) boite(x + i, y + 1, z + k, x + i, y + 4, z + k, Material.CHERRY_FENCE);
        boite(x - 1, y, z - 1, x + 1, y, z + 1, Material.CHERRY_PLANKS); b(x, y + 1, z, Material.LANTERN);
    }
}
