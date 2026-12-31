package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import java.util.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/** Grimper de marche en marche jusqu'au sommet. Le premier arrivé ouvre la suite ; les autres sont payés à leur arrivée, et aidés après deux chutes. */
final class SalleMontee extends Salle {
    private static final class R { double[][] marches; double[] arrivee, sommet; int[] etapes; double bas; int minimum; }
    private final R r = reglages(R.class); private final Map<UUID, Set<Integer>> vues = new HashMap<>(); private final Set<UUID> arrives = new HashSet<>();
    SalleMontee(Partie g, Chapitre.Salle d) { super(g, d); }
    @Override void tick(List<Player> l) {
        if (g.n % 100 == 0 && l.stream().anyMatch(p -> g.z(p) < d.poste[2])) guider();
        if (g.n % 20 == 0) g.avance((float) ((l.stream().mapToDouble(p -> p.getLocation().getY()).max().orElse(r.bas) - r.bas) / (r.sommet[1] + .5 - r.bas)));
    }
    @Override void lanterne(int i) { if (enCours()) guider(); }
    /** Kitsu attend près de la prochaine lanterne éteinte. */
    private void guider() { for (int i : r.etapes) if (!g.allumees[i]) { g.kitsu.aller(g.retours[i]); return; } g.kitsu.aller(g.place(r.arrivee)); }
    @Override void toujours(List<Player> l) {
        if (g.n % 4 != 0 || numero < g.debut) return;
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
