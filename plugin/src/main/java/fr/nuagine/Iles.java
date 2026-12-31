package fr.nuagine;

import com.google.gson.Gson;
import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** Toutes les îles : mémoire + SQLite, écriture hors du thread principal. */
final class Iles {
    static final int PAS = 512;                 // une île = un fichier région
    private final Nuagine pl;
    private final Gson gson = new Gson();
    final Connection db;
    private final ExecutorService ecriture = Executors.newSingleThreadExecutor(r -> new Thread(r, "Nuagine-sauvegarde"));
    private final Queue<Runnable> retours = new ConcurrentLinkedQueue<>();   // suites des écritures, à faire sur le fil principal
    private final Map<Integer, Ile> parId = new LinkedHashMap<>();
    private final Map<UUID, Ile> parJoueur = new HashMap<>();
    private final Map<Long, Ile> parCase = new HashMap<>();
    private final Map<UUID, Long> derniereCreation = new HashMap<>();
    private final Map<UUID, Map<Integer, Long>> invitations = new HashMap<>();
    private final Set<UUID> aVider = new HashSet<>();
    private final Set<Integer> aNettoyer = new LinkedHashSet<>();
    private int prochain;

    Iles(Nuagine pl) throws Exception {
        this.pl = pl;
        Class.forName("org.sqlite.JDBC");
        db = DriverManager.getConnection("jdbc:sqlite:" + new File(pl.getDataFolder(), "donnees.db"));
        try (Statement s = db.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute("CREATE TABLE IF NOT EXISTS iles(id INTEGER PRIMARY KEY, json TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS infos(cle TEXT PRIMARY KEY, valeur TEXT NOT NULL)");
            try (ResultSet r = s.executeQuery("SELECT json FROM iles ORDER BY id")) { while (r.next()) indexer(gson.fromJson(r.getString(1), Ile.class)); }
            try (ResultSet r = s.executeQuery("SELECT cle,valeur FROM infos")) {
                while (r.next()) {
                    String k = r.getString(1), v = r.getString(2);
                    if (k.equals("prochain")) prochain = Integer.parseInt(v);
                    else if (k.startsWith("creation:")) derniereCreation.put(UUID.fromString(k.substring(9)), Long.parseLong(v));
                    else if (k.startsWith("vider:")) aVider.add(UUID.fromString(k.substring(6)));
                    else if (k.startsWith("nettoyer:")) aNettoyer.add(Integer.parseInt(k.substring(9)));
                }
            }
        }
        for (Ile i : parId.values()) prochain = Math.max(prochain, i.id + 1);
        for (int id : List.copyOf(aNettoyer)) nettoyer(id);          // reprise après un arrêt
        pl.getLogger().info(parId.size() + " île(s) chargée(s).");
    }

    // ---------- recherche ----------
    Ile de(UUID u) { return parJoueur.get(u); }
    Ile de(Player p) { return parJoueur.get(p.getUniqueId()); }
    Ile a(Location l) { return l.getWorld() == pl.monde ? a(l.getBlockX(), l.getBlockZ()) : null; }
    Ile a(int x, int z) {
        Ile i = parCase.get(cle(Math.floorDiv(x + PAS / 2, PAS), Math.floorDiv(z + PAS / 2, PAS)));
        return i != null && i.contient(x, z) ? i : null;
    }
    Collection<Ile> toutes() { return parId.values(); }
    Ile parChef(String nom) { for (Ile i : parId.values()) if (i.nomChef.equalsIgnoreCase(nom)) return i; return null; }
    private static long cle(int cx, int cz) { return ((long) cx << 32) | (cz & 0xffffffffL); }

    /** Spirale autour du spawn ; id 0 = premier emplacement hors du centre. */
    static int[] position(int id) {
        int n = id + 1, x = 0, z = 0, dx = 1, dz = 0, pas = 1, fait = 0, tours = 0;
        while (n-- > 0) {
            x += dx; z += dz;
            if (++fait == pas) { fait = 0; int t = dx; dx = -dz; dz = t; if (++tours % 2 == 0) pas++; }
        }
        return new int[]{x * PAS, z * PAS};
    }

