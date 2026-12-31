package fr.nuagine.arbre;

import org.bukkit.Material;

/** Les sept envies : une par métier, plus les pétales. c, l = coin de la carte dans le menu. */
enum Envie {
    MINEUR("Mineur", Material.COAL, 0, 0), BUCHERON("Bûcheron", Material.CHERRY_LOG, 3, 0), FERMIER("Fermier", Material.WHEAT, 6, 0), ELEVEUR("Éleveur", Material.WHITE_WOOL, 0, 2),
    CHASSEUR("Chasseur", Material.BONE, 3, 2), PECHEUR("Pêcheur", Material.COD, 6, 2), PETALES("Des pétales", Material.PINK_PETALS, 5, 4);
    final String nom, cle = name().toLowerCase(java.util.Locale.ROOT); final Material icone; final int c, l;
    Envie(String nom, Material icone, int c, int l) { this.nom = nom; this.icone = icone; this.c = c; this.l = l; }
}
