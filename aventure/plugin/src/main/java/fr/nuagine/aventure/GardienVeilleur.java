package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.mm;
import com.google.gson.annotations.SerializedName;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

/** Le Veilleur : il dort et ses mains tombent. On ne le bat pas, on le réveille en faisant sonner les cloches qui s'allument. */
final class GardienVeilleur extends Salle {
    private static final class R { double[] centre; int[][] cloches; float taille; Map<String, double[]> pieces; double rayon, main, vague; @SerializedName("entree-z") double entree; @SerializedName("cloche-secondes") int secondes; @SerializedName("coups-de-cloche") int coups; }
    private record Onde(Location c, int t0, Set<UUID> touches) {}
    private final R r = reglages(R.class); private final Entity[][] mains = new Entity[2][]; private final Location[] repos = new Location[2]; private Entity[] tete;
    private final Entity[][] petites, voiles; private final int[] mousse, allume; private final List<Onde> ondes = new ArrayList<>(); private double jauge; private boolean moussu; private int coup, sonne;
    GardienVeilleur(Partie g, Chapitre.Salle d) { super(g, d); int q = r.cloches.length; petites = new Entity[q][]; voiles = new Entity[q][]; mousse = new int[q]; allume = new int[q]; }

    private Location piece(String k) { return g.L(r.pieces.get(k)); }
    @Override void remettre() { for (int[] p : r.cloches) g.sol(p, false); }
    @Override void ouvrir() { if (g.nombre() > 1) g.dans(100, () -> g.dire("Partagez-vous les cloches.")); }
    @Override void endormi(Player p) { jauge = Math.max(0, jauge - .04); }
    @Override void nettoyer() { ondes.clear(); }
    @Override void poser() {
        g.scene.modele(piece("corps"), "veilleur/corps", r.taille, Scene.Vue.PACK); tete = new Entity[]{g.scene.modele(piece("tete"), "veilleur/tete", r.taille, Scene.Vue.PACK), g.scene.bloc(piece("tete"), Material.CALCITE.createBlockData(), 4.2f, 3.6f, 3.6f, Scene.Vue.SANS)};
        Location c = piece("corps"); g.scene.bloc(c, Material.STONE.createBlockData(), 5.4f, 7.6f, 4, Scene.Vue.SANS); g.scene.bloc(c.clone().add(0, 2.4, 0), Material.MOSS_BLOCK.createBlockData(), 10.5f, 2.6f, 3, Scene.Vue.SANS); g.scene.bloc(c.clone().add(0, .6, 2.2), Material.GOLD_BLOCK.createBlockData(), 1, 1.4f, 1, Scene.Vue.SANS);
        for (int i = 0; i < 2; i++) { String k = i == 0 ? "main_g" : "main_d"; repos[i] = piece(k); mains[i] = new Entity[]{g.scene.modele(repos[i], "veilleur/" + k, r.taille, Scene.Vue.PACK), g.scene.bloc(repos[i], Material.ANDESITE.createBlockData(), 2.7f, 2.2f, 2.8f, Scene.Vue.SANS)}; }
        for (int i = 0; i < r.cloches.length; i++) { int[] q = r.cloches[i]; int k = i; petites[i] = g.cloche(q[0] + .5, q[2] + .5); g.scene.zone(g.L(q[0] + .5, q[1], q[2] + .5), 2.2f, 4, p -> frapper(p, k)); }
    }
    private void deplacer(int m, Location l, int t) { for (Entity e : mains[m]) { ((Display) e).setTeleportDuration(t); e.teleport(l); } }
    @Override void tick(List<Player> l) {
        var la = l.stream().filter(p -> g.z(p) < r.entree).toList(); ondes(la); if (g.n % 5 == 0) g.avance((float) jauge); if (la.isEmpty()) { coup = Math.max(coup, g.n + 80); return; }
        if (g.n >= coup) { coup = g.n + (int) (110 - 35 * jauge); tomberMain(la.get(g.h.nextInt(la.size())).getLocation()); }
        int on = 0; for (int i = 0; i < r.cloches.length; i++) if (allume[i] > 0) { if (allume[i] <= g.n) { eteindre(i); sonne = g.n + 30; } else { on++; if (g.n % 6 == 0) { int[] q = r.cloches[i]; g.w.spawnParticle(Particle.DUST, g.L(q[0] + .5, q[1] + 2, q[2] + .5), 8, .6, 1.4, .6, Partie.OR); } } }
        boolean couverte = Arrays.stream(mousse).anyMatch(x -> x > 0); if (couverte || g.n < sonne || on >= Math.min(r.cloches.length, l.size())) return;
        int k = g.h.nextInt(r.cloches.length); for (int i = 0; i < r.cloches.length && allume[k] > 0; i++) k = (k + 1) % r.cloches.length; if (allume[k] > 0) return; allume[k] = g.n + 20 * r.secondes; g.briller(petites[k], true); g.sol(r.cloches[k], true); int[] q = r.cloches[k]; g.son(g.L(q[0], q[1] + 2, q[2]), Sound.BLOCK_BELL_RESONATE, 1.5f, 1.6f); if (l.size() == 1) sonne = g.n + 60;
    }
    private void eteindre(int i) { allume[i] = 0; g.briller(petites[i], false); g.sol(r.cloches[i], false); }
    /** Une ombre prévient 1,5 seconde, la main tombe, puis une vague part en rond. */
    private void tomberMain(Location but) {
        Location c = but.clone(), o = g.L(r.centre); c.setY(o.getY() + .05); double x = c.getX() - o.getX(), z = c.getZ() - o.getZ(), e = Math.hypot(x, z); if (e > r.rayon) { c.setX(o.getX() + x * r.rayon / e); c.setZ(o.getZ() + z * r.rayon / e); } int m = x >= 0 ? 0 : 1; c.setYaw(0); c.setPitch(0);
        deplacer(m, c.clone().add(0, 7, 0), 14); g.son(c, Sound.ENTITY_IRON_GOLEM_STEP, 1.2f, .5f);
        for (int t = 0; t < 30; t += 3) { double k = 2.3 * (t + 6) / 33; g.dans(t, () -> { for (int a = 0; a < 20; a++) { double t1 = a * Math.PI / 10; g.w.spawnParticle(Particle.DUST, c.clone().add(Math.cos(t1) * 2.3, .1, Math.sin(t1) * 2.3), 1, 0, 0, 0, Partie.OMBRE); if (a % 2 == 0) g.w.spawnParticle(Particle.DUST, c.clone().add(Math.cos(t1) * k, .1, Math.sin(t1) * k), 1, 0, 0, 0, Partie.OMBRE); } }); }
        g.dans(27, () -> { if (enCours()) deplacer(m, c.clone().add(0, 1.15, 0), 3); });
        g.dans(30, () -> { if (!enCours()) return; g.son(c, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.5f, .5f); g.w.spawnParticle(Particle.BLOCK, c, 40, 1.4, .2, 1.4, Material.MOSS_BLOCK.createBlockData());
            for (Player p : g.presents()) { Vector v = p.getLocation().toVector().subtract(c.toVector()); double f = Math.hypot(v.getX(), v.getZ()); if (f < 2.4 && v.getY() < 3 && v.getY() > -2) g.blesser(p, r.main, f < .1 ? new Vector(0, .5, 0) : v.setY(0).normalize().multiply(.7).setY(.4)); }
            ondes.add(new Onde(c, g.n, new HashSet<>())); });
        g.dans(50, () -> deplacer(m, repos[m], 20));
    }
    private void ondes(List<Player> la) {
        for (Onde o : List.copyOf(ondes)) {
            double k = 2.4 + (g.n - o.t0) * .36; if (k > 14) { ondes.remove(o); continue; }
            if (g.n % 2 == 0) { int c = (int) (k * 5); for (int a = 0; a < c; a++) { double t1 = a * 2 * Math.PI / c; g.w.spawnParticle(Particle.DUST, o.c.clone().add(Math.cos(t1) * k, .15, Math.sin(t1) * k), 1, 0, 0, 0, Partie.ROSE); } }
            for (Player p : la) { Vector v = p.getLocation().toVector().subtract(o.c.toVector()); double d = Math.hypot(v.getX(), v.getZ()); if (Math.abs(d - k) < .45 && v.getY() < .35 && v.getY() > -1.5 && o.touches.add(p.getUniqueId())) g.blesser(p, r.vague, v.setY(0).normalize().multiply(.4).setY(.25)); }
        }
    }
    private void frapper(Player p, int i) {
        if (!enCours() || !g.suivis.containsKey(p.getUniqueId())) return; int[] q = r.cloches[i]; Location o = g.L(q[0] + .5, q[1] + 2, q[2] + .5);
        if (mousse[i] > 0) { g.geste(p, this); g.son(o, Sound.BLOCK_MOSS_BREAK, 1, 1); g.w.spawnParticle(Particle.BLOCK, o, 25, .5, .8, .5, Material.MOSS_BLOCK.createBlockData()); if (--mousse[i] == 0) { for (Entity e : voiles[i]) g.scene.oter(e); g.son(o, Sound.BLOCK_BELL_USE, 1, 1.8f); if (Arrays.stream(mousse).allMatch(x -> x == 0)) { sonne = g.n + 30; g.dire("Propre. Continue, il ronfle moins."); } } return; }
        if (allume[i] == 0) { p.sendActionBar(mm("<#ffe9dc>Elle dort encore. Attends qu'elle s'allume.")); g.son(o, Sound.BLOCK_BELL_USE, .3f, 2); return; }
        g.geste(p, this); eteindre(i); sonne = g.n + 50; g.son(o, Sound.BLOCK_BELL_USE, 2, 1.3f); g.w.spawnParticle(Particle.DUST, o, 40, .8, 1, .8, Partie.OR); int c = g.nombre(); jauge += 1 / (r.coups * (c == 1 ? 1 : c == 2 ? 1.7 : 2.4)) + 1e-9;
        if (jauge >= 1) { eveiller(); return; }
        if (jauge >= .5 && !moussu) { moussu = true; for (int k = 0; k < r.cloches.length; k++) { if (allume[k] > 0) eteindre(k); mousse[k] = 4; int[] v = r.cloches[k]; voiles[k] = new Entity[]{g.scene.bloc(g.L(v[0] + .5, v[1] + 2.3, v[2] + .5), Material.MOSS_BLOCK.createBlockData(), 1.7f, 1.9f, 1.7f, Scene.Vue.TOUS), g.scene.bloc(g.L(v[0] + .7, v[1] + 3, v[2] + .3), Material.FLOWERING_AZALEA_LEAVES.createBlockData(), 1.4f, 1.2f, 1.5f, Scene.Vue.TOUS)}; } g.dire("La mousse ! Frappe-la, sur toutes les cloches."); }
    }
    private void eveiller() {
        ondes.clear(); for (int i = 0; i < r.cloches.length; i++) if (allume[i] > 0) eteindre(i);
        g.scene.oter(tete[0]); g.scene.modele(piece("tete"), "veilleur/eveil", r.taille, Scene.Vue.PACK); deplacer(0, repos[0], 20); deplacer(1, repos[1], 20); g.reussir(this);
    }
    @Override String etat() { return " jauge=" + Math.round(jauge * 100) + " allumees=" + Partie.liste(Arrays.stream(allume).map(x -> x > 0 ? 1 : 0).toArray()) + " mousse=" + Partie.liste(mousse); }
}
