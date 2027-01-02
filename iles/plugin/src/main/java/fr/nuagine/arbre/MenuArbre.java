package fr.nuagine.arbre;

import static fr.nuagine.api.Textes.*;

import fr.nuagine.api.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Écran de l'arbre, avec ses quatre branches, puis ses réglages. */
final class MenuArbre {
    private static final Fond ARBRE = new Fond("nuagine_arbre:arbre", "Arbre-cœur", true), ENVIES = new Fond("nuagine_arbre:envies", "Ses envies", true), GRANDIR = new Fond("nuagine_arbre:grandir", "Il est prêt !", false), GRAINE = new Fond("nuagine_arbre:graine", "Une graine magique", false), REGLAGES = new Fond("nuagine_arbre:reglages", "Régler l'arbre", false), PRENOMS = new Fond("nuagine_arbre:prenoms", "Son prénom", false);
    static final List<String> NOMS = List.of("Bouton", "Pépin", "Mochi", "Noisette", "Brindille", "Praline", "Pistil", "Câlin", "Plume", "Flocon", "Sakura", "Biscuit", "Mirabelle", "Caramel", "Pollen", "Clafoutis", "Rosée", "Cannelle", "Griotte", "Papaye");
    private final NuagineArbre pl; private final Api api;
    MenuArbre(NuagineArbre pl) { this.pl = pl; api = pl.api; }

    private static Dessin portrait(int age) { return new Dessin().mot("nuagine_arbre:portraits", age - 1, 61, 86); }

