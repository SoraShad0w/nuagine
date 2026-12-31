package fr.nuagine.nuage;

import fr.nuagine.api.*;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Ce qui passe par l'API de Nuagine. Seule classe à la nommer : avec un Nuagine plus ancien (0.4.0), le nuage marche sans elle. */
final class Lien {
    private final Api api;
    private Lien(NuagineNuage pl) {
        api = Api.get();
        api.brancher(pl, "nuage", new Bouton("Grand Nuage", Material.PINK_WOOL, p -> List.of(pl.avancement(), "<#ffd9a8>Clic : <#ffffff>ouvrir"), p -> Ecran.nuage(pl, p)));
    }
    /** Rien si cette version de Nuagine n'a pas d'API. */
    static Lien creer(NuagineNuage pl) {
        try { Class.forName("fr.nuagine.api.Api", false, Lien.class.getClassLoader()); } catch (ClassNotFoundException e) { return null; }
        return new Lien(pl);
    }
    void don(Player p, int points) { api.action(p, "DON", points); }
}
