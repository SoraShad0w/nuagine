package fr.nuagine;

import fr.nuagine.api.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

/** Contenu de chaque menu. */
final class Menus {
    static final String CLIC = "<#ffd9a8>Clic : ";
    static String esc(String s) { return Msg.MM.escapeTags(s); }

    /** Places dessinées pour les autres plugins : colonne, ligne, largeur, hauteur. */
    private static final Map<String, int[]> PRINCIPAL = Map.of("quetes", new int[]{0, 4, 2, 2}, "metiers", new int[]{7, 0, 2, 2}, "cadeau", new int[]{2, 5, 1, 1}, "classement", new int[]{3, 5, 1, 1}, "reglages", new int[]{5, 5, 1, 1});

    static void principal(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); var d = new Dessin(); for (var e : PRINCIPAL.entrySet()) if (pl.api.bouton(e.getKey()) == null) { int[] q = e.getValue(); d.eteint(q[0], q[1], q[2], q[3]); } if (pl.api.nuage() == null && pl.api.activites().isEmpty()) d.eteint(4, 5, 1, 1); Menu m = new Menu(pl, p, "principal", d);
        Consumer<ClickType> ile = c -> { if (pl.iles.de(p) == null) creation(pl, p); else gestion(pl, p); };
        m.bouton(0, 0, 2, 2, Material.EMERALD, c -> MenusEco.boutique(pl, p), "Boutique", "Blocs, graines et décorations.", "Tu as " + Economie.f(pl.eco.solde(p.getUniqueId())), CLIC + "ouvrir").bouton(0, 2, 2, 2, Material.GOLD_INGOT, c -> MenusEco.marche(pl, p, 0), "Marché", "Achète et vends entre joueurs.", Textes.compte(pl.marche.enVente().size(), "objet") + " en vente", CLIC + "ouvrir");
        place(pl, m, "quetes", PRINCIPAL.get("quetes"), Material.WRITABLE_BOOK, "Quêtes"); place(pl, m, "metiers", PRINCIPAL.get("metiers"), Material.DIAMOND_PICKAXE, "Métiers");
        m.bouton(7, 2, 2, 2, Material.COMPASS, c -> visites(pl, p, 0), "Visites", "Découvre les îles ouvertes.", CLIC + "explorer");
        m.bouton(7, 4, 2, 2, Material.PLAYER_HEAD, c -> { if (pl.iles.de(p) == null) creation(pl, p); else equipe(pl, p); }, "Équipe", i == null ? "Crée d'abord ton île." : Textes.compte(i.tous().size(), "membre") + " sur " + pl.iles.membresMax(i) + ".", CLIC + "ouvrir");
        m.bouton(2, 0, 5, 4, Material.GRASS_BLOCK, ile, "Mon île", i == null ? "Tu n'as pas encore d'île." : "Île de " + esc(i.nomChef), CLIC + (i == null ? "en créer une" : "la gérer"));
        m.bouton(2, 4, 5, 1, Material.ENDER_PEARL, c -> maison(pl, p), i == null ? "Créer mon île" : "Rejoindre mon île", CLIC + (i == null ? "choisir" : "partir"));
        place(pl, m, "cadeau", PRINCIPAL.get("cadeau"), Material.CHEST, "Récompense du jour"); place(pl, m, "classement", PRINCIPAL.get("classement"), Material.GOLD_BLOCK, "Classement des îles"); place(pl, m, "reglages", PRINCIPAL.get("reglages"), Material.COMPARATOR, "Réglages");
        Bouton nuage = pl.api.nuage();      // une seule case libre : le nuage seul, ou une liste qui commence par lui
        if (!pl.api.activites().isEmpty()) m.icone(4, 5, "nuage", Material.PINK_WOOL, c -> activites(pl, p), "Activités", nuage == null ? null : "Le Grand Nuage et le reste.", CLIC + "ouvrir");
        else if (nuage != null) m.icone(4, 5, "nuage", Material.PINK_WOOL, c -> nuage.ouvrir().accept(p), nuage.nom(), nuage.lignes().apply(p).toArray(String[]::new));
        else m.icone(4, 5, "nuage_pale", Material.PINK_WOOL, c -> Msg.ok(p, "Bientôt disponible !"), "Grand Nuage", "<#e8cdd6>Bientôt disponible");
        m.bouton(6, 5, 1, 1, Material.BARRIER, c -> p.closeInventory(), "Fermer").ouvrir();
    }
    /** Bouton dessiné dans le fond, rempli par un autre plugin. */
    private static void place(Nuagine pl, Menu m, String cle, int[] q, Material secours, String nom) {
        int c = q[0], l = q[1], w = q[2], h = q[3]; Bouton b = pl.api.bouton(cle); if (b == null) m.bouton(c, l, w, h, secours, x -> Msg.ok(m.p, "Bientôt disponible !"), nom, "<#e8cdd6>Bientôt disponible"); else m.bouton(c, l, w, h, secours, x -> b.ouvrir().accept(m.p), b.nom(), b.lignes().apply(m.p).toArray(String[]::new));
    }
    /** Tout ce que les autres plugins ont ajouté sans place dessinée. */
    static void activites(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "activites"); var l = new ArrayList<Bouton>(); if (pl.api.nuage() != null) l.add(pl.api.nuage()); l.addAll(pl.api.activites()); for (Bouton b : l) suite(m, m.habiller(new ItemStack(b.icone()), b.nom(), b.lignes().apply(p).toArray(String[]::new)), c -> b.ouvrir().accept(p));
        bas(m, p, () -> principal(pl, p)).ouvrir();
    }
    static void maison(Nuagine pl, Player p) { Ile i = pl.iles.de(p); if (i == null) creation(pl, p); else { p.closeInventory(); if (i.enConstruction) Msg.non(p, "Ton île est en cours de création."); else pl.tp.vers(p, i.arrivee(pl.monde)); } }
    static Menu bas(Menu m, Player p, Runnable retour) { return m.bouton(0, 5, 1, 1, Material.ARROW, c -> retour.run(), "Retour").bouton(8, 5, 1, 1, Material.BARRIER, c -> p.closeInventory(), "Fermer"); }

    static void creation(Nuagine pl, Player p) {
        Menu m = new Menu(pl, p, "creation"); String[][] d = {{"cerisier", "Un pré doux et un cerisier.", "Départ classique."}, {"dune", "Du sable, un acacia et des cactus.", "Départ plus aride."}, {"givre", "De la neige, un sapin et des baies.", "Départ dans le froid."}};
        Material[] s = {Material.CHERRY_SAPLING, Material.SAND, Material.SNOW_BLOCK};
        for (int k = 0; k < 3; k++) { String t = d[k][0]; m.bouton(k * 3, 0, 3, 5, s[k], c -> { p.closeInventory(); pl.iles.creer(p, t); }, Construction.NOMS.get(t), d[k][1], d[k][2], CLIC + "choisir cette île"); }
        bas(m, p, () -> principal(pl, p)).ouvrir();
    }

    static boolean chef(Nuagine pl, Player p) { Ile i = pl.iles.de(p); if (i != null && i.chef.equals(p.getUniqueId())) return true; Msg.non(p, "Seul le chef de l'île peut faire ça."); return false; }

    static void gestion(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) { creation(pl, p); return; }
        boolean chef = i.chef.equals(p.getUniqueId()); boolean amb = pl.api.bouton("ambiance") != null; var d = new Dessin(); if (pl.api.bouton("ameliorer") == null) d.eteint(6, 0, 3, 2);
        Menu m = new Menu(pl, p, amb ? "gestion_ambiance" : "gestion", d, new Nombre(3, amb ? 70 : 124, i.niveau, false)); if (amb) place(pl, m, "ambiance", new int[]{3, 0, 3, 2}, Material.CHERRY_LEAVES, "Ambiance");
        Bouton niv = pl.api.bouton("niveau"); m.bouton(0, 0, amb ? 3 : 6, 2, Material.GRASS_BLOCK, niv == null ? null : c -> niv.ouvrir().accept(p), "Île de " + esc(i.nomChef), "Départ : " + Construction.NOMS.get(i.type), "Zone : " + i.taille + " × " + i.taille + " blocs", "Équipe : " + i.tous().size() + "/" + pl.iles.membresMax(i), "Niveau : " + i.niveau, niv == null ? null : CLIC + "voir le niveau");
        place(pl, m, "ameliorer", new int[]{6, 0, 3, 2}, Material.LIME_DYE, "Améliorer");
        m.bouton(0, 2, 3, 2, Material.ENDER_PEARL, c -> maison(pl, p), "Rejoindre", "Retourne sur ton île.", CLIC + "partir");
        m.bouton(3, 2, 3, 2, Material.PLAYER_HEAD, c -> equipe(pl, p), "Équipe", "Membres et invitations.", CLIC + "ouvrir");
        m.bouton(6, 2, 3, 2, i.ouverte ? Material.OAK_DOOR : Material.IRON_DOOR, c -> { if (chef(pl, p)) { ouvrir(pl, i, !i.ouverte); gestion(pl, p); } }, "Visiteurs", i.ouverte ? "<#8fdc7a>Ton île est ouverte." : "<#ff8a80>Ton île est fermée.", CLIC + (i.ouverte ? "la fermer" : "l'ouvrir au public"));
        m.bouton(0, 4, 3, 1, Material.RED_BANNER, c -> { arrivee(pl, p); }, "Point d'arrivée", "Place-toi où tu veux arriver,", "puis clique ici.");
        m.bouton(3, 4, 3, 1, Material.OAK_SIGN, c -> { if (chef(pl, p)) droits(pl, p); }, "Droits", "Ce que les visiteurs peuvent faire.", CLIC + "régler");
        m.bouton(6, 4, 3, 1, Material.TNT, c -> { if (chef) supprimer(pl, p); else quitter(pl, p); }, chef ? "Effacer l'île" : "Quitter l'équipe", "<#ff8a80>Cette action est définitive.");
        bas(m, p, () -> principal(pl, p)).ouvrir();
    }
    static void ouvrir(Nuagine pl, Ile i, boolean o) {
        i.ouverte = o; pl.iles.sauver(i); pl.iles.annoncer(i, o ? "L'île est maintenant <#8fdc7a>ouverte</#8fdc7a> aux visiteurs." : "L'île est maintenant <#ff8a80>fermée</#ff8a80>.");
        if (!o) for (Player j : pl.monde.getPlayers()) if (pl.iles.a(j.getLocation()) == i && !i.estMembre(j.getUniqueId()) && !Protection.bypass(j)) { pl.tp.direct(j, pl.spawn); Msg.ok(j, "Cette île vient de fermer ses portes."); }
    }
    static void arrivee(Nuagine pl, Player p) {
        if (!chef(pl, p)) return; Ile i = pl.iles.de(p);
        if (pl.iles.a(p.getLocation()) != i) { Msg.non(p, "Va d'abord sur ton île."); return; }
        if (!p.getLocation().subtract(0, .2, 0).getBlock().isSolid()) { Msg.non(p, "Pose les pieds sur un bloc."); return; }
        i.arrivee(p.getLocation()); pl.iles.sauver(i); p.closeInventory(); Msg.ok(p, "Point d'arrivée enregistré.");
    }
    static void confirmer(Nuagine pl, Player p, String nom, String detail, Runnable oui) { confirmer(pl, p, nom, detail, oui, () -> {}); }
    static void confirmer(Nuagine pl, Player p, String nom, String detail, Runnable oui, Runnable non) {
        Menu m = new Menu(pl, p, "confirmer");
        m.bouton(0, 3, 4, 2, Material.LIME_CONCRETE, c -> { p.closeInventory(); oui.run(); }, "Confirmer", nom, "<#ff8a80>" + detail).bouton(5, 3, 4, 2, Material.RED_CONCRETE, c -> { p.closeInventory(); non.run(); }, "Annuler", "Ne rien changer.").ouvrir();
    }
    static void supprimer(Nuagine pl, Player p) {
        if (!chef(pl, p)) return; Ile i = pl.iles.de(p);
        confirmer(pl, p, "Effacer l'île et tout ce qu'elle contient.", pl.getConfig().getBoolean("ile.vider-inventaire") ? "Les inventaires de l'équipe seront vidés." : "Impossible de revenir en arrière.", () -> { if (pl.iles.de(p) == i && i.chef.equals(p.getUniqueId())) { pl.iles.supprimer(i); Msg.ok(p, "Ton île a été effacée."); } });
    }
    static void quitter(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) { Msg.non(p, "Tu n'as pas d'île."); return; }
        if (i.chef.equals(p.getUniqueId())) { Msg.non(p, "Tu es le chef : transfère l'île (/ile transferer) ou efface-la."); return; }
        confirmer(pl, p, "Quitter l'île de " + esc(i.nomChef) + ".", "Tu devras être invité pour revenir.", () -> { if (pl.iles.de(p) == i) pl.iles.retirer(i, p.getUniqueId()); });
    }

    static ItemStack tete(UUID u) { ItemStack t = new ItemStack(Material.PLAYER_HEAD); t.editMeta(SkullMeta.class, s -> s.setOwningPlayer(Bukkit.getOfflinePlayer(u))); return t; }

    static void equipe(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) { creation(pl, p); return; }
        boolean chef = i.chef.equals(p.getUniqueId()); Menu m = new Menu(pl, p, "equipe"); int n = 0, max = Math.min(21, pl.iles.membresMax(i));
        for (UUID u : i.tous()) {
            if (n >= 21) break; boolean c = u.equals(i.chef); String nom = c ? i.nomChef : i.membres.get(u);
            m.poser(1 + n % 7, 1 + n / 7, m.habiller(tete(u), esc(nom), c ? "Chef de l'île" : "Membre", Bukkit.getPlayer(u) != null ? "<#8fdc7a>En ligne" : "<#e8cdd6>Hors ligne", chef && !c ? CLIC + "retirer de l'équipe" : null),
                chef && !c ? k -> confirmer(pl, p, "Retirer " + esc(nom) + " de l'équipe.", "Cette personne perdra l'accès à l'île.", () -> { if (pl.iles.de(p) == i && i.chef.equals(p.getUniqueId())) pl.iles.retirer(i, u); }) : null); n++;
        }
        for (; n < max; n++) m.icone(1 + n % 7, 1 + n / 7, "plus", Material.LIME_DYE, chef ? c -> inviter(pl, p, 0) : null, "Place libre", chef ? CLIC + "inviter un joueur" : "Le chef peut inviter quelqu'un.");
        if (m.pack) for (; n < 21; n++) m.icone(1 + n % 7, 1 + n / 7, "cadenas", Material.GRAY_DYE, null, "Place à débloquer", pl.api.bouton("ameliorer") == null ? null : "Dans « Améliorer », sur ton île.");
        bas(m, p, () -> gestion(pl, p)).ouvrir();
    }

    /** Liste paginée (36 par page) sur un fond de 4 lignes. */
    private static <T> void liste(Nuagine pl, Player p, String fond, int page, List<T> l, java.util.function.BiConsumer<Menu, T> icone, java.util.function.IntConsumer aller, Runnable retour, String vide) {
        Menu m = new Menu(pl, p, fond); int max = Math.max(0, (l.size() - 1) / 36), pg = Math.min(page, max);
        for (T t : l.subList(pg * 36, Math.min(l.size(), pg * 36 + 36))) icone.accept(m, t);
        if (l.isEmpty()) m.icone(4, 1, "nuage", Material.GRAY_DYE, null, "Personne pour l'instant", vide);
        if (pg > 0) m.icone(3, 5, "prec", Material.ARROW, c -> aller.accept(pg - 1), "Page précédente");
        if (pg < max) m.icone(5, 5, "suiv", Material.ARROW, c -> aller.accept(pg + 1), "Page suivante");
        bas(m, p, retour).ouvrir();
    }
    static void suite(Menu m, ItemStack it, Consumer<ClickType> a) { int s = m.getInventory().firstEmpty(); if (s >= 0 && s < 45) m.poser(s % 9, s / 9, it, a); }

    static void inviter(Nuagine pl, Player p, int page) {
        var l = new ArrayList<Player>(); for (Player j : Bukkit.getOnlinePlayers()) if (pl.iles.de(j) == null && p.canSee(j) && j != p) l.add(j);
        liste(pl, p, "inviter", page, l, (m, j) -> suite(m, m.habiller(tete(j.getUniqueId()), esc(j.getName()), "N'a pas encore d'île.", CLIC + "inviter"), c -> { p.closeInventory(); if (j.isOnline()) pl.iles.inviter(p, j); }), n -> inviter(pl, p, n), () -> equipe(pl, p), "Aucun joueur sans île n'est en ligne.");
    }

    static void visites(Nuagine pl, Player p, int page) {
        var l = new ArrayList<Ile>(); for (Ile i : pl.iles.toutes()) if (i.ouverte && !i.estMembre(p.getUniqueId()) && !i.bannis.contains(p.getUniqueId())) l.add(i);
        l.sort(Comparator.comparing((Ile i) -> Bukkit.getPlayer(i.chef) == null).thenComparing(i -> i.nomChef.toLowerCase(Locale.ROOT)));
        liste(pl, p, "visites", page, l, (m, i) -> suite(m, m.habiller(tete(i.chef), "Île de " + esc(i.nomChef), "Niveau " + i.niveau, Bukkit.getPlayer(i.chef) != null ? "<#8fdc7a>Chef en ligne" : "<#e8cdd6>Chef hors ligne", CLIC + "visiter"), c -> { p.closeInventory(); visiter(pl, p, i); }), n -> visites(pl, p, n), () -> principal(pl, p), "Aucune île n'est ouverte au public.");
    }
    static void visiter(Nuagine pl, Player p, Ile i) {
        if (i == null || pl.iles.de(i.chef) != i) { Msg.non(p, "Île introuvable."); return; }
        if (!i.estMembre(p.getUniqueId()) && !Protection.bypass(p) && (!i.ouverte || i.bannis.contains(p.getUniqueId()))) { Msg.non(p, "Cette île est fermée."); return; }
        pl.tp.vers(p, i.arrivee(pl.monde));
    }

    static void droits(Nuagine pl, Player p) {
        Ile i = pl.iles.de(p); if (i == null) return; Menu m = new Menu(pl, p, "droits");
        String[] n = {"Ouvrir les portes", "Boutons et leviers", "Ouvrir les coffres", "Animaux et villageois", "Ramasser les objets"}; Material[] s = {Material.OAK_DOOR, Material.LEVER, Material.CHEST, Material.WHEAT, Material.HOPPER};
        for (var d : Ile.Droit.values()) {
            int k = d.ordinal(); boolean o = i.droits.contains(d); String e = o ? "<#8fdc7a>Autorisé aux visiteurs" : "<#ff8a80>Interdit aux visiteurs", av = d == Ile.Droit.COFFRES ? "<#ff8a80>Attention : ils pourront se servir !" : null;
            Consumer<ClickType> a = c -> { if (!chef(pl, p)) return; if (!i.droits.remove(d)) i.droits.add(d); pl.iles.sauver(i); droits(pl, p); };
            m.bouton(0, k, 8, 1, s[k], a, n[k], e, av, CLIC + "changer").icone(8, k, o ? "on" : "off", o ? Material.LIME_DYE : Material.GRAY_DYE, a, n[k], e, av, CLIC + "changer");
        }
        bas(m, p, () -> gestion(pl, p)).ouvrir();
    }
}
