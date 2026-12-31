package fr.nuagine.metiers;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import fr.nuagine.api.*;
import java.time.*;
import java.util.*;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;

/** Points de métier, primes et butin doublé. Les actions sont reconnues par Nuagine (ActionEvent). */
public final class NuagineMetiers extends JavaPlugin implements Listener {
    Api api; private Donnees donnees; private MenuMetiers menu; Recompenses recompenses; Pouvoirs pouvoirs; Trophees trophees; Effets effets; private final Gson gson = new Gson();
    private final Map<UUID, Map<String, Long>> points = new HashMap<>(); private final Set<UUID> sales = new HashSet<>();
    private Block casse; private Metier metier; private int tick; private long seuil, part;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> points.put(UUID.fromString(k), gson.fromJson(v, new TypeToken<HashMap<String, Long>>() {}.getType())));
        saveDefaultConfig(); charger(); menu = new MenuMetiers(this); recompenses = new Recompenses(this); pouvoirs = new Pouvoirs(this); trophees = new Trophees(this); new Lies(this); effets = new Effets(this); getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "metiers", new Bouton("Métiers", Material.DIAMOND_PICKAXE, p -> List.of("Mineur, fermier, bûcheron...", Textes.CLIC + "ouvrir"), menu::ouvrir));
        api.fournir(this, "METIER", u -> Arrays.stream(Metier.values()).mapToInt(m -> niveau(u, m)).max().orElse(0));
        api.fournir(this, "METIER_JOUR", u -> { var m = points.getOrDefault(u, Map.of()); return m.getOrDefault("jour", 0L) == jour() ? (int) Math.min(m.getOrDefault("jour:points", 0L), Integer.MAX_VALUE) : 0; });
        getServer().getScheduler().runTaskTimer(this, () -> sauver(), 600, 600);
    }
    private void charger() { var y = getConfig(); Metier.regler(y); seuil = Math.max(1, y.getLong("frein.points", 4000)); part = Math.clamp(y.getLong("frein.part", 25), 0, 100); }
    @EventHandler public void recharger(RechargerEvent e) { reloadConfig(); charger(); }
    @Override public void onDisable() { if (donnees != null) sauver(); }
    private Ecriture ligne(UUID u) { sales.remove(u); return donnees.ligne("" + u, gson.toJson(points.get(u))); }
    private void sauver() { donnees.ecrire(List.copyOf(sales).stream().map(this::ligne).toArray(Ecriture[]::new)); }
    @EventHandler public void depart(PlayerQuitEvent e) { if (sales.contains(e.getPlayer().getUniqueId())) donnees.ecrire(ligne(e.getPlayer().getUniqueId())); }

    long points(UUID u, Metier m) { return points.getOrDefault(u, Map.of()).getOrDefault(m.name(), 0L); }
    Set<UUID> joueurs() { return Set.copyOf(points.keySet()); }
    /** Petits réglages gardés avec les points du joueur (pouvoir coupé...). */
    long lire(UUID u, String cle) { return points.getOrDefault(u, Map.of()).getOrDefault(cle, 0L); }
    void noter(UUID u, String cle, long v) { var m = points.computeIfAbsent(u, k -> new HashMap<>()); if (v == 0) m.remove(cle); else m.put(cle, v); donnees.ecrire(ligne(u)); }
    int niveau(UUID u, Metier m) { return Metier.niveau(points(u, m)); }
    private boolean doubler(Player p, Metier m) { return Math.random() * 100 < Metier.chance(niveau(p.getUniqueId(), m)); }

    private static long jour() { return LocalDate.now(ZoneId.of("Europe/Paris")).toEpochDay(); }
    String frein() { return part >= 100 ? null : Textes.GRIS + "Après " + Textes.nombre(seuil) + " points en une heure, " + (part == 25 ? "ils comptent pour un quart." : "ils comptent à " + part + " %."); }

    /** Points gagnés en jouant : multiplicateur du métier, puis frein au-delà d'un certain nombre par heure. Les compteurs sont gardés avec les points, une déconnexion n'y change rien. */
    void gagner(Player p, Metier m, int n) { gagner(p, m, n, m.fois); }
    private void gagner(Player p, Metier m, int n, double fois) {
        var c = points.computeIfAbsent(p.getUniqueId(), k -> new HashMap<>()); long brut = Math.max(fois > 0 ? 1 : 0, Math.round(n * fois)), t = System.currentTimeMillis(), debut = c.getOrDefault(m + ":heure", 0L);
        if (t < debut || t - debut >= 3_600_000) { c.put(m + ":heure", t); c.put(m + ":points", 0L); }
        long deja = c.getOrDefault(m + ":points", 0L), plein = Math.clamp(seuil - deja, 0, brut), centiemes = c.getOrDefault(m + ":reste", 0L) + (brut - plein) * part;
        c.put(m + ":points", deja + brut); c.put(m + ":reste", centiemes % 100); ajouter(p, m, plein + centiemes / 100);
    }
    private void ajouter(Player p, Metier m, long n) {
        UUID u = p.getUniqueId(); long a = points(u, m), b = a + n; int x = Metier.niveau(a), y = Metier.niveau(b); var c = points.computeIfAbsent(u, k -> new HashMap<>()); c.put(m.name(), b); sales.add(u);
        long j = jour(); c.put("jour:points", (c.getOrDefault("jour", 0L) == j ? c.getOrDefault("jour:points", 0L) : 0) + n); c.put("jour", j);
        int k = (int) (Metier.part(b) * 10);
        p.sendActionBar(Textes.mm("<#ffb4cf>" + m.nom + " " + y + "  <#7cc46a>" + "▮".repeat(k) + "<#8a6470>" + "▮".repeat(10 - k) + (n > 0 ? "  <#ffe9dc>+" + n : "")));
        if (y <= x) return;
        long prime = 0; for (int q = x + 1; q <= y; q++) prime += Metier.prime(q); api.gagner(u, prime, ligne(u));
        p.showTitle(Title.title(Textes.mm("<#ff9fc0>" + m.nom + " niveau " + y), Textes.mm("<#ffd9a8>+" + Textes.petales(prime) + "<#ffe9dc>, butin doublé : " + Textes.pourcent(Metier.chance(y)))));
        p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, .7f, 1.2f); api.action(p, "METIER", 1); recompenses.monter(p, m, x, y);
    }

    // ---------- gains ----------
    private static int minerai(Material m) { return !m.name().endsWith("_ORE") ? 1 : switch (m.name().replace("DEEPSLATE_", "")) { case "COAL_ORE", "COPPER_ORE", "NETHER_QUARTZ_ORE" -> 3; case "IRON_ORE", "REDSTONE_ORE", "NETHER_GOLD_ORE" -> 5; case "GOLD_ORE", "LAPIS_ORE" -> 8; default -> 20; }; }
    @EventHandler public void action(ActionEvent e) {
        Player p = e.joueur(); Block b = e.source() instanceof BlockBreakEvent x ? x.getBlock() : null;
        switch (e.type()) {
            case "AVENTURE" -> { gagner(p, Metier.AVENTURIER, e.nombre()); donnees.ecrire(ligne(p.getUniqueId())); }      // écrit tout de suite : le donjon note sa salle payée juste après
            case "MINER" -> bloc(p, Metier.MINEUR, b, b == null ? 1 : minerai(b.getType()));
            case "BOIS" -> bloc(p, Metier.BUCHERON, b, 4);
            case "RECOLTE" -> bloc(p, Metier.FERMIER, b, b == null ? 3 : switch (b.getType()) { case SUGAR_CANE, CACTUS -> e.nombre(); default -> 3; });
            case "NAISSANCE" -> gagner(p, Metier.ELEVEUR, 12);
            case "DRESSAGE" -> gagner(p, Metier.ELEVEUR, 15);
            case "TONTE" -> gagner(p, Metier.ELEVEUR, 3);
            case "ABATTAGE" -> { gagner(p, Metier.ELEVEUR, 4); butin(p, Metier.ELEVEUR, e.source()); }
            case "CHASSE" -> {
                int xp = 1; double fois = 1; if (e.source() instanceof EntityDeathEvent d && !d.getEntity().fromMobSpawner()) { var a = d.getEntity().getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH); xp = Math.clamp(Math.round((a == null ? 4 : a.getBaseValue()) / 4), 1, 60); fois = Metier.CHASSEUR.fois; }
                gagner(p, Metier.CHASSEUR, xp, fois);      // une créature sortie d'une cage rapporte toujours 1 point
                butin(p, Metier.CHASSEUR, e.source());
            }
            case "PECHE" -> { gagner(p, Metier.PECHEUR, 12); if (e.source() instanceof PlayerFishEvent f && f.getCaught() instanceof Item i && Tag.ITEMS_FISHES.isTagged(i.getItemStack().getType()) && doubler(p, Metier.PECHEUR)) api.ranger(p, i.getItemStack().clone()); }
            default -> { }
        }
    }
    private void bloc(Player p, Metier m, Block b, int n) { gagner(p, m, n); casse = b; metier = m; tick = Bukkit.getCurrentTick(); }
    /** Ce qui tombe du bloc cassé juste avant, une seconde fois. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void tombe(BlockDropItemEvent e) {
        if (casse == null || tick != Bukkit.getCurrentTick() || !casse.equals(e.getBlock())) return; casse = null; if (!doubler(e.getPlayer(), metier)) return;
        for (Item i : List.copyOf(e.getItems())) e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), i.getItemStack().clone());
    }
    /** On ne double jamais ce que la créature portait : elle a pu ramasser l'objet d'un joueur. */
    private void butin(Player p, Metier m, Event source) {
        if (!(source instanceof EntityDeathEvent e)) return; LivingEntity v = e.getEntity(); if (v instanceof InventoryHolder || v instanceof AbstractHorse || !doubler(p, m)) return;
        var porte = new ArrayList<ItemStack>(); if (v.getEquipment() != null) { porte.addAll(Arrays.asList(v.getEquipment().getArmorContents())); porte.add(v.getEquipment().getItemInMainHand()); porte.add(v.getEquipment().getItemInOffHand()); }
        for (ItemStack i : List.copyOf(e.getDrops())) if (i.getMaxStackSize() > 1 && porte.stream().noneMatch(o -> o != null && o.isSimilar(i))) e.getDrops().add(i.clone());
    }

    // ---------- commandes ----------
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (a.length > 0 && a[0].equals("xp") && s.hasPermission("nuagine.admin")) {
            Player j = a.length > 1 ? Bukkit.getPlayerExact(a[1]) : null; Metier m = a.length > 2 ? Metier.de(a[2]) : null; int n = a.length > 3 && a[3].matches("[0-9]{1,7}") ? Integer.parseInt(a[3]) : 0;
            if (j == null || m == null || n < 1) Textes.non(s, "Écris : /metiers xp [joueur en ligne] [métier] [points]"); else { ajouter(j, m, n); Textes.ok(s, "%s : %s niveau %s.", j.getName(), m.nom, niveau(j.getUniqueId(), m)); }
        } else if (s instanceof Player p) menu.ouvrir(p); else s.sendMessage("Depuis la console : metiers xp [joueur] [métier] [points]");
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("nuagine.admin")) return List.of(); if (a.length == 2) return null;
        String d = a[a.length - 1].toLowerCase(Locale.ROOT); return (a.length == 1 ? List.of("xp") : a.length == 3 ? Arrays.stream(Metier.values()).map(m -> m.name().toLowerCase(Locale.ROOT)).toList() : List.<String>of()).stream().filter(x -> x.startsWith(d)).toList();
    }
}
