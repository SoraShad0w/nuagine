package fr.nuagine.spawn;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.*;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.*;

/**
 * Personnages et textes du spawn, décrits par positions.yml.
 * Aucun n'est enregistré dans le monde : un arrêt ou un plantage n'en laisse donc jamais en double.
 * Une ronde, chaque seconde, repose celui qui manque et remet à sa place celui qui a bougé.
 */
final class Habitants implements Listener {
    private record Place(Location l, Function<Location, Entity> creer) {}
    private static final TextColor OR = TextColor.color(0xffd9a8);
    private static final Color PANNEAU = Color.fromARGB(0xd82e1a20), RIEN = Color.fromARGB(0);
    /** Seul endroit où le nom du serveur est affiché. */
    private static final String PREFIXE = "<#ff7f9f><b>Yunori</b></#ff7f9f> <#c9a0ae>›</#c9a0ae> <#ffe9dc>";
    private static final String[] MEDAILLES = {"1re place", "2e place", "3e place"};
    private static final int[] METAUX = {0xffd24a, 0xe6ecf2, 0xf0a070};

    private final NuagineSpawn pl;
    private final Map<String, Place> places = new LinkedHashMap<>();
    private final Map<String, Entity> poses = new HashMap<>();
    private final Map<String, String> commandes = new HashMap<>();   // clé d'un personnage ou de sa zone de clic -> commande
    private final Map<String, Component> textes = new HashMap<>();
    private final Map<String, UUID> statues = new HashMap<>();   // clé d'une statue -> chef de l'île
    private final Map<UUID, Integer> clics = new HashMap<>();
    private BukkitTask ronde;

    Habitants(NuagineSpawn pl) { this.pl = pl; pl.getServer().getPluginManager().registerEvents(this, pl); }

    // ---------- poser, retirer ----------
    void poser(World w) {
        retirer(); lire(w);
        ronde = new org.bukkit.scheduler.BukkitRunnable() {
            int n; @Override public void run() { if (n++ % 60 == 0) classement(); places.forEach(Habitants.this::veiller); }
        }.runTaskTimer(pl, 1, 20);
    }
    void retirer() {
        if (ronde != null) ronde.cancel();
        ronde = null; poses.values().stream().filter(Objects::nonNull).forEach(Entity::remove); poses.clear(); places.clear(); commandes.clear(); textes.clear(); statues.clear();
    }
    private void veiller(String cle, Place p) {
        Location l = p.l; World w = l.getWorld(); int x = l.getBlockX() >> 4, z = l.getBlockZ() >> 4;
        if (!w.isChunkLoaded(x, z) || !w.getChunkAt(x, z).isEntitiesLoaded()) return;
        Entity e = poses.get(cle);
        if (e == null || !e.isValid()) { if (e != null) e.remove(); poses.put(cle, p.creer.apply(l)); }   // null : statue sans personne à montrer
        else if (e.getWorld() != w || e.getLocation().distanceSquared(l) > .001) { e.leaveVehicle(); e.teleport(l); }
    }

