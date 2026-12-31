package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.player.*;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.*;
import org.bukkit.util.Transformation;
import org.joml.*;

/** La Forge posée : un bloc barrière et des images flottantes jamais enregistrées dans le monde. La base dit où elle est ; le monde est remis d'accord au chargement. */
final class Forge implements Listener {
    /** Une ligne par île. « vides » : anciennes places, où une barrière oubliée doit disparaître. */
    static final class Site { int x, y, z; boolean posee; List<int[]> vides = new ArrayList<>(); }
    private record Partie(ItemDisplay e, String modele, float h, Quaternionf q, float taille, float tour) {}
    private static final int LOIN = 24;
    private final Jeu jeu; private final Map<Integer, Site> sites = new HashMap<>(); private final Map<Long, Set<Integer>> parMorceau = new HashMap<>();
    private final Map<Integer, List<Partie>> vues = new HashMap<>(); private final Map<UUID, ItemDisplay> prets = new HashMap<>(); private final Set<Integer> actives = new HashSet<>(); private int temps;
    Forge(Jeu jeu) { this.jeu = jeu; }

    // ---------- places ----------
    void lire(int id, String json) { var s = jeu.lire(json, Site.class); if (jeu.api.ileParId(id) == null) { jeu.ecrire(jeu.ligneIle(id, null)); return; } sites.put(id, s); indexer(id, s); }
    private void indexer(int id, Site s) { index(id, s.x, s.z); for (int[] v : s.vides) index(id, v[0], v[2]); }
    private void index(int id, int x, int z) { parMorceau.computeIfAbsent(Chunk.getChunkKey(x >> 4, z >> 4), k -> new HashSet<>()).add(id); }
    boolean posee(int id) { var s = sites.get(id); return s != null && s.posee; }
    private Block bloc(Site s) { return jeu.api.monde().getBlockAt(s.x, s.y, s.z); }
    boolean pres(Player p, int id) { return posee(id) && p.getWorld() == jeu.api.monde() && p.getLocation().distanceSquared(bloc(sites.get(id)).getLocation().add(.5, .5, .5)) < 64; }
    /** Île dont la Forge occupe ce bloc, ou -1. */
    private int a(Block b) { if (b.getWorld() != jeu.api.monde()) return -1; for (int id : parMorceau.getOrDefault(Chunk.getChunkKey(b.getX() >> 4, b.getZ() >> 4), Set.of())) { var s = sites.get(id); if (s != null && s.posee && s.x == b.getX() && s.y == b.getY() && s.z == b.getZ()) return id; } return -1; }

    void demarrer() {
        for (Entity e : jeu.api.monde().getEntitiesByClass(ItemDisplay.class)) if (e.getPersistentDataContainer().has(Objets.CLE)) e.remove();
        for (var e : sites.entrySet()) if (charge(e.getValue().x, e.getValue().z)) accorder(e.getKey());
        Bukkit.getScheduler().runTaskTimer(jeu.pl, this::battre, 20, 20);
    }
    void arreter() { for (int id : List.copyOf(vues.keySet())) cacher(id); prets.values().forEach(Entity::remove); prets.clear(); }
    void refaire() { for (int id : List.copyOf(vues.keySet())) { cacher(id); accorder(id); } }
    private boolean charge(int x, int z) { return jeu.api.monde().isChunkLoaded(x >> 4, z >> 4); }
    @EventHandler public void charger(ChunkLoadEvent e) { if (e.getWorld() != jeu.api.monde()) return; var l = parMorceau.get(e.getChunk().getChunkKey()); if (l != null) Bukkit.getScheduler().runTask(jeu.pl, () -> List.copyOf(l).forEach(this::accorder)); }

    /** Remet le monde d'accord avec la base : barrière en place, anciennes barrières retirées, images présentes. */
    private void accorder(int id) {
        var s = sites.get(id); if (s == null) return; World w = jeu.api.monde();
        for (int[] v : s.vides) if (charge(v[0], v[2]) && !(s.posee && v[0] == s.x && v[1] == s.y && v[2] == s.z)) { Block b = w.getBlockAt(v[0], v[1], v[2]); if (b.getType() == Material.BARRIER) b.setType(Material.AIR); }
        if (!s.posee || !charge(s.x, s.z)) return; Block b = bloc(s);
        if (b.isEmpty()) b.setType(Material.BARRIER); else if (b.getType() != Material.BARRIER) jeu.pl.getLogger().warning("Forge de l'île " + id + " : un autre bloc est à sa place en " + s.x + " " + s.y + " " + s.z + ".");
        var l = vues.get(id); if (l == null || l.stream().anyMatch(p -> !p.e.isValid())) { cacher(id); montrer(id, s); }
    }

