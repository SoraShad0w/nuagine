package fr.nuagine.nuage;

import fr.nuagine.api.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.*;
import org.bukkit.scheduler.BukkitRunnable;

/** Le Grand Nuage : les dons, les cadeaux et l'ambiance. Le chantier est dans Chantier, les menus dans Ecran. */
public final class NuagineNuage extends JavaPlugin implements Listener {
    Api api; Registre registre; Etat etat;
    private World w; private Chantier chantier; private ZoneId fuseau;
    private final BossBar barre = BossBar.bossBar(Component.empty(), 0, BossBar.Color.PINK, BossBar.Overlay.NOTCHED_20);
    private final Set<UUID> pres = new HashSet<>(); private final Map<UUID, Location> departs = new HashMap<>();
    private final TextDisplay[] textes = new TextDisplay[3];
    private NamespacedKey plat;

    static Location arrivee(World w) { return new Location(w, .5, 101, 74.5, 0, -14); }   // regard vers le haut du cœur et son texte

    @Override public void onEnable() {
        saveDefaultConfig(); plat = new NamespacedKey(this, "plat");
        try { fuseau = ZoneId.of(getConfig().getString("fuseau", "Europe/Paris")); } catch (DateTimeException e) { getLogger().warning("Fuseau inconnu, Europe/Paris utilisé."); fuseau = ZoneId.of("Europe/Paris"); }
        w = Bukkit.getWorld(Bukkit.getPluginManager().getPlugin("Nuagine").getConfig().getString("monde", "nuagine_iles"));
        try { if (w == null) throw new IOException("monde des îles introuvable"); chantier = new Chantier(this, w); api = Api.get(); registre = new Registre(this, api); etat = registre.etat; }
        catch (LinkageError e) { getLogger().log(Level.SEVERE, "Grand Nuage arrêté : il lui faut une version plus récente de Nuagine.", e); return; }   // etat reste null
        catch (IOException | RuntimeException e) { getLogger().log(Level.SEVERE, "Grand Nuage arrêté, rien n'est modifié.", e); return; }   // etat reste null
        getServer().getPluginManager().registerEvents(this, this);
        var s = Bukkit.getScheduler();
        s.runTaskTimer(this, () -> chantier.vers(moment(), null), 100, 20 * 60 * 10);   // pose au démarrage, puis réparation
        s.runTaskTimer(this, this::ambiance, 40, 20);
        recettes(); s.runTaskTimer(this, () -> Ecran.redessiner(this), 1, 1);
        for (Player p : Bukkit.getOnlinePlayers()) vu(p);
        api.brancher(this, "nuage", new Bouton("Grand Nuage", Material.PINK_WOOL, p -> List.of(avancement(), "<#ffd9a8>Clic : ouvrir"), p -> Ecran.nuage(this, p)));
    }
    @Override public void onDisable() {
        if (etat == null) return;
        for (Player p : Bukkit.getOnlinePlayers()) { if (api.ouvert(p) instanceof Fond f && f.cle().startsWith(Vue.ESPACE)) p.closeInventory(); p.hideBossBar(barre); }
        for (TextDisplay t : textes) if (t != null) t.remove();
        registre.fermer();
    }

