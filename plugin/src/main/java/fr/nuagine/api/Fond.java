package fr.nuagine.api;

/**
 * Fond d'un menu. « cle » = « espace:menu », tel qu'écrit par fonds.py dans le pack.zip du plugin.
 * « titre » est montré aux joueurs sans le pack. « solde » écrit les pétales du joueur en bas (dessiner aussi « solde » dans fonds.py).
 */
public record Fond(String cle, String titre, boolean solde) {}
