package fr.nuagine;

import java.sql.*;
import java.time.*;
import java.util.*;

/**
 * Prix de la boutique au fil de la journée : chaque île vend une première tranche au prix normal, puis les prix baissent (config.yml, economie.limite).
 * Le total vendu se compte par île et par joueur, et c'est le plus grand des deux qui sert : changer d'île ne remet rien à zéro.
 */
final class Limite {
    private static final String ESPACE = "Nuagine:ventes";
    private record Vendu(long jour, long brut) {}
    private final Nuagine pl; private final Map<String, Vendu> vendus = new HashMap<>();

    Limite(Nuagine pl) throws SQLException {
        this.pl = pl;
        try (Statement s = pl.iles.db.createStatement(); ResultSet r = s.executeQuery("SELECT cle,json FROM donnees WHERE espace='" + ESPACE + "'")) {
            while (r.next()) { String[] m = r.getString(2).replaceAll("[^0-9,]", "").split(","); vendus.put(r.getString(1), new Vendu(Long.parseLong(m[0]), Long.parseLong(m[1]))); }
        }
    }

    /** Le jour change à minuit, heure de Paris. */
    private static long jour() { return LocalDate.now(ZoneId.of("Europe/Paris")).toEpochDay(); }
    private long lire(String cle) { var v = vendus.get(cle); return v == null || v.jour != jour() ? 0 : v.brut; }
    private long cfg(String c) { return Math.max(0, pl.getConfig().getLong("economie.limite." + c)); }
    boolean active() { return pl.getConfig().getBoolean("economie.limite.actif"); }

    /** Ce que ce joueur et son île ont déjà vendu aujourd'hui, au prix normal. */
    long vendu(UUID u) { Ile i = pl.iles.de(u); return Math.max(lire("" + u), i == null ? 0 : lire("ile" + i.id)); }
    /** Première tranche : tant de pétales, et davantage pour chaque coéquipier assez ancien qui a vraiment joué aujourd'hui. */
    long quota(UUID u) {
        long n = 0; Ile i = pl.iles.de(u);
        if (i != null) for (UUID x : i.tous()) if (!x.equals(u) && System.currentTimeMillis() - i.depuis(x) >= cfg("anciennete") * 86_400_000L && pl.api.valeur(x, "METIER_JOUR").orElse(0) >= cfg("metier")) n++;
        return cfg("base") + n * cfg("par-equipier");
    }
    /** Pétales versés pour les « brut » premiers pétales de la journée. Une vente vaut la différence entre deux totaux : la couper en morceaux ne change donc rien. */
    private long total(long brut, long quota) {
        long a = Math.min(brut, quota), b = Math.min(brut - a, quota / 2); return (100 * a + Math.min(100, cfg("suite")) * b + Math.min(100, cfg("fin")) * (brut - a - b)) / 100;
    }
    /** Pétales vraiment versés pour une vente qui vaut « brut » au prix normal. Ne change rien. */
    long paye(UUID u, long brut) { if (!active()) return brut; long v = vendu(u), q = quota(u); return total(v + brut, q) - total(v, q); }
    /** Compte la vente et rend les lignes, à enregistrer avec les pétales. */
    List<String[]> noter(UUID u, long brut) {
        var l = new ArrayList<String[]>(); Ile i = pl.iles.de(u); long j = jour();
        for (String c : i == null ? List.of("" + u) : List.of("" + u, "ile" + i.id)) { var v = new Vendu(j, lire(c) + brut); vendus.put(c, v); l.add(new String[]{"INSERT OR REPLACE INTO donnees(espace,cle,json) VALUES(?,?,?)", ESPACE, c, "[" + j + "," + v.brut + "]"}); }
        return l;
    }
    /** Explication pour les menus, ou null si la limite est coupée. */
    String detail(UUID u) {
        if (!active()) return null; long v = vendu(u), q = quota(u);
        return v < q ? "Au prix normal : encore " + Economie.f(q - v) : "<#e8cdd6>Prix réduits à " + (v < q + q / 2 ? cfg("suite") : cfg("fin")) + " % jusqu'à minuit";
    }
}
