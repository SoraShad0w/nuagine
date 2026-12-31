package fr.nuagine.metiers;

import static fr.nuagine.api.Textes.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.*;

/** Donne ce que chaque palier rapporte : une seule fois, même après une coupure ou pour des paliers déjà passés. */
final class Recompenses implements Listener {
    private final NuagineMetiers pl; private final NamespacedKey lots;
    Recompenses(NuagineMetiers pl) {
        this.pl = pl; lots = new NamespacedKey(pl, "lots"); pl.getServer().getPluginManager().registerEvents(this, pl);
        // Titres gagnés, un bit chacun : 3 × rang du métier + 0 (Apprenti), 1 (Maître) ou 2 (Légende). Lu par /titre.
        pl.api.fournir(pl, "TITRES_METIERS", this::titres);
    }
    private static final List<Palier> TITRES = List.of(Palier.APPRENTI, Palier.MAITRE, Palier.LEGENDE);
    private int titres(UUID u) { int b = 0; for (Metier m : Metier.values()) for (int k = 0; k < 3; k++) if (a(u, m, TITRES.get(k))) b |= 1 << 3 * m.ordinal() + k; return b; }
    boolean a(UUID u, Metier m, Palier x) { return pl.niveau(u, m) >= x.niveau; }

    /** Le joueur vient de passer du niveau x au niveau y. */
    void monter(Player p, Metier m, int x, int y) {
        for (Palier q : Palier.values()) if (x < q.niveau && y >= q.niveau) annoncer(p, m, q);
        if (y / 10 > x / 10 && Arrays.stream(Palier.values()).noneMatch(q -> q.niveau == y / 10 * 10)) feu(p);
        if (x < Palier.LOT.niveau && y >= Palier.LOT.niveau) lot(p, m); legende(p.getUniqueId(), p.getName());
    }
    private void annoncer(Player p, Metier m, Palier q) {
        var f = Palier.fiche(m); String n = "<#ffb4cf>" + m.nom + " " + q.niveau + "</#ffb4cf> : ";
        switch (q) {
            case LOT -> { }                                    // le message part avec les objets
            case APPRENTI, MAITRE -> { ok(p, n + "tu gagnes le titre " + OR + "« " + q.nomTitre(m) + " »</#ffd9a8>."); feu(p); }
            case POUVOIR -> { ok(p, n + "nouveau pouvoir, " + OR + f.pouvoir() + "</#ffd9a8>. " + String.join(" ", f.aide())); feu(p); }
            case POUVOIR_PLUS -> { ok(p, n + OR + "« " + f.pouvoir() + " »</#ffd9a8> s'améliore. " + String.join(" ", f.aidePlus())); feu(p); clamer("%s atteint le niveau " + OR + q.niveau + "</#ffd9a8> " + OR + m.de() + "</#ffd9a8> !", p); }
            case TROPHEE, DECOR, TROPHEE_OR -> { ok(p, n + OR + "%s</#ffd9a8>. " + (q == Palier.TROPHEE_OR ? "Ton trophée devient doré." : "Prends-le dans /metiers."), q == Palier.TROPHEE ? f.trophee() : q == Palier.DECOR ? f.decor() : f.dore()); feu(p); if (q == Palier.TROPHEE_OR) pl.trophees.rafraichir(p, m); }
            case EFFET -> { ok(p, n + "nouvel effet, " + OR + "%s</#ffd9a8>.", f.effet().toLowerCase(Locale.ROOT)); feu(p); }
            case LEGENDE -> { feu(p); clamer("%s devient " + OR + "« " + q.nomTitre(m) + " »</#ffd9a8> et entre au mur des légendes !", p); }
        }
    }
    private static void clamer(String s, Player p) { for (Player j : Bukkit.getOnlinePlayers()) { ok(j, s, p.getName()); j.playSound(j, Sound.UI_TOAST_CHALLENGE_COMPLETE, .35f, 1.2f); } }
    /** Petit feu d'artifice : particules et son seulement, une vraie fusée peut blesser. */
    private static void feu(Player p) {
        Location l = p.getLocation().add(0, 2.6, 0); p.getWorld().spawnParticle(Particle.FIREWORK, l, 45, .1, .1, .1, .12); p.getWorld().spawnParticle(Particle.CHERRY_LEAVES, l, 20, .8, .4, .8, 0);
        p.getWorld().playSound(l, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, .5f, 1.2f);
    }

