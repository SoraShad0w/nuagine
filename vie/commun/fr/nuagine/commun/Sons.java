package fr.nuagine.commun;

import org.bukkit.*;
import org.bukkit.entity.Player;

/** Sons du pack de Yunori (plugin NuagineDecor). Sans le plugin, ou si le joueur n'a pas le pack, le son du jeu les remplace. */
public final class Sons {
    private Sons() {}
    /** « nom » : petales ou reussite. « secours » : son du jeu, ou null pour rester silencieux. Un seul des deux est joué. */
    public static void jouer(Player p, String nom, Sound secours, float hauteur) {
        if (p.hasResourcePack() && Bukkit.getPluginManager().isPluginEnabled("NuagineDecor")) p.playSound(p, "nuagine_decor:" + nom, .5f, 1);
        else if (secours != null) p.playSound(p, secours, .5f, hauteur);
    }
}
