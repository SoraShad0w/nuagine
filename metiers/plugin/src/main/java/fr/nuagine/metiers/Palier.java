package fr.nuagine.metiers;

import java.util.*;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

/** Les dix paliers de chaque métier (etudes/metiers-200.md). Tout se déduit du niveau : rien à enregistrer pour un titre ou un pouvoir. */
enum Palier {
    LOT(5, Material.CHEST), APPRENTI(10, Material.NAME_TAG), POUVOIR(25, Material.AMETHYST_SHARD), MAITRE(50, Material.NAME_TAG), TROPHEE(75, null),
    POUVOIR_PLUS(100, Material.AMETHYST_CLUSTER), EFFET(125, Material.GLOWSTONE_DUST), DECOR(150, null), TROPHEE_OR(175, null), LEGENDE(200, Material.NETHER_STAR);
    final int niveau; final Material icone;
    Palier(int n, Material i) { niveau = n; icone = i; }
    boolean titre() { return this == APPRENTI || this == MAITRE || this == LEGENDE; }

    /** Ce qu'un métier donne à chaque palier. Les textes du pouvoir vont dans l'infobulle, une ligne chacun. */
    record Fiche(String titre, String legende, String pouvoir, List<String> aide, List<String> aidePlus, String effet, String trophee, String decor, String dore, List<ItemStack> lot, String contenu) {}
    private static final Map<Metier, Fiche> FICHES = new EnumMap<>(Metier.class);
    static Fiche fiche(Metier m) { return FICHES.get(m); }
    /** Clé et nom du titre d'un métier ; null si ce palier n'est pas un titre. */
    String nomTitre(Metier m) { Fiche f = fiche(m); return this == APPRENTI ? "Apprenti " + f.titre : this == MAITRE ? "Maître " + f.titre : this == LEGENDE ? "Légende " + f.legende : null; }
    String cleTitre(Metier m) { return name().toLowerCase(Locale.ROOT) + "-" + m.name().toLowerCase(Locale.ROOT); }

    static {
        var leurre = new ItemStack(Material.FISHING_ROD); leurre.addEnchantment(Enchantment.LURE, 1);
        FICHES.put(Metier.MINEUR, new Fiche("mineur", "de la mine", "Poches profondes", List.of("Ce que tu mines sur ton île va", "directement dans ton inventaire."), List.of("Choisis un bloc que tes poches", "ne ramassent plus : il disparaît."),
            "Poussière d'étoile sur les blocs minés", "Pioche plantée dans la pierre", "Géode lumineuse", "Pioche dorée", lot(Material.TORCH, 32, Material.COAL, 8), "32 torches et 8 charbons"));
        FICHES.put(Metier.BUCHERON, new Fiche("bûcheron", "des forêts", "Vent d'automne", List.of("Quand un arbre n'a plus de tronc,", "ses feuilles tombent tout de suite."), List.of("Une pousse de ton inventaire", "est replantée toute seule."),
            "Feuilles roses qui tombent", "Hache dans une souche", "Bonsaï de cerisier", "Hache dorée", lot(Material.CHERRY_SAPLING, 4, Material.BONE_MEAL, 8), "4 pousses de cerisier et 8 poudres d'os"));
        FICHES.put(Metier.FERMIER, new Fiche("fermier", "des moissons", "Pas de champ", List.of("Tu marches plus vite sur la terre", "labourée de ton île."), List.of("La vitesse marche aussi sur", "les chemins de ton île."),
            "Pollen doré", "Gerbe de blé nouée", "Épouvantail", "Gerbe dorée", lot(Material.BONE_MEAL, 16, Material.MELON_SEEDS, 4), "16 poudres d'os et 4 graines de melon"));
        FICHES.put(Metier.ELEVEUR, new Fiche("éleveur", "des troupeaux", "Rassemblement", List.of("Accroupis-toi les mains vides :", "les animaux de ton île te rejoignent.", "À 12 blocs, 20 animaux au plus."), List.of("À 24 blocs, 40 animaux au plus."),
            "Petits cœurs autour des animaux nourris", "Cloche de troupeau", "Panier où dort un petit animal", "Cloche dorée", lot(Material.LEAD, 2, Material.WHEAT, 16, Material.NAME_TAG, 1), "2 laisses, 16 blés et 1 étiquette"));
        FICHES.put(Metier.CHASSEUR, new Fiche("chasseur", "de la nuit", "Second souffle", List.of("Battre un monstre te rend un cœur,", "une fois toutes les 10 secondes."), List.of("Éteint aussi le feu", "et soigne le poison."),
            "Étincelles bleues au coup final", "Arc sur son socle", "Lanterne de chasse bleue", "Arc doré", lot(Material.ARROW, 16, Material.BREAD, 3), "16 flèches et 3 pains"));
        var peche = new ArrayList<>(List.of(leurre)); peche.addAll(lot(Material.LILY_PAD, 4));
        FICHES.put(Metier.PECHEUR, new Fiche("pêcheur", "des eaux", "Fil solide", List.of("Ta canne à pêche ne s'use plus.", "Sauf la Canne aux nuages."), List.of("Une clochette sonne", "quand ça mord."),
            "Bulles et reflets sur l'eau", "Poisson sur planche", "Aquarium de table", "Poisson doré", List.copyOf(peche), "1 canne avec Appât I et 4 nénuphars"));
        FICHES.put(Metier.AVENTURIER, new Fiche("aventurier", "des sanctuaires", "Pas de nuage", List.of("Un petit nuage amortit ta chute,", "une fois toutes les 30 secondes."), List.of("Le nuage revient", "en 10 secondes."),
            "Empreintes de pattes lumineuses", "Lanterne sur son bâton de marche", "Carte en relief des sanctuaires", "Lanterne dorée", lot(Material.LANTERN, 4, Material.BREAD, 5), "4 lanternes et 5 pains"));
    }
    private static List<ItemStack> lot(Object... o) { var l = new ArrayList<ItemStack>(); for (int i = 0; i < o.length; i += 2) l.add(new ItemStack((Material) o[i], (Integer) o[i + 1])); return List.copyOf(l); }
}
