package fr.nuagine.nuage;

import com.google.gson.*;
import fr.nuagine.api.Api;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.IllegalPluginAccessException;

/**
 * L'enregistrement. nuage.json (dons, gouttes gagnées) s'écrit au point de sauvegarde de Nuagine, avec le monde et les joueurs.
 * depenses.json (gouttes dépensées) s'écrit tout de suite, avant de donner l'objet acheté.
 */
final class Registre {
    /** partie : celle de l'Etat à qui ces dépenses appartiennent. */
    private static final class Depenses { long partie; Map<UUID, Integer> par = new HashMap<>(); }
    private final NuagineNuage pl; private final Api api; private final Path fichier, depenses;
    private final ExecutorService fil = Executors.newSingleThreadExecutor(r -> new Thread(r, "Nuage-sauvegarde"));
    private final Queue<Runnable> suites = new ConcurrentLinkedQueue<>();   // à faire sur le fil principal
    Etat etat; private Depenses dep; private long version, ecrite;
    private Map<UUID, Integer> sures;                                       // gouttes gagnées déjà dans nuage.json

    Registre(NuagineNuage pl, Api api) throws IOException {
        this.pl = pl; this.api = api; Path d = pl.getDataFolder().toPath(); fichier = d.resolve("nuage.json"); depenses = d.resolve("depenses.json");
        etat = Etat.lire(fichier); sures = gagnees(); dep = new Depenses(); dep.partie = etat.partie;
        if (Files.exists(depenses)) {
            Depenses x; try { x = new Gson().fromJson(Files.readString(depenses), Depenses.class); } catch (JsonParseException e) { throw new IOException(e); }
            if (x == null || x.par == null) throw new IOException("depenses.json incomplet"); if (x.partie == etat.partie) dep = x;
        }
        api.auPoint(pl, this::figer);
    }
    private Map<UUID, Integer> gagnees() { var m = new HashMap<UUID, Integer>(); etat.donneurs.forEach((u, d) -> m.put(u, d.gouttes)); return m; }

    // ---------- dons et avancée ----------
    /** À écrire au prochain point, sans le demander. */
    void noter() { version++; }
    void sauver() { version++; api.demanderPoint(); }
    /** Appelé au début d'un point ; la suite n'est lancée que si le monde et les joueurs sont écrits. */
    private Runnable figer() {
        if (version == ecrite) return null;
        Etat e = etat; long v = version; String j = new Gson().toJson(e); var g = gagnees(); var s = new HashMap<UUID, Integer>(); e.donneurs.forEach((u, d) -> { if (d.aSignaler > 0) s.put(u, d.aSignaler); });
        return () -> { if (e != etat) return; fil.execute(() -> { boolean ok = ecrire(fichier, j); ensuite(() -> { if (e != etat) return; if (!ok) { api.demanderPoint(); return; } ecrite = v; sures = g; signaler(s); }); }); };
    }
    /** Dit aux autres plugins ce que ces joueurs ont donné, maintenant que c'est écrit. Un absent l'aura à son retour. */
    private void signaler(Map<UUID, Integer> s) { s.forEach((u, voulu) -> {
        Player p = Bukkit.getPlayer(u); var d = etat.donneurs.get(u); int n = Math.min(voulu, d.aSignaler); if (p == null || n <= 0) return;   // déjà dit par un point précédent
        d.aSignaler -= n; sauver(); api.action(p, "DON", n);
    }); }

    // ---------- gouttes ----------
    int solde(UUID u) { var d = etat.donneurs.get(u); return d == null ? 0 : Math.max(0, d.gouttes - dep.par.getOrDefault(u, 0)); }
    /** Ce qui peut être dépensé tout de suite. */
    int pret(UUID u) { return Math.min(solde(u), sures.getOrDefault(u, 0) - dep.par.getOrDefault(u, 0)); }
    /** Retire n gouttes, puis « fin » dit si c'est écrit. S'il reçoit faux, elles sont déjà rendues. */
    void depenser(UUID u, int n, Consumer<Boolean> fin) {
        Depenses d = dep; d.par.merge(u, n, Integer::sum); String j = new Gson().toJson(d);
        fil.execute(() -> { boolean ok = ecrire(depenses, j); ensuite(() -> { if (!ok) rendre(d, u, n); fin.accept(ok); }); });
    }
    void rendre(UUID u, int n) { rendre(dep, u, n); }
    private void rendre(Depenses d, UUID u, int n) { if (d != dep) return; d.par.merge(u, -n, Integer::sum); if (fil.isShutdown()) return; String j = new Gson().toJson(d); fil.execute(() -> ecrire(depenses, j)); }

    // ---------- divers ----------
    /** Tout oublier. L'état s'écrit d'abord : les anciennes dépenses ne comptent plus dès qu'il a changé de partie. */
    void zero() {
        etat = new Etat(); etat.partie = System.currentTimeMillis(); dep = new Depenses(); dep.partie = etat.partie; sures = Map.of(); String a = new Gson().toJson(etat), b = new Gson().toJson(dep);
        fil.execute(() -> { if (ecrire(fichier, a)) ecrire(depenses, b); }); sauver();
    }
    /** À l'arrêt : finit les achats en cours, enregistre les joueurs et les mondes, puis les dons, dans cet ordre. */
    void fermer() {
        fil.shutdown(); try { if (!fil.awaitTermination(20, TimeUnit.SECONDS)) pl.getLogger().severe("Sauvegarde incomplète !"); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        finir(); if (version != ecrite) { for (Player p : Bukkit.getOnlinePlayers()) p.saveData(); for (World w : Bukkit.getWorlds()) if (w.isAutoSave()) w.save(true); }
        ecrire(fichier, new Gson().toJson(etat)); ecrire(depenses, new Gson().toJson(dep));
    }
    private void ensuite(Runnable r) { suites.add(r); try { Bukkit.getScheduler().runTask(pl, this::finir); } catch (IllegalPluginAccessException e) { /* arrêt en cours : fermer() s'en charge */ } }
    private void finir() { for (Runnable r; (r = suites.poll()) != null; ) try { r.run(); } catch (RuntimeException e) { pl.getLogger().log(Level.SEVERE, "Erreur après une sauvegarde", e); } }
    private boolean ecrire(Path f, String j) { try { Etat.ecrire(f, j); return true; } catch (IOException e) { pl.getLogger().log(Level.SEVERE, "Sauvegarde impossible : " + f.getFileName(), e); return false; } }
}
