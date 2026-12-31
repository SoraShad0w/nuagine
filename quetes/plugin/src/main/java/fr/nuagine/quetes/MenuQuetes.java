package fr.nuagine.quetes;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import fr.nuagine.quetes.NuagineQuetes.Quete;
import java.util.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Les trois quêtes du jour en haut, l'aventure en dessous. */
final class MenuQuetes {
    private static final Fond FOND = new Fond("nuagine_quetes:quetes", "Quêtes", false);
    private static final int PAR_PAGE = 18;
    /** Noms courts dessinés dans fonds.py, même ordre. Le premier, « Du jour », sert aux types qui n'en ont pas. */
    private static final List<String> MOTS = List.of("", "MINER", "BOIS", "RECOLTE", "CHASSE", "VENTE", "MINERAI", "PECHE", "NAISSANCE", "CUISSON");
    private final NuagineQuetes pl; MenuQuetes(NuagineQuetes pl) { this.pl = pl; }

    void ouvrir(Player p) {
        pl.avancer(p); UUID u = p.getUniqueId(); var l = pl.duJour(u); var f = pl.fiche(u); int k = 0; var d = new Dessin();
        for (Quete q : l) {
            int g = 23 + 54 * k++; double part = f.faites.contains(q.cle()) ? 1 : Math.min(1, (double) f.avance.getOrDefault(q.cle(), 0) / q.but());
            d.mot("nuagine_quetes:mots", Math.max(0, MOTS.indexOf(q.type())), g + 20, 34).nombre(0, g + 20, false, (int) (part * 100), true).barre(1, g + 6, 42, part);
        }
        k = 0;
        var a = pl.aventure; boolean tout = f.etape >= a.size(); Quete e = tout ? null : a.get(f.etape); int v = pl.avance(u);
        d.barre(2, 96, 82, tout ? 1 : (double) v / e.but()); Page m = pl.api.page(p, FOND, d);
        for (Quete q : l) {
            boolean fini = f.faites.contains(q.cle()); int n = f.avance.getOrDefault(q.cle(), 0), c = 3 * k++;
            String[] i = {fini ? OUI + "Terminée !" : "Avancée : " + nombre(n) + " / " + nombre(q.but()), "Récompense : " + OR + petales(q.gain()), "Les " + l.size() + " finies : " + OR + "+" + petales(pl.bonus) + GRIS + " (" + pl.faites(u) + "/" + l.size() + ")", GRIS + "Nouvelles quêtes chaque jour."};
            if (m.illustre()) m.bouton(c, 0, 3, 2, q.icone(), null, q.texte(), i); if (fini) m.icone(c, 0, "oui", Material.LIME_DYE, null, q.texte(), i); else m.image(c, 0, q.icone(), 1, null, q.texte(), i);
            if (!m.illustre()) m.barre(c, 1, 3, fini ? 1 : (double) n / q.but(), null, q.texte(), i);
        }
        String[] t = tout ? new String[]{OUI + "Toute l'aventure est terminée !"} : new String[]{"Avancée : " + nombre(v) + " / " + nombre(e.but()), "Récompense : " + OR + petales(e.gain()), GRIS + "Étape " + (f.etape + 1) + " sur " + a.size()}; String nom = tout ? "Aventure" : e.texte();
        if (m.illustre()) m.bouton(0, 2, 9, 1, Material.MAP, null, nom, t); else m.barre(4, 2, 5, tout ? 1 : (double) v / e.but(), null, nom, t);
        int debut = Math.min(f.etape, Math.max(0, a.size() - 1)) / PAR_PAGE * PAR_PAGE;
        for (k = debut; k < Math.min(a.size(), debut + PAR_PAGE); k++) {
            Quete q = a.get(k); int c = (k - debut) % 9, r = 3 + (k - debut) / 9;
            if (k < f.etape) m.icone(c, r, "oui", Material.LIME_DYE, null, q.texte(), OUI + "Terminée !"); else if (k == f.etape) m.image(c, r, q.icone(), 1, null, q.texte(), t); else m.image(c, r, Material.GRAY_DYE, 1, null, "Étape " + (k + 1), q.texte(), "Récompense : " + OR + petales(q.gain()), GRIS + "Termine d'abord l'étape " + (f.etape + 1) + ".");
        }
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
}
