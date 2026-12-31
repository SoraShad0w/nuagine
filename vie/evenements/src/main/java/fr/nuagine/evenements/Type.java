package fr.nuagine.evenements;

import java.util.Set;

/** Les événements possibles. « actions » : ce qui rapporte un point dans un concours. */
enum Type {
    PECHE("Concours de pêche", "prise(s)", "Pêche le plus de prises possible", "PECHE"),
    RECOLTE("Concours de récolte", "culture(s)", "Récolte le plus de cultures mûres", "RECOLTE"),
    MINE("Concours de mine", "bloc(s)", "Mine le plus de pierre et de minerais", "MINER"),
    BOIS("Concours de bûcherons", "bûche(s)", "Coupe le plus de bûches", "BOIS"),
    PLUIE("Pluie de pétales", "fleur(s)", "Ramasse les fleurs qui tombent au spawn");
    final String nom, unite, regle; final Set<String> actions;
    Type(String nom, String unite, String regle, String... a) { this.nom = nom; this.unite = unite; this.regle = regle; actions = Set.of(a); }
}
