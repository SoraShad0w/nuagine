package fr.nuagine.objets;

import java.util.*;

/** Ce qu'on retient d'un joueur, enregistré en une ligne. */
final class Joueur {
    static final class Fab { String quoi; long debut, fin; }
    String jour = "";                                          // jour des compteurs « recu »
    Map<String, Integer> jauge = new HashMap<>(), recu = new HashMap<>(), du = new HashMap<>();   // par source, par source, par objet
    Set<String> deja = new HashSet<>();                        // sources qui ont déjà donné une fois
    Fab fab;                                                   // fabrication en cours ou prête
    boolean muet;                                              // sans effets
    transient boolean occupe, annonce;                         // retrait en cours d'écriture ; « prêt » déjà annoncé
}
