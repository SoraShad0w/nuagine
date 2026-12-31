package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Les dix paliers d'un métier : gagnés, ou grisés avec un cadenas et ce qu'il reste à faire. */
final class MenuPaliers {
    private static final Fond FOND = new Fond("nuagine_metiers:paliers", "Paliers", false);
    private final NuagineMetiers pl; private final MenuMetiers metiers; MenuPaliers(NuagineMetiers pl, MenuMetiers metiers) { this.pl = pl; this.metiers = metiers; }

    void ouvrir(Player p, Metier m) {
        UUID u = p.getUniqueId(); long xp = pl.points(u, m), r = Metier.reste(xp); int v = Metier.niveau(xp); boolean max = v >= Metier.MAX; Page g = pl.api.page(p, FOND);
        String[] t = {"Niveau " + v + " sur " + Metier.MAX, max ? OUI + "Niveau maximum !" : "Points : " + nombre(r) + " / " + nombre(Metier.cout(v)), "Butin doublé : " + pourcent(Metier.chance(v))};
        g.image(0, 0, m.icone, v, null, m.nom, t).barre(1, 0, 8, max ? 1 : (double) r / Metier.cout(v), null, m.nom, t);
        for (Palier q : Palier.values()) palier(g, p, m, q, v);
        g.bas(() -> metiers.ouvrir(p)).ouvrir();
    }
    private void palier(Page g, Player p, Metier m, Palier q, int v) {
        int c = q.ordinal() % 5 * 2, l = q.ordinal() < 5 ? 1 : 3; var f = Palier.fiche(m); boolean a = v >= q.niveau; UUID u = p.getUniqueId();
        String nom = "Niveau " + q.niveau; var s = new ArrayList<String>(); Runnable clic = null; Material im = q.icone;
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
                boolean off = pl.pouvoirs.coupe(u, m); s.add("Pouvoir " + OR + "« " + f.pouvoir() + " »"); s.addAll(f.aide()); if (a) { s.add(off ? NON + "Coupé" : OUI + "Actif"); s.add(CLIC + (off ? "l'activer" : "le couper")); if (off) im = Material.GUNPOWDER; clic = () -> { pl.pouvoirs.basculer(p, m); p.playSound(p, Sound.UI_BUTTON_CLICK, .5f, 1.2f); ouvrir(p, m); }; }
            }
            default -> s.add("Bientôt");
        }
        if (!a) s.add(GRIS + "Encore " + (q.niveau - v) + (q.niveau - v == 1 ? " niveau" : " niveaux") + " à gagner"); Runnable fin = clic; var x = fin == null ? null : (java.util.function.Consumer<org.bukkit.event.inventory.ClickType>) k -> fin.run(); String[] lignes = s.toArray(String[]::new);
        if (a) { g.image(c, l, im, 1, x, nom, lignes); return; }
        ItemStack o = g.habiller(new ItemStack(Material.GRAY_DYE), nom, lignes); if (g.illustre()) o.editMeta(k -> k.setItemModel(new NamespacedKey("nuagine_metiers", "cadenas"))); g.poser(c, l, o, x);
    }
}
