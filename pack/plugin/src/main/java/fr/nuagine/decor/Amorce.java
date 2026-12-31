package fr.nuagine.decor;

import io.papermc.paper.plugin.bootstrap.*;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

/** Fait connaître au jeu les couleurs de l'aube (dossier aube/), avant le chargement des mondes. Seules, elles ne changent rien. */
public final class Amorce implements PluginBootstrap {
    @Override public void bootstrap(BootstrapContext c) {
        c.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, e -> {
            try { e.registrar().discoverPack(getClass().getResource("/aube").toURI(), "aube"); } catch (Exception x) { c.getLogger().warn("Aube rose indisponible, ciel normal", x); }
        });
    }
}
