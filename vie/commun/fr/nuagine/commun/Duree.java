package fr.nuagine.commun;

/** Durée lisible : « 2 j 3 h », « 5 h 12 min », « 4 min 05 s ». */
public final class Duree {
    private Duree() {}
    public static String de(long ms) {
        long s = Math.max(0, (ms + 999) / 1000), m = s / 60, h = m / 60;
        return h >= 24 ? h / 24 + " j " + h % 24 + " h" : h > 0 ? h + " h " + m % 60 + " min" : m > 0 ? m + " min" + (m < 10 && s % 60 > 0 ? String.format(" %02d s", s % 60) : "") : s + " s";
    }
}
