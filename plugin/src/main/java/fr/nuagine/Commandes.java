package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

final class Commandes implements TabExecutor {
    private static final List<String> SOUS = List.of("aide", "creer", "inviter", "accepter", "retirer", "quitter", "transferer", "visiter", "ouvrir", "fermer", "arrivee", "expulser", "bannir", "debannir", "supprimer", "niveau", "ameliorer");
    private final Nuagine pl; Commandes(Nuagine pl) { this.pl = pl; }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (c.getName().equals("nuagine")) return admin(s, a);
        if (c.getName().equals("solde") && a.length > 0) { UUID u = pl.eco.parNom(a[0]); if (u == null) Msg.non(s, "Joueur inconnu."); else Msg.ok(s, "%s a <#ffd9a8>%s</#ffd9a8>.", pl.eco.nom(u), Economie.f(pl.eco.solde(u))); return true; }
        if (!(s instanceof Player p)) { s.sendMessage("Commande réservée aux joueurs."); return true; }
        switch (c.getName()) { case "menu" -> Menus.principal(pl, p); case "spawn" -> pl.tp.vers(p, pl.spawn);
            case "solde" -> Msg.ok(p, "Tu as <#ffd9a8>%s</#ffd9a8>.", Economie.f(pl.eco.solde(p.getUniqueId())));
            case "payer" -> { long n = a.length > 1 ? Economie.lire(a[1]) : -1; UUID u = a.length > 0 ? pl.eco.parNom(a[0]) : null; if (a.length < 2) Msg.non(p, "Écris : /payer [joueur] [montant]"); else if (u == null) Msg.non(p, "Joueur inconnu."); else pl.eco.payer(p, u, n); }
            case "boutique" -> MenusEco.boutique(pl, p);
            case "vendre" -> MenusEco.vente(pl, p);
            case "metiers" -> MenusProg.metiers(pl, p);
            case "quetes" -> MenusProg.quetes(pl, p);
            case "classement" -> MenusProg.classement(pl, p);
            case "marche" -> { if (a.length > 0 && a[0].equals("vendre")) { var o = new Marche.Mise(p.getInventory().getHeldItemSlot(), p.getInventory().getItemInMainHand().clone(), a.length > 1 ? Economie.lire(a[1]) : -1); if (a.length < 2) Msg.non(p, "Écris : /marche vendre [prix], l'objet en main."); else pl.marche.vendre(p, o); } else MenusEco.marche(pl, p, 0); } default -> ile(p, a); }
        return true;
    }

    private void ile(Player p, String[] a) {
        String k = a.length == 0 ? "" : a[0].toLowerCase(Locale.ROOT), x = a.length > 1 ? a[1] : null; Ile i = pl.iles.de(p);
        switch (k) {
            case "" -> Menus.maison(pl, p);
            case "creer" -> { if (i != null) Msg.non(p, "Tu as déjà une île."); else if (x != null && Construction.NOMS.containsKey(x.toLowerCase(Locale.ROOT))) pl.iles.creer(p, x.toLowerCase(Locale.ROOT)); else Menus.creation(pl, p); }
            case "inviter" -> { Player j = enLigne(p, x); if (j != null) pl.iles.inviter(p, j); }
            case "accepter" -> pl.iles.accepter(p, x);
            case "niveau" -> MenusProg.niveau(pl, p);
            case "ameliorer" -> MenusProg.ameliorations(pl, p);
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
            default -> { Msg.ok(p, "Commandes de l'île :"); for (String t : new String[]{"/menu <gray>- menu principal (ou accroupi + F)", "/ile <gray>- rejoindre ton île", "/ile creer, supprimer, quitter", "/ile inviter, retirer, transferer <gray>[joueur]", "/ile visiter <gray>[joueur]</gray>, ouvrir, fermer, arrivee", "/ile expulser, bannir, debannir <gray>[joueur]", "/spawn", "/boutique, /vendre, /marche, /solde", "/payer <gray>[joueur] [montant]"}) p.sendMessage(Msg.mm("<#ffd9a8> " + t)); }
        }
    }
    private static UUID membre(Ile i, String n) { if (n != null) for (var e : i.membres.entrySet()) if (e.getValue().equalsIgnoreCase(n)) return e.getKey(); return null; }
    private static Player enLigne(Player p, String n) { Player j = n == null ? null : Bukkit.getPlayerExact(n); if (j == null) Msg.non(p, n == null ? "Précise un pseudo." : "Ce joueur n'est pas en ligne."); return j; }

    private boolean admin(CommandSender s, String[] a) {
        String k = a.length == 0 ? "" : a[0];
        switch (k) {
            case "recharger" -> { pl.reloadConfig(); pl.eco.charger(); pl.prog.charger(); Msg.ok(s, "Configuration rechargée (le pack demande un redémarrage)."); }
            case "argent" -> {
                UUID u = a.length > 1 ? pl.eco.parNom(a[1]) : null; long n = a.length > 3 ? Economie.lire(a[3]) : -1; if (u == null || n < 0) { Msg.non(s, "Écris : /nuagine argent [joueur] donner|retirer|definir [montant]"); return true; }
                long v = pl.eco.solde(u); v = switch (a[2]) { case "donner" -> v + n; case "retirer" -> Math.max(0, v - n); case "definir" -> n; default -> -1; }; if (v < 0) { Msg.non(s, "Choisis donner, retirer ou definir."); return true; }
                pl.eco.definir(u, v); Msg.ok(s, "%s a maintenant %s.", pl.eco.nom(u), Economie.f(pl.eco.solde(u)));
            }
            case "xp" -> {
                Player j = a.length > 1 ? Bukkit.getPlayerExact(a[1]) : null; var x = a.length > 2 ? Progression.Metier.de(a[2]) : null; long n = a.length > 3 ? Economie.lire(a[3]) : -1;
                if (j == null || x == null || n < 1) Msg.non(s, "Écris : /nuagine xp [joueur en ligne] [métier] [points]"); else { pl.prog.xp(j, x, (int) Math.min(n, 1_000_000)); Msg.ok(s, "%s : %s niveau %s.", j.getName(), x.nom, pl.prog.niveau(j.getUniqueId(), x)); }
            }
            case "maj" -> pl.maj.verifier(s);
            case "bypass" -> { if (s instanceof Player p) { boolean o = Protection.BYPASS.add(p.getUniqueId()) || !Protection.BYPASS.remove(p.getUniqueId()); Msg.ok(p, o ? "Protection ignorée pour toi." : "Protection de nouveau active."); } }
            case "tp", "supprimer" -> {
                Ile i = a.length > 1 ? pl.iles.parChef(a[1]) : null; if (i == null) { Msg.non(s, "Île introuvable."); return true; }
                if (k.equals("tp")) { if (s instanceof Player p) { Protection.BYPASS.add(p.getUniqueId()); pl.tp.direct(p, i.arrivee(pl.monde)); Msg.ok(p, "Protection ignorée pour toi (/nuagine bypass pour la remettre)."); } }
                else if (a.length > 2 && a[2].equals("confirmer")) { pl.iles.supprimer(i); Msg.ok(s, "Île de %s supprimée.", i.nomChef); }
                else Msg.non(s, "Pour confirmer : /nuagine supprimer %s confirmer", i.nomChef);
            }
            default -> Msg.ok(s, "/nuagine argent, xp, maj, bypass, recharger, tp [chef], supprimer [chef]");
        }
        return true;
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        List<String> o = new ArrayList<>(); if (a.length == 0) return o;
        if (c.getName().equals("ile")) { if (a.length == 1) o.addAll(SOUS); else if (a.length == 2 && a[0].equals("creer")) o.addAll(Construction.NOMS.keySet()); else if (a.length == 2) return null; }
        else if (c.getName().equals("nuagine")) { if (a.length == 1) o.addAll(List.of("argent", "xp", "maj", "bypass", "recharger", "tp", "supprimer")); else if (a.length == 2) return null; else if (a.length == 3 && a[0].equals("argent")) o.addAll(List.of("donner", "retirer", "definir")); }
        else if (c.getName().equals("marche")) { if (a.length == 1) o.add("vendre"); }
        else if ((c.getName().equals("payer") || c.getName().equals("solde")) && a.length == 1) return null;
        String d = a[a.length - 1].toLowerCase(Locale.ROOT); o.removeIf(t -> !t.startsWith(d)); return o;
    }
}
