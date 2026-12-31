package fr.nuagine.metiers;

import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.*;

/** Les six pouvoirs du niveau 25 (etudes/pouvoirs-metiers.md). Du confort, jamais de pétales. Sur son île seulement, sauf Fil solide. */
final class Pouvoirs implements Listener {
    private static final int FEUILLES = 200, CHUTE = 40, PAS = 4;
    private final NuagineMetiers pl; private final Map<String, Long> repos = new HashMap<>();
    Pouvoirs(NuagineMetiers pl) { this.pl = pl; var s = pl.getServer(); s.getPluginManager().registerEvents(this, pl); s.getScheduler().runTaskTimer(pl, this::champs, 20, 10); }

    private static String cle(Metier m) { return "COUPE_" + m.name(); }
    boolean coupe(UUID u, Metier m) { return pl.lire(u, cle(m)) != 0; }
    void basculer(Player p, Metier m) { pl.noter(p.getUniqueId(), cle(m), coupe(p.getUniqueId(), m) ? 0 : 1); }
    private boolean actif(Player p, Metier m) { return pl.recompenses.a(p.getUniqueId(), m, Palier.POUVOIR) && !coupe(p.getUniqueId(), m); }
    private boolean chezLui(Player p, Location l) { if (l.getWorld() != pl.api.monde()) return false; IleInfo i = pl.api.ileEn(l); return i != null && i.estMembre(p.getUniqueId()); }
    /** Vrai si ce délai est passé, et le relance. */
    private boolean pret(Player p, String quoi, int secondes) { long t = System.currentTimeMillis(); String k = p.getUniqueId() + quoi; if (repos.getOrDefault(k, 0L) > t) return false; repos.put(k, t + secondes * 1000L); return true; }
    @EventHandler public void depart(PlayerQuitEvent e) { repos.keySet().removeIf(k -> k.startsWith("" + e.getPlayer().getUniqueId())); arbres.remove(e.getPlayer().getUniqueId()); }

    /** Actions utiles déjà triées par Nuagine : ni bloc reposé, ni joueur en créatif. */
    @EventHandler(priority = EventPriority.HIGH) public void action(ActionEvent e) {
        Player p = e.joueur();
        switch (e.type()) {
            case "MINER" -> { if (e.source() instanceof BlockBreakEvent b && actif(p, Metier.MINEUR) && chezLui(p, b.getBlock().getLocation())) { mine = b.getBlock(); tour = Bukkit.getCurrentTick(); } }
            case "BOIS" -> { if (e.source() instanceof BlockBreakEvent b && actif(p, Metier.BUCHERON) && chezLui(p, b.getBlock().getLocation())) arbre(p, b.getBlock()); }
            case "CHASSE" -> { if (e.source() instanceof EntityDeathEvent d && !d.getEntity().fromMobSpawner() && actif(p, Metier.CHASSEUR)) souffle(p); }
            default -> { }
        }
    }

    // ---------- Mineur : Poches profondes ----------
    private Block mine; private int tour; private Player poche;
    private boolean pourPoche(BlockDropItemEvent e) { return mine != null && tour == Bukkit.getCurrentTick() && mine.equals(e.getBlock()); }
    /** Le butin doublé tombe à part, pendant l'événement, entre LOWEST et MONITOR : on le ramasse aussi. */
    @EventHandler(priority = EventPriority.LOWEST) public void debut(BlockDropItemEvent e) { poche = pourPoche(e) ? e.getPlayer() : null; }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void double_(ItemSpawnEvent e) {
        if (poche == null || e.getLocation().distanceSquared(mine.getLocation().add(.5, .5, .5)) > 4) return; ItemStack r = ranger(poche, e.getEntity().getItemStack()); if (r == null) e.setCancelled(true); else e.getEntity().setItemStack(r);
    }
    @EventHandler(priority = EventPriority.HIGHEST) public void fin(BlockDropItemEvent e) {
        if (poche == null) return; Player p = poche; poche = null; mine = null; if (e.isCancelled()) return;
        for (Item i : List.copyOf(e.getItems())) { ItemStack r = ranger(p, i.getItemStack()); if (r == null) e.getItems().remove(i); else i.setItemStack(r); }
        p.playSound(p, Sound.ENTITY_ITEM_PICKUP, .15f, 1.6f);
    }
    /** Ce qui n'entre pas, ou null si tout est rangé. */
    private static ItemStack ranger(Player p, ItemStack o) { var r = p.getInventory().addItem(o.clone()); return r.isEmpty() ? null : r.values().iterator().next(); }

