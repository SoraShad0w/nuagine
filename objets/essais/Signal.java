import org.bukkit.*; import org.bukkit.command.*; import org.bukkit.plugin.java.JavaPlugin;
/** Petit plugin d'essai, jamais publié : /signal JOUEUR TYPE NOMBRE envoie une action comme le ferait un autre plugin (DONJON, MINER...). Assemblé par signaux.sh. */
public final class Signal extends JavaPlugin {
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { fr.nuagine.api.Api.get().action(Bukkit.getPlayer(a[0]), a[1], Integer.parseInt(a[2])); return true; }
}
