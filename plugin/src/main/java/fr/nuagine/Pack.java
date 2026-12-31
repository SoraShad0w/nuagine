package fr.nuagine;

import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.time.LocalDateTime;
import java.util.concurrent.*;
import java.util.zip.*;
import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import net.kyori.adventure.resource.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.Plugin;

/** Assemble le pack (Nuagine + le pack.zip de chaque plugin qui dépend de lui), le sert et retient qui l'a chargé. */
final class Pack implements Listener {
    private static final UUID ID = UUID.fromString("6e756167-696e-4000-8000-000000000001");
    private final Nuagine pl; private HttpServer http; private ExecutorService pool; private volatile byte[] zip; private volatile String hex;
    private final CompletableFuture<Void> pret = new CompletableFuture<>();
    private final Set<UUID> ok = ConcurrentHashMap.newKeySet();

    Pack(Nuagine pl) { this.pl = pl; }

    /** Une fois tous les plugins démarrés. */
    @EventHandler public void demarrage(ServerLoadEvent e) { try { if (pl.getConfig().getBoolean("pack.actif")) servir(); } catch (Exception x) { pl.getLogger().severe("Pack indisponible, menus classiques utilisés : " + x); zip = null; } finally { pret.complete(null); } }
    private void servir() throws Exception {
        var f = new TreeMap<String, byte[]>(); lire(pl, f);
        for (Plugin x : Bukkit.getPluginManager().getPlugins()) if (x != pl && x.isEnabled() && x.getPluginMeta().getPluginDependencies().contains(pl.getName())) lire(x, f);
        var o = new ByteArrayOutputStream(); try (var z = new ZipOutputStream(o)) { for (var x : f.entrySet()) { var n = new ZipEntry(x.getKey()); n.setTimeLocal(LocalDateTime.of(2026, 1, 1, 0, 0)); z.putNextEntry(n); z.write(x.getValue()); } }   // date fixe : le pack ne change que si son contenu change
        byte[] b = o.toByteArray(); hex = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(b)); Files.write(pl.getDataFolder().toPath().resolve("pack.zip"), b);
        if (lien().isBlank()) {
            http = HttpServer.create(new InetSocketAddress(pl.cfg("pack.port")), 64);
            http.createContext("/" + hex + ".zip", x -> { try (x) { x.getResponseHeaders().set("Content-Type", "application/zip"); x.sendResponseHeaders(200, b.length); x.getResponseBody().write(b); } });
            pool = Executors.newFixedThreadPool(4); http.setExecutor(pool); http.start();
            pl.getLogger().info("Pack de ressources servi sur le port " + pl.cfg("pack.port") + " (" + b.length / 1024 + " Ko)");
        }
        zip = b;
    }
    /** Un plugin ajoute des fichiers, il ne remplace jamais ceux d'un autre. */
    private void lire(Plugin x, Map<String, byte[]> f) throws IOException {
        var in = x.getResource("pack.zip"); if (in == null) return; int pris = 0;
        try (var z = new ZipInputStream(in)) { for (ZipEntry e; (e = z.getNextEntry()) != null; ) if (!e.isDirectory() && (x == pl || e.getName().startsWith("assets/")) && f.putIfAbsent(e.getName(), z.readAllBytes()) != null) pris++; }
        if (pris > 0) pl.getLogger().warning("Pack de " + x.getName() + " : " + pris + " fichier(s) déjà fournis par un autre plugin, ignorés. Il lui faut son propre espace de noms.");
    }
    private String lien() { return pl.getConfig().getString("pack.lien", ""); }
    void stop() { if (http != null) http.stop(0); if (pool != null) pool.shutdownNow(); }
    boolean a(Player p) { return ok.contains(p.getUniqueId()); }

    private String adresse(InetSocketAddress v) {
        if (!lien().isBlank()) return lien();
        String h = v == null ? "127.0.0.1" : v.getHostString();
        int z = h.indexOf('\0'); if (z >= 0) h = h.substring(0, z);
        if (h.endsWith(".")) h = h.substring(0, h.length() - 1);
        if (h.indexOf(':') >= 0 && !h.startsWith("[")) h = "[" + h + "]";
        return "http://" + h + ":" + pl.cfg("pack.port") + "/" + hex + ".zip";
    }

    /** Proposé pendant la connexion : une fois en jeu, un changement de monde fermerait la fenêtre du pack. */
    @EventHandler public void connexion(AsyncPlayerConnectionConfigureEvent e) {
        var c = e.getConnection(); UUID u = c.getProfile().getId(); ok.remove(u);
        try { pret.get(20, TimeUnit.SECONDS); } catch (Exception x) { return; } if (zip == null) return; var fini = new CompletableFuture<Void>();
        try {
            c.getAudience().sendResourcePacks(ResourcePackRequest.resourcePackRequest().packs(ResourcePackInfo.resourcePackInfo(ID, URI.create(adresse(c.getVirtualHost())), hex))
                .prompt(Msg.mm("<#ff9fc0>" + fr.nuagine.api.Textes.NOM + "</#ff9fc0> utilise un petit pack pour ses menus et son décor.")).required(pl.getConfig().getBoolean("pack.obligatoire")).replace(false)
                .callback((id, st, a) -> { if (st == ResourcePackStatus.SUCCESSFULLY_LOADED) ok.add(u); if (!st.intermediate()) fini.complete(null); }).build());
            for (int n = 0; n < 90 && c.isConnected(); n++) try { fini.get(1, TimeUnit.SECONDS); return; } catch (TimeoutException x) { /* on attend encore */ }
        }
        catch (InterruptedException x) { Thread.currentThread().interrupt(); }
        catch (Exception x) { pl.getLogger().warning("Pack non envoyé : " + x); }
    }
    @EventHandler public void arrivee(PlayerJoinEvent e) { if (zip != null && !a(e.getPlayer())) Msg.ok(e.getPlayer(), "Pack non chargé : tu auras les menus classiques."); }
    @EventHandler public void coupe(PlayerConnectionCloseEvent e) { ok.remove(e.getPlayerUniqueId()); }
}
