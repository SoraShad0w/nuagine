package fr.nuagine;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;

/** Point d'entrée : assemble le monde, les îles, les menus et le pack. */
public final class Nuagine extends JavaPlugin {
    World monde;
    Iles iles;
    Pack pack;
    Teleport tp;
    MiseAJour maj;
    Economie eco; Limite limite;
    Marche marche;
    Actions actions;
    Service api;
    Point point;
    Location spawn;

    @Override public void onEnable() {
        saveDefaultConfig();
        WorldCreator wc = new WorldCreator(getConfig().getString("monde", "nuagine_iles")).generator(new Vide()).generateStructures(false);
        monde = wc.createWorld();
        if (monde == null) { getLogger().severe("Impossible de créer le monde des îles."); getServer().getPluginManager().disablePlugin(this); return; }
        spawn = new Location(monde, .5, 101, 12.5, 180, 0);
        monde.setSpawnLocation(spawn);
        if (monde.getBlockAt(0, 100, 0).isEmpty()) { getLogger().info("Construction du spawn..."); Construction.spawn(monde); }
        try { iles = new Iles(this); eco = new Economie(this); marche = new Marche(this); actions = new Actions(this); api = new Service(this); limite = new Limite(this); point = new Point(this); }
        catch (Exception e) { getLogger().log(java.util.logging.Level.SEVERE, "Base de données illisible, plugin arrêté pour protéger les îles.", e); getServer().getPluginManager().disablePlugin(this); return; }
        tp = new Teleport(this);
        pack = new Pack(this);
        var pm = getServer().getPluginManager();
        pm.registerEvents(new Protection(this), this);
        var joueurs = new Joueurs(this); pm.registerEvents(joueurs, this); joueurs.nommer(monde.getEntitiesByClass(org.bukkit.entity.TextDisplay.class));
        pm.registerEvents(new Menu.Clics(this), this);
        pm.registerEvents(pack, this);
        pm.registerEvents(eco, this);
        pm.registerEvents(marche, this);
        pm.registerEvents(actions, this);
        pm.registerEvents(point, this);
        getServer().getServicesManager().register(fr.nuagine.api.Api.class, api, this, org.bukkit.plugin.ServicePriority.Normal);
        maj = new MiseAJour(this);
        if (getConfig().getBoolean("maj.au-demarrage", true)) maj.verifier(null);
        iles.reprendre(); iles.preparer();
        point.demander();                    // le tout premier point est le plus lent : autant le faire avant les joueurs
        getServer().getScheduler().runTaskTimer(this, limite::prevenir, 100, 100);
        var c = new Commandes(this);
        for (String n : new String[]{"menu", "ile", "spawn", "nuagine", "solde", "payer", "boutique", "vendre", "marche"}) { getCommand(n).setExecutor(c); getCommand(n).setTabCompleter(c); }
    }

    @Override public void onDisable() {
        for (Player p : getServer().getOnlinePlayers()) if (p.getOpenInventory().getTopInventory().getHolder() instanceof Menu) p.closeInventory();
        if (pack != null) pack.stop();
        if (point != null) point.arreter();
        if (iles != null) iles.fermer();
    }

    int cfg(String k) { return getConfig().getInt(k); }

    /** Monde entièrement vide. */
    static final class Vide extends ChunkGenerator {
        @Override public Location getFixedSpawnLocation(World w, java.util.Random r) { return new Location(w, .5, 101, 12.5); }
    }
}
