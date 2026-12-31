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
        if (x < Palier.LOT.niveau && y >= Palier.LOT.niveau) lot(p, m);
    }
    private void annoncer(Player p, Metier m, Palier q) {
        var f = Palier.fiche(m); String n = "<#ffb4cf>" + m.nom + " " + q.niveau + "</#ffb4cf> : ";
        switch (q) {
            case LOT -> { }                                    // le message part avec les objets
            case APPRENTI, MAITRE -> { ok(p, n + "tu gagnes le titre " + OR + "« " + q.nomTitre(m) + " »</#ffd9a8>."); feu(p); }
            case POUVOIR -> { ok(p, n + "nouveau pouvoir, " + OR + f.pouvoir() + "</#ffd9a8>. " + String.join(" ", f.aide())); feu(p); }
            default -> { }
        }
    }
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
        if (recu(p, m) || !a(p.getUniqueId(), m, Palier.LOT) || p.isDead()) return; var f = Palier.fiche(m);
        long vides = Arrays.stream(p.getInventory().getStorageContents()).filter(i -> i == null || i.isEmpty()).count();
        if (vides < f.lot().size()) { non(p, "Ton lot de %s t'attend. Libère %s cases, puis ouvre /metiers.", m.nom, f.lot().size()); return; }
        var l = new ArrayList<>(donnes(p)); l.add(m.name()); p.getPersistentDataContainer().set(lots, PersistentDataType.LIST.strings(), l);
        for (ItemStack i : f.lot()) p.getInventory().addItem(i.clone());
        p.saveData(); ok(p, "Cadeau de %s niveau %s : " + OR + "%s</#ffd9a8>.", m.nom, Palier.LOT.niveau, f.contenu()); p.playSound(p, Sound.ENTITY_ITEM_PICKUP, .8f, 1);
    }
    /** Paliers passés avant cette version, ou lot resté en attente faute de place. */
    @EventHandler public void arrivee(PlayerJoinEvent e) {
        Player p = e.getPlayer(); pl.getServer().getScheduler().runTaskLater(pl, () -> { if (p.isOnline()) for (Metier m : Metier.values()) lot(p, m); }, 60);
    }
}
