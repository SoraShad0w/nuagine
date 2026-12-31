package fr.nuagine.metiers;

import org.bukkit.Material;

/** Les métiers et leur courbe de niveaux. L'ordre est celui des cartes dessinées dans fonds.py ; le nom en majuscules sert dans les sauvegardes. */
enum Metier {
    MINEUR("Mineur", Material.DIAMOND_PICKAXE, "Casse de la pierre et des minerais."), BUCHERON("Bûcheron", Material.DIAMOND_AXE, "Coupe des arbres."), FERMIER("Fermier", Material.WHEAT, "Récolte des cultures mûres."),
    ELEVEUR("Éleveur", Material.SHEARS, "Élève, tonds et chasse les animaux."), CHASSEUR("Chasseur", Material.DIAMOND_SWORD, "Bats des monstres."), PECHEUR("Pêcheur", Material.FISHING_ROD, "Pêche dans l'eau.");
    static final int MAX = 50;
    final String nom, detail; final Material icone;
    Metier(String n, Material i, String d) { nom = n; icone = i; detail = d; }
    static Metier de(String s) { for (Metier m : values()) if (m.name().equalsIgnoreCase(s) || m.nom.equalsIgnoreCase(s)) return m; return null; }

    /** Points pour passer du niveau n au suivant. */
    static long cout(int n) { return Math.round(50 * Math.pow(n, 1.5)); }
    static int niveau(long xp) { int n = 1; while (n < MAX && xp >= cout(n)) xp -= cout(n++); return n; }
    /** Points déjà gagnés dans le niveau actuel. */
    static long reste(long xp) { int n = 1; while (n < MAX && xp >= cout(n)) xp -= cout(n++); return xp; }
    /** Chances de butin doublé au dernier niveau, en pourcentage (config.yml). */
    static double maximum = 10;
    static double chance(int niveau) { return Math.round(maximum * niveau / MAX * 100) / 100.0; }
    /** Pétales offerts en atteignant ce niveau. */
    static long prime(int niveau) { return niveau * 25L; }
}
