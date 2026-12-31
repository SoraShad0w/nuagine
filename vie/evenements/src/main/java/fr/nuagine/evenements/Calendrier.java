package fr.nuagine.evenements;

import java.time.*;
import java.util.*;

/** Rendez-vous de la semaine. */
final class Calendrier {
    record Prevu(Type type, ZonedDateTime debut) { long ms() { return debut.toInstant().toEpochMilli(); } }
    private record Creneau(DayOfWeek jour, LocalTime heure, Type type) {}
    private static final List<String> JOURS = List.of("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche");
    private final ZoneId fuseau; private final List<Creneau> creneaux = new ArrayList<>(); final List<String> ignores = new ArrayList<>();

    Calendrier(ZoneId f, List<String> lignes) {
        fuseau = f;
        for (String s : lignes) try {
            String[] m = s.trim().toLowerCase(Locale.ROOT).split("\\s+"); LocalTime h = LocalTime.parse(m[1].length() == 4 ? "0" + m[1] : m[1]); Type t = Type.valueOf(m[2].toUpperCase(Locale.ROOT));
            if (m[0].equals("chaque-jour")) for (DayOfWeek j : DayOfWeek.values()) creneaux.add(new Creneau(j, h, t)); else { int j = JOURS.indexOf(m[0]); if (j < 0) throw new IllegalArgumentException(); creneaux.add(new Creneau(DayOfWeek.of(j + 1), h, t)); }
        } catch (RuntimeException e) { ignores.add(s); }
    }
    /** Les n prochains rendez-vous strictement après cet instant. */
    List<Prevu> suivants(Instant apres, int n) {
        var l = new ArrayList<Prevu>(); LocalDate d = apres.atZone(fuseau).toLocalDate();
        for (int k = 0; k <= 7 * (n + 1) && l.size() < n; k++, d = d.plusDays(1)) {
            LocalDate j = d; creneaux.stream().filter(c -> c.jour == j.getDayOfWeek()).map(c -> new Prevu(c.type, ZonedDateTime.of(j, c.heure, fuseau))).filter(p -> p.debut.toInstant().isAfter(apres)).sorted(Comparator.comparing(Prevu::debut)).forEach(l::add);
        }
        return l.subList(0, Math.min(n, l.size()));
    }
    String quand(Prevu p) {
        LocalDate a = LocalDate.now(fuseau), d = p.debut.toLocalDate(); String h = p.debut.getHour() + "h" + (p.debut.getMinute() == 0 ? "" : String.format("%02d", p.debut.getMinute()));
        return (d.equals(a) ? "aujourd'hui" : d.equals(a.plusDays(1)) ? "demain" : JOURS.get(d.getDayOfWeek().getValue() - 1)) + " " + h;
    }
}
