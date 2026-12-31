package fr.nuagine.aventure;

import java.util.List;
import org.bukkit.entity.Player;

/** Marcher jusqu'à une lanterne et l'allumer. Kitsu part devant quand un joueur avance. */
final class SalleLanterne extends Salle {
    private static final class R { int allumer; @com.google.gson.annotations.SerializedName("part-quand-z") double z; }
    private final R r = reglages(R.class);
    SalleLanterne(Partie g, Chapitre.Salle d) { super(g, d); }
    int cible() { return r.allumer; }
    @Override void tick(List<Player> l) { if (g.n % 20 == 0 && l.stream().anyMatch(p -> g.z(p) < r.z)) g.kitsu.aller(g.poste(d)); }
    @Override void lanterne(int i) { if (i == r.allumer) g.reussir(this); }
}