    // ---------- vie d'une île ----------
    /** Secondes restantes avant de pouvoir créer, 0 si possible. */
    long attente(UUID u) {
        Long t = derniereCreation.get(u);
        return t == null ? 0 : Math.max(0, (t + pl.cfg("ile.delai-recreation") * 60_000L - System.currentTimeMillis() + 999) / 1000);
    }

    void creer(Player p, String type) {
        if (de(p) != null) { Msg.non(p, "Tu as déjà une île."); return; }
        long s = p.hasPermission("nuagine.admin") ? 0 : attente(p.getUniqueId());
        if (s > 0) { Msg.non(p, "Tu pourras créer une nouvelle île dans %s min.", (s + 59) / 60); return; }
        Ile i = new Ile();
        i.id = prochain++; int[] c = position(i.id); i.x = c[0]; i.z = c[1];
        i.taille = pl.cfg("ile.taille"); i.chef = p.getUniqueId(); i.nomChef = p.getName(); i.type = type; i.creee = System.currentTimeMillis(); i.enConstruction = true;
        indexer(i);
        derniereCreation.put(i.chef, i.creee);
        info("prochain", "" + prochain); info("creation:" + i.chef, "" + i.creee); sauver(i);
        invitations.remove(i.chef);
        Msg.ok(p, "Ton île <#ff9fc0>%s</#ff9fc0> pousse dans les nuages...", Construction.NOMS.get(type));
        batir(i, p); preparer();
    }
    private static final int AVANCE = 60, AVANCE_TOUR = 20, AUTOUR = 4; private int centre, tour, attendues; private boolean prepares;
    /**
     * Fait naître d'avance, hors du jeu, le terrain vide des prochaines îles : c'est presque toute l'attente d'une création.
     * D'abord l'emplacement de l'île (2 x 2 morceaux) pour les 60 prochaines, avant le terrain que voient les joueurs ; puis les alentours (8 x 8) des 20 premières, sinon le joueur arrive avant son terrain :
     * le jeu n'envoie un morceau que si ses voisins sont prêts. Les alentours attendent tant qu'un joueur attend son île.
     */
    void preparer() {
        if (prepares || !pl.isEnabled()) return; centre = Math.max(centre, prochain); tour = Math.max(tour, prochain);
        boolean large = centre >= prochain + AVANCE; if (large && (tour >= prochain + AVANCE_TOUR || attendues > 0)) return; prepares = true; int n = large ? tour++ : centre++, r = large ? AUTOUR : 1;
        int[] c = position(n); var fs = new ArrayList<CompletableFuture<Chunk>>(); for (int x = -r; x < r; x++) for (int z = -r; z < r; z++) fs.add(large ? pl.monde.getChunkAtAsync((c[0] >> 4) + x, (c[1] >> 4) + z, true) : pl.monde.getChunkAtAsyncUrgently((c[0] >> 4) + x, (c[1] >> 4) + z));
        CompletableFuture.allOf(fs.toArray(CompletableFuture[]::new)).whenComplete((v, e) -> { if (pl.isEnabled()) Bukkit.getScheduler().runTask(pl, () -> { prepares = false; preparer(); }); });
    }
    private static final int[][] DEPART = {{-1, -1}, {-1, 0}, {0, -1}, {0, 0}};   // morceaux de monde de l'île de départ
    /**
     * Construit l'île de départ. Le marqueur « enConstruction » n'est retiré qu'une fois les blocs vraiment sur le disque.
     * Un arrêt à n'importe quel moment laisse donc soit une île complète, soit une île à reprendre au démarrage.
     */
    private void batir(Ile i, Player p) {
        // on charge la zone de départ sans bloquer le serveur, puis on construit
        attendues++; var fs = new ArrayList<CompletableFuture<Chunk>>(); for (int[] q : DEPART) fs.add(pl.monde.getChunkAtAsyncUrgently((i.x >> 4) + q[0], (i.z >> 4) + q[1]));
        CompletableFuture.allOf(fs.toArray(CompletableFuture[]::new)).whenComplete((v, e) -> { if (pl.isEnabled()) Bukkit.getScheduler().runTask(pl, () -> {
            attendues--; preparer(); if (e != null) { pl.getLogger().log(java.util.logging.Level.SEVERE, "Île " + i.id + " non construite, nouvel essai au prochain démarrage", e); return; }
            aBatir.add(new Chantier(i, p == null ? null : p.getUniqueId(), System.nanoTime())); avancer(); }); });
    }
    /** Une île à construire puis à enregistrer. joueur : celui qui l'attend, ou null (reprise au démarrage). */
    private record Chantier(Ile i, UUID joueur, long debut) {}
    private final Queue<Chantier> aBatir = new ArrayDeque<>(), pretes = new ArrayDeque<>(); private List<Chantier> baties = new ArrayList<>(); private boolean chantier, enregistre;
    /** Un seul travail par tick : accueillir un joueur, bâtir une île ou lancer un enregistrement. Celles qui sont prêtes pendant que le disque travaille partent ensemble au tour suivant : jamais une sauvegarde par île. */
    private void avancer() {
        if (chantier) return; chantier = true;
        new BukkitRunnable() { @Override public void run() {
            Chantier c = pretes.poll(); if (c != null) { livrer(c); return; }
            if (enregistre || baties.size() < 5) c = aBatir.poll();
            if (c != null) { if (parId.get(c.i.id) == c.i) try { c.i.arrivee(Construction.ile(pl.monde, c.i.x, pl.cfg("ile.hauteur"), c.i.z, c.i.type, c.i.id)); baties.add(c); } catch (RuntimeException e) { pl.getLogger().log(java.util.logging.Level.SEVERE, "Île " + c.i.id + " non construite, nouvel essai au prochain démarrage", e); } return; }
            if (!enregistre && !baties.isEmpty()) { var l = baties; baties = new ArrayList<>(); enregistrer(l); }
            if (aBatir.isEmpty() && baties.isEmpty() && pretes.isEmpty()) { chantier = false; cancel(); }
        }}.runTaskTimer(pl, 0, 1);
    }
    private void enregistrer(List<Chantier> l) {
        enregistre = true; var m = new HashSet<Long>(); for (Chantier c : l) for (int[] q : DEPART) m.add(Chunk.getChunkKey((c.i.x >> 4) + q[0], (c.i.z >> 4) + q[1]));
        pl.point.disque.enregistrer(pl.monde, m, ok -> {
            if (!ok) { pl.getLogger().severe("Le disque ne suit pas : " + l.size() + " île(s) en attente, nouvel essai dans 10 secondes."); Bukkit.getScheduler().runTaskLater(pl, () -> enregistrer(l), 200); return; }
            enregistre = false; pretes.addAll(l); avancer();
        });
    }
    /** Les blocs sont sur le disque : l'île est à son joueur. */
    private void livrer(Chantier c) {
        Ile i = c.i; if (parId.get(i.id) != i) return; i.enConstruction = false; sauver(i);
        pl.getLogger().info("Île " + i.id + " (" + i.nomChef + ") construite, prête en " + (System.nanoTime() - c.debut) / 1_000_000 + " ms.");
        if (c.joueur == null) { annoncer(i, "Ton île est prête : tape <#ffd9a8>/ile</#ffd9a8> pour la rejoindre."); return; }
        Player p = Bukkit.getPlayer(c.joueur); if (p == null) return;
        pl.tp.direct(p, i.arrivee(pl.monde));
        p.showTitle(net.kyori.adventure.title.Title.title(Msg.mm("<#ff9fc0>Bienvenue chez toi"), Msg.mm("<#ffe9dc>Ouvre le coffre, puis tape <#ffd9a8>/menu")));
        p.playSound(p, Sound.UI_TOAST_CHALLENGE_COMPLETE, .6f, 1.2f);
    }
    /**
     * Au démarrage : finit les îles marquées « enConstruction ». Celles d'avant la 0.5.0 n'ont pas ce marqueur : elles ne sont refaites
     * que si leur emplacement ne contient vraiment aucun bloc. Au moindre doute, on prévient et on ne touche à rien.
     */
    void reprendre() {
        for (Ile i : List.copyOf(parId.values())) {
            if (!i.enConstruction) {
                boolean jamais = i.ax == 0 && i.ay == 0 && i.az == 0, rien = Arrays.stream(DEPART).noneMatch(q -> pl.monde.isChunkGenerated((i.x >> 4) + q[0], (i.z >> 4) + q[1]));
                if (!jamais && !rien) continue;
                if (!vide(i)) {
                    if (jamais) { var b = pl.monde.getHighestBlockAt(i.x + 2, i.z + 1); i.arrivee(new Location(pl.monde, i.x + 2.5, b.isEmpty() ? pl.cfg("ile.hauteur") + 1 : b.getY() + 1, i.z + 1.5)); sauver(i); }
                    pl.getLogger().warning("Île " + i.id + " (" + i.nomChef + ") : départ introuvable, mais il y a des blocs sur son emplacement. Aucun bloc n'a été modifié, à vérifier à la main."); continue;
                }
                i.enConstruction = true; sauver(i);
            }
            pl.getLogger().warning("Île " + i.id + " (" + i.nomChef + ") interrompue par un arrêt : construction reprise."); batir(i, null);
        }
    }
    /** Vrai si tout l'emplacement de l'île, à sa taille maximale, est sans aucun bloc. */
    private boolean vide(Ile i) {
        int d = pl.cfg("ile.taille-max") / 2;
        for (int x = (i.x - d) >> 4; x <= (i.x + d) >> 4; x++) for (int z = (i.z - d) >> 4; z <= (i.z + d) >> 4; z++) {
            if (!pl.monde.isChunkGenerated(x, z)) continue; var s = pl.monde.getChunkAt(x, z).getChunkSnapshot(false, false, false);
            for (int n = 0; n < (pl.monde.getMaxHeight() - pl.monde.getMinHeight()) / 16; n++) if (!s.isSectionEmpty(n)) return false;
        }
        return true;
    }

