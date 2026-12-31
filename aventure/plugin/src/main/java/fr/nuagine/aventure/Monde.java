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

/** Le monde des donjons : vide, à part, jamais enregistré après sa construction. Vers l'est, les copies, tous les 512 blocs ; vers le sud, les chapitres, tous les 1024 blocs. */
final class Monde {
    static final String NOM = "nuagine_aventure"; static final int ECART = 512, ZONE = 1024;
    private record Trait(BlockData b, int x, int y, int z, int n) {}
    private record Chantier(Chapitre c, int i) {}
    private final NuagineAventure pl; final World w; private final Path marque; private final Set<String> pretes = new TreeSet<>(); private final Map<String, String> versions = new TreeMap<>();

    Monde(NuagineAventure pl, Collection<Chapitre> chapitres, int copies) throws IOException {
        this.pl = pl; Path d = Bukkit.getWorldContainer().toPath().resolve(NOM); marque = d.resolve("construit.txt");
        for (Chapitre c : chapitres) try (var in = c.blocs()) { versions.put(c.id, c.zone + "-" + Integer.toHexString(Arrays.hashCode(in.readAllBytes()))); }
        // une ligne par chapitre : identifiant, version, copies bâties. Un chapitre nouveau s'ajoute ; un décor changé fait tout rebâtir. Aucune affaire de joueur n'est ici.
        boolean refaire = !Files.exists(marque); if (!refaire) for (String l : Files.readAllLines(marque)) { String[] v = l.split(" "); if (v.length < 2 || versions.containsKey(v[0]) && !versions.get(v[0]).equals(v[1])) refaire = true; else for (int k = 2; k < v.length; k++) pretes.add(v[0] + " " + v[k]); }
        if (refaire) { pretes.clear(); for (String s : List.of("region", "entities", "poi")) effacer(d.resolve(s)); }
        w = new WorldCreator(NOM).generator(new Vide()).generateStructures(false).createWorld();
        w.setAutoSave(false); w.setViewDistance(5); w.setSendViewDistance(5); w.setSimulationDistance(3); w.setDifficulty(Difficulty.EASY); w.setPVP(false); w.setTime(5000); w.setStorm(false);
        for (var g : List.of(GameRules.ADVANCE_TIME, GameRules.ADVANCE_WEATHER, GameRules.SPAWN_MOBS, GameRules.MOB_GRIEFING, GameRules.MOB_DROPS, GameRules.SPAWN_PATROLS, GameRules.SPAWN_WANDERING_TRADERS, GameRules.SPAWN_PHANTOMS)) w.setGameRule(g, false);
        w.setGameRule(GameRules.RANDOM_TICK_SPEED, 0); w.setGameRule(GameRules.KEEP_INVENTORY, true); w.setGameRule(GameRules.IMMEDIATE_RESPAWN, true);
        var file = new ArrayDeque<Chantier>(); for (Chapitre c : chapitres) for (int i = 0; i < copies; i++) if (!prete(c, i)) file.add(new Chantier(c, i));
        construire(null, List.of(), file);
    }
    private static void effacer(Path d) throws IOException { if (!Files.exists(d)) return; try (var s = Files.walk(d)) { for (Path p : s.sorted(Comparator.reverseOrder()).toList()) Files.delete(p); } }
    boolean prete(Chapitre c, int i) { return pretes.contains(c.id + " " + i); }

    private static List<Trait> lire(Chapitre c) throws IOException {
        try (var r = new BufferedReader(new InputStreamReader(new GZIPInputStream(c.blocs()), StandardCharsets.UTF_8))) {
            var pal = new ArrayList<BlockData>(); for (String s; !(s = r.readLine()).isEmpty(); ) pal.add(Bukkit.createBlockData(s));
            var l = new ArrayList<Trait>(); for (String s; (s = r.readLine()) != null; ) { String[] v = s.split(" "); l.add(new Trait(pal.get(Integer.parseInt(v[0])), Integer.parseInt(v[1]), Integer.parseInt(v[2]), Integer.parseInt(v[3]), Integer.parseInt(v[4]))); }
            return l;
        }
    }
    /** Une copie après l'autre, 8 millisecondes par tour au plus : le serveur ne ralentit pas. */
    private void construire(Chapitre avant, List<Trait> lus, ArrayDeque<Chantier> file) throws IOException {
        if (file.isEmpty()) return; var q = file.poll(); Chapitre c = q.c; int i = q.i, dx = i * ECART, dz = c.zone * ZONE; List<Trait> l = c == avant ? lus : lire(c); pl.getLogger().info("Construction du donjon " + c.id + ", copie " + (i + 1) + "...");
        charger(c, i, () -> new BukkitRunnable() { int k; @Override public void run() {
            long fin = System.nanoTime() + 8_000_000;
            while (k < l.size() && System.nanoTime() < fin) { Trait t = l.get(k++); for (int x = 0; x < t.n; x++) w.getBlockAt(dx + t.x + x, t.y, dz + t.z).setBlockData(t.b, false); }
            if (k < l.size()) return;
            cancel(); w.save(true);      // vraiment sur le disque avant de noter la copie prête ; seulement à la construction
             pretes.add(c.id + " " + i); liberer(c, i);
            try { ecrire(); } catch (IOException e) { pl.getLogger().warning("Marque du donjon non écrite : " + e); }
            pl.getLogger().info("Donjon prêt : " + c.id + ", copie " + (i + 1) + "."); pl.placeLibre(); try { construire(c, l, file); } catch (IOException e) { pl.getLogger().warning("Donjon non bâti : " + e); }
        }}.runTaskTimer(pl, 1, 1));
    }
    private void ecrire() throws IOException { var l = new ArrayList<String>(); versions.forEach((id, v) -> { var t = new StringBuilder(id + " " + v); for (String p : pretes) if (p.startsWith(id + " ")) t.append(p.substring(id.length())); l.add(t.toString()); }); Path neuf = marque.resolveSibling("construit.neuf"); Files.write(neuf, l); Files.move(neuf, marque, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
    /** Garde la copie en mémoire tant qu'un groupe y joue. */
    void charger(Chapitre c, int i, Runnable suite) {
        int[] b = morceaux(c, i); w.getChunksAtAsync(b[0], b[1], b[2], b[3], true, () -> { if (!pl.isEnabled()) return; for (int x = b[0]; x <= b[2]; x++) for (int z = b[1]; z <= b[3]; z++) w.addPluginChunkTicket(x, z, pl); suite.run(); });
    }
    void liberer(Chapitre c, int i) { int[] b = morceaux(c, i); for (int x = b[0]; x <= b[2]; x++) for (int z = b[1]; z <= b[3]; z++) w.removePluginChunkTicket(x, z, pl); }
    private static int[] morceaux(Chapitre c, int i) { int[] b = c.r.bornes; int x = i * ECART, z = c.zone * ZONE; return new int[]{x + b[0] >> 4, z + b[1] >> 4, x + b[2] >> 4, z + b[3] >> 4}; }

    private static final class Vide extends ChunkGenerator {
        @Override public Location getFixedSpawnLocation(World w, Random r) { return new Location(w, .5, 101, 24.5); }
        @Override public BiomeProvider getDefaultBiomeProvider(WorldInfo i) {
            Biome b = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(io.papermc.paper.registry.RegistryKey.BIOME).get(new NamespacedKey("nuagine_aventure", "aube")); Biome k = b == null ? Biome.THE_VOID : b;
            return new BiomeProvider() { @Override public Biome getBiome(WorldInfo w, int x, int y, int z) { return k; } @Override public List<Biome> getBiomes(WorldInfo w) { return List.of(k); } };
        }
    }
}
