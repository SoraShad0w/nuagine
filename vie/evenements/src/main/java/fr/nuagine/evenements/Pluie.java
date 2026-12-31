package fr.nuagine.evenements;

import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

/** Des fleurs tombent autour des joueurs présents au spawn. Elles ne se ramassent qu'ici, jamais dans l'inventaire. */
final class Pluie extends Evenement {
    private static final double RAYON = 45;
    private final NuagineEvenements pl; private final Location spawn = Api.get().spawn(); private final int valeur, maximum; private final Map<UUID, Integer> prises = new HashMap<>(); private final Map<Item, Long> fleurs = new HashMap<>();
    Pluie(NuagineEvenements pl, long fin) { super(Type.PLUIE.nom, fin); this.pl = pl; valeur = Math.max(1, pl.getConfig().getInt("pluie.petale")); maximum = Math.max(valeur, pl.getConfig().getInt("pluie.maximum")); }
    @Override String regle() { return "Viens au <#ffd9a8>/spawn</#ffd9a8> ramasser les fleurs qui tombent !"; }

    private boolean ici(Location l) { return l.getWorld() == spawn.getWorld() && Math.abs(l.getX() - spawn.getX()) < RAYON && Math.abs(l.getZ() - spawn.getZ()) < RAYON && Math.abs(l.getY() - spawn.getY()) < 40; }

    @Override void battre(int t) {
        var l = new ArrayList<Player>(); for (Player p : spawn.getWorld().getPlayers()) if (ici(p.getLocation()) && p.getGameMode() != GameMode.SPECTATOR) l.add(p);
        ramasser(l); if (t % 4 != 0) return; long now = System.currentTimeMillis();
        fleurs.entrySet().removeIf(e -> { if (e.getKey().isValid() && now < e.getValue() && ici(e.getKey().getLocation())) return false; e.getKey().remove(); return true; });
        for (Player p : l) { p.spawnParticle(Particle.CHERRY_LEAVES, p.getLocation().add(0, 7, 0), 12, 8, 2, 8, 0); if (fleurs.size() < 60 && prises.getOrDefault(p.getUniqueId(), 0) * valeur < maximum) tomber(p.getLocation()); }
    }
    /** Cherche un endroit libre près du joueur et y fait tomber une fleur. */
    private void tomber(Location c) {
        var r = ThreadLocalRandom.current();
        for (int essai = 0; essai < 8; essai++) {
            double a = r.nextDouble(Math.TAU), d = r.nextDouble(3, 11); Location q = c.clone().add(Math.cos(a) * d, 0, Math.sin(a) * d); if (!ici(q) || !q.isChunkLoaded()) continue; Block b = null;
            for (int y = 2; y >= -4 && b == null; y--) { Block x = q.getWorld().getBlockAt(q.getBlockX(), c.getBlockY() + y, q.getBlockZ()); if (x.getType().isSolid() && x.getRelative(0, 1, 0).isPassable() && !x.getRelative(0, 1, 0).isLiquid() && x.getRelative(0, 2, 0).isPassable()) b = x; }
            if (b == null) continue; int h = 2; while (h < 9 && b.getRelative(0, h + 1, 0).isPassable()) h++;
            Item i = q.getWorld().dropItem(b.getLocation().add(.5, h, .5), new ItemStack(Material.PINK_PETALS), x -> { x.setPersistent(false); x.setCanMobPickup(false); x.setCanPlayerPickup(false); x.setUnlimitedLifetime(true); x.setVelocity(new org.bukkit.util.Vector()); });
            fleurs.put(i, System.currentTimeMillis() + 25_000); return;
        }
    }
    private void ramasser(List<Player> l) {
        for (var it = fleurs.keySet().iterator(); it.hasNext(); ) {
            Item f = it.next(); Location q = f.getLocation(); Player p = null; double m = 1.7 * 1.7;
            for (Player j : l) { double d = j.getLocation().add(0, .5, 0).distanceSquared(q); if (d < m && prises.getOrDefault(j.getUniqueId(), 0) * valeur < maximum) { m = d; p = j; } }
            if (p == null) continue; it.remove(); f.remove(); int g = Math.min(maximum, prises.merge(p.getUniqueId(), 1, Integer::sum) * valeur);
            p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .5f, 1.6f); p.sendActionBar(Textes.mm(g >= maximum ? "<#ffb4cf>%s</#ffb4cf>  <#ffe9dc>Panier plein, bravo !" : "<#ffb4cf>%s", "+" + Textes.petales(g)));
        }
    }
    @Override void terminer() {
        fleurs.keySet().forEach(Entity::remove); fleurs.clear(); pl.annoncer("La pluie de pétales est finie.");
        for (var e : prises.entrySet()) { long g = Math.min(maximum, (long) e.getValue() * valeur); Player p = Bukkit.getPlayer(e.getKey()); pl.payer(e.getKey(), g, nom); if (p != null) { Textes.ok(p, "Tu as ramassé <#ffd9a8>%s</#ffd9a8> !", Textes.petales(g)); if (Reglage.EVENEMENTS.actif(p)) Sons.jouer(p, "petales", null, 1); } }
    }
}
