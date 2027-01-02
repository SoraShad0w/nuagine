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
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.*;

/** La Forge posée : un bloc barrière et des images flottantes jamais enregistrées dans le monde. La base dit où elle est ; le monde est remis d'accord au chargement. */
final class Forge implements Listener {
    /** Une ligne par île. attente : posée, mais pas encore validée par une sauvegarde du monde. */
    static final class Site { int x, y, z; transient boolean attente; transient UUID par; }
    /** Dans chaque morceau de monde : les barrières qui sont à nous. On n'en touche jamais une autre. */
    private static final NamespacedKey NOTRES = new NamespacedKey("nuagineobjets", "barrieres");
    private record Partie(ItemDisplay e, String modele, float h, Quaternionf q, float taille, float tour) {}
    private static final int LOIN = 24;
    private final Jeu jeu; private final Map<Integer, Site> sites = new HashMap<>(); private final Map<Long, Set<Integer>> parMorceau = new HashMap<>(); private long duree; private int mesures;
    private final Map<Integer, List<Partie>> vues = new HashMap<>(); private final Map<UUID, ItemDisplay> prets = new HashMap<>(); private final Set<Integer> actives = new HashSet<>(); private int temps;
    Forge(Jeu jeu) { this.jeu = jeu; }

    // ---------- places ----------
    void lire(int id, String json) { var s = jeu.lire(json, Site.class); if (jeu.api.ileParId(id) == null) { jeu.ecrire(jeu.ligneIle(id, null)); return; } sites.put(id, s); index(id, s); }
    private static long morceau(int x, int z) { return Chunk.getChunkKey(x >> 4, z >> 4); }
    private void index(int id, Site s) { parMorceau.computeIfAbsent(morceau(s.x, s.z), k -> new HashSet<>()).add(id); }
    private Site oublier(int id) { var s = sites.remove(id); if (s != null) { var l = parMorceau.get(morceau(s.x, s.z)); l.remove(id); if (l.isEmpty()) parMorceau.remove(morceau(s.x, s.z)); } cacher(id); actives.remove(id); return s; }
    boolean posee(int id) { return sites.containsKey(id); }
    private Block bloc(Site s) { return jeu.api.monde().getBlockAt(s.x, s.y, s.z); }
    boolean pres(Player p, int id) { return posee(id) && p.getWorld() == jeu.api.monde() && p.getLocation().distanceSquared(bloc(sites.get(id)).getLocation().add(.5, .5, .5)) < 64; }
    /** Île dont la Forge occupe ce bloc, ou -1. */
    private int a(Block b) { if (b.getWorld() != jeu.api.monde()) return -1; for (int id : parMorceau.getOrDefault(morceau(b.getX(), b.getZ()), Set.of())) { var s = sites.get(id); if (s != null && s.x == b.getX() && s.y == b.getY() && s.z == b.getZ()) return id; } return -1; }

    void demarrer() {
        for (Entity e : jeu.api.monde().getEntitiesByClass(ItemDisplay.class)) if (e.getPersistentDataContainer().has(Objets.CLE)) e.remove();
        for (Chunk c : jeu.api.monde().getLoadedChunks()) accorder(c);
        Bukkit.getScheduler().runTaskTimer(jeu.pl, () -> { long t = System.nanoTime(); battre(); duree += System.nanoTime() - t; mesures++; }, 20, 20);
    }
    void arreter() { for (int id : List.copyOf(vues.keySet())) cacher(id); prets.values().forEach(Entity::remove); prets.clear(); }
    String mesure() { String r = String.format(Locale.ROOT, "Forges : %d posées, %d affichées ; %.3f ms par seconde en moyenne sur %d s.", sites.size(), vues.size(), mesures == 0 ? 0 : duree / 1e6 / mesures, mesures); duree = 0; mesures = 0; return r; }
    private boolean charge(Site s) { return jeu.api.monde().isChunkLoaded(s.x >> 4, s.z >> 4); }
    @EventHandler public void charger(ChunkLoadEvent e) { if (e.getWorld() != jeu.api.monde()) return; Chunk c = e.getChunk(); if (parMorceau.containsKey(c.getChunkKey()) || c.getPersistentDataContainer().has(NOTRES)) Bukkit.getScheduler().runTask(jeu.pl, () -> { if (c.isLoaded()) accorder(c); }); }