    // ---------- calculs ----------
    int cfg(String k) { return Math.max(1, getConfig().getInt(k)); }
    Etat.Donneur donneur(Player p) { var d = etat.donneurs.computeIfAbsent(p.getUniqueId(), u -> new Etat.Donneur()); d.nom = p.getName(); return d; }
    private String jour() { return LocalDate.now(fuseau).toString(); }
    int donDuJour(Etat.Donneur d) { return d.jour.equals(jour()) ? d.donJour : 0; }
    boolean bonus() { return etat.bonus > System.currentTimeMillis(); }
    String dureeBonus() { long m = (etat.bonus - System.currentTimeMillis()) / 60_000 + 1; return m > 60 ? m / 60 + " h" : m + " min"; }
    boolean double_() { return double_(etat.debut, System.currentTimeMillis(), cfg("rattrapage-jours"), fuseau); }
    /** Dons doublés le samedi et le dimanche si le vœu traîne depuis plus de « jours » jours. */
    static boolean double_(long debut, long maintenant, int jours, ZoneId fuseau) { return maintenant - debut > jours * 86_400_000L && Instant.ofEpochMilli(maintenant).atZone(fuseau).getDayOfWeek().getValue() >= 6; }
    /** Points à réunir pour une des trois demandes. */
    private double objectif() {
        long depuis = System.currentTimeMillis() - 7 * 86_400_000L; long n = etat.donneurs.values().stream().filter(d -> d.vu > depuis).count();
        return cfg("points-par-joueur") * (double) Math.max(cfg("joueurs-minimum"), n) / 3 / (double_() ? 2 : 1);
    }
    /** Unités encore utiles pour la demande i. */
    int reste(int i) { if (etat.fini()) return Integer.MAX_VALUE; return (int) Math.ceil((1 - etat.avance[i]) * objectif() / Etape.TOUTES.get(etat.etape).demandes().get(i).points() - 1e-6); }
    /** Une ligne pour le bouton de /menu. */
    String avancement() { return etat.fini() ? "Rêve n° " + (etat.reves + 1) + " : " + (int) Math.floor(etat.reve * 100 + 1e-9) + " %" : Etape.TOUTES.get(etat.etape).nom() + " : " + (int) Math.floor(etat.total() * 100 + 1e-9) + " %"; }
    private int moment() { return etat.etape >= Etape.TOUTES.size() ? etat.etape * 1000 : etat.etape * 1000 + Math.min(999, (int) (etat.total() * 1000)); }
    List<Etat.Donneur> participants(int e) { int s = cfg("seuil-cadeau"); return etat.donneurs.values().stream().filter(d -> d.points(e) >= s).toList(); }

    // ---------- dons ----------
    /** Seuls les objets ordinaires partent : rien de renommé ni d'enchanté. */
    private static boolean bon(ItemStack it, Etape.Ressource r) { return it != null && r.accepte().test(it.getType()) && !it.hasItemMeta(); }
    int compter(Player p, Etape.Ressource r) { int n = 0; for (ItemStack it : p.getInventory().getStorageContents()) if (bon(it, r)) n += it.getAmount(); return n; }

