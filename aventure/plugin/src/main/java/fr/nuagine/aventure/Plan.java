package fr.nuagine.aventure;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Repères du chapitre 1, écrits par outils/exporter.py. Coordonnées de la première copie. */
final class Plan {
    int[][] lanternes, carillons, secret, cloches; Map<String, int[][]> portes; double[][] puits, brumes, souvenirs, sonnettes; double[] veilleur, depart; int chute; float taille; Map<String, double[]> pieces;
    static Plan lire(Class<?> c) { return lire(c, "/chapitre1.json", Plan.class); }
    static <T> T lire(Class<?> c, String f, Class<T> t) { try (var r = new InputStreamReader(c.getResourceAsStream(f), StandardCharsets.UTF_8)) { return new Gson().fromJson(r, t); } catch (IOException e) { throw new UncheckedIOException(e); } }
}
