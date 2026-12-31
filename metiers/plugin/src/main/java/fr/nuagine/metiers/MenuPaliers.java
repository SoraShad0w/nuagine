package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Les dix paliers d'un métier : gagnés, ou grisés avec un cadenas et ce qu'il reste à faire. */
final class MenuPaliers {
    private final NuagineMetiers pl; private final MenuMetiers metiers; MenuPaliers(NuagineMetiers pl, MenuMetiers metiers) { this.pl = pl; this.metiers = metiers; }

    private static final Map<Material, String> NOMS = Map.ofEntries(Map.entry(Material.COBBLESTONE, "pierre taillée"), Map.entry(Material.STONE, "roche"), Map.entry(Material.COBBLED_DEEPSLATE, "pierre des abîmes"), Map.entry(Material.DEEPSLATE, "ardoise des abîmes"), Map.entry(Material.GRANITE, "granite"), Map.entry(Material.DIORITE, "diorite"),
        Map.entry(Material.ANDESITE, "andésite"), Map.entry(Material.TUFF, "tuf"), Map.entry(Material.NETHERRACK, "netherrack"), Map.entry(Material.BASALT, "basalte"), Map.entry(Material.BLACKSTONE, "roche noire"));
    private static void clic(Player p) { p.playSound(p, Sound.UI_BUTTON_CLICK, .5f, 1.2f); }

