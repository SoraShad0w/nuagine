package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Grimper de marche en marche jusqu'au sommet. Le premier arrivé ouvre la suite ; les autres sont payés à leur arrivée, et aidés après deux chutes. */
final class SalleMontee extends Salle {
    /** À plusieurs : tant qu'un joueur reste sur une dalle, un souffle de pétales porte les autres. */
    private record Vol(int point, int debut) {}
    private static final class Duo { int[][] dalles; double[] entree; double[][] vol; int marches; }
    private static final class R { Duo duo; double[][] marches; double[] arrivee, sommet; int[] etapes; double bas; int minimum; }
    private final R r = reglages(R.class); private final Map<UUID, Set<Integer>> vues = new HashMap<>(); private final Set<UUID> arrives = new HashSet<>(); private final Map<UUID, Vol> vols = new HashMap<>(); private boolean rose;
    SalleMontee(Partie g, Chapitre.Salle d) { super(g, d); }
    @Override void tick(List<Player> l) {
        if (g.n % 100 == 0 && l.stream().anyMatch(p -> g.z(p) < d.poste[2])) guider();
        if (g.n % 20 == 0) g.avance((float) ((l.stream().mapToDouble(p -> p.getLocation().getY()).max().orElse(r.bas) - r.bas) / (r.sommet[1] + .5 - r.bas)));
    }
    @Override void remettre() { dalles(false); }
    private void dalles(boolean on) { rose = on; if (r.duo != null) for (int[] q : r.duo.dalles) g.dalle(q, on); }
    @Override void oublier(Player p) { vols.remove(p.getUniqueId()); }
    @Override void ouvrir() { if (r.duo != null && g.nombre() > 1) { dalles(true); g.dans(120, () -> { if (enCours()) g.dire("Une dalle rose. Si l'un de vous y reste, les pétales portent les autres."); }); } }
    private void souffle(List<Player> l) {
        Duo d = r.duo; Player tient = l.stream().filter(p -> Arrays.stream(d.dalles).anyMatch(q -> Math.abs(g.x(p) - q[0] - .5) < .9 && Math.abs(g.z(p) - q[2] - .5) < .9 && Math.abs(p.getLocation().getY() - q[1]) < .6)).findFirst().orElse(null);
        if (tient != null && g.n % 4 == 0) for (int k = 0; k < 8; k++) { double[] e = d.entree; g.w.spawnParticle(Particle.CHERRY_LEAVES, g.L(e[0] + g.h.nextDouble() * (e[3] - e[0]), e[1] + 1 + g.h.nextDouble() * 3, e[2] + g.h.nextDouble() * (e[5] - e[2])), 1, .1, .3, .1, 0); }
        for (Player p : l) {
            UUID u = p.getUniqueId(); Vol f = vols.get(u); Location o = p.getLocation();
            if (f == null) { if (tient == null || tient == p || !Partie.dans(d.entree, g.x(p), o.getY(), g.z(p))) continue; vols.put(u, f = new Vol(0, g.n)); g.geste(tient, this); g.geste(p, this); var v = vues.computeIfAbsent(u, x -> new HashSet<>()); for (int i = 0; i < d.marches; i++) v.add(i); g.son(o, Sound.ENTITY_BREEZE_SHOOT, .5f, 1.5f); }
            int k = f.point; var v = g.L(d.vol[k]).toVector().subtract(o.toVector()); if (v.length() < 1.1) { if (k + 1 == d.vol.length) { vols.remove(u); p.setVelocity(new org.bukkit.util.Vector(0, -.1, 0)); p.setFallDistance(0); continue; } vols.put(u, new Vol(++k, f.debut)); v = g.L(d.vol[k]).toVector().subtract(o.toVector()); }
            if (v.length() > 20 || g.n - f.debut > 100) { vols.remove(u); continue; }      // ailleurs, ou bloqué
            if (tient == null && k < 1) { vols.remove(u); continue; }      // la dalle est relâchée avant l'envol
            p.setVelocity(v.normalize().multiply(Math.min(.6, v.length() / 2 + .2))); p.setFallDistance(0); if (g.n % 4 == 0) g.w.spawnParticle(Particle.CHERRY_LEAVES, o, 4, .4, .2, .4, 0);
        }
    }
    @Override void lanterne(int i) { if (enCours()) guider(); }
    /** Kitsu attend près de la prochaine lanterne éteinte. */
    private void guider() { for (int i : r.etapes) if (!g.allumees[i]) { g.kitsu.aller(g.retours[i]); return; } g.kitsu.aller(g.place(r.arrivee)); }
    @Override void toujours(List<Player> l) {
        if (numero < g.debut) return; if (r.duo != null) { if (g.n % 20 == 0 && rose != l.size() > 1) dalles(!rose); if (g.n % 2 == 0 && (l.size() > 1 || !vols.isEmpty())) souffle(l); } if (g.n % 4 != 0) return;
        for (Player p : l) {
            UUID u = p.getUniqueId(); if (arrives.contains(u)) continue; Location o = p.getLocation(); double x = g.x(p); var v = vues.computeIfAbsent(u, k -> new HashSet<>());
            for (int i = 0; i < r.marches.length; i++) { double[] q = r.marches[i]; if (Math.abs(o.getY() - q[1]) < .7 && Math.hypot(x - q[0] - .5, g.z(p) - q[2] - .5) < 3 && v.add(i) && v.size() == 3) g.geste(p, this); }
            if (!Partie.dans(r.sommet, x, o.getY(), g.z(p))) continue;
            if (v.size() < r.minimum && !g.aides.contains(u)) { p.sendActionBar(mm(NON + "Il faut monter pas à pas.")); g.renvoyer(p); continue; }      // arrivé en haut sans grimper
            arrives.add(u); if (v.size() >= r.minimum) g.geste(p, this); if (enCours()) g.reussir(this); else g.payer(p, this);
        }
    }
    void arrive(Player p) { arrives.add(p.getUniqueId()); }
}
