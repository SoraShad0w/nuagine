package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Une page par situation : ce qu'on peut faire se lit sans survol. */
final class MenuObjets {
    private final Jeu jeu; MenuObjets(Jeu jeu) { this.jeu = jeu; }
    private static Fond fond(String n) { return new Fond("nuagine_objets:" + n, "Forge de l'aube", true); }

    void ouvrir(Player p) { IleInfo i = jeu.api.ile(p.getUniqueId()); var j = jeu.de(p.getUniqueId()); if (!j.du.isEmpty()) jeu.livrer(p.getUniqueId()); ouvrir(p, j.fab != null ? j.fab.quoi : i != null && jeu.forge.posee(i.id()) ? "pioche" : "forge"); }

    private void ouvrir(Player p, String quoi) {
        UUID u = p.getUniqueId(); var j = jeu.de(u); IleInfo i = jeu.api.ile(u); boolean posee = i != null && jeu.forge.posee(i.id()); Page m; ItemStack o = jeu.objets.creer(quoi, 1);
        if (j.fab != null && j.fab.quoi.equals(quoi) && Jeu.prete(j)) {
            m = jeu.api.page(p, fond("pret")); m.bouton(3, 3, 6, 1, Material.LIME_DYE, c -> { p.closeInventory(); jeu.retirer(p); }, "Récupérer", OUI + "Ton objet est prêt.", CLIC + "le prendre");
        } else if (j.fab != null && j.fab.quoi.equals(quoi)) {
            long t = System.currentTimeMillis(), r = Math.max(1, (j.fab.fin - t + 59_999) / 60_000); m = jeu.api.page(p, fond("cours"), new Nombre(2, 172, r, false));
            m.barre(3, 1, 6, (double) (t - j.fab.debut) / Math.max(1, j.fab.fin - j.fab.debut), null, "En fabrication", "Encore " + r + " min").bouton(3, 3, 6, 1, Material.CLOCK, c -> ouvrir(p, quoi), "Actualiser", "Encore " + r + " min.", "Ça avance même si tu te déconnectes.", CLIC + "voir où ça en est");
        } else if (quoi.equals("forge") && posee) {
            boolean chef = i.chef().equals(u); m = jeu.api.page(p, fond("posee"));
            m.bouton(3, 3, 6, 1, Material.CHEST, c -> { if (!chef) { non(p, "Seul le chef de l'île peut ranger la Forge."); return; } if (!jeu.permis(p)) return; p.closeInventory(); String r = jeu.forge.ranger(i.id()); if (r == null) ok(p, "Forge rangée : pose-la où tu veux sur ton île."); else non(p, "%s", r); }, "Ranger la Forge", "Elle revient dans l'inventaire du chef.", "Les fabrications en cours continuent.", chef ? CLIC + "ranger" : NON + "Réservé au chef de l'île");
        } else {
            var r = jeu.recette(quoi); String non = jeu.empeche(p, r); boolean forge = quoi.equals("forge"); m = jeu.api.page(p, fond((forge ? "forge" : "outil") + (non == null ? "" : "_non")), new Nombre(2, 172, forge ? r.prix() : r.minutes(), forge));
            int k = 4; for (var e : r.ilFaut().entrySet()) if (k < 9) { int a = Objets.compter(p, e.getKey()), n = e.getValue(); String l = (a >= n ? OUI : NON) + "Tu en as " + nombre(a) + " sur " + n; boolean nous = Objets.TOUS.contains(e.getKey());
                if (nous) m.poser(k++, 1, m.montrer(jeu.objets.creer(e.getKey(), Math.min(n, 64)), l), null); else { Material x = Material.matchMaterial(e.getKey()); m.image(k++, 1, x, n, null, "<lang:" + x.translationKey() + ">", l); } }
            String prix = !forge ? null : "Prix : " + OR + petales(r.prix()), temps = r.minutes() == 0 ? null : "Durée : " + r.minutes() + " min";
            m.bouton(3, 3, 6, 1, non == null ? Material.LIME_DYE : Material.GRAY_DYE, c -> { p.closeInventory(); jeu.lancer(p, quoi); }, forge ? "Acheter la Forge" : "Fabriquer", prix, temps, non == null ? CLIC + (forge ? "acheter" : "lancer la fabrication") : NON + non);
        }
        m.poser(1, 1, m.montrer(o), null);
        int k = 0; for (String n : List.of("forge", "pioche", "hache", "canne", "houe")) m.poser(k++, 4, m.montrer(jeu.objets.creer(n, 1), CLIC + "voir"), c -> ouvrir(p, n));
        k = 4; for (String n : List.of("eclat", "soie", "petale")) { String[] ou = switch (n) { case "eclat" -> new String[]{"On en trouve en minant la pierre", "et les minerais de ton île."}; case "soie" -> jeu.soiePechee() ? new String[]{"On en trouve en pêchant", "sur ton île."} : new String[]{"Offerte quand tu donnes", "au Grand Nuage."}; default -> new String[]{"1 par quête du jour terminée,", "1 par niveau de métier gagné."}; }; m.poser(k++, 5, m.montrer(jeu.objets.creer(n, 1), ou[0], ou[1], "Tu en as " + OR + nombre(Objets.compter(p, n))), null); }
        m.bouton(5, 4, 4, 1, Material.ANVIL, c -> { jeu.reparer(p); ouvrir(p, quoi); }, "Réparer", "Rend un quart de l'usure.", "Pioche et hache : 1 éclat. Canne et houe : 1 soie.", "Près de la Forge de ton île.", CLIC + "réparer");
        m.icone(2, 5, j.muet ? "off" : "on", j.muet ? Material.GRAY_DYE : Material.LIME_DYE, c -> { jeu.muet(p); ouvrir(p, quoi); }, "Effets et sons", j.muet ? "Coupés pour toi." : "Activés pour toi.", CLIC + (j.muet ? "activer" : "couper"));
        m.bas(() -> jeu.api.menu(p, "activites")).ouvrir();
    }
}