    private static int cle(Block b) { return (b.getY() + 64) << 8 | (b.getX() & 15) << 4 | b.getZ() & 15; }
    private static Set<Integer> notres(Chunk c) { var l = new HashSet<Integer>(); int[] a = c.getPersistentDataContainer().get(NOTRES, PersistentDataType.INTEGER_ARRAY); if (a != null) for (int v : a) l.add(v); return l; }
    /** Remet un morceau de monde d'accord avec la base : barrières oubliées retirées, celles des Forges en place, images présentes. */
    private void accorder(Chunk c) {
        var avant = notres(c); var ids = parMorceau.getOrDefault(c.getChunkKey(), Set.of()); var garde = new HashSet<Integer>(); if (avant.isEmpty() && ids.isEmpty()) return;
        for (int id : List.copyOf(ids)) {
            Site s = sites.get(id); Block b = bloc(s); if (b.isEmpty()) b.setType(Material.BARRIER);
            if (b.getType() == Material.BARRIER) garde.add(cle(b)); else jeu.pl.getLogger().warning("Forge de l'île " + id + " : un autre bloc est à sa place en " + s.x + " " + s.y + " " + s.z + ".");
            var l = vues.get(id); if (l == null || l.stream().anyMatch(p -> !p.e.isValid())) { cacher(id); montrer(id, s); }
        }
        for (int v : avant) if (!garde.contains(v)) { Block b = c.getBlock(v >> 4 & 15, (v >> 8) - 64, v & 15); if (b.getType() == Material.BARRIER) b.setType(Material.AIR); }
        if (!garde.equals(avant)) { if (garde.isEmpty()) c.getPersistentDataContainer().remove(NOTRES); else c.getPersistentDataContainer().set(NOTRES, PersistentDataType.INTEGER_ARRAY, garde.stream().mapToInt(Integer::intValue).toArray()); }
    }

    // ---------- images ----------
    private static Quaternionf q(double x, double y, double z) { return new Quaternionf().rotationXYZ((float) java.lang.Math.toRadians(x), (float) java.lang.Math.toRadians(y), (float) java.lang.Math.toRadians(z)); }
    private ItemDisplay image(Location l, ItemStack o, float h, Quaternionf r, float t, int lumiere) {
        l.setYaw(180); return l.getWorld().spawn(l, ItemDisplay.class, e -> {
            e.setPersistent(false); e.getPersistentDataContainer().set(Objets.CLE, PersistentDataType.STRING, "image"); e.setItemStack(o); e.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            e.setBrightness(new Display.Brightness(lumiere, 15)); e.setViewRange(.8f); e.setTransformation(new Transformation(new Vector3f(0, h, 0), r, new Vector3f(t, t, t), new Quaternionf()));
        });
    }
    private void montrer(int id, Site s) {
        Location c = bloc(s).getLocation().add(.5, .5, .5); String fin = actives.contains(id) ? "_active" : ""; var l = new ArrayList<Partie>(); record P(String m, float h, Quaternionf q, float t, float tour) {}
        var plan = List.of(new P("forge_socle" + fin, 0, q(0, 0, 0), 1, 0), new P("forge_coeur" + fin, .74f, q(0, 20, 0), 1, 24), new P("forge_anneau", .74f, q(18, 25, 12), .8f, 40), new P("forge_anneau", .74f, q(-52, 10, 28), .66f, -32), new P("forge_eclats", .74f, q(0, 15, 0), .82f, -20));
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
            IleInfo i = jeu.api.ileParId(id); boolean on = i.joueurs().stream().anyMatch(u -> jeu.de(u).fab != null); if (on != actives.contains(id)) { if (on) actives.add(id); else actives.remove(id); cacher(id); montrer(id, sites.get(id)); }
            var v = vues.get(id); if (v == null) return; if (v.stream().anyMatch(p -> !p.e.isValid())) { accorder(bloc(sites.get(id)).getChunk()); return; } Location c = bloc(sites.get(id)).getLocation().add(.5, 1.35, .5);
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
        p.getInventory().setItem(m, o.getAmount() > 1 ? o.asQuantity(o.getAmount() - 1) : null);
        var s = new Site(); s.x = b.getX(); s.y = b.getY(); s.z = b.getZ(); s.attente = true; s.par = p.getUniqueId(); sites.put(i.id(), s); index(i.id(), s); b.setType(Material.BARRIER); accorder(b.getChunk());
        jeu.api.gagnerContreObjets(p.getUniqueId(), 0, () -> s.attente = false, jeu.ligneIle(i.id(), s));
        jeu.noter("Forge posée par %s, île %d, en %d %d %d", p.getName(), i.id(), s.x, s.y, s.z); i.annoncer("<#ff9fc0>%s</#ff9fc0> a posé la Forge de l'aube !", p.getName());
        b.getWorld().playSound(b.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_PLACE, 1, .8f); b.getWorld().spawnParticle(Particle.CHERRY_LEAVES, b.getLocation().add(.5, 1.6, .5), 12, .6, .3, .6, 0);
    }
    /** Efface la place, puis rend la Forge au chef. Les fabrications en cours ne bougent pas : elles sont à chaque joueur. Renvoie ce qui empêche, ou null. */
    String ranger(int id) {
        var s = sites.get(id); IleInfo i = jeu.api.ileParId(id); if (s == null || i == null) return "Il n'y a pas de Forge ici."; if (s.attente) return "Elle vient d'être posée : attends quelques secondes.";
        oublier(id); jeu.rendreForge(i.chef(), jeu.ligneIle(id, null), ok -> {
            if (!ok) { if (!sites.containsKey(id) && i.existe()) { sites.put(id, s); index(id, s); } } else jeu.noter("Forge rangée, île %d, en %d %d %d", id, s.x, s.y, s.z); if (charge(s)) accorder(jeu.api.monde().getChunkAt(s.x >> 4, s.z >> 4)); }); return null;
    }
    int nettoyer() { int n = 0; for (int id : List.copyOf(sites.keySet())) { var s = sites.get(id); jeu.api.monde().getChunkAt(s.x >> 4, s.z >> 4); if (ranger(id) == null) n++; } return n; }

