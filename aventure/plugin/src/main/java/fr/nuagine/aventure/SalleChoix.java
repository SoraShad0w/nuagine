package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Une salle calme : chacun choisit un souvenir du chapitre, à lui à la fin. */
final class SalleChoix extends Salle {
    private static final class R { double[][] socles; }
    private final R r = reglages(R.class); private final List<Chapitre.Souvenir> l; SalleChoix(Partie g, Chapitre.Salle d) { super(g, d); l = g.c.souvenirs.subList(0, Math.min(g.c.souvenirs.size(), r.socles.length)); }
    @Override void poser() { for (int i = 0; i < l.size(); i++) { double[] c = r.socles[i]; var s = l.get(i); g.scene.bloc(g.L(c[0] + .5, c[1] + .85, c[2] + .5), Material.valueOf(s.bloc()).createBlockData(), .36f, .36f, .36f, Scene.Vue.TOUS); g.scene.zone(g.L(c[0] + .5, c[1] - 1, c[2] + .5), 1.2f, 2.4f, p -> choisir(p, s)); } }
    @Override void tick(List<Player> j) { if (g.n % 20 == 0) for (int i = 0; i < l.size(); i++) { double[] c = r.socles[i]; g.w.spawnParticle(Particle.END_ROD, g.L(c[0] + .5, c[1] + 1.2, c[2] + .5), 1, .2, .2, .2, .005); } }
    private void choisir(Player p, Chapitre.Souvenir k) {
        var s = g.suivis.get(p.getUniqueId()); if (s == null || g.numero() < numero) return; if (s.souvenir != null) { p.sendActionBar(mm("<#ffe9dc>Tu as déjà choisi : %s.", s.souvenir.nom())); return; }
        var a = g.pl.fiche(p).souvenirs; if (a.contains(g.c.cle(k.id())) && l.stream().anyMatch(x -> !a.contains(g.c.cle(x.id())))) { p.sendActionBar(mm("<#ffe9dc>Tu as déjà ce souvenir. Prends-en un autre.")); return; }
        s.souvenir = k; g.geste(p, this); p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1); ok(p, "Souvenir choisi : <#ffd9a8>%s</#ffd9a8>. Il sera à toi à la fin.", k.nom()); if (enCours()) g.reussir(this); else g.payer(p, this);
    }
}
