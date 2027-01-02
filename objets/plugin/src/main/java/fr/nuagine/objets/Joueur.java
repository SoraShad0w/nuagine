package fr.nuagine.objets;

import java.util.*;

/** Ce qu'on retient d'un joueur : une ligne pour ses compteurs, une autre pour sa fabrication. */
final class Joueur {
    static final class Fab { String quoi; long debut, fin; transient boolean attente; }      // attente : pas encore validée par une sauvegarde du monde
    String jour = "", semaine = "";                            // jour des compteurs « recu » et « matin », semaine de « hebdo »
    Map<String, Integer> jauge = new HashMap<>(), recu = new HashMap<>(), du = new HashMap<>();   // par source, par source, par objet à livrer
    Map<String, Integer> matin = new HashMap<>(), hebdo = new HashMap<>();                        // reçu aujourd'hui par matière ; cette semaine par source et matière
    Set<String> deja = new HashSet<>();                        // sources qui ont déjà donné une fois
    boolean muet;                                              // sans effets
    transient Fab fab;                                         // en cours ou prête ; ligne à part
    transient boolean occupe, annonce, plein;                         // écriture en cours ; « prêt » et « inventaire plein » déjà annoncés
}
