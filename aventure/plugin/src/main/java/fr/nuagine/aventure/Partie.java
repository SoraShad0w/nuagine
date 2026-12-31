package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

/** Un groupe dans une copie du donjon, du seuil au réveil de la cloche. Tout est décidé ici, côté serveur ; rien n'est gardé dans le monde. */
final class Partie {
    static final int SEUIL = 0, CARILLONS = 1, PUITS = 2, BRUMES = 3, SOUVENIRS = 4, VEILLEUR = 5, EVEIL = 6;
    static final String[] CLES = {"seuil", "carillons", "puits", "brumes", "souvenirs", "veilleur"}, NOMS = {"Le seuil", "Les carillons", "Le puits aux racines", "La clairière des brumes", "La chambre des souvenirs", "Le Veilleur"};
    private static final int[] LANTERNE = {-1, 0, 0, 4, 4, 5, 5};      // lanterne de départ de chaque salle
    private static final int ABSENCE = 6000;                         // 5 minutes
    private static final Particle.DustOptions ROSE = new Particle.DustOptions(Color.fromRGB(0xff9fc0), 1.3f), OMBRE = new Particle.DustOptions(Color.fromRGB(0x5a2f4b), 1.6f), OR = new Particle.DustOptions(Color.fromRGB(0xffcf57), 1.2f);

    /** Ce qu'un joueur a fait pendant cette partie. */
    static final class Suivi { int gestes, lanterne = -1, chutes, souvenir = -1, tranquille, parti = -1; final Set<Integer> racines = new HashSet<>(); double vie; boolean paye, arrive, recu; Location vu; }
    private record Apres(int quand, Runnable quoi) {}

    final NuagineAventure pl; final int copie, debut; private final int dx; private final World w; final Scene scene; private final Plan r; private final Random h = ThreadLocalRandom.current();
    final Map<UUID, Suivi> suivis = new LinkedHashMap<>(); private final List<Apres> apres = new ArrayList<>(); private final Location[] retours; private final boolean[] allumees;
    private final BossBar but = BossBar.bossBar(mm(""), 0, BossBar.Color.PINK, BossBar.Overlay.PROGRESS); private Kitsu kitsu;
    int salle; private int n, bouge; boolean fermee;

    Partie(NuagineAventure pl, int copie, Collection<Player> joueurs, int debut) {
        this.pl = pl; this.copie = copie; this.debut = debut; dx = copie * Monde.ECART; w = pl.monde.w; scene = new Scene(pl); r = pl.plan; salle = debut;
        for (Player p : joueurs) suivis.put(p.getUniqueId(), new Suivi());
        allumees = new boolean[r.lanternes.length]; retours = new Location[r.lanternes.length];
    }

    // ---------- ouverture ----------
    void commencer() {
        if (fermee) return; for (Entity e : w.getEntities()) if (!(e instanceof Player) && Math.floorDiv(e.getLocation().getBlockX() + 256, Monde.ECART) == copie) e.remove();
        remettre(); for (int i = 0; i < retours.length; i++) retours[i] = appui(r.lanternes[i]);
        for (int i = 0; i <= LANTERNE[debut]; i++) allumer(i);
        for (int k = CARILLONS; k < debut; k++) porte(CLES[k], false);
        decor(); kitsu = new Kitsu(scene, debut == 0 ? L(2.5, 101, 17.5, 0) : poste(), this::conseil);
        for (UUID u : suivis.keySet()) { Player p = Bukkit.getPlayer(u); if (p != null) entrer(p); }
        ouvrirSalle();
    }
    /** Entrée ou retour dans le groupe. */
    void entrer(Player p) {
        Suivi s = suivis.get(p.getUniqueId()); s.lanterne = Math.max(s.lanterne, LANTERNE[Math.min(salle, VEILLEUR)]); s.vie = p.getHealth(); s.vu = null; s.parti = -1; p.closeInventory(); p.leaveVehicle();
        p.teleportAsync(retour(s)).thenAccept(ok -> {
            if (!ok || fermee || !p.isOnline()) { s.parti = n; return; }
            p.setWorldBorder(null); p.setFallDistance(0); scene.voir(p); p.showBossBar(but); soigner(p);
        });
    }
    /** Le joueur n'est plus dans le donjon : commande, admin ou déconnexion. Sa place est gardée 5 minutes. */
    void absent(Player p) { sortir(p, true); }
    /** Départ choisi : la place n'est pas gardée. */
    void quitter(Player p) { sortir(p, false); suivis.remove(p.getUniqueId()); }
    private void sortir(Player p, boolean garder) {
        Suivi s = suivis.get(p.getUniqueId()); if (s == null || s.parti >= 0) return; s.parti = n; scene.oublier(p); p.hideBossBar(but); if (!p.isDead() && s.vie > 0) p.setHealth(Math.clamp(s.vie, 1, max(p)));
        if (garder && !fermee && p.isOnline()) ok(p, "Ta place est gardée 5 minutes. <click:run_command:'/aventure reprendre'><#8fdc7a><b>[Reprendre]</b></#8fdc7a></click>");
    }
    void fermer() {
        if (fermee) return; fermee = true; var l = presents(); scene.vider(); for (Player p : l) { p.hideBossBar(but); pl.auSpawn(p); }
        pl.finie(this);
    }
    List<Player> presents() { var l = new ArrayList<Player>(); suivis.forEach((u, s) -> { Player p = Bukkit.getPlayer(u); if (p != null && s.parti < 0 && p.getWorld() == w) l.add(p); }); return l; }