    // ---------- protéger, ouvrir ----------
    @EventHandler(priority = EventPriority.LOWEST) public void casser(BlockBreakEvent e) { int id = a(e.getBlock()); if (id >= 0) { e.setCancelled(true); reprendre(e.getPlayer(), id); } }
    /** Coup en cours sur une Forge : laquelle, depuis quand, dernier geste (en ticks). */
    private record Coup(int id, int debut, int dernier) {}
    private static final int TENIR = 24, PAUSE = 12; private final Map<UUID, Coup> coups = new HashMap<>();
    /** Une barrière ne se casse pas en survie : on compte donc le temps passé à frapper, clic tenu ou clics répétés. En créatif, c'est BlockBreakEvent, tout de suite. */
    @EventHandler(priority = EventPriority.HIGHEST) public void frapper(PlayerInteractEvent e) {
        if (e.getAction() != Action.LEFT_CLICK_BLOCK || e.getClickedBlock().getType() != Material.BARRIER) return; int id = a(e.getClickedBlock()); Player p = e.getPlayer(); if (id < 0 || !jeu.permis(p)) return;
        e.setCancelled(true); int t = Bukkit.getCurrentTick(); Coup c = coups.get(p.getUniqueId()); if (c != null && c.id == id && t - c.dernier <= PAUSE) return; if (!chef(p, id)) return;
        coups.put(p.getUniqueId(), new Coup(id, t, t)); ok(p, "Continue de frapper pour reprendre la Forge."); e.getClickedBlock().getWorld().playSound(e.getClickedBlock().getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, .8f, .8f);
    }
    @EventHandler public void geste(PlayerAnimationEvent e) {
        Player p = e.getPlayer(); Coup c = coups.get(p.getUniqueId()); if (c == null) return; int t = Bukkit.getCurrentTick(); Block b = p.getTargetBlockExact(6);
        if (t - c.dernier > PAUSE || b == null || a(b) != c.id || !jeu.permis(p)) { coups.remove(p.getUniqueId()); return; }
        if (t - c.debut < TENIR) { coups.put(p.getUniqueId(), new Coup(c.id, c.debut, t)); return; } coups.remove(p.getUniqueId()); reprendre(p, c.id);
    }
    @EventHandler public void partir(PlayerQuitEvent e) { coups.remove(e.getPlayer().getUniqueId()); }
    private boolean chef(Player p, int id) { IleInfo i = jeu.api.ileParId(id); if (i != null && i.chef().equals(p.getUniqueId())) return true; non(p, "Seul le chef de l'île peut reprendre la Forge."); return false; }
    /** Même chemin que le bouton « Ranger » : la place s'efface et la Forge devient due au chef dans une seule écriture. Sac plein : elle attend. */
    private void reprendre(Player p, int id) { if (!chef(p, id)) return; String r = ranger(id); if (r == null) ok(p, "Forge reprise : pose-la où tu veux sur ton île."); else non(p, "%s", r); }
    @EventHandler(priority = EventPriority.LOWEST) public void remplacer(BlockPlaceEvent e) { if (a(e.getBlock()) >= 0) e.setCancelled(true); }
    /** Le cœur reste libre, même pour un seau ou un objet posé par un autre plugin (qui doit respecter ce refus). */
    @EventHandler(priority = EventPriority.LOWEST) public void coeur(PlayerInteractEvent e) { if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getItem() != null && !e.getItem().getType().isBlock() && a(e.getClickedBlock().getRelative(e.getBlockFace()).getRelative(BlockFace.DOWN)) >= 0) e.setUseItemInHand(org.bukkit.event.Event.Result.DENY); }
    @EventHandler(priority = EventPriority.HIGHEST) public void ouvrir(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock().getType() != Material.BARRIER || a(e.getClickedBlock()) < 0) return; Player p = e.getPlayer(); if (p.isSneaking() && e.getItem() != null) return;
        e.setCancelled(true); if (e.getHand() == EquipmentSlot.HAND) jeu.menu(p);
    }
    @EventHandler public void supprimee(IleSupprimeeEvent e) { var s = oublier(e.id()); if (s == null) return; var l = jeu.ligneIle(e.id(), null);
        if (s.attente) jeu.api.gagnerContreObjets(s.par, 0, l); else jeu.ecrire(l);       // une ligne qui attend encore ne s'écrit que par le même chemin
        if (charge(s)) accorder(jeu.api.monde().getChunkAt(s.x >> 4, s.z >> 4)); }
}
