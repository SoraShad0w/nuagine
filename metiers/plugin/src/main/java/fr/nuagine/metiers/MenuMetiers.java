package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Une carte par métier, avec son niveau et sa barre. */
final class MenuMetiers {
    private static final Fond FOND = new Fond("nuagine_metiers:metiers", "Métiers", false);
    private final NuagineMetiers pl; MenuMetiers(NuagineMetiers pl) { this.pl = pl; }

    void ouvrir(Player p) {
        var d = new Dessin();
        for (Metier x : Metier.values()) {
            int k = x.ordinal(), g = 23 + k % 3 * 54, l = k / 3 * 2; long xp = pl.points(p.getUniqueId(), x); int v = Metier.niveau(xp);
            d.nombre(l, g + (v < 100 ? 35 : 34), false, v, false).barre(l + 1, g + 6, 42, v >= Metier.MAX ? 1 : (double) Metier.reste(xp) / Metier.cout(v));
        }
        Page m = pl.api.page(p, FOND, d);
        for (Metier x : Metier.values()) {
            int k = x.ordinal(), c = k % 3 * 3, l = k / 3 * 2; long xp = pl.points(p.getUniqueId(), x), r = Metier.reste(xp); int v = Metier.niveau(xp); boolean max = v >= Metier.MAX;
            String[] t = {x.detail, "Niveau " + v + " sur " + Metier.MAX, max ? OUI + "Niveau maximum !" : "Points : " + nombre(r) + " / " + nombre(Metier.cout(v)), "Butin doublé : " + pourcent(Metier.chance(v)), max ? null : "Prochain niveau : " + OR + "+" + petales(Metier.prime(v + 1))};
            if (m.illustre()) m.bouton(c, l, 3, 2, x.icone, null, x.nom, t).image(c, l, x.icone, 1, null, x.nom, t);
            else m.image(c, l, x.icone, v, null, x.nom, t).barre(c, l + 1, 3, max ? 1 : (double) r / Metier.cout(v), null, x.nom, t);
        }
        m.bouton(0, 4, 9, 1, Material.BOOK, null, "Comment ça marche ?", "Joue normalement : chaque action", "fait progresser son métier.", "Chaque niveau rapporte des pétales et", "augmente tes chances de butin doublé.", GRIS + "Un bloc que tu as posé ne compte pas.");
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
}
