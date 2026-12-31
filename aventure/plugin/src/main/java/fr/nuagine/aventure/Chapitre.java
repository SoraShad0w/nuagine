package fr.nuagine.aventure;

import com.google.gson.*;
import com.google.gson.annotations.SerializedName;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Un chapitre = un dossier de resources/chapitres : chapitre.json (écrit à la main), reperes.json et blocs.txt.gz (écrits par les outils). Son nom de dossier est son identifiant : il ne change jamais. */
final class Chapitre {
    static final Gson GSON = new Gson();
    record Saison(String nom, List<String> chapitres, int mystere) {}
    private record Aventure(List<Saison> saisons) {}
    /** Identifiant réservé : l'objet de la première fin du chapitre. */
    static final String TROPHEE = "trophee";
    record Secret(String id, String nom, String phrase) {}
    /** Un petit bloc : milieu x, bas y, milieu z, puis taille, en blocs. */
    record Morceau(String bloc, float[] t) {}
    record Souvenir(String id, String nom, String icone, List<Morceau> forme) {}
    /** Cloche entendue à l'aube par ceux qui ont fini le chapitre. */
    record Aube(float note) {}
    record Moment(int t, String dire, String titre, String texte, boolean sonner) {}
    record Fin(String but, String conseil, double[] poste, double[] cloche, List<Moment> scene, int coffre) {}
    /** Ce que toutes les salles ont en commun ; le reste est lu par chaque type de salle. */
    static final class Salle { String id, type, nom, icone, but, accueil, conseil, bravo; @SerializedName("depart-kitsu") double[] departKitsu; int points, lanterne; double[] poste; transient JsonObject tout; }
    static final class Feuillage { int[][] feuilles; double[] piece; }
    static final class Reperes { double[] depart; int[] bornes; int chute; int[][] lanternes; Map<String, int[][]> portes; Feuillage secret; double[][] sonnettes; Map<String, JsonObject> salles; }

    transient String id; String nom, icone; List<String> resume, apres; int zone; Souvenir trophee; Aube aube; Secret secret; List<Souvenir> souvenirs; private JsonArray salles; Fin fin;
    transient List<Salle> etapes; transient Reperes r;

    static List<Saison> saisons() { return lire("aventure.json", Aventure.class).saisons; }
    static Chapitre lire(String id) {
        Chapitre c = lire(id + "/chapitre.json", Chapitre.class); c.id = id; c.r = lire(id + "/reperes.json", Reperes.class); c.etapes = new ArrayList<>(); var vus = new HashSet<String>();
        for (var e : c.salles) { Salle s = GSON.fromJson(e, Salle.class); s.tout = e.getAsJsonObject(); var plus = c.r.salles.get(s.id); if (plus != null) plus.entrySet().forEach(x -> s.tout.add(x.getKey(), x.getValue())); if (!vus.add(s.id)) throw new IllegalStateException("salle en double : " + s.id); if (s.lanterne >= c.r.lanternes.length) throw new IllegalStateException("lanterne inconnue : " + s.id); c.etapes.add(s); }
        if (c.etapes.getLast().points <= 0) throw new IllegalStateException("la dernière salle doit donner des points : " + id);      // c'est elle qui ouvre le coffre
        return c;
    }
    int numero(String salle) { for (int i = 0; i < etapes.size(); i++) if (etapes.get(i).id.equals(salle)) return i; return 0; }
    String cle(String quoi) { return id + "/" + quoi; }
    InputStream blocs() { return ouvrir(id + "/blocs.txt.gz"); }
    private static InputStream ouvrir(String f) { var in = Chapitre.class.getResourceAsStream("/chapitres/" + f); if (in == null) throw new IllegalStateException("fichier manquant : chapitres/" + f); return in; }
    private static <T> T lire(String f, Class<T> t) { try (var r = new InputStreamReader(ouvrir(f), StandardCharsets.UTF_8)) { return GSON.fromJson(r, t); } catch (IOException e) { throw new UncheckedIOException(e); } }
}
