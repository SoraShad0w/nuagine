package fr.nuagine.quetes;

import com.google.gson.Gson;
import fr.nuagine.api.*;
import java.time.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Trois quêtes par jour et une aventure en étapes. Les quêtes sont dans config.yml ; les actions sont reconnues par Nuagine (ActionEvent). */
public final class NuagineQuetes extends JavaPlugin implements Listener {
    record Quete(String cle, String type, int but, long gain, Material icone, String texte, boolean facile) {}
    /** Avancée d'un joueur. */
    static final class Fiche { String jour = ""; List<String> tirage = new ArrayList<>(); Map<String, Integer> avance = new HashMap<>(); Set<String> faites = new HashSet<>(); int etape, compteur; }

    Api api; private Donnees donnees; private MenuQuetes menu; private final Gson gson = new Gson();
    private final Map<UUID, Fiche> fiches = new HashMap<>(); private final Set<UUID> sales = new HashSet<>();
    private final Map<String, Quete> jour = new LinkedHashMap<>(); final List<Quete> aventure = new ArrayList<>(); long bonus; private int confirme;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> fiches.put(UUID.fromString(k), gson.fromJson(v, Fiche.class)));
        saveDefaultConfig(); charger(); menu = new MenuQuetes(this); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "quetes", new Bouton("Quêtes", Material.WRITABLE_BOOK, p -> List.of("Des objectifs chaque jour", "et une aventure à suivre.", "Quêtes du jour finies : " + faites(p.getUniqueId()) + "/" + duJour(p.getUniqueId()).size(), Textes.CLIC + "ouvrir"), menu::ouvrir));
        getServer().getScheduler().runTaskTimer(this, () -> sauver(), 600, 600);
    }
    @Override public void onDisable() { if (donnees != null) sauver(); }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { if (s instanceof Player p) menu.ouvrir(p); else s.sendMessage("Commande réservée aux joueurs."); return true; }
    @EventHandler public void recharger(RechargerEvent e) { reloadConfig(); charger(); }

    private void charger() {
        jour.clear(); aventure.clear(); bonus = Math.max(0, getConfig().getLong("bonus")); confirme = getConfig().getInt("confirme");
        for (Quete q : lire("jour")) if (q.cle.isEmpty() || jour.putIfAbsent(q.cle, q) != null) getLogger().warning("config.yml, quête du jour sans clé ou en double : " + q.texte);
        aventure.addAll(lire("aventure"));
    }
    private List<Quete> lire(String liste) {
        var l = new ArrayList<Quete>();
        for (Map<?, ?> m : getConfig().getMapList(liste)) try {
            Material i = Material.matchMaterial(String.valueOf(m.get("icone"))); int but = ((Number) m.get("but")).intValue(); long gain = ((Number) m.get("gain")).longValue(); if (but < 1 || gain < 0) throw new IllegalArgumentException();
            l.add(new Quete(m.get("cle") == null ? "" : "" + m.get("cle"), m.get("type").toString(), but, gain, i == null || !i.isItem() ? Material.PAPER : i, m.get("texte").toString(), Boolean.TRUE.equals(m.get("facile"))));
        } catch (RuntimeException e) { getLogger().warning("config.yml, quête ignorée : " + m); }
        return l;
    }

    // ---------- données ----------
    Fiche fiche(UUID u) { return fiches.computeIfAbsent(u, k -> new Fiche()); }
    private Ecriture ligne(UUID u) { sales.remove(u); return donnees.ligne("" + u, gson.toJson(fiche(u))); }
    private void sauver() { donnees.ecrire(List.copyOf(sales).stream().map(this::ligne).toArray(Ecriture[]::new)); }
    @EventHandler public void depart(PlayerQuitEvent e) { if (sales.contains(e.getPlayer().getUniqueId())) donnees.ecrire(ligne(e.getPlayer().getUniqueId())); }

    // ---------- quêtes du jour ----------
    /** Tirage gardé pour toute la journée, à l'heure de Paris. */
    List<Quete> duJour(UUID u) {
        Fiche f = fiche(u); String j = LocalDate.now(ZoneId.of("Europe/Paris")).toString();
        if (!f.jour.equals(j) || !jour.keySet().containsAll(f.tirage)) {
            var l = new ArrayList<String>(); for (Quete q : jour.values()) if (q.facile || f.etape >= confirme) l.add(q.cle);
            if (!f.jour.equals(j)) { f.tirage.clear(); f.avance.clear(); f.faites.clear(); } else f.tirage.retainAll(jour.keySet());     // quête retirée de la liste en cours de journée
            l.removeAll(f.tirage); Collections.shuffle(l, new Random(u.hashCode() * 31L + j.hashCode())); while (f.tirage.size() < 3 && !l.isEmpty()) f.tirage.add(l.removeFirst()); f.jour = j; sales.add(u);
        }
        return f.tirage.stream().map(jour::get).toList();
    }
    long faites(UUID u) { var l = duJour(u); Fiche f = fiche(u); return l.stream().filter(q -> f.faites.contains(q.cle)).count(); }

    @EventHandler public void action(ActionEvent e) {
        Player p = e.joueur(); UUID u = p.getUniqueId(); Fiche f = fiche(u); var l = duJour(u); int finies = 0;
        for (Quete q : l) {
            if (!q.type.equals(e.type()) || f.faites.contains(q.cle)) continue; int v = Math.min(q.but, f.avance.merge(q.cle, e.nombre(), Integer::sum)); f.avance.put(q.cle, v); sales.add(u);
            if (v < q.but) continue; f.faites.add(q.cle); finies++; boolean tout = faites(u) == l.size(); recompenser(p, q.texte, q.gain + (tout ? bonus : 0));
            if (tout) Textes.ok(p, "Toutes les quêtes du jour sont finies : bonus de %s compris !", Textes.petales(bonus));
        }
        if (f.etape < aventure.size() && aventure.get(f.etape).type.equals(e.type())) { f.compteur = (int) Math.min(aventure.get(f.etape).but, (long) f.compteur + e.nombre()); sales.add(u); avancer(p); }
        if (finies > 0) api.action(p, "QUETE", finies);
    }
    private void recompenser(Player p, String texte, long gain) {
        api.gagner(p.getUniqueId(), gain, ligne(p.getUniqueId()));
        Textes.ok(p, "<#8fdc7a>Quête réussie</#8fdc7a> : %s. <#ffd9a8>+%s</#ffd9a8>", texte, Textes.petales(gain)); p.playSound(p, Sound.UI_TOAST_CHALLENGE_COMPLETE, .4f, 1.4f);
    }

    // ---------- aventure ----------
    /** Avancée de l'étape en cours ; un niveau se lit directement, le reste se compte. */
    int avance(UUID u) {
        Fiche f = fiche(u); if (f.etape >= aventure.size()) return 0; Quete q = aventure.get(f.etape); return Math.min(q.but, api.valeur(u, q.type).orElse(f.compteur));
    }
    void avancer(Player p) {
        UUID u = p.getUniqueId(); Fiche f = fiche(u);
        while (f.etape < aventure.size() && avance(u) >= aventure.get(f.etape).but) {
            Quete q = aventure.get(f.etape); f.etape++; f.compteur = 0; recompenser(p, q.texte, q.gain);
            if (f.etape < aventure.size()) Textes.ok(p, "Étape suivante : %s.", aventure.get(f.etape).texte); else Textes.ok(p, "<#ff9fc0>Tu as terminé toute l'aventure, bravo !");
        }
    }
}
