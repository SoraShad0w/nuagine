package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import fr.nuagine.api.IleInfo;
import java.util.*;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.*;

/**
 * Souvenirs et trophées des chapitres, à poser sur son île. Même méthode que les trophées de NuagineMetiers : liés au joueur, sans valeur, repris dans le menu autant qu'on veut.
 * Chaque reprise augmente un numéro ; un exemplaire plus ancien, posé ou rangé, s'efface dès qu'on le revoit. Posés, ils sont faits de petits blocs du jeu : pareils avec et sans le pack.
 */
final class Souvenirs implements Listener {
    private record Exemplaire(String cle, UUID joueur, long numero) {}
    /** Aucun bloc, aucune recette ne se sert de cet objet ; seule son apparence change. */
    private static final Material INERTE = Material.RECOVERY_COMPASS;
    private static final Set<Material> ATELIERS = EnumSet.of(Material.ENDER_CHEST, Material.CRAFTING_TABLE, Material.ENCHANTING_TABLE, Material.ANVIL, Material.CHIPPED_ANVIL, Material.DAMAGED_ANVIL, Material.SMITHING_TABLE, Material.GRINDSTONE, Material.STONECUTTER, Material.LOOM, Material.CARTOGRAPHY_TABLE, Material.LEVER);
    private final NuagineAventure pl; private final NamespacedKey objet, proprio, numero, lie = new NamespacedKey("nuagine", "lie"); final Map<String, Chapitre.Souvenir> tous = new HashMap<>();
    Souvenirs(NuagineAventure pl) {
        this.pl = pl; objet = new NamespacedKey(pl, "objet"); proprio = new NamespacedKey(pl, "proprio"); numero = new NamespacedKey(pl, "numero"); pl.getServer().getPluginManager().registerEvents(this, pl);
        for (Chapitre c : pl.chapitres.values()) { for (var s : c.souvenirs) tous.put(c.cle(s.id()), s); tous.put(c.cle(Chapitre.TROPHEE), c.trophee); }
        pl.getServer().getScheduler().runTask(pl, this::balayer);      // les îles déjà chargées avant nous
    }
    /** La petite construction d'un souvenir, centrée sur ce point au sol. */
    static List<BlockDisplay> batir(Location l, Chapitre.Souvenir s, java.util.function.Consumer<BlockDisplay> c) {
        return s.forme().stream().map(f -> l.getWorld().spawn(l, BlockDisplay.class, d -> {
            float a = f.t()[3], b = f.t()[4], e = f.t()[5]; d.setBlock(Bukkit.createBlockData("minecraft:" + f.bloc())); d.setTransformation(new Transformation(new Vector3f(f.t()[0] - a / 2, f.t()[1], f.t()[2] - e / 2), new Quaternionf(), new Vector3f(a, b, e), new Quaternionf())); c.accept(d);
        })).toList();
    }

