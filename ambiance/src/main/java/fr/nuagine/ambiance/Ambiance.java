package fr.nuagine.ambiance;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Les ambiances, dans l'ordre du menu. « age » : âge de l'Arbre-cœur qui l'offre, écrit dans le menu seulement. « heure » : heure du ciel, montrée au joueur seulement. */
enum Ambiance {
    CERISIER("Pluie de cerisier", Material.PINK_PETALS, 2, 6000, "Plein jour, des pétales", "roses tombent partout."),
    LUCIOLES("Nuit des lucioles", Material.FIREFLY_BUSH, 4, 17500, "Toujours la nuit, des", "lueurs dorées flottent."),
    FLOCONS("Premiers flocons", Material.SNOWBALL, 5, 2000, "Matin clair, une neige douce", "qui ne se pose pas."),
    AUBE("Aube éternelle", Material.SUNFLOWER, 6, 23600, "Le soleil se lève sans fin,", "dans une poussière d'or.");

    private static final Color OR = Color.fromRGB(0xffd45e), LUEUR = Color.fromRGB(0xffe27a);
    final String nom; final Material icone; final int age; final long heure; final String[] detail; final String cle = name().toLowerCase(java.util.Locale.ROOT);
    Ambiance(String nom, Material icone, int age, long heure, String... detail) { this.nom = nom; this.icone = icone; this.age = age; this.heure = heure; this.detail = detail; }
    static Ambiance par(String cle) { for (Ambiance a : values()) if (a.cle.equals(cle)) return a; return null; }

    /** Appelé cinq fois par seconde. Tout part vers ce seul joueur, autour de lui : 5 envois au plus. */
    void jouer(Player p) {
        Location o = p.getLocation();
        switch (this) {
            case CERISIER -> p.spawnParticle(Particle.CHERRY_LEAVES, o.add(0, 5, 0), 9, 7, 2.5, 7, 0);
            case LUCIOLES -> { p.spawnParticle(Particle.FIREFLY, o.clone().add(0, 1.5, 0), 5, 7, 1.5, 7, 0); lueurs(p, o, 2, LUEUR); }
            case FLOCONS -> p.spawnParticle(Particle.SNOWFLAKE, o.add(0, 6, 0), 20, 7, 2.5, 7, .01);
            case AUBE -> { p.spawnParticle(Particle.CHERRY_LEAVES, o.clone().add(0, 5, 0), 3, 7, 2.5, 7, 0); lueurs(p, o, 4, OR); }
        }
    }
    /** Points lumineux qui montent lentement. */
    private static void lueurs(Player p, Location o, int n, Color c) {
        for (int k = 0; k < n; k++) { Location a = o.clone().add(hasard(11), 1 + hasard(4), hasard(11)); p.spawnParticle(Particle.TRAIL, a, 1, 0, 0, 0, 0, new Particle.Trail(a.clone().add(hasard(1.5), 1.5 + hasard(1), hasard(1.5)), c, 80 + (int) hasard(25))); }
    }
    private static double hasard(double a) { return ThreadLocalRandom.current().nextDouble(-a, a); }
}