    // ---------- lecture de positions.yml ----------
    private void lire(World w) {
        var y = YamlConfiguration.loadConfiguration(new InputStreamReader(pl.getResource("positions.yml"), StandardCharsets.UTF_8));
        for (var s : sections(y, "pnj")) {
            String k = s.getName(), c = s.getString("commande"), nom = s.getString("nom"); if (c == null) continue;
            Location l = lieu(w, s.getDoubleList("position"), s.getDoubleList("regard")); var clic = s.getFloatList("clic");
            commandes.put(k, c); commandes.put(k + "/clic", c);
            places.put(k, new Place(l, q -> personnage(q, s.getConfigurationSection("tenue"))));
            places.put(k + "/clic", new Place(l, q -> q.getWorld().spawn(q, Interaction.class, i -> { i.setPersistent(false); i.setInteractionWidth(clic.get(0)); i.setInteractionHeight(clic.get(1)); i.setResponsive(true); })));
            texte(k + "/nom", lieu(w, s.getDoubleList("texte.position"), null), 1.1f, true, Component.text(nom, OR, TextDecoration.BOLD).append(Component.text("\nClic pour ouvrir", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)));
            var e = y.getConfigurationSection("textes.enseigne-" + k);
            texte(k + "/enseigne", lieu(w, e.getDoubleList("position"), e.getDoubleList("regard")), 3.4f, false, Component.text(nom, OR, TextDecoration.BOLD));
        }
        for (var s : sections(y, "podium")) {
            String k = "podium/" + s.getName(), statue = k + "/statue";
            texte(k, lieu(w, s.getDoubleList("texte.position"), null), 1.15f, true, Component.empty());
            places.put(statue, new Place(lieu(w, s.getDoubleList("position"), s.getDoubleList("regard")), q -> statue(q, statues.get(statue))));
        }
        var m = y.getConfigurationSection("classement.centre"); Location l = lieu(w, m.getDoubleList("position"), m.getDoubleList("regard"));
        texte("mur", l.add(0, .3, 0), 1f, false, Component.empty());
    }
    private static List<ConfigurationSection> sections(ConfigurationSection y, String cle) { var s = y.getConfigurationSection(cle); return s.getKeys(false).stream().map(s::getConfigurationSection).toList(); }
    private static Location lieu(World w, List<Double> p, List<Double> r) { return new Location(w, p.get(0), p.get(1), p.get(2), r == null ? 0 : r.get(0).floatValue(), r == null ? 0 : r.get(1).floatValue()); }

    // ---------- entités ----------
    private static Entity personnage(Location l, ConfigurationSection t) {
        String visage = t.getString("visage"); Color c = Color.fromRGB(Integer.parseInt(t.getString("couleur").substring(1), 16));
        return mannequin(l, m -> {
            m.setProfile(ResolvableProfile.resolvableProfile().skinPatch(s -> s.body(Key.key("entity/player/" + visage)).model(visage.startsWith("slim") ? PlayerTextures.SkinModel.SLIM : PlayerTextures.SkinModel.CLASSIC)).build());
            EntityEquipment q = m.getEquipment();
            q.setChestplate(cuir(Material.LEATHER_CHESTPLATE, c)); q.setItemInMainHand(new ItemStack(Material.valueOf(t.getString("main"))));
        });
    }
    /** Avec l'identifiant seul, c'est le jeu de chaque joueur qui cherche le skin : le serveur n'appelle jamais Mojang. */
    private static Entity statue(Location l, UUID chef) { return chef == null ? null : mannequin(l, m -> m.setProfile(ResolvableProfile.resolvableProfile().uuid(chef).build())); }
    private static Mannequin mannequin(Location l, Consumer<Mannequin> plus) {
        return l.getWorld().spawn(l, Mannequin.class, m -> {
            m.setPersistent(false); m.setInvulnerable(true); m.setSilent(true); m.setGravity(false); m.setCollidable(false); m.setImmovable(true); m.setCanPickupItems(false);
            m.setBodyYaw(l.getYaw()); m.setDescription(null); plus.accept(m);
        });
    }
    private static ItemStack cuir(Material m, Color c) { ItemStack i = new ItemStack(m); i.editMeta(LeatherArmorMeta.class, x -> x.setColor(c)); return i; }

