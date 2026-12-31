package fr.nuagine.objets;

import java.util.List;
import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;

/** Entrée du plugin. Ne cite aucune classe de l'API de Nuagine : avec une version trop ancienne, il s'arrête proprement au lieu de planter. */
public final class NuagineObjets extends JavaPlugin {
    private TabExecutor jeu;

    @Override public void onEnable() {
        String manque = manque();
        if (manque != null) { getLogger().warning("Nuagine est trop ancien (il manque " + manque + ") : objets magiques en pause. Les objets déjà donnés restent dans les coffres."); getServer().getPluginManager().disablePlugin(this); return; }
        saveDefaultConfig(); var j = new Jeu(this); j.demarrer(); jeu = j;
    }
    @Override public void onDisable() { if (jeu instanceof Jeu j) j.arreter(); }

    private static String manque() {
        try {
            var l = NuagineObjets.class.getClassLoader(); var api = Class.forName("fr.nuagine.api.Api", false, l); var donnees = Class.forName("fr.nuagine.api.Donnees", false, l);
            api.getMethod("pose", org.bukkit.block.Block.class); api.getMethod("demanderPoint"); donnees.getMethod("ecrire", java.util.function.Consumer.class, java.lang.reflect.Array.newInstance(Class.forName("fr.nuagine.api.Ecriture", false, l), 0).getClass()); return null;
        } catch (ClassNotFoundException e) { return "l'API"; } catch (NoSuchMethodException e) { return "la sauvegarde sûre des objets"; }
    }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { return jeu != null && jeu.onCommand(s, c, l, a); }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) { return jeu == null ? List.of() : jeu.onTabComplete(s, c, l, a); }
}
