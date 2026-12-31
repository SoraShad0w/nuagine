package fr.nuagine.nuage;

import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.Test;

class WeekEndTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris"), TOKYO = ZoneId.of("Asia/Tokyo");
    private static long a(String date, ZoneId z) { return LocalDateTime.parse(date).atZone(z).toInstant().toEpochMilli(); }
    private static boolean d(String date, ZoneId z, long age) { long m = a(date, z); return NuagineNuage.double_(m - age, m, 7, z); }
    private static final long VIEUX = 8 * 86_400_000L;

    @Test void bornesDuWeekEnd() {
        for (ZoneId z : new ZoneId[]{PARIS, TOKYO}) {
            assertFalse(d("2027-01-01T23:59:59", z, VIEUX)); assertTrue(d("2027-01-02T00:00:00", z, VIEUX));
            assertTrue(d("2027-01-03T23:59:59", z, VIEUX)); assertFalse(d("2027-01-04T00:00:00", z, VIEUX));
        }
    }
    @Test void leFuseauCompte() { long m = a("2027-01-02T00:30:00", PARIS); assertTrue(NuagineNuage.double_(m - VIEUX, m, 7, PARIS)); assertFalse(NuagineNuage.double_(m - VIEUX, m, 7, ZoneId.of("UTC"))); }
    @Test void changementDHeure() { assertTrue(d("2027-03-28T23:59:59", PARIS, VIEUX)); assertFalse(d("2027-03-29T00:00:00", PARIS, VIEUX)); assertTrue(d("2027-10-31T23:59:59", PARIS, VIEUX)); assertFalse(d("2027-11-01T00:00:00", PARIS, VIEUX)); }
    @Test void seulementApresSeptJours() { long s = 7 * 86_400_000L; assertFalse(d("2027-01-02T12:00:00", PARIS, s)); assertTrue(d("2027-01-02T12:00:00", PARIS, s + 1)); }
}
