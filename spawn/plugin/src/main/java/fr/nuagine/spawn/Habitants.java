package fr.nuagine.spawn;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.io.*;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Personnages et textes du spawn, décrits par positions.yml.
 * Aucun n'est enregistré dans le monde : un arrêt ou un plantage n'en laisse donc jamais en double.
 * Une ronde, chaque seconde, repose celui qui manque et remet à sa place celui qui a bougé.
 * Les joueurs qui ont le pack voient nos modèles animés ({@link Modele}) ; les autres, des personnages du jeu. Zones de clic communes.
 */
final class Habitants implements Listener {
    private enum Vue { TOUS, AVEC, SANS }   // avec ou sans le pack
    private record Place(Location l, Vue vue, Function<Location, Entity> creer) { Place(Location l, Function<Location, Entity> creer) { this(l, Vue.TOUS, creer); } }
    /** Un personnage animé. pres : joueurs proches au dernier contrôle ; salues : tick du dernier salut fait à chacun. */
    private static final class Anime { final Modele m; final Location l; boolean vu; Set<UUID> pres = Set.of(); final Map<UUID, Integer> salues = new HashMap<>(); Anime(Modele m, Location l) { this.m = m; this.l = l; } }
    private static final double VU = 32 * 32, PRES = 7 * 7;
    private static final int RESALUER = 600;   // ticks avant de saluer à nouveau le même joueur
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
    private final Map<String, Anime> animes = new LinkedHashMap<>();
    private final Map<String, ItemStack> modeles = new HashMap<>();
    private final Map<UUID, Boolean> packs = new HashMap<>();
    private final Legendes legendes = new Legendes(this::ecrire);
    private BukkitTask ronde, danse;

    Habitants(NuagineSpawn pl) { this.pl = pl; pl.getServer().getPluginManager().registerEvents(this, pl); }

    // ---------- poser, retirer ----------
    void poser(World w) {
        retirer(); lire(w);
        ronde = new org.bukkit.scheduler.BukkitRunnable() {
            int n; @Override public void run() { if (n % 60 == 0) classement(); if (n++ % 10 == 0) legendes.montrer(); places.forEach(Habitants.this::veiller); }
        }.runTaskTimer(pl, 1, 20);
        danse = new org.bukkit.scheduler.BukkitRunnable() { int n; @Override public void run() { boolean c = n++ % 10 == 0; for (Anime a : animes.values()) { if (c) regarder(a); if (a.vu) a.m.tick(); } } }.runTaskTimer(pl, 2, 1);
    }
    void retirer() {
        if (ronde != null) { ronde.cancel(); danse.cancel(); }
        ronde = danse = null; animes.clear(); poses.values().stream().filter(Objects::nonNull).forEach(Entity::remove); poses.clear(); places.clear(); commandes.clear(); textes.clear(); statues.clear();
    }
    private void veiller(String cle, Place p) {
        Location l = p.l; World w = l.getWorld(); int x = l.getBlockX() >> 4, z = l.getBlockZ() >> 4;
        if (!w.isChunkLoaded(x, z) || !w.getChunkAt(x, z).isEntitiesLoaded()) return;
        Entity e = poses.get(cle);
        if (e == null || !e.isValid()) { if (e != null) e.remove(); poses.put(cle, e = p.creer.apply(l)); if (e != null && p.vue != Vue.TOUS) for (Player j : Bukkit.getOnlinePlayers()) montrer(j, e, p.vue); }   // null : statue sans personne à montrer
        else if (e.getWorld() != w || e.getLocation().distanceSquared(l) > .001) { e.leaveVehicle(); e.teleport(l); }
    }

