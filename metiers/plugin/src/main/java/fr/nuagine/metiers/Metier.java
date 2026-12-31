package fr.nuagine.metiers;

import java.util.*;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

/** Les métiers et leur courbe de niveaux. L'ordre est celui des cartes dessinées dans fonds.py ; le nom en majuscules sert dans les sauvegardes. */
enum Metier {
    MINEUR("Mineur", Material.DIAMOND_PICKAXE, "Casse de la pierre et des minerais."), BUCHERON("Bûcheron", Material.DIAMOND_AXE, "Coupe des arbres."), FERMIER("Fermier", Material.WHEAT, "Récolte des cultures mûres."),
    ELEVEUR("Éleveur", Material.SHEARS, "Élève, tonds et chasse les animaux."), CHASSEUR("Chasseur", Material.DIAMOND_SWORD, "Bats des monstres."), PECHEUR("Pêcheur", Material.FISHING_ROD, "Pêche dans l'eau."), AVENTURIER("Aventurier", Material.LANTERN, "Explore les sanctuaires.");
    final String nom, detail; final Material icone;
    Metier(String n, Material i, String d) { nom = n; icone = i; detail = d; }
    /** Les métiers proposés : l'Aventurier attend le plugin Aventure. */
    static List<Metier> ouverts() { return Arrays.stream(values()).filter(m -> m != AVENTURIER || org.bukkit.Bukkit.getPluginManager().isPluginEnabled("NuagineAventure")).toList(); }
    static Metier de(String s) { for (Metier m : values()) if (m.name().equalsIgnoreCase(s) || m.nom.equalsIgnoreCase(s)) return m; return null; }

    // ---------- réglages (config.yml) ----------
    static int MAX = 200;
    /** Points à avoir en tout pour être à chaque niveau. */
    private static long[] totaux = {0, 0};
    /** Chances de butin doublé au dernier niveau, en pourcentage. */
    private static double butin = 10;
    private static long primeParNiveau = 25, primeMax = 250;
    /** Ce que rapporte chaque action est multiplié par ce nombre. */
    double fois = 1;

    static void regler(ConfigurationSection y) {
        MAX = Math.clamp(y.getInt("niveau-max", 200), 2, 999); butin = Math.clamp(y.getDouble("butin-double", 10), 0, 100);
        primeParNiveau = Math.max(0, y.getLong("prime.par-niveau", 25)); primeMax = Math.max(0, y.getLong("prime.maximum", 250));
        double debut = Math.max(1, y.getDouble("courbe.debut", 24)), puissance = Math.clamp(y.getDouble("courbe.puissance", 1.5), 0, 3); int bascule = Math.max(1, y.getInt("courbe.bascule", 25));
        long base = Math.max(1, y.getLong("courbe.base", 3000)), pas = Math.max(0, y.getLong("courbe.pas", 45));
        totaux = new long[MAX + 1]; for (int n = 1; n < MAX; n++) totaux[n + 1] = totaux[n] + (n <= bascule ? Math.round(debut * Math.pow(n, puissance)) : base + pas * (n - bascule));
        for (Metier m : values()) m.fois = Math.clamp(y.getDouble("points." + m.name().toLowerCase(Locale.ROOT)), 0, 100);      // absent d'un ancien fichier : valeur du fichier d'origine
    }

    /** Points pour passer du niveau n (plus petit que le maximum) au suivant. */
    static long cout(int n) { return totaux[n + 1] - totaux[n]; }
    /** « de Mineur », « d'Éleveur ». */
    String de() { return ("AÉ".indexOf(nom.charAt(0)) >= 0 ? "d'" : "de ") + nom; }
    static int niveau(long xp) { int i = Arrays.binarySearch(totaux, 1, MAX + 1, xp); return i >= 0 ? i : -i - 2; }
    /** Points déjà gagnés dans le niveau actuel. */
    static long reste(long xp) { return xp - totaux[niveau(xp)]; }
    /** Part du niveau actuel déjà faite, de 0 à 1. */
    static double part(long xp) { int n = niveau(xp); return n >= MAX ? 1 : (double) reste(xp) / cout(n); }
    static double chance(int niveau) { return Math.round(10 * butin * Math.sqrt((double) niveau / MAX)) / 10.0; }
    /** Pétales offerts en atteignant ce niveau. */
    static long prime(int niveau) { return Math.min(niveau * primeParNiveau, primeMax); }
}