    void supprimer(Ile i) {
        for (UUID u : i.tous()) {
            parJoueur.remove(u);
            if (!pl.getConfig().getBoolean("ile.vider-inventaire")) continue;
            Player j = Bukkit.getPlayer(u);
            aVider.add(u); var e = effacements.remove(u); if (e != null) pl.point.retirer(e); info("vider:" + u, "1"); if (j != null) vider(j);
        }
        parId.remove(i.id); parCase.remove(cle(i.x / PAS, i.z / PAS));
        for (Player j : pl.monde.getPlayers()) if (i.contient(j.getLocation().getBlockX(), j.getLocation().getBlockZ())) { pl.tp.direct(j, pl.spawn); Msg.ok(j, "Cette île vient d'être supprimée."); }
        tache("DELETE FROM iles WHERE id=?", "" + i.id);
        aNettoyer.add(i.id); info("nettoyer:" + i.id, "1"); nettoyer(i.id);
        new fr.nuagine.api.IleSupprimeeEvent(i.id).callEvent();
    }

    /** Efface les blocs d'une île, un morceau par tick. */
    private void nettoyer(int id) {
        int[] c = position(id); int d = pl.cfg("ile.taille-max") / 2; var f = new ArrayDeque<int[]>();
        for (int x = (c[0] - d) >> 4; x <= (c[0] + d) >> 4; x++) for (int z = (c[1] - d) >> 4; z <= (c[1] + d) >> 4; z++) f.add(new int[]{x, z});
        new BukkitRunnable() { @Override public void run() {
            int vus = 0; int[] q;
            while (vus++ < 40 && (q = f.poll()) != null) {
                if (!pl.monde.isChunkGenerated(q[0], q[1])) continue;
                Chunk k = pl.monde.getChunkAt(q[0], q[1]);
                for (var e : k.getEntities()) if (!(e instanceof Player)) e.remove();
                var s = k.getChunkSnapshot(false, false, false); int base = pl.monde.getMinHeight();
                for (int n = 0; n < (pl.monde.getMaxHeight() - base) / 16; n++) {
                    if (s.isSectionEmpty(n)) continue;
                    for (int y = base + n * 16; y < base + n * 16 + 16; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++)
                        if (!s.getBlockType(x, y, z).isAir()) {
                            var b = k.getBlock(x, y, z);
                            if (b.getState(false) instanceof org.bukkit.inventory.BlockInventoryHolder h) h.getInventory().clear();
                            b.setType(Material.AIR, false);
                        }
                }
                return;                       // un seul morceau construit par tick
            }
            if (f.isEmpty()) { cancel(); aNettoyer.remove(id); fini("nettoyer:" + id); }
        }}.runTaskTimer(pl, 20, 1);
    }

