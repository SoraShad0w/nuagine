import fr.nuagine.ambiance.NuagineAmbiance; import fr.nuagine.api.Api; import org.bukkit.Bukkit; import org.bukkit.command.*;
/** Pour les robots seulement : joue le rôle de l'Arbre-cœur. /essaideb JOUEUR CLE (0 = île qui n'existe pas). */
public class Essai extends org.bukkit.plugin.java.JavaPlugin {
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        var n = (NuagineAmbiance) Bukkit.getPluginManager().getPlugin("NuagineAmbiance"); int i = a[0].equals("0") ? 999999 : Api.get().ile(Bukkit.getPlayer(a[0]).getUniqueId()).id();
        try { getLogger().info("DEB " + n.debloquer(i, a[1]) + " " + n.debloquee(i, a[1])); } catch (IllegalArgumentException e) { getLogger().info("DEB " + e.getMessage()); } return true;
    }
}
