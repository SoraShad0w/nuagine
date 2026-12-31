package fr.nuagine;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class Msg {
    static final MiniMessage MM = MiniMessage.miniMessage();
    static final String PREFIXE = "<#ff7f9f><b>Nuagine</b></#ff7f9f> <#c9a0ae>›</#c9a0ae> <#ffe9dc>";
    /** Remplace %s par des valeurs en texte brut : jamais interprétées comme du formatage. */
    static Component mm(String s, Object... a) {
        var r = new net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[a.length];
        for (int i = 0; i < a.length; i++) { s = s.replaceFirst("%s", "<v" + i + ">"); r[i] = a[i] instanceof Component c ? Placeholder.component("v" + i, c) : Placeholder.unparsed("v" + i, String.valueOf(a[i])); }
        return MM.deserialize(s, r);
    }
    static void ok(CommandSender p, String s, Object... a) { p.sendMessage(mm(PREFIXE + s, a)); }
    static void non(CommandSender p, String s, Object... a) {
        p.sendMessage(mm(PREFIXE + "<#ff8a80>" + s, a));
        if (p instanceof Player j) j.playSound(j, Sound.BLOCK_NOTE_BLOCK_BASS, .6f, .8f);
    }
}
