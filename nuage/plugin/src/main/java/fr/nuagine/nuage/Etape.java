package fr.nuagine.nuage;

import java.util.List;
import java.util.function.Predicate;
import org.bukkit.*;

/** Un vœu du nuage. Son chantier est dessiné par nuage.py, dans le même ordre. */
record Etape(String nom, String voeu, String debloque, Material icone, List<Ressource> demandes) {
    /** Ce que le nuage accepte, et combien de points vaut une unité. */
    record Ressource(String nom, Material icone, int points, Predicate<Material> accepte) {
        static Ressource de(String nom, Material m, int points) { return new Ressource(nom, m, points, x -> x == m); }
    }
    // Tout doit pouvoir s'obtenir depuis les trois îles de départ.
    static final List<Etape> TOUTES = List.of(
        new Etape("Le jardin", "Je rêve d'un jardin plein de fleurs...", "des plantes rares à l'échoppe", Material.PINK_TULIP, List.of(
            Ressource.de("Blé", Material.WHEAT, 1),
            new Ressource("Jeunes pousses d'arbre", Material.CHERRY_SAPLING, 2, Tag.SAPLINGS::isTagged),
            Ressource.de("Poudre d'os", Material.BONE_MEAL, 2))),
        new Etape("Le moulin", "Je rêve d'un moulin qui tourne avec le vent...", "deux recettes de cuisine", Material.HAY_BLOCK, List.of(
            Ressource.de("Pierre", Material.COBBLESTONE, 1),
            new Ressource("Bûches", Material.CHERRY_LOG, 2, Tag.LOGS::isTagged),
            Ressource.de("Pain", Material.BREAD, 4))));
    /** Après le dernier vœu : des dons sans fin. Rien n'est jamais complet ; la barre commune recommence. */
    static final Etape REVE = new Etape("Le rêve", "Je rêve encore un peu, avec vous...", null, Material.PINK_WOOL, List.of(
        Ressource.de("Blé", Material.WHEAT, 1),
        new Ressource("Bûches", Material.CHERRY_LOG, 2, Tag.LOGS::isTagged),
        Ressource.de("Pierre", Material.COBBLESTONE, 1)));
}
