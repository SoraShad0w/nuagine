package fr.nuagine.cadeau;

import com.google.gson.Gson;
import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import java.time.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

/** Un cadeau par jour. La date du dernier est enregistrée dans la même écriture que les pétales : il ne peut pas être pris deux fois. */
public final class NuagineCadeau extends JavaPlugin implements Listener {
    record Jour(long petales, List<ItemStack> objets) {}
    private static final class Fiche { String dernier = ""; int total; }
    private static final Fond FOND = new Fond("nuagine_cadeau:cadeau", "Cadeau du jour", true), ATTENTE = new Fond("nuagine_cadeau:attente", "Cadeau du jour", true);

    private Api api; private Donnees donnees; private final Gson gson = new Gson(); private final Map<UUID, Fiche> fiches = new HashMap<>(); private final Set<UUID> prevenus = new HashSet<>();
    private final List<Jour> jours = new ArrayList<>(); private ZoneId fuseau; private long attente;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> fiches.put(UUID.fromString(k), gson.fromJson(v, Fiche.class)));
        saveDefaultConfig(); charger(); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "cadeau", new Bouton("Cadeau du jour", Material.CHEST, p -> List.of(etat(p), Textes.CLIC + "ouvrir"), this::menu));
        Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::prevenir), 60, 40);
    }
    private void charger() {
        reloadConfig(); var c = getConfig(); attente = Math.max(0, c.getLong("minutes-de-jeu")) * 60_000; jours.clear();
        try { fuseau = ZoneId.of(c.getString("fuseau", "Europe/Paris")); } catch (DateTimeException e) { fuseau = ZoneId.of("Europe/Paris"); getLogger().warning("Fuseau inconnu, Europe/Paris utilisé."); }
        for (var m : c.getMapList("jours")) {
            var l = new ArrayList<ItemStack>(); long p = m.get("petales") instanceof Number n ? Math.max(0, n.longValue()) : 0;
            if (m.get("objets") instanceof List<?> o) for (Object x : o) try { String[] t = x.toString().trim().split("\\s+"); Material y = Objects.requireNonNull(Material.matchMaterial(t[0])); if (!y.isItem() || y.isAir()) throw new IllegalArgumentException(); l.add(new ItemStack(y, Math.clamp(t.length > 1 ? Integer.parseInt(t[1]) : 1, 1, y.getMaxStackSize()))); } catch (RuntimeException e) { getLogger().warning("config.yml, objet ignoré : " + x); }
            if (jours.size() < 7) jours.add(new Jour(p, l));
        }
        if (jours.isEmpty()) { jours.add(new Jour(50, List.of())); getLogger().warning("config.yml : aucun jour, cadeau de 50 pétales utilisé."); }
    }
    @EventHandler public void recharger(RechargerEvent e) { charger(); }
    @EventHandler public void part(PlayerQuitEvent e) { prevenus.remove(e.getPlayer().getUniqueId()); }

    // ---------- règles ----------
    private String aujourdhui() { return LocalDate.now(fuseau).toString(); }
    private Fiche fiche(UUID u) { return fiches.computeIfAbsent(u, k -> new Fiche()); }
    /** Les dates s'écrivent 2027-01-31 : l'ordre des lettres est l'ordre des jours. Une horloge qui recule ne redonne donc rien. */
    private boolean pris(Player p) { return fiche(p.getUniqueId()).dernier.compareTo(aujourdhui()) >= 0; }
    /** Temps de jeu encore nécessaire avant le premier cadeau. */
    private long manque(Player p) { return fiche(p.getUniqueId()).total > 0 ? 0 : Math.max(0, attente - p.getStatistic(Statistic.PLAY_ONE_MINUTE) * 50L); }
    private boolean pret(Player p) { return !pris(p) && manque(p) == 0; }
    private long minuit() { return Duration.between(Instant.now(), LocalDate.now(fuseau).plusDays(1).atStartOfDay(fuseau)).toMillis(); }
    private String etat(Player p) { return pris(p) ? "Prochain cadeau dans " + Duree.de(minuit()) : manque(p) > 0 ? "Joue encore " + Duree.de(manque(p)) + " pour l'avoir" : Textes.OUI + "Il t'attend !"; }

    private void prevenir(Player p) {
        boolean o = pret(p); p.setMetadata("nuagine_cadeau", new FixedMetadataValue(this, o));     // ligne du tableau de score
        if (!o) prevenus.remove(p.getUniqueId()); else if (prevenus.add(p.getUniqueId())) p.sendMessage(Textes.mm(Textes.PREFIXE + "Ton <#ff9fc0>cadeau du jour</#ff9fc0> t'attend : <#ffd9a8><click:run_command:/cadeau>/cadeau</click>"));
    }

    private void prendre(Player p) {
        if (pris(p)) { Textes.non(p, "Tu as déjà pris ton cadeau. Le prochain arrive dans %s.", Duree.de(minuit())); return; }
        if (manque(p) > 0) { Textes.non(p, "Encore %s de jeu avant ton premier cadeau.", Duree.de(manque(p))); return; }
        UUID u = p.getUniqueId(); Fiche f = fiche(u); int k = f.total % jours.size(); Jour j = jours.get(k);
        f.dernier = aujourdhui(); f.total++; api.gagner(u, j.petales, donnees.ligne(u.toString(), gson.toJson(f)));
        remettre(p, j);
        getLogger().info("Cadeau : " + p.getName() + " jour " + (k + 1) + ", " + j.petales + " pétales");
        Textes.ok(p, "Cadeau du jour ouvert : <#ffd9a8>+%s</#ffd9a8>" + (j.objets.isEmpty() ? "" : " et " + String.join(", ", j.objets.stream().map(NuagineCadeau::nom).toList())) + " !", Textes.petales(j.petales));
        Sons.jouer(p, "petales", Sound.ENTITY_PLAYER_LEVELUP, 1.5f); p.spawnParticle(Particle.CHERRY_LEAVES, p.getLocation().add(0, 2.5, 0), 25, .8, .5, .8, 0); prevenir(p);
    }
    /**
     * Donne les objets ; pétales et « déjà reçu » sont déjà écrits, ensemble. Les objets suivent la sauvegarde normale du serveur : un arrêt brutal peut les faire perdre, jamais les doubler.
     * Seul endroit à changer quand l'API fournira un point de sauvegarde commun.
     */
    private void remettre(Player p, Jour j) { for (ItemStack o : j.objets) api.ranger(p, o.clone()); }
    private static String nom(ItemStack o) { return o.getAmount() + " <lang:" + o.translationKey() + ">"; }

    // ---------- menu ----------
    private void menu(Player p) {
        boolean pret = pret(p); Page m = api.page(p, pret ? FOND : ATTENTE); int n = jours.size(); boolean pris = pris(p); int fait = fiche(p.getUniqueId()).total % n; if (pris && fait == 0) fait = n; int d = 1 + (7 - n) / 2;
        for (int k = 0; k < n; k++) {
            Jour j = jours.get(k); boolean oui = k < fait, ici = k == fait && !pris; var l = new ArrayList<String>(); if (j.petales > 0) l.add(Textes.OR + Textes.petales(j.petales)); for (ItemStack o : j.objets) l.add(nom(o));
            l.add(oui ? Textes.OUI + "Déjà ouvert" : ici ? etat(p) : Textes.GRIS + (k == fait ? "Demain" : "Plus tard")); String[] t = l.toArray(String[]::new);
            if (oui) m.icone(d + k, 1, "oui", Material.LIME_DYE, null, "Jour " + (k + 1), t); else m.image(d + k, 1, j.objets.isEmpty() ? Material.PINK_PETALS : j.objets.getFirst().getType(), j.objets.isEmpty() ? 1 : j.objets.getFirst().getAmount(), ici ? c -> { prendre(p); menu(p); } : null, "Jour " + (k + 1), t);
        }
        // flèche au-dessus du jour en cours, visible sans survol
        ItemStack ici = new ItemStack(Material.HOPPER); if (m.illustre()) ici.editMeta(x -> x.setItemModel(new org.bukkit.NamespacedKey("nuagine_cadeau", "ici"))); int jour = pris ? fait - 1 : fait;
        m.poser(d + jour, 0, m.habiller(ici, "Aujourd'hui : jour " + (jour + 1), etat(p)), null);
        var bas = new ArrayList<>(List.of(etat(p), Textes.GRIS + "Un jour manqué ne fait rien perdre.")); if (pret) bas.add(Textes.CLIC + "ouvrir");
        m.bouton(2, 3, 5, 1, pret ? Material.CHEST : Material.GRAY_DYE, c -> { prendre(p); menu(p); }, pret ? "Ouvrir le cadeau" : "Reviens plus tard", bas.toArray(String[]::new));
        m.bas(() -> api.menu(p, "principal")).ouvrir();
    }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) { if (s instanceof Player p) menu(p); else s.sendMessage("Commande réservée aux joueurs."); return true; }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) { return List.of(); }
}
