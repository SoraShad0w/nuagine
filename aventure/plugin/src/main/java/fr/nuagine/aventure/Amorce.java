package fr.nuagine.aventure;

import io.papermc.paper.plugin.bootstrap.*;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

/** Déclare le ciel d'aube avant l'ouverture des mondes. Sans lui, le donjon marche avec un ciel ordinaire. */
@SuppressWarnings("UnstableApiUsage")
public final class Amorce implements PluginBootstrap {
    @Override public void bootstrap(BootstrapContext c) {
        c.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, e -> {
            try { e.registrar().discoverPack(getClass().getResource("/aube").toURI(), "aube"); }
            catch (Exception x) { c.getLogger().warn("Ciel d'aube indisponible : {}", x.toString()); }
        });
    }
}