    // ---------- outils ----------
    private Location L(double x, double y, double z) { return new Location(w, dx + x, y, z); }
    private Location L(double x, double y, double z, float yaw) { return new Location(w, dx + x, y, z, yaw, 0); }
    private Block B(int[] p) { return w.getBlockAt(dx + p[0], p[1], p[2]); }
    private void dans(int t, Runnable q) { apres.add(new Apres(n + t, q)); }
    private static double max(Player p) { return p.getAttribute(Attribute.MAX_HEALTH).getValue(); }
    private static void soigner(Player p) { if (!p.isDead()) p.setHealth(max(p)); p.setFireTicks(0); }
    private int nombre() { return Math.max(1, presents().size()); }
    private void son(Location l, Sound s, float v, float t) { w.playSound(l, s, SoundCategory.RECORDS, v, t); }
    private void dire(String t, Object... a) { var c = mm("<#ff9fc0><b>Kitsu</b></#ff9fc0> <#c9a0ae>›</#c9a0ae> <#ffe9dc>" + t, a); for (Player p : presents()) p.sendMessage(c); if (kitsu != null) kitsu.dire(mm("<#ffe9dc>" + t, a)); }
    private void info(String t, Object... a) { var c = mm("<#ffe9dc>" + t, a); for (Player p : presents()) p.sendActionBar(c); }
    private void geste(Player p) { Suivi s = suivis.get(p.getUniqueId()); s.gestes |= 1 << Math.min(salle, VEILLEUR); bouge = n; }
    private boolean fait(Suivi s, int k) { return (s.gestes >> k & 1) == 1; }
    private Location retour(Suivi s) { return (s.lanterne < 0 ? L(r.depart[0], r.depart[1], r.depart[2], 180) : retours[s.lanterne]).clone(); }
    /** Une place sûre à côté d'une lanterne : sol plein, deux blocs libres. */
    private Location appui(int[] p) {
        Block bon = null; double note = 99;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            Block b = w.getBlockAt(dx + p[0] + x, p[1], p[2] + z); if (x == 0 && z == 0 || !b.getRelative(0, -1, 0).isSolid() || !b.isPassable() || !b.getRelative(0, 1, 0).isPassable() || b.isLiquid()) continue;
            double v = Math.abs(p[0] + x) + Math.abs(z) * .1; for (int[] c : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (!b.getRelative(c[0], 1, c[1]).isPassable()) v += 3;      // vers le milieu du chemin, jamais contre un mur
            if (v < note) { note = v; bon = b; }
        }
        if (bon != null) return bon.getLocation().add(.5, 0, .5).setDirection(new Vector(0, 0, -1));
        return L(p[0] + .5, p[1], p[2] + 1.5, 180);
    }

    // ---------- décor qui change ----------
    private void remettre() {
        for (String k : r.portes.keySet()) porte(k, true); for (int[] p : r.lanternes) w.getBlockAt(dx + p[0], p[1] + 2, p[2]).setType(Material.GRAY_STAINED_GLASS, false);
        for (int[] p : r.secret) B(p).setBlockData(Bukkit.createBlockData("minecraft:azalea_leaves[persistent=true]"), false); for (int[] p : r.cloches) sol(p, false);
    }
    private void sol(int[] p, boolean on) { w.getBlockAt(dx + p[0], p[1] - 1, p[2]).setType(on ? Material.PEARLESCENT_FROGLIGHT : Material.POLISHED_ANDESITE, false); }
    private void porte(String k, boolean fermee) { for (int[] p : r.portes.get(k)) { Block b = B(p); if (!fermee && b.getType() != Material.AIR) w.spawnParticle(Particle.CHERRY_LEAVES, b.getLocation().add(.5, .5, .5), 2, .3, .3, .3, 0); b.setType(fermee ? Material.MAGENTA_STAINED_GLASS : Material.AIR, false); } }
    private void allumer(int i) { if (allumees[i]) return; allumees[i] = true; int[] p = r.lanternes[i]; w.getBlockAt(dx + p[0], p[1] + 2, p[2]).setType(Material.PEARLESCENT_FROGLIGHT, false); w.spawnParticle(Particle.DUST, L(p[0] + .5, p[1] + 2.5, p[2] + .5), 20, .5, .5, .5, OR); }
    private final Map<Integer, Entity[]> sonnettes = new HashMap<>(); private final Map<Integer, Entity[]> socles = new HashMap<>();
    /** La sonnette suspendue la plus proche de ce point au sol. */
    private Entity[] cloche(double x, double z) {
        double[] c = Arrays.stream(r.sonnettes).filter(q -> q[3] != 1.6).min(Comparator.comparingDouble(q -> Math.hypot(q[0] - x, q[2] - z))).orElseThrow(); float k = (float) c[3];
        return new Entity[]{scene.modele(L(c[0], c[1], c[2]), "cloche", k, Scene.Vue.PACK), scene.bloc(L(c[0], c[1] - .5 * k, c[2]), Material.GOLD_BLOCK.createBlockData(), .7f * k, .9f * k, .7f * k, Scene.Vue.SANS)};
    }
    private void briller(Entity[] c, boolean on) { for (Entity e : c) { e.setGlowing(on); ((Display) e).setGlowColorOverride(Color.fromRGB(0xffcf57)); ((Display) e).setBrightness(on ? new Display.Brightness(15, 15) : Scene.DOUX); } }
    private void decor() {
        for (double[] c : r.sonnettes) if (c[2] > 0) cloche(c[0], c[2]);
        for (int i = 0; i < 4; i++) { int[] c = r.carillons[i]; int k = i; sonnettes.put(i, cloche(c[0] + .5, c[2] + .5)); scene.zone(L(c[0] + .5, c[1], c[2] + .5), 1.9f, c[3] + 2, p -> sonner(p, k)); }
        Material[] m = {Material.GOLD_BLOCK, Material.AMETHYST_BLOCK, Material.PINK_CONCRETE, Material.CHERRY_WOOD, Material.PEARLESCENT_FROGLIGHT, Material.CALCITE};
        for (int i = 0; i < 6; i++) { double[] c = r.souvenirs[i]; int k = i; socles.put(i, new Entity[]{scene.bloc(L(c[0] + .5, c[1] + .85, c[2] + .5), m[i].createBlockData(), .36f, .36f, .36f, Scene.Vue.TOUS)}); scene.zone(L(c[0] + .5, c[1] - 1, c[2] + .5), 1.2f, 2.4f, p -> choisir(p, k)); }
        gardien();
    }

