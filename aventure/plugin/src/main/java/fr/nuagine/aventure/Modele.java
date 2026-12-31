package fr.nuagine.aventure;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Lecteur commun des personnages Yunori en plusieurs pièces (spawn, Kitsu, Bouton) : le copier tel quel, seul le « package » change.
 * Il ne crée, ne déplace et ne montre aucune entité : le plugin pose un ItemDisplay par pièce, tous au même endroit, et le confie à {@link #habiller}.
 *
 * Fichier JSON : {taille, pieces, animations: {nom: {ticks, boucle, pas, cles: [{t, poses: {pièce: [décalage en blocs, quaternion x y z w]}}]}}, clin: {pièce: modèle}}.
 * Les poses sont finales, parents compris. « pas » (2 par défaut) : ticks entre deux envois, le jeu de chaque joueur dessine le mouvement entre les deux.
 * « clin », facultatif : modèle aux yeux fermés, montré trois ticks de temps en temps. Toutes les images sont calculées une seule fois, au chargement.
 */
final class Modele {
    private record Cle(float t, Map<String, float[][]> poses) {}
    private record Mouvement(int ticks, boolean boucle, int pas, List<Cle> cles) {}
    private record Lu(float taille, List<String> pieces, Map<String, Mouvement> animations, Map<String, String> clin) {}
    private record Suite(int pas, boolean boucle, Transformation[][] images) {}

    /** Un fichier lu : à garder et à partager entre tous les personnages identiques. */
    static final class Fichier {
        final List<String> pieces; private final Map<String, String> clin; private final Map<String, Suite> suites = new HashMap<>();
        Fichier(InputStream in) throws IOException {
            Lu l; try (var r = new InputStreamReader(in, StandardCharsets.UTF_8)) { l = new Gson().fromJson(r, Lu.class); }
            pieces = List.copyOf(l.pieces); clin = l.clin == null ? Map.of() : l.clin;
            l.animations.forEach((nom, m) -> {
                int pas = m.pas > 0 ? m.pas : 2, n = (m.ticks + pas - 1) / pas; var o = new Transformation[n + 1][];
                for (int i = 0; i <= n; i++) o[i] = image(m, Math.min(i * pas, m.ticks), l.taille);
                suites.put(nom, new Suite(pas, m.boucle, o));
            });
        }
        private Transformation[] image(Mouvement m, float t, float taille) {
            int k = 0; while (k < m.cles.size() - 2 && m.cles.get(k + 1).t <= t) k++;
            Cle a = m.cles.get(k), b = m.cles.get(Math.min(k + 1, m.cles.size() - 1)); float e = b.t > a.t ? Math.clamp((t - a.t) / (b.t - a.t), 0, 1) : 0;
            return pieces.stream().map(p -> {
                float[][] u = a.poses.get(p), v = b.poses.get(p);
                return new Transformation(new Vector3f(u[0]).lerp(new Vector3f(v[0]), e).mul(taille), tour(u[1]).slerp(tour(v[1]), e).normalize(), new Vector3f(taille), new Quaternionf());
            }).toArray(Transformation[]::new);
        }
        private static Quaternionf tour(float[] q) { return new Quaternionf(q[0], q[1], q[2], q[3]); }
    }

    private final Fichier f; private final Function<String, ItemStack> objet; private final ItemDisplay[] poses; private final Transformation[] envoye;
    private String anim, ensuite; private int i, reste, clin, prochain = 40; private boolean yeux;

    /** objet : nom d'un modèle -> objet qui le montre. debut : animation de départ. */
    Modele(Fichier f, Function<String, ItemStack> objet, String debut) {
        this.f = f; this.objet = objet; poses = new ItemDisplay[f.pieces.size()]; envoye = new Transformation[poses.length]; jouer(debut, null);
        for (int k = 0; k < poses.length; k++) envoye[k] = f.suites.get(debut).images[0][k];
    }

    /** Donne à cette entité l'aspect et la pose d'une pièce. À appeler aussi quand elle a dû être reposée. */
    void habiller(String piece, ItemDisplay d) {
        int k = f.pieces.indexOf(piece); poses[k] = d; d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE); d.setItemStack(objet.apply(yeux ? f.clin.getOrDefault(piece, piece) : piece)); d.setTransformation(envoye[k]);
    }

    /** Joue une animation depuis le début, en partant en douceur de la pose actuelle. ensuite : ce qui suit une animation sans boucle ; null : elle reste sur sa dernière image. */
    void jouer(String nom, String ensuite) { if (!f.suites.containsKey(nom)) throw new IllegalArgumentException("Animation inconnue : " + nom); anim = nom; this.ensuite = ensuite; i = -1; reste = 0; }
    /** Animation en cours. */
    String anim() { return anim; }
    /** Vrai quand une animation sans boucle est arrivée à sa dernière image. */
    boolean fini() { Suite s = f.suites.get(anim); return !s.boucle && i == s.images.length - 1 && reste <= 0; }

    /** À appeler à chaque tick, seulement quand quelqu'un regarde : sans appel, le personnage attend sans rien coûter. */
    void tick() {
        if (!f.clin.isEmpty()) {
            if (yeux && --clin <= 0) yeux(false);
            else if (!yeux && --prochain <= 0) { yeux(true); clin = 3; var r = ThreadLocalRandom.current(); prochain = r.nextInt(5) == 0 ? 5 : r.nextInt(50, 130); }
        }
        if (--reste > 0) return;
        Suite s = f.suites.get(anim);
        if (i == s.images.length - 1) { if (s.boucle) i = 0; else if (ensuite == null) return; else { jouer(ensuite, null); s = f.suites.get(anim); } }
        reste = s.pas; montrer(s.images[++i], s.pas + 1);   // un tick de plus que l'écart : le mouvement ne s'arrête jamais entre deux images
    }
    private void montrer(Transformation[] o, int duree) {
        for (int k = 0; k < poses.length; k++) {
            if (o[k].equals(envoye[k])) continue;
            envoye[k] = o[k]; ItemDisplay d = poses[k]; if (d == null) continue;
            d.setInterpolationDelay(0); d.setInterpolationDuration(duree); d.setTransformation(o[k]);
        }
    }
    private void yeux(boolean fermes) { yeux = fermes; f.clin.forEach((p, m) -> { ItemDisplay d = poses[f.pieces.indexOf(p)]; if (d != null) d.setItemStack(objet.apply(fermes ? m : p)); }); }
}
