package fr.nuagine.evenements;


/** Un événement en cours. Une seule instance vit à la fois. */
abstract class Evenement {
    final String nom; final long fin;
    Evenement(String nom, long fin) { this.nom = nom; this.fin = fin; }
    /** Annonce du début, en une phrase. */
    abstract String regle();
    /** Appelé quatre fois par seconde. */
    abstract void battre(int n);
    /** Un joueur se déconnecte ; ses points restent. */
    void partir(java.util.UUID u) {}
    /** Donne les gains et range tout. */
    abstract void terminer();
}