    // ---------- images ----------
    private static Quaternionf q(double x, double y, double z) { return new Quaternionf().rotationXYZ((float) java.lang.Math.toRadians(x), (float) java.lang.Math.toRadians(y), (float) java.lang.Math.toRadians(z)); }
    private ItemDisplay image(Location l, ItemStack o, float h, Quaternionf r, float t, int lumiere) {
        l.setYaw(180); return l.getWorld().spawn(l, ItemDisplay.class, e -> {
            e.setPersistent(false); e.getPersistentDataContainer().set(Objets.CLE, org.bukkit.persistence.PersistentDataType.STRING, "image"); e.setItemStack(o); e.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            e.setBrightness(new Display.Brightness(lumiere, 15)); e.setViewRange(.8f); e.setTransformation(new Transformation(new Vector3f(0, h, 0), r, new Vector3f(t, t, t), new Quaternionf()));
        });
    }
    private void montrer(int id, Site s) {
        Location c = bloc(s).getLocation().add(.5, .5, .5); boolean on = actives.contains(id), grand = jeu.forge().equals("spectacle"); String fin = on ? "_active" : ""; var l = new ArrayList<Partie>();
        record P(String m, float h, Quaternionf q, float t, float tour) {}
        var plan = new ArrayList<>(List.of(new P("forge_" + jeu.forge() + fin, 0, q(0, 0, 0), 1, 0), new P("forge_coeur" + fin, grand ? .74f : .72f, q(0, 20, 0), grand ? 1 : .85f, 24)));
        if (grand) { plan.add(new P("forge_anneau", .74f, q(18, 25, 12), .8f, 40)); plan.add(new P("forge_anneau", .74f, q(-52, 10, 28), .66f, -32)); plan.add(new P("forge_eclats", .74f, q(0, 15, 0), .82f, -20)); }
        for (P p : plan) l.add(new Partie(image(c.clone(), Objets.image(p.m), p.h, p.q, p.t, p.h == 0 ? 6 : 13), p.m, p.h, p.q, p.t, p.tour)); vues.put(id, l);
    }
    private void cacher(int id) { var l = vues.remove(id); if (l != null) l.forEach(p -> p.e.remove()); }

