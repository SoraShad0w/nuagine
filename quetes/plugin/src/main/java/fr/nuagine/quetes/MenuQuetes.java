package fr.nuagine.quetes;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import fr.nuagine.quetes.NuagineQuetes.Quete;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Les trois quêtes du jour en haut, l'aventure en dessous. */
final class MenuQuetes {
    private static final Fond FOND = new Fond("nuagine_quetes:quetes", "Quêtes", false);
    private static final int PAR_PAGE = 18;
    private final NuagineQuetes pl; MenuQuetes(NuagineQuetes pl) { this.pl = pl; }

    void ouvrir(Player p) {
        pl.avancer(p); Page m = pl.api.page(p, FOND); UUID u = p.getUniqueId(); var l = pl.duJour(u); var f = pl.fiche(u); int k = 0;
        for (Quete q : l) {
            boolean fini = f.faites.contains(q.cle()); int v = f.avance.getOrDefault(q.cle(), 0), c = 3 * k++;
            String[] t = {fini ? OUI + "Terminée !" : "Avancée : " + nombre(v) + " / " + nombre(q.but()), "Récompense : " + OR + petales(q.gain()), "Les " + l.size() + " finies : " + OR + "+" + petales(pl.bonus) + GRIS + " (" + pl.faites(u) + "/" + l.size() + ")", GRIS + "Nouvelles quêtes chaque jour."};
            m.bouton(c, 0, 3, 1, q.icone(), null, q.texte(), t); if (fini) m.icone(c, 0, "oui", Material.LIME_DYE, null, q.texte(), t); else m.image(c, 0, q.icone(), 1, null, q.texte(), t);
            m.barre(c, 1, 3, fini ? 1 : (double) v / q.but(), null, q.texte(), t);
        }
        var a = pl.aventure; boolean tout = f.etape >= a.size(); Quete e = tout ? null : a.get(f.etape); int v = pl.avance(u);
        String[] t = tout ? new String[]{OUI + "Toute l'aventure est terminée !"} : new String[]{"Avancée : " + nombre(v) + " / " + nombre(e.but()), "Récompense : " + OR + petales(e.gain()), GRIS + "Étape " + (f.etape + 1) + " sur " + a.size()}; String nom = tout ? "Aventure" : e.texte();
        if (m.illustre()) m.bouton(0, 2, 4, 1, Material.MAP, null, nom, t); m.barre(4, 2, 5, tout ? 1 : (double) v / e.but(), null, nom, t);
        int debut = Math.min(f.etape, Math.max(0, a.size() - 1)) / PAR_PAGE * PAR_PAGE;
        for (k = debut; k < Math.min(a.size(), debut + PAR_PAGE); k++) {
            Quete q = a.get(k); int c = (k - debut) % 9, r = 3 + (k - debut) / 9;
            if (k < f.etape) m.icone(c, r, "oui", Material.LIME_DYE, null, q.texte(), OUI + "Terminée !"); else if (k == f.etape) m.image(c, r, q.icone(), 1, null, q.texte(), t); else m.image(c, r, Material.GRAY_DYE, 1, null, "Étape " + (k + 1), q.texte(), "Récompense : " + OR + petales(q.gain()), GRIS + "Termine d'abord l'étape " + (f.etape + 1) + ".");
        }
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
}
