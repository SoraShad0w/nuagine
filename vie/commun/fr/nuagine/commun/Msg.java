package fr.nuagine.commun;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.*;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Messages au style de Nuagine. */
public final class Msg {
    private Msg() {}
    public static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String PREFIXE = "<#ff7f9f><b>Nuagine</b></#ff7f9f> <#c9a0ae>›</#c9a0ae> <#ffe9dc>";
    /** Remplace %s par des valeurs en texte brut : jamais interprétées comme du formatage. */
    public static Component mm(String s, Object... a) {
        var r = new TagResolver[a.length];
        for (int i = 0; i < a.length; i++) { s = s.replaceFirst("%s", "<v" + i + ">"); r[i] = a[i] instanceof Component c ? Placeholder.component("v" + i, c) : Placeholder.unparsed("v" + i, String.valueOf(a[i])); }
        return MM.deserialize(s, r);
    }
    public static void ok(CommandSender p, String s, Object... a) { p.sendMessage(mm(PREFIXE + s, a)); }
    public static void non(CommandSender p, String s, Object... a) {
        p.sendMessage(mm(PREFIXE + "<#ff8a80>" + s, a));
        if (p instanceof Player j) j.playSound(j, Sound.BLOCK_NOTE_BLOCK_BASS, .6f, .8f);
    }
    /** Durée lisible : « 2 j 3 h », « 4 min 05 s ». */
    public static String duree(long ms) {
        long s = Math.max(0, (ms + 999) / 1000), m = s / 60, h = m / 60;
        return h >= 24 ? h / 24 + " j " + h % 24 + " h" : h > 0 ? h + " h " + m % 60 + " min" : m > 0 ? m + " min" + (m < 10 && s % 60 > 0 ? String.format(" %02d s", s % 60) : "") : s + " s";
    }
}