    /** Une fois par seconde. Le client dessine lui-même le mouvement entre deux envois ; rien n'est envoyé s'il n'y a personne à côté. */
    private void battre() {
        temps++; var proches = new HashMap<Integer, List<Player>>(); World w = jeu.api.monde();
        for (Player p : w.getPlayers()) { IleInfo i = jeu.api.ileEn(p.getLocation()); if (i == null || !posee(i.id()) || !vues.containsKey(i.id())) continue; if (loin(p, i.id()) < LOIN) proches.computeIfAbsent(i.id(), k -> new ArrayList<>()).add(p); }
        for (Player p : Bukkit.getOnlinePlayers()) { var j = jeu.de(p.getUniqueId()); if (Jeu.prete(j) && !j.annonce && !j.occupe) { j.annonce = true; annoncer(p, j); } }
        prets.entrySet().removeIf(e -> { Player p = Bukkit.getPlayer(e.getKey()); IleInfo i = jeu.api.ile(e.getKey()); boolean ok = p != null && e.getValue().isValid() && i != null && Jeu.prete(jeu.de(e.getKey())) && proches.getOrDefault(i.id(), List.of()).contains(p); if (!ok) e.getValue().remove(); return !ok; });
        proches.forEach((id, l) -> {
            IleInfo i = jeu.api.ileParId(id); boolean on = i.joueurs().stream().anyMatch(u -> jeu.de(u).fab != null); if (on != actives.contains(id)) { if (on) actives.add(id); else actives.remove(id); cacher(id); accorder(id); }
            var v = vues.get(id); if (v == null) return; if (v.stream().anyMatch(p -> !p.e.isValid())) { accorder(id); return; } Location c = bloc(sites.get(id)).getLocation().add(.5, 1.35, .5);
            if (temps % 2 == 0) for (Partie p : v) if (p.tour != 0) tourner(p.e, p.h + (temps % 4 == 0 ? .05f : -.05f), new Quaternionf().rotationY((float) java.lang.Math.toRadians(temps / 2 * p.tour % 360)).mul(p.q), p.taille);
            for (Player p : l) {
                var j = jeu.de(p.getUniqueId());
                if (Jeu.prete(j) && !j.occupe && i.estMembre(p.getUniqueId())) {
                    var e = prets.get(p.getUniqueId()); if (e == null) { e = image(bloc(sites.get(id)).getLocation().add(.5, .5, .5), jeu.objets.creer(j.fab.quoi, 1), 2.05f, q(0, 0, 0), .55f, 15); e.setVisibleByDefault(false); p.showEntity(jeu.pl, e); prets.put(p.getUniqueId(), e); }
                    if (temps % 2 == 0) tourner(e, temps % 4 == 0 ? 2.1f : 2f, new Quaternionf().rotationY((float) java.lang.Math.toRadians(temps / 2 * 50 % 360)), .55f);
                }
                if (!on || j.muet || loin(p, id) > 16) continue;
                p.spawnParticle(Particle.ENCHANT, c, 6, .5, .4, .5, .3); p.spawnParticle(Particle.END_ROD, c, 1, .35, .3, .35, .01); if (temps % 10 == 0 && loin(p, id) < 10) p.playSound(c, Sound.BLOCK_AMETHYST_BLOCK_CHIME, .35f, .9f);
            }
        });
    }
    private double loin(Player p, int id) { return p.getLocation().distance(bloc(sites.get(id)).getLocation().add(.5, .5, .5)); }
    private static void tourner(ItemDisplay e, float h, Quaternionf q, float t) { e.setInterpolationDelay(0); e.setInterpolationDuration(40); e.setTransformation(new Transformation(new Vector3f(0, h, 0), q, new Vector3f(t, t, t), new Quaternionf())); }
    private void annoncer(Player p, Joueur j) {
        ok(p, "%s : c'est prêt ! <click:run_command:'/objets'><#8fdc7a><b>[Récupérer]</b></click>", Objets.nom(j.fab.quoi)); if (j.muet) return;
        float[] notes = {1.19f, 1.5f, 1.78f}; for (int k = 0; k < 3; k++) { float n = notes[k]; Bukkit.getScheduler().runTaskLater(jeu.pl, () -> p.playSound(p, Sound.BLOCK_NOTE_BLOCK_CHIME, .6f, n), k * 5L); }
        IleInfo i = jeu.api.ile(p.getUniqueId()); if (i == null || !posee(i.id()) || p.getWorld() != jeu.api.monde() || loin(p, i.id()) > LOIN) return; Location c = bloc(sites.get(i.id())).getLocation().add(.5, 1.5, .5);
        p.spawnParticle(Particle.END_ROD, c, 14, 0, 0, 0, .07); p.spawnParticle(Particle.CHERRY_LEAVES, c.clone().add(0, .6, 0), 10, .5, .2, .5, 0);
    }

