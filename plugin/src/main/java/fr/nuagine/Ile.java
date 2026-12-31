package fr.nuagine;

import java.util.*;
import org.bukkit.Location;
import org.bukkit.World;

/** Données d'une île (enregistrées en JSON). */
final class Ile {
    enum Droit { PORTES, BOUTONS, COFFRES, ANIMAUX, OBJETS }
    int id, x, z, taille;
    UUID chef;
    String nomChef, type;
    long creee;
    boolean ouverte = false;
    Map<UUID, String> membres = new LinkedHashMap<>();   // sans le chef
    Set<UUID> bannis = new HashSet<>();
    EnumSet<Droit> droits = EnumSet.of(Droit.PORTES, Droit.BOUTONS);
    long points; int niveau;                              // dernier calcul
    Map<String, Integer> blocs = new LinkedHashMap<>();   // blocs les plus précieux du dernier calcul
    Map<String, Integer> ameliorations = new HashMap<>();
    int amelioration(String k) { return ameliorations.getOrDefault(k, 0); }
    double ax, ay, az; float ayaw;                         // point d'arrivée

    boolean estMembre(UUID u) { return chef.equals(u) || membres.containsKey(u); }
    boolean contient(int bx, int bz) { int d = taille / 2; return bx >= x - d && bx < x + d && bz >= z - d && bz < z + d; }
    Location arrivee(World w) { return new Location(w, ax, ay, az, ayaw, 0); }
    void arrivee(Location l) { ax = l.getX(); ay = l.getY(); az = l.getZ(); ayaw = l.getYaw(); }
    List<UUID> tous() { var l = new ArrayList<UUID>(); l.add(chef); l.addAll(membres.keySet()); return l; }
}