    void vider(Player j) {
        j.getInventory().clear(); j.getEnderChest().clear(); j.setItemOnCursor(null); j.setLevel(0); j.setExp(0);
        UUID u = j.getUniqueId(); if (aVider.remove(u)) effacements.put(u, fini("vider:" + u));
    }
    boolean doitVider(UUID u) { return aVider.contains(u); }

    // ---------- équipe ----------
    void inviter(Player de, Player a) {
        Ile i = de(de);
        if (i == null || !i.chef.equals(de.getUniqueId())) { Msg.non(de, "Seul le chef de l'île peut inviter."); return; }
        if (a.equals(de)) { Msg.non(de, "Tu es déjà chez toi."); return; }
        if (i.estMembre(a.getUniqueId())) { Msg.non(de, "%s est déjà dans ton équipe.", a.getName()); return; }
        if (i.tous().size() >= membresMax(i)) { Msg.non(de, "Ton équipe est complète."); return; }
        invitations.computeIfAbsent(a.getUniqueId(), k -> new HashMap<>()).put(i.id, System.currentTimeMillis() + 120_000);
        Msg.ok(de, "Invitation envoyée à %s (valable 2 minutes).", a.getName());
        a.sendMessage(Msg.mm(Msg.PREFIXE + "%s t'invite sur son île. <click:run_command:'/ile accepter " + i.nomChef + "'><hover:show_text:'Clique pour accepter'><#8fdc7a><b>[Accepter]</b></hover></click>", de.getName()));
        a.playSound(a, Sound.BLOCK_NOTE_BLOCK_CHIME, 1, 1.2f);
    }

