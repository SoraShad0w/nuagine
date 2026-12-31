package fr.nuagine;

import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import fr.nuagine.Progression.*;

/** Menus des métiers, des quêtes, du classement, des améliorations et du niveau. */
final class MenusProg {
    private static final String OR = "<#ffd9a8>", CLIC = Menus.CLIC, OUI = "<#8fdc7a>", NON = "<#ff8a80>", GRIS = "<#e8cdd6>";
    private static String n(long v) { return String.format(Locale.ROOT, "%,d", v).replace(',', ' '); }

    static void metiers(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "metiers"); UUID u = p.getUniqueId();
        for (Metier x : Metier.values()) {
            int k = x.ordinal(), c = k % 3 * 3, l = k / 3 * 2; long xp = pl.prog.xpDe(u, x), r = Progression.reste(xp); int v = Progression.niveau(xp); boolean max = v >= Progression.MAX;
            String[] t = {x.detail, "Niveau " + v + " sur " + Progression.MAX, max ? OUI + "Niveau maximum !" : "Points : " + n(r) + " / " + n(Progression.cout(v)), "Butin doublé : " + Progression.pct(Progression.chance(v)), max ? null : "Prochain niveau : " + OR + "+" + Economie.f((v + 1) * 25L)};
            m.bouton(c, l, 3, 1, x.icone, null, x.nom, t); m.image(c, l, x.icone, v, null, x.nom, t); m.barre(c, l + 1, 3, max ? 1 : (double) r / Progression.cout(v), null, x.nom, t);
        }
        m.bouton(0, 4, 9, 1, Material.BOOK, null, "Comment ça marche ?", "Joue normalement : chaque action", "fait progresser son métier.", "Chaque niveau rapporte des pétales et", "augmente tes chances de butin doublé.", GRIS + "Un bloc que tu as posé ne compte pas.");
        Menus.bas(m, p, () -> Menus.principal(pl, p)).ouvrir();
    }

    static void quetes(Nuagine pl, Player p) {
        pl.prog.avancer(p); Menu m = new Menu(pl, p, "quetes"); UUID u = p.getUniqueId(); var l = pl.prog.duJour(u); var f = pl.prog.fiche(u); int faits = f.fait[0] + f.fait[1] + f.fait[2];
        for (int k = 0; k < 3; k++) {
            Quete q = l.get(k); boolean fini = f.fait[k] != 0; String[] t = {fini ? OUI + "Terminée !" : "Avancée : " + n(f.quetes[k]) + " / " + n(q.but()), "Récompense : " + OR + Economie.f(q.gain()), "Les 3 finies : " + OR + "+" + Economie.f(Progression.BONUS) + GRIS + " (" + faits + "/3)", GRIS + "Nouvelles quêtes chaque jour."};
            m.bouton(k * 3, 0, 3, 1, q.icone(), null, q.texte(), t); if (fini) m.icone(k * 3, 0, "oui", Material.LIME_DYE, null, q.texte(), t); else m.image(k * 3, 0, q.icone(), 1, null, q.texte(), t); m.barre(k * 3, 1, 3, (double) f.quetes[k] / q.but(), null, q.texte(), t);
        }
        var a = Progression.AVENTURE; boolean tout = f.etape >= a.size(); int v = pl.prog.avance(u); Quete e = tout ? null : a.get(f.etape);
        String[] t = tout ? new String[]{OUI + "Toute l'aventure est terminée !"} : new String[]{"Avancée : " + n(v) + " / " + n(e.but()), "Récompense : " + OR + Economie.f(e.gain()), GRIS + "Étape " + (f.etape + 1) + " sur " + a.size()}; String nom = tout ? "Aventure" : e.texte();
        if (m.pack) m.bouton(0, 2, 4, 1, Material.MAP, null, nom, t); m.barre(4, 2, 5, tout ? 1 : (double) v / e.but(), null, nom, t);
        for (int k = 0; k < a.size(); k++) {
            Quete q = a.get(k); int c = k % 9, r = 3 + k / 9; String g = "Récompense : " + OR + Economie.f(q.gain());
            if (k < f.etape) m.icone(c, r, "oui", Material.LIME_DYE, null, q.texte(), OUI + "Terminée !"); else if (k == f.etape) m.image(c, r, q.icone(), 1, null, q.texte(), t); else m.image(c, r, Material.GRAY_DYE, 1, null, "Étape " + (k + 1), q.texte(), g, GRIS + "Termine d'abord l'étape " + (f.etape + 1) + ".");
        }
        Menus.bas(m, p, () -> Menus.principal(pl, p)).ouvrir();
    }

    static void classement(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "classement"); var l = pl.niveaux.classement(); Ile moi = pl.iles.de(p); int[][] po = {{4, 0}, {2, 1}, {6, 1}};
        for (int k = 0; k < Math.min(21, l.size()); k++) {
            Ile i = l.get(k); boolean membre = i.estMembre(p.getUniqueId()); int c = k < 3 ? po[k][0] : (k - 3) % 9, r = k < 3 ? po[k][1] : 3 + (k - 3) / 9;
            m.poser(c, r, m.habiller(Menus.tete(i.chef), null, "N° " + (k + 1) + " : île de " + Menus.esc(i.nomChef), "Niveau " + i.niveau, n(i.points) + " points", membre ? OUI + "C'est ton île" : i.ouverte ? CLIC + "visiter" : GRIS + "Île fermée aux visiteurs"), membre || !i.ouverte ? null : x -> { p.closeInventory(); Menus.visiter(pl, p, i); });
        }
        if (l.isEmpty()) m.icone(4, 0, "cross", Material.GRAY_DYE, null, "Personne pour l'instant", "Calcule le niveau de ton île", "pour entrer au classement !");
        int r = moi == null ? -1 : l.indexOf(moi);
        m.bouton(2, 5, 5, 1, Material.GRASS_BLOCK, x -> niveau(pl, p), "Ma place", moi == null ? "Tu n'as pas encore d'île." : r < 0 ? "Pas encore classée." : "N° " + (r + 1) + " sur " + l.size() + ", niveau " + moi.niveau, CLIC + (moi == null ? "en créer une" : "voir le niveau"));
        Menus.bas(m, p, () -> Menus.principal(pl, p)).ouvrir();
    }

    static void niveau(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) { Menus.creation(pl, p); return; } Menu m = new Menu(pl, p, "niveau"); m.fond = "niveau";
        for (var e : i.blocs.entrySet()) {
            Material t = Material.matchMaterial(e.getKey()); if (t == null) continue; int q = e.getValue(), v = pl.niveaux.vaut(t), c = Math.min(q, pl.prog.maximum); ItemStack o = new ItemStack(t.isItem() ? t : Material.PAPER, Math.clamp(q, 1, t.isItem() ? t.getMaxStackSize() : 1));
            Menus.suite(m, m.montrer(o, "Posés : " + n(q), "Un bloc vaut " + v + " point(s)", "Total : " + OR + n((long) v * c) + " points", q > c ? NON + "Au-delà de " + n(c) + ", ils ne comptent plus." : null), null);
        }
        if (i.blocs.isEmpty()) m.icone(4, 1, "plus", Material.LIME_DYE, null, "Pas encore calculé", "Clique sur le bouton vert.");
        long a = pl.prog.pointsPour(i.niveau + 1);
        m.bouton(0, 4, 9, 1, Material.EXPERIENCE_BOTTLE, c -> pl.niveaux.demander(p), "Calculer le niveau", "Niveau actuel : " + i.niveau, "Points : " + n(i.points), "Niveau " + (i.niveau + 1) + " à " + n(a) + " points", GRIS + "Les blocs rares et travaillés rapportent plus.", CLIC + "recompter les blocs");
        Menus.bas(m, p, () -> Menus.gestion(pl, p)).ouvrir();
    }

    static void ameliorations(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) { Menus.creation(pl, p); return; } Menu m = new Menu(pl, p, "ameliorations", new Menu.Nombre(4, 177, i.niveau, false));
        String[] cle = {"zone", "equipe", "generateur", "cultures"}, nom = {"Zone de l'île", "Taille de l'équipe", "Générateur de minerais", "Cultures rapides"}; Material[] ic = {Material.GRASS_BLOCK, Material.PLAYER_HEAD, Material.DIAMOND_ORE, Material.WHEAT};
        for (int k = 0; k < 4; k++) {
            String s = cle[k]; var l = pl.prog.paliers.get(s); int v = Math.min(i.amelioration(s), l.size()); boolean max = v >= l.size(); Palier x = max ? null : l.get(v); var t = new ArrayList<String>(); t.add("Niveau " + v + " sur " + l.size());
            switch (s) {
                case "zone" -> { t.add("Actuellement : " + i.taille + " × " + i.taille + " blocs"); if (!max) t.add("Ensuite : " + x.valeur() + " × " + x.valeur()); }
                case "equipe" -> { t.add("Actuellement : " + pl.prog.membresMax(i) + " membres"); if (!max) t.add("Ensuite : " + x.valeur() + " membres"); }
                case "generateur" -> { t.add("Eau + lave = pierre et minerais."); var g = pl.prog.generateur; var a = pl.prog.minerais(i); var b = max || g.isEmpty() ? null : g.get(Math.clamp(x.valeur(), 0, g.size() - 1)); for (Material q : (b == null ? a : b).keySet()) t.add(FER.getOrDefault(q, q.name()) + " : " + Progression.pct(a.getOrDefault(q, 0.0)) + (b == null || b.get(q).equals(a.get(q)) ? "" : OUI + " > " + Progression.pct(b.get(q)))); }
                default -> { t.add("Chances de pousser plus vite : " + pl.prog.valeur(i, s, 0) + " %"); if (!max) t.add("Ensuite : " + x.valeur() + " %"); }
            }
            boolean ok = !max && i.niveau >= x.niveau() && pl.eco.solde(p.getUniqueId()) >= x.prix(), chef = i.chef.equals(p.getUniqueId());
            if (max) t.add(OUI + "Niveau maximum !"); else { t.add("Prix : " + (pl.eco.solde(p.getUniqueId()) >= x.prix() ? OUI : NON) + Economie.f(x.prix())); t.add("Niveau d'île demandé : " + (i.niveau >= x.niveau() ? OUI : NON) + x.niveau()); t.add(chef ? CLIC + "acheter" : GRIS + "Seul le chef peut acheter."); }
            String[] d = t.toArray(String[]::new);
            Consumer<ClickType> a = max || !chef ? null : !ok ? c -> pl.prog.ameliorer(p, s) : c -> Menus.confirmer(pl, p, nom(s) + " niveau " + (v + 1), "Prix : " + Economie.f(x.prix()), () -> { if (i == pl.iles.de(p) && i.amelioration(s) == v) pl.prog.ameliorer(p, s); ameliorations(pl, p); });
            if (m.pack) m.bouton(1, k, 3, 1, ic[k], a, nom[k], d); m.image(0, k, ic[k], 1, a, nom[k], d); m.barre(4, k, 4, (double) v / l.size(), a, nom[k], d); m.icone(8, k, max ? "oui" : "plus", max ? Material.GRAY_DYE : Material.LIME_DYE, a, nom[k], d);
        }
        m.bouton(0, 4, 9, 1, Material.EXPERIENCE_BOTTLE, c -> niveau(pl, p), "Niveau de l'île : " + i.niveau, "Pose des blocs de valeur pour l'augmenter.", CLIC + "voir le détail");
        Menus.bas(m, p, () -> Menus.gestion(pl, p)).ouvrir();
    }
    private static String nom(String s) { return switch (s) { case "zone" -> "Zone"; case "equipe" -> "Équipe"; case "generateur" -> "Minerais"; default -> "Cultures"; }; }
    private static final Map<Material, String> FER = Map.of(Material.COAL_ORE, "Charbon", Material.COPPER_ORE, "Cuivre", Material.IRON_ORE, "Fer", Material.REDSTONE_ORE, "Redstone", Material.GOLD_ORE, "Or", Material.LAPIS_ORE, "Lapis", Material.DIAMOND_ORE, "Diamant", Material.EMERALD_ORE, "Émeraude");
}
