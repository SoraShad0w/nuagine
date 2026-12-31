package fr.nuagine.nuage;

import fr.nuagine.api.*;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Ce qui passe par l'API de Nuagine. Seule classe à la nommer : avec un Nuagine plus ancien (0.4.0), le nuage marche sans elle. */
final class Lien {
    private static final String ESPACE = "nuagine_nuage:";
    private final Api api;
    private Lien(NuagineNuage pl) {
        api = Api.get();
        api.brancher(pl, "nuage", new Bouton("Grand Nuage", Material.PINK_WOOL, p -> List.of(pl.avancement(), "<#ffd9a8>Clic : ouvrir"), p -> Ecran.nuage(pl, p)));
    }
    /** Rien si cette version de Nuagine n'a pas d'API. */
    static Lien creer(NuagineNuage pl) {
        try { Class.forName("fr.nuagine.api.Api", false, Lien.class.getClassLoader()); } catch (ClassNotFoundException e) { return null; }
        return new Lien(pl);
    }
    void don(Player p, int points) { api.action(p, "DON", points); }
    void accueil(Player p) { api.menu(p, "principal"); }
    /** Menu du nuage ouvert par ce joueur ? */
    boolean ouvert(Player p) { Fond f = api.ouvert(p); return f != null && f.cle().startsWith(ESPACE); }

    /** gouttes < 0 : pas de nombre en bas. */
    Vue vue(Player p, String fond, String titre, int gouttes) {
        var f = new Fond(ESPACE + fond, titre, false); Page g = gouttes < 0 ? api.page(p, f) : api.page(p, f, new Nombre(0, 181, gouttes, false));
        return new Vue() {
            public boolean illustre() { return g.illustre(); }
            public Vue bouton(int c, int l, int w, Material icone, Consumer<ClickType> a, String nom, String... lignes) { g.bouton(c, l, w, 1, icone, a, nom, lignes); return this; }
            public Vue objet(int c, int l, ItemStack o, Consumer<ClickType> a, String nom, String... lignes) { g.poser(c, l, g.habiller(o, nom, lignes), a); return this; }
            public Vue barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes) { g.barre(c, l, n, part, a, nom, lignes); return this; }
            public void ouvrir(Runnable retour) { g.bas(retour != null ? retour : () -> accueil(p)); g.ouvrir(); }
        };
    }
}
