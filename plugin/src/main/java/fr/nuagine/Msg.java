package fr.nuagine;

import fr.nuagine.api.Textes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

/** Raccourcis vers les textes de l'API. */
final class Msg {
    static final MiniMessage MM = MiniMessage.miniMessage();
    static final String PREFIXE = Textes.PREFIXE;
    static Component mm(String s, Object... a) { return Textes.mm(s, a); }
    static void ok(CommandSender p, String s, Object... a) { Textes.ok(p, s, a); }
    static void non(CommandSender p, String s, Object... a) { Textes.non(p, s, a); }
}
