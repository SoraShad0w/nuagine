package fr.nuagine;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import net.kyori.adventure.resource.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;

/** Sert le pack de ressources inclus dans le plugin et retient qui l'a chargé. */
final class Pack implements Listener {
    private static final UUID ID = UUID.fromString("6e756167-696e-4000-8000-000000000001");
    private final Nuagine pl; private HttpServer http; private ExecutorService pool; private byte[] zip, sha; private String hex;
    private final Set<UUID> ok = ConcurrentHashMap.newKeySet();

    Pack(Nuagine pl) {
        this.pl = pl;
        if (!pl.getConfig().getBoolean("pack.actif")) return;
        try (var in = pl.getResource("pack.zip")) {
            zip = in.readAllBytes(); sha = MessageDigest.getInstance("SHA-1").digest(zip); hex = HexFormat.of().formatHex(sha);
            Files.write(pl.getDataFolder().toPath().resolve("pack.zip"), zip);
            if (lien().isBlank()) {
                http = HttpServer.create(new InetSocketAddress(pl.cfg("pack.port")), 64);
                http.createContext("/" + hex + ".zip", x -> { try (x) { x.getResponseHeaders().set("Content-Type", "application/zip"); x.sendResponseHeaders(200, zip.length); x.getResponseBody().write(zip); } });
                pool = Executors.newFixedThreadPool(4); http.setExecutor(pool); http.start();
                pl.getLogger().info("Pack de ressources servi sur le port " + pl.cfg("pack.port"));
            }
        } catch (Exception e) { pl.getLogger().severe("Pack indisponible, menus classiques utilisés : " + e); zip = null; }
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
        if (zip == null) return; var c = e.getConnection(); UUID u = c.getProfile().getId(); var fini = new CompletableFuture<Void>(); ok.remove(u);
        try {
            c.getAudience().sendResourcePacks(ResourcePackRequest.resourcePackRequest().packs(ResourcePackInfo.resourcePackInfo(ID, URI.create(adresse(c.getVirtualHost())), hex))
                .prompt(Msg.mm("<#ff9fc0>Nuagine</#ff9fc0> utilise un petit pack pour ses menus illustrés.")).required(pl.getConfig().getBoolean("pack.obligatoire")).replace(false)
                .callback((id, st, a) -> { if (st == ResourcePackStatus.SUCCESSFULLY_LOADED) ok.add(u); if (!st.intermediate()) fini.complete(null); }).build());
            for (int n = 0; n < 90 && c.isConnected(); n++) try { fini.get(1, TimeUnit.SECONDS); return; } catch (TimeoutException x) { /* on attend encore */ }
        }
        catch (InterruptedException x) { Thread.currentThread().interrupt(); }
        catch (Exception x) { pl.getLogger().warning("Pack non envoyé : " + x); }
    }
    @EventHandler public void arrivee(PlayerJoinEvent e) { if (zip != null && !a(e.getPlayer())) Msg.ok(e.getPlayer(), "Pack non chargé : tu auras les menus classiques."); }
    @EventHandler public void coupe(PlayerConnectionCloseEvent e) { ok.remove(e.getPlayerUniqueId()); }
}
