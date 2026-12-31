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

/** Un groupe dans une copie d'un chapitre, du départ à la dernière scène : ce qui est commun à tous les donjons. Le jeu de chaque salle est dans sa classe (voir Salle). Rien n'est gardé dans le monde. */
final class Partie {
    private static final int ABSENCE = 6000;                         // 5 minutes
    static final Particle.DustOptions ROSE = new Particle.DustOptions(Color.fromRGB(0xff9fc0), 1.3f), OMBRE = new Particle.DustOptions(Color.fromRGB(0x5a2f4b), 1.6f), OR = new Particle.DustOptions(Color.fromRGB(0xffcf57), 1.2f);

    /** Ce qu'un joueur a fait pendant cette partie. */
    static final class Suivi { final Set<String> gestes = new HashSet<>(); int lanterne = -1, chutes, tranquille, parti = -1; double vie; boolean paye, recu; Chapitre.Souvenir souvenir; Location vu; }
    private record Apres(int quand, Runnable quoi) {}

    final NuagineAventure pl; final Chapitre c; final int copie, debut; private final int dx, dz; final World w; final Scene scene; private final Chapitre.Reperes r; final Random h = ThreadLocalRandom.current();
    final Map<UUID, Suivi> suivis = new LinkedHashMap<>(); final Set<UUID> aides = new HashSet<>(); private final List<Apres> apres = new ArrayList<>(); final Location[] retours; final boolean[] allumees; private final Set<double[]> prises = new HashSet<>();
    private final BossBar but = BossBar.bossBar(mm(""), 0, BossBar.Color.PINK, BossBar.Overlay.PROGRESS); Kitsu kitsu;
    private final List<Salle> salles = new ArrayList<>(); private int numero, bouge; Salle salle; int n; boolean fermee, coffre;      // salle : null pendant la dernière scène ; coffre : ouvert

    Partie(NuagineAventure pl, Chapitre c, int copie, Collection<Player> joueurs, int debut) {
        this.pl = pl; this.c = c; this.copie = copie; this.debut = debut; dx = copie * Monde.ECART; dz = c.zone * Monde.ZONE; w = pl.monde.w; scene = new Scene(pl); r = c.r;
        for (Player p : joueurs) { Suivi s = new Suivi(); String k = pl.fiche(p).choix.get(c.id); s.souvenir = c.souvenirs.stream().filter(x -> x.id().equals(k)).findFirst().orElse(null); suivis.put(p.getUniqueId(), s); } allumees = new boolean[r.lanternes.length]; retours = new Location[r.lanternes.length];
        for (var d : c.etapes) { Salle x = Salle.creer(this, d); x.numero = salles.size(); salles.add(x); } numero = debut; salle = salles.get(debut);
    }
    int numero() { return numero; }
    private Chapitre.Salle ici() { return c.etapes.get(Math.min(numero, salles.size() - 1)); }

