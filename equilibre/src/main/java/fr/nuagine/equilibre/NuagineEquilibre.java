package fr.nuagine.equilibre;

import io.papermc.paper.event.player.PlayerPurchaseEvent;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/** Règles d'équilibre, séparées de Nuagine : échanges bloqués et cactus ralenti. */
public final class NuagineEquilibre extends JavaPlugin implements Listener {
    /** Pousses nécessaires avant un nouveau cactus : 15 d'âge, puis celle qui pose le bloc. */
    private static final double POUSSES = 16;
    private boolean echanges; private double refus;

    @Override public void onEnable() {
        saveDefaultConfig(); echanges = getConfig().getBoolean("echanges-bloques", true);
        double v = Math.clamp(getConfig().getDouble("cactus", 50), 1, 100) / 100;
        // Un cactus refusé réessaie à la pousse suivante : il faut en moyenne POUSSES × (1/v - 1) refus.
        double r = POUSSES * (1 / v - 1); refus = r / (r + 1);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static void prevenir(Player p) { p.sendActionBar(Component.text("Les échanges avec les villageois sont désactivés.", TextColor.color(0xff8a80))); }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void parler(PlayerInteractEntityEvent e) {
        if (!echanges || !(e.getRightClicked() instanceof AbstractVillager)) return;
        ItemStack i = e.getPlayer().getInventory().getItem(e.getHand());
        if (i.getType() == Material.VILLAGER_SPAWN_EGG || i.getType() == Material.NAME_TAG && i.hasItemMeta() && i.getItemMeta().hasDisplayName()) return;
        e.setCancelled(true); prevenir(e.getPlayer());
    }
    /** Sécurité : si un autre plugin ouvre quand même l'échange, il ne donne rien. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void echanger(PlayerPurchaseEvent e) { if (echanges) { e.setCancelled(true); prevenir(e.getPlayer()); } }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void pousser(BlockGrowEvent e) {
        if (e.getNewState().getType() == Material.CACTUS && ThreadLocalRandom.current().nextDouble() < refus) e.setCancelled(true);
    }
}
