package fr.nuagine.nuage;

import fr.nuagine.api.Fond;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.*;

/** Les menus du nuage : don, échoppe, noms. */
final class Ecran {
    private static final String CLIC = "<#ffd9a8>Clic : ", OR = "<#ffd9a8>";
    private Ecran() {}
    private record Refaire(Fond fond, Runnable menu) {}
    private static final Map<Player, Refaire> A_REFAIRE = new LinkedHashMap<>();
    /** Redessine ce menu très bientôt : une fois par joueur, même après plusieurs clics. */
    private static void refaire(NuagineNuage pl, Player p, Runnable menu) { A_REFAIRE.put(p, new Refaire(pl.api.ouvert(p), menu)); }
    /** À chaque tick, 5 ms au plus : vingt personnes qui donnent ensemble ne figent pas le jeu. */
    static void redessiner(NuagineNuage pl) {
        long fin = System.nanoTime() + 5_000_000L;
        for (var i = A_REFAIRE.entrySet().iterator(); i.hasNext() && System.nanoTime() < fin; ) {
            var x = i.next(); i.remove(); Player p = x.getKey(); Fond f = x.getValue().fond;
            if (f != null && p.isOnline() && f.equals(pl.api.ouvert(p))) x.getValue().menu.run();   // sinon il est passé à autre chose
        }
    }
    private static Vue vue(NuagineNuage pl, Player p, String fond, String titre, int gouttes) { return new Vue(pl.api, p, fond, titre, gouttes); }
    private static String pct(double v) { return (int) Math.floor(Math.min(1, v) * 100 + 1e-9) + " %"; }
    static String n(int n, String mot) { return n + " " + mot + (n > 1 ? "s" : ""); }

    static void nuage(NuagineNuage pl, Player p) {
        Etat t = pl.etat; Etat.Donneur d = pl.donneur(p); boolean fini = t.fini(); double part = fini ? t.reve : t.total(); int seuil = pl.cfg("seuil-cadeau");
        Vue m = vue(pl, p, fini ? "reveille" : t.etape == 0 ? "jardin" : "moulin", "Le Grand Nuage", pl.registre.solde(p.getUniqueId()));
        Etape e = t.courante(); String titre = fini ? "Rêve n° " + (t.reves + 1) : "Vœu " + (t.etape + 1) + " : " + e.nom();
        String[] voeu = {"<#ffe9dc><i>« " + e.voeu() + " »", "", fini ? "Tous ses vœux sont exaucés, merci !" : "Débloque : " + OR + e.debloque(), fini ? "Tu peux encore donner, autant de jours que tu veux." : null, pl.double_() ? "<#8fdc7a>Ce week-end, les dons comptent double !" : null};
        m.bouton(0, 0, 9, e.icone(), null, titre, voeu); if (m.illustre()) m.bouton(0, 1, 2, e.icone(), null, titre, voeu);
        if (fini) m.barre(2, 1, 7, part, null, "Rêve : " + pct(part), "Quand la barre est pleine,", "le nuage fête ça et recommence.");
        else m.barre(2, 1, 7, part, null, "Réveil : " + pct(part), "Cadeaux à 25, 50, 75 et 100 %", "pour ceux qui ont donné au moins " + seuil + " points.");
        for (int i = 0; i < 3; i++) {
            int k = i, vu = t.etape; var r = e.demandes().get(i); int reste = pl.reste(i), ai = pl.compter(p, r); boolean plein = reste <= 0;
            Consumer<ClickType> a = plein ? null : c -> { pl.donner(p, vu, k, c.isRightClick() ? Integer.MAX_VALUE : 16); refaire(pl, p, () -> nuage(pl, p)); };
            String[] l = {fini ? null : "Rempli à " + pct(t.avance[i]), fini ? null : plein ? "<#8fdc7a>C'est complet, merci !" : "Il en faut encore environ " + OR + reste, "Une unité vaut " + n(r.points(), "point"), plein ? null : "Tu en as " + ai,
                plein ? null : "", plein ? null : OR + "Clic gauche : en donner 16", plein ? null : OR + "Clic droit : donner tout ce que tu peux"};
            if (m.illustre()) m.bouton(3 * i, 2, 3, r.icone(), a, r.nom(), l);
            m.objet(3 * i, 2, new ItemStack(r.icone()), a, r.nom(), l); if (!fini) m.barre(3 * i, 3, 3, t.avance[i], a, r.nom(), l); else if (m.illustre()) m.bouton(3 * i, 3, 3, r.icone(), a, r.nom(), l);
        }
        int jour = pl.donDuJour(d), max = pl.cfg("dons-par-jour");
        String[] l = {"Aujourd'hui : " + jour + " points sur " + max, fini ? null : "Pour ce vœu : " + n(d.points(t.etape), "point") + (d.points(t.etape) < seuil ? " (cadeaux dès " + seuil + ")" : ""), "En tout : " + n(d.points, "point")};
        m.bouton(1, 5, 4, Material.WRITABLE_BOOK, null, "Mes dons du jour", l).barre(5, 5, 3, (double) jour / max, null, "Mes dons du jour", l);
        if (pl.bonus()) m.objet(8, 0, new ItemStack(Material.GOLDEN_HOE), null, "Récolte dorée", "Chaque culture mûre donne un peu plus.", "Encore " + pl.dureeBonus() + ".");
        m.bouton(0, 4, 3, Material.GHAST_TEAR, c -> echoppe(pl, p), "Échoppe du nuage", "Tu as " + OR + n(pl.registre.solde(p.getUniqueId()), "goutte") + "</#ffd9a8> de nuage.", CLIC + "les échanger")
            .bouton(3, 4, 3, Material.CHERRY_HANGING_SIGN, c -> noms(pl, p, Math.min(t.etape, Etape.TOUTES.size() - 1)), "Les noms", "Ceux qui ont réveillé le nuage.", CLIC + "lire")
            .bouton(6, 4, 3, Material.FEATHER, c -> { p.closeInventory(); pl.aller(p); }, "Aller sur le nuage", CLIC + "partir").ouvrir(null);
    }