    // ---------- ouverture ----------
    void commencer() {
        if (fermee) { Partie q = pl.parties[copie]; if (q == null || q.c != c) pl.monde.liberer(c, copie); return; }      // tous partis pendant le chargement
        for (Entity e : w.getEntities()) { Location o = e.getLocation(); if (!(e instanceof Player) && Math.floorDiv(o.getBlockX() + Monde.ECART / 2, Monde.ECART) == copie && Math.floorDiv(o.getBlockZ() + Monde.ZONE / 2, Monde.ZONE) == c.zone) e.remove(); }
        for (String k : r.portes.keySet()) porte(k, true); for (int[] p : r.lanternes) w.getBlockAt(dx + p[0], p[1] + 2, dz + p[2]).setType(Material.GRAY_STAINED_GLASS, false);
        if (r.secret != null) for (int[] p : r.secret.feuilles) B(p).setBlockData(Bukkit.createBlockData("minecraft:azalea_leaves[persistent=true]"), false); salles.forEach(Salle::remettre);
        for (int i = 0; i < retours.length; i++) retours[i] = appui(r.lanternes[i]); for (int i = 0; i <= ici().lanterne; i++) allumer(i); for (int k = 0; k < debut; k++) porte(c.etapes.get(k).id, false);
        salles.forEach(Salle::poser); for (double[] q : r.sonnettes) if (!prises.contains(q)) cloche(q);
        kitsu = new Kitsu(scene, ici().departKitsu == null ? poste(ici()) : place(ici().departKitsu), this::conseil);
        for (UUID u : suivis.keySet()) { Player p = Bukkit.getPlayer(u); if (p != null) entrer(p); }
        ouvrirSalle();
    }
    /** Entrée ou retour dans le groupe. */
    void entrer(Player p) {
        Suivi s = suivis.get(p.getUniqueId()); if (s.lanterne < ici().lanterne) { s.lanterne = ici().lanterne; aides.add(p.getUniqueId()); } s.vie = p.getHealth(); s.vu = null; s.parti = -1; p.closeInventory(); p.leaveVehicle();
        p.teleportAsync(retour(s)).thenAccept(ok -> pl.proteger(this, () -> {
            if (suivis.get(p.getUniqueId()) != s || s.parti >= 0) return; if (!ok || fermee || !p.isOnline()) { s.parti = n; return; }      // parti entre-temps : la ronde le ramène
            p.setWorldBorder(null); p.setFallDistance(0); scene.voir(p); p.showBossBar(but); soigner(p); rattraper(p, s);
        }));
    }
    /** Ce qui a été gagné par le groupe pendant une absence, si ce joueur y avait participé. */
    private void rattraper(Player p, Suivi s) {
        for (int k = debut; k < numero; k++) payer(p, salles.get(k)); if (salle != null && numero > debut) avancer(p, c.etapes.get(numero - 1)); donner(p);
    }
    /** Après une coupure, il repartira de la salle en cours. Rien à changer pendant la dernière scène : la récompense efface cette marque. */
    private void avancer(Player p, Chapitre.Salle finie) { if (salle != null && (finie.points == 0 || fait(suivis.get(p.getUniqueId()), finie))) pl.reprise(p, c, salle.d.id); }
    private void donner(Player p) { Suivi s = suivis.get(p.getUniqueId()); if (!coffre || s.recu) return; s.recu = true; pl.recompenser(p, this, s); }
    /** Le joueur n'est plus dans le donjon : commande, admin ou déconnexion. Sa place est gardée 5 minutes. */
    void absent(Player p) { sortir(p, true); }
    /** Départ choisi : la place n'est pas gardée. */
    void quitter(Player p) { sortir(p, false); suivis.remove(p.getUniqueId()); }
    private void sortir(Player p, boolean garder) {
        Suivi s = suivis.get(p.getUniqueId()); if (s == null || s.parti >= 0) return; s.parti = n; if (garder) bouge = n; salles.forEach(x -> x.oublier(p)); scene.oublier(p); p.hideBossBar(but); if (!p.isDead() && s.vie > 0) p.setHealth(Math.clamp(s.vie, 1, max(p)));
        if (garder && !fermee && p.isOnline()) ok(p, (salle == null ? "Reviens vite, le donjon se referme bientôt." : "Ta place est gardée 5 minutes.") + " <click:run_command:'/aventure reprendre'><#8fdc7a><b>[Reprendre]</b></#8fdc7a></click>");
    }
    void fermer() {
        if (fermee) return; fermee = true; var l = presents(); scene.vider(); for (Player p : l) { sortir(p, false); pl.auSpawn(p); }
        pl.finie(this);
    }
    List<Player> presents() { var l = new ArrayList<Player>(); suivis.forEach((u, s) -> { Player p = Bukkit.getPlayer(u); if (p != null && s.parti < 0 && p.getWorld() == w) l.add(p); }); return l; }

