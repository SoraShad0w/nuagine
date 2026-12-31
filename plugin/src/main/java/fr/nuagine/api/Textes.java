package fr.nuagine.api;

import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.*;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Couleurs, messages et nombres au style Nuagine. */
public final class Textes {
    public static final String OR = "<#ffd9a8>", CLIC = OR + "Clic : ", OUI = "<#8fdc7a>", NON = "<#ff8a80>", GRIS = "<#e8cdd6>";
    /** Nom du serveur montré aux joueurs. Les noms techniques restent « Nuagine ». */
    public static final String NOM = "Yunori";
    public static final String PREFIXE = "<#ff7f9f><b>" + NOM + "</b></#ff7f9f> <#c9a0ae>›</#c9a0ae> <#ffe9dc>";
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private Textes() {}

    /** Remplace %s par des valeurs en texte brut : jamais interprétées comme du formatage. */
    public static Component mm(String s, Object... a) {
        var r = new TagResolver[a.length];
        for (int i = 0; i < a.length; i++) { s = s.replaceFirst("%s", "<v" + i + ">"); r[i] = a[i] instanceof Component c ? Placeholder.component("v" + i, c) : Placeholder.unparsed("v" + i, String.valueOf(a[i])); }
        return MM.deserialize(s, r);
    }
    public static void ok(CommandSender p, String s, Object... a) { p.sendMessage(mm(PREFIXE + s, a)); }
    /** Message de refus, avec un son. */
    public static void non(CommandSender p, String s, Object... a) {
        p.sendMessage(mm(PREFIXE + NON + s, a));
        if (p instanceof Player j) j.playSound(j, Sound.BLOCK_NOTE_BLOCK_BASS, .6f, .8f);
    }
    /** À utiliser pour tout texte venant d'un joueur, dans un menu. */
    public static String brut(String s) { return MM.escapeTags(s); }
    /** 12 345 */
    public static String nombre(long n) { return String.format(Locale.ROOT, "%,d", n).replace(',', ' '); }
    /** 1 objet, 3 objets */
    public static String compte(long n, String mot) { return nombre(n) + " " + mot + (n > 1 ? "s" : ""); }
    /** 12 345 ✿ */
    public static String petales(long n) { return nombre(n) + " \u273F"; }
    /** 2,5 % */
    public static String pourcent(double d) { return (d == Math.rint(d) ? "" + (long) d : ("" + d).replace('.', ',')) + " %"; }
}
