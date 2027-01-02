package fr.nuagine.api;

import org.bukkit.entity.Player;

/**
 * Améliorations d'île, fournies par NuagineAmeliorations, seul maître des prix, des achats et des effets. Voir {@link Api#ameliorations()}.
 * Clés : zone, equipe, generateur, cultures.
 */
public interface Ameliorations {
    /** Paliers achetés, 0 si rien ; marche même si l'équipe est hors ligne. Peut dépasser maximum() si des paliers ont été retirés du réglage. */
    int niveau(int ile, String cle);
    /** Nombre de paliers, 0 si la clé est inconnue. */
    int maximum(String cle);
    /** Effet, prix et niveau d'île demandé, prêts pour une infobulle. Vide si le joueur n'a pas d'île ou si la clé est inconnue. */
    String[] details(Player p, String cle);
    /**
     * Vérifie, demande confirmation, achète. « retour » est lancé une seule fois, si le joueur est encore là : après l'achat enregistré,
     * après un refus (déjà expliqué au joueur) ou après « Annuler ». Il ne l'est pas si le joueur ferme lui-même la fenêtre.
     */
    void proposer(Player p, String cle, Runnable retour);
}
