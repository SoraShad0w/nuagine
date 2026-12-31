package fr.nuagine.chat;

import com.destroystokyo.paper.profile.PlayerProfile;
import fr.nuagine.api.*;
import fr.nuagine.chat.Grades.Grade;
import fr.nuagine.commun.*;
import io.papermc.paper.ban.BanListType;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.*;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/** Chat, messages privés, grades et modération simple. */
public final class NuagineChat extends JavaPlugin implements Listener {
    private static final TextColor CREME = TextColor.color(0xffe9dc), OR = TextColor.color(0xffd9a8), GRIS = TextColor.color(0xc9a0ae);
    private static final Pattern LIEN = Pattern.compile("(?i)https?://|\\bwww\\.|\\bdiscord\\.gg\\b|\\b[a-z0-9-]+\\.(fr|com|net|org|gg|io|me|eu|xyz|tk|ru|co)\\b|\\b\\d{1,3}(\\.\\d{1,3}){3}\\b");
    private static final Set<String> FERMEES = Set.of("me", "minecraft:me", "minecraft:msg", "minecraft:tell", "minecraft:w", "teammsg", "tm", "minecraft:teammsg", "minecraft:tm");
    /** Ce que le chat, hors du thread principal, a besoin de savoir sur un joueur connecté. */
    private static final class Fiche { volatile Component nom; volatile String pseudo; volatile boolean modo, mentions, messages; volatile long muet; volatile String raison = ""; volatile Set<UUID> ignores = Set.of(); long dernier; String texte = ""; UUID reponse; }

    /** Grades qu'un modérateur ne peut pas sanctionner, même si leurs permissions changent. */
    private static final Set<String> EQUIPE = Set.of("fondateur", "admin");
    private Api api; private final Titres titres = new Titres(); private Grades grades; private Regles regles; private final Map<UUID, Fiche> fiches = new ConcurrentHashMap<>(); private volatile boolean pause, liens; private volatile long delai; private volatile Pattern interdits; private NamespacedKey cleIgnores;

