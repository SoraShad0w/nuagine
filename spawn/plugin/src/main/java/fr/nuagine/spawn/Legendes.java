package fr.nuagine.spawn;

import java.io.File;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.BiConsumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

/** Mur des légendes : lit plugins/NuagineMetiers/legendes.yml (joueur, metier, date), écrit par NuagineMetiers 1.1 et plus. Ne l'écrit jamais. */
final class Legendes {
    private record Nom(UUID id, String joueur, String detail) {}
    private static final int PAR_STELE = 6, STELES = 2;
    private static final TextColor DORE = TextColor.color(0xffd24a);
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.of("Europe/Paris"));
    private static final Map<String, String> ACCENTS = Map.of("BUCHERON", "Bûcheron", "ELEVEUR", "Éleveur", "PECHEUR", "Pêcheur");
    private final BiConsumer<String, Component> ecrire; private final Map<UUID, String> actuels = new HashMap<>(); private List<Nom> noms = List.of(); private long vu = -1; private int page;

    /** ecrire : numéro de la stèle et ce qu'elle montre. */
    Legendes(BiConsumer<String, Component> ecrire) { this.ecrire = ecrire; }

    /** Toutes les dix secondes : relit le fichier seulement s'il a changé, puis passe à la page suivante s'il y en a plusieurs. */
    void montrer() {
        var metiers = Bukkit.getPluginManager().getPlugin("NuagineMetiers"); boolean ouvert = metiers != null && metiers.isEnabled();
        if (ouvert) lire(new File(metiers.getDataFolder(), "legendes.yml"));
        int pages = Math.max(1, (noms.size() + PAR_STELE * STELES - 1) / (PAR_STELE * STELES)); page = (page + 1) % pages;
        for (int s = 0; s < STELES; s++) {
            int d = (page * STELES + s) * PAR_STELE; Component c;
            if (!ouvert) c = invite("Bientôt disponible"); else if (noms.isEmpty()) c = invite("Personne pour l'instant.", "", "Atteins le niveau 200", "d'un métier pour y graver", "ton nom pour toujours !"); else c = stele(noms.subList(Math.min(d, noms.size()), Math.min(d + PAR_STELE, noms.size())));
            ecrire.accept("legendes/" + (s + 1), c);
        }
    }
    private void lire(File f) {
        long t = f.lastModified(); if (t == vu) return;   // 0 : pas encore de légende
        if (t == 0) { noms = List.of(); vu = t; return; }
        var y = new YamlConfiguration(); try { y.load(f); } catch (Exception e) { return; }   // en cours d'écriture : on garde les noms affichés et on relit dans dix secondes
        var l = new ArrayList<Nom>();
        for (var e : y.getMapList("legendes")) if (e.get("joueur") != null && e.get("metier") != null && e.get("date") instanceof Number n) l.add(new Nom(id(e.get("uuid")), "" + e.get("joueur"), metier("" + e.get("metier")) + "  ·  " + JOUR.format(Instant.ofEpochMilli(n.longValue()))));
        noms = l; vu = t;
    }
    private static UUID id(Object o) { try { return UUID.fromString("" + o); } catch (IllegalArgumentException e) { return null; } }
    /** Le pseudo d'aujourd'hui : celui du joueur connecté, sinon le dernier vu par le serveur, sinon celui du fichier. */
    private String nom(Nom n) {
        if (n.id == null) return n.joueur;
        var p = Bukkit.getPlayer(n.id); if (p != null) actuels.put(n.id, p.getName());
        return actuels.computeIfAbsent(n.id, u -> Objects.requireNonNullElse(Bukkit.getOfflinePlayer(u).getName(), n.joueur));
    }
    private static String metier(String m) { return m.isEmpty() ? "?" : ACCENTS.getOrDefault(m, m.charAt(0) + m.substring(1).toLowerCase(Locale.ROOT)); }
    /** Toujours 17 lignes : le premier nom reste en haut de la pierre. */
    private Component stele(List<Nom> l) {
        var c = Component.text();
        for (int i = 0; i < PAR_STELE; i++) { Nom n = i < l.size() ? l.get(i) : new Nom(null, " ", " "); c.append(Component.text(nom(n) + "\n", DORE), Component.text(n.detail + (i < PAR_STELE - 1 ? "\n\n" : ""), NamedTextColor.WHITE)); }
        return c.build();
    }
    private static Component invite(String... lignes) { int haut = (17 - lignes.length) / 2; return Component.text("\n".repeat(haut) + String.join("\n", lignes) + "\n ".repeat(17 - haut - lignes.length), NamedTextColor.WHITE); }
}
