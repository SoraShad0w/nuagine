package fr.nuagine.reglages;

import fr.nuagine.api.*;
import fr.nuagine.commun.Reglage;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.plugin.java.JavaPlugin;

/** Menu des réglages. Chaque plugin applique lui-même ceux qui le concernent (voir Reglage). */
public final class NuagineReglages extends JavaPlugin {
    private record Ligne(Reglage r, Material icone, String nom, String detail) {}
    /** Même ordre que dans fonds.py. La sixième seulement si NuagineAmbiance est là. */
    private static final List<Ligne> LIGNES = List.of(
        new Ligne(Reglage.TABLEAU, Material.OAK_SIGN, "Tableau de score", "Les infos à droite de l'écran."),
        new Ligne(Reglage.EVENEMENTS, Material.FIREWORK_ROCKET, "Événements", "Annonces, titres et barre en haut."),
        new Ligne(Reglage.MESSAGES, Material.WRITABLE_BOOK, "Messages privés", "Recevoir les /mp des autres joueurs."),
        new Ligne(Reglage.MENTIONS, Material.BELL, "Son des mentions", "Un son quand on écrit ton pseudo."),
        new Ligne(Reglage.ARRIVEES, Material.OAK_DOOR, "Arrivées et départs", "Voir qui arrive et qui part."),
        new Ligne(Reglage.AMBIANCE, Material.ENDER_EYE, "Ambiances des îles", "Le ciel et les effets choisis par les îles."));
    private static final Fond FOND = new Fond("nuagine_reglages:reglages", "Réglages", false), COMPLET = new Fond("nuagine_reglages:complet", "Réglages", false);
    private Api api;

    @Override public void onEnable() { api = Api.get(); api.brancher(this, "reglages", new Bouton("Réglages", Material.COMPARATOR, p -> List.of("Tableau, messages, sons...", Textes.CLIC + "ouvrir"), this::menu)); }

    private void menu(Player p) {
        boolean ambiance = org.bukkit.Bukkit.getPluginManager().isPluginEnabled("NuagineAmbiance"); Page m = api.page(p, ambiance ? COMPLET : FOND);
        for (int k = 0; k < (ambiance ? 6 : 5); k++) {
            Ligne l = LIGNES.get(k); boolean o = l.r.actif(p); String e = o ? Textes.OUI + "Activé" : Textes.NON + "Désactivé"; Consumer<ClickType> a = c -> { l.r.mettre(p, !l.r.actif(p)); menu(p); };
            boolean bas = k == 5;      // la dernière ligne tient entre Retour et Fermer
            m.bouton(bas ? 1 : 0, k, bas ? 6 : 8, 1, l.icone, a, l.nom, l.detail, e, Textes.CLIC + "changer").icone(bas ? 7 : 8, k, o ? "on" : "off", o ? Material.LIME_DYE : Material.GRAY_DYE, a, l.nom, l.detail, e, Textes.CLIC + "changer");
        }
        m.bas(() -> api.menu(p, "principal")).ouvrir();
    }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { if (s instanceof Player p) menu(p); else s.sendMessage("Commande réservée aux joueurs."); return true; }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) { return List.of(); }
}