    /** tourne : le texte se tourne vers chaque joueur. Sinon il reste dans le sens du lieu. */
    private void texte(String cle, Location l, float taille, boolean tourne, Component t) {
        textes.put(cle, t);
        places.put(cle, new Place(l, q -> q.getWorld().spawn(q, TextDisplay.class, d -> {
            d.setPersistent(false); d.text(textes.get(cle)); d.setLineWidth(1000); d.setShadowed(true); fond(cle, d);
            if (cle.endsWith("/nom")) d.setViewRange(.2f);   // 13 blocs : illisible de plus loin
            d.setBillboard(tourne ? Display.Billboard.VERTICAL : Display.Billboard.FIXED); d.setBrightness(new Display.Brightness(15, 15));
            d.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(taille), new Quaternionf()));
        })));
    }
    private void ecrire(String cle, Component t) { textes.put(cle, t); if (poses.get(cle) instanceof TextDisplay d && !d.text().equals(t)) { d.text(t); fond(cle, d); } }
    /** Fond sombre, sauf au-dessus des personnages et quand il n'y a rien à lire. */
    private void fond(String cle, TextDisplay d) { d.setBackgroundColor(cle.endsWith("/nom") || textes.get(cle).equals(Component.empty()) ? RIEN : PANNEAU); }

    // ---------- classement ----------
    private void classement() {
        // il faut l'API de Nuagine et le plugin qui calcule les niveaux ; sinon rien n'est affiché
        boolean lisible = commande("classement") && Bukkit.getServicesManager().getKnownServices().stream().anyMatch(c -> c.getName().equals("fr.nuagine.api.Api"));
        List<Classement.Rang> l = lisible ? Classement.dix() : List.of();
        for (int i = 0; i < 3; i++) {
            String k = "podium/" + (i + 1) + "/statue"; UUID chef = i < l.size() ? l.get(i).chef() : null;
            if (!Objects.equals(statues.put(k, chef), chef) && poses.remove(k) instanceof Entity e) e.remove();   // la ronde pose la nouvelle
        }
        for (int i = 0; i < 3; i++) ecrire("podium/" + (i + 1), i >= l.size() ? Component.empty() : Component.text(MEDAILLES[i], TextColor.color(METAUX[i]), TextDecoration.BOLD)
            .append(Component.text("\n" + l.get(i).nom() + "\nNiveau " + l.get(i).niveau(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)));
        if (!lisible) { ecrire("mur", Component.empty()); return; }
        var s = new StringJoiner("\n", "\n", "");
        if (l.isEmpty()) s.add("Personne pour l'instant.").add("").add("Calcule le niveau de ton île").add("pour entrer au classement !");
        else for (int i = 0; i < l.size(); i++) s.add((i + 1) + ".  " + l.get(i).nom() + "  -  niv. " + l.get(i).niveau());
        for (int i = l.isEmpty() ? 4 : l.size(); i < 10; i++) s.add(" ");   // le titre reste en haut du panneau
        ecrire("mur", Component.text("Classement des îles\n", OR, TextDecoration.BOLD).append(Component.text(s.toString(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)));
    }

    // ---------- clics ----------
    private static boolean commande(String nom) { PluginCommand c = Bukkit.getPluginCommand(nom); return c != null && c.getPlugin().isEnabled(); }

    // en premier (LOWEST) : la protection de Nuagine ne voit pas le clic et n'affiche pas son refus
    @EventHandler(priority = EventPriority.LOWEST) public void clic(PlayerInteractEntityEvent e) { clic(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void clicPrecis(PlayerInteractAtEntityEvent e) { clic(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(priority = EventPriority.LOWEST) public void coup(PrePlayerAttackEntityEvent e) { clic(e.getPlayer(), e.getAttacked(), e); }
    /** Sur une zone de clic, cet événement passe avant le précédent. */
    @EventHandler(priority = EventPriority.LOWEST) public void degats(EntityDamageByEntityEvent e) { if (e.getDamager() instanceof Player p) clic(p, e.getEntity(), e); }
    @EventHandler public void mort(EntityDeathEvent e) { if (poses.containsValue(e.getEntity())) e.getDrops().clear(); }
    @EventHandler public void parti(PlayerQuitEvent e) { clics.remove(e.getPlayer().getUniqueId()); }

    private void clic(Player p, Entity c, Cancellable e) {
        String cle = null; for (var x : poses.entrySet()) if (c.equals(x.getValue())) cle = x.getKey();
        if (cle == null) return;
        e.setCancelled(true); String nom = commandes.get(cle); if (nom == null) return;   // une statue ne répond pas
        // un seul clic envoie plusieurs événements : on n'en garde qu'un par demi-seconde
        int t = Bukkit.getCurrentTick(); Integer d = clics.put(p.getUniqueId(), t); if (d != null && t - d < 10) return;
        if (commande(nom)) p.performCommand(nom);
        else { p.sendMessage(MiniMessage.miniMessage().deserialize(PREFIXE + "Bientôt disponible.")); p.playSound(p, Sound.BLOCK_NOTE_BLOCK_BASS, .6f, .8f); }
    }
}
