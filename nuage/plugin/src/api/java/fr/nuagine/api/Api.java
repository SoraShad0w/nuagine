package fr.nuagine.api;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Extrait de l'API de Nuagine, pour compiler seulement : absent du jar. À remplacer par la vraie quand elle sera sur main. */
public interface Api {
    static Api get() { throw new UnsupportedOperationException(); }
    Page page(Player p, Fond fond, Nombre... nombres);
    Fond ouvert(Player p);
    void menu(Player p, String nom);
    void brancher(Plugin pl, String cle, Bouton b);
    void action(Player p, String type, int nombre);
}