    // ---------- avec ou sans le pack ----------
    private boolean pack(Player p) { return packs.computeIfAbsent(p.getUniqueId(), u -> api() && Classement.pack(p)); }
    private void montrer(Player p, Entity e, Vue v) { if (pack(p) == (v == Vue.AVEC)) p.showEntity(pl, e); else p.hideEntity(pl, e); }
    @EventHandler public void arrive(PlayerJoinEvent e) { packs.remove(e.getPlayer().getUniqueId()); places.forEach((k, p) -> { if (p.vue != Vue.TOUS && poses.get(k) instanceof Entity x) montrer(e.getPlayer(), x, p.vue); }); }

    // ---------- modèles animés ----------
    /** Deux fois par seconde : anime le personnage seulement si un joueur qui a le pack est à moins de 32 blocs, et salue celui qui arrive à moins de 7. */
    private void regarder(Anime a) {
        var pres = new HashSet<UUID>(); a.vu = false; int t = Bukkit.getCurrentTick();
        for (Player p : a.l.getWorld().getPlayers()) {
            double d = p.getLocation().distanceSquared(a.l); if (d > VU || !pack(p)) continue;
            a.vu = true; UUID u = p.getUniqueId(); if (d > PRES) continue; pres.add(u);
            if (!a.pres.contains(u) && !a.m.anim().equals("salut") && t - a.salues.getOrDefault(u, t - RESALUER) >= RESALUER) { a.salues.put(u, t); a.m.jouer("salut", "repos"); }
        }
        a.pres = pres;
    }
    private void modele(String k, Location l) {
        Modele.Fichier f; try { f = new Modele.Fichier(pl.getResource("personnages/" + k + ".json")); } catch (IOException e) { throw new UncheckedIOException(e); }
        Modele m = new Modele(f, n -> modeles.computeIfAbsent(k + "/" + n, x -> { ItemStack i = new ItemStack(Material.PAPER); i.editMeta(y -> y.setItemModel(new NamespacedKey("nuagine_spawn", x))); return i; }), "repos");
        animes.put(k, new Anime(m, l));
        for (String n : f.pieces) places.put(k + "/3d/" + n, new Place(l, Vue.AVEC, q -> q.getWorld().spawn(q, ItemDisplay.class, d -> {
            d.setPersistent(false); d.setVisibleByDefault(false); d.setBrightness(new Display.Brightness(12, 15)); d.setViewRange(1.5f); m.habiller(n, d);
            if (n.equals("corps")) { d.setShadowRadius(.7f); d.setShadowStrength(.6f); }
        })));
    }

    // ---------- lecture de positions.yml ----------
    private void lire(World w) {
        var y = YamlConfiguration.loadConfiguration(new InputStreamReader(pl.getResource("positions.yml"), StandardCharsets.UTF_8));
        for (var s : sections(y, "pnj")) {
            String k = s.getName(), c = s.getString("commande"), nom = s.getString("nom"); if (c == null) continue;
            Location l = lieu(w, s.getDoubleList("position"), s.getDoubleList("regard")); var clic = s.getFloatList("clic");
            commandes.put(k, c); commandes.put(k + "/clic", c);
            places.put(k, new Place(l, Vue.SANS, q -> personnage(q, s.getConfigurationSection("tenue"))));
            modele(k, l);
            places.put(k + "/clic", new Place(l, q -> q.getWorld().spawn(q, Interaction.class, i -> { i.setPersistent(false); i.setInteractionWidth(clic.get(0)); i.setInteractionHeight(clic.get(1)); i.setResponsive(true); })));
            var t = Component.text(nom, OR, TextDecoration.BOLD).append(Component.text("\nClic pour ouvrir", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false));
            texte(k + "/nom", Vue.SANS, lieu(w, s.getDoubleList("texte.position"), null), 1.1f, true, t);
            texte(k + "/nom3d", Vue.AVEC, lieu(w, s.getDoubleList("texte.position"), null).add(0, s.getDouble("texte.plus"), 0), 1.1f, true, t);
            var e = y.getConfigurationSection("textes.enseigne-" + k); if (e == null) continue;
            texte(k + "/enseigne", lieu(w, e.getDoubleList("position"), e.getDoubleList("regard")), 3.4f, false, Component.text(nom, OR, TextDecoration.BOLD));
        }
        for (var s : sections(y, "podium")) {
            String k = "podium/" + s.getName(), statue = k + "/statue";
            texte(k, lieu(w, s.getDoubleList("texte.position"), null), 1.15f, true, Component.empty());
            places.put(statue, new Place(lieu(w, s.getDoubleList("position"), s.getDoubleList("regard")), q -> statue(q, statues.get(statue), s.getName())));
        }
        var m = y.getConfigurationSection("classement.centre"); Location l = lieu(w, m.getDoubleList("position"), m.getDoubleList("regard"));
        texte("mur", l.add(0, .3, 0), 1f, false, Component.empty());
        for (var s : sections(y, "legendes")) {
            Location q = lieu(w, s.getDoubleList("position"), s.getDoubleList("regard"));
            texte("legendes/" + s.getName(), q, .68f, false, Component.empty()); texte("legendes/titre" + s.getName(), q.clone().add(0, 3.26, 0), 1.05f, false, Component.text("Mur des légendes", OR, TextDecoration.BOLD));
        }
    }
    private static List<ConfigurationSection> sections(ConfigurationSection y, String cle) { var s = y.getConfigurationSection(cle); return s.getKeys(false).stream().map(s::getConfigurationSection).toList(); }
    private static Location lieu(World w, List<Double> p, List<Double> r) { return new Location(w, p.get(0), p.get(1), p.get(2), r == null ? 0 : r.get(0).floatValue(), r == null ? 0 : r.get(1).floatValue()); }

