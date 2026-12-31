package fr.nuagine.nuage;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Ce que contient plugins/NuagineNuage/nuage.json. Les gouttes dépensées sont à part, voir Registre. */
final class Etat {
    static final class Donneur {
        String nom = "?"; long vu; String jour = ""; int donJour, points, aAnnoncer;
        int gouttes;                                          // gagnées en tout, dépensées comprises
        int aSignaler;                                        // points donnés, pas encore annoncés aux autres plugins
        Map<Integer, Integer> parEtape = new TreeMap<>();     // étape -> points
        Map<Integer, Integer> cadeaux = new TreeMap<>();      // étape -> paliers déjà reçus
        int points(int e) { return parEtape.getOrDefault(e, 0); }
    }
    long partie;                                              // change quand tout est remis à zéro
    int etape; long debut = System.currentTimeMillis(), bonus;
    double[] avance = new double[3];                          // part remplie de chaque demande, de 0 à 1
    int reves; double reve;                                   // après le dernier vœu : rêves finis, et part du rêve en cours
    Map<UUID, Donneur> donneurs = new LinkedHashMap<>();

    boolean fini() { return etape >= Etape.TOUTES.size(); }
    Etape courante() { return fini() ? Etape.REVE : Etape.TOUTES.get(etape); }
    double total() { double t = 0; for (double x : avance) t += Math.min(1, x); return t / avance.length; }
    /** 0 à 4 : quarts atteints. */
    int palier() { return (int) Math.floor(total() * 4 + 1e-9); }

    static Etat lire(Path f) throws IOException {
        if (!Files.exists(f)) return new Etat();
        Etat e; try { e = new Gson().fromJson(Files.readString(f), Etat.class); } catch (JsonParseException x) { throw new IOException(x); }
        if (e == null || e.avance == null || e.avance.length != 3 || e.donneurs == null) throw new IOException("contenu incomplet");
        return e;
    }
    /** Écrit à côté puis remplace : un arrêt brutal ne laisse jamais un fichier à moitié écrit. */
    static void ecrire(Path f, String json) throws IOException {
        Files.createDirectories(f.getParent()); Path t = f.resolveSibling(f.getFileName() + ".tmp");
        Files.writeString(t, json);
        Files.move(t, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
