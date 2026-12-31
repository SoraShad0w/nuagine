package fr.nuagine;
import java.util.*;
import java.util.function.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
/** Banc d'images (jamais publié) : ouvre un menu avec des données inventées. */
final class Essai implements CommandExecutor {
    final Nuagine pl; Essai(Nuagine p) { pl = p; }
    static final String CLIC = Menus.CLIC, OUI = "<#8fdc7a>", NON = "<#ff8a80>", OR = "<#ffd9a8>", GRIS = "<#e8cdd6>";
    static UUID id(String n) { return UUID.nameUUIDFromBytes(("OfflinePlayer:" + n).getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    void graines() throws Exception {
        var f = Iles.class.getDeclaredField("parId"); f.setAccessible(true); var g = Iles.class.getDeclaredField("parJoueur"); g.setAccessible(true);
        var ids = (Map<Integer, Ile>) f.get(pl.iles); var par = (Map<UUID, Ile>) g.get(pl.iles);
        String[] noms = {"Lilou", "Petitnuage", "Marius", "Hibiscus", "Tom_le_bricoleur", "Zephyr", "Brindille", "Kiko", "Nacre", "Orage12", "Pomme", "Saule"}; int k = 0;
        for (String n : noms) { Ile i = new Ile(); i.id = 9000 + k; i.x = 90000 + 512 * k; i.z = 90000; i.taille = 100; i.chef = id(n); i.nomChef = n; i.type = "cerisier"; i.ouverte = k != 3; i.ax = i.x; i.ay = 101; i.niveau = 31 - 2 * k; i.points = pl.prog.pointsPour(i.niveau) + 7; ids.put(i.id, i); par.put(i.chef, i); k++; }
        k = 0; Object[][] v = {{Material.DIAMOND, 6, 900L}, {Material.CHERRY_LOG, 64, 320L}, {Material.ENCHANTED_BOOK, 1, 2500L}, {Material.IRON_PICKAXE, 1, 450L}, {Material.LANTERN, 16, 240L}, {Material.PINK_WOOL, 48, 300L}, {Material.GOLDEN_APPLE, 3, 780L}, {Material.NAME_TAG, 1, 650L}, {Material.SPONGE, 2, 1200L}};
        var h = Marche.class.getDeclaredField("offres"); h.setAccessible(true); var of = (Map<Integer, Marche.Offre>) h.get(pl.marche);
        for (Object[] o : v) { var x = new Marche.Offre(); x.id = 9000 + k; x.vendeur = id(noms[k]); x.nom = noms[k]; x.prix = (Long) o[2]; x.fin = System.currentTimeMillis() + 3_600_000L * (70 - k); x.it = new ItemStack((Material) o[0], (Integer) o[1]); of.put(x.id, x); k++; }
    }
    void preparer(Player p) {
        Ile i = pl.iles.de(p); if (i == null) return; i.niveau = 12; i.points = pl.prog.pointsPour(12) + 320; i.taille = 180; i.ouverte = true; i.ameliorations = new HashMap<>(Map.of("zone", 2, "equipe", 1, "generateur", 3, "cultures", 0));
        i.membres.clear(); for (String s : new String[]{"Mousse", "Capucine"}) i.membres.put(id(s), s); i.blocs.clear();
        Object[][] b = {{"DIAMOND_BLOCK", 3}, {"GOLD_BLOCK", 9}, {"IRON_BLOCK", 12}, {"BOOKSHELF", 30}, {"LANTERN", 41}, {"STONE_BRICKS", 412}, {"BRICKS", 96}, {"CHERRY_PLANKS", 350}, {"GLASS", 120}, {"OAK_LOG", 88}, {"COBBLESTONE", 2310}}; for (Object[] o : b) i.blocs.put((String) o[0], (Integer) o[1]);
        var f = pl.prog.fiche(p.getUniqueId()); long[] xp = {5200, 1400, 9800, 260, 40, 3100}; int k = 0; for (var m : Progression.Metier.values()) f.xp.put(m.name(), xp[k++]); f.etape = 7; f.avance = 0;
        f.jour = Progression.aujourdhui() + ":0,2,4"; f.quetes = new int[]{186, 100, 40}; f.fait = new int[]{0, 1, 0};
        pl.eco.definir(p.getUniqueId(), 12450); var v = p.getInventory(); v.clear(); Object[][] s = {{Material.STONE_PICKAXE, 1}, {Material.COBBLESTONE, 64}, {Material.OAK_LOG, 32}, {Material.WHEAT, 48}, {Material.BREAD, 12}, {Material.CARROT, 27}, {Material.IRON_INGOT, 14}, {Material.CHERRY_SAPLING, 5}, {Material.TORCH, 40}};
        for (int q = 0; q < s.length; q++) v.setItem(q < 5 ? q : q + 6, new ItemStack((Material) s[q][0], (Integer) s[q][1]));
    }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        try { if (a[0].equals("graines")) { graines(); return true; } } catch (Exception e) { e.printStackTrace(); return true; }
        for (Player p : Bukkit.getOnlinePlayers()) try {
            Marche.Mise m = new Marche.Mise(2, new ItemStack(Material.OAK_LOG, 32), 240);
            switch (a[0]) {
                case "ile" -> { if (pl.iles.de(p) == null) pl.iles.creer(p, "cerisier"); } case "preparer" -> preparer(p); case "op" -> p.setOp(true);
                case "fermer" -> p.closeInventory(); case "nuit" -> { pl.monde.setTime(2000); pl.monde.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false); p.setGameMode(GameMode.CREATIVE); p.setAllowFlight(true); }
                case "principal" -> Menus.principal(pl, p); case "creation" -> Menus.creation(pl, p); case "gestion" -> Menus.gestion(pl, p); case "equipe" -> Menus.equipe(pl, p);
                case "visites" -> Menus.visites(pl, p, 0); case "droits" -> Menus.droits(pl, p); case "confirmer" -> Menus.supprimer(pl, p); case "achat" -> Menus.confirmer(pl, p, "Acheter pour <#ffd9a8>900 ✿", "Vendu par Lilou", () -> {});
                case "boutique" -> MenusEco.boutique(pl, p); case "rayon" -> MenusEco.rayon(pl, p, "blocs", 0); case "quantite" -> MenusEco.quantite(pl, p, Material.OAK_LOG, () -> {}); case "vente" -> MenusEco.vente(pl, p);
                case "marche" -> MenusEco.marche(pl, p, 0); case "mesventes" -> MenusEco.mesVentes(pl, p); case "mise" -> MenusEco.mise(pl, p, m); case "misevide" -> MenusEco.mise(pl, p, null);
                case "metiers" -> MenusProg.metiers(pl, p); case "quetes" -> MenusProg.quetes(pl, p); case "classement" -> MenusProg.classement(pl, p); case "ameliorations" -> MenusProg.ameliorations(pl, p); case "niveau" -> MenusProg.niveau(pl, p);
                case "cadeau" -> cadeau(p); case "reglages" -> reglages(p);
                default -> p.performCommand(String.join(" ", a));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return true;
    }
    /** Recopie des menus prévus de vie/ (étape 5), sans leur fond qui n'existe pas encore. */
    void cadeau(Player p) {
        Menu m = new Menu(pl, p, "?Cadeau du jour"); Object[][] j = {{50, "BREAD", 8}, {60, "BONE_MEAL", 16}, {70, "TORCH", 32}, {80, "OAK_SAPLING", 4}, {100, "LANTERN", 4}, {120, "EXPERIENCE_BOTTLE", 8}, {250, "CHERRY_SAPLING", 4}};
        for (int k = 0; k < 7; k++) { String[] t = {OR + j[k][0] + " ✿", j[k][2] + " <lang:" + new ItemStack(Material.valueOf((String) j[k][1])).translationKey() + ">", k < 3 ? OUI + "Déjà ouvert" : k == 3 ? OUI + "Il t'attend !" : GRIS + "Plus tard"}; if (k < 3) m.icone(1 + k, 1, "oui", Material.LIME_DYE, null, "Jour " + (k + 1), t); else m.image(1 + k, 1, Material.valueOf((String) j[k][1]), (Integer) j[k][2], null, "Jour " + (k + 1), t); }
        m.bouton(2, 3, 5, 1, Material.CHEST, null, "Ouvrir le cadeau", OUI + "Il t'attend !", GRIS + "Un jour manqué ne fait rien perdre."); Menus.bas(m, p, () -> {}).ouvrir();
    }
    void reglages(Player p) {
        Menu m = new Menu(pl, p, "?Réglages"); String[][] t = {{"Tableau de score", "Les infos à droite de l'écran."}, {"Événements", "Annonces, titres et barre en haut."}, {"Messages privés", "Recevoir les /mp des autres joueurs."}, {"Son des mentions", "Un son quand on écrit ton pseudo."}, {"Arrivées et départs", "Voir qui arrive et qui part."}}; Material[] i = {Material.OAK_SIGN, Material.FIREWORK_ROCKET, Material.WRITABLE_BOOK, Material.BELL, Material.OAK_DOOR};
        for (int k = 0; k < 5; k++) { boolean o = k != 3; String e = o ? OUI + "Activé" : NON + "Désactivé"; m.bouton(0, k, 8, 1, i[k], null, t[k][0], t[k][1], e, CLIC + "changer").icone(8, k, o ? "on" : "off", o ? Material.LIME_DYE : Material.GRAY_DYE, null, t[k][0], t[k][1], e, CLIC + "changer"); }
        Menus.bas(m, p, () -> {}).ouvrir();
    }
}
