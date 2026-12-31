package fr.nuagine.chat;

import fr.nuagine.api.Textes;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/** Règles du serveur, dans un livre ; proposées une seule fois à chaque joueur, sans le bloquer. */
final class Regles {
    private static final NamespacedKey VUES = new NamespacedKey("nuagine", "regles_proposees");
    private final NuagineChat pl; private List<Component> pages = List.of();
    Regles(NuagineChat pl) { this.pl = pl; charger(); }

    void charger() {
        File f = new File(pl.getDataFolder(), "regles.yml"); if (!f.exists()) pl.saveResource("regles.yml", false); else rafraichir(f);
        var l = new ArrayList<Component>(); for (String s : YamlConfiguration.loadConfiguration(f).getStringList("pages")) l.add(Textes.mm("<#3a1f2a>" + s)); pages = l;
        if (l.isEmpty()) pl.getLogger().warning("regles.yml est vide ou illisible : /regles n'affichera rien.");
    }
    /** Règles d'origine des versions précédentes : un fichier jamais modifié est remplacé, un fichier modifié n'est jamais touché. */
    private static final Set<String> ANCIENS = Set.of("bb597b9990fdd306c2468dfba86922bfa46f27bdd28faa637025cc871c8fbdf5");
    private void rafraichir(File f) {
        try {
            byte[] b = Files.readAllBytes(f.toPath()); if (!ANCIENS.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)))) return;
            Files.write(new File(pl.getDataFolder(), "regles-anciennes.yml").toPath(), b); pl.saveResource("regles.yml", true); pl.getLogger().info("regles.yml : nouvelles règles installées, les anciennes sont gardées dans regles-anciennes.yml.");
        } catch (Exception e) { pl.getLogger().log(java.util.logging.Level.WARNING, "regles.yml : nouvelles règles non installées", e); }
    }
    void montrer(CommandSender s) {
        if (pages.isEmpty()) { Textes.non(s, "Les règles ne sont pas encore écrites."); return; }
        if (s instanceof Player p) p.openBook(Book.book(Component.text("Règles"), Component.text("Yunori"), pages)); else pages.forEach(s::sendMessage);
    }
    void proposer(Player p) {
        if (pages.isEmpty() || p.getPersistentDataContainer().has(VUES)) return;
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            if (!p.isOnline() || p.getPersistentDataContainer().has(VUES)) return; p.getPersistentDataContainer().set(VUES, PersistentDataType.BYTE, (byte) 1);
            p.sendMessage(Textes.mm(Textes.PREFIXE + "Prends une minute pour lire les règles : <#ffd9a8><click:run_command:/regles><hover:show_text:'<#ffd9a8>Clic : ouvrir le livre'>/regles</hover></click>"));
        }, 100);
    }
}
