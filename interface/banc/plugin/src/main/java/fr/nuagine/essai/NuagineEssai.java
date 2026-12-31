package fr.nuagine.essai;

import fr.nuagine.api.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/** Banc d'images (jamais publié). « essai menu nom » ouvre un menu de Nuagine, « essai autre chose » lance /autre chose, « essai barre 0 à 100 » remplit les barres du menu Quêtes, « essai clic case » clique dans le menu ouvert, « essai vider » vide les inventaires, « essai ambiance » branche un faux bouton, « essai scene » puis « essai poser » exposent les trophées du joueur, « essai tenir n » met le n-ième en main, « essai coffre n » ouvre un coffre du jeu de n rangées, pour tous les joueurs connectés. */
public final class NuagineEssai extends JavaPlugin {
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (s instanceof Player || a.length == 0) return true; Api api = Api.get();
        for (Player p : Bukkit.getOnlinePlayers()) switch (a[0]) {
            case "menu" -> api.menu(p, a[1]);
            case "barre" -> { int v = Integer.parseInt(a[1]); var d = new Dessin(); for (int k = 0; k < 3; k++) d.nombre(0, 43 + 54 * k, false, v, true).barre(1, 29 + 54 * k, 42, v / 100.); api.page(p, new Fond("nuagine_quetes:quetes", "Barres", false), d.barre(2, 96, 82, v / 100.)).ouvrir(); }
            case "clic" -> new org.bukkit.event.inventory.InventoryClickEvent(p.getOpenInventory(), org.bukkit.event.inventory.InventoryType.SlotType.CONTAINER, Integer.parseInt(a[1]), org.bukkit.event.inventory.ClickType.LEFT, org.bukkit.event.inventory.InventoryAction.PICKUP_ALL).callEvent();
            case "scene" -> scene(p);
            case "poser" -> poser(p);
            case "tenir" -> { var i = p.getInventory(); int n = Integer.parseInt(a[1]); for (int k = 0; k < 36; k++) { ItemStack o = i.getItem(k); if (o != null && o.getPersistentDataContainer().has(OBJET) && n-- == 0) { i.setItem(k, i.getItem(0)); i.setItem(0, o); i.setHeldItemSlot(0); break; } } }
            case "coffre" -> p.openInventory(Bukkit.createInventory(null, 9 * Integer.parseInt(a[1]), net.kyori.adventure.text.Component.text("Coffre")));
            case "vider" -> p.getInventory().clear();
            case "ambiance" -> api.brancher(this, "ambiance", new Bouton("Ambiance", Material.CHERRY_LEAVES, x -> java.util.List.of("Essai"), x -> {}));
            case "fermer" -> p.closeInventory();
            case "preparer" -> preparer(api, p);
            default -> p.performCommand(String.join(" ", a));
        }
        return true;
    }
    private void preparer(Api api, Player p) {
        p.setOp(true); p.setGameMode(GameMode.CREATIVE); p.setAllowFlight(true); int[] xp = {5200, 1400, 9800, 260, 40, 3100}; String[] m = {"mineur", "bucheron", "fermier", "eleveur", "chasseur", "pecheur"};
        for (int k = 0; k < 6; k++) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "metiers xp " + p.getName() + " " + m[k] + " " + xp[k]);
        Object[][] v = {{"BOIS", 25}, {"MINER", 186}, {"VENTE", 100}, {"RECOLTE", 62}, {"CHASSE", 15}, {"CUISSON", 17}}; for (Object[] q : v) api.action(p, (String) q[0], (Integer) q[1]);
        api.gagner(p.getUniqueId(), 12450); p.getInventory().clear(); for (Material q : new Material[]{Material.STONE_PICKAXE, Material.COBBLESTONE, Material.OAK_LOG, Material.WHEAT, Material.BREAD}) p.getInventory().addItem(new ItemStack(q, q.getMaxStackSize() / 2 + 1));
    }
    private static final NamespacedKey OBJET = new NamespacedKey("nuaginemetiers", "objet");
    /** Un sol plat à 12 blocs au-dessus du joueur (à lancer sur son île), avec une marche au fond. */
    private void scene(Player p) {
        var o = p.getLocation().toBlockLocation().add(0, 12, 0); for (int x = -6; x <= 6; x++) for (int z = -7; z <= 2; z++) { o.clone().add(x, -1, z).getBlock().setType(Material.GRASS_BLOCK); if (z <= -5) o.clone().add(x, 0, z).getBlock().setType(Material.SMOOTH_STONE); }
        p.closeInventory(); o.getWorld().setTime(6000); p.teleport(new Location(o.getWorld(), o.getX() + .5, o.getY(), o.getZ() + .5, 180, 22));
    }
    /** Pose devant le joueur les trophées (devant) et les décors (sur la marche) de son inventaire, comme un clic droit. */
    private void poser(Player p) {
        int a = 0, b = 0; var o = p.getLocation().toBlockLocation(); var inv = p.getInventory(); inv.setHeldItemSlot(0);
        for (int k = 0; k < 36; k++) {
            ItemStack i = inv.getItem(k); if (i == null || !i.getPersistentDataContainer().has(OBJET)) continue; boolean d = i.getPersistentDataContainer().get(OBJET, org.bukkit.persistence.PersistentDataType.STRING).startsWith("DECOR");
            inv.setItem(k, null); inv.setItem(0, i); var s = o.clone().add(d ? b++ - 3 : a++ - 3, d ? 0 : -1, d ? -5 : -3).getBlock();
            new org.bukkit.event.player.PlayerInteractEvent(p, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, i, s, org.bukkit.block.BlockFace.UP, org.bukkit.inventory.EquipmentSlot.HAND).callEvent();
        }
    }
}
