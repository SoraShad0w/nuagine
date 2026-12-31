package fr.nuagine.niveaux;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Menus du niveau et du classement. */
final class Menus {
    static final Fond NIVEAU = new Fond("nuagine_niveaux:niveau", "Niveau de l'île", false), CLASSEMENT = new Fond("nuagine_niveaux:classement", "Classement des îles", false);
    private final NuagineNiveaux pl; private final Api api;
    Menus(NuagineNiveaux pl) { this.pl = pl; api = pl.api; }

    void niveau(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); if (i == null) { api.menu(p, "creation"); return; } Page m = api.page(p, NIVEAU); var x = pl.compte(i);
        for (var e : x.blocs.entrySet()) {
            Material t = Material.matchMaterial(e.getKey()); if (t == null) continue; int q = e.getValue();
            m.suite(m.montrer(new ItemStack(t.isItem() ? t : Material.PAPER, Math.clamp(q, 1, t.isItem() ? t.getMaxStackSize() : 1)), "Posés : " + nombre(q), "Un bloc vaut " + pl.vaut(t) + (pl.vaut(t) > 1 ? " points" : " point"), "Total : " + OR + nombre(pl.total(t, q)) + (pl.total(t, q) > 1 ? " points" : " point"), q > pl.maximum ? NON + "Au-delà de " + nombre(pl.maximum) + ", ils ne comptent plus." : null), null);
        }
        if (x.blocs.isEmpty()) m.icone(4, 1, "plus", Material.LIME_DYE, null, "Pas encore calculé", "Clique sur le bouton vert.");
        m.bouton(0, 4, 9, 1, Material.EXPERIENCE_BOTTLE, c -> pl.demander(p), "Calculer le niveau", "Niveau actuel : " + i.niveau(), "Points : " + nombre(x.points), "Niveau " + (i.niveau() + 1) + " à " + nombre(pl.pointsPour(i.niveau() + 1)) + " points", GRIS + "Les blocs rares et travaillés rapportent plus.", CLIC + "recompter les blocs");
        m.bas(() -> api.menu(p, "gestion")).ouvrir();
    }

    void classement(Player p) {
        Page m = api.page(p, CLASSEMENT); var l = pl.classement(); IleInfo moi = api.ile(p.getUniqueId()); int[][] podium = {{4, 0}, {2, 1}, {6, 1}};
        for (int k = 0; k < Math.min(21, l.size()); k++) {
            IleInfo i = l.get(k); boolean membre = i.estMembre(p.getUniqueId()); int c = k < 3 ? podium[k][0] : (k - 3) % 9, r = k < 3 ? podium[k][1] : 3 + (k - 3) / 9;
            m.poser(c, r, m.habiller(m.tete(i.chef()), "N° " + (k + 1) + " : île de " + brut(i.nomChef()), "Niveau " + i.niveau(), nombre(pl.compte(i).points) + " points", membre ? OUI + "C'est ton île" : i.ouverte() ? CLIC + "visiter" : GRIS + "Île fermée aux visiteurs"), membre || !i.ouverte() ? null : x -> { p.closeInventory(); api.visiter(p, i); });
        }
        if (l.isEmpty()) m.icone(4, 0, "cross", Material.GRAY_DYE, null, "Personne pour l'instant", "Calcule le niveau de ton île", "pour entrer au classement !");
        int r = moi == null ? -1 : l.indexOf(moi);
        m.bouton(2, 5, 5, 1, Material.GRASS_BLOCK, x -> niveau(p), "Ma place", moi == null ? "Tu n'as pas encore d'île." : r < 0 ? "Pas encore classée." : "N° " + (r + 1) + " sur " + l.size() + ", niveau " + moi.niveau(), CLIC + (moi == null ? "en créer une" : "voir le niveau"));
        m.bas(() -> api.menu(p, "principal")).ouvrir();
    }
}