    // ---------- l'objet ----------
    private Exemplaire lire(io.papermc.paper.persistence.PersistentDataContainerView d) {
        String k = d.get(objet, PersistentDataType.STRING); if (k == null) return null;
        try { return new Exemplaire(k, UUID.fromString(d.get(proprio, PersistentDataType.STRING)), d.getOrDefault(numero, PersistentDataType.LONG, 0L)); } catch (RuntimeException e) { return null; }
    }
    private Exemplaire lire(ItemStack i) { return i == null || i.isEmpty() ? null : lire(i.getPersistentDataContainer()); }
    private boolean lie(ItemStack i) { return i != null && !i.isEmpty() && i.getPersistentDataContainer().has(objet); }
    private boolean valable(Exemplaire x) { Fiche f = x == null ? null : pl.fiche(x.joueur); return f != null && tous.containsKey(x.cle) && x.numero >= f.numeros.getOrDefault(x.cle, 0L); }
    boolean gagne(UUID u, String cle) { Fiche f = pl.fiche(u); return f != null && (f.souvenirs.contains(cle) || cle.endsWith("/" + Chapitre.TROPHEE) && f.finis.contains(cle.substring(0, cle.indexOf('/')))); }
    private void marquer(org.bukkit.persistence.PersistentDataHolder h, Exemplaire x) { var d = h.getPersistentDataContainer(); d.set(objet, PersistentDataType.STRING, x.cle); d.set(proprio, PersistentDataType.STRING, "" + x.joueur); d.set(numero, PersistentDataType.LONG, x.numero); }
    private ItemStack fabriquer(Exemplaire x) {
        var s = tous.get(x.cle); var i = new ItemStack(INERTE); i.editMeta(k -> {
            k.setItemModel(Material.valueOf(s.icone()).getKey()); k.itemName(mm("<#ffb4cf>" + s.nom())); k.setMaxStackSize(1); k.addItemFlags(ItemFlag.values()); k.lore(java.util.stream.Stream.of("Souvenir d'aventure", GRIS + "Lié à toi : ni vente, ni échange.", CLIC + "poser sur ton île").map(t -> mm("<#ffffff>" + t).decoration(TextDecoration.ITALIC, false)).toList());
            marquer(k, x); k.getPersistentDataContainer().set(lie, PersistentDataType.BYTE, (byte) 1);
        }); return i;
    }
    /** Nouvel exemplaire, noté tout de suite : tous les autres sont périmés, même ceux que le monde ou un sac remettrait après une coupure. */
    private Exemplaire nouveau(Player p, String cle) { long n = pl.fiche(p).numeros.merge(cle, 1L, Long::sum); pl.enregistrer(p); return new Exemplaire(cle, p.getUniqueId(), n); }
    /** Un sac revenu en arrière après une coupure peut contenir un ancien exemplaire. */
    @EventHandler public void arriver(PlayerJoinEvent e) { for (Inventory v : List.of(e.getPlayer().getInventory(), e.getPlayer().getEnderChest())) for (int k = 0; k < v.getSize(); k++) if (lie(v.getItem(k)) && !valable(lire(v.getItem(k)))) v.setItem(k, null); }
    /** Reprise dans le menu : l'ancien exemplaire disparaît, où qu'il soit. */
    boolean prendre(Player p, String cle) {
        UUID u = p.getUniqueId(); if (!gagne(u, cle)) return false; if (pl.monde != null && p.getWorld() == pl.monde.w) { non(p, "Tu pourras le prendre en sortant du donjon."); return false; }
        var inv = p.getInventory(); for (int k = 0; k < inv.getSize(); k++) { Exemplaire x = lire(inv.getItem(k)); if (x != null && x.joueur.equals(u) && x.cle.equals(cle)) inv.setItem(k, null); }
        if (inv.firstEmpty() < 0) { non(p, "Libère une case dans ton inventaire."); return false; }
        ItemStack i = fabriquer(nouveau(p, cle)); balayer(); inv.addItem(i);
        ok(p, "Pose-le où tu veux sur ton île, d'un clic droit sur le sol."); p.playSound(p, Sound.ENTITY_ITEM_PICKUP, .8f, 1); return true;
    }

