package fr.nuagine.arbre;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Ce qu'on voit d'un arbre : ses pièces, l'esprit, sa zone de clic et sa bulle. Rien n'est enregistré dans le monde : un arrêt brutal ne laisse jamais de double. */
final class Vue {
    private static final float CUBE = 1.05f / 16;
    private static final Vector3f COU = new Vector3f(0, 7.6f, 0).mul(CUBE), GAUCHE = new Vector3f(4.4f, 3.7f, 0).mul(CUBE), DROITE = new Vector3f(-4.4f, 3.7f, 0).mul(CUBE), YEUX = new Vector3f();
    /** Distance entre le tronc et l'esprit, par âge. */
    private static final double[] ECART = {1.2, 1.5, 1.7, 2.1, 2.9, 3.7, 4.5};
    private static final int JOIE = 40;

    private final NuagineArbre pl; final int ile; final Arbre a; final Location pied; private Location coin;
    private final Map<String, ItemDisplay> pieces = new HashMap<>(), esprit = new HashMap<>(); private Map<String, Modeles.Piece> corps;
    private Interaction clic; private TextDisplay bulle; private int bulleFin;
    /** Joueur proche au dernier contrôle : sinon l'esprit attend sans rien coûter. */
    boolean regarde; private float cap; private int joie, prochainClin = 40; private float envol, envolVoulu;
    /** Tick de la dernière bulle, et dernier accueil de chacun. */
    int parole; final Map<UUID, Integer> accueils = new HashMap<>(); boolean fete;
    /** Âge et branches montrés en ce moment. */
    private int age; private int[] niveaux;

    Vue(NuagineArbre pl, int ile, Arbre a) { this.pl = pl; this.ile = ile; this.a = a; pied = pied(pl, a); cap = a.cote; parole = Bukkit.getCurrentTick() - NuagineArbre.hasard(1200); }
    static Location pied(NuagineArbre pl, Arbre a) { return new Location(pl.api.monde(), a.x + .5, a.y, a.z + .5); }

