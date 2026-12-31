package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.attribute.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.enchantment.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.persistence.PersistentDataType;

/** Fabrique et reconnaît nos objets. La marque cachée fait foi, jamais le nom. */
final class Objets implements Listener {
    static final NamespacedKey CLE = new NamespacedKey("nuagineobjets", "objet"), NUMERO = new NamespacedKey("nuagineobjets", "numero"), FREIN = new NamespacedKey("nuagineobjets", "frein");
    static final List<String> TOUS = List.of("eclat", "soie", "petale", "forge", "pioche", "hache", "canne", "houe");
    private final Jeu jeu; Objets(Jeu jeu) { this.jeu = jeu; }

    static String id(ItemStack o) { return o == null || o.isEmpty() ? null : o.getPersistentDataContainer().get(CLE, PersistentDataType.STRING); }
    static boolean est(ItemStack o, String id) { return id.equals(id(o)); }
    static String nom(String id) { return switch (id) { case "eclat" -> "Éclat d'aube"; case "petale" -> "Pétale cristallisé"; case "soie" -> "Soie de nuage"; case "forge" -> "Forge de l'aube"; case "hache" -> "Hache du bûcheron"; case "canne" -> "Canne aux nuages"; case "houe" -> "Houe des semis"; default -> "Pioche de l'aube"; }; }

    static boolean outil(String id) { return id != null && switch (id) { case "pioche", "hache", "canne", "houe" -> true; default -> false; }; }
    /** Ce qui répare l'outil, et ce qu'on compte. */
    static String matiere(String outil) { return outil.equals("canne") || outil.equals("houe") ? "soie" : "eclat"; }
    static String usages(String outil) { return switch (outil) { case "hache" -> "bûches"; case "canne" -> "lancers"; case "houe" -> "plants"; default -> "blocs"; }; }

    ItemStack creer(String id, int n) {
        var o = new ItemStack(switch (id) { case "eclat" -> Material.AMETHYST_SHARD; case "petale" -> Material.NAUTILUS_SHELL; case "soie" -> Material.FEATHER; case "forge" -> Material.BLAST_FURNACE; case "hache" -> Material.DIAMOND_AXE; case "canne" -> Material.FISHING_ROD; case "houe" -> Material.DIAMOND_HOE; case "pioche" -> Material.DIAMOND_PICKAXE; default -> throw new IllegalArgumentException(id); }, n);
        o.editMeta(m -> {
            m.itemName(net("<#ffb4cf>" + nom(id))); m.getPersistentDataContainer().set(CLE, PersistentDataType.STRING, id);
            switch (id) {
                case "eclat" -> lignes(m, "Trouvé en minant la pierre.", GRIS + "Matière de la Forge");
                case "petale" -> lignes(m, "Gagné avec les quêtes et les métiers.", GRIS + "Matière de la Forge");
                case "soie" -> lignes(m, "Légère comme un nuage.", GRIS + "Matière de la Forge");
                case "forge" -> { lignes(m, "Transforme les matières en objets magiques.", "Une seule par île.", OR + "Pose-la sur ton île."); m.setMaxStackSize(1); }
                default -> {
                    m.getPersistentDataContainer().set(NUMERO, PersistentDataType.STRING, UUID.randomUUID().toString().substring(0, 13)); ((org.bukkit.inventory.meta.Damageable) m).setMaxDamage(Math.max(4, jeu.cfg.getInt(id + ".usure", 1000)));
                    if (id.equals("pioche")) m.addAttributeModifier(Attribute.BLOCK_BREAK_SPEED, new AttributeModifier(FREIN, vitesse() - 1, AttributeModifier.Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.MAINHAND)); m.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                }
            }
            modele(m, switch (id) { case "forge" -> "forge_objet"; default -> id; });
        });
        if (outil(id)) { etat(o, false); o.unsetData(DataComponentTypes.ENCHANTABLE); o.unsetData(DataComponentTypes.REPAIRABLE); }
        return o;
    }
    double vitesse() { return Math.clamp(jeu.cfg.getDouble("pioche.vitesse", .234), .05, 1); }
    /** Outil allumé ou éteint : image, description, et une hache éteinte coupe lentement (la pioche l'est déjà). */
    void etat(ItemStack o, boolean usee) {
        String id = id(o), soin = matiere(id).equals("soie") ? "de la soie de nuage" : "des éclats d'aube";
        o.editMeta(m -> { modele(m, id + (usee ? "_usee" : ""));
            if (id.equals("hache")) { m.removeAttributeModifier(Attribute.BLOCK_BREAK_SPEED); if (usee) m.addAttributeModifier(Attribute.BLOCK_BREAK_SPEED, new AttributeModifier(FREIN, -.75, AttributeModifier.Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.MAINHAND)); m.addItemFlags(ItemFlag.HIDE_ATTRIBUTES); }
            if (usee) { lignes(m, NON + "Éteinte : elle a trop servi.", OR + "Répare-la à la Forge avec " + soin + "."); return; }
            String fin = GRIS + "Ne s'enchante pas. Se répare à la Forge.";
            switch (id) {
                case "hache" -> lignes(m, "Casse une bûche : l'arbre tombe tout seul.", "Vrais arbres de ton île seulement.", OR + "Accroupi : hache normale.", fin);
                case "canne" -> lignes(m, "Ramène aussi les objets au sol", "autour du bouchon, sur ton île.", fin);
                case "houe" -> lignes(m, "Clic droit sur une culture mûre :", "récoltée et replantée, sur ton île.", OR + "Garde le clic droit enfoncé.", fin);
                default -> lignes(m, "Casse 3 pierres d'un coup, sur ton île.", OR + "Accroupi : 1 seul bloc, plus vite.", fin);
            } });
    }
    static void modele(ItemMeta m, String nom) { var c = m.getCustomModelDataComponent(); c.setStrings(List.of("nuagine:" + nom)); m.setCustomModelDataComponent(c); }
    static ItemStack image(String modele) { var o = new ItemStack(Material.BLAST_FURNACE); o.editMeta(m -> modele(m, modele)); return o; }
    private static void lignes(ItemMeta m, String... l) { m.lore(Arrays.stream(l).map(s -> net("<#ffffff>" + s)).toList()); }
    private static Component net(String s) { return mm(s).decoration(TextDecoration.ITALIC, false); }

