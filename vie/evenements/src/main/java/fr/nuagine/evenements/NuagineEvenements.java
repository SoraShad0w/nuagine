package fr.nuagine.evenements;

import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import fr.nuagine.evenements.Calendrier.Prevu;
import java.time.*;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

/** Lance les événements du calendrier, un seul à la fois. */
public final class NuagineEvenements extends JavaPlugin implements Listener {
    private Calendrier calendrier; private Evenement encours; private Prevu prochain; private long rappel = Long.MAX_VALUE; private int temps;

    private Api api;

    @Override public void onEnable() {
        api = Api.get(); saveDefaultConfig(); charger(); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "evenements", new Bouton("Événements", Material.FIREWORK_ROCKET, p -> resume(), p -> { p.closeInventory(); montrer(p); }));
        Bukkit.getScheduler().runTaskTimer(this, this::battre, 20, 5);
    }
    @Override public void onDisable() { if (encours != null) arreter(); }      // les gains sont donnés même si le serveur s'arrête
    private void charger() {
        reloadConfig(); ZoneId z; try { z = ZoneId.of(getConfig().getString("fuseau", "Europe/Paris")); } catch (DateTimeException e) { z = ZoneId.of("Europe/Paris"); getLogger().warning("Fuseau inconnu, Europe/Paris utilisé."); }
        calendrier = new Calendrier(z, getConfig().getStringList("calendrier")); for (String s : calendrier.ignores) getLogger().warning("config.yml, rendez-vous ignoré : " + s); suivant();
    }
    @EventHandler public void recharger(RechargerEvent e) { charger(); }
    @EventHandler public void action(ActionEvent e) { if (encours instanceof Concours c) c.compter(e.joueur(), e.type(), e.nombre()); }
    @EventHandler public void depart(org.bukkit.event.player.PlayerQuitEvent e) { if (encours != null) encours.partir(e.getPlayer().getUniqueId()); }
    void payer(UUID u, long n, String raison) { api.gagner(u, n); getLogger().info("Gain : " + u + " " + n + " (" + raison + ")"); }
    private void suivant() { var l = calendrier.suivants(Instant.now(), 1); prochain = l.isEmpty() ? null : l.getFirst(); rappel = Long.MAX_VALUE; }

    void annoncer(String s, Object... a) { Bukkit.getConsoleSender().sendMessage(Textes.mm(Textes.PREFIXE + s, a)); for (Player p : Bukkit.getOnlinePlayers()) if (Reglage.EVENEMENTS.actif(p)) Textes.ok(p, s, a); }

    private void battre() {
        temps++; long now = System.currentTimeMillis();
        if (encours != null) { if (now >= encours.fin) arreter(); else encours.battre(temps); }
        if (temps % 4 != 0) return;
        if (prochain != null) {
            long r = prochain.ms() - now;
            if (r <= 0) { Type t = prochain.type(); boolean frais = r > -60_000; suivant(); if (frais && encours == null && Bukkit.getOnlinePlayers().size() >= Math.max(1, getConfig().getInt("joueurs-minimum"))) lancer(t, 0); }
            else for (long s : new long[]{60_000, 600_000}) if (r <= s && rappel > s) { rappel = s; if (r > s - 5_000) annoncer("<#ff9fc0>%s</#ff9fc0> dans %s !", prochain.type().nom, Duree.de(r)); break; }
        }
        afficher();
    }
    /** Lignes montrées par NuagineTableau ; « en cours » : NuagineAmbiance s'efface. */
    private void afficher() {
        api.monde().setMetadata("nuagine_evenement_en_cours", new FixedMetadataValue(this, encours != null));
        var l = new ArrayList<Component>();
        if (encours != null) { long s = Math.max(0, encours.fin - System.currentTimeMillis()) / 1000; l.add(Textes.mm("<#ff9fc0>%s", encours.nom)); l.add(Textes.mm("<#e8cdd6>Fin dans  <white>%s", String.format("%d:%02d", s / 60, s % 60))); }
        else if (prochain != null) { l.add(Textes.mm("<#e8cdd6>%s", prochain.type().nom)); l.add(Textes.mm("<white>%s", calendrier.quand(prochain))); }
        api.monde().setMetadata("nuagine_evenement", new FixedMetadataValue(this, List.copyOf(l)));
    }

    private void lancer(Type t, int minutes) {
        boolean pluie = t == Type.PLUIE; int m = minutes > 0 ? minutes : Math.max(1, getConfig().getInt(pluie ? "pluie.minutes" : "concours.minutes")); long fin = System.currentTimeMillis() + m * 60_000L;
        encours = pluie ? new Pluie(this, fin) : new Concours(this, t, fin); annoncer("<#ff9fc0>%s</#ff9fc0> pendant %s min. " + encours.regle(), encours.nom, m);
        for (Player p : Bukkit.getOnlinePlayers()) if (Reglage.EVENEMENTS.actif(p)) { p.showTitle(Title.title(Textes.mm("<#ff9fc0>%s", encours.nom), Textes.mm("<#ffe9dc>%s", t.regle))); p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1, 1.2f); }
    }
    private void arreter() { Evenement e = encours; encours = null; e.terminer(); }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (a.length > 0 && s.hasPermission("nuagine.evenements.admin")) {
            switch (a[0].toLowerCase(Locale.ROOT)) {
                case "lancer" -> {
                    Type t; try { t = Type.valueOf(a[1].toUpperCase(Locale.ROOT)); } catch (RuntimeException e) { Textes.non(s, "Écris : /evenement lancer [peche, recolte, mine, bois ou pluie] [minutes]"); return true; }
                    if (encours != null) Textes.non(s, "Un événement est déjà en cours."); else { lancer(t, a.length > 2 && a[2].matches("[0-9]{1,3}") ? Math.clamp(Integer.parseInt(a[2]), 1, 120) : 0); Textes.ok(s, "C'est lancé."); }
                }
                case "arreter" -> { if (encours == null) Textes.non(s, "Aucun événement en cours."); else { arreter(); Textes.ok(s, "Événement terminé."); } }
                case "recharger" -> { charger(); Textes.ok(s, "Calendrier rechargé."); }
                default -> Textes.non(s, "Écris : /evenement lancer, arreter ou recharger");
            }
            return true;
        }
        montrer(s); return true;
    }
    /** Résumé montré dans le menu Activités. */
    private List<String> resume() {
        var l = new ArrayList<String>(); if (encours != null) l.add(Textes.OUI + encours.nom + " en cours !");
        for (Prevu p : calendrier.suivants(Instant.now(), 3)) l.add(p.type().nom + " : " + Textes.OR + calendrier.quand(p)); l.add(Textes.CLIC + "tout voir"); return l;
    }
    private void montrer(CommandSender s) {
        if (encours != null) Textes.ok(s, "En ce moment : <#ff9fc0>%s</#ff9fc0>, encore %s. " + encours.regle(), encours.nom, Duree.de(encours.fin - System.currentTimeMillis()));
        var l2 = calendrier.suivants(Instant.now(), 4); if (l2.isEmpty()) { Textes.ok(s, "Aucun événement prévu."); return; }
        Textes.ok(s, "Prochains événements :"); for (Prevu p : l2) s.sendMessage(Textes.mm("  <#ff9fc0>%s</#ff9fc0>  <#ffe9dc>%s", p.type().nom, calendrier.quand(p)));
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("nuagine.evenements.admin")) return List.of(); var o = new ArrayList<String>();
        if (a.length == 1) o.addAll(List.of("lancer", "arreter", "recharger")); else if (a.length == 2 && a[0].equals("lancer")) for (Type t : Type.values()) o.add(t.name().toLowerCase(Locale.ROOT));
        o.removeIf(x -> !x.startsWith(a[a.length - 1].toLowerCase(Locale.ROOT))); return o;
    }
}
