package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

final class Commandes implements TabExecutor {
    private static final List<String> SOUS = List.of("aide", "creer", "inviter", "accepter", "retirer", "quitter", "transferer", "visiter", "ouvrir", "fermer", "arrivee", "expulser", "bannir", "debannir", "supprimer");
    private final Nuagine pl; Commandes(Nuagine pl) { this.pl = pl; }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (c.getName().equals("nuagine")) return admin(s, a);
        if (!(s instanceof Player p)) { s.sendMessage("Commande réservée aux joueurs."); return true; }
        switch (c.getName()) { case "menu" -> Menus.principal(pl, p); case "spawn" -> pl.tp.vers(p, pl.spawn); default -> ile(p, a); }
        return true;
    }

    private void ile(Player p, String[] a) {
        String k = a.length == 0 ? "" : a[0].toLowerCase(Locale.ROOT), x = a.length > 1 ? a[1] : null; Ile i = pl.iles.de(p);
        switch (k) {
            case "" -> Menus.maison(pl, p);
            case "creer" -> { if (i != null) Msg.non(p, "Tu as déjà une île."); else if (x != null && Construction.NOMS.containsKey(x.toLowerCase(Locale.ROOT))) pl.iles.creer(p, x.toLowerCase(Locale.ROOT)); else Menus.creation(pl, p); }
            case "inviter" -> { Player j = enLigne(p, x); if (j != null) pl.iles.inviter(p, j); }
            case "accepter" -> pl.iles.accepter(p, x);
            case "quitter" -> Menus.quitter(pl, p);
            case "supprimer" -> Menus.supprimer(pl, p);
            case "arrivee" -> Menus.arrivee(pl, p);
            case "ouvrir", "fermer" -> { if (Menus.chef(pl, p)) Menus.ouvrir(pl, i, k.equals("ouvrir")); }
            case "visiter" -> { if (x == null) Menus.visites(pl, p, 0); else Menus.visiter(pl, p, pl.iles.parChef(x)); }
            case "retirer", "transferer" -> { if (!Menus.chef(pl, p)) return; UUID u = membre(i, x); if (u == null) Msg.non(p, "Ce joueur n'est pas dans ton équipe."); else if (k.equals("retirer")) pl.iles.retirer(i, u); else pl.iles.transferer(i, u); }
            case "expulser", "bannir" -> {
                if (i == null) { Msg.non(p, "Tu n'as pas d'île."); return; } if (k.equals("bannir") && !Menus.chef(pl, p)) return;
                Player j = enLigne(p, x); if (j == null) return; if (i.estMembre(j.getUniqueId())) { Msg.non(p, "Cette personne fait partie de l'équipe."); return; }
                if (k.equals("bannir")) { i.bannis.add(j.getUniqueId()); pl.iles.sauver(i); }
                if (pl.iles.a(j.getLocation()) == i && !Protection.bypass(j)) { pl.tp.direct(j, pl.spawn); Msg.ok(j, "Tu as été renvoyé au spawn par %s.", p.getName()); }
                Msg.ok(p, k.equals("bannir") ? "%s ne peut plus venir sur l'île." : "%s a été renvoyé au spawn.", j.getName());
            }
            case "debannir" -> { if (!Menus.chef(pl, p)) return; if (x != null && i.bannis.remove(Bukkit.getOfflinePlayer(x).getUniqueId())) { pl.iles.sauver(i); Msg.ok(p, "%s peut revenir.", x); } else Msg.non(p, "Ce joueur n'est pas banni."); }
            default -> { Msg.ok(p, "Commandes de l'île :"); for (String t : new String[]{"/menu <gray>- menu principal (ou accroupi + F)", "/ile <gray>- rejoindre ton île", "/ile creer, supprimer, quitter", "/ile inviter, retirer, transferer <gray>[joueur]", "/ile visiter <gray>[joueur]</gray>, ouvrir, fermer, arrivee", "/ile expulser, bannir, debannir <gray>[joueur]", "/spawn"}) p.sendMessage(Msg.mm("<#ffd9a8> " + t)); }
        }
    }
    private static UUID membre(Ile i, String n) { if (n != null) for (var e : i.membres.entrySet()) if (e.getValue().equalsIgnoreCase(n)) return e.getKey(); return null; }
    private static Player enLigne(Player p, String n) { Player j = n == null ? null : Bukkit.getPlayerExact(n); if (j == null) Msg.non(p, n == null ? "Précise un pseudo." : "Ce joueur n'est pas en ligne."); return j; }

    private boolean admin(CommandSender s, String[] a) {
        String k = a.length == 0 ? "" : a[0];
        switch (k) {
            case "recharger" -> { pl.reloadConfig(); Msg.ok(s, "Configuration rechargée (le pack demande un redémarrage)."); }
            case "maj" -> pl.maj.verifier(s);
            case "bypass" -> { if (s instanceof Player p) { boolean o = Protection.BYPASS.add(p.getUniqueId()) || !Protection.BYPASS.remove(p.getUniqueId()); Msg.ok(p, o ? "Protection ignorée pour toi." : "Protection de nouveau active."); } }
            case "tp", "supprimer" -> {
                Ile i = a.length > 1 ? pl.iles.parChef(a[1]) : null; if (i == null) { Msg.non(s, "Île introuvable."); return true; }
                if (k.equals("tp")) { if (s instanceof Player p) { Protection.BYPASS.add(p.getUniqueId()); pl.tp.direct(p, i.arrivee(pl.monde)); Msg.ok(p, "Protection ignorée pour toi (/nuagine bypass pour la remettre)."); } }
                else if (a.length > 2 && a[2].equals("confirmer")) { pl.iles.supprimer(i); Msg.ok(s, "Île de %s supprimée.", i.nomChef); }
                else Msg.non(s, "Pour confirmer : /nuagine supprimer %s confirmer", i.nomChef);
            }
            default -> Msg.ok(s, "/nuagine maj, bypass, recharger, tp [chef], supprimer [chef]");
        }
        return true;
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        List<String> o = new ArrayList<>(); if (a.length == 0) return o;
        if (c.getName().equals("ile")) { if (a.length == 1) o.addAll(SOUS); else if (a.length == 2 && a[0].equals("creer")) o.addAll(Construction.NOMS.keySet()); else if (a.length == 2) return null; }
        else if (c.getName().equals("nuagine")) { if (a.length == 1) o.addAll(List.of("maj", "bypass", "recharger", "tp", "supprimer")); else if (a.length == 2) return null; }
        String d = a[a.length - 1].toLowerCase(Locale.ROOT); o.removeIf(t -> !t.startsWith(d)); return o;
    }
}