    private record Article(Material t, int n, int prix, int etape, String nom) {}
    private static final List<Article> ARTICLES = List.of(
        new Article(Material.PINK_PETALS, 8, 6, 0, "Pétales roses"), new Article(Material.LANTERN, 4, 8, 0, "Lanternes"), new Article(Material.CHERRY_SAPLING, 2, 10, 0, "Pousses de cerisier"),
        new Article(Material.AMETHYST_BLOCK, 4, 12, 0, "Blocs d'améthyste"), new Article(Material.PINK_WOOL, 16, 12, 0, "Laine rose"), new Article(Material.PEARLESCENT_FROGLIGHT, 2, 20, 0, "Lumières nacrées"), new Article(Material.BELL, 1, 40, 0, "Cloche"),
        // Débloqué par le jardin : introuvable autrement sur le serveur (ni boutique.yml, ni coffres, ni pousse sous les trois climats des îles). Le chorus pousse sur la pierre de l'End, vendue en boutique.
        new Article(Material.TORCHFLOWER_SEEDS, 2, 12, 1, "Graines de fleur-torche"), new Article(Material.PITCHER_POD, 2, 12, 1, "Bulbes de plante cruche"), new Article(Material.SMALL_DRIPLEAF, 2, 10, 1, "Petites foliogouttes"),
        new Article(Material.WILDFLOWERS, 8, 8, 1, "Fleurs sauvages"), new Article(Material.OPEN_EYEBLOSSOM, 2, 15, 1, "Fleurs de nuit"), new Article(Material.CHORUS_FLOWER, 1, 15, 1, "Fleur de chorus"));