    // ---------- entités ----------
    private static Entity personnage(Location l, ConfigurationSection t) {
        String visage = t.getString("visage"); Color c = Color.fromRGB(Integer.parseInt(t.getString("couleur").substring(1), 16));
        return mannequin(l, m -> {
            m.setVisibleByDefault(false);
            m.setProfile(ResolvableProfile.resolvableProfile().skinPatch(s -> s.body(Key.key("entity/player/" + visage)).model(visage.startsWith("slim") ? PlayerTextures.SkinModel.SLIM : PlayerTextures.SkinModel.CLASSIC)).build());
            EntityEquipment q = m.getEquipment();
            q.setChestplate(cuir(Material.LEATHER_CHESTPLATE, c)); q.setItemInMainHand(new ItemStack(Material.valueOf(t.getString("main"))));
        });
    }
    /** Avec l'identifiant seul, c'est le jeu de chaque joueur qui cherche le skin : le serveur n'appelle jamais Mojang. */
    /** Le chef de l'île ; tant que la place est libre, une armure du métal de la marche. Une seule entité par marche : jamais les deux. */
    private static Entity statue(Location l, UUID chef, String marche) { return chef == null ? armure(l, marche) : mannequin(l, m -> m.setProfile(ResolvableProfile.resolvableProfile().uuid(chef).build())); }
    private static Mannequin mannequin(Location l, Consumer<Mannequin> plus) {
        return l.getWorld().spawn(l, Mannequin.class, m -> {
            m.setPersistent(false); m.setInvulnerable(true); m.setSilent(true); m.setGravity(false); m.setCollidable(false); m.setImmovable(true); m.setCanPickupItems(false);
            m.setBodyYaw(l.getYaw()); m.setDescription(null); plus.accept(m);
        });
    }
    private static ItemStack cuir(Material m, Color c) { ItemStack i = new ItemStack(m); i.editMeta(LeatherArmorMeta.class, x -> x.setColor(c)); return i; }