    @Override public void onEnable() {
        api = Api.get(); installer("config.yml", "31e8a4d68d940ad1933442b998695e92f5312e9ba9c20cc5e361f48dcf805715"); cleIgnores = new NamespacedKey("nuagine", "ignores");
        grades = new Grades(this, api.donnees(this)); regles = new Regles(this); charger(); getServer().getPluginManager().registerEvents(this, this);
        for (Player p : Bukkit.getOnlinePlayers()) accueillir(p);
        Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::actualiser), 20, 40);
    }
    @Override public void onDisable() { if (grades != null) for (Player p : Bukkit.getOnlinePlayers()) { grades.oublier(p); p.playerListName(null); } }
    /** Fichier de réglages : créé s'il manque, remplacé s'il est resté tel que livré avant (« ancien » : son empreinte). Un fichier modifié n'est jamais touché. */
    File installer(String nom, String ancien) {
        File f = new File(getDataFolder(), nom); if (!f.exists()) { saveResource(nom, false); return f; }
        try {
            byte[] b = Files.readAllBytes(f.toPath()); if (!ancien.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)))) return f;
            String copie = nom.replace(".yml", "-ancien.yml"); Files.write(new File(getDataFolder(), copie).toPath(), b); saveResource(nom, true); getLogger().info(nom + " : nouvelle version installée, l'ancienne est gardée dans " + copie + ".");
        } catch (Exception e) { getLogger().log(java.util.logging.Level.WARNING, nom + " : nouvelle version non installée", e); }
        return f;
    }
    private void charger() {
        reloadConfig(); grades.charger(); regles.charger(); liens = getConfig().getBoolean("liens"); delai = (long) (Math.max(0, getConfig().getDouble("delai", 1.5)) * 1000);
        var l = new ArrayList<String>(); for (String m : getConfig().getStringList("mots-interdits")) if (!m.isBlank()) l.add(Pattern.quote(m.trim()));
        interdits = l.isEmpty() ? null : Pattern.compile("(?<![\\p{L}\\p{N}])(" + String.join("|", l) + ")(?![\\p{L}\\p{N}])", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    @EventHandler public void recharger(RechargerEvent e) { charger(); Bukkit.getOnlinePlayers().forEach(this::accueillir); }
    /** Niveau de son île, -1 s'il n'en a pas. */
    private int niveau(UUID u) { IleInfo i = api.ile(u); return i == null ? -1 : i.niveau(); }

    // ---------- fiches ----------
    private Fiche fiche(Player p) { return fiches.computeIfAbsent(p.getUniqueId(), u -> new Fiche()); }
    private void accueillir(Player p) { grades.appliquer(p); actualiser(p); }
    /** Grade montré : celui donné à la main, sinon celui du niveau de l'île. */
    private Grade grade(Player p) { Grade g = grades.donne(p.getUniqueId()); return g != null ? g : grades.palier(niveau(p.getUniqueId())); }
    private void actualiser(Player p) {
        Fiche f = fiche(p); UUID u = p.getUniqueId(); int n = niveau(u); Grade g = grade(p);
        f.pseudo = p.getName(); f.modo = p.hasPermission("nuagine.chat.moderer"); f.mentions = Reglage.MENTIONS.actif(p); f.messages = Reglage.MESSAGES.actif(p); f.muet = grades.finMuet(u); f.raison = grades.raison(u);
        String s = p.getPersistentDataContainer().get(cleIgnores, PersistentDataType.STRING); var ig = new HashSet<UUID>(); if (s != null) for (String x : s.split(",")) if (!x.isEmpty()) ig.add(UUID.fromString(x)); f.ignores = ig;
        Component bulle = Component.text().append(Component.text(p.getName(), OR), Component.newline(), Component.text("Grade : ", CREME), g.texte(), Component.newline(), Component.text(n < 0 ? "Pas encore d'île" : "Île de niveau " + n, CREME), Component.newline(), Component.text("Clic : lui écrire", GRIS)).build();
        Titres.Titre t = titres.de(p); var b = Component.text().append(g.texte(), Component.space()); if (t != null) b.append(t.texte(), Component.space()); Component nom = b.append(Component.text(p.getName(), CREME)).build();
        if (!nom.equals(p.playerListName())) { p.playerListName(nom); grades.publier(p, g.texte()); }
        int o = 200 - g.ordre(); if (p.getPlayerListOrder() != o) p.setPlayerListOrder(o);
        f.nom = nom.hoverEvent(HoverEvent.showText(bulle)).clickEvent(ClickEvent.suggestCommand("/mp " + p.getName() + " "));
    }
    @EventHandler(priority = EventPriority.LOW) public void arrive(PlayerJoinEvent e) { accueillir(e.getPlayer()); regles.proposer(e.getPlayer()); }
    /** Nuagine écrit le message ; il n'est envoyé qu'à ceux qui veulent le voir. */
    @EventHandler(priority = EventPriority.HIGHEST) public void annonceArrivee(PlayerJoinEvent e) { Component m = e.joinMessage(); e.joinMessage(null); annoncer(m); }
    @EventHandler(priority = EventPriority.HIGHEST) public void annonceDepart(PlayerQuitEvent e) { Component m = e.quitMessage(); e.quitMessage(null); annoncer(m); }
    private void annoncer(Component m) { if (m == null) return; Bukkit.getConsoleSender().sendMessage(m); for (Player p : Bukkit.getOnlinePlayers()) if (Reglage.ARRIVEES.actif(p)) p.sendMessage(m); }
    @EventHandler(priority = EventPriority.MONITOR) public void part(PlayerQuitEvent e) { grades.oublier(e.getPlayer()); fiches.remove(e.getPlayer().getUniqueId()); }

    // ---------- chat ----------
    /** Vrai, avec un message, si ce joueur n'a pas la parole. */
    private boolean muet(Player p) {
        Fiche f = fiche(p); long r = f.muet - System.currentTimeMillis(); if (r <= 0) return false;
        Textes.non(p, "Tu ne peux pas écrire pendant encore %s.%s", Duree.de(r), f.raison.isBlank() ? "" : " Raison : " + f.raison); return true;
    }
    @EventHandler(ignoreCancelled = true) public void panneau(SignChangeEvent e) { if (muet(e.getPlayer())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void livre(PlayerEditBookEvent e) { if (muet(e.getPlayer())) e.setCancelled(true); }

    /** Contrôles communs au chat et aux messages privés. Renvoie le texte à envoyer, ou null si c'est refusé. */
    private String controler(Player p, Fiche f, String t, boolean public_) {
        long now = System.currentTimeMillis();
        if (muet(p)) return null;
        if (!f.modo) {
            if (pause && public_) { Textes.non(p, "Le chat est en pause pour un moment."); return null; }
            if (!liens && LIEN.matcher(t).find()) { Textes.non(p, "Les liens ne sont pas autorisés ici."); return null; }
            synchronized (f) {
                if (now - f.dernier < delai) { Textes.non(p, "Doucement ! Attends un petit instant."); return null; }
                if (now - f.dernier < 30_000 && t.length() > 3 && t.equalsIgnoreCase(f.texte)) { Textes.non(p, "Tu viens déjà d'écrire ça."); return null; }
                f.dernier = now; f.texte = t;
            }
            long maj = t.chars().filter(Character::isUpperCase).count(), let = t.chars().filter(Character::isLetter).count(); if (let >= 10 && maj * 10 > let * 7) t = t.toLowerCase(Locale.ROOT);
        }
        Pattern x = interdits; return x == null ? t : x.matcher(t).replaceAll(r -> "*".repeat(r.group().length()));
    }
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void parler(AsyncChatEvent e) {
        Player p = e.getPlayer(); Fiche f = fiches.get(p.getUniqueId()); if (f == null || f.nom == null) return; UUID u = p.getUniqueId();
        String brut = PlainTextComponentSerializer.plainText().serialize(e.message()), t = controler(p, f, brut, true); if (t == null) { e.setCancelled(true); return; }
        if (!f.modo) e.viewers().removeIf(v -> v instanceof Player j && !j.equals(p) && fiches.get(j.getUniqueId()) instanceof Fiche g && g.ignores.contains(u));
        Component debut = f.nom.append(Component.text(" › ", GRIS)), corps = Component.text(t);
        for (var v : e.viewers()) if (v instanceof Player j && !j.equals(p) && fiches.get(j.getUniqueId()) instanceof Fiche g && g.mentions && cite(t, g.pseudo) != null) j.playSound(net.kyori.adventure.sound.Sound.sound(Sound.BLOCK_NOTE_BLOCK_BELL, net.kyori.adventure.sound.Sound.Source.PLAYER, .7f, 1.4f));
        e.renderer((source, nom, message, vue) -> {
            Component c = corps;
            if (vue instanceof Player j && !j.equals(p)) { Pattern m = cite(t, j.getName()); if (m != null) c = c.replaceText(b -> b.match(m).replacement((r, q) -> q.color(OR).decorate(net.kyori.adventure.text.format.TextDecoration.BOLD))); }
            return Component.text().append(debut).append(c.colorIfAbsent(TextColor.color(0xffffff))).build();
        });
    }
    /** Motif du pseudo s'il est écrit en entier dans le texte, sinon null. */
    private static Pattern cite(String t, String pseudo) { Pattern m = Pattern.compile("(?i)(?<![A-Za-z0-9_])@?" + Pattern.quote(pseudo) + "(?![A-Za-z0-9_])"); return m.matcher(t).find() ? m : null; }
    /** Les commandes du jeu qui contourneraient les réglages et la modération. */
    @EventHandler(ignoreCancelled = true) public void commande(PlayerCommandPreprocessEvent e) {
        String k = e.getMessage().substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        if (FERMEES.contains(k) && !e.getPlayer().hasPermission("nuagine.chat.moderer")) { e.setCancelled(true); Textes.non(e.getPlayer(), "Utilise /mp pour écrire à quelqu'un."); }
    }

    // ---------- messages privés ----------
    private void prive(Player p, Player a, String t) {
        if (a.equals(p)) { Textes.non(p, "Tu parles tout seul ?"); return; } Fiche f = fiche(p), g = fiche(a);
        if (!f.modo && (!Reglage.MESSAGES.actif(a) || g.ignores.contains(p.getUniqueId()))) { Textes.non(p, "%s ne reçoit pas tes messages privés.", a.getName()); return; }
        t = controler(p, f, t, false); if (t == null) return; f.reponse = a.getUniqueId(); g.reponse = p.getUniqueId();
        p.sendMessage(Textes.mm("<#d9a8ff>Toi <#c9a0ae>→</#c9a0ae> %s <#c9a0ae>›</#c9a0ae> <white>%s", a.getName(), t));
        a.sendMessage(Textes.mm("<#d9a8ff>%s <#c9a0ae>→</#c9a0ae> toi <#c9a0ae>›</#c9a0ae> <white>%s", p.getName(), t).clickEvent(ClickEvent.suggestCommand("/mp " + p.getName() + " ")).hoverEvent(HoverEvent.showText(Component.text("Clic : répondre", OR))));
        if (Reglage.MENTIONS.actif(a)) a.playSound(a, Sound.BLOCK_NOTE_BLOCK_BELL, .6f, 1.7f);
        getLogger().info("Privé " + p.getName() + " -> " + a.getName() + " : " + t);
    }
    private void ignorer(Player p, String n) {
        OfflinePlayer o = connu(n); if (o == null) { Textes.non(p, "Joueur inconnu."); return; } if (o.getUniqueId().equals(p.getUniqueId())) { Textes.non(p, "Tu ne peux pas t'ignorer toi-même."); return; }
        var l = new LinkedHashSet<>(fiche(p).ignores); boolean ajout = l.add(o.getUniqueId()); if (!ajout) l.remove(o.getUniqueId()); if (l.size() > 100) { Textes.non(p, "Ta liste est pleine."); return; }
        var d = p.getPersistentDataContainer(); if (l.isEmpty()) d.remove(cleIgnores); else d.set(cleIgnores, PersistentDataType.STRING, String.join(",", l.stream().map(UUID::toString).toList())); actualiser(p);
        Textes.ok(p, ajout ? "Tu ne vois plus les messages de %s. Refais la commande pour annuler." : "Tu vois à nouveau les messages de %s.", nom(o, n));
    }

    // ---------- commandes ----------
    private static OfflinePlayer connu(String n) { Player p = Bukkit.getPlayerExact(n); return p != null ? p : Bukkit.getOfflinePlayerIfCached(n); }
    private static String nom(OfflinePlayer o, String n) { return o.getName() == null ? n : o.getName(); }
    private static Player visible(CommandSender s, String n) { Player a = Bukkit.getPlayerExact(n); return a == null || s instanceof Player p && !p.canSee(a) ? null : a; }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        String reste = a.length > 1 ? String.join(" ", Arrays.copyOfRange(a, 1, a.length)) : "";
        switch (c.getName()) {
            case "mp" -> { if (!(s instanceof Player p)) { s.sendMessage("Commande réservée aux joueurs."); return true; } if (reste.isBlank()) { Textes.non(p, "Écris : /mp [joueur] [message]"); return true; } Player j = visible(p, a[0]); if (j == null) Textes.non(p, "Ce joueur n'est pas en ligne."); else prive(p, j, reste); }
            case "r" -> { if (!(s instanceof Player p)) return true; if (a.length == 0) { Textes.non(p, "Écris : /r [message]"); return true; } UUID u = fiche(p).reponse; Player j = u == null ? null : Bukkit.getPlayer(u); if (j == null || !p.canSee(j)) Textes.non(p, "Personne à qui répondre."); else prive(p, j, String.join(" ", a)); }
            case "ignorer" -> { if (s instanceof Player p) { if (a.length == 0) Textes.non(p, "Écris : /ignorer [joueur]"); else ignorer(p, a[0]); } }
            case "regles" -> regles.montrer(s);
            case "titre" -> { if (s instanceof Player p) { titres.commande(p, a); actualiser(p); } else s.sendMessage("Commande réservée aux joueurs."); }
            case "grade" -> grade(s, a);
            case "muet" -> muet(s, a);
            case "exclure" -> exclure(s, a);
            case "bannir" -> bannir(s, a);
            case "debannir" -> debannir(s, a);
            case "parole" -> { OfflinePlayer o = a.length == 0 ? null : connu(a[0]); if (o == null) Textes.non(s, "Joueur inconnu."); else if (simple(s) && grades.muetParEquipe(o.getUniqueId())) Textes.non(s, DECIDE); else if (!grades.parler(o.getUniqueId())) Textes.non(s, "Ce joueur n'est pas muet."); else { if (o instanceof Player j) { actualiser(j); Textes.ok(j, "Tu peux à nouveau écrire."); } Textes.ok(s, "%s peut à nouveau écrire.", nom(o, a[0])); } }
            case "chat" -> {
                switch (a.length == 0 ? "" : a[0]) {
                    case "vider" -> { Component v = Component.text("\n".repeat(100)); for (Player j : Bukkit.getOnlinePlayers()) { j.sendMessage(v); Textes.ok(j, "Le chat a été vidé."); } }
                    case "pause" -> { pause = !pause; for (Player j : Bukkit.getOnlinePlayers()) Textes.ok(j, pause ? "Le chat est en pause." : "Le chat est rouvert."); if (!(s instanceof Player)) Textes.ok(s, pause ? "Le chat est en pause." : "Le chat est rouvert."); }
                    case "recharger" -> { charger(); Bukkit.getOnlinePlayers().forEach(this::accueillir); Textes.ok(s, "Chat et grades rechargés."); }
                    default -> Textes.non(s, "Écris : /chat vider, /chat pause ou /chat recharger");
                }
            }
        }
        return true;
    }
    private void grade(CommandSender s, String[] a) {
        if (a.length > 0 && s.hasPermission("nuagine.grades.admin")) {
            boolean d = a[0].equals("donner"); if (!d && !a[0].equals("retirer") || a.length < (d ? 3 : 2)) { Textes.non(s, "Écris : /grade donner [joueur] [grade] ou /grade retirer [joueur]"); return; }
            OfflinePlayer o = connu(a[1]); if (o == null) { Textes.non(s, "Joueur inconnu : il doit être venu au moins une fois."); return; } Grade g = d ? grades.par(a[2]) : null;
            if (d && g == null) { Textes.non(s, "Grade inconnu. Choix : %s", String.join(", ", grades.tous().stream().map(Grade::cle).toList())); return; }
            grades.changer(o.getUniqueId(), g); getLogger().info(s.getName() + " : grade de " + nom(o, a[1]) + " = " + (g == null ? "aucun" : g.cle())); Textes.ok(s, d ? "%s a maintenant le grade %s." : "%s n'a plus de grade particulier.", nom(o, a[1]), d ? g.texte() : "");
            if (o instanceof Player j) { actualiser(j); if (d && j != s) Textes.ok(j, "Tu as maintenant le grade %s.", g.texte()); } return;
        }
        if (!(s instanceof Player p)) { Textes.non(s, "Écris : /grade donner [joueur] [grade] ou /grade retirer [joueur]"); return; }
        int n = niveau(p.getUniqueId()); String x = grades.suivant(Math.max(n, 0)); Textes.ok(p, "Ton grade : %s.", grade(p).texte()); if (x != null) Textes.ok(p, "Prochain grade d'île : %s.", x);
    }
    private static final String DECIDE = "C'est une décision de l'équipe : tu ne peux pas la changer.", PAR = "Modérateur ";
    /** Vrai pour un modérateur : ni opérateur, ni Fondateur, ni Admin, ni console. */
    private boolean simple(CommandSender s) { if (!(s instanceof Player p) || p.isOp()) return false; Grade g = grades.donne(p.getUniqueId()); return g == null || !EQUIPE.contains(g.cle()); }
    /** Vrai si un simple modérateur a posé ce bannissement : l'auteur est alors écrit « Modérateur X », ce que le jeu n'écrit jamais lui-même. */
    private static boolean parModo(BanEntry<PlayerProfile> b) { return b.getSource() != null && b.getSource().startsWith(PAR); }
    /** Joueur visé par une sanction, ou null avec un message. Seuls un opérateur et la console peuvent viser l'équipe ou un opérateur. */
    private OfflinePlayer cible(CommandSender s, String n) {
        OfflinePlayer o = connu(n); if (o == null) { Textes.non(s, "Joueur inconnu."); return null; } Grade g = grades.donne(o.getUniqueId());
        if (s instanceof Player && !s.isOp() && (o.isOp() || g != null && (EQUIPE.contains(g.cle()) || g.permissions().contains("nuagine.chat.moderer")))) { Textes.non(s, "Tu ne peux pas sanctionner un membre de l'équipe."); return null; }
        return o;
    }
    private void exclure(CommandSender s, String[] a) {
        if (a.length == 0) { Textes.non(s, "Écris : /exclure [joueur] [raison]"); return; } OfflinePlayer o = cible(s, a[0]); if (o == null) return;
        if (!(o instanceof Player j)) { Textes.non(s, "Ce joueur n'est pas en ligne."); return; } String r = String.join(" ", Arrays.copyOfRange(a, 1, a.length));
        j.kick(Textes.mm("<#ff9fc0>Tu as été exclu de Yunori.</#ff9fc0>\n%s", r)); getLogger().info(s.getName() + " exclut " + j.getName() + " " + r); Textes.ok(s, "%s est exclu.", j.getName());
    }
    private void bannir(CommandSender s, String[] a) {
        if (a.length == 0) { Textes.non(s, "Écris : /bannir [joueur] [10m, 2h ou 7j] [raison]. Sans durée : pour toujours."); return; } OfflinePlayer o = cible(s, a[0]); if (o == null) return;
        if (simple(s)) for (var b : bannis()) if (o.getUniqueId().equals(b.getBanTarget().getId()) && !parModo(b)) { Textes.non(s, DECIDE); return; }      // sinon 10 minutes remplaceraient « pour toujours »
        long d = a.length < 2 ? 0 : temps(a[1]); String r = String.join(" ", Arrays.copyOfRange(a, d > 0 ? 2 : 1, a.length)), fin = d > 0 ? " pendant " + Duree.de(d) : " pour toujours";
        if (o instanceof Player j) j.kick(Textes.mm("<#ff9fc0>Tu es banni de Yunori%s.</#ff9fc0>\n%s", fin, r));      // avant ban(), qui l'éjecterait sans notre message
        o.ban(r.isBlank() ? "Règles non respectées" : r, d > 0 ? java.time.Duration.ofMillis(d) : null, (simple(s) ? PAR : "") + s.getName());
        getLogger().info(s.getName() + " bannit " + nom(o, a[0]) + fin + " " + r); Textes.ok(s, "%s est banni%s.", nom(o, a[0]), fin);
    }
    private static List<BanEntry<PlayerProfile>> bannis() { BanList<PlayerProfile> l = Bukkit.getBanList(BanListType.PROFILE); return l.<BanEntry<PlayerProfile>>getEntries().stream().filter(b -> b.getBanTarget().getName() != null).toList(); }
    private void debannir(CommandSender s, String[] a) {
        if (a.length == 0) { Textes.non(s, "Écris : /debannir [joueur]"); return; } BanList<PlayerProfile> l = Bukkit.getBanList(BanListType.PROFILE);
        for (var e : bannis()) if (e.getBanTarget().getName().equalsIgnoreCase(a[0])) {
            if (simple(s) && !parModo(e)) { Textes.non(s, DECIDE); return; }
            PlayerProfile b = e.getBanTarget(); l.pardon(b); getLogger().info(s.getName() + " débannit " + b.getName()); Textes.ok(s, "%s peut revenir.", b.getName()); return; }
        Textes.non(s, "Ce joueur n'est pas banni.");
    }
    private void muet(CommandSender s, String[] a) {
        long d = a.length < 2 ? 0 : temps(a[1]); if (d <= 0) { Textes.non(s, "Écris : /muet [joueur] [10m, 2h ou 1j] [raison]"); return; }
        OfflinePlayer o = cible(s, a[0]); if (o == null) return;
        if (simple(s) && grades.muetParEquipe(o.getUniqueId())) { Textes.non(s, DECIDE); return; }
        String r = String.join(" ", Arrays.copyOfRange(a, 2, a.length)); grades.muet(o.getUniqueId(), System.currentTimeMillis() + d, r, simple(s)); getLogger().info(s.getName() + " rend muet " + nom(o, a[0]) + " " + a[1] + " " + r);
        if (o instanceof Player j) { actualiser(j); Textes.non(j, "Tu ne peux plus écrire pendant %s.%s", Duree.de(d), r.isBlank() ? "" : " Raison : " + r); } Textes.ok(s, "%s est muet pendant %s.", nom(o, a[0]), Duree.de(d));
    }
    private static long temps(String t) { if (!t.matches("[0-9]{1,4}[mhj]")) return 0; return Long.parseLong(t.substring(0, t.length() - 1)) * switch (t.charAt(t.length() - 1)) { case 'm' -> 60_000L; case 'h' -> 3_600_000L; default -> 86_400_000L; }; }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        var o = new ArrayList<String>(); String k = c.getName(); boolean ad = s.hasPermission("nuagine.grades.admin"), joueur = k.equals("grade") ? ad && a.length == 2 : a.length == 1 && !k.equals("r") && !k.equals("regles") && !k.equals("titre") && !k.equals("chat") && !k.equals("debannir");
        if (joueur) for (Player p : Bukkit.getOnlinePlayers()) if (!(s instanceof Player j) || j.canSee(p)) o.add(p.getName());
        if (k.equals("grade") && ad && a.length == 1) o.addAll(List.of("donner", "retirer")); if (k.equals("grade") && ad && a.length == 3 && a[0].equals("donner")) for (Grade g : grades.tous()) o.add(g.cle());
        if (k.equals("titre") && a.length == 1 && s instanceof Player j) o.addAll(titres.cles(j));
        if (k.equals("debannir") && a.length == 1) for (var b : bannis()) o.add(b.getBanTarget().getName());
        if ((k.equals("muet") || k.equals("bannir")) && a.length == 2) o.addAll(List.of("10m", "1h", "1j")); if (k.equals("chat") && a.length == 1) o.addAll(List.of("vider", "pause", "recharger"));
        String d = a[a.length - 1].toLowerCase(Locale.ROOT); o.removeIf(x -> !x.toLowerCase(Locale.ROOT).startsWith(d)); return o;
    }
}
