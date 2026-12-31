package fr.nuagine.chat;

import fr.nuagine.api.*;
import java.text.Normalizer;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.*;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/** Le titre choisi par un joueur parmi ceux qu'il a gagnés, montré devant son nom. Seule la clé est gardée, dans les données du joueur. */
final class Titres {
    record Titre(String cle, String nom, TextColor couleur) { Component texte() { return Component.text(nom, couleur); } }
    private static final NamespacedKey CHOIX = new NamespacedKey("nuagine", "titre");

    private static final String[] METIERS = {"mineur", "bûcheron", "fermier", "éleveur", "chasseur", "pêcheur", "aventurier"}, LEGENDES = {"de la mine", "des forêts", "des moissons", "des troupeaux", "de la nuit", "des eaux", "des sanctuaires"}, RANGS = {"apprenti", "maitre", "legende"};
    private static final TextColor[] COULEURS = {TextColor.color(0xa8d8a0), TextColor.color(0x9fc8ff), TextColor.color(0xffd45e)};

    /** Titres gagnés. NuagineMetiers donne un nombre où chaque titre est un bit : 3 × métier + rang. Sans lui, aucun titre. */
    private List<Titre> gagnes(UUID u) {
        int v = Api.get().valeur(u, "TITRES_METIERS").orElse(0); var l = new ArrayList<Titre>();
        for (int k = 0; k < METIERS.length * 3; k++) if ((v >> k & 1) == 1) { int m = k / 3, r = k % 3; l.add(new Titre(RANGS[r] + "-" + Normalizer.normalize(METIERS[m], Normalizer.Form.NFD).replaceAll("\\p{M}", ""), r == 2 ? "Légende " + LEGENDES[m] : (r == 1 ? "Maître " : "Apprenti ") + METIERS[m], COULEURS[r])); }
        // NuagineAventure : un bit par chapitre. Un titre secret n'est jamais annoncé ici avant d'être gagné.
        if ((Api.get().valeur(u, "TITRES_AVENTURE").orElse(0) & 1) == 1) l.add(new Titre("oreille-fine", "Oreille fine", TextColor.color(0xd9a8ff)));
        return l;
    }

    /** Titre à montrer, ou null : rien de choisi, ou titre que le joueur n'a plus. */
    Titre de(Player p) { String k = p.getPersistentDataContainer().get(CHOIX, PersistentDataType.STRING); return k == null ? null : par(p, k); }
    private Titre par(Player p, String k) { for (Titre t : gagnes(p.getUniqueId())) if (t.cle.equalsIgnoreCase(k)) return t; return null; }
    List<String> cles(Player p) { var l = new ArrayList<String>(); for (Titre t : gagnes(p.getUniqueId())) l.add(t.cle); if (!l.isEmpty()) l.add("aucun"); return l; }

    void commande(Player p, String[] a) {
        var l = gagnes(p.getUniqueId()); if (l.isEmpty()) { Textes.non(p, "Tu n'as pas encore gagné de titre."); return; }
        if (a.length > 0) {
            if (a[0].equalsIgnoreCase("aucun")) { p.getPersistentDataContainer().remove(CHOIX); Textes.ok(p, "Aucun titre devant ton nom."); return; }
            Titre t = par(p, a[0]); if (t == null) { Textes.non(p, "Tu n'as pas ce titre. Écris /titre pour voir les tiens."); return; }
            p.getPersistentDataContainer().set(CHOIX, PersistentDataType.STRING, t.cle); Textes.ok(p, "Titre choisi : %s.", t.texte()); return;
        }
        Titre x = de(p); Textes.ok(p, "Tes titres :"); for (Titre t : l) p.sendMessage(ligne(t.texte(), t.cle, t.equals(x))); p.sendMessage(ligne(Component.text("Aucun titre", TextColor.color(0xc9a0ae)), "aucun", x == null));
    }
    private static Component ligne(Component nom, String cle, boolean choisi) { return Textes.mm(choisi ? "  %s  <#8fdc7a>choisi" : "  %s", nom).hoverEvent(HoverEvent.showText(Textes.mm("<#ffd9a8>Clic : choisir"))).clickEvent(ClickEvent.runCommand("/titre " + cle)); }
}
