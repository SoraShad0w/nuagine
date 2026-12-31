package fr.nuagine.api;

import java.util.List;

/** Extrait de l'API de Nuagine, pour compiler seulement : absent du jar. À supprimer quand l'API sera sur main (includeBuild, voir plugin/API.md). */
public interface Api {
    static Api get() { throw new UnsupportedOperationException(); }
    List<IleInfo> iles();
    Page page(org.bukkit.entity.Player p, Fond fond, Nombre... nombres);
}
