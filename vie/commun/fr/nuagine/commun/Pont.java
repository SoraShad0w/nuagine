package fr.nuagine.commun;

import java.util.*;

/** Seul endroit qui parle à Nuagine. Provisoire : valeurs vides en attendant l'API. */
public final class Pont {
    private Pont() {}
    public static int niveau(UUID u) { return -1; }
    public static int rang(UUID u) { return 0; }
    public static long solde(UUID u) { return 0; }
    public static String f(long n) { return String.format(Locale.ROOT, "%,d", n).replace(',', ' ') + " \u273F"; }
}
