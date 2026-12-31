package fr.nuagine.nuage;

import fr.nuagine.api.*;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Un menu de 6 lignes : c = colonne (0 à 8), l = ligne (0 à 5). Illustré si le joueur a le pack, sinon icônes simples. */
final class Vue {
    static final String ESPACE = "nuagine_nuage:";
    private final Api api; private final Player p; private final Page g;
    /** gouttes < 0 : pas de nombre en bas. */
    Vue(Api api, Player p, String fond, String titre, int gouttes) {
        this.api = api; this.p = p; var f = new Fond(ESPACE + fond, titre, false); g = gouttes < 0 ? api.page(p, f) : api.page(p, f, new Nombre(0, 181, gouttes, false));
    }
    /** Vrai si les boutons sont dessinés dans le fond. */
    boolean illustre() { return g.illustre(); }
    /** Zone cliquable de w×1 cases, dessinée dans le fond ; sinon une seule icône, au milieu. */
    Vue bouton(int c, int l, int w, Material icone, Consumer<ClickType> a, String nom, String... lignes) { g.bouton(c, l, w, 1, icone, a, nom, lignes); return this; }
    /** Vrai objet dans une case. */
    Vue objet(int c, int l, ItemStack o, Consumer<ClickType> a, String nom, String... lignes) { g.poser(c, l, g.habiller(o, nom, lignes), a); return this; }
    Vue barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes) { g.barre(c, l, n, part, a, nom, lignes); return this; }
    /** Retour et Fermer. Sans retour : le menu principal. */
    void ouvrir(Runnable retour) { g.bas(retour != null ? retour : () -> api.menu(p, "principal")); g.ouvrir(); }
}