    // ---------- outils des salles : x, y, z sont toujours ceux de la première copie ----------
    Location L(double x, double y, double z) { return new Location(w, dx + x, y, dz + z); }
    /** Une place où se tenir, tourné vers le nord : le sens de la visite. */
    Location place(double[] q) { Location l = L(q); l.setYaw(180); return l; }
    Location L(double[] q) { return L(q[0], q[1], q[2]); }
    private Block B(int[] p) { return w.getBlockAt(dx + p[0], p[1], dz + p[2]); }
    double x(Player p) { return p.getLocation().getX() - dx; }
    double z(Player p) { return p.getLocation().getZ() - dz; }
    static boolean dans(double[] b, double x, double y, double z) { return x >= b[0] && y >= b[1] && z >= b[2] && x <= b[3] && y <= b[4] && z <= b[5]; }
    static String liste(int[] l) { return Arrays.toString(l).replace(" ", ""); }
    void dans(int t, Runnable q) { apres.add(new Apres(n + t, q)); }
    private static double max(Player p) { return p.getAttribute(Attribute.MAX_HEALTH).getValue(); }
    static void soigner(Player p) { if (!p.isDead()) p.setHealth(max(p)); p.setFireTicks(0); }
    int nombre() { return Math.max(1, presents().size()); }
    boolean ici(Player p) { Suivi s = suivis.get(p.getUniqueId()); return s != null && s.parti < 0 && p.isOnline() && p.getWorld() == w; }
    void avance(float v) { but.progress(Math.clamp(v, 0, 1)); }
    void son(Location l, Sound s, float v, float t) { w.playSound(l, s, SoundCategory.RECORDS, v, t); }
    void dire(String t, Object... a) { for (Player p : presents()) p.sendMessage(voix(t, a)); if (kitsu != null) kitsu.dire(mm("<#ffe9dc>" + t, a)); }
    private static net.kyori.adventure.text.Component voix(String t, Object... a) { return mm("<#ff9fc0><b>Kitsu</b></#ff9fc0> <#c9a0ae>›</#c9a0ae> <#ffe9dc>" + t, a); }
    void info(String t, Object... a) { var m = mm("<#ffe9dc>" + t, a); for (Player p : presents()) p.sendActionBar(m); }
    /** Ce joueur a participé à cette salle : il sera payé quand elle sera réussie. */
    void geste(Player p, Salle s) { suivis.get(p.getUniqueId()).gestes.add(s.d.id); bouge = n; }
    private boolean fait(Suivi s, Chapitre.Salle d) { return s.gestes.contains(d.id); }
    private Location retour(Suivi s) { return s.lanterne < 0 ? place(r.depart) : retours[s.lanterne].clone(); }
    void renvoyer(Player p) { salles.forEach(x -> x.oublier(p)); p.teleportAsync(retour(suivis.get(p.getUniqueId()))); }
    Location poste(Chapitre.Salle d) { return place(d.poste); }
    /** Une place sûre à côté d'une lanterne : sol plein, deux blocs libres. */
    private Location appui(int[] p) {
        Block bon = null; double note = 99;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            Block b = w.getBlockAt(dx + p[0] + x, p[1], dz + p[2] + z); if (x == 0 && z == 0 || !b.getRelative(0, -1, 0).isSolid() || !b.isPassable() || !b.getRelative(0, 1, 0).isPassable() || b.isLiquid()) continue;
            double v = Math.abs(p[0] + x) + Math.abs(z) * .1; for (int[] c : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (!b.getRelative(c[0], 1, c[1]).isPassable()) v += 3;      // vers le milieu du chemin, jamais contre un mur
            if (v < note) { note = v; bon = b; }
        }
        if (bon != null) return bon.getLocation().add(.5, 0, .5).setDirection(new Vector(0, 0, -1));
        return L(p[0] + .5, p[1], p[2] + 1.5).setRotation(180, 0);
    }

    // ---------- décor qui change ----------
    void sol(int[] p, boolean on) { w.getBlockAt(dx + p[0], p[1] - 1, dz + p[2]).setType(on ? Material.PEARLESCENT_FROGLIGHT : Material.POLISHED_ANDESITE, false); }
    /** Dalle à tenir : allumée ou de mousse. */
    void dalle(int[] p, boolean on) { w.getBlockAt(dx + p[0], p[1] - 1, dz + p[2]).setType(on ? Material.MAGENTA_GLAZED_TERRACOTTA : Material.MOSS_BLOCK, false); }
    private void porte(String k, boolean fermee) { for (int[] p : r.portes.getOrDefault(k, new int[0][])) { Block b = B(p); if (!fermee && b.getType() != Material.AIR) w.spawnParticle(Particle.CHERRY_LEAVES, b.getLocation().add(.5, .5, .5), 2, .3, .3, .3, 0); b.setType(fermee ? Material.MAGENTA_STAINED_GLASS : Material.AIR, false); } }
    private void allumer(int i) { if (allumees[i]) return; allumees[i] = true; int[] p = r.lanternes[i]; w.getBlockAt(dx + p[0], p[1] + 2, dz + p[2]).setType(Material.PEARLESCENT_FROGLIGHT, false); w.spawnParticle(Particle.DUST, L(p[0] + .5, p[1] + 2.5, p[2] + .5), 20, .5, .5, .5, OR); }
    /** La sonnette suspendue la plus proche de ce point au sol : une salle la prend pour elle. */
    Entity[] cloche(double x, double z) { double[] q = Arrays.stream(r.sonnettes).min(Comparator.comparingDouble(v -> Math.hypot(v[0] - x, v[2] - z))).orElseThrow(); prises.add(q); return cloche(q); }
    private Entity[] cloche(double[] q) { float k = (float) q[3]; return new Entity[]{scene.modele(L(q), "cloche", k, Scene.Vue.PACK), scene.bloc(L(q[0], q[1] - .5 * k, q[2]), Material.GOLD_BLOCK.createBlockData(), .7f * k, .9f * k, .7f * k, Scene.Vue.SANS)}; }
    void briller(Entity[] l, boolean on) { for (Entity e : l) { e.setGlowing(on); ((Display) e).setGlowColorOverride(Color.fromRGB(0xffcf57)); ((Display) e).setBrightness(on ? new Display.Brightness(15, 15) : Scene.DOUX); } }

