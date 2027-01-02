package fr.nuagine.arbre;

/** L'arbre d'une île, tel qu'enregistré. Les offrandes ont leurs propres lignes ({@link Offrandes}). */
final class Arbre {
    static final String[] NOMS = {"Pousse", "Tige", "Arbrisseau", "Jeune arbre", "Bel arbre", "Grand arbre", "Arbre-cœur"};
    /** Bloc où il est planté, et direction (en degrés) où se tient l'esprit. */
    int x, y, z; float cote;
    int age = 1;
    /** Âge choisi pour l'affichage, 0 = le vrai. */
    int taille;
    /** Derniers niveaux connus des branches, dans l'ordre de {@link Branche}. */
    int[] niveaux = new int[Branche.values().length];
    String prenom = "Bouton";
    /** Fois où il a grandi grâce aux offrandes : les dons d'avant ne comptent plus. */
    int tour;
    /** Joueurs actifs quand cet âge a commencé, 4 au plus : les deux derniers âges demandent plus à une équipe. */
    int equipe = 1;
    /** Dernier déplacement. */
    long deplace;

    int affiche() { return taille == 0 ? age : Math.min(taille, age); }
    String nom() { return nom(age); }
    static String nom(int age) { return NOMS[age - 1]; }
}
