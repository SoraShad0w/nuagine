package fr.nuagine.essai;

import fr.nuagine.api.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/** Banc d'images (jamais publié). « essai menu nom » ouvre un menu de Nuagine, « essai autre chose » lance /autre chose, « essai barre 0 à 100 » remplit les barres du menu Quêtes, « essai clic case » clique dans le menu ouvert, « essai vider » vide les inventaires, « essai ambiance » branche un faux bouton, pour tous les joueurs connectés. */
public final class NuagineEssai extends JavaPlugin {
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (s instanceof Player || a.length == 0) return true; Api api = Api.get();
        for (Player p : Bukkit.getOnlinePlayers()) switch (a[0]) {
            case "menu" -> api.menu(p, a[1]);
            case "barre" -> { int v = Integer.parseInt(a[1]); var d = new Dessin(); for (int k = 0; k < 3; k++) d.nombre(0, 43 + 54 * k, false, v, true).barre(1, 29 + 54 * k, 42, v / 100.); api.page(p, new Fond("nuagine_quetes:quetes", "Barres", false), d.barre(2, 96, 82, v / 100.)).ouvrir(); }
            case "clic" -> new org.bukkit.event.inventory.InventoryClickEvent(p.getOpenInventory(), org.bukkit.event.inventory.InventoryType.SlotType.CONTAINER, Integer.parseInt(a[1]), org.bukkit.event.inventory.ClickType.LEFT, org.bukkit.event.inventory.InventoryAction.PICKUP_ALL).callEvent();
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
}
