package fr.nuagine.arbre;

import org.bukkit.Material;

/** Les quatre branches. cle = nom de l'amélioration dans NuagineAmeliorations ; modele = nom de la pièce ; c, l = coin de sa carte dans le menu. */
enum Branche {
    ZONE("zone", "zone", "Zone", 5, Material.GRASS_BLOCK, 0, 0), EQUIPE("equipe", "equipe", "Équipe", 4, Material.PLAYER_HEAD, 0, 2),
    MINERAIS("generateur", "minerais", "Minerais", 5, Material.DIAMOND_ORE, 7, 0), CULTURES("cultures", "cultures", "Cultures", 4, Material.WHEAT, 7, 2);
    final String cle, modele, nom; final int dessines, c, l; final Material icone;
    /** dessines : niveaux qui ont un modèle. */
    Branche(String cle, String modele, String nom, int dessines, Material icone, int c, int l) { this.cle = cle; this.modele = modele; this.nom = nom; this.dessines = dessines; this.icone = icone; this.c = c; this.l = l; }
}
