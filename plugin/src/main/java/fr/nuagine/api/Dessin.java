package fr.nuagine.api;

import java.util.Arrays;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.*;

/**
 * Ce qu'un plugin pose sur les cartes de son fond : nombres foncés, barres et mots. Visible avec le pack seulement : tout redire dans l'infobulle.
 * x = pixels d'interface ; la case (c, l) commence à x = 23 + 18 × c. l = rangée de cases, de 0 à 5. Images : outils/pack.py et outils/fonds.py.
 */
public final class Dessin {
    private static final Key CHIFFRES = Key.key("nuagine", "chiffres");
    private final TextComponent.Builder t = Component.text();

    /** Nombre ou pourcentage en bas de la rangée l, aligné à gauche sur x, ou à droite. */
    public Dessin nombre(int l, int x, boolean droite, int n, boolean pourcent) {
        rangee(l); String v = Math.max(0, n) + (pourcent ? "%" : ""); int w = v.length() * 6 + (pourcent ? 5 : 0); var s = new StringBuilder();
        for (char c : v.toCharArray()) s.append((char) (0xEB00 + l * 16 + (c == '%' ? 10 : c - '0'))).append('\uE002');
        return poser(CHIFFRES, s.toString(), droite ? x - w : x, w);
    }
    /** Barre pleine de 0 à 1, en haut de la rangée l, sur « largeur » pixels. */
    public Dessin barre(int l, int x, int largeur, double part) {
        rangee(l); int v = part <= 0 ? 0 : Math.clamp((int) Math.floor(part * largeur + 1e-9), 1, largeur); var s = new StringBuilder();
        for (int r = v, k; r > 0; r -= 1 << k) { k = Math.min(5, 31 - Integer.numberOfLeadingZeros(r)); s.append((char) (0xED00 + l * 8 + k)).append('\uE002'); }
        return poser(CHIFFRES, s.toString(), x, v);
    }
    /** Pâlit w × h cases à partir de la case (c, l) : bouton éteint. L'infobulle dit pourquoi. */
    public Dessin eteint(int c, int l, int w, int h) { for (int k = 0; k < h; k++) { rangee(l + k); poser(CHIFFRES, ((char) (0xEE00 + l + k) + "\uE002").repeat(w), 23 + 18 * c, 18 * w); } return this; }
    /** Mot n° i d'une liste dessinée par « mots » dans fonds.py. police = « espace:nom ». */
    public Dessin mot(String police, int i, int x, int largeur) { return poser(Key.key(police), (char) (0xE100 + i) + "", x, largeur + 1); }

    private static void rangee(int l) { if (l < 0 || l > 5) throw new IllegalArgumentException("rangée " + l); }
    /** Va à x, écrit, puis revient au bord gauche. */
    private Dessin poser(Key police, String s, int x, int largeur) {
        var a = new StringBuilder(); for (int k = 0; k < 8; k++) if ((x >> k & 1) == 1) a.append((char) (0xE010 + k));
        t.append(Component.text(a.toString()).font(CHIFFRES), Component.text(s).font(police), Component.text("\uE002".repeat(x + largeur)).font(CHIFFRES)); return this;
    }
    public Component texte() { return t.build(); }
}