    void accepter(Player p, String chef) {
        var m = invitations.getOrDefault(p.getUniqueId(), Map.of()); long t = System.currentTimeMillis(); Ile i = null;
        for (var e : m.entrySet()) { Ile c = parId.get(e.getKey()); if (c != null && e.getValue() > t && (chef == null || c.nomChef.equalsIgnoreCase(chef))) i = c; }
        if (i == null) { Msg.non(p, "Aucune invitation en cours."); return; }
        if (de(p) != null) { Msg.non(p, "Tu as déjà une île : quitte-la ou supprime-la d'abord."); return; }
        if (i.tous().size() >= membresMax(i)) { Msg.non(p, "Cette équipe est complète."); return; }
        invitations.remove(p.getUniqueId());
        i.membres.put(p.getUniqueId(), p.getName()); i.depuis.put(p.getUniqueId(), t); i.bannis.remove(p.getUniqueId()); parJoueur.put(p.getUniqueId(), i); sauver(i);
        annoncer(i, "<#ff9fc0>%s</#ff9fc0> rejoint l'équipe !", p.getName());
        if (!i.enConstruction) pl.tp.vers(p, i.arrivee(pl.monde));
    }

    void retirer(Ile i, UUID u) {
        String nom = i.membres.remove(u); if (nom == null) return;
        i.depuis.remove(u); parJoueur.remove(u); sauver(i);
        annoncer(i, "%s ne fait plus partie de l'équipe.", nom);
        Player j = Bukkit.getPlayer(u);
        if (j != null) { Msg.ok(j, "Tu as quitté l'île de %s.", i.nomChef); if (a(j.getLocation()) == i) pl.tp.direct(j, pl.spawn); }
    }

    void transferer(Ile i, UUID u) {
        String nom = i.membres.remove(u); if (nom == null) return;
        i.membres.put(i.chef, i.nomChef); i.chef = u; i.nomChef = nom; sauver(i);
        annoncer(i, "<#ff9fc0>%s</#ff9fc0> est le nouveau chef de l'île.", nom);
    }

    void annoncer(Ile i, String s, Object... a) { for (UUID u : i.tous()) { Player j = Bukkit.getPlayer(u); if (j != null) Msg.ok(j, s, a); } }