    void ouvrir(Player p, Metier m) {
        UUID u = p.getUniqueId(); long xp = pl.points(u, m); int v = Metier.niveau(xp); boolean max = v >= Metier.MAX;
        var d = new Dessin().barre(0, 113, 65, Metier.part(xp)); var q0 = Palier.values();
        for (int i = 0; i < 9; i++) if (i != 4) {      // ponts entre les étapes ; la rangée du haut se remplit de droite à gauche
            int a = q0[i].niveau, w = Math.clamp((v - a) * 18 / (q0[i + 1].niveau - a), 0, 18), x = 41 + 36 * (i < 5 ? i : 8 - i); if (w > 0) d.barre(i < 5 ? 3 : 1, i < 5 ? x : x + 18 - w, w, 1);
        }
        Page g = pl.api.page(p, new Fond("nuagine_metiers:paliers_" + m.name().toLowerCase(Locale.ROOT), m.nom, false), d, new Nombre(1, 108, v, false));
        String[] t = {"Niveau " + v + " sur " + Metier.MAX, max ? OUI + "Niveau maximum !" : "Points : " + nombre(Metier.reste(xp)) + " / " + nombre(Metier.cout(v)), "Butin doublé : " + pourcent(Metier.chance(v))};
        if (g.illustre()) g.bouton(0, 0, 9, 1, m.icone, null, m.nom, t).image(0, 0, m.icone, 1, null, m.nom, t); else g.image(0, 0, m.icone, v > 64 ? 1 : v, null, m.nom, t).barre(1, 0, 8, Metier.part(xp), null, m.nom, t);
        for (Palier q : Palier.values()) palier(g, p, m, q, v);
        g.bas(() -> metiers.ouvrir(p)).ouvrir();
    }
    private void palier(Page g, Player p, Metier m, Palier q, int v) {
        int i = q.ordinal(), c = i < 5 ? 2 * i : 18 - 2 * i, l = i < 5 ? 3 : 1; var f = Palier.fiche(m); boolean a = v >= q.niveau; UUID u = p.getUniqueId();
        String nom = "Niveau " + q.niveau; var s = new ArrayList<String>(); Runnable clic = null; Material im = q.icone; String modele = null;
        switch (q) {
            case LOT -> {
                boolean recu = pl.recompenses.recu(p, m); s.add("Petit lot : " + f.contenu() + "."); if (a) s.add(recu ? OUI + "Reçu" : CLIC + "prendre le lot");
                if (a && !recu) clic = () -> { pl.recompenses.lot(p, m); ouvrir(p, m); };
            }
            case APPRENTI, MAITRE, LEGENDE -> {
                s.add("Titre " + OR + "« " + q.nomTitre(m) + " »"); s.add("À montrer devant ton nom.");
                if (a && Bukkit.getCommandMap().getCommand("titre") != null) { s.add(CLIC + "porter ce titre"); clic = () -> { p.closeInventory(); p.performCommand("titre " + q.cleTitre(m)); }; }
            }
            case POUVOIR -> {
                boolean off = pl.pouvoirs.coupe(u, m); s.add("Pouvoir " + OR + "« " + f.pouvoir() + " »"); s.addAll(f.aide()); if (a) { s.add(off ? NON + "Coupé" : OUI + "Actif"); s.add(CLIC + (off ? "l'activer" : "le couper")); if (off) im = Material.GUNPOWDER; clic = () -> { pl.pouvoirs.basculer(p, m); clic(p); ouvrir(p, m); }; }
            }
            case POUVOIR_PLUS -> {
                s.add(OR + "« " + f.pouvoir() + " »" + "<#ffffff> amélioré"); s.addAll(f.aidePlus());
                if (a && m == Metier.MINEUR) { Material b = pl.pouvoirs.refuse(u); s.add("Bloc laissé : " + OR + (b == null ? "aucun" : NOMS.get(b))); s.add(CLIC + "changer"); if (b != null) im = b; clic = () -> { pl.pouvoirs.refuser(p); clic(p); ouvrir(p, m); }; }
            }
            case EFFET -> { boolean off = pl.effets.coupe(u, m); s.add("Effet : " + f.effet().toLowerCase(Locale.ROOT)); if (a) { s.add(off ? NON + "Coupé" : OUI + "Actif"); s.add(CLIC + (off ? "l'activer" : "le couper")); if (off) im = Material.GUNPOWDER; clic = () -> { pl.effets.basculer(p, m); clic(p); ouvrir(p, m); }; } }
            case TROPHEE, DECOR -> {
                var o = q == Palier.DECOR ? Trophees.Sorte.DECOR : Trophees.Sorte.TROPHEE; im = Trophees.base(m, o, false); modele = Trophees.modele(m, o, false); s.add((q == Palier.DECOR ? "Décor rare : " : "Trophée : ") + (q == Palier.DECOR ? f.decor() : f.trophee()).toLowerCase(Locale.ROOT)); s.add("À poser sur ton île, lié à toi.");
                if (a) { s.add(GRIS + "Perdu ? L'ancien disparaît."); s.add(CLIC + "le prendre"); clic = () -> { if (pl.trophees.prendre(p, m, o)) p.closeInventory(); }; }
            }
            case TROPHEE_OR -> {
                im = Trophees.base(m, Trophees.Sorte.TROPHEE, true); modele = Trophees.modele(m, Trophees.Sorte.TROPHEE, true); s.add("Trophée doré : " + f.dore().toLowerCase(Locale.ROOT));
                if (a) { boolean or = pl.trophees.dore(u, m); s.add("Ton trophée : " + OR + (or ? "doré" : "d'origine")); s.add(CLIC + (or ? "le remettre d'origine" : "le dorer")); clic = () -> { pl.trophees.changer(p, m); clic(p); ouvrir(p, m); }; }
            }
        }
        if (!a) s.add(GRIS + "Encore " + (q.niveau - v) + (q.niveau - v == 1 ? " niveau" : " niveaux") + " à gagner"); Runnable fin = clic; var x = fin == null ? null : (java.util.function.Consumer<org.bukkit.event.inventory.ClickType>) k -> fin.run(); String[] lignes = s.toArray(String[]::new);
        if (a && modele != null) { ItemStack o = g.habiller(new ItemStack(g.illustre() ? Material.PAPER : im), nom, lignes); if (g.illustre()) { String n = modele; o.editMeta(k -> k.setItemModel(new NamespacedKey("nuagine_metiers", n))); } g.poser(c, l, o, x); return; }
        if (a) { g.image(c, l, im, 1, x, nom, lignes); return; }
        ItemStack o = g.habiller(new ItemStack(Material.GRAY_DYE), nom, lignes); if (g.illustre()) o.editMeta(k -> k.setItemModel(new NamespacedKey("nuagine", "cadenas"))); g.poser(c, l, o, x);
    }
}
