package fr.nuagine.aventure;

import java.io.*;
import java.util.*;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.*;

/** Kitsu : neuf pièces animées avec le pack, un vrai renard roux sans. Le mouvement est joué par Modele, le lecteur commun. */
final class Kitsu {
    private static final Modele.Fichier CORPS; static { try { CORPS = new Modele.Fichier(Kitsu.class.getResourceAsStream("/kitsu.json")); } catch (IOException e) { throw new UncheckedIOException(e); } }
    private static final double VITESSE = .26;

    private final List<ItemDisplay> pieces = new ArrayList<>(); private final Modele modele = new Modele(CORPS, k -> Scene.objet("kitsu/" + k), "assis"); private final Fox renard; private final Interaction clic; private final TextDisplay bulle;
    private Location ici, but; private float regard; private int n, parle;

    Kitsu(Scene s, Location l, Consumer<Player> touche) {
        ici = l.clone(); regard = l.getYaw();
        for (String k : CORPS.pieces) { ItemDisplay d = s.modele(ici, "kitsu/" + k, 1, Scene.Vue.PACK); d.setTeleportDuration(3); d.setBrightness(null); modele.habiller(k, d); pieces.add(d); }
        renard = s.poser(Fox.class, ici, Scene.Vue.SANS, f -> { f.setAI(false); f.setInvulnerable(true); f.setSilent(true); f.setGravity(false); f.setCollidable(false); f.setAdult(); f.setRemoveWhenFarAway(false); });
        renard.setFoxType(Fox.Type.RED); renard.setSitting(true);      // après l'apparition : le jeu tire la couleur au hasard
        clic = s.zone(ici, 1.2f, 1.5f, touche);
        bulle = s.poser(TextDisplay.class, ici.clone().add(0, 1.75, 0), Scene.Vue.TOUS, d -> { d.setBillboard(Display.Billboard.CENTER); d.setBackgroundColor(Color.fromARGB(0xd82e1a20)); d.setLineWidth(170); d.setTeleportDuration(3); d.setViewRange(.5f); });
    }
    boolean entier() { return clic.isValid() && renard.isValid() && pieces.stream().allMatch(Entity::isValid); }
    boolean vu() { return !ici.getNearbyPlayers(48).isEmpty(); }

    /** Marche tout droit jusque-là ; trop loin ou à une autre hauteur, un petit nuage et le voilà. */
    void aller(Location l) {
        if (but != null && but.distanceSquared(l) < .3 || but == null && l.distanceSquared(ici) < .3) return;
        if (Math.abs(l.getY() - ici.getY()) > 1.2 || l.distanceSquared(ici) > 900) { nuage(); but = null; ici = l.clone(); regard = l.getYaw(); renard.setSitting(true); placer(); nuage(); modele.jouer("joie", "assis"); return; }
        but = l.clone(); renard.setSitting(false); modele.jouer("marcher", null);
    }
    private void nuage() { ici.getWorld().spawnParticle(Particle.CLOUD, ici.clone().add(0, .5, 0), 14, .3, .3, .3, .02); }
    void regarder(Location l) { double dx = l.getX() - ici.getX(), dz = l.getZ() - ici.getZ(); if (but == null && dx * dx + dz * dz > .1) { regard = (float) Math.toDegrees(Math.atan2(-dx, dz)); placer(); } }
    void joie() { if (but == null) modele.jouer("joie", "assis"); }
    void dire(Component c) { bulle.text(c); parle = 110; }

    void tick() {
        n++; if (parle > 0 && --parle == 0) bulle.text(Component.empty());
        if (but != null && n % 2 == 0) {
            var v = but.toVector().subtract(ici.toVector()); double d = v.length();
            if (d < VITESSE * 2) { ici = but; but = null; regard = ici.getYaw(); renard.setSitting(true); modele.jouer("s_asseoir", "assis"); }
            else { regard = (float) Math.toDegrees(Math.atan2(-v.getX(), v.getZ())); ici.add(v.multiply(VITESSE * 2 / d)); }
            placer();
        }
        if (but == null) { if (n % 170 == 0 && modele.anim().equals("assis")) modele.jouer("oreilles", null); else if (n % 170 == 34 && modele.anim().equals("oreilles")) modele.jouer("assis", null); }
        modele.tick();
    }
    private void placer() {
        Location l = ici.clone(); l.setYaw(regard); l.setPitch(0);
        pieces.forEach(d -> d.teleport(l)); renard.teleport(l); clic.teleport(l); bulle.teleport(l.clone().add(0, 1.75, 0));
    }
}
