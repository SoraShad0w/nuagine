package fr.nuagine.evenements;

import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import java.util.*;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Vingt minutes pour faire le plus de points, chacun sur son île. */
final class Concours extends Evenement {
    private static final class Score { String nom, lieu; int n; long quand; }
    private final NuagineEvenements pl; final Type type; private final long debut = System.currentTimeMillis(); private final int seuil, participation; private final List<Integer> podium;
    private final Map<UUID, Score> scores = new HashMap<>(); private final Map<UUID, BossBar> barres = new HashMap<>();

    Concours(NuagineEvenements pl, Type t, long fin) {
        super(t.nom, fin); this.pl = pl; type = t; var c = pl.getConfig();
        seuil = Math.max(1, c.getInt("concours.seuils." + t.name().toLowerCase(Locale.ROOT), 1)); participation = Math.max(0, c.getInt("concours.participation")); podium = c.getIntegerList("concours.podium");
    }
    @Override String regle() { return type.regle + ", sur ton île !"; }

    void compter(Player p, String action, int n) {
        if (n <= 0 || !type.actions.contains(action)) return; Score s = scores.computeIfAbsent(p.getUniqueId(), u -> new Score()); int a = s.n;
        s.nom = p.getName(); s.lieu = lieu(p); s.n += n; s.quand = System.nanoTime();
        if (a < seuil && s.n >= seuil) { Textes.ok(p, "Participation validée ! Continue pour viser le podium."); p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, .5f, 1.4f); }
    }
    /** Connexion du joueur, gardée en mémoire le temps du concours seulement, jamais écrite : deux comptes d'une même maison ne prennent qu'une place. */
    private static String lieu(Player p) {
        var a = p.getAddress(); if (a == null || a.getAddress() == null) return p.getUniqueId().toString(); byte[] b = a.getAddress().getAddress();
        return Arrays.toString(b.length == 16 ? Arrays.copyOf(b, 8) : b);      // en IPv6, une maison partage les 8 premiers octets
    }
    /** Meilleur score d'abord ; à égalité, le premier à l'avoir atteint. */
    private List<Map.Entry<UUID, Score>> classement() { var l = new ArrayList<>(scores.entrySet()); l.sort(Comparator.comparingInt((Map.Entry<UUID, Score> e) -> -e.getValue().n).thenComparing((x, y) -> Long.signum(x.getValue().quand - y.getValue().quand))); return l; }

    @Override void battre(int t) {
        if (t % 4 != 0) return; var rang = new HashMap<UUID, Integer>(); for (var e : classement()) rang.put(e.getKey(), rang.size() + 1);
        long reste = fin - System.currentTimeMillis(); float part = Math.clamp((float) reste / (fin - debut), 0f, 1f);
        barres.keySet().removeIf(u -> Bukkit.getPlayer(u) == null);
        for (Player p : Bukkit.getOnlinePlayers()) {
            BossBar b = barres.get(p.getUniqueId()); if (!Reglage.EVENEMENTS.actif(p)) { if (b != null) { p.hideBossBar(b); barres.remove(p.getUniqueId()); } continue; }
            if (b == null) { b = BossBar.bossBar(Component.empty(), 1, BossBar.Color.PINK, BossBar.Overlay.PROGRESS); barres.put(p.getUniqueId(), b); p.showBossBar(b); }
            Score s = scores.get(p.getUniqueId()); b.progress(part);
            b.name(s == null ? Textes.mm("<#ffb4cf>%s</#ffb4cf>  <white>%s", nom, type.regle) : Textes.mm("<#ffb4cf>%s</#ffb4cf>  <white>%s</white>  <#ffd9a8>n° %s", nom, type.compte(s.n), rang.get(p.getUniqueId())));
        }
    }
    @Override void partir(UUID u) { barres.remove(u); }
    @Override void terminer() {
        for (var e : barres.entrySet()) { Player p = Bukkit.getPlayer(e.getKey()); if (p != null) p.hideBossBar(e.getValue()); }
        var l = classement(); l.removeIf(e -> e.getValue().n < seuil);
        if (l.isEmpty()) { pl.annoncer("%s terminé. Personne n'a atteint %s cette fois.", nom, type.compte(seuil)); return; }
        pl.annoncer("%s terminé ! Merci %s.", nom, l.size() == 1 ? "à son unique participant" : "aux " + l.size() + " participants");
        var vus = new HashSet<String>(); var places = l.stream().filter(e -> vus.add(e.getValue().lieu)).toList();      // le meilleur compte de chaque connexion
        for (var e : l) {
            int k = places.indexOf(e); boolean place = k >= 0 && k < podium.size() && places.size() > k + 1; long g = Math.max(participation, place ? podium.get(k) : 0); Score s = e.getValue(); UUID u = e.getKey(); Player p = Bukkit.getPlayer(u);
            if (k >= 0 && k < 3) pl.annoncer("<#ffd9a8>N° %s</#ffd9a8>  %s, %s", k + 1, s.nom, type.compte(s.n));
            if (g <= 0) continue; pl.payer(u, g, nom + (k < 0 ? " même connexion" : " n° " + (k + 1))); if (p != null) { if (k < 0) Textes.ok(p, "Une seule place par connexion : tu reçois la participation."); Textes.ok(p, "Tu gagnes <#ffd9a8>%s</#ffd9a8> !", Textes.petales(g)); if (Reglage.EVENEMENTS.actif(p)) Sons.jouer(p, "reussite", Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2f); }
        }
    }
}