    // ---------- à chaque tour ----------
    void tick() {
        if (fermee || kitsu == null) return; n++;
        for (var a : List.copyOf(apres)) if (a.quand <= n) { apres.remove(a); a.quoi.run(); if (fermee) return; }
        kitsu.tick(); var l = presents();
        for (Player p : l) { if (p.getLocation().getY() < r.chute) tomber(p); if (n % 10 == 0) suivre(p, suivis.get(p.getUniqueId())); }
        switch (salle) { case SEUIL -> { if (n % 20 == 0 && l.stream().anyMatch(p -> p.getLocation().getZ() < 6)) kitsu.aller(poste()); } case CARILLONS -> carillons(); case PUITS -> puits(l); case BRUMES -> brumes(l); case SOUVENIRS -> souvenirs(l); case VEILLEUR -> veilleur(l); default -> {} }
        if (n % 20 != 0) return;
        suivis.values().removeIf(s -> s.parti >= 0 && n - s.parti > ABSENCE);
        if (suivis.isEmpty()) { fermer(); return; }
        if (n - bouge == ABSENCE - 600) info("Toujours là ? Le donjon se referme dans 30 secondes."); if (n - bouge > ABSENCE) fermer();
    }
    private void suivre(Player p, Suivi s) {
        Location o = p.getLocation(); if (s.vu == null || s.vu.getWorld() != w || s.vu.distanceSquared(o) > 4) { s.vu = o; bouge = n; }
        for (int i = s.lanterne + 1; i < allumees.length; i++) if (allumees[i] && retours[i].distanceSquared(o) < 12) { s.lanterne = i; soigner(p); p.sendActionBar(mm(OUI + "Point de retour enregistré")); p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.4f); }
        if (salle >= SOUVENIRS && o.getX() - dx > 13 && o.getX() - dx < 22 && Math.abs(o.getZ() - r.secret[0][2]) < 6) pl.oreille(p);
    }
    /** Chute : jamais de mort, retour à la dernière lanterne. */
    private void tomber(Player p) {
        Suivi s = suivis.get(p.getUniqueId()); if (s.tranquille > n) return; s.tranquille = n + 20; p.setFallDistance(0);
        boolean aide = salle > PUITS && s.lanterne < 4 && ++s.chutes >= 2; if (aide) s.lanterne = 4; if (salle == PUITS) s.chutes++;
        p.teleportAsync(retour(s)); soigner(p); p.playSound(p, Sound.ENTITY_FOX_AMBIENT, 1, 1); if (aide) p.sendMessage(mm("<#ff9fc0><b>Kitsu</b></#ff9fc0> <#c9a0ae>›</#c9a0ae> <#ffe9dc>Accroche-toi à ma queue. Hop."));
        else p.sendActionBar(mm("<#ffe9dc>" + List.of("Tu es tombé ? Moi aussi. Exprès.", "Le nuage t'a rendu.", "Encore une fois, doucement.").get(h.nextInt(3))));
    }
    /** Coup reçu, en part de la vie totale. À zéro on s'endort et on se réveille à la lanterne. */
    private void blesser(Player p, double part, Vector pousse) {
        Suivi s = suivis.get(p.getUniqueId()); if (s.tranquille > n || p.isDead()) return; s.tranquille = n + 20; double v = p.getHealth() - part * max(p); p.sendHurtAnimation(0); p.playSound(p, Sound.ENTITY_PLAYER_HURT, .6f, 1.2f); if (pousse != null) p.setVelocity(pousse);
        if (v > .5) { p.setHealth(v); return; }
        soigner(p); s.tranquille = n + 60; p.teleportAsync(retour(s)); p.showTitle(Title.title(mm(""), mm("<#ffc6da>Tu t'es endormi un instant..."), Title.Times.times(Duration.ofMillis(200), Duration.ofSeconds(2), Duration.ofMillis(500)))); if (salle == VEILLEUR) jauge = Math.max(0, jauge - .04);
    }

    // ---------- passer d'une salle à l'autre ----------
    private static final String[] BUTS = {"Descends avec Kitsu et allume la lanterne", "Regarde les cloches, puis refais le même ordre", "Monte de racine en racine", "Touche chaque brume trois fois", "Choisis un souvenir", "Fais sonner les cloches qui s'allument", "La cloche est réveillée"};
    private static final String[] ACCUEIL = {"C'est ici. Je connais le chemin. Je connaissais.", "Écoute avec les yeux. Puis réponds-leur.", "Il faut monter. Ne regarde pas en bas. Moi, j'ai regardé.", "Les brumes ne sont pas méchantes. Elles boudent. Touche-les.", "Prends un souvenir. Un seul, les autres t'attendront.", "Chut. Il dort. Enfin... il dort fort.", ""};
    private void ouvrirSalle() {
        but.name(mm("<#ffe9dc>" + BUTS[salle])); but.progress(salle == VEILLEUR ? 0 : 1); if (salle < EVEIL) dans(30, () -> dire(ACCUEIL[salle])); if (salle > SEUIL && salle < EVEIL) kitsu.aller(poste());
        if (salle == CARILLONS) { manche = 0; dans(90, this::nouvelOrdre); }
        if (salle == VEILLEUR && nombre() > 1) dans(100, () -> dire("Partagez-vous les cloches."));
    }
    private Location poste() { return switch (salle) { case SEUIL, CARILLONS -> L(2.5, 73, -37.5, 180); case PUITS -> L(2.5, 73, -67.5, 180); case BRUMES -> L(2.5, 99, -98.5, 180); case SOUVENIRS -> L(1.5, 99, -138.5, 180); default -> L(2.5, 99, -164.5, 180); }; }
    /** La salle est réussie : la porte s'ouvre et chaque participant est payé. */
    private void reussir(int k) {
        if (salle != k) return; son(presents().isEmpty() ? poste() : presents().getFirst().getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, .7f, 1.3f); kitsu.joie(); if (r.portes.containsKey(CLES[k])) porte(CLES[k], false);
        for (Player p : presents()) if (fait(suivis.get(p.getUniqueId()), k)) payer(p, k);
        salle++; for (Player p : presents()) soigner(p); for (Player p : presents()) if (k == SEUIL || fait(suivis.get(p.getUniqueId()), k)) pl.reprise(p, salle > VEILLEUR ? 0 : salle);
        if (salle < EVEIL) ouvrirSalle();
    }
    private void payer(Player p, int k) { if (k > SEUIL && pl.payer(p, CLES[k], NOMS[k])) suivis.get(p.getUniqueId()).paye = true; }
    /** Admin, pour un essai : saute à cette salle. */
    void sauter(int k) { while (salle < k && salle < VEILLEUR) { int s = salle; for (Suivi x : suivis.values()) x.gestes |= 1 << s; if (r.portes.containsKey(CLES[s])) porte(CLES[s], false); salle++; } for (int i = 0; i <= LANTERNE[salle]; i++) allumer(i); apres.clear(); vagues.values().forEach(this::disparaitre); vagues.clear(); for (Player p : presents()) { Suivi s = suivis.get(p.getUniqueId()); s.lanterne = LANTERNE[salle]; s.arrive |= salle > PUITS; p.teleportAsync(retour(s)); } ouvrirSalle(); }

    void toucheBloc(Player p, Block b) {
        if (suivis.get(p.getUniqueId()) == null) return; int x = b.getX() - dx, y = b.getY(), z = b.getZ();
        for (int i = 0; i < r.lanternes.length; i++) { int[] q = r.lanternes[i]; if (q[0] != x || q[2] != z || y < q[1] || y > q[1] + 3 || allumees[i]) continue;
            if (i == 5 && salle < VEILLEUR) return; allumer(i); son(b.getLocation(), Sound.ITEM_FLINTANDSTEEL_USE, 1, 1.2f); geste(p); if (salle == SEUIL) reussir(SEUIL); else if (salle == PUITS) kitsuPuits(); }
        for (int[] q : r.secret) if (q[0] == x && q[1] == y && q[2] == z && b.getType() == Material.AZALEA_LEAVES) { for (int[] v : r.secret) { w.spawnParticle(Particle.BLOCK, B(v).getLocation().add(.5, .5, .5), 20, .3, .3, .3, B(v).getBlockData()); B(v).setType(Material.AIR, false); } son(b.getLocation(), Sound.BLOCK_AZALEA_LEAVES_BREAK, 1, 1); dire("Tiens. Ça, je ne l'avais pas vu. Si."); }
    }
    private void conseil(Player p) {
        kitsu.regarder(p.getLocation()); String t = switch (salle) {
            case SEUIL -> salleSeuil(p); case CARILLONS -> "Les dalles s'éclairent l'une après l'autre. Frappe les cloches dans le même ordre."; case PUITS -> "Les lanternes gardent ta place. Je t'attends près de la prochaine."; case BRUMES -> "Trois petites tapes chacune. Recule quand elles gonflent.";
            case SOUVENIRS -> "La fresque raconte un matin. Et ce feuillage, à droite... non, rien."; case VEILLEUR -> "Une ombre au sol ? Bouge. Une vague ? Saute. Une cloche dorée ? Frappe-la."; default -> "Merci. Quand tu veux : /aventure quitter."; };
        p.sendMessage(mm("<#ff9fc0><b>Kitsu</b></#ff9fc0> <#c9a0ae>›</#c9a0ae> <#ffe9dc>" + t)); kitsu.dire(mm("<#ffe9dc>" + t)); if (h.nextInt(4) == 0) kitsu.joie(); p.playSound(p, Sound.ENTITY_FOX_AMBIENT, .7f, 1.3f);
    }
    private static String salleSeuil(Player p) { return p.getLocation().getY() > 90 ? "Descends l'escalier, sous l'arbre. Je te suis. Devant." : "Cette lanterne est éteinte. Touche-la : c'est là que tu reviendras."; }

    // ---------- 2. les carillons ----------
    private static final float[] NOTES = {.8f, 1f, 1.2f, 1.6f}; private int manche, place, ecoute = -1; private int[] ordre = {};
    private void nouvelOrdre() { if (salle != CARILLONS) return; ordre = h.ints(3 + manche, 0, 4).toArray(); for (int i = 1; i < ordre.length; i++) if (ordre[i] == ordre[i - 1]) ordre[i] = (ordre[i] + 1 + h.nextInt(3)) % 4; but.progress(manche / 3f); montrerOrdre(nombre() == 1 ? 2 : 1); }
    int[] ordre() { return ecoute >= 0 ? ordre.clone() : null; }
    /** Seul, tout l'ordre est visible, deux fois. À plusieurs, chacun en voit une partie : il faut se parler. */
    private void montrerOrdre(int fois) {
        ecoute = -1; place = 0; var l = presents(); int m = Math.max(1, l.size()), d = h.nextInt(m); info(m > 1 ? "Chacun voit une partie de l'ordre : parlez-vous !" : "Regarde bien...");
        for (int f = 0; f < fois; f++) for (int i = 0; i < ordre.length; i++) { int k = ordre[i], num = i + 1; Player p = l.isEmpty() ? null : l.get((i + d) % m); if (p != null) dans(20 + f * (ordre.length * 18 + 30) + i * 18, () -> { if (salle == CARILLONS && p.isOnline() && p.getWorld() == w) eclairer(p, k, m > 1 ? num : 0); }); }
        dans(20 + fois * (ordre.length * 18 + 30), () -> { if (salle == CARILLONS) { ecoute = n; info("À toi : %s cloches", ordre.length); } });
    }
    private void eclairer(Player p, int k, int num) {
        int[] c = r.carillons[k]; for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) p.sendBlockChange(L(c[0] + x, c[1] - 1, c[2] + z), Material.PEARLESCENT_FROGLIGHT.createBlockData());
        p.playSound(L(c[0] + .5, c[1] + 3, c[2] + .5), Sound.BLOCK_NOTE_BLOCK_BELL, SoundCategory.RECORDS, 1.5f, NOTES[k]); p.spawnParticle(Particle.DUST, L(c[0] + .5, c[1] + 2.5, c[2] + .5), 40, .5, 1, .5, 0, OR); if (num > 0) p.sendActionBar(mm("<#ffd9a8>Cloche n° %s", num));
        dans(13, () -> { if (p.isOnline() && p.getWorld() == w) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { Location q = L(c[0] + x, c[1] - 1, c[2] + z); p.sendBlockChange(q, q.getBlock().getBlockData()); } });
    }
    private void carillons() { if (ecoute >= 0 && n - ecoute > 500) { dire("On recommence ? Regarde."); montrerOrdre(1); } }
    private void sonner(Player p, int k) {
        if (!suivis.containsKey(p.getUniqueId())) return; int[] c = r.carillons[k]; Location o = L(c[0] + .5, c[1] + c[3] - .5, c[2] + .5); son(o, Sound.BLOCK_NOTE_BLOCK_BELL, 1.5f, NOTES[k]); briller(sonnettes.get(k), true); dans(8, () -> briller(sonnettes.get(k), false));
        if (salle != CARILLONS) return; if (ecoute < 0) { p.sendActionBar(mm("<#ffe9dc>Pas encore : regarde l'ordre.")); return; }
        geste(p); ecoute = n; w.spawnParticle(Particle.DUST, o, 15, .4, .4, .4, ROSE);
        if (ordre[place] != k) { son(o, Sound.BLOCK_NOTE_BLOCK_BASS, 1, .7f); dire(List.of("Presque. Elles recommencent.", "Celle-là chantait après.", "Pas grave. Encore.").get(h.nextInt(3))); ecoute = -1; dans(40, () -> { if (salle == CARILLONS) montrerOrdre(nombre() == 1 ? 2 : 1); }); return; }
        if (++place < ordre.length) { info("%s / %s", place, ordre.length); return; }
        ecoute = -1; if (++manche == 3) reussir(CARILLONS); else { info("Bravo ! Encore %s.", 3 - manche); son(o, Sound.ENTITY_PLAYER_LEVELUP, .6f, 1.5f); dans(50, this::nouvelOrdre); }
    }

    // ---------- 3. le puits ----------
    private void kitsuPuits() { for (int i = 1; i <= 3; i++) if (!allumees[i]) { kitsu.aller(retours[i]); return; } kitsu.aller(L(2.5, 99, -87.5, 0)); }
    private void puits(List<Player> l) { if (n % 4 == 0) for (Player p : l) monter(p); if (n % 100 == 0 && l.stream().anyMatch(p -> p.getLocation().getZ() < -68)) kitsuPuits(); }
    private void monter(Player p) {
        Suivi s = suivis.get(p.getUniqueId()); Location o = p.getLocation(); double x = o.getX() - dx;
        for (int i = 0; i < r.puits.length; i++) { double[] q = r.puits[i]; if (Math.abs(o.getY() - q[1]) < .7 && Math.hypot(x - q[0] - .5, o.getZ() - q[2] - .5) < 3 && s.racines.add(i)) { if (s.racines.size() == 3) geste(p); if (salle == PUITS) but.progress(Math.max(but.progress(), 0)); } }
        if (salle == PUITS && n % 20 == 0) but.progress((float) Math.clamp((presents().stream().mapToDouble(j -> j.getLocation().getY()).max().orElse(73) - 73) / 26, 0, 1));
        if (o.getY() < 98.5 || o.getZ() > -84 || o.getZ() < -97 || s.arrive) return;
        if (s.racines.size() < 10 && debut <= PUITS) { p.sendActionBar(mm(NON + "Il faut monter par les racines.")); p.teleportAsync(retour(s)); return; }      // arrivé en haut sans grimper
        s.arrive = true; s.gestes |= 1 << PUITS; if (salle == PUITS) reussir(PUITS); else payer(p, PUITS);
    }

    // ---------- 4. les brumes ----------
    private final class Brume { Location o; Entity[] corps; Interaction zone; int vie = pl.getConfig().getInt("brume.coups", 3), recul, souffle, touche; double phase = h.nextDouble() * 6; Vector v = new Vector(); }
    private final Map<UUID, Brume> vagues = new HashMap<>(); private int vague, pause; private int total;
    private void brumes(List<Player> l) {
        if (n % 4 == 0) for (Player p : l) if (!suivis.get(p.getUniqueId()).arrive && debut <= PUITS) monter(p);
        var la = l.stream().filter(p -> p.getLocation().getZ() < -99 && p.getLocation().getZ() > -129).toList(); if (vagues.isEmpty()) {
            if (vague == 3) { reussir(BRUMES); return; } if (la.isEmpty() || pause > n) return; int[][] combien = {{3, 4, 5}, {5, 7, 8}, {8, 11, 14}}; total = combien[Math.min(2, l.size() - 1)][vague++];
            for (int i = 0; i < total; i++) { double[] q = r.brumes[i % r.brumes.length]; naitre(L(q[0] + h.nextDouble(-1, 1), q[1] + 1, q[2] + h.nextDouble(-1, 1))); } info("Vague %s sur 3", vague); return;
        }
        if (n % 10 == 0) but.progress((float) vagues.size() / Math.max(1, total)); if (n % 2 != 0) return; double vit = pl.getConfig().getDouble("brume.vitesse", .11) * 2;
        for (Brume b : List.copyOf(vagues.values())) {
            Player c = la.stream().min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(b.o))).orElse(null); double d = 99; Vector v = new Vector();
            if (c != null) { v = c.getLocation().toVector().subtract(b.o.toVector()).setY(0); d = v.length(); if (d > .1) v.multiply(1 / d); }
            if (b.recul > 0) { b.recul -= 2; b.o.add(b.v); }
            else if (b.souffle > 0) { b.souffle -= 2; if (b.souffle == 0) { w.spawnParticle(Particle.CLOUD, b.o, 12, .6, .3, .6, .05); son(b.o, Sound.ENTITY_BREEZE_SHOOT, .5f, 1.4f); for (Player p : la) { Vector q = p.getLocation().toVector().subtract(b.o.toVector()).setY(0); if (q.length() < 2.3) blesser(p, pl.getConfig().getDouble("brume.degats", .15), q.lengthSquared() < .01 ? null : q.normalize().multiply(.6).setY(.3)); } b.recul = 20; b.v = v.clone().multiply(-.08); } }
            else if (d < 1.7) { b.souffle = 18; taille(b, 1.5f, 16); son(b.o, Sound.ENTITY_PUFFER_FISH_BLOW_UP, .6f, 1.3f); dans(19, () -> { if (vagues.containsValue(b)) taille(b, 1, 6); }); }
            else if (c != null) { b.o.add(v.multiply(Math.min(vit, d))); for (Brume a : vagues.values()) if (a != b) { Vector e = b.o.toVector().subtract(a.o.toVector()).setY(0); double g = e.length(); if (g < 1.4 && g > .01) b.o.add(e.multiply(.06 / g)); } }
            double cx = b.o.getX() - dx - .5, cz = b.o.getZ() + 111, dc = Math.hypot(cx, cz); if (dc > 13) { b.o.setX(dx + .5 + cx * 13 / dc); b.o.setZ(-111 + cz * 13 / dc); }
            Location q = b.o.clone(); q.setY(100 + Math.sin(n * .12 + b.phase) * .18); if (c != null) { q.setYaw((float) Math.toDegrees(Math.atan2(-(c.getX() - q.getX()), c.getZ() - q.getZ()))); } for (Entity e : b.corps) e.teleport(q); b.zone.teleport(q.clone().subtract(0, .6, 0));
        }
    }
    private void taille(Brume b, float k, int t) { for (Entity e : b.corps) { Display d = (Display) e; var f = d.getTransformation(); float s = e instanceof BlockDisplay ? .9f * k : k; f.getScale().set(s); if (e instanceof BlockDisplay) f.getTranslation().set(-s / 2); d.setInterpolationDelay(0); d.setInterpolationDuration(t); d.setTransformation(f); } }
    private void naitre(Location o) {
        Brume b = new Brume(); b.o = o; b.corps = new Entity[]{scene.modele(o, "brume", 1, Scene.Vue.PACK), scene.bloc(o, Material.WHITE_WOOL.createBlockData(), .9f, .9f, .9f, Scene.Vue.SANS)}; for (Entity e : b.corps) ((Display) e).setTeleportDuration(2);
        b.zone = scene.zone(o.clone().subtract(0, .6, 0), 1.3f, 1.3f, p -> taper(p, b)); vagues.put(b.zone.getUniqueId(), b); w.spawnParticle(Particle.CLOUD, o, 10, .4, .4, .4, .02);
    }
    private void taper(Player p, Brume b) {
        if (b.touche > n || !suivis.containsKey(p.getUniqueId())) return; b.touche = n + 7; geste(p); b.vie--; b.souffle = 0; b.recul = 10; Vector v = b.o.toVector().subtract(p.getLocation().toVector()).setY(0); b.v = v.lengthSquared() < .01 ? new Vector() : v.normalize().multiply(.3); taille(b, .7f, 2); dans(4, () -> { if (vagues.containsValue(b)) taille(b, 1, 6); });
        son(b.o, Sound.BLOCK_WOOL_HIT, 1, 1.4f); w.spawnParticle(Particle.CHERRY_LEAVES, b.o, 6, .4, .4, .4, 0); if (b.vie > 0) return;
        disparaitre(b); vagues.remove(b.zone.getUniqueId()); w.spawnParticle(Particle.CHERRY_LEAVES, b.o, 30, .6, .5, .6, 0); son(b.o, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.6f); if (vagues.isEmpty()) { pause = n + 60; for (Player j : presents()) soigner(j); if (vague == 3) dire("Voilà. Elles font la sieste."); }
    }
    private void disparaitre(Brume b) { for (Entity e : b.corps) scene.oter(e); scene.oter(b.zone); }
    List<Interaction> brumes() { return vagues.values().stream().map(b -> b.zone).toList(); }

    // ---------- 5. les souvenirs ----------
    private void souvenirs(List<Player> l) { if (n % 4 == 0 && debut <= PUITS) for (Player p : l) if (!suivis.get(p.getUniqueId()).arrive) monter(p); if (n % 20 == 0) for (int i = 0; i < 6; i++) { double[] c = r.souvenirs[i]; w.spawnParticle(Particle.END_ROD, L(c[0] + .5, c[1] + 1.2, c[2] + .5), 1, .2, .2, .2, .005); } }
    private void choisir(Player p, int k) {
        Suivi s = suivis.get(p.getUniqueId()); if (s == null || salle < SOUVENIRS) return; if (s.souvenir >= 0) { p.sendActionBar(mm("<#ffe9dc>Tu as déjà choisi : %s.", NuagineAventure.SOUVENIRS[s.souvenir])); return; }
        if (pl.fiche(p).souvenirs.contains(k) && pl.fiche(p).souvenirs.size() < 6) { p.sendActionBar(mm("<#ffe9dc>Tu as déjà ce souvenir. Prends-en un autre.")); return; }
        s.souvenir = k; s.gestes |= 1 << SOUVENIRS; bouge = n; p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1); ok(p, "Souvenir choisi : <#ffd9a8>%s</#ffd9a8>. Il sera à toi à la fin.", NuagineAventure.SOUVENIRS[k]); if (salle == SOUVENIRS) reussir(SOUVENIRS); else payer(p, SOUVENIRS);
    }

    // ---------- 6. le Veilleur ----------
    private record Onde(Location c, int t0, Set<UUID> touches) {}
    private final Entity[][] mains = new Entity[2][]; private final Location[] repos = new Location[2]; private Entity[] tete; private final Entity[][] petites = new Entity[3][], voiles = new Entity[3][]; private final int[] mousse = new int[3], allume = new int[3]; private final List<Onde> ondes = new ArrayList<>();
    private double jauge; private boolean moussu; private int coup, sonne;
    private Location piece(String k) { double[] q = r.pieces.get(k); return L(q[0], q[1], q[2]); }
    private void gardien() {
        scene.modele(piece("corps"), "veilleur/corps", r.taille, Scene.Vue.PACK); tete = new Entity[]{scene.modele(piece("tete"), "veilleur/tete", r.taille, Scene.Vue.PACK), scene.bloc(piece("tete"), Material.CALCITE.createBlockData(), 4.2f, 3.6f, 3.6f, Scene.Vue.SANS)};
        Location c = piece("corps"); scene.bloc(c, Material.STONE.createBlockData(), 5.4f, 7.6f, 4, Scene.Vue.SANS); scene.bloc(c.clone().add(0, 2.4, 0), Material.MOSS_BLOCK.createBlockData(), 10.5f, 2.6f, 3, Scene.Vue.SANS); scene.bloc(c.clone().add(0, .6, 2.2), Material.GOLD_BLOCK.createBlockData(), 1, 1.4f, 1, Scene.Vue.SANS);
        for (int i = 0; i < 2; i++) { String k = i == 0 ? "main_g" : "main_d"; repos[i] = piece(k); mains[i] = new Entity[]{scene.modele(repos[i], "veilleur/" + k, r.taille, Scene.Vue.PACK), scene.bloc(repos[i], Material.ANDESITE.createBlockData(), 2.7f, 2.2f, 2.8f, Scene.Vue.SANS)}; }
        for (int i = 0; i < 3; i++) { int[] q = r.cloches[i]; int k = i; petites[i] = cloche(q[0] + .5, q[2] + .5); scene.zone(L(q[0] + .5, q[1], q[2] + .5), 2.2f, 4, p -> frapper(p, k)); }
    }
    private void deplacer(int m, Location l, int t) { for (Entity e : mains[m]) { ((Display) e).setTeleportDuration(t); e.teleport(l); } }
    private void veilleur(List<Player> l) {
        if (n % 4 == 0 && debut <= PUITS) for (Player p : l) if (!suivis.get(p.getUniqueId()).arrive) monter(p);
        var la = l.stream().filter(p -> p.getLocation().getZ() < -166).toList(); ondes(la); if (n % 5 == 0) but.progress((float) Math.clamp(jauge, 0, 1)); if (la.isEmpty()) { coup = Math.max(coup, n + 80); return; }
        if (n >= coup) { coup = n + (int) (110 - 35 * jauge); tomberMain(la.get(h.nextInt(la.size())).getLocation()); }
        int on = 0; for (int i = 0; i < 3; i++) if (allume[i] > 0) { if (allume[i] <= n) { eteindre(i); sonne = n + 30; } else { on++; if (n % 6 == 0) { int[] q = r.cloches[i]; w.spawnParticle(Particle.DUST, L(q[0] + .5, q[1] + 2, q[2] + .5), 8, .6, 1.4, .6, OR); } } }
        boolean couverte = Arrays.stream(mousse).anyMatch(x -> x > 0); if (couverte || n < sonne || on >= Math.min(3, l.size())) return;
        int k = h.nextInt(3); for (int i = 0; i < 3 && allume[k] > 0; i++) k = (k + 1) % 3; if (allume[k] > 0) return; allume[k] = n + 20 * pl.getConfig().getInt("veilleur.cloche-secondes", 12); briller(petites[k], true); sol(r.cloches[k], true); int[] q = r.cloches[k]; son(L(q[0], q[1] + 2, q[2]), Sound.BLOCK_BELL_RESONATE, 1.5f, 1.6f); if (l.size() == 1) sonne = n + 60;
    }
    private void eteindre(int i) { allume[i] = 0; briller(petites[i], false); sol(r.cloches[i], false); }
    /** Une ombre prévient 1,5 seconde, la main tombe, puis une vague part en rond. */
    private void tomberMain(Location but) {
        Location c = but.clone(); c.setY(99.05); double x = c.getX() - dx - .5, z = c.getZ() + 178, d = Math.hypot(x, z); if (d > 12) { c.setX(dx + .5 + x * 12 / d); c.setZ(-178 + z * 12 / d); } int m = x >= 0 ? 0 : 1; c.setYaw(0); c.setPitch(0);
        deplacer(m, c.clone().add(0, 7, 0), 14); son(c, Sound.ENTITY_IRON_GOLEM_STEP, 1.2f, .5f);
        for (int t = 0; t < 30; t += 3) { double k = 2.3 * (t + 6) / 33; dans(t, () -> { for (int a = 0; a < 20; a++) { double g = a * Math.PI / 10; w.spawnParticle(Particle.DUST, c.clone().add(Math.cos(g) * 2.3, .1, Math.sin(g) * 2.3), 1, 0, 0, 0, OMBRE); if (a % 2 == 0) w.spawnParticle(Particle.DUST, c.clone().add(Math.cos(g) * k, .1, Math.sin(g) * k), 1, 0, 0, 0, OMBRE); } }); }
        dans(27, () -> { if (salle == VEILLEUR) deplacer(m, c.clone().add(0, 1.15, 0), 3); });
        dans(30, () -> { if (salle != VEILLEUR) return; son(c, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.5f, .5f); w.spawnParticle(Particle.BLOCK, c, 40, 1.4, .2, 1.4, Material.MOSS_BLOCK.createBlockData());
            for (Player p : presents()) { Vector v = p.getLocation().toVector().subtract(c.toVector()); double e = Math.hypot(v.getX(), v.getZ()); if (e < 2.4 && v.getY() < 3 && v.getY() > -2) blesser(p, pl.getConfig().getDouble("veilleur.main", .3), e < .1 ? new Vector(0, .5, 0) : v.setY(0).normalize().multiply(.7).setY(.4)); }
            ondes.add(new Onde(c, n, new HashSet<>())); });
        dans(50, () -> deplacer(m, repos[m], 20));
    }
    private void ondes(List<Player> la) {
        for (Onde o : List.copyOf(ondes)) {
            double k = 2.4 + (n - o.t0) * .36; if (k > 14) { ondes.remove(o); continue; }
            if (n % 2 == 0) { int c = (int) (k * 5); for (int a = 0; a < c; a++) { double g = a * 2 * Math.PI / c; w.spawnParticle(Particle.DUST, o.c.clone().add(Math.cos(g) * k, .15, Math.sin(g) * k), 1, 0, 0, 0, ROSE); } }
            for (Player p : la) { Vector v = p.getLocation().toVector().subtract(o.c.toVector()); double d = Math.hypot(v.getX(), v.getZ()); if (Math.abs(d - k) < .45 && v.getY() < .35 && v.getY() > -1.5 && o.touches.add(p.getUniqueId())) blesser(p, pl.getConfig().getDouble("veilleur.vague", .2), v.setY(0).normalize().multiply(.4).setY(.25)); }
        }
    }
    private void frapper(Player p, int i) {
        if (salle != VEILLEUR || !suivis.containsKey(p.getUniqueId())) return; int[] q = r.cloches[i]; Location o = L(q[0] + .5, q[1] + 2, q[2] + .5);
        if (mousse[i] > 0) { geste(p); son(o, Sound.BLOCK_MOSS_BREAK, 1, 1); w.spawnParticle(Particle.BLOCK, o, 25, .5, .8, .5, Material.MOSS_BLOCK.createBlockData()); if (--mousse[i] == 0) { for (Entity e : voiles[i]) scene.oter(e); son(o, Sound.BLOCK_BELL_USE, 1, 1.8f); if (Arrays.stream(mousse).allMatch(x -> x == 0)) { sonne = n + 30; dire("Propre. Continue, il ronfle moins."); } } return; }
        if (allume[i] == 0) { p.sendActionBar(mm("<#ffe9dc>Elle dort encore. Attends qu'elle s'allume.")); son(o, Sound.BLOCK_BELL_USE, .3f, 2); return; }
        geste(p); eteindre(i); sonne = n + 50; son(o, Sound.BLOCK_BELL_USE, 2, 1.3f); w.spawnParticle(Particle.DUST, o, 40, .8, 1, .8, OR); int c = nombre(); jauge += 1 / (pl.getConfig().getInt("veilleur.coups-de-cloche", 6) * (c == 1 ? 1 : c == 2 ? 1.7 : 2.4)) + 1e-9;
        if (jauge >= 1) { eveil(); return; }
        if (jauge >= .5 && !moussu) { moussu = true; for (int k = 0; k < 3; k++) { if (allume[k] > 0) eteindre(k); mousse[k] = 4; int[] v = r.cloches[k]; voiles[k] = new Entity[]{scene.bloc(L(v[0] + .5, v[1] + 2.3, v[2] + .5), Material.MOSS_BLOCK.createBlockData(), 1.7f, 1.9f, 1.7f, Scene.Vue.TOUS), scene.bloc(L(v[0] + .7, v[1] + 3, v[2] + .3), Material.FLOWERING_AZALEA_LEAVES.createBlockData(), 1.4f, 1.2f, 1.5f, Scene.Vue.TOUS)}; } dire("La mousse ! Frappe-la, sur les trois cloches."); }
    }

    // ---------- 7. l'éveil ----------
    private void eveil() {
        ondes.clear(); for (int i = 0; i < 3; i++) if (allume[i] > 0) eteindre(i); scene.oter(tete[0]); scene.modele(piece("tete"), "veilleur/eveil", r.taille, Scene.Vue.PACK); deplacer(0, repos[0], 20); deplacer(1, repos[1], 20); reussir(VEILLEUR); but.name(mm("<#ffe9dc>" + BUTS[EVEIL])); but.progress(1); kitsu.aller(L(2.5, 99, -170.5, 180));
        Location c = L(.5, 110, -178); for (int k = 0; k < 3; k++) dans(30 + k * 45, () -> { son(c, Sound.BLOCK_BELL_USE, 4, .5f); son(c, Sound.BLOCK_BELL_RESONATE, 4, .6f); w.spawnParticle(Particle.CHERRY_LEAVES, c, 120, 9, 4, 9, 0); });
        dans(20, () -> dire("Il ouvre les yeux. Bonjour, toi.")); dans(110, () -> titre("Le premier souvenir", "Il y avait de la musique, et tout le monde dansait."));
        dans(200, () -> titre("", "Puis quelqu'un a dit : « Chut. »")); dans(280, () -> dire("...Je connais cette voix. Je crois."));
        dans(320, () -> { for (Player p : presents()) { Suivi s = suivis.get(p.getUniqueId()); if (!s.recu) { s.recu = true; pl.recompenser(p, this, s); } } info("Tu peux rester un peu. /aventure quitter pour rentrer."); }); dans(320 + 1800, this::fermer);
    }
    private void titre(String a, String b) { for (Player p : presents()) p.showTitle(Title.title(mm("<#ffc6da>" + a), mm("<#ffe9dc>" + b), Title.Times.times(Duration.ofMillis(600), Duration.ofMillis(3200), Duration.ofMillis(800)))); }
    /** Il faut avoir réveillé le Veilleur et participé à la plupart des salles de cette partie. */
    boolean merite(Suivi s) { int j = VEILLEUR - Math.max(1, debut) + 1, f = 0; for (int k = Math.max(1, debut); k <= VEILLEUR; k++) if (fait(s, k)) f++; return fait(s, VEILLEUR) && f * 5 >= j * 3; }
    String etat() { return "salle=" + CLES[Math.min(salle, VEILLEUR)] + (salle == EVEIL ? "+eveil" : "") + " jauge=" + Math.round(jauge * 100) + " vague=" + vague + " brumes=" + vagues.size() + " ordre=" + (ordre() == null ? "-" : Arrays.toString(ordre()).replace(" ", "")) + " place=" + place + " allumees=" + Arrays.toString(Arrays.stream(allume).map(x -> x > 0 ? 1 : 0).toArray()).replace(" ", "") + " mousse=" + Arrays.toString(mousse).replace(" ", ""); }
}
