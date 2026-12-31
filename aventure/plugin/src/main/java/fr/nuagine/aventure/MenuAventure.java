package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Le menu ouvert par Kitsu, /aventure ou « Activités ». */
final class MenuAventure {
    private static final Fond FOND = new Fond("nuagine_aventure:aventure", "Aventure", false);
    private static final Material[] SALLES = {Material.LANTERN, Material.BELL, Material.CHERRY_LOG, Material.WHITE_WOOL, Material.AMETHYST_SHARD, Material.MOSSY_COBBLESTONE}, SOUV = {Material.GOLD_NUGGET, Material.AMETHYST_CLUSTER, Material.PINK_CARPET, Material.CHERRY_SLAB, Material.PEARLESCENT_FROGLIGHT, Material.CALCITE};
    private final NuagineAventure pl; MenuAventure(NuagineAventure pl) { this.pl = pl; }

    void ouvrir(Player p) {
        Page m = pl.api.page(p, FOND); Fiche f = pl.fiche(p); var g = pl.groupe(p); boolean dedans = pl.partie(p) != null; var c = pl.getConfig();
        m.bouton(0, 0, 9, 1, Material.CHERRY_SAPLING, null, "Chapitre 1 : Sous les racines", "Une cloche dort sous le grand cerisier.", "Environ 13 minutes, seul ou à quatre.", "Tes affaires ne risquent rien.");
        for (int i = 1; i < 6; i++) { boolean fait = f.salles.contains(Partie.CLES[i]); m.image(i + 1, 1, SALLES[i], 1, null, Partie.NOMS[i], fait ? OUI + "Réussi aujourd'hui" : "Points d'Aventurier : " + OR + c.getInt("points." + Partie.CLES[i]), GRIS + "Une fois par jour."); }
        int k = 0; for (UUID u : g.membres) m.poser(k++, 2, m.habiller(m.tete(u), brut(Objects.requireNonNullElse(Bukkit.getOfflinePlayer(u).getName(), "?")), u.equals(g.chef) ? OR + "Chef du groupe" : "Membre"), null);
        m.bouton(4, 2, 5, 1, Material.PLAYER_HEAD, t -> inviter(p), "Inviter un ami", "Jusqu'à 4 joueurs.", CLIC + "choisir un joueur", "ou " + OR + "/aventure inviter nom");
        for (int i = 0; i < 6; i++) { boolean a = f.souvenirs.contains(i); m.image(i, 3, a ? SOUV[i] : Material.GRAY_DYE, 1, null, a ? NuagineAventure.SOUVENIRS[i] : "Souvenir à trouver", a ? OUI + "Dans ta collection" : "Un par jour, à la fin du donjon."); }
        m.image(6, 3, Material.PRISMARINE_CRYSTALS, f.eclats, null, "Éclats d'aube : " + f.eclats, "Pour la Forge. Gardés ici sans limite.", GRIS + "Le retrait arrive bientôt."); m.image(7, 3, Material.PINK_PETALS, f.cristaux, null, "Pétales cristallisés : " + f.cristaux, "Pour la Forge. Gardés ici sans limite.", GRIS + "Cette semaine : " + f.cristauxSemaine + "/" + c.getInt("cristaux-semaine")); m.image(8, 3, f.fini ? Material.BELL : Material.GRAY_DYE, 1, null, f.fini ? "La clochette du Veilleur" : "?", f.fini ? OUI + "Tu l'as réveillé" : "Va au bout du chapitre.");
        var gains = c.getLongList("petales"); long gain = f.reussites < gains.size() ? gains.get(f.reussites) : 0;
        m.bouton(0, 4, 6, 1, Material.LIME_DYE, t -> { p.closeInventory(); pl.partir(p); }, dedans ? "Reprendre" : "Partir", dedans ? "Ton groupe t'attend." : f.reprise > 0 ? "Tu repars de : " + OR + Partie.NOMS[f.reprise] : "Avec tout ton groupe.", "Récompense : " + (gain > 0 ? OR + petales(gain) : "le coffre se remplit demain"));
        m.bouton(6, 4, 3, 1, Material.BOOK, null, "Aide", "Suis Kitsu et touche les lanternes :", "c'est là que tu reviens si tu tombes.", "Clique sur Kitsu pour un conseil.", OR + "/aventure quitter" + "</#ffd9a8>" + " pour sortir.");
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
    private void inviter(Player p) {
        Page m = pl.api.page(p, new Fond("nuagine:visites", "Inviter", false)); var g = pl.groupe(p); int k = 0;
        for (Player o : Bukkit.getOnlinePlayers()) { if (o == p || g.membres.contains(o.getUniqueId()) || !p.canSee(o)) continue; if (k++ == 36) break; m.suite(m.habiller(m.tete(o.getUniqueId()), brut(o.getName()), CLIC + "inviter"), t -> { p.closeInventory(); pl.inviter(p, o); }); }
        if (k == 0) { non(p, "Personne d'autre n'est connecté."); return; } m.bas(() -> ouvrir(p)).ouvrir();
    }
}
