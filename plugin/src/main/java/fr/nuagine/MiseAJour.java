package fr.nuagine;

import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.jar.JarFile;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Télécharge les plugins publiés dans le dépôt GitHub choisi. Rien n'est remplacé pendant que le serveur tourne :
 * un plugin déjà présent attend dans plugins/update, un nouveau est déposé dans plugins ; les deux se chargent au redémarrage.
 */
final class MiseAJour {
    private static final int MAX = 60 * 1024 * 1024;
    private final Nuagine pl; private final AtomicBoolean encours = new AtomicBoolean();
    MiseAJour(Nuagine pl) { this.pl = pl; }

    void verifier(CommandSender s) {
        String depot = pl.getConfig().getString("maj.depot", ""), test = System.getProperty("nuagine.maj.test");
        if (test == null && depot.isBlank()) { if (s != null) Msg.non(s, "Aucun dépôt choisi (maj.depot dans config.yml)."); return; }
        if (test == null && !depot.matches("[A-Za-z0-9-]+/[A-Za-z0-9._-]+")) { dire(s, false, "maj.depot doit être écrit « compte/depot »."); return; }
        if (!encours.compareAndSet(false, true)) { if (s != null) Msg.non(s, "Une vérification est déjà en cours."); return; }
        String base = test != null ? test : "https://raw.githubusercontent.com/" + depot + "/main/distribution/";
        Path plugins = pl.getDataFolder().getAbsoluteFile().toPath().getParent(), attente = Bukkit.getUpdateFolderFile().getAbsoluteFile().toPath();
        Bukkit.getScheduler().runTaskAsynchronously(pl, () -> {
            try { chercher(s, base, plugins, attente); }
            catch (Exception e) { dire(s, false, "Mise à jour impossible : " + (e.getMessage() == null ? e.toString() : e.getMessage())); }
            finally { encours.set(false); }
        });
    }

    private void chercher(CommandSender s, String base, Path plugins, Path attente) throws Exception {
        try (HttpClient web = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            JsonArray liste = JsonParser.parseString(new String(lire(web, base + "versions.json", 1 << 20), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("plugins");
            Map<String, Path> presents = presents(plugins); int n = 0;
            for (JsonElement x : liste) {
                JsonObject o = x.getAsJsonObject(); String nom = o.get("nom").getAsString(), version = o.get("version").getAsString(), fichier = o.get("fichier").getAsString(), somme = o.get("sha256").getAsString();
                if (!nom.matches("[A-Za-z0-9_-]{1,40}") || !fichier.matches("[A-Za-z0-9_-][A-Za-z0-9._-]{0,80}\\.jar") || !somme.matches("[0-9a-f]{64}")) throw new IOException("liste des versions invalide");
                Path actuel = presents.get(nom), cible = actuel != null ? attente.resolve(actuel.getFileName()) : plugins.resolve(nom + ".jar");
                if (actuel != null && somme(Files.readAllBytes(actuel)).equals(somme)) { Files.deleteIfExists(cible); continue; }
                if (Files.exists(cible) && somme(Files.readAllBytes(cible)).equals(somme)) { n++; continue; }
                if (actuel == null && Files.exists(cible)) throw new IOException(cible.getFileName() + " existe déjà mais n'est pas " + nom);
                byte[] b = lire(web, base + fichier, MAX);
                if (!somme(b).equals(somme)) throw new IOException(nom + " " + version + " est abîmé ou incomplet, rien n'a été installé");
                Files.createDirectories(cible.getParent()); Path tmp = cible.resolveSibling(cible.getFileName() + ".tmp");
                try {
                    Files.write(tmp, b);
                    if (!nom.equals(nomDe(tmp))) throw new IOException(fichier + " ne contient pas " + nom);
                    Files.move(tmp, cible, StandardCopyOption.REPLACE_EXISTING);
                } finally { Files.deleteIfExists(tmp); }
                n++; dire(s, true, nom + " " + version + " est prêt.");
            }
            if (n > 0) dire(s, true, "Redémarre le serveur pour appliquer " + n + (n > 1 ? " mises à jour." : " mise à jour."));
            else dire(s, true, "Tout est à jour.");
        }
    }
    private static byte[] lire(HttpClient web, String url, int max) throws Exception {
        var r = web.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60)).header("User-Agent", "Nuagine").build(), HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream i = r.body()) {
            if (r.statusCode() != 200) throw new IOException("réponse " + r.statusCode() + " pour " + url);
            byte[] b = i.readNBytes(max + 1); if (b.length > max) throw new IOException("fichier trop gros"); return b;
        }
    }
    /** Nom du plugin -> fichier d'origine dans plugins (et non la copie que Paper prépare dans .paper-remapped). */
    private static Map<String, Path> presents(Path dossier) throws IOException {
        Map<String, Path> m = new HashMap<>();
        try (var d = Files.newDirectoryStream(dossier, "*.jar")) { for (Path p : d) { String n = nomDe(p); if (n != null) m.put(n, p); } }
        return m;
    }
    private static String nomDe(Path p) {
        try (JarFile j = new JarFile(p.toFile())) {
            var e = j.getEntry("paper-plugin.yml"); if (e == null) e = j.getEntry("plugin.yml"); if (e == null) return null;
            try (Reader r = new InputStreamReader(j.getInputStream(e), java.nio.charset.StandardCharsets.UTF_8)) { return YamlConfiguration.loadConfiguration(r).getString("name"); }
        } catch (IOException x) { return null; }
    }
    private static String somme(byte[] b) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)); }

    private void dire(CommandSender s, boolean ok, String t) {
        if (ok) pl.getLogger().info(t); else pl.getLogger().warning(t);
        if (s instanceof org.bukkit.entity.Player && pl.isEnabled()) Bukkit.getScheduler().runTask(pl, () -> { if (ok) Msg.ok(s, "%s", t); else Msg.non(s, "%s", t); });
    }
}
