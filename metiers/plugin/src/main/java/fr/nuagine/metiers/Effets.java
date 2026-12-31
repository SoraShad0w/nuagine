package fr.nuagine.metiers;

import com.destroystokyo.paper.ParticleBuilder;
import fr.nuagine.api.ActionEvent;
import java.util.UUID;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerFishEvent;

/** Petits effets du niveau 125, vus à 16 blocs au plus. Chacun se coupe dans le menu. */
final class Effets implements Listener {
    private final NuagineMetiers pl; Effets(NuagineMetiers pl) { this.pl = pl; pl.getServer().getPluginManager().registerEvents(this, pl); }
    private static String cle(Metier m) { return "SANS_EFFET_" + m.name(); }
    boolean coupe(UUID u, Metier m) { return pl.lire(u, cle(m)) != 0; }
    void basculer(Player p, Metier m) { pl.noter(p.getUniqueId(), cle(m), coupe(p.getUniqueId(), m) ? 0 : 1); }
    private boolean actif(Player p, Metier m) { return pl.recompenses.a(p.getUniqueId(), m, Palier.EFFET) && !coupe(p.getUniqueId(), m); }

    @EventHandler public void action(ActionEvent e) {
        Player p = e.joueur(); Location l = e.source() instanceof BlockBreakEvent b ? b.getBlock().getLocation().add(.5, .5, .5) : e.source() instanceof EntityDeathEvent d ? d.getEntity().getLocation().add(0, .8, 0) : e.source() instanceof PlayerFishEvent f ? f.getHook().getLocation() : null; if (l == null) return;
        switch (e.type()) {
            case "MINER" -> { if (actif(p, Metier.MINEUR)) voir(Particle.END_ROD, l, 3, .3, .02); }
            case "BOIS" -> { if (actif(p, Metier.BUCHERON)) voir(Particle.CHERRY_LEAVES, l, 5, .4, 0); }
            case "RECOLTE" -> { if (actif(p, Metier.FERMIER)) voir(Particle.WAX_ON, l, 4, .35, .5); }
            case "CHASSE" -> { if (actif(p, Metier.CHASSEUR)) voir(Particle.SOUL_FIRE_FLAME, l, 8, .3, .04); }
            case "PECHE" -> { if (actif(p, Metier.PECHEUR)) { voir(Particle.BUBBLE_POP, l, 12, .4, .02); voir(Particle.GLOW, l, 4, .4, .02); } }
            default -> { }
        }
    }
    @EventHandler(ignoreCancelled = true) public void nourrir(EntityEnterLoveModeEvent e) { if (e.getHumanEntity() instanceof Player p && actif(p, Metier.ELEVEUR)) voir(Particle.HEART, e.getEntity().getLocation().add(0, 1.1, 0), 4, .4, 0); }
    private static void voir(Particle q, Location l, int n, double etale, double vitesse) { new ParticleBuilder(q).location(l).count(n).offset(etale, etale, etale).extra(vitesse).receivers(16, true).spawn(); }
}
