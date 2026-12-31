package fr.nuagine.chat;

import fr.nuagine.api.Textes;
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

    /** Titres gagnés. Seul endroit à changer quand l'API les fournira ; d'ici là, personne n'en a et rien ne s'affiche. */
    private List<Titre> gagnes(UUID u) { return List.of(); }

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