    /** tourne : le texte se tourne vers chaque joueur. Sinon il reste dans le sens du lieu. */
    private void texte(String cle, Location l, float taille, boolean tourne, Component t) { texte(cle, Vue.TOUS, l, taille, tourne, t); }
    private void texte(String cle, Vue v, Location l, float taille, boolean tourne, Component t) {
        textes.put(cle, t);
        places.put(cle, new Place(l, v, q -> q.getWorld().spawn(q, TextDisplay.class, d -> {
            d.setPersistent(false); d.setVisibleByDefault(v == Vue.TOUS); d.text(textes.get(cle)); d.setLineWidth(1000); d.setShadowed(true); fond(cle, d);
            if (cle.contains("/nom")) d.setViewRange(.2f);   // 13 blocs : illisible de plus loin
            d.setBillboard(tourne ? Display.Billboard.VERTICAL : Display.Billboard.FIXED); d.setBrightness(new Display.Brightness(15, 15));
            d.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(taille), new Quaternionf()));
        })));
    }
    private void ecrire(String cle, Component t) { textes.put(cle, t); if (poses.get(cle) instanceof TextDisplay d && !d.text().equals(t)) { d.text(t); fond(cle, d); } }
    /** Fond sombre, sauf au-dessus des personnages et quand il n'y a rien à lire. */
    private void fond(String cle, TextDisplay d) { d.setBackgroundColor(cle.contains("/nom") || cle.startsWith("legendes") || textes.get(cle).equals(Component.empty()) ? RIEN : PANNEAU); }

    /** L'API de Nuagine est là (0.5.0 et plus) : c'est aussi cette version qui ajoute nos modèles au pack. */
    private static boolean api() { return Bukkit.getServicesManager().getKnownServices().stream().anyMatch(c -> c.getName().equals("fr.nuagine.api.Api")); }

    private static Entity armure(Location l, String marche) {
        String m = switch (marche) { case "1" -> "GOLDEN_"; case "2" -> "IRON_"; default -> "COPPER_"; };
        return l.getWorld().spawn(l, ArmorStand.class, a -> {
            a.setPersistent(false); a.setMarker(true); a.setInvulnerable(true); a.setGravity(false); a.setBasePlate(false); a.setArms(true);   // marker : pas de zone de clic, on ne peut rien y prendre
            a.setRightArmPose(new org.bukkit.util.EulerAngle(Math.toRadians(-75), Math.toRadians(-18), 0)); a.setLeftArmPose(new org.bukkit.util.EulerAngle(Math.toRadians(-10), 0, Math.toRadians(-8)));
            var e = a.getEquipment(); e.setHelmet(objet(m + "HELMET")); e.setChestplate(objet(m + "CHESTPLATE")); e.setLeggings(objet(m + "LEGGINGS")); e.setBoots(objet(m + "BOOTS")); e.setItemInMainHand(objet(m + "SWORD"));
            for (var s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HAND, EquipmentSlot.OFF_HAND)) for (var t : ArmorStand.LockType.values()) a.addEquipmentLock(s, t);
        });
    }
    private static ItemStack objet(String nom) { return new ItemStack(Material.valueOf(nom)); }

    // ---------- classement ----------
    private void classement() {
        // il faut l'API de Nuagine et le plugin qui calcule les niveaux ; sinon rien n'est affiché
        boolean lisible = commande("classement") && api();
        List<Classement.Rang> l = lisible ? Classement.dix() : List.of();
        for (int i = 0; i < 3; i++) {
            String k = "podium/" + (i + 1) + "/statue"; UUID chef = i < l.size() ? l.get(i).chef() : null;
            if (!Objects.equals(statues.put(k, chef), chef) && poses.remove(k) instanceof Entity e) e.remove();   // la ronde pose la nouvelle
        }
        for (int i = 0; i < 3; i++) ecrire("podium/" + (i + 1), !lisible ? Component.empty() : i >= l.size() ? Component.text(MEDAILLES[i], TextColor.color(METAUX[i]), TextDecoration.BOLD).append(Component.text("\nPlace à prendre !", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)) : Component.text(MEDAILLES[i], TextColor.color(METAUX[i]), TextDecoration.BOLD)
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
    @EventHandler public void parti(PlayerQuitEvent e) { UUID u = e.getPlayer().getUniqueId(); clics.remove(u); packs.remove(u); animes.values().forEach(a -> a.salues.remove(u)); }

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
