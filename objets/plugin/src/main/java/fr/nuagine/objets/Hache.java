package fr.nuagine.objets;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

/** La première bûche cassée, le reste de l'arbre tombe tout seul, du bas vers le haut. Vrais arbres seulement ; accroupi : hache normale. */
final class Hache implements Listener {
    private static final int LOIN = 12, TOUT = 512;       // distance du pied ; bûches regardées pour reconnaître un gros arbre
    private static final class Chute { Deque<Block> reste; Material bois; Location pied; String numero; int attente; }
    private final Jeu jeu; private final Map<UUID, Chute> chutes = new HashMap<>(); private boolean encours;
    Hache(Jeu jeu) { this.jeu = jeu; Bukkit.getScheduler().runTaskTimer(jeu.pl, () -> chutes.entrySet().removeIf(e -> !avancer(Bukkit.getPlayer(e.getKey()), e.getValue())), 1, 1); }
    boolean encours() { return encours; }
    private int rythme() { return Math.max(4, jeu.cfg.getInt("hache.rythme", 14)); }

    /** Avant Nuagine, qui oublie les blocs posés quand ils sont cassés. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void casser(BlockBreakEvent e) {
        if (encours) return; Player p = e.getPlayer(); Block b = e.getBlock(); var c = chutes.get(p.getUniqueId());
        if (c != null) { if (b.getBlockData() instanceof org.bukkit.block.data.Ageable || b.getType().getHardness() > 0 && !Tag.LEAVES.isTagged(b.getType())) c.attente = rythme(); return; }           // pendant qu'il casse autre chose, l'arbre attend : jamais deux récoltes à la fois
        ItemStack o = p.getInventory().getItemInMainHand(); if (p.getGameMode() != GameMode.SURVIVAL || p.isSneaking() || !Objets.est(o, "hache") || Outils.reste(o) < 2 || !Tag.LOGS.isTagged(b.getType()) || !Outils.chezLui(jeu, p, b.getLocation()) || jeu.api.pose(b)) return;
        var l = arbre(p, b); if (l.isEmpty()) return; c = new Chute(); c.reste = l; c.bois = b.getType(); c.pied = b.getLocation(); c.numero = Outils.numero(o); c.attente = rythme(); chutes.put(p.getUniqueId(), c);
    }
    private boolean bonne(Player p, Block v, Material bois) { return v.getType() == bois && Outils.chezLui(jeu, p, v.getLocation()) && !jeu.api.pose(v); }
    /** Les autres bûches de l'arbre, de la plus basse à la plus haute ; vide si ce n'est pas un vrai arbre (il faut des feuilles qui ont poussé). */
    private Deque<Block> arbre(Player p, Block b) {
        int max = Math.clamp(jeu.cfg.getInt("hache.buches", 64), 1, 256) - 1; var vus = new LinkedHashSet<Block>(List.of(b)); var file = new ArrayDeque<Block>(vus); var feuilles = new HashSet<Block>();
        while (!file.isEmpty()) {
            Block a = file.poll();
            for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                Block v = a.getRelative(x, y, z); if (!v.getWorld().isChunkLoaded(v.getX() >> 4, v.getZ() >> 4)) continue;
                if (Math.abs(x) + Math.abs(y) + Math.abs(z) == 1 && v.getBlockData() instanceof Leaves f && !f.isPersistent()) feuilles.add(v);
                if (v.getY() >= b.getY() && vus.size() < TOUT && !vus.contains(v) && bonne(p, v, b.getType())) { vus.add(v); file.add(v); }
            }
        }
        vus.remove(b); if (feuilles.size() < 4) return new ArrayDeque<>(); var l = new ArrayList<>(vus); l.sort(java.util.Comparator.comparingInt(Block::getY)); return new ArrayDeque<>(l.subList(0, Math.min(max, l.size())));
    }
    /** Un battement ; faux quand la chute est finie ou s'arrête. */
    private boolean avancer(Player p, Chute c) {
        if (p == null || p.isDead() || p.getGameMode() != GameMode.SURVIVAL || p.getWorld() != c.pied.getWorld() || p.getLocation().distanceSquared(c.pied) > LOIN * LOIN) return false; if (--c.attente > 0) return true;
        Block v = null; while (v == null && !c.reste.isEmpty()) { v = c.reste.poll(); if (!bonne(p, v, c.bois)) v = null; } if (v == null || Outils.trouver(p, c.numero) < 0) return false;
        ItemStack o = p.getInventory().getItem(Outils.trouver(p, c.numero)); if (Outils.reste(o) < 1) return false;
        Location l = v.getLocation().add(.5, .5, .5); boolean ok; encours = true; try { ok = p.breakBlock(v); } finally { encours = false; } if (!ok) return false;      // refusé par une protection : on n'insiste pas
        boolean allumee = Outils.user(jeu, p, c.numero); Outils.petales(jeu, l); c.attente = rythme(); return allumee && !c.reste.isEmpty();
    }
}