    // ---------- à chaque tour ----------
    void tick() {
        if (fermee || kitsu == null) return; n++;
        for (var a : List.copyOf(apres)) if (a.quand <= n && apres.remove(a)) { a.quoi.run(); if (fermee) return; }
        kitsu.tick(); var l = presents();
        for (Player p : l) { if (p.getLocation().getY() < r.chute) tomber(p); if (n % 10 == 0) suivre(p, suivis.get(p.getUniqueId())); }
        for (int i = 0; i <= numero && i < salles.size(); i++) salles.get(i).toujours(l); if (salle != null) salle.tick(l);
        if (n % 20 != 0) return;
        suivis.values().removeIf(s -> s.parti >= 0 && n - s.parti > ABSENCE);
        if (suivis.isEmpty()) { fermer(); return; }
        if (n - bouge == ABSENCE - 600) info("Toujours là ? Le donjon se referme dans 30 secondes."); if (n - bouge > ABSENCE) fermer();
    }
    private void suivre(Player p, Suivi s) {
        Location o = p.getLocation(); if (s.vu == null || s.vu.getWorld() != w || s.vu.distanceSquared(o) > 4) { s.vu = o; bouge = n; }
        for (int i = s.lanterne + 1; i < allumees.length; i++) if (allumees[i] && retours[i].distanceSquared(o) < 12) { s.lanterne = i; soigner(p); p.sendActionBar(mm(OUI + "Point de retour enregistré")); p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.4f); }
        if (r.secret != null && dans(r.secret.piece, x(p), o.getY(), z(p))) pl.secret(p, c);
    }
    /** Chute : jamais de mort, retour à la dernière lanterne. Un retardataire tombé deux fois est amené au groupe. */
    private void tomber(Player p) {
        Suivi s = suivis.get(p.getUniqueId()); if (s.tranquille > n) return; s.tranquille = n + 20; p.setFallDistance(0); s.chutes++;
        boolean aide = s.lanterne < ici().lanterne && s.chutes >= 2; if (aide) { s.lanterne = ici().lanterne; aides.add(p.getUniqueId()); }
        renvoyer(p); soigner(p); p.playSound(p, Sound.ENTITY_FOX_AMBIENT, 1, 1); if (aide) p.sendMessage(voix("Accroche-toi à ma queue. Hop."));
        else p.sendActionBar(mm("<#ffe9dc>" + List.of("Tu es tombé ? Moi aussi. Exprès.", "Le nuage t'a rendu.", "Encore une fois, doucement.").get(h.nextInt(3))));
    }
    /** Coup reçu, en part de la vie totale. À zéro on s'endort et on se réveille à la lanterne. */
    void blesser(Player p, double part, Vector pousse) {
        Suivi s = suivis.get(p.getUniqueId()); if (s.tranquille > n || p.isDead()) return; s.tranquille = n + 20; double v = p.getHealth() - part * max(p); p.sendHurtAnimation(0); p.playSound(p, Sound.ENTITY_PLAYER_HURT, .6f, 1.2f); if (pousse != null) p.setVelocity(pousse);
        if (v > .5) { p.setHealth(v); return; }
        soigner(p); s.tranquille = n + 60; renvoyer(p); p.showTitle(Title.title(mm(""), mm("<#ffc6da>Tu t'es endormi un instant..."), Title.Times.times(Duration.ofMillis(200), Duration.ofSeconds(2), Duration.ofMillis(500)))); if (salle != null) salle.endormi(p);
    }

    // ---------- passer d'une salle à l'autre ----------
    private void ouvrirSalle() {
        Salle s = salle; but.name(mm("<#ffe9dc>" + s.d.but)); avance(s.d.type.startsWith("gardien/") ? 0 : 1); dans(30, () -> { if (salle == s) dire(s.d.accueil); }); if (s.d.departKitsu == null) kitsu.aller(poste(s.d)); s.ouvrir();
    }
    /** La salle est réussie : la porte s'ouvre et chaque participant est payé. */
    void reussir(Salle s) {
        if (salle != s) return; var l = presents(); son(l.isEmpty() ? poste(s.d) : l.getFirst().getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, .7f, 1.3f); kitsu.joie(); porte(s.d.id, false); if (s.d.bravo != null) dire(s.d.bravo);
        numero++; salle = numero < salles.size() ? salles.get(numero) : null;
        for (Player p : l) { soigner(p); payer(p, s); avancer(p, s.d); }
        if (salle != null) ouvrirSalle(); else finir();
    }
    void payer(Player p, Salle s) { Suivi v = suivis.get(p.getUniqueId()); if (s.d.points > 0 && fait(v, s.d) && pl.payer(p, c, s.d)) v.paye = true; }
    private void finir() {
        var f = c.fin; but.name(mm("<#ffe9dc>" + f.but())); avance(1); kitsu.aller(place(f.poste())); Location o = L(f.cloche());
        for (var m : f.scene()) dans(m.t(), () -> {
            if (m.sonner()) { son(o, Sound.BLOCK_BELL_USE, 4, .5f); son(o, Sound.BLOCK_BELL_RESONATE, 4, .6f); w.spawnParticle(Particle.CHERRY_LEAVES, o, 120, 9, 4, 9, 0); } if (m.dire() != null) dire(m.dire());
            if (m.texte() != null) for (Player p : presents()) p.showTitle(Title.title(mm("<#ffc6da>" + Objects.requireNonNullElse(m.titre(), "")), mm("<#ffe9dc>" + m.texte()), Title.Times.times(Duration.ofMillis(600), Duration.ofMillis(3200), Duration.ofMillis(800))));
        });
        dans(f.coffre(), () -> { coffre = true; presents().forEach(this::donner); info("Tu peux rester un peu. /aventure quitter pour rentrer."); }); dans(f.coffre() + 1800, this::fermer);
    }
    /** Il faut avoir participé à la dernière salle et à la plupart des autres de cette partie. */
    boolean merite(Suivi s) { var l = c.etapes.subList(debut, c.etapes.size()).stream().filter(d -> d.points > 0).toList(); return fait(s, l.getLast()) && l.stream().filter(d -> fait(s, d)).count() * 5 >= l.size() * 3; }
    /** Admin, pour un essai : saute à cette salle. */
    void sauter(int k) {
        if (salle == null || k <= numero || k >= salles.size()) return; salle.nettoyer(); apres.clear(); for (; numero < k; numero++) { var d = c.etapes.get(numero); suivis.values().forEach(s -> s.gestes.add(d.id)); porte(d.id, false); }
        salle = salles.get(k); for (int i = 0; i <= salle.d.lanterne; i++) allumer(i); suivis.forEach((u, s) -> { s.lanterne = salle.d.lanterne; aides.add(u); }); presents().forEach(this::renvoyer); ouvrirSalle();
    }

    void toucheBloc(Player p, Block b) {
        if (!suivis.containsKey(p.getUniqueId())) return; int x = b.getX() - dx, y = b.getY(), z = b.getZ() - dz;
        for (int i = 0; i < r.lanternes.length; i++) { int[] q = r.lanternes[i]; if (q[0] != x || q[2] != z || y < q[1] || y > q[1] + 3 || allumees[i] || tropTot(i)) continue;
            allumer(i); son(b.getLocation(), Sound.ITEM_FLINTANDSTEEL_USE, 1, 1.2f); bouge = n; if (salle != null) salle.lanterne(i); }
        if (r.secret != null && b.getType() == Material.AZALEA_LEAVES && Arrays.stream(r.secret.feuilles).anyMatch(q -> q[0] == x && q[1] == y && q[2] == z)) { for (int[] v : r.secret.feuilles) { w.spawnParticle(Particle.BLOCK, B(v).getLocation().add(.5, .5, .5), 20, .3, .3, .3, B(v).getBlockData()); B(v).setType(Material.AIR, false); } son(b.getLocation(), Sound.BLOCK_AZALEA_LEAVES_BREAK, 1, 1); dire(c.secret.phrase()); }
    }
    /** La lanterne de départ d'une salle pas encore ouverte ne s'allume pas d'avance. */
    private boolean tropTot(int i) { if (salle instanceof SalleLanterne s && s.cible() == i) return false; for (int k = 0; k < salles.size(); k++) if (c.etapes.get(k).lanterne == i) return k > numero; return false; }
    private void conseil(Player p) {
        kitsu.regarder(p.getLocation()); String t = salle == null ? c.fin.conseil() : salle.d.conseil;
        p.sendMessage(voix(t)); kitsu.dire(mm("<#ffe9dc>" + t)); if (h.nextInt(4) == 0) kitsu.joie(); p.playSound(p, Sound.ENTITY_FOX_AMBIENT, .7f, 1.3f);
    }
    String etat() { return "salle=" + (salle == null ? "fin" : salle.d.id + salle.etat()); }
}
