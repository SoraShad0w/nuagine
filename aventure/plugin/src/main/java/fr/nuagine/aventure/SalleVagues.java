package fr.nuagine.aventure;

import com.google.gson.annotations.SerializedName;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

/** Trois vagues de brumes rondes à toucher. Même force pour tous : l'arme ne compte pas. */
final class SalleVagues extends Salle {
    private static final class R { double[][] naissances; double[] centre; double rayon, degats, vitesse; @SerializedName("entree-z") double entree; @SerializedName("sortie-z") double sortie; int[][] vagues; int coups; }
    private final class Brume { Location o; Entity[] corps; Interaction zone; int vie = r.coups, recul, souffle, touche; final double phase = g.h.nextDouble() * 6; Vector v = new Vector(); }
    private final R r = reglages(R.class); private final Map<UUID, Brume> brumes = new HashMap<>(); private int vague, pause, total;
    SalleVagues(Partie g, Chapitre.Salle d) { super(g, d); }

    @Override void tick(List<Player> l) {
        var la = l.stream().filter(p -> g.z(p) < r.entree && g.z(p) > r.sortie).toList(); int[] combien = r.vagues[Math.clamp(l.size() - 1, 0, r.vagues.length - 1)];
        if (brumes.isEmpty()) {
            if (vague == combien.length) { g.reussir(this); return; } if (la.isEmpty() || pause > g.n) return; total = combien[vague++];
            for (int i = 0; i < total; i++) { double[] q = r.naissances[i % r.naissances.length]; naitre(g.L(q[0] + g.h.nextDouble(-1, 1), q[1] + 1, q[2] + g.h.nextDouble(-1, 1))); } g.info("Vague %s sur %s", vague, combien.length); return;
        }
        if (g.n % 10 == 0) g.avance((float) brumes.size() / Math.max(1, total)); if (g.n % 2 != 0) return;
        for (Brume b : List.copyOf(brumes.values())) bouger(b, la);
    }
    private void bouger(Brume b, List<Player> la) {
        Player c = la.stream().min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(b.o))).orElse(null); double e = 99; Vector v = new Vector();
        if (c != null) { v = c.getLocation().toVector().subtract(b.o.toVector()).setY(0); e = v.length(); if (e > .1) v.multiply(1 / e); }
        if (b.recul > 0) { b.recul -= 2; b.o.add(b.v); }
        else if (b.souffle > 0) { b.souffle -= 2; if (b.souffle == 0) souffler(b, la, v); }
        else if (e < 1.7) { b.souffle = 18; taille(b, 1.5f, 16); g.son(b.o, Sound.ENTITY_PUFFER_FISH_BLOW_UP, .6f, 1.3f); g.dans(19, () -> { if (brumes.containsValue(b)) taille(b, 1, 6); }); }
        else if (c != null) { b.o.add(v.multiply(Math.min(r.vitesse * 2, e))); for (Brume a : brumes.values()) if (a != b) { Vector k = b.o.toVector().subtract(a.o.toVector()).setY(0); double f = k.length(); if (f < 1.4 && f > .01) b.o.add(k.multiply(.06 / f)); } }
        Location m = g.L(r.centre); double cx = b.o.getX() - m.getX(), cz = b.o.getZ() - m.getZ(), dc = Math.hypot(cx, cz); if (dc > r.rayon) { b.o.setX(m.getX() + cx * r.rayon / dc); b.o.setZ(m.getZ() + cz * r.rayon / dc); }
        Location q = b.o.clone(); q.setY(r.centre[1] + 1 + Math.sin(g.n * .12 + b.phase) * .18); if (c != null) q.setYaw((float) Math.toDegrees(Math.atan2(-(c.getX() - q.getX()), c.getZ() - q.getZ()))); for (Entity x : b.corps) x.teleport(q); b.zone.teleport(q.clone().subtract(0, .6, 0));
    }
    private void souffler(Brume b, List<Player> la, Vector v) {
        g.w.spawnParticle(Particle.CLOUD, b.o, 12, .6, .3, .6, .05); g.son(b.o, Sound.ENTITY_BREEZE_SHOOT, .5f, 1.4f); b.recul = 20; b.v = v.clone().multiply(-.08);
        for (Player p : la) { Vector q = p.getLocation().toVector().subtract(b.o.toVector()).setY(0); if (q.length() < 2.3) g.blesser(p, r.degats, q.lengthSquared() < .01 ? null : q.normalize().multiply(.6).setY(.3)); }
    }
    private void taille(Brume b, float k, int t) { for (Entity e : b.corps) { Display x = (Display) e; var f = x.getTransformation(); float s = e instanceof BlockDisplay ? .9f * k : k; f.getScale().set(s); if (e instanceof BlockDisplay) f.getTranslation().set(-s / 2); x.setInterpolationDelay(0); x.setInterpolationDuration(t); x.setTransformation(f); } }
    private void naitre(Location o) {
        Brume b = new Brume(); b.o = o; b.corps = new Entity[]{g.scene.modele(o, "brume", 1, Scene.Vue.PACK), g.scene.bloc(o, Material.WHITE_WOOL.createBlockData(), .9f, .9f, .9f, Scene.Vue.SANS)}; for (Entity e : b.corps) ((Display) e).setTeleportDuration(2);
        b.zone = g.scene.zone(o.clone().subtract(0, .6, 0), 1.3f, 1.3f, p -> taper(p, b)); brumes.put(b.zone.getUniqueId(), b); g.w.spawnParticle(Particle.CLOUD, o, 10, .4, .4, .4, .02);
    }
    private void taper(Player p, Brume b) {
        if (b.touche > g.n || !g.suivis.containsKey(p.getUniqueId())) return; b.touche = g.n + 7; g.geste(p, this); b.vie--; b.souffle = 0; b.recul = 10; Vector v = b.o.toVector().subtract(p.getLocation().toVector()).setY(0); b.v = v.lengthSquared() < .01 ? new Vector() : v.normalize().multiply(.3);
        taille(b, .7f, 2); g.dans(4, () -> { if (brumes.containsValue(b)) taille(b, 1, 6); }); g.son(b.o, Sound.BLOCK_WOOL_HIT, 1, 1.4f); g.w.spawnParticle(Particle.CHERRY_LEAVES, b.o, 6, .4, .4, .4, 0); if (b.vie > 0) return;
        oter(b); brumes.remove(b.zone.getUniqueId()); g.w.spawnParticle(Particle.CHERRY_LEAVES, b.o, 30, .6, .5, .6, 0); g.son(b.o, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.6f);
        if (brumes.isEmpty()) { pause = g.n + 60; for (Player j : g.presents()) Partie.soigner(j); }
    }
    private void oter(Brume b) { for (Entity e : b.corps) g.scene.oter(e); g.scene.oter(b.zone); }
    @Override void nettoyer() { brumes.values().forEach(this::oter); brumes.clear(); }
    @Override String etat() { return " vague=" + vague + " brumes=" + brumes.size(); }
}
