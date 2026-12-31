package fr.nuagine;

import fr.nuagine.api.*;
import java.util.*;
import java.util.function.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Menus de la boutique et du marché. */
final class MenusEco {
    private static final String OR = "<#ffd9a8>", CLIC = Menus.CLIC, NON = "<#ff8a80>", OUI = "<#8fdc7a>";
    private static String f(long n) { return OR + Economie.f(n); }

    /** Une page de la liste, avec les flèches en bas. Renvoie les éléments à afficher. */
    private static <T> List<T> page(Menu m, List<T> l, int page, int n, IntConsumer aller) {
        int max = Math.max(0, (l.size() - 1) / n), g = Math.clamp(page, 0, max);
        if (g > 0) m.icone(3, 5, "prec", Material.ARROW, c -> aller.accept(g - 1), "Page précédente"); if (g < max) m.icone(5, 5, "suiv", Material.ARROW, c -> aller.accept(g + 1), "Page suivante");
        return l.subList(g * n, Math.min(l.size(), g * n + n));
    }

    // ---------- boutique ----------
    /** Rayons qui ont leur titre dessiné dans outils/pack.py. */
    private static final Set<String> RAYONS = Set.of("blocs", "nature", "cultures", "minerais", "creatures", "deco");
    static void boutique(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "boutique"); int k = 0;
        for (var r : pl.eco.rayons) { if (k == 6) break; m.bouton(k % 3 * 3, k / 3 * 2, 3, 2, r.icone(), c -> rayon(pl, p, r.cle(), 0), Menus.esc(r.nom()), Menus.esc(r.detail()), CLIC + "ouvrir"); k++; }
        m.bouton(0, 4, 9, 1, Material.HOPPER, c -> vente(pl, p), "Vendre mes objets", "Choisis ce que tu vends,", "ou vends tout d'un coup.", CLIC + "ouvrir");
        Menus.bas(m, p, () -> Menus.principal(pl, p)).ouvrir();
    }
    static void rayon(Nuagine pl, Player p, String cle, int page) {
        var r = pl.eco.rayons.stream().filter(x -> x.cle().equals(cle)).findFirst().orElse(null); if (r == null) { boutique(pl, p); return; }
        Menu m = new Menu(pl, p, new Fond("nuagine:" + (RAYONS.contains(cle) ? "rayon_" + cle : "rayon"), r.nom(), true));
        for (var a : page(m, r.articles(), page, 45, n -> rayon(pl, p, cle, n)))
            Menus.suite(m, m.montrer(new ItemStack(a.type()), a.achat() > 0 ? "Achat : " + f(a.achat()) : "<#e8cdd6>Ne s'achète pas", a.vente() > 0 ? "Vente : " + f(a.vente()) : "<#e8cdd6>Ne se vend pas", CLIC + "choisir"), c -> quantite(pl, p, a.type(), () -> rayon(pl, p, cle, page)));
        Menus.bas(m, p, () -> boutique(pl, p)).ouvrir();
    }
    static void quantite(Nuagine pl, Player p, Material t, Runnable retour) {
        var a = pl.eco.articles.get(t); if (a == null) { boutique(pl, p); return; } int j = Economie.simples(p).getOrDefault(t, 0);
        var d = new Dessin(); if (a.achat() == 0) d.eteint(3, 0, 6, 2); if (a.vente() == 0 || j == 0) d.eteint(3, 3, 6, 1); if (a.vente() == 0) d.eteint(3, 2, 6, 1);
        Menu m = new Menu(pl, p, "quantite", d, new Nombre(1, 177, a.achat()), new Nombre(2, 177, a.vente())); m.poser(1, 1, m.montrer(new ItemStack(t), "Tu en as " + j + "."), null);
        int[] n = {1, 16, 64};
        for (int k = 0; k < 3; k++) {
            int q = n[k], v = k == 2 ? j : q; long s = Math.min(j, v) * a.vente();
            m.bouton(3 + k * 2, 1, 2, 1, Material.LIME_DYE, a.achat() == 0 ? null : c -> pl.eco.acheter(p, t, q, () -> { if (p.getOpenInventory().getTopInventory().getHolder(false) == m) quantite(pl, p, t, retour); }), "Acheter " + q, a.achat() == 0 ? NON + "Ne s'achète pas." : "Prix : " + f(a.achat() * q));
            m.bouton(3 + k * 2, 3, 2, 1, Material.ORANGE_DYE, a.vente() == 0 ? null : c -> { pl.eco.vendre(p, t, k(q)); quantite(pl, p, t, retour); }, k == 2 ? "Tout vendre" : "Vendre " + q, lignes(a.vente() == 0 ? List.of() : pl.limite.details(p.getUniqueId()), a.vente() == 0 ? NON + "Ne se vend pas." : j == 0 ? NON + "Tu n'en as pas." : "Tu gagnes : " + f(pl.limite.paye(p.getUniqueId(), s))));
        }
        Menus.bas(m, p, retour).ouvrir();
    }
    /** Le bouton « Tout » vend tout ce que le joueur porte. */
    private static int k(int q) { return q == 64 ? Integer.MAX_VALUE : q; }

    static void vente(Nuagine pl, Player p) {
        boolean rien = Economie.simples(p).keySet().stream().map(pl.eco.articles::get).noneMatch(a -> a != null && a.vente() > 0);
        Menu m = new Menu(pl, p, "vente", rien ? new Dessin().eteint(0, 4, 9, 1) : null); long total = 0; int n = 0;
        for (var e : Economie.simples(p).entrySet()) {
            var a = pl.eco.articles.get(e.getKey()); if (a == null || a.vente() == 0) continue; int q = e.getValue(); total += q * a.vente(); n++; Material t = a.type();
            Menus.suite(m, m.montrer(new ItemStack(t, Math.min(q, t.getMaxStackSize())), "Quantité : " + q, "Tu gagnes : " + f(pl.limite.paye(p.getUniqueId(), q * a.vente())), CLIC + "vendre tout ce lot"), c -> { pl.eco.vendre(p, t, Integer.MAX_VALUE); vente(pl, p); });
        }
        if (n == 0) m.icone(4, 1, "nuage", Material.GRAY_DYE, null, "Rien à vendre", "La boutique ne reprend pas", "ce que tu portes.");
        m.bouton(0, 4, 9, 1, Material.HOPPER, n == 0 ? null : c -> { pl.eco.vendre(p, null, Integer.MAX_VALUE); vente(pl, p); }, "Tout vendre", lignes(pl.limite.details(p.getUniqueId()), n == 0 ? "Rien à vendre pour l'instant." : "Tu gagnes : " + f(pl.limite.paye(p.getUniqueId(), total)), n == 0 ? null : "Vend tous les objets montrés au-dessus."));
        Menus.bas(m, p, () -> boutique(pl, p)).ouvrir();
    }

    // ---------- marché ----------
    private static String reste(Marche.Offre o) { long s = Math.max(0, o.fin - System.currentTimeMillis()) / 60_000; return s >= 60 ? s / 60 + " h" : s + " min"; }

    static void marche(Nuagine pl, Player p, int page) {
        Menu m = new Menu(pl, p, "marche"); UUID u = p.getUniqueId(); var l = pl.marche.triees(u); var tri = pl.marche.tri.getOrDefault(u, Marche.Tri.RECENTS);
        for (var o : page(m, l, page, 36, n -> marche(pl, p, n))) {
            boolean moi = o.vendeur.equals(u), assez = pl.eco.solde(u) >= o.prix; int id = o.id;
            Menus.suite(m, m.montrer(o.it, "Prix : " + (assez || moi ? OUI : NON) + Economie.f(o.prix), "Vendu par " + Menus.esc(o.nom), "Encore " + reste(o), moi ? "<#e8cdd6>C'est ta vente." : CLIC + "acheter"),
                moi ? c -> mesVentes(pl, p) : c -> Menus.confirmer(pl, p, "Acheter pour " + f(o.prix), "Vendu par " + Menus.esc(o.nom), () -> { pl.marche.acheter(p, id); marche(pl, p, page); }));
        }
        if (l.isEmpty()) m.icone(4, 1, "nuage", Material.GRAY_DYE, null, "Rien en vente", "Sois le premier à vendre !");
        m.bouton(0, 4, 3, 1, Material.LIME_DYE, c -> mise(pl, p, null), "Vendre", "Propose un objet aux autres joueurs.", CLIC + "choisir un objet");
        m.bouton(3, 4, 3, 1, Material.CHEST, c -> mesVentes(pl, p), "Mes ventes", Textes.compte(pl.marche.de(u).size(), "objet") + " sur " + pl.cfg("marche.ventes-max"), CLIC + "ouvrir");
        m.bouton(6, 4, 3, 1, Material.COMPARATOR, c -> { pl.marche.tri.put(u, Marche.Tri.values()[(tri.ordinal() + 1) % 3]); marche(pl, p, 0); }, "Trier", "D'abord " + tri.nom + ".", CLIC + "changer");
        Menus.bas(m, p, () -> Menus.principal(pl, p)).ouvrir();
    }
    static void mesVentes(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "mesventes"); var l = pl.marche.de(p.getUniqueId());
        for (var o : l) { int id = o.id; if (m.getInventory().firstEmpty() > 35) break; Menus.suite(m, m.montrer(o.it, "Prix : " + f(o.prix), o.attente != null ? "<#e8cdd6>En vente dans quelques secondes" : o.finie() ? NON + "À récupérer" : "Encore " + reste(o), CLIC + "reprendre"), c -> { pl.marche.reprendre(p, id); mesVentes(pl, p); }); }
        if (l.isEmpty()) m.icone(4, 1, "nuage", Material.GRAY_DYE, null, "Aucune vente", "Tu n'as rien au marché.");
        m.bouton(0, 4, 9, 1, Material.LIME_DYE, c -> mise(pl, p, null), "Vendre un objet", "Tu reçois le prix moins " + pl.cfg("marche.taxe") + " %.", CLIC + "choisir un objet");
        Menus.bas(m, p, () -> marche(pl, p, 0)).ouvrir();
    }
    static void mise(Nuagine pl, Player p, Marche.Mise o) {
        Menu m = new Menu(pl, p, "mise", o != null ? null : new Dessin().eteint(3, 0, 6, 4).eteint(0, 4, 9, 1), new Nombre(1, 177, o == null ? 0 : o.prix()));
        m.choisir = k -> { ItemStack i = p.getInventory().getItem(k); if (i == null || i.isEmpty() || Marche.refuser(p, i)) return; var a = pl.eco.articles.get(i.getType()); mise(pl, p, new Marche.Mise(k, i.clone(), a == null || a.vente() == 0 ? 100 : a.vente() * 2 * i.getAmount())); };
        String vide = "Clique d'abord sur un objet", v2 = "de ton inventaire, en dessous.";
        if (o == null) m.icone(1, 1, "plus", Material.LIME_DYE, null, "Choisis un objet", vide, v2); else m.poser(1, 1, m.montrer(o.it(), "Prix du lot : " + f(o.prix())), null);
        int[] n = {1, 10, 100};
        for (int k = 0; k < 3; k++) for (int s = 1; s >= -1; s -= 2) {
            int d = n[k] * s; m.bouton(3 + k * 2, s > 0 ? 1 : 2, 2, 1, s > 0 ? Material.LIME_DYE : Material.ORANGE_DYE, o == null ? null : c -> mise(pl, p, new Marche.Mise(o.place(), o.it(), Math.clamp(o.prix() + d * (c.isShiftClick() ? 10L : 1L), 1, Economie.MAX))), (s > 0 ? "+" : "-") + n[k], o == null ? vide : "Prix du lot : " + f(o.prix()), o == null ? v2 : "Maj + clic : dix fois plus");
        }
        m.bouton(3, 3, 6, 1, Material.WRITABLE_BOOK, o == null ? null : c -> pl.marche.demander(p, o), "Écrire le prix", o == null ? vide : "Tape le prix exact dans le chat.", o == null ? v2 : null);
        m.bouton(0, 4, 9, 1, Material.EMERALD, o == null ? null : c -> { if (pl.marche.vendre(p, o)) mesVentes(pl, p); else mise(pl, p, null); }, "Mettre en vente", o == null ? vide : "Prix du lot : " + f(o.prix()), o == null ? v2 : "Tu recevras : " + f(o.prix() - o.prix() * pl.cfg("marche.taxe") / 100));
        Menus.bas(m, p, () -> marche(pl, p, 0)).ouvrir();
    }
    /** Les lignes d'un bouton, suivies d'une explication plus ou moins longue. */
    private static String[] lignes(List<String> fin, String... debut) { var l = new ArrayList<String>(Arrays.asList(debut)); l.addAll(fin); return l.toArray(String[]::new); }
}