    /** Article pas encore débloqué : cadenas du pack, ou colorant gris. */
    private static ItemStack verrou(boolean pack) { var it = new ItemStack(Material.GRAY_DYE); if (pack) it.editMeta(m -> m.setItemModel(new NamespacedKey("nuagine_nuage", "cadenas"))); return it; }
    static void echoppe(NuagineNuage pl, Player p) {
        int solde = pl.registre.solde(p.getUniqueId()); Vue m = vue(pl, p, "echoppe", "Échoppe du nuage", solde); int[] c = {1, 1}; String jardin = Etape.TOUTES.getFirst().nom();
        if (m.illustre()) m.bouton(0, 0, 9, Material.LANTERN, null, "Toujours en vente").bouton(0, 2, 9, Material.PINK_TULIP, null, "Débloqué par le jardin", "Des plantes introuvables ailleurs.");
        for (Article a : ARTICLES) {
            boolean ouvert = pl.etat.etape >= a.etape;
            m.objet(c[a.etape]++, 1 + 2 * a.etape, ouvert ? new ItemStack(a.t, a.n) : verrou(m.illustre()), !ouvert ? null : x -> { acheter(pl, p, a); refaire(pl, p, () -> echoppe(pl, p)); }, a.nom + " ×" + a.n,
                ouvert ? "Prix : " + OR + n(a.prix, "goutte") : "<#ff8a80>Se débloque avec « " + jardin + " »", !ouvert ? null : solde < a.prix ? "<#ff8a80>Il te manque " + n(a.prix - solde, "goutte") : CLIC + "échanger");
        }
        m.bouton(0, 4, 9, Material.GHAST_TEAR, x -> nuage(pl, p), "Gagner des gouttes", "Tu as " + OR + n(solde, "goutte") + "</#ffd9a8>.", "Donne au nuage : une goutte tous les " + pl.cfg("points-par-goutte") + " points,", "et des cadeaux à 25, 50, 75 et 100 %.", CLIC + "donner").ouvrir(() -> nuage(pl, p));
    }
    private static void acheter(NuagineNuage pl, Player p, Article a) {
        var u = p.getUniqueId(); int solde = pl.registre.solde(u);
        if (solde < a.prix) { Msg.non(p, "Il te manque %s.", n(a.prix - solde, "goutte")); return; }
        if (pl.registre.pret(u) < a.prix) { Msg.non(p, "Tes dernières gouttes s'enregistrent. Réessaie dans quelques secondes."); return; }
        if (p.getInventory().firstEmpty() < 0) { Msg.non(p, "Fais d'abord de la place dans ton inventaire."); return; }
        pl.registre.depenser(u, a.prix, ok -> {
            Player j = Bukkit.getPlayer(u); if (!ok) { if (j != null) Msg.non(j, "L'échange n'a pas pu être enregistré. Tes gouttes sont rendues."); return; }
            if (j == null) { pl.registre.rendre(u, a.prix); return; }
            pl.api.ranger(j, new ItemStack(a.t, a.n)); pl.api.demanderPoint(); j.playSound(j, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .7f, 1.4f);
        });
    }

    static void noms(NuagineNuage pl, Player p, int e) {
        Vue m = vue(pl, p, "noms" + e, "Les noms", -1);
        for (int i = 0; i < Etape.TOUTES.size(); i++) {
            int k = i; boolean ouvert = i <= pl.etat.etape; m.bouton(5 * i, 0, 4, Etape.TOUTES.get(i).icone(), !ouvert || i == e ? null : c -> noms(pl, p, k), Etape.TOUTES.get(i).nom(), i < pl.etat.etape ? "<#8fdc7a>Vœu exaucé" : ouvert ? "En cours" : "<#ff8a80>Pas encore commencé", !ouvert || i == e ? null : CLIC + "voir les noms");
        }
        var l = pl.participants(e); int s = 9;
        for (var x : l) { if (s >= (l.size() > 36 ? 44 : 45)) break; m.objet(s % 9, s / 9, new ItemStack(Material.NAME_TAG), null, Msg.MM.escapeTags(x.nom)); s++; }
        if (l.isEmpty()) m.objet(4, 2, new ItemStack(Material.PAPER), null, "Personne pour l'instant", "Donne " + pl.cfg("seuil-cadeau") + " points pour inscrire ton nom.");
        else if (l.size() > 36) m.objet(8, 4, new ItemStack(Material.PAPER), null, "Et " + (l.size() - 35) + " autres");
        m.ouvrir(() -> nuage(pl, p));
    }
}
