package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Le menu ouvert par Kitsu, /aventure ou « Activités ». */
final class MenuAventure {
    private static final Fond FOND = new Fond("nuagine_aventure:aventure", "Aventure", false);
    private final NuagineAventure pl; MenuAventure(NuagineAventure pl) { this.pl = pl; }

    void ouvrir(Player p) {
        Page m = pl.api.page(p, FOND); Fiche f = pl.fiche(p); var g = pl.groupe(p); boolean dedans = pl.partie(p) != null;
        Chapitre ch = pl.chapitre(p); int x = 0, no = 0; var saison = pl.saisons.stream().filter(q -> q.chapitres().contains(ch.id)).findFirst().orElseThrow();
        for (String id : saison.chapitres()) {      // les chapitres à venir restent un mystère, sans date
            Chapitre q = pl.chapitres.get(id); boolean ouvert = pl.ouvert(p, q); var l = new ArrayList<>(q.resume); l.add(q == ch ? OUI + "Chapitre choisi" : ouvert ? CLIC + "choisir" : "Finis d'abord les précédents."); if (f.finis.contains(id)) l.add(OUI + "Terminé");
            m.image(x++, 0, ouvert ? Material.valueOf(q.icone) : Material.GRAY_DYE, 1, t -> { if (dedans || !ouvert) return; if (!g.chef.equals(p.getUniqueId())) { non(p, "C'est au chef du groupe de choisir."); return; } g.chapitre = id; ouvrir(p); }, "Chapitre " + ++no + " : " + (ouvert ? q.nom : "?"), l.toArray(String[]::new));
        }
        for (int i = 0; i < saison.mystere() && x < 9; i++) m.image(x++, 0, Material.GRAY_DYE, 1, null, "?", "Une autre cloche dort quelque part.", GRIS + "Kitsu ne dit rien.");
        var salles = ch.etapes.stream().filter(d -> d.points > 0).limit(9).toList(); int col = (9 - salles.size()) / 2;
        for (var d : salles) m.image(col++, 1, Material.valueOf(d.icone), 1, null, d.nom, f.salles.contains(ch.cle(d.id)) ? OUI + "Réussi aujourd'hui" : "Points d'Aventurier : " + OR + d.points, GRIS + "Une fois par jour.");
        int k = 0; for (UUID u : g.membres) m.poser(k++, 2, m.habiller(m.tete(u), brut(Objects.requireNonNullElse(Bukkit.getOfflinePlayer(u).getName(), "?")), u.equals(g.chef) ? OR + "Chef du groupe" : "Membre"), null);
        m.bouton(4, 2, 5, 1, Material.PLAYER_HEAD, t -> inviter(p), "Inviter un ami", "Jusqu'à 4 joueurs.", CLIC + "choisir un joueur", "ou " + OR + "/aventure inviter nom");
        for (int i = 0; i < Math.min(8, ch.souvenirs.size()); i++) { var q = ch.souvenirs.get(i); souvenir(m, p, i, ch.cle(q.id()), "Un par jour, à la fin du donjon."); }
        souvenir(m, p, 8, ch.cle(Chapitre.TROPHEE), "Va au bout du chapitre.");
        long gain = pl.gain(f); String reprise = f.reprises.get(ch.id);
        m.bouton(0, 4, 6, 1, Material.LIME_DYE, t -> { p.closeInventory(); pl.partir(p); }, dedans ? "Reprendre" : "Partir", dedans ? "Ton groupe t'attend." : reprise != null ? "Tu repars de : " + OR + ch.etapes.get(ch.numero(reprise)).nom : "Avec tout ton groupe.", "Récompense : " + (gain > 0 ? OR + petales(gain) : "le coffre se remplit demain"));
        m.bouton(6, 4, 3, 1, Material.BOOK, null, "Aide", "Suis Kitsu et touche les lanternes :", "c'est là que tu reviens si tu tombes.", "Clique sur Kitsu pour un conseil.", OR + "/aventure quitter" + "</#ffd9a8>" + " pour sortir.");
        m.bas(() -> pl.api.menu(p, "principal")).ouvrir();
    }
    private void souvenir(Page m, Player p, int x, String cle, String comment) {
        var s = pl.souvenirs.tous.get(cle); if (!pl.souvenirs.gagne(p.getUniqueId(), cle)) { m.image(x, 3, Material.GRAY_DYE, 1, null, "Souvenir à trouver", comment); return; }
        m.image(x, 3, Material.valueOf(s.icone()), 1, t -> { if (pl.souvenirs.prendre(p, cle)) p.closeInventory(); }, s.nom(), "À poser sur ton île.", GRIS + "Perdu ? L'ancien disparaît.", CLIC + "le prendre");
    }
    private void inviter(Player p) {
        Page m = pl.api.page(p, new Fond("nuagine:visites", "Inviter", false)); var g = pl.groupe(p); int k = 0;
        for (Player o : Bukkit.getOnlinePlayers()) { if (o == p || g.membres.contains(o.getUniqueId()) || !p.canSee(o)) continue; if (k++ == 36) break; m.suite(m.habiller(m.tete(o.getUniqueId()), brut(o.getName()), CLIC + "inviter"), t -> { p.closeInventory(); pl.inviter(p, o); }); }
        if (k == 0) { non(p, "Personne d'autre n'est connecté."); return; } m.bas(() -> ouvrir(p)).ouvrir();
    }
}