    /** e : le vœu affiché quand le joueur a cliqué. S'il vient d'être exaucé, rien ne part vers le suivant. */
    void donner(Player p, int e, int i, int max) {
        if (e != etat.etape) { Msg.non(p, "Ce vœu vient d'être exaucé. Rien n'a été pris."); return; }
        var r = etat.courante().demandes().get(i); var d = donneur(p); int ai = compter(p, r), reste = reste(i), libre = cfg("dons-par-jour") - donDuJour(d);
        if (reste <= 0) { Msg.non(p, "Le nuage en a déjà assez, merci !"); return; }
        if (ai == 0) { Msg.non(p, "Tu n'as rien de ce genre sur toi."); return; }
        if (libre < r.points()) { Msg.non(p, "Tu as assez donné pour aujourd'hui. Reviens demain !"); return; }
        int n = Math.min(Math.min(ai, max), Math.min(reste, libre / r.points())), aPrendre = n, pts = n * r.points();
        ItemStack[] c = p.getInventory().getStorageContents(); var pris = new TreeMap<String, Integer>();
        for (int k = 0; k < c.length && aPrendre > 0; k++) if (bon(c[k], r)) { int q = Math.min(aPrendre, c[k].getAmount()); aPrendre -= q; pris.merge(c[k].getType().name(), q, Integer::sum); c[k].setAmount(c[k].getAmount() - q); }
        p.getInventory().setStorageContents(c);
        int avant = d.points / cfg("points-par-goutte"); d.donJour = donDuJour(d) + pts; d.jour = jour(); d.points += pts; d.aSignaler += pts; d.parEtape.merge(etat.etape, pts, Integer::sum);
        getLogger().info("Don de " + p.getName() + " (" + p.getUniqueId() + ") : " + pris + ", " + Ecran.n(pts, "point") + ", total " + d.points);   // pour rendre un don perdu, voir README
        int g = d.points / cfg("points-par-goutte") - avant; d.gouttes += g;
        Msg.ok(p, "Merci ! <#ffd9a8>%s</#ffd9a8> × %s, soit %s et %s.", n, r.nom(), Ecran.n(pts, "point"), Ecran.n(g, "goutte"));
        p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.2f);
        if (etat.fini()) { rever(pts / objectif() / 3); registre.sauver(); return; }
        int palier = etat.palier(); etat.avance[i] = n >= reste ? 1 : Math.min(1, etat.avance[i] + pts / objectif());
        progres(palier); cadeaux(p.getUniqueId(), d); registre.sauver();
    }

    /** Le rêve avance. Au bout, un petit moment pour tous, sans cadeau ni bonus, et le suivant commence. */
    private void rever(double part) {
        etat.reve += part; if (etat.reve < 1 - 1e-9) return;
        etat.reve = Math.min(.99, Math.max(0, etat.reve - 1)); etat.reves++; etat.debut = System.currentTimeMillis();
        Bukkit.broadcast(Msg.mm(Msg.PREFIXE + "Grâce à vous, le nuage a fait un beau rêve (n° <#ff9fc0>%s</#ff9fc0>). Il en commence un autre !", etat.reves));
        son(Sound.BLOCK_AMETHYST_BLOCK_RESONATE); feux(5);
    }
    private void progres(int avant) {
        int apres = etat.palier();
        for (var e : etat.donneurs.entrySet()) if (apres > avant) cadeaux(e.getKey(), e.getValue());
        if (apres >= 4) { exaucer(); return; }
        if (apres > avant) { Bukkit.broadcast(Msg.mm(Msg.PREFIXE + "Le nuage est réveillé à <#ff9fc0>%s %</#ff9fc0> ! Un cadeau pour ceux qui ont aidé.", apres * 25)); son(Sound.BLOCK_AMETHYST_BLOCK_RESONATE); }
        aPoser = true;
    }
    /** Donne les paliers pas encore reçus, même à ceux qui atteignent le seuil après coup. */
    private void cadeaux(UUID u, Etat.Donneur d) {
        int e = etat.etape; if (e >= Etape.TOUTES.size() || d.points(e) < cfg("seuil-cadeau")) return;
        var l = getConfig().getIntegerList("cadeaux"); int g = 0; for (int k = d.cadeaux.getOrDefault(e, 0); k < etat.palier(); k++) if (k < l.size()) g += Math.max(0, l.get(k));
        d.cadeaux.put(e, etat.palier()); if (g == 0) return; d.gouttes += g;
        Player p = Bukkit.getPlayer(u); if (p != null) Msg.ok(p, "Cadeau du nuage : <#ffd9a8>%s</#ffd9a8> gouttes !", g); else d.aAnnoncer += g;
    }
    private void exaucer() {
        Etape e = Etape.TOUTES.get(etat.etape); etat.etape++; etat.avance = new double[3]; etat.debut = System.currentTimeMillis(); etat.bonus = etat.debut + cfg("bonus-heures") * 3_600_000L; registre.sauver();
        Bukkit.broadcast(Msg.mm(Msg.PREFIXE + "Vœu exaucé : <#ff9fc0>%s</#ff9fc0> ! Débloqué : %s.", e.nom(), e.debloque()));
        Bukkit.broadcast(Msg.mm(Msg.PREFIXE + "<#ffd9a8>Récolte dorée</#ffd9a8> pour tout le serveur pendant %s h : chaque culture mûre donne un peu plus.", cfg("bonus-heures")));
        for (Player p : Bukkit.getOnlinePlayers()) p.showTitle(Title.title(Msg.mm("<#ff9fc0>%s", e.nom()), Msg.mm("<#ffe9dc>Le nuage vous remercie !")));
        son(Sound.UI_TOAST_CHALLENGE_COMPLETE); if (etat.etape == 2) for (Player p : Bukkit.getOnlinePlayers()) apprendre(p);
        chantier.vers(moment(), null);
        feux(10);
    }
    private void feux(int max) { new BukkitRunnable() { int n = 0; @Override public void run() { if (n++ >= max) { cancel(); return; } feu(); } }.runTaskTimer(this, 10, 12); }
    private void son(Sound s) { for (Player p : Bukkit.getOnlinePlayers()) p.playSound(p, s, .7f, 1.1f); }
    private void feu() {
        var r = ThreadLocalRandom.current(); Location l = new Location(w, r.nextInt(-14, 15), 108, 84 + r.nextInt(-8, 9)); if (!l.isChunkLoaded()) return;
        w.spawn(l, Firework.class, f -> { var m = f.getFireworkMeta(); m.setPower(1); m.addEffect(FireworkEffect.builder().with(FireworkEffect.Type.BALL_LARGE).withColor(Color.fromRGB(0xff9fc0), Color.WHITE).withFade(Color.fromRGB(0xffd9a8)).trail(true).build()); f.setFireworkMeta(m); f.setPersistent(false); });
    }

    // ---------- ambiance ----------
    private boolean aPoser;   // le nuage a avancé : les blocs suivent une fois par seconde, quel que soit le nombre de dons
    private void ambiance() {
        if (aPoser) { aPoser = false; chantier.vers(moment(), null); }
        boolean fini = etat.fini(); double part = fini ? etat.reve : etat.total(); int pc = (int) Math.floor(part * 100 + 1e-9);
        barre.progress((float) Math.min(1, part)); barre.name(Msg.mm("<#ff9fc0>%s</#ff9fc0> <#ffe9dc>%s %", etat.courante().nom(), pc));
        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean ici = p.getWorld() == w && Chantier.dedans(p.getLocation());
            if (ici) pres.add(p.getUniqueId()); else pres.remove(p.getUniqueId());
            // tout près du cœur, son texte dit déjà tout, et la barre s'écrirait dessus
            if (ici && Math.hypot(p.getX() - .5, p.getZ() - 84.5) > 14) p.showBossBar(barre); else p.hideBossBar(barre);
        }
        if (pres.isEmpty()) return;
        w.spawnParticle(etat.etape == 0 && part < .25 ? Particle.WHITE_ASH : Particle.CHERRY_LEAVES, .5, 108, 84.5, 14, 9, 3, 7, 0);
        texte(0, new Location(w, .5, 109.2, 84.5), true, 1.3f, Msg.mm("<#ff9fc0><b>Le Grand Nuage</b></#ff9fc0>\n" + ("<#ffe9dc>« " + etat.courante().voeu() + " »\n<#ffd9a8>" + pc + " %</#ffd9a8>") + "\n<gray>Clique sur le cœur ou tape /nuage"));
        for (int e = 0; e < 2; e++) if (etat.etape >= e) {
            Component c = noms(e); int lignes = 1 + (int) net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c).chars().filter(x -> x == '\n').count();
            texte(e + 1, new Location(w, e == 0 ? -9.5 : 10.5, 102.5 - lignes * .25 * TABLEAU / 2, 79.97, 180, 0), false, TABLEAU, c);
        }
    }
    /** Taille des noms : deux noms de 16 lettres tiennent sur les 5 blocs du tableau, douze lignes sur ses 3 blocs de haut. */
    private static final float TABLEAU = .8f;
    private Component noms(int e) {
        var l = participants(e); int max = 18; Component c = Msg.mm("<#ff9fc0><b>%s", Etape.TOUTES.get(e).nom()).append(Msg.mm(etat.etape > e ? "\n<#ffd9a8>Merci à" : "\n<#ffd9a8>Réveillé par"));
        for (int i = 0; i < Math.min(max, l.size()); i++) c = c.append(Component.text(i % 2 == 0 ? "\n" : "  ")).append(Msg.mm("<white>%s", l.get(i).nom));
        return l.isEmpty() ? etat.etape > e ? Msg.mm("<#ff9fc0><b>%s</b></#ff9fc0>\n<#ffd9a8>Merci à tous !", Etape.TOUTES.get(e).nom()) : c.append(Msg.mm("\n<gray>Sois la première personne !")) : l.size() > max ? c.append(Msg.mm("\n<gray>et %s autres", l.size() - max)) : c;
    }
    private void texte(int i, Location l, boolean face, float taille, Component c) {
        if (!l.isChunkLoaded()) return;
        if (textes[i] == null || !textes[i].isValid()) textes[i] = w.spawn(l, TextDisplay.class, t -> {
            t.setPersistent(false); t.setBillboard(face ? Display.Billboard.CENTER : Display.Billboard.FIXED); t.setBackgroundColor(Color.fromARGB(0, 0, 0, 0)); t.setShadowed(true); t.setLineWidth(340); t.setBrightness(new Display.Brightness(15, 15));
            t.setTransformation(new org.bukkit.util.Transformation(new org.joml.Vector3f(), new org.joml.Quaternionf(), new org.joml.Vector3f(taille), new org.joml.Quaternionf()));
        });
        if (Math.abs(textes[i].getLocation().getY() - l.getY()) > .01) textes[i].teleport(l);   // le texte grandit vers le haut : on le garde centré
        if (!c.equals(textes[i].text())) textes[i].text(c);
    }

    // ---------- recettes du moulin ----------
    private ItemStack plat(String id) {
        boolean b = id.equals("brioche"); ItemStack it = new ItemStack(b ? Material.BREAD : Material.COOKIE, 2);
        it.editMeta(m -> {
            m.itemName(Msg.mm(b ? "<#ffb4cf>Brioche des nuages" : "<#ffd9a8>Galette du meunier")); m.lore(List.of(Msg.MM.deserialize(b ? "<!i><gray>Chute lente, 30 secondes" : "<!i><gray>Célérité, 3 minutes")));
            var f = m.getFood(); f.setNutrition(b ? 8 : 5); f.setSaturation(b ? 9 : 5); f.setCanAlwaysEat(true); m.setFood(f); m.getPersistentDataContainer().set(plat, PersistentDataType.STRING, id);
        });
        return it;
    }
    /** Ajoutées dès le démarrage : le faire en jeu recharge les progrès de tous les joueurs. Sans effet avant l'étape 2. */
    private void recettes() {
        for (String id : List.of("brioche", "galette")) {
            var k = new NamespacedKey(this, id); if (Bukkit.getRecipe(k) != null) continue; var r = new ShapelessRecipe(k, plat(id));
            if (id.equals("brioche")) r.addIngredient(new RecipeChoice.ExactChoice(new ItemStack(Material.BREAD))).addIngredient(2, Material.WHEAT); else r.addIngredient(Material.WHEAT).addIngredient(3, Material.WHEAT_SEEDS);
            Bukkit.addRecipe(r, true);
        }
        for (Player p : Bukkit.getOnlinePlayers()) apprendre(p);
    }
    private boolean fermee(Recipe r) { return etat.etape < 2 && r instanceof Keyed k && k.getKey().getNamespace().equals(plat.getNamespace()); }
    @EventHandler public void preparer(PrepareItemCraftEvent e) { if (fermee(e.getRecipe())) e.getInventory().setResult(null); }
    @EventHandler public void fabriquer(CrafterCraftEvent e) { if (fermee(e.getRecipe())) e.setCancelled(true); }
    private void apprendre(Player p) { var l = List.of(new NamespacedKey(this, "brioche"), new NamespacedKey(this, "galette")); if (etat.etape >= 2) p.discoverRecipes(l); else p.undiscoverRecipes(l); }
    @EventHandler(ignoreCancelled = true) public void manger(PlayerItemConsumeEvent e) {
        String id = e.getItem().getPersistentDataContainer().get(plat, PersistentDataType.STRING); if (id == null) return;
        e.getPlayer().addPotionEffect(id.equals("brioche") ? new PotionEffect(PotionEffectType.SLOW_FALLING, 600, 0) : new PotionEffect(PotionEffectType.HASTE, 3600, 0));
    }

    // ---------- joueurs ----------
    private void vu(Player p) { var d = donneur(p); d.vu = System.currentTimeMillis(); if (d.aSignaler > 0) registre.sauver(); else registre.noter(); }
    @EventHandler public void arrive(PlayerJoinEvent e) {
        Player p = e.getPlayer(); vu(p); apprendre(p); var d = donneur(p);
        if (d.aAnnoncer > 0) { int g = d.aAnnoncer; d.aAnnoncer = 0; Bukkit.getScheduler().runTaskLater(this, () -> Msg.ok(p, "Pendant ton absence, le nuage t'a offert <#ffd9a8>%s</#ffd9a8> gouttes !", g), 40); }
    }
    @EventHandler public void part(PlayerQuitEvent e) { vu(e.getPlayer()); pres.remove(e.getPlayer().getUniqueId()); departs.remove(e.getPlayer().getUniqueId()); }
    /** Le cœur ouvre le menu. Nuagine bloque déjà toute autre action au spawn. */
    @EventHandler public void coeur(PlayerInteractEvent e) {
        var b = e.getClickedBlock(); if (b == null || e.getHand() != EquipmentSlot.HAND || b.getWorld() != w || e.getAction() == Action.PHYSICAL) return;
        if (Math.abs(b.getX()) > 2 || Math.abs(b.getZ() - 84) > 2 || b.getY() < 101 || b.getY() > 107) return;
        if (e.getAction() == Action.LEFT_CLICK_BLOCK && e.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        e.setCancelled(true); Ecran.nuage(this, e.getPlayer());
    }
    @EventHandler(ignoreCancelled = true) public void recolte(BlockDropItemEvent e) {
        if (!bonus() || e.getBlock().getWorld() != w || !Tag.CROPS.isTagged(e.getBlockState().getType()) || !(e.getBlockState().getBlockData() instanceof Ageable a) || a.getAge() < a.getMaximumAge()) return;
        for (Item i : e.getItems()) { ItemStack s = i.getItemStack(); if (s.getType() == Material.WHEAT_SEEDS || s.getType() == Material.BEETROOT_SEEDS) continue; s.setAmount(s.getAmount() + 1); i.setItemStack(s); break; }
    }

    /** Même règle que Nuagine : trois secondes sans bouger. */
    void aller(Player p) {
        if (departs.putIfAbsent(p.getUniqueId(), p.getLocation()) != null) return; Location d = departs.get(p.getUniqueId());
        new BukkitRunnable() { int n = p.hasPermission("nuagine.nuage.admin") ? 0 : 3; @Override public void run() {
            if (!p.isOnline() || departs.get(p.getUniqueId()) != d) { cancel(); return; }
            if (p.getWorld() != d.getWorld() || p.getLocation().distanceSquared(d) > .5) { departs.remove(p.getUniqueId()); cancel(); p.sendActionBar(Msg.mm("<#ff8a80>Téléportation annulée : tu as bougé.")); return; }
            if (n == 0) { departs.remove(p.getUniqueId()); cancel(); p.leaveVehicle(); p.setFallDistance(0); p.teleportAsync(arrivee(w)); return; }
            p.sendActionBar(Msg.mm("<#ffe9dc>Départ pour le nuage dans <#ff9fc0>%s</#ff9fc0>...", n--));
        }}.runTaskTimer(this, 0, 20);
    }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (etat == null) { Msg.non(s, "Le Grand Nuage se repose pour l'instant."); return true; }
        String k = a.length == 0 ? "" : a[0].toLowerCase(Locale.ROOT);
        if (k.equals("admin")) { if (s.hasPermission("nuagine.nuage.admin")) admin(s, a); else Msg.non(s, "Tu n'as pas la permission."); return true; }
        if (!(s instanceof Player p)) { s.sendMessage("Depuis la console : /nuage admin <avancer|redessiner|zero>"); return true; }
        switch (k) { case "aller" -> aller(p); case "boutique" -> Ecran.echoppe(this, p); case "noms" -> Ecran.noms(this, p, Math.min(etat.etape, Etape.TOUTES.size() - 1)); default -> Ecran.nuage(this, p); }
        return true;
    }
    private void admin(CommandSender s, String[] a) {
        switch (a.length > 1 ? a[1] : "") {
            case "avancer" -> {
                if (etat.etape >= Etape.TOUTES.size()) { avancerReve(s, a); return; }
                double v; try { v = Math.max(1, Math.min(100, Integer.parseInt(a.length > 2 ? a[2] : "10"))) / 100.0; } catch (NumberFormatException e) { Msg.non(s, "Écris un nombre entre 1 et 100."); return; }
                int avant = etat.palier(); double cible = Math.min(1, etat.total() + v), manque = 1 - etat.total(), f = manque <= 0 ? 1 : (cible - etat.total()) / manque;
                for (int i = 0; i < 3; i++) etat.avance[i] = cible >= 1 ? 1 : etat.avance[i] + (1 - etat.avance[i]) * f;
                progres(avant); registre.sauver(); Msg.ok(s, "Le nuage avance.");
            }
            case "redessiner" -> chantier.vers(moment(), () -> Msg.ok(s, "Le nuage est redessiné."));
            case "zero" -> {
                if (a.length < 3 || !a[2].equals("confirmer")) { Msg.non(s, "Efface l'avancée, les noms et les gouttes. Pour confirmer : /nuage admin zero confirmer"); return; }
                registre.zero(); etat = registre.etat; for (Player p : Bukkit.getOnlinePlayers()) { vu(p); apprendre(p); } if (textes[2] != null) textes[2].remove();
                chantier.vers(0, null); Msg.ok(s, "Le nuage se rendort.");
            }
            default -> Msg.ok(s, "/nuage admin avancer [pourcentage], redessiner, zero");
        }
    }
    private void avancerReve(CommandSender s, String[] a) {
        try { rever(Math.max(1, Math.min(100, Integer.parseInt(a.length > 2 ? a[2] : "10"))) / 100.0); } catch (NumberFormatException e) { Msg.non(s, "Écris un nombre entre 1 et 100."); return; }
        registre.sauver(); Msg.ok(s, "Le nuage rêve.");
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        boolean ad = s.hasPermission("nuagine.nuage.admin"); var o = new ArrayList<String>();
        if (a.length == 1) { o.addAll(List.of("aller", "boutique", "noms")); if (ad) o.add("admin"); } else if (a.length == 2 && ad && a[0].equals("admin")) o.addAll(List.of("avancer", "redessiner", "zero"));
        o.removeIf(x -> !x.startsWith(a[a.length - 1].toLowerCase(Locale.ROOT))); return o;
    }
}
