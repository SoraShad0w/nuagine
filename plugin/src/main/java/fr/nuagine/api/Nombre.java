package fr.nuagine.api;

/** Nombre écrit dans le fond, aligné à droite sur x (177 = bord droit). Hauteur : 0 = solde, 1 = première ligne, 2 = troisième, 3 = deuxième, 4 = cinquième. */
public record Nombre(int hauteur, int x, long valeur, boolean petales) {
    public Nombre(int hauteur, int x, long valeur) { this(hauteur, x, valeur, true); }
}
