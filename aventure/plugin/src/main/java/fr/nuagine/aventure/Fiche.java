package fr.nuagine.aventure;

import java.time.*;
import java.time.temporal.IsoFields;
import java.util.*;

/** Tout ce qu'on retient d'un joueur : une seule ligne en base, écrite en entier ou pas du tout. */
final class Fiche {
    String jour = "", semaine = "";
    Set<String> salles = new HashSet<>();              // salles déjà payées aujourd'hui
    int reussites, refaits, reprise, cristauxSemaine;  // reprise : salle où repartir le même jour, 0 = au début
    boolean fini, oreille;                             // chapitre terminé au moins une fois ; passage secret trouvé
    int eclats, cristaux; Set<Integer> souvenirs = new TreeSet<>();

    /** Nouveau jour, à l'heure de Paris. */
    Fiche aJour() {
        LocalDate d = LocalDate.now(ZoneId.of("Europe/Paris")); String s = d.get(IsoFields.WEEK_BASED_YEAR) + "-" + d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        if (!jour.equals(d.toString())) { jour = d.toString(); salles.clear(); reussites = refaits = reprise = 0; }
        if (!semaine.equals(s)) { semaine = s; cristauxSemaine = 0; }
        return this;
    }
}
