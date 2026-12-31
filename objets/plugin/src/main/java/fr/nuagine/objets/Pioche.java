package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.IleInfo;
import java.util.*;
import org.bukkit.*;
import org.bukkit.attribute.*;
import org.bukkit.block.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.Damageable;

/** Casse aussi les deux voisins du bloc visé. Accroupi : un seul bloc, à la vitesse du diamant. */
final class Pioche implements Listener {
    private static final NamespacedKey VITE = new NamespacedKey("nuagineobjets", "accroupi");
    private final Jeu jeu; private final Set<UUID> vites = new HashSet<>(); private boolean encours;
    Pioche(Jeu jeu) { this.jeu = jeu; Bukkit.getScheduler().runTaskTimer(jeu.pl, () -> { for (UUID u : List.copyOf(vites)) { Player p = Bukkit.getPlayer(u); if (p == null) vites.remove(u); else regler(p, p.isSneaking()); } for (Player p : Bukkit.getOnlinePlayers()) if (p.isSneaking() && !vites.contains(p.getUniqueId())) regler(p, true); }, 1, 1); }

    private static int max(ItemStack o) { return o.getItemMeta() instanceof Damageable d && d.hasMaxDamage() ? d.getMaxDamage() : 1561; }
    /** Blocs encore possibles avant l'extinction. */
    private static int reste(ItemStack o) { return max(o) - 1 - Jeu.usure(o); }

    // ---------- accroupi ----------
    /** Annule le ralentissement tant que le joueur est accroupi avec la pioche allumée en main, et seulement là : aucun autre outil n'en profite. */
    private void regler(Player p, boolean accroupi) {
        ItemStack o = p.getInventory().getItemInMainHand(); boolean on = accroupi && Objets.est(o, "pioche") && reste(o) > 0; AttributeInstance a = p.getAttribute(Attribute.BLOCK_BREAK_SPEED); if (a == null || on == (a.getModifier(VITE) != null)) { if (!on) vites.remove(p.getUniqueId()); return; }
        if (!on) { a.removeModifier(VITE); vites.remove(p.getUniqueId()); return; }
        double v = 1; if (o.getItemMeta().getAttributeModifiers(Attribute.BLOCK_BREAK_SPEED) != null) for (var m : o.getItemMeta().getAttributeModifiers(Attribute.BLOCK_BREAK_SPEED)) if (m.getKey().equals(Objets.FREIN)) v = 1 + m.getAmount();
        a.addTransientModifier(new AttributeModifier(VITE, 1 / v - 1, AttributeModifier.Operation.MULTIPLY_SCALAR_1)); vites.add(p.getUniqueId());
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void accroupir(PlayerToggleSneakEvent e) { regler(e.getPlayer(), e.isSneaking()); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void changer(PlayerItemHeldEvent e) { regler(e.getPlayer(), false); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void echanger(PlayerSwapHandItemsEvent e) { regler(e.getPlayer(), false); }
    @EventHandler public void depart(PlayerQuitEvent e) { regler(e.getPlayer(), false); }

    // ---------- pouvoir ----------
    private boolean connu(Material m) { return m.name().endsWith("_ORE") || jeu.cfg.getStringList("pioche.blocs").contains(m.name()); }
    private boolean chezLui(Player p, Block b) { IleInfo i = jeu.api.ileEn(b.getLocation()); return i != null && i.estMembre(p.getUniqueId()); }
    /** Avant Nuagine, qui oublie les blocs posés quand ils sont cassés. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void casser(BlockBreakEvent e) {
        Player p = e.getPlayer(); Block b = e.getBlock(); if (encours || p.getGameMode() != GameMode.SURVIVAL || vites.contains(p.getUniqueId()) || p.isSneaking()) return;
        ItemStack o = p.getInventory().getItemInMainHand(); if (!Objets.est(o, "pioche") || reste(o) < 2 || !connu(b.getType()) || !chezLui(p, b) || Pont.pose(jeu.api, b)) return;
        var vise = p.rayTraceBlocks(7); BlockFace f = vise != null && b.equals(vise.getHitBlock()) && vise.getHitBlockFace() != null ? vise.getHitBlockFace() : BlockFace.NORTH; BlockFace d = BlockFace.UP;
        if (f == BlockFace.UP || f == BlockFace.DOWN) { float y = Math.floorMod((int) p.getYaw() + 45, 360) / 90; d = y % 2 == 0 ? BlockFace.EAST : BlockFace.SOUTH; }
        BlockFace dir = d; float dur = b.getType().getHardness(); String n = numero(o);
        // au battement suivant : la première casse et son butin sont alors terminés
        Bukkit.getScheduler().runTask(jeu.pl, () -> { if (b.isEmpty() || b.isLiquid()) for (Block v : new Block[]{b.getRelative(dir), b.getRelative(dir.getOppositeFace())}) aussi(p, v, dur, n); });
    }
    private static String numero(ItemStack o) { return Objets.est(o, "pioche") ? o.getPersistentDataContainer().getOrDefault(Objets.NUMERO, org.bukkit.persistence.PersistentDataType.STRING, "") : null; }
    private void aussi(Player p, Block v, float dur, String n) {
        ItemStack o = p.getInventory().getItemInMainHand(); if (!p.isOnline() || p.isDead() || p.getGameMode() != GameMode.SURVIVAL || !n.equals(numero(o)) || reste(o) < 1) return;
        // jamais un voisin bien plus dur que le bloc visé : on ne contourne pas le temps de minage
        if (!connu(v.getType()) || v.getType().getHardness() > dur * 2 + .01f || v.getWorld() != p.getWorld() || !chezLui(p, v) || Pont.pose(jeu.api, v)) return; Location c = v.getLocation().add(.5, .5, .5); boolean ok;
        encours = true; try { ok = p.breakBlock(v); } finally { encours = false; }
        if (ok) for (Player q : c.getNearbyPlayers(16)) if (!jeu.de(q.getUniqueId()).muet) q.spawnParticle(Particle.CHERRY_LEAVES, c, 2, .3, .3, .3, 0);
    }

    // ---------- usure : elle s'éteint, elle ne casse jamais ----------
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void user(PlayerItemDamageEvent e) {
        ItemStack o = e.getItem(); if (!Objets.est(o, "pioche")) return; int r = reste(o); if (e.getDamage() < r) return;
        e.setDamage(Math.max(0, r)); if (r <= 0) { e.setCancelled(true); return; } Player p = e.getPlayer(); String n = numero(o);
        Bukkit.getScheduler().runTask(jeu.pl, () -> { for (int k = 0; k < p.getInventory().getSize(); k++) { ItemStack x = p.getInventory().getItem(k); if (x == null || !n.equals(numero(x))) continue; jeu.objets.etat(x, true); p.getInventory().setItem(k, x); regler(p, false); non(p, "Ta pioche s'est éteinte. Répare-la à la Forge avec un éclat d'aube."); return; } });
    }
}