    // ---------- Bûcheron : Vent d'automne ----------
    private static final int ATTENTE = 16;
    /** Dernière bûche coupée et son tour. */
    private record Coupe(Block bloc, int tour) {}
    private final Map<UUID, Coupe> arbres = new HashMap<>(); private final Set<UUID> occupes = new HashSet<>();
    /** Le jeu met une dizaine de tours à voir qu'une feuille n'a plus de tronc : on attend après la dernière bûche, puis on lit sa propre mesure (distance 7). Un arbre à la fois. */
    private void arbre(Player p, Block b) { arbres.put(p.getUniqueId(), new Coupe(b, Bukkit.getCurrentTick())); if (occupes.add(p.getUniqueId())) attendre(p, ATTENTE); }
    private void attendre(Player p, int n) { pl.getServer().getScheduler().runTaskLater(pl, () -> suite(p), n); }
    private void suite(Player p) {
        Coupe c = arbres.get(p.getUniqueId()); if (c == null || !p.isOnline()) { occupes.remove(p.getUniqueId()); arbres.remove(p.getUniqueId()); return; }
        int reste = ATTENTE - (Bukkit.getCurrentTick() - c.tour); if (reste > 0) attendre(p, reste); else { arbres.remove(p.getUniqueId()); tomber(p, c.bloc); }
    }
    private static boolean orpheline(Block b) { return b.getBlockData() instanceof Leaves f && !f.isPersistent() && f.getDistance() == 7; }
    private void tomber(Player p, Block c) {
        var l = new ArrayList<Block>(); IleInfo i = pl.api.ileEn(c.getLocation());
        if (i != null) for (int y = 6; y >= -6; y--) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { Block b = c.getRelative(x, y, z); if (Tag.LEAVES.isTagged(b.getType()) && orpheline(b)) l.add(b); }
        if (l.isEmpty()) { suite(p); return; }
        l.sort(Comparator.comparingDouble(b -> b.getLocation().distanceSquared(c.getLocation()))); var f = new ArrayDeque<>(l.subList(0, Math.min(FEUILLES, l.size()))); int n = Math.ceilDiv(f.size(), CHUTE / PAS);
        pl.getServer().getScheduler().runTaskTimer(pl, t -> {
            for (int k = 0; k < n && !f.isEmpty(); k++) {
                Block b = f.poll(); if (!b.getWorld().isChunkLoaded(b.getX() >> 4, b.getZ() >> 4) || !orpheline(b) || !i.equals(pl.api.ileEn(b.getLocation())) || !new LeavesDecayEvent(b).callEvent()) continue;
                b.getWorld().spawnParticle(Particle.BLOCK, b.getLocation().add(.5, .5, .5), 4, .3, .3, .3, 0, b.getBlockData()); b.breakNaturally();
            }
            if (f.isEmpty()) { t.cancel(); suite(p); }
        }, 1, PAS);
        p.playSound(p, Sound.BLOCK_CHERRY_LEAVES_BREAK, .6f, .8f);
    }

    // ---------- Fermier : Pas de champ ----------
    private void champs() {
        for (Player p : pl.api.monde().getPlayers()) {
            if (!actif(p, Metier.FERMIER) || p.getGameMode() == GameMode.SPECTATOR || p.isInsideVehicle()) continue; Location l = p.getLocation().subtract(0, .2, 0);
            if (l.getBlock().getType() == Material.FARMLAND && chezLui(p, l)) p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 30, 0, true, false, false));
        }
    }

    // ---------- Éleveur : Rassemblement ----------
    @EventHandler(ignoreCancelled = true) public void accroupi(PlayerToggleSneakEvent e) {
        Player p = e.getPlayer(); if (!e.isSneaking() || !p.getInventory().getItemInMainHand().isEmpty() || !p.getInventory().getItemInOffHand().isEmpty() || p.isInsideVehicle() || p.getGameMode() == GameMode.SPECTATOR) return;
        if (!actif(p, Metier.ELEVEUR) || !chezLui(p, p.getLocation())) return; int r = 12, max = 20; Location ici = p.getLocation(); IleInfo i = pl.api.ileEn(ici);
        var l = p.getWorld().getNearbyEntitiesByType(Animals.class, ici, r, a -> libre(a) && a.getLocation().distanceSquared(ici) > 9 && i.equals(pl.api.ileEn(a.getLocation()))).stream().sorted(Comparator.comparingDouble(a -> a.getLocation().distanceSquared(ici))).limit(max).toList();
        if (l.isEmpty() || !pret(p, "troupeau", 5)) return;
        // relancé quelques fois : l'animal reprendrait sinon sa promenade
        int[] n = {6}; pl.getServer().getScheduler().runTaskTimer(pl, t -> { if (n[0]-- == 0 || !p.isOnline()) { t.cancel(); return; } for (Animals a : l) if (a.isValid() && libre(a) && a.getLocation().distanceSquared(ici) > 6) a.getPathfinder().moveTo(ici, 1.25); }, 0, 15);
        p.playSound(p, Sound.BLOCK_NOTE_BLOCK_CHIME, .6f, 1.4f); p.sendActionBar(Textes.mm("<#ffb4cf>" + (l.size() == 1 ? "Un animal te rejoint" : l.size() + " animaux te rejoignent")));
    }
    private static boolean libre(Animals a) { return !a.isLeashed() && !a.isInsideVehicle() && a.getPassengers().isEmpty() && a.hasAI() && !(a instanceof Sittable s && s.isSitting()); }

    // ---------- Chasseur : Second souffle ----------
    private void souffle(Player p) {
        var v = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH); if (p.isDead() || v == null || p.getHealth() >= v.getValue() || !pret(p, "souffle", 10)) return;
        p.heal(2, EntityRegainHealthEvent.RegainReason.CUSTOM); p.spawnParticle(Particle.HEART, p.getLocation().add(0, 2.1, 0), 1);
    }

    // ---------- Pêcheur : Fil solide ----------
    /** Les cannes du thème (Canne aux nuages) gardent leur usure : elles portent la marque du plugin Objets. */
    @EventHandler(ignoreCancelled = true) public void usure(PlayerItemDamageEvent e) {
        if (e.getItem().getType() == Material.FISHING_ROD && e.getItem().getPersistentDataContainer().getKeys().stream().noneMatch(k -> k.getNamespace().equals("nuagineobjets")) && actif(e.getPlayer(), Metier.PECHEUR)) e.setCancelled(true);
    }
}
