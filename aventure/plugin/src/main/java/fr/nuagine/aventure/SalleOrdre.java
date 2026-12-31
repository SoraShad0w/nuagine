package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.mm;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;

/** Des cloches s'allument dans un ordre ; on les frappe dans le même ordre. */
final class SalleOrdre extends Salle {
    private static final class R { int[][] cloches; int[] manches; }
    private static final float[] NOTES = {.8f, 1f, 1.2f, 1.6f, 1.8f, 2f};
    private final R r = reglages(R.class); private final Map<Integer, Entity[]> sonnettes = new HashMap<>(); private int manche, place, ecoute = -1; private int[] ordre = {};
    SalleOrdre(Partie g, Chapitre.Salle d) { super(g, d); }

    @Override void poser() { for (int i = 0; i < r.cloches.length; i++) { int[] c = r.cloches[i]; int k = i; sonnettes.put(i, g.cloche(c[0] + .5, c[2] + .5)); g.scene.zone(g.L(c[0] + .5, c[1], c[2] + .5), 1.9f, c[3] + 2, p -> sonner(p, k)); } }
    @Override void ouvrir() { manche = 0; g.dans(90, this::nouvelOrdre); }
    @Override void nettoyer() { ecoute = -1; }
    @Override void tick(List<Player> l) { if (ecoute >= 0 && g.n - ecoute > 500) { g.dire("On recommence ? Regarde."); montrer(1); } }
    private void nouvelOrdre() {
        if (!enCours()) return; int q = r.cloches.length; ordre = g.h.ints(r.manches[manche], 0, q).toArray(); for (int i = 1; i < ordre.length; i++) if (ordre[i] == ordre[i - 1]) ordre[i] = (ordre[i] + 1 + g.h.nextInt(q - 1)) % q;
        g.avance((float) manche / r.manches.length); montrer(g.nombre() == 1 ? 2 : 1);
    }
    /** Seul, tout l'ordre est visible, deux fois. À plusieurs, chacun en voit une partie : il faut se parler. */
    private void montrer(int fois) {
        ecoute = -1; place = 0; var l = g.presents(); int m = Math.max(1, l.size()), de = g.h.nextInt(m); g.info(m > 1 ? "Chacun voit une partie de l'ordre : parlez-vous !" : "Regarde bien...");
        for (int f = 0; f < fois; f++) for (int i = 0; i < ordre.length; i++) { int k = ordre[i], num = i + 1; Player p = l.isEmpty() ? null : l.get((i + de) % m); if (p != null) g.dans(20 + f * (ordre.length * 18 + 30) + i * 18, () -> { if (enCours() && g.ici(p)) eclairer(p, k, m > 1 ? num : 0); }); }
        g.dans(20 + fois * (ordre.length * 18 + 30), () -> { if (enCours()) { ecoute = g.n; g.info("À toi : %s cloches", ordre.length); } });
    }
    private void eclairer(Player p, int k, int num) {
        int[] c = r.cloches[k]; for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) p.sendBlockChange(g.L(c[0] + x, c[1] - 1, c[2] + z), Material.PEARLESCENT_FROGLIGHT.createBlockData());
        p.playSound(g.L(c[0] + .5, c[1] + 3, c[2] + .5), Sound.BLOCK_NOTE_BLOCK_BELL, SoundCategory.RECORDS, 1.5f, NOTES[k]); p.spawnParticle(Particle.DUST, g.L(c[0] + .5, c[1] + 2.5, c[2] + .5), 40, .5, 1, .5, 0, Partie.OR); if (num > 0) p.sendActionBar(mm("<#ffd9a8>Cloche n° %s", num));
        g.dans(13, () -> { if (g.ici(p)) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { Location q = g.L(c[0] + x, c[1] - 1, c[2] + z); p.sendBlockChange(q, q.getBlock().getBlockData()); } });
    }
    private void sonner(Player p, int k) {
        if (!g.suivis.containsKey(p.getUniqueId())) return; int[] c = r.cloches[k]; Location o = g.L(c[0] + .5, c[1] + c[3] - .5, c[2] + .5); g.son(o, Sound.BLOCK_NOTE_BLOCK_BELL, 1.5f, NOTES[k]); g.briller(sonnettes.get(k), true); g.dans(8, () -> g.briller(sonnettes.get(k), false));
        if (!enCours()) return; if (ecoute < 0) { p.sendActionBar(mm("<#ffe9dc>Pas encore : regarde l'ordre.")); return; }
        g.geste(p, this); ecoute = g.n; g.w.spawnParticle(Particle.DUST, o, 15, .4, .4, .4, Partie.ROSE);
        if (ordre[place] != k) { g.son(o, Sound.BLOCK_NOTE_BLOCK_BASS, 1, .7f); g.dire(List.of("Presque. Elles recommencent.", "Celle-là chantait après.", "Pas grave. Encore.").get(g.h.nextInt(3))); ecoute = -1; g.dans(40, () -> { if (enCours()) montrer(g.nombre() == 1 ? 2 : 1); }); return; }
        if (++place < ordre.length) { g.info("%s / %s", place, ordre.length); return; }
        ecoute = -1; if (++manche == r.manches.length) g.reussir(this); else { g.info("Bravo ! Encore %s.", r.manches.length - manche); g.son(o, Sound.ENTITY_PLAYER_LEVELUP, .6f, 1.5f); g.dans(50, this::nouvelOrdre); }
    }
    @Override String etat() { return " ordre=" + (ecoute < 0 ? "-" : Partie.liste(ordre)) + " place=" + place; }
}