    // ---------- stockage ----------
    private void indexer(Ile i) { if ("cerisaie".equals(i.type)) i.type = "cerisier"; parId.put(i.id, i); parCase.put(cle(i.x / PAS, i.z / PAS), i); for (UUID u : i.tous()) parJoueur.put(u, i); }
    String[] ligne(Ile i) { return new String[]{"INSERT OR REPLACE INTO iles(id,json) VALUES(?,?)", "" + i.id, gson.toJson(i)}; }
    int membresMax(Ile i) { return Math.min(21, Math.max(pl.cfg("ile.membres-max"), i.membresMax)); }
    Ile parId(int id) { return parId.get(id); }
    boolean existe(Ile i) { return parId.get(i.id) == i; }
    void sauver(Ile i) { ensemble(List.<String[]>of(ligne(i))); }
    private void info(String k, String v) { tache("INSERT OR REPLACE INTO infos(cle,valeur) VALUES(?,?)", k, v); }
    /** Efface une tâche à faire, une fois son résultat enregistré dans le monde : après une coupure, elle serait refaite. */
    private Point.Entree fini(String cle) { return pl.point.ensuite(new String[]{"DELETE FROM infos WHERE cle=?", cle}, null); }
    /** Effacements de « vider: » pas encore écrits : une nouvelle tâche pour le même joueur les annule. */
    private final Map<UUID, Point.Entree> effacements = new HashMap<>();
    private void tache(String sql, String... a) { var q = new String[a.length + 1]; q[0] = sql; System.arraycopy(a, 0, q, 1, a.length); ensemble(List.<String[]>of(q)); }
    /** Plusieurs écritures, toutes ou aucune. Chaque ligne : requête puis valeurs. */
    void ensemble(List<String[]> l) { ensemble(l, null); }
    /** Même chose, puis appelle « fin » sur le fil principal : vrai si tout est écrit, faux si rien ne l'est. Appelé même si le serveur s'arrête entre-temps. */
    void ensemble(List<String[]> l, Consumer<Boolean> fin) {
        ecriture.execute(() -> {
            boolean ok = transaction(l); if (fin == null) return; retours.add(() -> fin.accept(ok));
            if (pl.isEnabled()) try { Bukkit.getScheduler().runTask(pl, this::rendre); } catch (RuntimeException e) { /* arrêt en cours : attendre() s'en charge */ }
        });
    }
    /** Écrit tout de suite, en bloquant le jeu. */
    boolean maintenant(List<String[]> l) { try { return ecriture.submit(() -> transaction(l)).get(); } catch (Exception e) { pl.getLogger().log(java.util.logging.Level.SEVERE, "Sauvegarde impossible", e); return false; } }
    /** Bloque jusqu'à ce que toutes les écritures déjà demandées soient finies et leurs suites faites. */
    void attendre() { do { maintenant(List.of()); } while (rendre()); }
    private boolean rendre() {
        boolean un = false; Runnable r;
        while ((r = retours.poll()) != null) { un = true; try { r.run(); } catch (RuntimeException e) { pl.getLogger().log(java.util.logging.Level.SEVERE, "Erreur après une sauvegarde", e); } }
        return un;
    }
    private boolean transaction(List<String[]> l) {
        if (l.isEmpty()) return true;
        try {
            db.setAutoCommit(false);
            try { for (String[] q : l) try (PreparedStatement s = db.prepareStatement(q[0])) { for (int n = 1; n < q.length; n++) s.setString(n, q[n]); s.executeUpdate(); } db.commit(); return true; }
            catch (SQLException e) { db.rollback(); throw e; }
            finally { db.setAutoCommit(true); }
        } catch (SQLException e) { pl.getLogger().log(java.util.logging.Level.SEVERE, "Sauvegarde impossible", e); return false; }
    }
    void fermer() {
        ecriture.shutdown();
        try { if (!ecriture.awaitTermination(20, TimeUnit.SECONDS)) pl.getLogger().severe("Sauvegarde incomplète !"); db.close(); } catch (Exception e) { pl.getLogger().severe("Fermeture : " + e); }
    }
}