    // ---------- poser, ranger ----------
    @EventHandler(priority = EventPriority.HIGH) public void poser(BlockPlaceEvent e) {
        Player p = e.getPlayer(); if (Objets.est(e.getItemInHand(), "forge")) {
            boolean permis = !e.isCancelled(); e.setCancelled(true); Block b = e.getBlock(); EquipmentSlot m = e.getHand(); if (permis) Bukkit.getScheduler().runTask(jeu.pl, () -> installer(p, m, b)); return;
        }
        if (Objets.id(e.getItemInHand()) != null) { e.setCancelled(true); return; }
        if (!e.isCancelled() && a(e.getBlock().getRelative(BlockFace.DOWN)) >= 0) { e.setCancelled(true); non(p, "Laisse le ciel libre au-dessus de la Forge."); }
    }
    private void installer(Player p, EquipmentSlot m, Block b) {
        ItemStack o = p.getInventory().getItem(m); IleInfo i = jeu.api.ile(p.getUniqueId()), ici = jeu.api.ileEn(b.getLocation()); if (!p.isOnline() || !Objets.est(o, "forge")) return;
        if (!jeu.permis(p)) { non(p, "Passe en mode survie."); return; } if (i == null || ici == null || ici.id() != i.id()) { non(p, "La Forge se pose sur ton île."); return; } if (posee(i.id())) { non(p, "Ton île a déjà sa Forge."); return; }
        if (!b.isReplaceable() || !b.getRelative(BlockFace.UP).isEmpty() || !b.getWorld().getNearbyEntities(b.getBoundingBox().getVolume() == 0 ? org.bukkit.util.BoundingBox.of(b) : b.getBoundingBox(), x -> x instanceof LivingEntity).isEmpty()) { non(p, "Il lui faut un bloc libre, et le ciel libre juste au-dessus."); return; }
        p.getInventory().setItem(m, o.getAmount() > 1 ? o.asQuantity(o.getAmount() - 1) : null); p.saveData();
        var s = sites.computeIfAbsent(i.id(), k -> new Site()); s.x = b.getX(); s.y = b.getY(); s.z = b.getZ(); s.posee = true; s.vides.removeIf(v -> v[0] == s.x && v[1] == s.y && v[2] == s.z); indexer(i.id(), s); jeu.ecrire(jeu.ligneIle(i.id(), s));
        b.setType(Material.BARRIER); accorder(i.id()); jeu.noter("Forge posée par %s, île %d, en %d %d %d", p.getName(), i.id(), s.x, s.y, s.z); i.annoncer("<#ff9fc0>%s</#ff9fc0> a posé la Forge de l'aube !", p.getName());
        b.getWorld().playSound(b.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_PLACE, 1, .8f); b.getWorld().spawnParticle(Particle.CHERRY_LEAVES, b.getLocation().add(.5, 1.6, .5), 12, .6, .3, .6, 0);
    }
    /** Efface la place, puis rend la Forge au chef. Les fabrications en cours ne bougent pas : elles sont à chaque joueur. */
    boolean ranger(int id) {
        var s = sites.get(id); IleInfo i = jeu.api.ileParId(id); if (s == null || !s.posee || i == null) return false; UUID chef = i.chef();
        s.posee = false; s.vides.add(new int[]{s.x, s.y, s.z}); while (s.vides.size() > 16) s.vides.removeFirst(); cacher(id); actives.remove(id); if (charge(s.x, s.z)) accorder(id);
        jeu.confirmer(ok -> { if (!ok) { if (sites.get(id) == s && !s.posee) { s.posee = true; accorder(id); } return; } jeu.noter("Forge rangée, île %d", id); jeu.de(chef).du.merge("forge", 1, Integer::sum); jeu.livrer(chef); }, jeu.ligneIle(id, s)); return true;
    }
    int nettoyer() { int n = 0; for (int id : List.copyOf(sites.keySet())) { var s = sites.get(id); if (s.posee) jeu.api.monde().getChunkAt(s.x >> 4, s.z >> 4); if (ranger(id)) n++; } return n; }

    // ---------- protéger, ouvrir ----------
    @EventHandler(priority = EventPriority.LOWEST) public void casser(BlockBreakEvent e) { if (a(e.getBlock()) >= 0) { e.setCancelled(true); non(e.getPlayer(), "Pour la ranger, le chef de l'île ouvre /objets."); } }
    @EventHandler(priority = EventPriority.LOWEST) public void remplacer(BlockPlaceEvent e) { if (a(e.getBlock()) >= 0) e.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST) public void ouvrir(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock().getType() != Material.BARRIER || a(e.getClickedBlock()) < 0) return; Player p = e.getPlayer(); if (p.isSneaking() && e.getItem() != null) return;
        e.setCancelled(true); if (e.getHand() == EquipmentSlot.HAND) jeu.menu(p);
    }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { cacher(e.id()); actives.remove(e.id()); if (sites.remove(e.id()) == null) return; parMorceau.values().forEach(l -> l.remove(e.id())); jeu.ecrire(jeu.ligneIle(e.id(), null)); }
}
