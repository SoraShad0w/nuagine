package fr.nuagine.api;

/** Une ligne à enregistrer ; voir {@link Donnees#ligne}. */
public record Ecriture(String espace, String cle, String json) {}
