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
    private final NuagineMetiers pl; Effets(NuagineMetiers pl) { this.pl = pl; pl.getServer().getPluginManager().registerEvents(this, pl); pl.getServer().getScheduler().runTaskTimer(pl, this::pattes, 20, 8); }
    private static String cle(Metier m) { return m.name() + ":sans_effet"; }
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
    private final java.util.Map<UUID, Location> pas = new java.util.HashMap<>(); private boolean gauche;
    /** Aventurier : une empreinte à chaque pas, d'un pied puis de l'autre. */
    private void pattes() {
        gauche = !gauche; for (Player p : Bukkit.getOnlinePlayers()) {
            if (!actif(p, Metier.AVENTURIER) || p.isInvisible() || p.getGameMode() == GameMode.SPECTATOR) continue; Location l = p.getLocation(), a = pas.put(p.getUniqueId(), l);
            if (a == null || a.getWorld() != l.getWorld() || a.distanceSquared(l) < .5 || p.getFallDistance() > 0 || p.isFlying()) continue; double r = Math.toRadians(l.getYaw()), c = gauche ? .18 : -.18;
            new ParticleBuilder(Particle.DUST).color(Color.fromRGB(0xffe9a0), .9f).location(l.clone().add(Math.cos(r) * c, .06, Math.sin(r) * c)).count(3).offset(.05, 0, .05).extra(0).receivers(16, true).spawn();
        }
    }
    @EventHandler public void depart(org.bukkit.event.player.PlayerQuitEvent e) { pas.remove(e.getPlayer().getUniqueId()); }
    private static void voir(Particle q, Location l, int n, double etale, double vitesse) { new ParticleBuilder(q).location(l).count(n).offset(etale, etale, etale).extra(vitesse).receivers(16, true).spawn(); }
}
