package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import fr.nuagine.api.IleInfo;
import io.papermc.paper.datacomponent.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;

/**
 * Trophées (75, dorés à 175) et décors (150), à poser sur son île. Liés au joueur et sans valeur : on les reprend dans le menu autant qu'on veut.
 * Chaque reprise augmente un numéro ; un exemplaire plus ancien, posé ou rangé quelque part, s'efface dès qu'on le revoit. Il n'y en a donc jamais deux.
 */
final class Trophees implements Listener {
    enum Sorte { TROPHEE, DECOR }
    /** Objets montrés sans le pack : trophée, trophée doré, décor. Les mêmes que dans metiers/objets.py. */
    private static final Map<String, Material[]> BASES = Map.of("MINEUR", b(Material.IRON_PICKAXE, Material.GOLDEN_PICKAXE, Material.AMETHYST_CLUSTER), "BUCHERON", b(Material.IRON_AXE, Material.GOLDEN_AXE, Material.CHERRY_SAPLING), "FERMIER", b(Material.WHEAT, Material.HAY_BLOCK, Material.CARVED_PUMPKIN),
        "ELEVEUR", b(Material.GOAT_HORN, Material.BELL, Material.BROWN_BED), "CHASSEUR", b(Material.BOW, Material.SPECTRAL_ARROW, Material.SOUL_LANTERN), "PECHEUR", b(Material.COD, Material.PUFFERFISH, Material.TROPICAL_FISH_BUCKET), "AVENTURIER", b(Material.LANTERN, Material.GLOWSTONE, Material.MAP));
    private static final Map<String, String> DECORS = Map.of("MINEUR", "geode", "BUCHERON", "bonsai", "FERMIER", "epouvantail", "ELEVEUR", "panier", "CHASSEUR", "lanterne_chasse", "PECHEUR", "aquarium", "AVENTURIER", "carte_relief");
    private static Material[] b(Material... m) { return m; }
    /** Ce qui rendrait l'objet utile : outil, arme, nourriture, équipement... */
    private static final List<DataComponentType> UTILES = List.of(DataComponentTypes.TOOL, DataComponentTypes.WEAPON, DataComponentTypes.ATTRIBUTE_MODIFIERS, DataComponentTypes.FOOD, DataComponentTypes.CONSUMABLE, DataComponentTypes.EQUIPPABLE, DataComponentTypes.INSTRUMENT, DataComponentTypes.ENCHANTABLE, DataComponentTypes.REPAIRABLE, DataComponentTypes.MAX_DAMAGE, DataComponentTypes.DAMAGE);

    private final NuagineMetiers pl; private final NamespacedKey objet, proprio, numero;
    /** Marque commune à tous les plugins : le marché refuse un objet qui la porte. */
    private static final NamespacedKey LIE = new NamespacedKey("nuagine", "lie");
    Trophees(NuagineMetiers pl) {
        this.pl = pl; objet = new NamespacedKey(pl, "objet"); proprio = new NamespacedKey(pl, "proprio"); numero = new NamespacedKey(pl, "numero"); pl.getServer().getPluginManager().registerEvents(this, pl);
    }

    // ---------- l'objet ----------
    private record Exemplaire(Sorte sorte, Metier metier, UUID joueur, long numero) {}
    private static String cle(Sorte s, Metier m) { return m.name() + ":num_" + s.name().toLowerCase(Locale.ROOT); }
    private Exemplaire lire(io.papermc.paper.persistence.PersistentDataContainerView d) {
        String[] o = d.getOrDefault(objet, PersistentDataType.STRING, "").split(":"); if (o.length != 2) return null;
        try { return new Exemplaire(Sorte.valueOf(o[0]), Metier.valueOf(o[1]), UUID.fromString(d.get(proprio, PersistentDataType.STRING)), d.getOrDefault(numero, PersistentDataType.LONG, 0L)); } catch (RuntimeException e) { return null; }
    }
    private Exemplaire lire(ItemStack i) { return i == null || i.isEmpty() ? null : lire(i.getPersistentDataContainer()); }
    boolean lie(ItemStack i) { return i != null && !i.isEmpty() && i.getPersistentDataContainer().has(objet); }
    private boolean valable(Exemplaire x) { return x != null && x.numero >= pl.lire(x.joueur, cle(x.sorte, x.metier)); }

