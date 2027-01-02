package fr.nuagine.arbre;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Lit arbre.json, écrit par modeles/arbre.py. Chaque pièce est une bûche ou des feuilles de cerisier : le pack leur donne leur vraie forme. */
final class Modeles {
    record Piece(String objet, String modele, float[] centre, float[] echelle) {}
    private record Lu(int[] hauteurs, double[] rayons, Map<String, Map<String, Piece>> ages, Map<String, Map<String, Piece>> bouton) {}
    private final Lu lu; private final Map<String, ItemStack> objets = new HashMap<>();

    Modeles(InputStream in) throws IOException { try (var r = new InputStreamReader(in, StandardCharsets.UTF_8)) { lu = new Gson().fromJson(r, Lu.class); } }

    int hauteur(int age) { return lu.hauteurs[age - 1]; }
    /** Place prise autour du tronc par le plus grand arbre possible. */
    double rayon() { return lu.rayons[6]; }
    double rayon(int age) { return lu.rayons[age - 1]; }
    /** nom de pièce -> modèle, pour cet âge et ces branches. */
    Map<String, Piece> arbre(int age, int[] niveaux) {
        var tous = lu.ages.get("" + age); var o = new LinkedHashMap<String, Piece>();
        for (String s : List.of("tronc", "coeur")) if (tous.containsKey(s)) o.put(s, tous.get(s));
        if (age >= 3) for (Branche b : Branche.values()) o.put(b.modele, tous.get(b.modele + "_" + Math.clamp(niveaux[b.ordinal()], 0, b.dessines)));
        return o;
    }
    /** Allure 1 à 3 de l'esprit. */
    Map<String, Piece> esprit(int allure) { return lu.bouton.get("" + allure); }

    ItemStack objet(Piece m) {
        return objets.computeIfAbsent(m.modele, k -> { var i = new ItemStack(Material.matchMaterial(m.objet)); i.editMeta(x -> { var c = x.getCustomModelDataComponent(); c.setStrings(List.of(k)); x.setCustomModelDataComponent(c); }); return i; });
    }
    /** La pièce agrandie k fois autour du point (0, pivot, 0). */
    static Transformation taille(Piece m, float k, float pivot) {
        return new Transformation(new Vector3f(m.centre[0] * k, pivot + (m.centre[1] - pivot) * k, m.centre[2] * k), new Quaternionf(), new Vector3f(m.echelle).mul(k), new Quaternionf());
    }
    /** La pièce tournée de r autour de « pivot », puis tout l'ensemble tourné de « tour » et décalé. */
    static Transformation pose(Piece m, Vector3f pivot, Quaternionf r, Quaternionf tour, float haut, float hauteurs) {
        var q = new Quaternionf(tour).mul(r); var c = new Vector3f(m.centre).sub(pivot).rotate(r).add(pivot).rotate(tour).add(0, haut, 0);
        return new Transformation(c, q, new Vector3f(m.echelle[0], m.echelle[1] * hauteurs, m.echelle[2]), new Quaternionf());
    }
    static void glisser(ItemDisplay d, Transformation t, int ticks) { if (t.equals(d.getTransformation())) return; d.setInterpolationDelay(0); d.setInterpolationDuration(ticks); d.setTransformation(t); }
}
