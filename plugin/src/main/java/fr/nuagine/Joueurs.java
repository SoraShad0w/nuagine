package fr.nuagine;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;

/** Arrivée, réapparition, limites visibles, accès aux îles fermées. */
final class Joueurs implements Listener {
    private final Nuagine pl; private final Map<UUID, Ile> zone = new HashMap<>(); private final Map<UUID, Integer> bord = new HashMap<>();
    Joueurs(Nuagine pl) { this.pl = pl; Bukkit.getScheduler().runTaskTimer(pl, () -> pl.monde.getPlayers().forEach(this::limites), 20, 10); }

    /** Texte flottant du spawn posé par une ancienne version : mis au nom actuel, jamais doublé. */
    @EventHandler public void textes(org.bukkit.event.world.EntitiesLoadEvent e) { if (e.getWorld() == pl.monde) nommer(e.getEntities()); }
    void nommer(Collection<? extends org.bukkit.entity.Entity> l) {
        var brut = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText();
        for (var x : l) if (x instanceof org.bukkit.entity.TextDisplay t && brut.serialize(t.text()).startsWith("Nuagine\nTape /menu")) t.text(Construction.accueil());
    }

    @EventHandler public void arrivee(PlayerJoinEvent e) {
        Player p = e.getPlayer(); e.joinMessage(Msg.mm("<#8fdc7a>+</#8fdc7a> <#ffe9dc>%s", p.getName()));
        if (pl.iles.doitVider(p.getUniqueId())) pl.iles.vider(p);
        Ile i = pl.iles.de(p);
        if (i != null) { String n = p.getName(); if (i.chef.equals(p.getUniqueId()) ? !n.equals(i.nomChef) : !n.equals(i.membres.get(p.getUniqueId()))) { if (i.chef.equals(p.getUniqueId())) i.nomChef = n; else i.membres.put(p.getUniqueId(), n); pl.iles.sauver(i); } }
        if (!p.hasPlayedBefore() || p.getWorld() != pl.monde || interdit(p, pl.iles.a(p.getLocation()))) pl.tp.direct(p, pl.spawn);
        if (!p.hasPlayedBefore()) Msg.ok(p, "Bienvenue ! Tape <#ffd9a8>/menu</#ffd9a8> pour créer ton île.");
        else Bukkit.getScheduler().runTaskLater(pl, () -> { if (p.isOnline()) pl.marche.prevenir(p); }, 60);
    }
    @EventHandler public void depart(PlayerQuitEvent e) { e.quitMessage(Msg.mm("<#ff8a80>-</#ff8a80> <#ffe9dc>%s", e.getPlayer().getName())); zone.remove(e.getPlayer().getUniqueId()); bord.remove(e.getPlayer().getUniqueId()); pl.tp.annuler(e.getPlayer()); }
    @EventHandler public void reapparition(PlayerRespawnEvent e) {
        if (e.getPlayer().getWorld() != pl.monde && !e.isMissingRespawnBlock() && e.isBedSpawn()) return;
        Ile i = pl.iles.de(e.getPlayer()); e.setRespawnLocation(i != null && !i.enConstruction ? i.arrivee(pl.monde) : pl.spawn);
    }
    /** Accroupi + touche d'échange de main (F) = menu. */
    @EventHandler public void raccourci(PlayerSwapHandItemsEvent e) { if (e.getPlayer().isSneaking()) { e.setCancelled(true); Menus.principal(pl, e.getPlayer()); } }

    private boolean interdit(Player p, Ile i) { return i != null && !i.estMembre(p.getUniqueId()) && !Protection.bypass(p) && (!i.ouverte || i.bannis.contains(p.getUniqueId())); }
    private void limites(Player p) {
        Ile i = pl.iles.a(p.getLocation());
        if (interdit(p, i)) { pl.tp.direct(p, pl.spawn); Msg.non(p, "Cette île est fermée."); return; }
        UUID u = p.getUniqueId();
        if (zone.put(u, i) != i) { bord.remove(u); p.setWorldBorder(null); if (i != null && !i.estMembre(u)) p.sendActionBar(Msg.mm("<#ffe9dc>Île de <#ff9fc0>%s", i.nomChef)); }
        // la limite n'apparaît qu'en approchant du bord, pour garder un beau ciel
        boolean pres = i != null && i.taille / 2.0 - Math.max(Math.abs(p.getLocation().getX() - i.x), Math.abs(p.getLocation().getZ() - i.z)) < 24;
        if (pres && !Objects.equals(bord.put(u, i.taille), i.taille)) { WorldBorder b = Bukkit.createWorldBorder(); b.setCenter(i.x, i.z); b.setSize(i.taille); b.setWarningDistance(0); p.setWorldBorder(b); }
        else if (!pres && bord.remove(u) != null) p.setWorldBorder(null);
    }
}
