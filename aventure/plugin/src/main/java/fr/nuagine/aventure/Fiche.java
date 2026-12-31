package fr.nuagine.aventure;

import java.time.*;
import java.util.*;

/** Tout ce qu'on retient d'un joueur : une seule ligne en base. Tout est rangé par identifiant de chapitre : en ajouter un ne change rien aux autres, un identifiant inconnu est gardé tel quel. */
final class Fiche {
    String jour = "";
    int reussites, refaits;                             // aujourd'hui, tous chapitres réunis
    Set<String> salles = new HashSet<>();               // « chapitre/salle » déjà payées aujourd'hui
    Map<String, String> reprises = new HashMap<>();     // chapitre -> salle où repartir, le même jour
    Map<String, String> choix = new HashMap<>();        // chapitre -> souvenir choisi, pas encore reçu, le même jour
    Set<String> finis = new LinkedHashSet<>();          // chapitres terminés au moins une fois
    Set<String> souvenirs = new LinkedHashSet<>(), secrets = new LinkedHashSet<>();     // « chapitre/souvenir »

    Map<String, Long> numeros = new HashMap<>();        // numéro du dernier exemplaire pris, par souvenir

    /** Nouveau jour, à l'heure de Paris. */
    Fiche aJour() {
        String d = LocalDate.now(ZoneId.of("Europe/Paris")).toString();
        if (!jour.equals(d)) { jour = d; salles.clear(); reprises.clear(); choix.clear(); reussites = refaits = 0; }
        return this;
    }
}