    // ---------- matières dans l'inventaire ; clé = notre objet, ou objet du jeu sans rien de spécial ----------
    private static boolean convient(ItemStack o, String cle) { if (o == null || o.isEmpty()) return false; if (TOUS.contains(cle)) return est(o, cle); Material m = Material.matchMaterial(cle); return m != null && o.isSimilar(new ItemStack(m)); }
    static int compter(Player p, String cle) { int n = 0; for (ItemStack o : p.getInventory().getStorageContents()) if (convient(o, cle)) n += o.getAmount(); return n; }
    static void retirer(Player p, String cle, int n) {
        ItemStack[] c = p.getInventory().getStorageContents();
        for (int i = 0; i < c.length && n > 0; i++) if (convient(c[i], cle)) { int k = Math.min(n, c[i].getAmount()); n -= k; c[i] = k == c[i].getAmount() ? null : c[i].asQuantity(c[i].getAmount() - k); }
        p.getInventory().setStorageContents(c);
    }

    // ---------- nos objets ne servent à aucune recette du jeu ----------
    private static boolean dedans(ItemStack... l) { if (l != null) for (ItemStack o : l) if (o != null && id(o) != null) return true; return false; }
    @EventHandler(priority = EventPriority.HIGHEST) public void etabli(PrepareItemCraftEvent e) { if (dedans(e.getInventory().getMatrix())) e.getInventory().setResult(null); }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void fabricateur(CrafterCraftEvent e) { if (e.getBlock().getState(false) instanceof org.bukkit.block.Crafter c && dedans(c.getInventory().getContents())) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST) public void forgeron(PrepareSmithingEvent e) { if (dedans(e.getInventory().getContents())) e.setResult(null); }
    @EventHandler(priority = EventPriority.HIGHEST) public void meule(PrepareGrindstoneEvent e) { if (dedans(e.getInventory().getUpperItem(), e.getInventory().getLowerItem())) e.setResult(null); }
    // Four, haut fourneau, fumoir : pour le jeu, une canne est un combustible.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void bruler(FurnaceBurnEvent e) { if (dedans(e.getFuel())) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void four(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory() instanceof FurnaceInventory h)) return; var sac = e.getWhoClicked().getInventory(); boolean haut = e.getClickedInventory() == h;
        ItemStack mis = !haut ? e.isShiftClick() ? e.getCurrentItem() : null : switch (e.getClick()) { case NUMBER_KEY -> sac.getItem(e.getHotbarButton()); case SWAP_OFFHAND -> sac.getItemInOffHand(); default -> e.isShiftClick() ? null : e.getCursor(); };
        if (dedans(mis)) { e.setCancelled(true); if (e.getWhoClicked() instanceof Player p) non(p, "Un objet magique ne va pas au four."); }
    }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void four(InventoryDragEvent e) { if (e.getView().getTopInventory() instanceof FurnaceInventory h && dedans(e.getOldCursor()) && e.getRawSlots().stream().anyMatch(k -> k < h.getSize())) e.setCancelled(true); }
    /** Un villageois achète des plumes : pas notre soie. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void troc(io.papermc.paper.event.player.PlayerPurchaseEvent e) { if (e.getPlayer().getOpenInventory().getTopInventory() instanceof MerchantInventory h && dedans(h.getItem(0), h.getItem(1))) { e.setCancelled(true); non(e.getPlayer(), "Un objet magique ne s'échange pas ici."); } }
    /** Enclume : renommer un outil, rien d'autre. */
    @EventHandler(priority = EventPriority.HIGHEST) public void enclume(PrepareAnvilEvent e) { var a = e.getInventory().getFirstItem(); var b = e.getInventory().getSecondItem(); if (dedans(a, b) && !(outil(id(a)) && (b == null || b.isEmpty()))) e.setResult(null); }
    @EventHandler(priority = EventPriority.HIGHEST) public void table(PrepareItemEnchantEvent e) { if (dedans(e.getItem())) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST) public void enchanter(EnchantItemEvent e) { if (dedans(e.getItem())) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void creature(PlayerInteractEntityEvent e) { String i = id(e.getPlayer().getInventory().getItem(e.getHand())); if (i != null && !outil(i) && e.getRightClicked() instanceof Allay) e.setCancelled(true); }
}