    // ---------- petit lot ----------
    /** Noté dans le joueur, donc dans le même fichier que son inventaire : le lot et sa marque sont enregistrés ensemble ou pas du tout. */
    boolean recu(Player p, Metier m) { return donnes(p).contains(m.name()); }
    private List<String> donnes(Player p) { return p.getPersistentDataContainer().getOrDefault(lots, PersistentDataType.LIST.strings(), List.of()); }
    void lot(Player p, Metier m) {
        if (recu(p, m) || !a(p.getUniqueId(), m, Palier.LOT) || p.isDead() || donjon(p)) return; var f = Palier.fiche(m);
        long vides = Arrays.stream(p.getInventory().getStorageContents()).filter(i -> i == null || i.isEmpty()).count();
        if (vides < f.lot().size()) { non(p, "Ton lot %s t'attend. Libère %s cases, puis ouvre /metiers.", m.de(), f.lot().size()); return; }
        var l = new ArrayList<>(donnes(p)); l.add(m.name()); p.getPersistentDataContainer().set(lots, PersistentDataType.LIST.strings(), l);
        for (ItemStack i : f.lot()) p.getInventory().addItem(i.clone());
        pl.api.demanderPoint(); ok(p, "Cadeau %s niveau %s : " + OR + "%s</#ffd9a8>.", m.de(), Palier.LOT.niveau, f.contenu()); p.playSound(p, Sound.ENTITY_ITEM_PICKUP, .8f, 1);
    }
    /** Au donjon, on ne touche pas à l'inventaire : le lot attend la sortie. */
    static boolean donjon(Player p) { return p.getWorld().getName().equals("nuagine_aventure"); }
    @EventHandler public void sortie(org.bukkit.event.player.PlayerChangedWorldEvent e) { if (e.getFrom().getName().equals("nuagine_aventure")) arrivee(e.getPlayer()); }
    /** Paliers passés avant cette version, ou lot resté en attente faute de place. */
    @EventHandler public void arrivee(PlayerJoinEvent e) { arrivee(e.getPlayer()); }
    private void arrivee(Player p) {
        pl.getServer().getScheduler().runTaskLater(pl, () -> { if (p.isOnline()) { legende(p.getUniqueId(), p.getName()); for (Metier m : Metier.ouverts()) lot(p, m); } }, 60);
    }

    // ---------- légendes ----------
    /** Gardées pour toujours : la date est écrite avec les points du joueur, et legendes.yml en est la copie lisible par les autres plugins (mur du spawn). */
    private void legende(UUID u, String nom) {
        boolean neuf = false; for (Metier m : Metier.values()) if (a(u, m, Palier.LEGENDE) && pl.lire(u, m.name() + ":legende") == 0) { pl.noter(u, m.name() + ":legende", System.currentTimeMillis()); neuf = true; }
        if (neuf) ecrire(u, nom);
    }
    private void ecrire(UUID u, String nom) {
        var f = new java.io.File(pl.getDataFolder(), "legendes.yml"); var ancien = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f); var y = new org.bukkit.configuration.file.YamlConfiguration(); var l = new ArrayList<Map<String, Object>>();
        for (UUID j : pl.joueurs()) for (Metier m : Metier.values()) {
            long d = pl.lire(j, m.name() + ":legende"); if (d == 0) continue; String n = j.equals(u) ? nom : ancien.getMapList("legendes").stream().filter(x -> ("" + j).equals(x.get("uuid"))).map(x -> "" + x.get("joueur")).findFirst().orElseGet(() -> Objects.requireNonNullElse(Bukkit.getOfflinePlayer(j).getName(), "?"));
            var e = new LinkedHashMap<String, Object>(); e.put("joueur", n); e.put("uuid", "" + j); e.put("metier", m.name()); e.put("titre", Palier.LEGENDE.nomTitre(m)); e.put("date", d); l.add(e);
        }
        l.sort(Comparator.comparingLong(e -> (Long) e.get("date"))); y.set("legendes", l); try { y.save(f); } catch (java.io.IOException e) { pl.getLogger().warning("legendes.yml non écrit : " + e.getMessage()); }
    }
}