    void ouvrir(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); if (i == null) { api.menu(p, "creation"); return; } Arbre a = pl.arbre(i.id()); boolean chef = i.chef().equals(p.getUniqueId());
        int[] n = pl.voisins.niveaux(i.id(), a == null ? new int[Branche.values().length] : a.niveaux); if (a == null) { graine(p, chef, n); return; }
        Dessin d = portrait(a.age); for (Branche b : Branche.values()) { int x = 23 + 18 * b.c, v = n[b.ordinal()], max = max(b); d.nombre(b.l, x + 12, true, v, false).barre(b.l + 1, x + 6, 24, max == 0 ? 0 : (double) v / max); }
        Page m = api.page(p, ARBRE, d, new Nombre(4, 108, a.age, false));
        for (Branche b : Branche.values()) {
            int v = n[b.ordinal()]; boolean plein = max(b) > 0 && v >= max(b); var l = new ArrayList<String>(); l.add("<#e8cdd6>" + PORTE.get(b)); l.addAll(pl.voisins.details(p, b)); Consumer<ClickType> clic = !chef || plein ? null : c -> pl.voisins.proposer(p, b, () -> ouvrir(p)); String[] t = l.toArray(String[]::new);
            if (m.illustre()) m.bouton(b.c, b.l, 2, 2, b.icone, clic, "Branche " + b.nom, t); else m.image(b.c, b.l, b.icone, Math.max(1, v), clic, "Branche " + b.nom, t);
        }
        var l = new ArrayList<String>(); l.add("Âge " + a.age + " sur 7, " + pl.modeles.hauteur(a.age) + (a.age == 1 ? " bloc" : " blocs") + " de haut"); int total = Arrays.stream(n).sum(), manque = pl.manque(a.age, total);
        if (manque > 0) l.add("Âge " + (a.age + 1) + " : encore " + manque + (manque > 1 ? " améliorations." : " amélioration.")); if (a.age < 7) l.add((manque > 0 ? "ou envies comblées : " : "Envies comblées : ") + pl.offrandes.comblees(i.id(), a) + " sur 3"); else l.add(OUI + "Il a fini de grandir. Quelle beauté !");
        String cadeau = a.age < 7 ? NuagineArbre.CADEAUX[a.age] : null; if (cadeau != null) l.add("Prochain cadeau : <#ff9fc0>" + cadeau); l.add(GRIS + "Son esprit : " + a.prenom); String[] t = l.toArray(String[]::new);
        m.bouton(2, 0, 5, 4, Material.CHERRY_SAPLING, null, a.nom(), t).bouton(0, 4, 5, 1, Material.CLOCK, null, "Âge " + a.age, t).bouton(5, 4, 4, 1, Material.WHEAT, c -> envies(p), "Ses envies", a.age < 7 ? "Trois suffisent pour grandir." : "Il n'a plus faim. Il rayonne.", CLIC + "ouvrir").bouton(4, 5, 1, 1, Material.COMPARATOR, c -> reglages(p), "Réglages", "Le déplacer, changer sa taille,", "nommer l'esprit.", CLIC + "ouvrir");
        m.bas(() -> api.menu(p, "gestion")).ouvrir();
    }
    private static final Map<Branche, String> PORTE = Map.of(Branche.ZONE, "Elle porte des petits îlots.", Branche.EQUIPE, "Elle porte des lanternes.", Branche.MINERAIS, "Elle porte des cristaux.", Branche.CULTURES, "Elle porte des fruits dorés.");
    private int max(Branche b) { return pl.voisins.maximum(b); }

    private void envies(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); Arbre a = i == null ? null : pl.arbre(i.id()); if (a == null || a.age >= 7) { ouvrir(p); return; } int id = i.id(), faites = pl.offrandes.comblees(id, a); boolean pret = faites >= Offrandes.IL_EN_FAUT; var d = new Dessin();
        for (Envie e : Envie.values()) if (e != Envie.PETALES) d.barre(e.l + 1, 23 + 18 * e.c + 6, 42, pl.offrandes.part(id, a, e)); Page m = pret ? api.page(p, GRANDIR, d) : api.page(p, ENVIES, d, new Nombre(4, 108, faites, false));
        for (Envie e : Envie.values()) {
            if (pret && e == Envie.PETALES) continue; boolean ok = pl.offrandes.comblee(id, a, e); var l = new ArrayList<String>(); pl.offrandes.panier(a, e).forEach((k, n) -> { int x = Math.min(n, pl.offrandes.donne(id, a, k)); l.add((x >= n ? OUI : "") + nombre(x) + " sur " + nombre(n) + " " + Offrandes.nom(k)); });
            if (ok) l.add(OUI + "Merci ! Il s'est régalé."); else if (!pret) { l.add(GRIS + "En plusieurs fois, à plusieurs."); l.add(CLIC + (e == Envie.PETALES ? "offrir des pétales" : "offrir ce que tu as sur toi")); }
            Consumer<ClickType> clic = ok || pret ? null : c -> pl.offrandes.offrir(p, e, () -> envies(p)); String[] t = l.toArray(String[]::new); int w = e == Envie.PETALES ? 4 : 3, h = e == Envie.PETALES ? 1 : 2; if (m.illustre()) m.bouton(e.c, e.l, w, h, e.icone, clic, e.nom, t); else m.image(e.c + 1, e.l, e.icone, 1, clic, e.nom, t);
        }
        if (pret) m.bouton(0, 4, 9, 1, Material.CHERRY_SAPLING, c -> { p.closeInventory(); pl.nourri(p); }, "Faire grandir l'arbre", "Trois envies sont comblées !", "Attends ton équipe si tu veux :", "c'est un beau moment.", CLIC + "le faire grandir");
        else m.bouton(0, 4, 5, 1, Material.CLOCK, null, "Envies comblées : " + faites + " sur 3", "Trois au choix, parmi sept.", "Sans date limite.", a.equipe > 1 && a.age >= 5 ? GRIS + "Pour " + a.equipe + " joueurs actifs." : null);
        m.bas(() -> ouvrir(p)).ouvrir();
    }

    private void graine(Player p, boolean chef, int[] n) {
        int age = pl.ageDes(n); Page m = api.page(p, GRAINE, portrait(chef ? age : 1)); var l = new ArrayList<>(List.of("Une graine du grand cerisier.", "Le vent l'a portée jusqu'ici.", "Un cerisier magique, et le petit", "esprit qui vit dedans.", "Il ne casse aucun bloc, et tu", "pourras le déplacer gratuitement."));
        if (age > 1) l.add(OUI + "Tes améliorations comptent : il aura déjà l'âge " + age + "."); l.add(chef ? CLIC + "choisir sa place" : GRIS + "Seul le chef peut la planter."); String[] t = l.toArray(String[]::new); Consumer<ClickType> c = chef ? x -> pl.placement.commencer(p) : null;
        m.bouton(2, 0, 5, 4, Material.CHERRY_SAPLING, c, "Planter la graine", t); if (m.illustre()) m.bouton(2, 4, 5, 1, Material.CHERRY_SAPLING, c, "Planter la graine", t); m.bas(() -> api.menu(p, "gestion")).ouvrir();
    }

    private void reglages(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); Arbre a = i == null ? null : pl.arbre(i.id()); if (a == null) { ouvrir(p); return; } boolean chef = i.chef().equals(p.getUniqueId()); Page m = api.page(p, REGLAGES); String non = GRIS + "Seul le chef peut le faire."; long reste = pl.attente(i.id());
        rang(m, 0, "suiv", Material.COMPASS, chef ? c -> pl.placement.commencer(p) : null, "Déplacer l'arbre", "Gratuit. Rien n'est cassé.", reste > 0 ? NON + "Dans " + (reste + 59_999) / 60_000 + " min" : null, chef ? CLIC + "choisir sa place" : non);
        String t = a.taille == 0 || a.taille >= a.age ? "la vraie" : "celle de l'âge " + a.taille;
        rang(m, 1, "suiv", Material.SPYGLASS, chef ? c -> { pl.tailler(p, c.isRightClick()); reglages(p); } : null, "Taille affichée : " + t, "Trop grand pour ta maison ?", "Il garde son vrai âge et ses cadeaux.", chef ? CLIC + "plus petite" : non, chef ? OR + "Clic droit : plus grande" : null);
        rang(m, 2, "suiv", Material.NAME_TAG, chef ? c -> prenoms(p) : null, "Prénom de l'esprit : " + a.prenom, chef ? CLIC + "choisir" : non); boolean o = NuagineArbre.bulles(p);
        rang(m, 3, o ? "on" : "off", o ? Material.LIME_DYE : Material.GRAY_DYE, c -> { NuagineArbre.bulles(p, !o); reglages(p); }, "Bulles de l'esprit", "Pour toi seulement,", "sur toutes les îles.", o ? OUI + "Activées" : NON + "Coupées", CLIC + "changer"); m.bas(() -> ouvrir(p)).ouvrir();
    }
    private static void rang(Page m, int l, String icone, Material secours, Consumer<ClickType> a, String nom, String... t) { if (m.illustre()) m.bouton(0, l, 8, 1, secours, a, nom, t); m.icone(8, l, icone, secours, a, nom, t); }

    private void prenoms(Player p) {
        IleInfo i = api.ile(p.getUniqueId()); Arbre a = i == null ? null : pl.arbre(i.id()); if (a == null) { ouvrir(p); return; } Page m = api.page(p, PRENOMS);
        for (int k = 0; k < NOMS.size(); k++) { String s = NOMS.get(k); boolean o = s.equals(a.prenom); m.poser(k % 7 + 1, k / 7, m.habiller(new ItemStack(o ? Material.PINK_DYE : Material.NAME_TAG), s, o ? OUI + "C'est son prénom" : CLIC + "choisir"), c -> { pl.nommer(p, s); reglages(p); }); }
        m.bas(() -> reglages(p)).ouvrir();
    }
}
