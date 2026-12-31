package fr.nuagine.api;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Extrait de l'API de Nuagine, pour compiler seulement : absent du jar. À remplacer par la vraie quand elle sera sur main. */
public interface Api {
    static Api get() { throw new UnsupportedOperationException(); }
    void brancher(Plugin pl, String cle, Bouton b);
    void action(Player p, String type, int nombre);
}
