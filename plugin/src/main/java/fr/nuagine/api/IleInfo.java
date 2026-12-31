package fr.nuagine.api;

import java.util.*;

/** Une île. Les réglages modifiés ici sont enregistrés par Nuagine. */
public interface IleInfo {
    int id();
    UUID chef();
    String nomChef();
    /** Chef compris. */
    List<UUID> joueurs();
    boolean estMembre(UUID joueur);
    boolean ouverte();
    /** Faux pendant les quelques instants de sa création. */
    boolean prete();
    /** Faux dès que l'île a été supprimée. */
    boolean existe();

    int centreX();
    int centreZ();
    /** Côté de la zone, en blocs. */
    int taille();
    /** Agrandit la zone (jamais plus que ile.taille-max, jamais plus petit qu'avant). */
    void agrandir(int taille);

    /** Nombre de personnes permises, chef compris. */
    int membresMax();
    void membresMax(int n);

    int niveau();
    /** Change le niveau affiché partout, et signale l'action NIVEAU aux membres connectés. */
    void niveau(int n);

    /** Message à tous les membres connectés ; %s = valeur en texte brut. */
    void annoncer(String texte, Object... valeurs);
}
