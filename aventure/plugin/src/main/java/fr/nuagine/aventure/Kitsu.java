package fr.nuagine.aventure;

import java.util.*;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Kitsu : neuf pièces animées avec le pack, un vrai renard sans. Mouvements écrits par outils/kitsu.py. */
final class Kitsu {
    record Cle(float t, Map<String, float[][]> poses) {}
    record Mouvement(int ticks, boolean boucle, List<Cle> cles) {}
    record Corps(float taille, List<String> pieces, Map<String, Mouvement> animations) {}
    private static final Corps CORPS = Plan.lire(Kitsu.class, "/kitsu.json", Corps.class);
    private static final float VITESSE = .26f;

    private final Scene scene; private final Map<String, ItemDisplay> pieces = new LinkedHashMap<>(); private final Fox renard; private final Interaction clic; private final TextDisplay bulle;
    private Location ici, but; private float regard; private String anim = "s_asseoir"; private int t, n, parle; private boolean assis = true;

    Kitsu(Scene s, Location l, Consumer<Player> touche) {
        scene = s; ici = l.clone(); regard = l.getYaw();
        for (String k : CORPS.pieces) pieces.put(k, s.modele(ici, "kitsu/" + k, CORPS.taille, Scene.Vue.PACK));
        pieces.values().forEach(d -> d.setTeleportDuration(3));
        renard = s.poser(Fox.class, ici, Scene.Vue.SANS, f -> { f.setAI(false); f.setInvulnerable(true); f.setSilent(true); f.setGravity(false); f.setCollidable(false); f.setAdult(); f.setRemoveWhenFarAway(false); });
        renard.setFoxType(Fox.Type.RED); renard.setSitting(true);      // après l'apparition : le jeu tire la couleur au hasard
        clic = s.zone(ici, 1.2f, 1.5f, touche);
        bulle = s.poser(TextDisplay.class, ici.clone().add(0, 1.75, 0), Scene.Vue.TOUS, d -> { d.setBillboard(Display.Billboard.CENTER); d.setBackgroundColor(Color.fromARGB(0xd82e1a20)); d.setLineWidth(170); d.setTeleportDuration(3); d.setViewRange(.5f); });
        t = CORPS.animations.get(anim).ticks; montrer(0);
    }
    boolean entier() { return clic.isValid() && renard.isValid() && pieces.values().stream().allMatch(Entity::isValid); }
    Location lieu() { return ici.clone(); }

    /** Marche tout droit jusque-là ; trop loin ou à une autre hauteur, un petit nuage et le voilà. */
    void aller(Location l) {
        if (l.distanceSquared(ici) < .3) return;
        if (Math.abs(l.getY() - ici.getY()) > 1.2 || l.distanceSquared(ici) > 900) { nuage(); ici = l.clone(); regard = l.getYaw(); placer(); nuage(); jouer("joie"); return; }
        but = l.clone(); assis = false; renard.setSitting(false); jouer("marcher");
    }
    private void nuage() { ici.getWorld().spawnParticle(Particle.CLOUD, ici.clone().add(0, .5, 0), 14, .3, .3, .3, .02); }
    void regarder(Location l) { double dx = l.getX() - ici.getX(), dz = l.getZ() - ici.getZ(); if (dx * dx + dz * dz > .1) { regard = (float) Math.toDegrees(Math.atan2(-dx, dz)); placer(); } }
    void joie() { if (but == null) jouer("joie"); }
    void dire(Component c) { bulle.text(c); parle = 110; }
    private void jouer(String a) { anim = a; t = 0; }

    void tick() {
        n++; if (parle > 0 && --parle == 0) bulle.text(Component.empty());
        if (but != null && n % 2 == 0) {
            var v = but.toVector().subtract(ici.toVector()); double d = v.length();
            if (d < VITESSE * 2) { ici = but; but = null; if (ici.getYaw() != 0) regard = ici.getYaw(); assis = true; renard.setSitting(true); jouer("s_asseoir"); }
            else { regard = (float) Math.toDegrees(Math.atan2(-v.getX(), v.getZ())); ici.add(v.multiply(VITESSE * 2 / d)); }
            placer();
        }
        if (n % 2 != 0) return;
        Mouvement m = CORPS.animations.get(anim);
        if (t >= m.ticks) {
            if (m.boucle && anim.equals("marcher")) t = 0;
            else if (anim.equals("joie")) { if (assis) jouer("s_asseoir"); else jouer("marcher"); }
            else { if (assis && n % 160 < 2 && !anim.equals("oreilles")) jouer("oreilles"); else if (anim.equals("oreilles")) { anim = "s_asseoir"; t = CORPS.animations.get(anim).ticks; montrer(4); return; } else return; }
        }
        t += 2; montrer(2);
    }
    private void placer() {
        Location l = ici.clone(); l.setYaw(regard); l.setPitch(0);
        pieces.values().forEach(d -> d.teleport(l)); renard.teleport(l); clic.teleport(l); bulle.teleport(l.clone().add(0, 1.75, 0));
    }
    /** Pose à l'instant t, entre deux images clés. */
    private void montrer(int duree) {
        Mouvement m = CORPS.animations.get(anim); float x = Math.min(t, m.ticks); int k = 0; while (k < m.cles.size() - 2 && m.cles.get(k + 1).t <= x) k++;
        Cle a = m.cles.get(k), b = m.cles.get(k + 1); float e = Math.clamp((x - a.t) / (b.t - a.t), 0, 1);
        pieces.forEach((nom, d) -> {
            float[][] p = a.poses.get(nom), q = b.poses.get(nom);
            var v = new Vector3f(p[0]).lerp(new Vector3f(q[0]), e).mul(CORPS.taille); var r = new Quaternionf(p[1][0], p[1][1], p[1][2], p[1][3]).slerp(new Quaternionf(q[1][0], q[1][1], q[1][2], q[1][3]), e);
            d.setInterpolationDelay(0); d.setInterpolationDuration(duree); d.setTransformation(Scene.forme(v, r, CORPS.taille));
        });
    }
}