    // ---------- posé sur l'île ----------
    private void balayer() { for (Entity e : pl.api.monde().getEntitiesByClasses(Display.class, Interaction.class)) verifier(e); }
    private void verifier(Entity e) { if (e.getPersistentDataContainer().has(objet) && !valable(lire(e.getPersistentDataContainer()))) e.remove(); }
    @EventHandler public void charge(EntitiesLoadEvent e) { if (e.getWorld() == pl.api.monde()) e.getEntities().forEach(this::verifier); }
    @EventHandler(priority = EventPriority.LOW) public void poser(PlayerInteractEvent e) {
        ItemStack i = e.getItem(); if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getClickedBlock().getType().name().endsWith("_SHELF") && barre(e.getPlayer())) { e.setCancelled(true); non(e.getPlayer(), "Un objet lié à toi ne se range pas ici."); return; } if (!lie(i)) return;
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && !e.getPlayer().isSneaking() && ouvre(e.getClickedBlock())) { e.setUseItemInHand(Event.Result.DENY); return; }     // un coffre s'ouvre, comme avec n'importe quel objet
        e.setCancelled(true); if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player p = e.getPlayer(); Exemplaire x = lire(i); EquipmentSlot main = e.getHand(); if (main == null) return;
        if (!valable(x) || !x.joueur.equals(p.getUniqueId())) { p.getInventory().setItem(main, null); non(p, "Cet exemplaire n'est plus valable. Son propriétaire en reprend un dans /aventure."); return; }
        if (e.getBlockFace() != BlockFace.UP) { non(p, "Pose-le sur le dessus d'un bloc."); return; }
        Block sol = e.getClickedBlock(), place = sol.getRelative(BlockFace.UP); Location l = place.getLocation(); IleInfo ile = l.getWorld() == pl.api.monde() ? pl.api.ileEn(l) : null;
        if (ile == null || !ile.estMembre(p.getUniqueId())) { non(p, "Tu peux le poser seulement sur ton île."); return; }
        Location c = new Location(l.getWorld(), l.getX() + .5, sol.getBoundingBox().getHeight() > 0 ? sol.getBoundingBox().getMaxY() : place.getY(), l.getZ() + .5);
        if (!place.isEmpty() || !c.getNearbyEntitiesByType(Interaction.class, .4, .9, .4).isEmpty()) { non(p, "Il n'y a pas la place ici."); return; }
        c.setYaw(java.lang.Math.round((p.getYaw() + 180) / 45) * 45f); p.getInventory().setItem(main, null); Exemplaire y = nouveau(p, x.cle);
        batir(c, tous.get(x.cle), d -> marquer(d, y)); l.getWorld().spawn(c, Interaction.class, a -> { marquer(a, y); a.setInteractionWidth(.8f); a.setInteractionHeight(.85f); a.setResponsive(true); });
        l.getWorld().playSound(c, Sound.BLOCK_AMETHYST_BLOCK_PLACE, .8f, 1.1f);
    }
    /** Ce qui s'ouvre sans jamais prendre l'objet tenu ; même liste que la garde commune de NuagineMetiers (Lies.java), qui peut être absent. */
    private static boolean ouvre(Block b) { Material m = b.getType(); return ATELIERS.contains(m) || Tag.DOORS.isTagged(m) || Tag.TRAPDOORS.isTagged(m) || Tag.FENCE_GATES.isTagged(m) || Tag.BUTTONS.isTagged(m) || b.getState(false) instanceof Container; }
    private boolean barre(Player p) { for (int k = 0; k < 9; k++) if (lie(p.getInventory().getItem(k))) return true; return lie(p.getInventory().getItemInOffHand()); }
    /** Clic : à qui c'est. Accroupi, un membre de l'île le retire ; il revient à son propriétaire. */
    @EventHandler(priority = EventPriority.LOW) public void toucher(PlayerInteractEntityEvent e) {
        Player p = e.getPlayer(); if (lie(p.getInventory().getItem(e.getHand()))) e.setCancelled(true);
        if (!(e.getRightClicked() instanceof Interaction a) || !a.getPersistentDataContainer().has(objet)) return; e.setCancelled(true); if (e.getHand() != EquipmentSlot.HAND) return;
        Exemplaire x = lire(a.getPersistentDataContainer()); if (!valable(x)) { enlever(a); return; } boolean moi = x.joueur.equals(p.getUniqueId()); IleInfo i = pl.api.ileEn(a.getLocation()); boolean membre = i != null && i.estMembre(p.getUniqueId());
        if (!p.isSneaking() || !membre) { p.sendActionBar(mm("<#ffb4cf>" + tous.get(x.cle).nom() + "<#ffe9dc> de %s" + (membre ? "  " + GRIS + "(accroupi : retirer)" : ""), Objects.requireNonNullElse(Bukkit.getOfflinePlayer(x.joueur).getName(), "?"))); if (x.cle.endsWith("/" + Chapitre.TROPHEE)) p.playSound(a.getLocation(), Sound.BLOCK_BELL_USE, .5f, 1.6f); return; }
        if (moi && p.getInventory().firstEmpty() < 0) { non(p, "Libère une case dans ton inventaire."); return; }
        enlever(a); if (moi) p.getInventory().addItem(fabriquer(nouveau(p, x.cle))); else ok(p, "Retiré. Son propriétaire peut le reprendre dans /aventure."); p.getWorld().playSound(a.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_BREAK, .8f, 1.1f);
    }
    private void enlever(Interaction a) { Exemplaire x = lire(a.getPersistentDataContainer()); for (var d : a.getLocation().getNearbyEntitiesByType(BlockDisplay.class, .3)) if (x == null || x.equals(lire(d.getPersistentDataContainer()))) if (d.getPersistentDataContainer().has(objet)) d.remove(); a.remove(); }

    // ---------- ni utilisé, ni donné, ni perdu ----------
    @EventHandler(ignoreCancelled = true) public void bloc(BlockPlaceEvent e) { if (lie(e.getItemInHand())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void fleche(PlayerReadyArrowEvent e) { if (lie(e.getArrow())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void statue(PlayerArmorStandManipulateEvent e) { if (lie(e.getPlayerItem())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void jeter(PlayerDropItemEvent e) { if (lie(e.getItemDrop().getItemStack())) { e.setCancelled(true); non(e.getPlayer(), "Cet objet est lié à toi. Range-le, il ne se jette pas."); } }
    /** Dernier filet : s'il tombe quand même, il disparaît ; on le reprend dans le menu. */
    @EventHandler(ignoreCancelled = true) public void tomber(org.bukkit.event.entity.ItemSpawnEvent e) { if (lie(e.getEntity().getItemStack())) e.setCancelled(true); }
    @EventHandler public void mort(org.bukkit.event.entity.PlayerDeathEvent e) { if (!e.getKeepInventory()) e.getDrops().removeIf(this::lie); }
    @EventHandler(ignoreCancelled = true) public void fabrique(PrepareItemCraftEvent e) { if (Arrays.stream(e.getInventory().getMatrix()).anyMatch(this::lie)) e.getInventory().setResult(null); }
    /** Il reste dans le sac ou le coffre de l'Ender : ni coffre partagé, ni four, ni sac d'objets, ni case de fabrication. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void cliquer(InventoryClickEvent e) {
        var h = e.getView().getTopInventory(); ItemStack main = e.getCursor(), la = e.getCurrentItem(); boolean haut = e.getClickedInventory() == h, permis = h.getType() == InventoryType.ENDER_CHEST;
        ItemStack touche = e.getClick() == ClickType.NUMBER_KEY ? e.getWhoClicked().getInventory().getItem(e.getHotbarButton()) : e.getClick() == ClickType.SWAP_OFFHAND ? e.getWhoClicked().getInventory().getItemInOffHand() : null;
        if (haut && !permis && (lie(main) || lie(touche)) || !haut && !permis && e.isShiftClick() && lie(la) && h.getType() != InventoryType.CRAFTING || lie(main) && sac(la) || lie(la) && sac(main)) e.setCancelled(true);
    }
    private static boolean sac(ItemStack i) { return i != null && i.getType().name().endsWith("BUNDLE"); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void etaler(InventoryDragEvent e) { var h = e.getView().getTopInventory(); if (lie(e.getOldCursor()) && h.getType() != InventoryType.ENDER_CHEST && e.getRawSlots().stream().anyMatch(k -> k < h.getSize())) e.setCancelled(true); }
}
