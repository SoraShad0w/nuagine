package fr.nuagine.aventure;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.*;
import org.bukkit.scheduler.BukkitRunnable;

/** Le monde du donjon : vide, à part, jamais enregistré après sa construction. Les copies sont à 512 blocs les unes des autres. */
final class Monde {
    static final String NOM = "nuagine_aventure"; static final int ECART = 512;
    private static final int X0 = -4, X1 = 3, Z0 = -14, Z1 = 2;      // morceaux de terrain d'une copie, bords compris
    private record Trait(BlockData b, int x, int y, int z, int n) {}
    private final NuagineAventure pl; final World w; private final Path marque; private final Set<Integer> pretes = new HashSet<>(); private String version;

    Monde(NuagineAventure pl, int copies) throws IOException {
        this.pl = pl; Path d = Bukkit.getWorldContainer().toPath().resolve(NOM); marque = d.resolve("construit.txt");
        try (var in = pl.getClass().getResourceAsStream("/chapitre1.txt.gz")) { version = Integer.toHexString(Arrays.hashCode(in.readAllBytes())); }
        List<String> lu = Files.exists(marque) ? Files.readAllLines(marque) : List.of();
        if (lu.isEmpty() || !lu.getFirst().equals(version)) for (String s : List.of("region", "entities", "poi")) effacer(d.resolve(s));     // décor changé : on rebâtit tout. Aucune affaire de joueur n'est ici.
        else for (String s : lu.subList(1, lu.size())) pretes.add(Integer.parseInt(s));
        w = new WorldCreator(NOM).generator(new Vide()).generateStructures(false).createWorld();
        w.setAutoSave(false); w.setViewDistance(5); w.setSendViewDistance(5); w.setSimulationDistance(3); w.setDifficulty(Difficulty.EASY); w.setPVP(false); w.setTime(5000); w.setStorm(false);
        for (var g : List.of(GameRules.ADVANCE_TIME, GameRules.ADVANCE_WEATHER, GameRules.SPAWN_MOBS, GameRules.MOB_GRIEFING, GameRules.MOB_DROPS, GameRules.SPAWN_PATROLS, GameRules.SPAWN_WANDERING_TRADERS, GameRules.SPAWN_PHANTOMS)) w.setGameRule(g, false);
        w.setGameRule(GameRules.RANDOM_TICK_SPEED, 0); w.setGameRule(GameRules.KEEP_INVENTORY, true); w.setGameRule(GameRules.IMMEDIATE_RESPAWN, true);
        var file = new ArrayDeque<Integer>(); for (int i = 0; i < copies; i++) if (!pretes.contains(i)) file.add(i);
        if (!file.isEmpty()) construire(lire(), file);
    }
    private static void effacer(Path d) throws IOException { if (!Files.exists(d)) return; try (var s = Files.walk(d)) { for (Path p : s.sorted(Comparator.reverseOrder()).toList()) Files.delete(p); } }
    boolean prete(int i) { return pretes.contains(i); }

    private static List<Trait> lire() throws IOException {
        try (var r = new BufferedReader(new InputStreamReader(new GZIPInputStream(Monde.class.getResourceAsStream("/chapitre1.txt.gz")), StandardCharsets.UTF_8))) {
            var pal = new ArrayList<BlockData>(); for (String s; !(s = r.readLine()).isEmpty(); ) pal.add(Bukkit.createBlockData(s));
            var l = new ArrayList<Trait>(); for (String s; (s = r.readLine()) != null; ) { String[] v = s.split(" "); l.add(new Trait(pal.get(Integer.parseInt(v[0])), Integer.parseInt(v[1]), Integer.parseInt(v[2]), Integer.parseInt(v[3]), Integer.parseInt(v[4]))); }
            return l;
        }
    }
    /** Une copie après l'autre, 8 millisecondes par tour au plus : le serveur ne ralentit pas. */
    private void construire(List<Trait> l, ArrayDeque<Integer> file) {
        if (file.isEmpty()) return; int i = file.poll(), dx = i * ECART; pl.getLogger().info("Construction du donjon, copie " + (i + 1) + "...");
        charger(i, () -> new BukkitRunnable() { int k; @Override public void run() {
            long fin = System.nanoTime() + 8_000_000;
            while (k < l.size() && System.nanoTime() < fin) { Trait t = l.get(k++); for (int x = 0; x < t.n; x++) w.getBlockAt(dx + t.x + x, t.y, t.z).setBlockData(t.b, false); }
            if (k < l.size()) return;
            cancel(); w.save(); pretes.add(i); liberer(i);
            try { var s = new ArrayList<String>(List.of(version)); pretes.forEach(p -> s.add("" + p)); Files.write(marque, s); } catch (IOException e) { pl.getLogger().warning("Marque du donjon non écrite : " + e); }
            pl.getLogger().info("Donjon prêt, copie " + (i + 1) + "."); pl.placeLibre(); construire(l, file);
        }}.runTaskTimer(pl, 1, 1));
    }
    /** Garde la copie en mémoire tant qu'un groupe y joue. */
    void charger(int i, Runnable suite) {
        int c = i * ECART >> 4; w.getChunksAtAsync(c + X0, Z0, c + X1, Z1, true, () -> { if (!pl.isEnabled()) return; for (int x = X0; x <= X1; x++) for (int z = Z0; z <= Z1; z++) w.addPluginChunkTicket(c + x, z, pl); suite.run(); });
    }
    void liberer(int i) { int c = i * ECART >> 4; for (int x = X0; x <= X1; x++) for (int z = Z0; z <= Z1; z++) w.removePluginChunkTicket(c + x, z, pl); }

    private static final class Vide extends ChunkGenerator {
        @Override public Location getFixedSpawnLocation(World w, Random r) { return new Location(w, .5, 101, 24.5); }
        @Override public BiomeProvider getDefaultBiomeProvider(WorldInfo i) {
            Biome b = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(io.papermc.paper.registry.RegistryKey.BIOME).get(new NamespacedKey("nuagine_aventure", "aube")); Biome k = b == null ? Biome.THE_VOID : b;
            return new BiomeProvider() { @Override public Biome getBiome(WorldInfo w, int x, int y, int z) { return k; } @Override public List<Biome> getBiomes(WorldInfo w) { return List.of(k); } };
        }
    }
}