    boolean dore(UUID u, Metier m) { return pl.recompenses.a(u, m, Palier.TROPHEE_OR) && pl.lire(u, m.name() + ":sans_or") == 0; }
    static Material base(Metier m, Sorte s, boolean or) { return BASES.get(m.name())[s == Sorte.DECOR ? 2 : or ? 1 : 0]; }
    static String modele(Metier m, Sorte s, boolean or) { return s == Sorte.DECOR ? DECORS.get(m.name()) : "trophee_" + m.name().toLowerCase(Locale.ROOT) + (or ? "_or" : ""); }
    /** Avec le pack, custom_model_data montre notre modèle ; sans lui, l'objet du jeu apparaît normalement. */
    ItemStack fabriquer(UUID u, Metier m, Sorte s, long n) {
        boolean or = s == Sorte.TROPHEE && dore(u, m); var f = Palier.fiche(m); var i = new ItemStack(base(m, s, or)); for (DataComponentType t : UTILES) i.unsetData(t);
        i.editMeta(k -> {
            k.itemName(mm("<#ffb4cf>" + (s == Sorte.DECOR ? f.decor() : or ? f.dore() : f.trophee()))); k.setMaxStackSize(1); k.addItemFlags(ItemFlag.values());
            k.lore(java.util.stream.Stream.of(m.nom + ", niveau " + (s == Sorte.DECOR ? Palier.DECOR : or ? Palier.TROPHEE_OR : Palier.TROPHEE).niveau, GRIS + "Lié à toi : ni vente, ni échange.", CLIC + "poser sur ton île").map(x -> mm("<#ffffff>" + x).decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC, false)).toList());
            var c = k.getCustomModelDataComponent(); c.setStrings(List.of("nuagine:" + modele(m, s, or))); k.setCustomModelDataComponent(c);
            var d = k.getPersistentDataContainer(); d.set(LIE, PersistentDataType.BYTE, (byte) 1); d.set(objet, PersistentDataType.STRING, s + ":" + m.name()); d.set(proprio, PersistentDataType.STRING, "" + u); d.set(numero, PersistentDataType.LONG, n);
        });
        return i;
    }
    /** Reprise dans le menu : l'ancien exemplaire disparaît, où qu'il soit. */
    boolean prendre(Player p, Metier m, Sorte s) { if (Recompenses.donjon(p)) { non(p, "Tu pourras le prendre en sortant du donjon."); return false; }
        UUID u = p.getUniqueId(); if (!pl.recompenses.a(u, m, s == Sorte.DECOR ? Palier.DECOR : Palier.TROPHEE)) return false;
        var inv = p.getInventory(); retirer(inv, u, m, s); if (inv.firstEmpty() < 0) { non(p, "Libère une case dans ton inventaire."); return false; }
        long n = pl.lire(u, cle(s, m)) + 1; pl.noter(u, cle(s, m), n); balayer(); inv.addItem(fabriquer(u, m, s, n));
        ok(p, "Pose-le où tu veux sur ton île, d'un clic droit sur le sol."); p.playSound(p, Sound.ENTITY_ITEM_PICKUP, .8f, 1); return true;
    }
    private void retirer(Inventory inv, UUID u, Metier m, Sorte s) { for (int k = 0; k < inv.getSize(); k++) { Exemplaire x = lire(inv.getItem(k)); if (x != null && x.joueur.equals(u) && x.metier == m && x.sorte == s) inv.setItem(k, null); } }
    /** Doré ou non : change aussi l'exemplaire du sac et celui qui est posé. */
    void changer(Player p, Metier m) {
        pl.noter(p.getUniqueId(), m.name() + ":sans_or", dore(p.getUniqueId(), m) ? 1 : 0); rafraichir(p, m);
    }
    void rafraichir(Player p, Metier m) {
        UUID u = p.getUniqueId(); var inv = p.getInventory();
        for (int k = 0; k < inv.getSize(); k++) { Exemplaire x = lire(inv.getItem(k)); if (x != null && x.joueur.equals(u) && x.metier == m && x.sorte == Sorte.TROPHEE) inv.setItem(k, fabriquer(u, m, Sorte.TROPHEE, x.numero)); }
        balayer();
    }

    // ---------- posé sur l'île ----------
    /** Remet à jour les exemplaires posés et retire ceux qui ont été repris ailleurs. */
    private void balayer() { for (Entity e : pl.api.monde().getEntitiesByClasses(ItemDisplay.class, Interaction.class)) verifier(e); }
    private void verifier(Entity e) {
        if (!e.getPersistentDataContainer().has(objet)) return; Exemplaire x = lire(e.getPersistentDataContainer()); if (!valable(x)) { e.remove(); return; }
        if (e instanceof ItemDisplay d) { ItemStack i = fabriquer(x.joueur, x.metier, x.sorte, x.numero); if (!i.isSimilar(d.getItemStack())) d.setItemStack(i); }
    }
    @EventHandler public void charge(EntitiesLoadEvent e) { if (e.getWorld() == pl.api.monde()) for (Entity x : e.getEntities()) verifier(x); }

    @EventHandler(priority = EventPriority.LOW) public void poser(PlayerInteractEvent e) {
        ItemStack i = e.getItem(); if (!lie(i)) return;
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getClickedBlock().getType().isInteractable() && !e.getPlayer().isSneaking()) { e.setUseItemInHand(Event.Result.DENY); return; }     // un coffre s'ouvre, comme avec n'importe quel objet
        e.setCancelled(true); if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player p = e.getPlayer(); Exemplaire x = lire(i); EquipmentSlot main = e.getHand(); if (main == null) return;
        if (!valable(x) || !x.joueur.equals(p.getUniqueId())) { p.getInventory().setItem(main, null); non(p, "Cet exemplaire n'est plus valable. Son propriétaire en reprend un dans /metiers."); return; }
        Block sol = e.getClickedBlock(); if (e.getBlockFace() != BlockFace.UP) { non(p, "Pose-le sur le dessus d'un bloc."); return; } Block place = sol.getRelative(BlockFace.UP); Location l = place.getLocation(); IleInfo ile = l.getWorld() == pl.api.monde() ? pl.api.ileEn(l) : null;
        if (ile == null || !ile.estMembre(p.getUniqueId())) { non(p, "Tu peux le poser seulement sur ton île."); return; }
        double haut = sol.getBoundingBox().getHeight() > 0 ? sol.getBoundingBox().getMaxY() : place.getY(); Location c = new Location(l.getWorld(), l.getX() + .5, haut, l.getZ() + .5);
        if (!place.isEmpty() || !c.getNearbyEntitiesByType(Interaction.class, .4, .9, .4, a -> a.getPersistentDataContainer().has(objet)).isEmpty()) { non(p, "Il n'y a pas la place ici."); return; }
        c.setYaw(Math.round((p.getYaw() + 180) / 45) * 45f); p.getInventory().setItem(main, null); Location milieu = c.clone().add(0, .5, 0);
        l.getWorld().spawn(milieu, ItemDisplay.class, d -> { marquer(d, x); d.setItemStack(fabriquer(x.joueur, x.metier, x.sorte, x.numero)); d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED); });
        l.getWorld().spawn(c, Interaction.class, a -> { marquer(a, x); a.setInteractionWidth(.85f); a.setInteractionHeight(.95f); a.setResponsive(true); });
        l.getWorld().playSound(c, Sound.BLOCK_AMETHYST_BLOCK_PLACE, .8f, 1.1f);
    }
    private void marquer(Entity e, Exemplaire x) { var d = e.getPersistentDataContainer(); d.set(objet, PersistentDataType.STRING, x.sorte + ":" + x.metier.name()); d.set(proprio, PersistentDataType.STRING, "" + x.joueur); d.set(numero, PersistentDataType.LONG, x.numero); e.setPersistent(true); }

    /** Clic : à qui c'est. Accroupi, un membre de l'île le retire ; il revient à son propriétaire. */
    @EventHandler(priority = EventPriority.LOW) public void toucher(PlayerInteractEntityEvent e) {
        Player p = e.getPlayer(); if (lie(p.getInventory().getItem(e.getHand()))) e.setCancelled(true);
        if (!(e.getRightClicked() instanceof Interaction a) || !a.getPersistentDataContainer().has(objet)) return; e.setCancelled(true); if (e.getHand() != EquipmentSlot.HAND) return;
        Exemplaire x = lire(a.getPersistentDataContainer()); if (!valable(x)) { enlever(a); return; } var f = Palier.fiche(x.metier); boolean or = dore(x.joueur, x.metier), moi = x.joueur.equals(p.getUniqueId()); IleInfo i = pl.api.ileEn(a.getLocation()); boolean membre = i != null && i.estMembre(p.getUniqueId());
        if (!p.isSneaking() || !membre) {
            String n = Bukkit.getOfflinePlayer(x.joueur).getName(); p.sendActionBar(mm("<#ffb4cf>" + (x.sorte == Sorte.DECOR ? f.decor() : or ? f.dore() : f.trophee()) + "<#ffe9dc> de %s, " + x.metier.nom + " niveau " + pl.niveau(x.joueur, x.metier) + (membre ? "  " + GRIS + "(accroupi : retirer)" : ""), n == null ? "?" : n)); return;
        }
        if (moi && p.getInventory().firstEmpty() < 0) { non(p, "Libère une case dans ton inventaire."); return; }
        enlever(a); if (moi) p.getInventory().addItem(fabriquer(x.joueur, x.metier, x.sorte, x.numero)); else ok(p, "Retiré. Son propriétaire peut le reprendre dans /metiers."); p.getWorld().playSound(a.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_BREAK, .8f, 1.1f);
    }
    private void enlever(Interaction a) { for (var d : a.getLocation().getNearbyEntitiesByType(ItemDisplay.class, .3, .8, .3, d -> memes(d, a))) d.remove(); a.remove(); }
    private boolean memes(Entity a, Entity b) { Exemplaire x = lire(a.getPersistentDataContainer()); return x != null && x.equals(lire(b.getPersistentDataContainer())); }

    // ---------- ni utilisé, ni donné, ni perdu ----------
    @EventHandler(ignoreCancelled = true) public void bloc(BlockPlaceEvent e) { if (lie(e.getItemInHand())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void fleche(PlayerReadyArrowEvent e) { if (lie(e.getArrow())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void tir(EntityShootBowEvent e) { if (lie(e.getBow()) || lie(e.getConsumable())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void manger(PlayerItemConsumeEvent e) { if (lie(e.getItem())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void seau(PlayerBucketEmptyEvent e) { if (lie(e.getPlayer().getInventory().getItem(e.getHand()))) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void statue(PlayerArmorStandManipulateEvent e) { if (lie(e.getPlayerItem())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void jeter(PlayerDropItemEvent e) { if (lie(e.getItemDrop().getItemStack())) { e.setCancelled(true); non(e.getPlayer(), "Cet objet est lié à toi. Range-le, il ne se jette pas."); } }
    @EventHandler public void mort(PlayerDeathEvent e) { if (!e.getKeepInventory()) e.getDrops().removeIf(this::lie); }
    @EventHandler(ignoreCancelled = true) public void fabrique(PrepareItemCraftEvent e) { if (Arrays.stream(e.getInventory().getMatrix()).anyMatch(this::lie)) e.getInventory().setResult(null); }
    /** Il reste dans le sac ou le coffre de l'Ender : ni coffre partagé, ni four, ni sac d'objets, ni case de fabrication. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void cliquer(InventoryClickEvent e) {
        ItemStack main = e.getCursor(), la = e.getCurrentItem(); boolean haut = e.getClickedInventory() == e.getView().getTopInventory(), permis = e.getView().getTopInventory().getType() == InventoryType.ENDER_CHEST;
        ItemStack touche = e.getClick() == ClickType.NUMBER_KEY ? e.getWhoClicked().getInventory().getItem(e.getHotbarButton()) : e.getClick() == ClickType.SWAP_OFFHAND ? e.getWhoClicked().getInventory().getItemInOffHand() : null;
        boolean sort = haut && !permis && (lie(main) || lie(touche)) || !haut && !permis && e.isShiftClick() && lie(la) && e.getView().getTopInventory().getType() != InventoryType.CRAFTING || lie(main) && sac(la) || lie(la) && sac(main);
        if (sort) e.setCancelled(true);
    }
    private static boolean sac(ItemStack i) { return i != null && i.getType().name().endsWith("BUNDLE"); }
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true) public void etaler(InventoryDragEvent e) { if (lie(e.getOldCursor()) && e.getView().getTopInventory().getType() != InventoryType.ENDER_CHEST && e.getRawSlots().stream().anyMatch(k -> k < e.getView().getTopInventory().getSize())) e.setCancelled(true); }
}
