package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Une carte par métier, avec son niveau et sa barre. */
final class MenuMetiers {
    private static final Fond FOND = new Fond("nuagine_metiers:metiers", "Métiers", false), AVENTURE = new Fond("nuagine_metiers:metiers_aventure", "Métiers", false);
    private final NuagineMetiers pl; private final MenuPaliers paliers; MenuMetiers(NuagineMetiers pl) { this.pl = pl; paliers = new MenuPaliers(pl, this); }

    void ouvrir(Player p) {
        var d = new Dessin(); var l7 = Metier.ouverts(); boolean aventure = l7.contains(Metier.AVENTURIER);
        for (Metier x : l7) {
            if (x == Metier.AVENTURIER) { d.barre(4, 123, 55, Metier.part(pl.points(p.getUniqueId(), x))); continue; }
            int k = x.ordinal(), g = 23 + k % 3 * 54, l = k / 3 * 2; long xp = pl.points(p.getUniqueId(), x); int v = Metier.niveau(xp);
            d.nombre(l, g + (v < 100 ? 35 : 34), false, v, false).barre(l + 1, g + 6, 42, Metier.part(xp));
        }
        Page m = aventure ? pl.api.page(p, AVENTURE, d, new Nombre(4, 118, Metier.niveau(pl.points(p.getUniqueId(), Metier.AVENTURIER)), false)) : pl.api.page(p, FOND, d);
        for (Metier x : l7) {
            int k = x.ordinal(), c = k % 3 * 3, l = k / 3 * 2; long xp = pl.points(p.getUniqueId(), x), r = Metier.reste(xp); int v = Metier.niveau(xp); boolean max = v >= Metier.MAX;
            String[] t = {x.detail, "Niveau " + v + " sur " + Metier.MAX, max ? OUI + "Niveau maximum !" : "Points : " + nombre(r) + " / " + nombre(Metier.cout(v)), "Butin doublé : " + pourcent(Metier.chance(v)), max ? null : "Prochain niveau : " + OR + "+" + petales(Metier.prime(v + 1)), CLIC + "voir les paliers"}; java.util.function.Consumer<org.bukkit.event.inventory.ClickType> voir = e -> paliers.ouvrir(p, x);
            if (x == Metier.AVENTURIER) { if (m.illustre()) m.bouton(0, 4, 9, 1, x.icone, voir, x.nom, t); m.image(0, 4, x.icone, m.illustre() || v > 64 ? 1 : v, voir, x.nom, t); if (!m.illustre()) m.barre(1, 4, 8, Metier.part(xp), voir, x.nom, t); }
            else if (m.illustre()) m.bouton(c, l, 3, 2, x.icone, voir, x.nom, t).image(c, l, x.icone, 1, voir, x.nom, t);
            else m.image(c, l, x.icone, v > 64 ? 1 : v, voir, x.nom, t).barre(c, l + 1, 3, Metier.part(xp), voir, x.nom, t);
        }
        m.bouton(aventure ? 1 : 0, aventure ? 5 : 4, aventure ? 7 : 9, 1, Material.BOOK, null, "Comment ça marche ?", "Joue normalement : chaque action", "fait progresser son métier.", "Chaque niveau rapporte des pétales et", "augmente tes chances de butin doublé.", GRIS + "Un bloc que tu as posé ne compte pas.", pl.frein());
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
}
