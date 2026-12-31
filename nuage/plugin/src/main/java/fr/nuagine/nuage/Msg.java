package fr.nuagine.nuage;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.*;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Mêmes couleurs que Nuagine. */
final class Msg {
    static final MiniMessage MM = MiniMessage.miniMessage();
    static final String PREFIXE = "<#ff7f9f><b>Grand Nuage</b></#ff7f9f> <#c9a0ae>›</#c9a0ae> <#ffe9dc>";
    /** Remplace chaque %s par une valeur en texte brut, jamais interprétée comme du formatage. */
    static Component mm(String s, Object... a) {
        var r = new TagResolver[a.length];
        for (int i = 0; i < a.length; i++) { s = s.replaceFirst("%s", "<v" + i + ">"); r[i] = Placeholder.unparsed("v" + i, String.valueOf(a[i])); }
        return MM.deserialize(s, r);
    }
    static void ok(CommandSender p, String s, Object... a) { p.sendMessage(mm(PREFIXE + s, a)); }
    static void non(CommandSender p, String s, Object... a) {
        p.sendMessage(mm(PREFIXE + "<#ff8a80>" + s, a));
        if (p instanceof Player j) j.playSound(j, Sound.BLOCK_NOTE_BLOCK_BASS, .6f, .8f);
    }
}