    // ---------- poser, retirer ----------
    boolean entiere() { return clic != null && clic.isValid() && !pieces.isEmpty() && pieces.values().stream().allMatch(Entity::isValid) && esprit.values().stream().allMatch(Entity::isValid); }
    /** Repose tout. depart : taille de départ, 1 = tout de suite à la bonne taille. */
    void poser(float depart) {
        retirer(); noter(); pl.modeles.arbre(age, a.niveaux).forEach((n, m) -> pieces.put(n, piece(pied, m, Modeles.taille(m, depart, 0), 4)));
        if (depart != 1) plusTard(2, () -> etendre(60));
        coin = place(age); corps = pl.modeles.esprit(allure(a.age)); corps.forEach((n, m) -> esprit.put(n, piece(coin, m, forme(n, m, 0), 1.2f)));
        esprit.values().forEach(d -> d.setTeleportDuration(8));
        clic = pied.getWorld().spawn(coin.clone().subtract(0, .1, 0), Interaction.class, i -> { i.setPersistent(false); i.setInteractionWidth(.9f); i.setInteractionHeight(1.25f); i.setResponsive(true); });
    }
    private void noter() { age = a.affiche(); niveaux = a.niveaux.clone(); }
    /** Vrai si l'arbre a changé pendant une fête : il reste à le montrer. */
    boolean depasse() { return age != a.affiche() || !Arrays.equals(niveaux, a.niveaux); }
    /** Taille montrée, comparée à celle qu'il doit avoir. */
    float depart() { return Math.min(1, (float) pl.modeles.hauteur(age) / pl.modeles.hauteur(a.affiche())); }
    void retirer() { pieces.values().forEach(Entity::remove); pieces.clear(); esprit.values().forEach(Entity::remove); esprit.clear(); if (clic != null) clic.remove(); clic = null; taire(); }
    private ItemDisplay piece(Location l, Modeles.Piece m, Transformation t, float portee) {
        return l.getWorld().spawn(l, ItemDisplay.class, d -> { d.setPersistent(false); d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE); d.setItemStack(pl.modeles.objet(m)); d.setBrightness(new Display.Brightness(7, 15)); d.setViewRange(portee); d.setTransformation(t); });
    }
    private void plusTard(int ticks, Runnable r) { Bukkit.getScheduler().runTaskLater(pl, () -> { if (pl.vue(ile) == this) r.run(); }, ticks); }
    private void etendre(int ticks) { pl.modeles.arbre(a.affiche(), a.niveaux).forEach((n, m) -> { var d = pieces.get(n); if (d != null) Modeles.glisser(d, Modeles.taille(m, 1, 0), ticks); }); }
    static int allure(int age) { return age < 4 ? 1 : age < 7 ? 2 : 3; }
    /** À côté du tronc, sans cacher l'arbre à celui qui l'a planté, un peu plus haut si des blocs gênent. */
    private Location place(int age) {
        double r = Math.toRadians(a.cote + 50), e = ECART[age - 1]; var l = pied.clone().add(-Math.sin(r) * e, .5, Math.cos(r) * e); l.setYaw(cap);
        for (int k = 0; k < 4; k++) { var x = l.clone().add(0, k, 0); if (x.getBlock().isPassable() && x.clone().add(0, 1, 0).getBlock().isPassable()) return x; } return l;
    }
    boolean est(Entity e) { return e.equals(clic); }

    // ---------- une branche pousse ----------
    void pousser() {
        int[] avant = niveaux; noter(); if (a.affiche() < 3) { joie(); return; } var m = pl.modeles.arbre(a.affiche(), a.niveaux); float pivot = pl.modeles.hauteur(a.affiche()) * .36f;
        for (Branche b : Branche.values()) {
            int n = a.niveaux[b.ordinal()], v = avant[b.ordinal()]; var d = pieces.get(b.modele); if (n == v || d == null) continue; var x = m.get(b.modele);
            d.setInterpolationDuration(0); d.setItemStack(pl.modeles.objet(x)); d.setTransformation(Modeles.taille(x, .8f, pivot)); plusTard(2, () -> Modeles.glisser(d, Modeles.taille(x, 1, pivot), 30));
            var l = pied.clone().add(x.centre()[0], x.centre()[1], x.centre()[2]); double q = x.echelle()[0] / 3; l.getWorld().spawnParticle(Particle.CHERRY_LEAVES, l, 40, q, q / 2, q, 0); l.getWorld().spawnParticle(Particle.END_ROD, l, 12, q, q / 2, q, .02);
        }
        pied.getWorld().playSound(pied, Sound.BLOCK_CHERRY_LEAVES_PLACE, 1.5f, .8f); joie(); dire("achat");
    }

    // ---------- le moment magique : huit secondes ----------
    /** Ticks avant l'annonce. */
    static final int APOGEE = 125;
    /** L'arbre est déjà enregistré à son nouvel âge : une coupure pendant la fête ne perd rien. */
    void grandir(int avant) {
        fete = true; envolVoulu = Math.min(5, pl.modeles.hauteur(avant) * .6f + 1); double r = Math.max(1.2, ECART[avant - 1] * .8); World w = pied.getWorld();
        for (int k = 0; k < 60; k += 2) { int t = k; plusTard(k, () -> { for (int j = 0; j < 3; j++) { double x = t * .22 + j * 2.094, h = t / 60. * (pl.modeles.hauteur(avant) + 1); w.spawnParticle(Particle.CHERRY_LEAVES, pied.clone().add(Math.cos(x) * r, h + .5, Math.sin(x) * r), 2, .1, .1, .1, 0); w.spawnParticle(Particle.DUST, pied.clone().add(Math.cos(x) * r, h, Math.sin(x) * r), 1, 0, 0, 0, 0, new Particle.DustOptions(Color.fromRGB(j == 0 ? 0xc79cff : 0xffb4cf), 1.4f)); } }); }
        for (int k = 0; k < 3; k++) { float ton = new float[]{.8f, 1f, 1.2f}[k]; plusTard(8 + k * 18, () -> w.playSound(pied, Sound.BLOCK_NOTE_BLOCK_BELL, 2, ton)); }
        plusTard(62, () -> {
            double h = pl.modeles.hauteur(avant) / 2.; float k = Math.min(1, (float) pl.modeles.hauteur(Math.min(avant, a.affiche())) / pl.modeles.hauteur(a.affiche()));
            for (int c : new int[]{0xff9fc0, 0xc79cff, 0xffe9a0}) w.spawnParticle(Particle.DUST, pied.clone().add(0, h, 0), 50, h * .5 + .5, h * .5 + .3, h * .5 + .5, 0, new Particle.DustOptions(Color.fromRGB(c), 2.2f)); w.spawnParticle(Particle.END_ROD, pied.clone().add(0, h, 0), 40, .4, h * .4, .4, .12);
            w.playSound(pied, Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 1.4f); int j = joie; poser(k); joie = j; envolVoulu = envol = Math.min(6, envol);
        });
        for (int k = 70; k < 160; k += 6) plusTard(k, () -> { double h = pl.modeles.hauteur(a.affiche()), q = pl.modeles.rayon(a.affiche()) * .6; w.spawnParticle(Particle.CHERRY_LEAVES, pied.clone().add(0, h, 0), 24, q, .5, q, 0); });
        plusTard(APOGEE, () -> { envolVoulu = 0; w.playSound(pied, Sound.UI_TOAST_CHALLENGE_COMPLETE, .8f, 1.3f); joie(); dire("grandit"); });
        plusTard(165, () -> fete = false);
    }

    // ---------- l'esprit ----------
    void joie() { joie = JOIE; }
    /** Tous les 2 ticks, seulement si quelqu'un est près. */
    void animer(int t) {
        if (bulle != null && Bukkit.getCurrentTick() >= bulleFin) taire(); if (esprit.isEmpty()) return;
        boolean vif = joie > 0 || envol != envolVoulu; if (!vif && t % 4 != 0) return;
        if (joie > 0) joie -= 2; if (envol != envolVoulu) envol = Math.abs(envolVoulu - envol) < .06f ? envolVoulu : envol + (envolVoulu - envol) * .12f;
        esprit.forEach((n, d) -> Modeles.glisser(d, forme(n, corps.get(n), t), vif ? 3 : 5)); if ((prochainClin -= vif ? 2 : 4) <= 0) prochainClin = 50 + NuagineArbre.hasard(80);
    }
    private Transformation forme(String n, Modeles.Piece m, int t) {
        float p = joie > 0 ? 1 - joie / (float) JOIE : 0, haut = .1f * (float) Math.sin(t * .07) + envol, tour = 0, aile = .15f + .2f * (float) Math.sin(t * .2), penche = .05f * (float) Math.sin(t * .07 + .8);
        if (joie > 0) { haut += .8f * Math.abs((float) Math.sin(p * Math.PI * 2)); tour = (float) (Math.PI * 2 * p * p * (3 - 2 * p)); aile = .3f + .5f * (float) Math.sin(t * .8); penche *= 3; }
        var q = new Quaternionf().rotateY(tour);
        return switch (n) {
            case "corolle" -> Modeles.pose(m, COU, new Quaternionf().rotateZ(penche), q, haut, 1);
            case "feuille_g" -> Modeles.pose(m, GAUCHE, new Quaternionf().rotateZ(aile), q, haut, 1);
            case "feuille_d" -> Modeles.pose(m, DROITE, new Quaternionf().rotateZ(-aile), q, haut, 1);
            default -> Modeles.pose(m, YEUX, new Quaternionf(), q, haut, n.equals("yeux") && prochainClin <= 4 ? .12f : 1);
        };
    }
    /** Se tourne vers ce joueur, ou vers l'avant si personne n'est là. */
    void regarder(Player p) {
        float v = a.cote; if (p != null) { var d = p.getLocation().subtract(coin); v = (float) Math.toDegrees(Math.atan2(-d.getX(), d.getZ())); }
        if (Math.abs(Math.IEEEremainder(v - cap, 360)) < 8) return; cap = v; esprit.values().forEach(d -> d.setRotation(cap, 0));
    }
    double distance(Location l) { return coin == null ? 1e9 : l.distanceSquared(coin); }

    // ---------- la bulle ----------
    void dire(String genre) { dire(genre, ""); }
    /** mot : remplace %s. */
    void dire(String genre, String mot) {
        var l = pl.phrases(genre); if (l.isEmpty() || coin == null) return; taire(); parole = Bukkit.getCurrentTick(); bulleFin = parole + 140; String s = l.get(ThreadLocalRandom.current().nextInt(l.size())).replace("%s", mot);
        bulle = pied.getWorld().spawn(coin.clone().add(0, 1.3 + envol, 0), TextDisplay.class, d -> {
            d.setPersistent(false); d.setVisibleByDefault(false); d.setBillboard(Display.Billboard.CENTER); d.setLineWidth(150); d.setBackgroundColor(Color.fromARGB(0xe62e1a20)); d.setBrightness(new Display.Brightness(15, 15)); d.setViewRange(.5f);
            d.text(Component.text(a.prenom, TextColor.color(0xffb4cf), TextDecoration.BOLD).append(Component.text("\n" + s, NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)));
        });
        for (Player p : pied.getWorld().getPlayers()) if (distance(p.getLocation()) < 20 * 20 && NuagineArbre.bulles(p)) { p.showEntity(pl, bulle); p.playSound(coin, Sound.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM, .4f, 1.7f); }
    }
    private void taire() { if (bulle != null) bulle.remove(); bulle = null; }
}
