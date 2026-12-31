package fr.nuagine.chat;

import com.google.gson.*;
import fr.nuagine.api.*;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.permissions.PermissionAttachment;

/** Grades automatiques (niveau de l'île), grades donnés à la main et joueurs muets. */
final class Grades {
    record Grade(String cle, String nom, TextColor couleur, int ordre, List<String> permissions) { Component texte() { return Component.text(nom, couleur); } }
    private record Palier(int niveau, Grade grade) {}
    /** « modo » : posé par un simple modérateur, qu'un autre peut donc lever. */
    private record Muet(long fin, String raison, boolean modo) {}
    private static final Grade SECOURS = new Grade("", "Joueur", TextColor.color(0xffe9dc), 100, List.of());

    private final NuagineChat pl; private final Donnees donnees;
    private final Map<String, Grade> grades = new LinkedHashMap<>(); private final List<Palier> paliers = new ArrayList<>(); private final Map<UUID, PermissionAttachment> droits = new HashMap<>();

    private final Map<UUID, String> donnes = new HashMap<>(); private final Map<UUID, Muet> muets = new HashMap<>();

    Grades(NuagineChat pl, Donnees d) {
        this.pl = pl; donnees = d;
        d.tout().forEach((k, v) -> { UUID u = UUID.fromString(k.substring(k.indexOf(':') + 1)); if (k.startsWith("grade:")) donnes.put(u, JsonParser.parseString(v).getAsString()); else muets.put(u, new Gson().fromJson(v, Muet.class)); });
        charger();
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
    Grade donne(UUID u) { String k = donnes.get(u); return k == null ? null : grades.get(k); }
    Grade palier(int niveau) { Grade g = SECOURS; for (Palier p : paliers) if (Math.max(0, niveau) >= p.niveau) g = p.grade; return g; }
    String suivant(int niveau) { for (Palier p : paliers) if (niveau < p.niveau) return p.grade.nom() + " au niveau " + p.niveau; return null; }

    void changer(UUID u, Grade g) { if (g == null) donnes.remove(u); else donnes.put(u, g.cle()); donnees.ecrire(donnees.ligne("grade:" + u, g == null ? null : new JsonPrimitive(g.cle()).toString())); Player p = Bukkit.getPlayer(u); if (p != null) appliquer(p); }
    /** Donne au joueur connecté les permissions de son grade, et rien de plus. */
    void appliquer(Player p) {
        oublier(p); Grade g = donne(p.getUniqueId());
        if (g != null && !g.permissions().isEmpty()) { var a = p.addAttachment(pl); for (String s : g.permissions()) a.setPermission(s, true); droits.put(p.getUniqueId(), a); }
        p.updateCommands();
    }
    void oublier(Player p) { var a = droits.remove(p.getUniqueId()); if (a != null) p.removeAttachment(a); }

    // ---------- muets ----------
    void muet(UUID u, long fin, String raison, boolean modo) { var m = new Muet(fin, raison, modo); muets.put(u, m); donnees.ecrire(donnees.ligne("muet:" + u, new Gson().toJson(m))); }
    boolean parler(UUID u) { if (muets.remove(u) == null) return false; donnees.ecrire(donnees.ligne("muet:" + u, null)); return true; }
    /** Vrai si ce joueur est muet par décision de l'équipe, d'un opérateur ou de la console. */
    boolean muetParEquipe(UUID u) { var m = muets.get(u); return m != null && !m.modo && m.fin > System.currentTimeMillis(); }
    long finMuet(UUID u) { var m = muets.get(u); return m == null ? 0 : m.fin; }
    String raison(UUID u) { var m = muets.get(u); return m == null ? "" : m.raison; }
    void publier(Player p, Component c) { p.setMetadata("nuagine_grade", new FixedMetadataValue(pl, c)); }
}
