package fr.nuagine.chat;

import java.io.File;
import java.io.IOException;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.permissions.PermissionAttachment;

/** Grades automatiques (niveau de l'île), grades donnés à la main et joueurs muets. */
final class Grades {
    record Grade(String cle, String nom, TextColor couleur, int ordre, List<String> permissions) { Component texte() { return Component.text(nom, couleur); } }
    private record Palier(int niveau, Grade grade) {}
    private static final Grade SECOURS = new Grade("", "Joueur", TextColor.color(0xffe9dc), 1000, List.of());

    private final NuagineChat pl; private final File fichier; private final YamlConfiguration donnees;
    private final Map<String, Grade> grades = new LinkedHashMap<>(); private final List<Palier> paliers = new ArrayList<>(); private final Map<UUID, PermissionAttachment> droits = new HashMap<>();

    Grades(NuagineChat pl) throws Exception {
        this.pl = pl; fichier = new File(pl.getDataFolder(), "donnees.yml"); donnees = new YamlConfiguration(); if (fichier.exists()) donnees.load(fichier); charger();
    }
    void charger() {
        grades.clear(); paliers.clear(); var c = pl.getConfig(); var s = c.getConfigurationSection("grades");
        if (s != null) for (String k : s.getKeys(false)) grades.put(k.toLowerCase(Locale.ROOT), new Grade(k.toLowerCase(Locale.ROOT), s.getString(k + ".nom", k), couleur(s.getString(k + ".couleur")), Math.clamp(s.getInt(k + ".ordre", 50), 0, 99), s.getStringList(k + ".permissions")));
        for (var m : c.getMapList("paliers")) try { paliers.add(new Palier(Integer.parseInt("" + m.get("niveau")), new Grade("", "" + m.get("nom"), couleur("" + m.get("couleur")), 100, List.of()))); } catch (NumberFormatException e) { pl.getLogger().warning("config.yml, palier ignoré : " + m); }
        paliers.sort(Comparator.comparingInt(Palier::niveau));
    }
    private static TextColor couleur(String s) { TextColor c = s == null ? null : TextColor.fromHexString(s); return c == null ? TextColor.color(0xffe9dc) : c; }

    Collection<Grade> tous() { return grades.values(); }
    Grade par(String cle) { return grades.get(cle.toLowerCase(Locale.ROOT)); }
    Grade donne(UUID u) { String k = donnees.getString("grades." + u); return k == null ? null : grades.get(k); }
    Grade palier(int niveau) { Grade g = SECOURS; for (Palier p : paliers) if (niveau >= p.niveau) g = p.grade; return g; }
    String suivant(int niveau) { for (Palier p : paliers) if (niveau < p.niveau) return p.grade.nom() + " au niveau " + p.niveau; return null; }

    void changer(UUID u, Grade g) { donnees.set("grades." + u, g == null ? null : g.cle()); sauver(); Player p = Bukkit.getPlayer(u); if (p != null) appliquer(p); }
    /** Donne au joueur connecté les permissions de son grade, et rien de plus. */
    void appliquer(Player p) {
        oublier(p); Grade g = donne(p.getUniqueId());
        if (g != null && !g.permissions().isEmpty()) { var a = p.addAttachment(pl); for (String s : g.permissions()) a.setPermission(s, true); droits.put(p.getUniqueId(), a); }
        p.updateCommands();
    }
    void oublier(Player p) { var a = droits.remove(p.getUniqueId()); if (a != null) p.removeAttachment(a); }

    // ---------- muets ----------
    void muet(UUID u, long fin, String raison) { donnees.set("muets." + u + ".fin", fin); donnees.set("muets." + u + ".raison", raison); sauver(); }
    boolean parler(UUID u) { boolean o = donnees.contains("muets." + u); donnees.set("muets." + u, null); sauver(); return o; }
    long finMuet(UUID u) { return donnees.getLong("muets." + u + ".fin"); }
    String raison(UUID u) { return donnees.getString("muets." + u + ".raison", ""); }

    private void sauver() { try { File t = new File(fichier.getPath() + ".tmp"); donnees.save(t); java.nio.file.Files.move(t.toPath(), fichier.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (IOException e) { pl.getLogger().severe("donnees.yml non enregistré : " + e.getMessage()); } }
    void publier(Player p, Component c) { p.setMetadata("nuagine_grade", new FixedMetadataValue(pl, c)); }
}
