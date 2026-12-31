# Climat du type d'île sur toute sa case (pas dans la 0.6.2)

Code de la discussion 1 (Base), essayé par elle sur 7be615c. Reporté par Coordination : à étudier avec les Ambiances.
À savoir : sur une île « givre » déjà en ligne, la neige et le gel s'étendent à toute la case ; l'eau à ciel ouvert hors du départ peut geler.

1. Nouveau fichier `plugin/src/main/java/fr/nuagine/Climat.java` :

```java
package fr.nuagine;

import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.event.*;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;

/**
 * Donne à toute la case d'une île (512 blocs) le climat de son type, et pas seulement à l'île de départ : même pluie ou même neige partout.
 * Chaque morceau est réglé une seule fois, quand il se charge, avant d'être montré. Règle seulement le climat : n'enlève jamais ni neige ni glace.
 */
final class Climat implements Listener {
    private final Nuagine pl; private final NamespacedKey fait;
    Climat(Nuagine pl) { this.pl = pl; fait = new NamespacedKey(pl, "climat"); for (Chunk c : pl.monde.getLoadedChunks()) regler(c); }

    static Biome de(String type) { return switch (type) { case "dune" -> Biome.DESERT; case "givre" -> Biome.SNOWY_TAIGA; default -> Biome.CHERRY_GROVE; }; }
    @EventHandler public void charge(ChunkLoadEvent e) { if (e.getWorld() == pl.monde) regler(e.getChunk()); }
    /** Morceaux chargés avant que l'île existe (terrain préparé d'avance) : à appeler avant d'y envoyer le joueur. */
    void ile(Ile i) { for (int x = -16; x < 16; x++) for (int z = -16; z < 16; z++) if (pl.monde.isChunkLoaded((i.x >> 4) + x, (i.z >> 4) + z)) regler(pl.monde.getChunkAt((i.x >> 4) + x, (i.z >> 4) + z)); }

    private void regler(Chunk c) {
        int X = c.getX() << 4, Z = c.getZ() << 4; Ile i = pl.iles.enCase(X + 8, Z + 8); if (i == null) return;
        var d = c.getPersistentDataContainer(); if (i.type.equals(d.get(fait, PersistentDataType.STRING))) return;
        Biome b = de(i.type); for (int y = pl.monde.getMinHeight(); y < pl.monde.getMaxHeight(); y += 4) for (int x = 0; x < 16; x += 4) for (int z = 0; z < 16; z += 4) pl.monde.setBiome(X + x, y, Z + z, b);
        d.set(fait, PersistentDataType.STRING, i.type);
    }
}
```

2. `Iles.java` : dans `a(int x, int z)`, `Ile i = enCase(x, z);`, puis dans `livrer()`, après `sauver(i);` : `pl.climat.ile(i);`. Nouvelle méthode :

```java
/** L'île dont la case (512 blocs) contient ce point, même hors de sa zone, ou null. */
Ile enCase(int x, int z) { return parCase.get(cle(Math.floorDiv(x + PAS / 2, PAS), Math.floorDiv(z + PAS / 2, PAS))); }
```

3. `Nuagine.java` : champ `Climat climat;` et, après l'enregistrement de `point` : `pm.registerEvents(climat = new Climat(this), this);`
