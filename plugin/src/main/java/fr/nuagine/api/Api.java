package fr.nuagine.api;

import java.util.*;
import java.util.function.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Tout ce qu'un plugin Nuagine peut demander au plugin principal : {@code Api.get()} dans onEnable, avec « depend: [Nuagine] ».
 * Règles : appels depuis le thread principal ; on peut ajouter une méthode ici, jamais en retirer ni en changer une.
 */
public interface Api {
    static Api get() {
        Api a = Bukkit.getServicesManager().load(Api.class);
        if (a == null) throw new IllegalStateException("Nuagine n'est pas démarré."); return a;
    }

    // ---------- monde et îles ----------
    World monde();
    Location spawn();
    /** Île d'un joueur (chef ou membre), ou null. */
    IleInfo ile(UUID joueur);
    /** Île à cet endroit, ou null. */
    IleInfo ileEn(Location l);
    IleInfo ileParId(int id);
    List<IleInfo> iles();
    /** Téléporte un visiteur, si l'île est ouverte pour lui. */
    void visiter(Player p, IleInfo i);

    // ---------- pétales ----------
    long solde(UUID joueur);
    /** Retire n pétales et enregistre les écritures en même temps (tout ou rien). Faux, et rien ne change, si le solde ne suffit pas. */
    boolean depenser(UUID joueur, long n, Ecriture... enPlus);
    /** Ajoute n pétales et enregistre les écritures en même temps. */
    void gagner(UUID joueur, long n, Ecriture... enPlus);
    /** Met un objet dans l'inventaire ; ce qui dépasse tombe aux pieds du joueur, pour lui seul. */
    void ranger(Player p, ItemStack o);

    // ---------- données ----------
    /** Rangement du plugin dans la base de Nuagine : une seule sauvegarde contient tout. */
    Donnees donnees(Plugin pl);

    // ---------- menus ----------
    Page page(Player p, Fond fond, Nombre... nombres);
    /** Avec des nombres foncés, des barres et des mots posés sur les cartes. */
    Page page(Player p, Fond fond, Dessin dessin, Nombre... nombres);
    /** Fond du menu Nuagine ouvert par ce joueur, ou null. */
    Fond ouvert(Player p);
    /** Ouvre un menu de Nuagine : principal, creation, gestion, equipe, visites, boutique, vente, marche. */
    void menu(Player p, String nom);
    /** Demande une confirmation, puis lance « oui ». */
    void confirmer(Player p, String nom, String detail, Runnable oui);
    /**
     * Ajoute un bouton. Clés qui ont une place dessinée : quetes, metiers, classement, cadeau, reglages, nuage (menu principal),
     * niveau, ameliorer, ambiance (menu de l'île ; « ambiance » n'apparaît que si elle est branchée). Toute autre clé apparaît dans le menu « Activités », ouvert depuis le menu principal.
     */
    void brancher(Plugin pl, String cle, Bouton b);
    /** Ajoute une commande « /ile nom ... ». Les arguments ne contiennent pas le nom. */
    void commandeIle(Plugin pl, String nom, BiConsumer<Player, String[]> action);

    // ---------- progression ----------
    /** Signale une action du joueur à tous les plugins (voir {@link ActionEvent}). */
    void action(Player p, String type, int nombre);
    /** Vrai si ce bloc du monde des îles a été posé par un joueur. Suivi pour ce qui rapporte des points : pierres, minerais, bûches, canne à sucre, cactus, melons et citrouilles ; faux pour le reste. */
    boolean pose(org.bukkit.block.Block b);
    /** Donne la valeur actuelle d'un type qui se lit au lieu de se compter (METIER, AMELIORATION...). Appelle aussi action(...) quand elle change. */
    void fournir(Plugin pl, String type, ToIntFunction<UUID> valeur);
    /** Valeur actuelle, vide si aucun plugin ne la fournit. */
    OptionalInt valeur(UUID joueur, String type);
}
