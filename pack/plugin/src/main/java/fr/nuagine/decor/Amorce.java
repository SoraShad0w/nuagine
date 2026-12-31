package fr.nuagine.decor;

import io.papermc.paper.ServerBuildInfo;
import io.papermc.paper.plugin.bootstrap.*;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Fait connaître au jeu les couleurs de l'aube (dossier aube/), avant le chargement des mondes. Seules, elles ne changent rien.
 * Un type de monde que le jeu ne comprend pas empêche tout le serveur de démarrer : on ne le donne donc qu'à la version où il a été essayé.
 */
public final class Amorce implements PluginBootstrap {
    static final String VERSION = "1.21.11";
    @Override public void bootstrap(BootstrapContext c) {
        String v = ServerBuildInfo.buildInfo().minecraftVersionId();
        if (!v.equals(VERSION)) { c.getLogger().warn("Aube rose prévue pour Minecraft {}, pas {} : ciel normal.", VERSION, v); return; }
        File f = c.getDataDirectory().resolve("config.yml").toFile(); if (f.isFile() && !YamlConfiguration.loadConfiguration(f).getBoolean("aube", true)) return;
        c.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, e -> {
            try { e.registrar().discoverPack(getClass().getResource("/aube").toURI(), "aube"); } catch (Exception x) { c.getLogger().warn("Aube rose indisponible, ciel normal", x); }
        });
    }
}
