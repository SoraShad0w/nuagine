package fr.nuagine.arbre;

import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.*;

/** Le chef vise un bloc de son île : l'arbre s'y montre, à lui seul, avec la place qu'il prendra une fois grand. */
final class Placement implements Listener {
    private static final int DUREE = 1200, PORTEE = 24;
    private final class Essai { final int ile, fin = Bukkit.getCurrentTick() + DUREE; final List<ItemDisplay> pieces = new ArrayList<>(); Block vise; String refus; Essai(int ile) { this.ile = ile; } void effacer() { pieces.forEach(Entity::remove); pieces.clear(); } }
    private final NuagineArbre pl; private final Map<UUID, Essai> essais = new HashMap<>(); private int n;
    Placement(NuagineArbre pl) { this.pl = pl; Bukkit.getPluginManager().registerEvents(this, pl); Bukkit.getScheduler().runTaskTimer(pl, this::battre, 3, 3); }

    void commencer(Player p) {
        IleInfo i = pl.sienne(p); if (i == null) return; IleInfo ici = pl.api.ileEn(p.getLocation());
        if (ici == null || ici.id() != i.id()) { Textes.non(p, "Va d'abord sur ton île."); return; } if (!i.prete()) { Textes.non(p, "Ton île est en cours de création."); return; }
        long reste = pl.attente(i.id()); if (reste > 0) { Textes.non(p, "Tu pourras le déplacer dans %s min.", (reste + 59_999) / 60_000); return; }
        finir(p); essais.put(p.getUniqueId(), new Essai(i.id())); p.closeInventory(); Textes.ok(p, "Regarde l'endroit voulu, puis <#ffd9a8>clic gauche</#ffd9a8>. Le cercle montre la place de l'arbre une fois grand.");
    }
    private void finir(Player p) { Essai e = essais.remove(p.getUniqueId()); if (e != null) e.effacer(); }
    void toutFinir() { essais.values().forEach(Essai::effacer); essais.clear(); }

    private void battre() {
        n++;
        for (UUID u : List.copyOf(essais.keySet())) {
            Player p = Bukkit.getPlayer(u); Essai e = essais.get(u); IleInfo ici = p == null ? null : pl.api.ileEn(p.getLocation());
            if (p == null || Bukkit.getCurrentTick() > e.fin || ici == null || ici.id() != e.ile) { if (p != null) { Textes.ok(p, "Placement annulé."); finir(p); } else essais.remove(u).effacer(); continue; }
            var r = p.rayTraceBlocks(PORTEE, FluidCollisionMode.NEVER); Block b = r == null || r.getHitBlock() == null ? null : r.getHitBlock().isPassable() ? r.getHitBlock().getRelative(BlockFace.DOWN) : r.getHitBlock();
            e.refus = b == null ? "Regarde un bloc un peu plus près." : refus(ici, b);
            if (e.refus != null) { e.vise = null; e.effacer(); } else { if (!b.equals(e.vise)) montrer(p, e, b); if (n % 3 == 0) cercle(p, b); }
            p.sendActionBar(Textes.mm(e.refus != null ? Textes.NON + e.refus : "<#ffe9dc><#ffd9a8>Clic gauche</#ffd9a8> : planter ici   <#ffd9a8>S'accroupir</#ffd9a8> : annuler"));
        }
    }
    /** Pourquoi l'arbre ne peut pas être posé sur ce bloc, ou null. */
    String refus(IleInfo i, Block b) {
        if (!b.isSolid() || !b.getRelative(BlockFace.UP).isPassable()) return "Il lui faut un sol plein et dégagé."; int d = i.taille() / 2; double r = pl.modeles.rayon(), x = b.getX() + .5 - i.centreX(), z = b.getZ() + .5 - i.centreZ();
        if (b.getY() + 20 > b.getWorld().getMaxHeight()) return "C'est trop haut."; return x - r < -d || z - r < -d || x + r > d || z + r > d ? "Trop près du bord : l'arbre dépasserait de ton île." : null;
    }
    private void montrer(Player p, Essai e, Block b) {
        e.vise = b; var l = b.getLocation().add(.5, 1, .5); if (!e.pieces.isEmpty() && e.pieces.stream().allMatch(Entity::isValid)) { e.pieces.forEach(d -> d.teleport(l)); return; } e.effacer();
        Arbre a = pl.arbre(e.ile); int[] v = pl.voisins.niveaux(e.ile, new int[Branche.values().length]); int age = a != null ? a.affiche() : pl.ageDes(v);
        pl.modeles.arbre(age, v).values().forEach(m -> e.pieces.add(l.getWorld().spawn(l, ItemDisplay.class, d -> { d.setPersistent(false); d.setVisibleByDefault(false); d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE); d.setItemStack(pl.modeles.objet(m)); d.setTransformation(Modeles.taille(m, 1, 0)); d.setBrightness(new Display.Brightness(15, 15)); d.setTeleportDuration(3); d.setGlowing(true); d.setGlowColorOverride(Color.fromRGB(0xff9fc0)); })));
        e.pieces.forEach(d -> p.showEntity(pl, d));
    }
    private void cercle(Player p, Block b) { double r = pl.modeles.rayon(); for (int k = 0; k < 40; k++) { double x = k * Math.PI / 20; p.spawnParticle(Particle.DUST, b.getX() + .5 + Math.cos(x) * r, b.getY() + 1.4, b.getZ() + .5 + Math.sin(x) * r, 1, 0, 0, 0, 0, new Particle.DustOptions(Color.fromRGB(k % 2 == 0 ? 0xff9fc0 : 0xffe9a0), 1.5f)); } }

    @EventHandler(priority = EventPriority.LOWEST) public void clic(PlayerInteractEvent e) {
        Player p = e.getPlayer(); Essai x = essais.get(p.getUniqueId()); if (x == null || e.getAction() == Action.PHYSICAL) return; e.setCancelled(true); if (x.vise == null) { if (x.refus != null) Textes.non(p, x.refus); return; }
        IleInfo i = pl.sienne(p); Block b = x.vise; String non = i == null || i.id() != x.ile ? "" : refus(i, b); if (non != null) { if (!non.isEmpty()) Textes.non(p, non); return; }
        finir(p); p.sendActionBar(net.kyori.adventure.text.Component.empty()); pl.planter(p, i, b);
    }
    @EventHandler public void accroupi(PlayerToggleSneakEvent e) { if (e.isSneaking() && essais.containsKey(e.getPlayer().getUniqueId())) { finir(e.getPlayer()); Textes.ok(e.getPlayer(), "Placement annulé."); } }
    @EventHandler public void part(PlayerQuitEvent e) { finir(e.getPlayer()); }
}
