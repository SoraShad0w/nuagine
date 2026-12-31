package fr.nuagine.aventure;

import static fr.nuagine.api.Textes.*;
import com.google.gson.Gson;
import fr.nuagine.api.*;
import io.papermc.paper.command.brigadier.*;
import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.plugin.java.JavaPlugin;

/** L'aventure : histoire, donjon par groupes, Kitsu et récompenses. Choix techniques : aventure/TECHNIQUE.md. */
public final class NuagineAventure extends JavaPlugin {
    static final int TAILLE = 4;
    static final class Groupe { UUID chef; String chapitre; final Set<UUID> membres = new LinkedHashSet<>(); }
    private record Invitation(Groupe g, String de, long fin) {}
    private record Attente(Groupe g, long fin) {}

    Api api; private Donnees donnees; private final Gson gson = new Gson(); private final Map<UUID, Fiche> fiches = new HashMap<>();
    final Map<String, Chapitre> chapitres = new LinkedHashMap<>(); final List<Chapitre.Saison> saisons = Chapitre.saisons(); Monde monde; Partie[] parties = {}; final Map<UUID, Consumer<Player>> clics = new HashMap<>(); private MenuAventure menu; Souvenirs souvenirs; private long heure = -1;
    final Map<UUID, Groupe> groupes = new HashMap<>(); private final Map<UUID, Invitation> invitations = new HashMap<>();
    private final Deque<Groupe> file = new ArrayDeque<>(); private Attente appele; private Scene place; private Kitsu kitsu; private int n;
    private static final Fond FOND = new Fond("nuagine_aventure:aventure", "Aventure", false);

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this); donnees.tout().forEach((k, v) -> fiches.put(UUID.fromString(k), gson.fromJson(v, Fiche.class))); saveDefaultConfig(); getConfig().options().copyDefaults(true);
        for (var s : saisons) for (String id : s.chapitres()) chapitres.put(id, Chapitre.lire(id)); int c = Math.clamp(getConfig().getInt("copies"), 1, 3); parties = new Partie[c]; menu = new MenuAventure(this); souvenirs = new Souvenirs(this); api.fournir(this, "TITRES_AVENTURE", u -> { Fiche f = fiche(u); int b = 0, k = 0; for (Chapitre q : chapitres.values()) { if (f != null && q.secret != null && f.secrets.contains(q.cle(q.secret.id()))) b |= 1 << k; k++; } return b; });      // un bit par chapitre : titre de son passage secret
        getServer().getPluginManager().registerEvents(new Regles(this), this);
        try { monde = new Monde(this, chapitres.values(), c); } catch (Exception e) { getLogger().log(java.util.logging.Level.SEVERE, "Donjon indisponible", e); }
        api.brancher(this, "aventure", new Bouton("Aventure", Material.SPYGLASS, p -> List.of("Un donjon à explorer", "avec Kitsu, seul ou à quatre.", CLIC + "ouvrir"), menu::ouvrir));
        registerCommand("aventure", "L'aventure et ses donjons", List.of("donjon"), new Commande());
        getServer().getScheduler().runTaskTimer(this, this::tick, 1, 1);
    }
    @Override public void onDisable() { for (Partie p : parties) if (p != null) p.fermer(); if (place != null) place.vider(); }

    private void tick() {
        n++; for (Partie p : parties) if (p != null) proteger(p, p::tick); if (kitsu != null) kitsu.tick(); if (n % 20 != 0) return;
        // la ronde : personne ne reste dans ce monde sans partie en cours
        if (monde != null) for (Player p : monde.w.getPlayers()) { Partie g = partie(p); if ((g == null || g.suivis.get(p.getUniqueId()).parti >= 0) && !p.hasPermission("nuagine.admin")) auSpawn(p); }
        aube(); poserKitsu(); invitations.values().removeIf(i -> i.fin < System.currentTimeMillis()); if (appele != null && appele.fin < System.currentTimeMillis()) { prevenir(appele.g, "Ton tour est passé."); appele = null; } appeler();
    }
    /** Une erreur ferme cette partie sans toucher aux autres. Tout ce qui fait avancer une partie passe par ici : tours, clics, arrivées. */
    void proteger(Partie p, Runnable r) {
        if (p == null) { r.run(); return; }
        try { r.run(); } catch (RuntimeException e) {
            getLogger().log(java.util.logging.Level.SEVERE, "Donjon " + p.c.id + ", copie " + (p.copie + 1) + " fermé après une erreur", e); for (UUID u : p.suivis.keySet()) { Player j = Bukkit.getPlayer(u); if (j != null) non(j, "Le donjon a eu un souci et s'est refermé. Tu repartiras de ta dernière salle."); }
            try { p.fermer(); } catch (RuntimeException f) { if (parties[p.copie] == p) finie(p); }
        }
    }
    /** Au lever du soleil, chacun entend doucement les cloches qu'il a réveillées, au spawn et sur son île. */
    private void aube() {
        long t = api.monde().getTime(), avant = heure; heure = t; if (avant < 0 || !(avant < 23000 && (t >= 23000 || t < avant))) return; int k = 0;
        for (Chapitre c : chapitres.values()) if (c.aube != null) getServer().getScheduler().runTaskLater(this, () -> { for (Player p : api.monde().getPlayers()) if (fiche(p).finis.contains(c.id)) { p.playSound(p, Sound.BLOCK_BELL_RESONATE, SoundCategory.AMBIENT, .5f, c.aube.note()); p.playSound(p, Sound.BLOCK_BELL_USE, SoundCategory.AMBIENT, .25f, c.aube.note()); } }, 1 + 50L * k++);
    }
    /** Kitsu au spawn : reposé s'il manque, jamais enregistré dans le monde. */
    private void poserKitsu() {
        var l = getConfig().getDoubleList("kitsu.position"); World w = api.monde(); if (l.size() != 3) return; Location o = new Location(w, l.get(0), l.get(1), l.get(2), (float) getConfig().getDouble("kitsu.regard"), 0);
        if (!w.isChunkLoaded(o.getBlockX() >> 4, o.getBlockZ() >> 4) || !o.getChunk().isEntitiesLoaded()) return; if (kitsu != null && kitsu.entier()) return;
        if (!o.clone().subtract(0, 1, 0).getBlock().isSolid() || !o.getBlock().isPassable()) return;      // pas de sol ici : le spawn n'a pas encore sa place
        if (place != null) place.vider(); place = new Scene(this); kitsu = new Kitsu(place, o, p -> { kitsu.joie(); menu.ouvrir(p); }); kitsu.dire(mm("<#ffe9dc>Tu entends ? Moi non plus.")); Bukkit.getOnlinePlayers().forEach(place::voir);
    }

    // ---------- joueurs ----------
    boolean pack(Player p) { return api.page(p, FOND).illustre(); }
    void auSpawn(Player p) { p.teleportAsync(api.spawn()); }
    Partie partie(Player p) { for (Partie g : parties) if (g != null && g.suivis.containsKey(p.getUniqueId())) return g; return null; }
    void sorti(Player p) { Partie g = partie(p); if (g != null) g.absent(p); }
    void parti(Player p) { sorti(p); if (place != null) place.oublier(p); }
    void arrive(Player p) { if (place != null) place.voir(p); Bukkit.getScheduler().runTaskLater(this, () -> {
        if (!p.isOnline()) return; if (partie(p) == null) { Chapitre c = chapitre(p); int k = c.numero(fiche(p).reprises.getOrDefault(c.id, "")); if (k > 0) ok(p, "Le donjon s'est refermé, mais tu peux repartir de : %s. <click:run_command:'/aventure partir'><#8fdc7a><b>[Repartir]</b></#8fdc7a></click>", c.etapes.get(k).nom); }
        else ok(p, "Ton aventure t'attend encore. <click:run_command:'/aventure reprendre'><#8fdc7a><b>[Reprendre]</b></#8fdc7a></click>"); }, 60);
    }

    // ---------- fiches et récompenses ----------
    Fiche fiche(Player p) { return fiches.computeIfAbsent(p.getUniqueId(), k -> new Fiche()).aJour(); }
    /** Celle d'un joueur absent, ou null. */
    Fiche fiche(UUID u) { return fiches.get(u); }
    void enregistrer(Player p) { donnees.ecrire(ligne(p)); }
    private Ecriture ligne(Player p) { return donnees.ligne(p.getUniqueId().toString(), gson.toJson(fiche(p))); }
    /** Où repartir le même jour ; null : depuis le début. */
    void reprise(Player p, Chapitre c, String salle) { var m = fiche(p).reprises; if (Objects.equals(salle, salle == null ? m.remove(c.id) : m.put(c.id, salle))) return; donnees.ecrire(ligne(p)); }
    void secret(Player p, Chapitre c) { if (!fiche(p).secrets.add(c.cle(c.secret.id()))) return; donnees.ecrire(ligne(p)); ok(p, "Passage secret trouvé ! Tu gagnes le titre <#ffd9a8>%s</#ffd9a8>.", c.secret.nom()); p.playSound(p, Sound.UI_TOAST_CHALLENGE_COMPLETE, .6f, 1.5f); }
    /** Points d'une salle, une fois par jour. Notre ligne s'écrit d'abord : une coupure entre les deux peut faire perdre des points, jamais les donner deux fois. */
    boolean payer(Player p, Chapitre c, Chapitre.Salle s) {
        if (!fiche(p).salles.add(c.cle(s.id))) return false; donnees.ecrire(ligne(p)); api.action(p, "AVENTURE", s.points); p.sendMessage(mm(PREFIXE + "%s : réussi. <#ffd9a8>+%s points d'Aventurier</#ffd9a8>", s.nom, s.points)); return true;
    }
    /** Les limites du jour sont communes à tous les chapitres : plus de donjons ne veut pas dire plus de pétales. */
    void recompenser(Player p, Partie g, Partie.Suivi s) {
        if (!g.merite(s)) { non(p, "Tu n'as pas assez participé pour ouvrir le coffre cette fois."); return; }
        Fiche f = fiche(p); var c = getConfig(); long pet = gain(f); int pts = 0; var l = new ArrayList<String>(); boolean jour = f.reussites == 0;
        if (jour && s.souvenir != null && f.souvenirs.add(g.c.cle(s.souvenir.id()))) l.add("le souvenir « " + s.souvenir.nom() + " »");
        if (f.finis.add(g.c.id)) { pet += c.getLong("premiere-fin"); pts += c.getInt("points.premiere-fin"); l.add(g.c.trophee.nom()); }
        if (!s.paye && f.refaits < c.getInt("points.refaire-max")) { f.refaits++; pts += c.getInt("points.refaire"); }
        f.reussites++; f.reprises.remove(g.c.id); f.choix.remove(g.c.id); if (pet > 0) api.gagner(p.getUniqueId(), pet, ligne(p)); else donnees.ecrire(ligne(p));
        if (pts > 0) api.action(p, "AVENTURE", pts); if (jour) api.action(p, "DONJON", 1);      // après notre ligne. DONJON : le plugin Objets donne les matières, dans ses maximums
        if (pet > 0) l.addFirst(petales(pet)); if (pts > 0) l.add(pts + " points d'Aventurier"); ok(p, l.isEmpty() ? "Tu as aidé la cloche à chanter encore. Le coffre se remplit demain." : "Le coffre s'ouvre : <#ffd9a8>%s</#ffd9a8>.", String.join(", ", l)); p.playSound(p, Sound.UI_TOAST_CHALLENGE_COMPLETE, .7f, 1.1f);
        getLogger().info("Donjon " + g.c.id + " réussi : " + p.getName() + ", " + String.join(", ", l));
    }
    long gain(Fiche f) { var l = getConfig().getLongList("petales"); return f.reussites < l.size() ? l.get(f.reussites) : 0; }

    // ---------- chapitres ----------
    boolean ouvert(Player p, Chapitre c) { return fiche(p).finis.containsAll(c.apres); }
    /** Le chapitre choisi par le groupe ; sinon le premier ouvert et pas encore fini. */
    Chapitre chapitre(Player p) {
        Chapitre c = chapitres.get(Objects.requireNonNullElse(groupe(p).chapitre, "")); if (c != null) return c; var l = chapitres.values().stream().filter(x -> ouvert(p, x)).toList(); return l.stream().filter(x -> !fiche(p).finis.contains(x.id)).findFirst().orElse(l.getLast());
    }

    // ---------- groupes ----------
    Groupe groupe(Player p) { return groupes.computeIfAbsent(p.getUniqueId(), u -> { Groupe g = new Groupe(); g.chef = u; g.membres.add(u); return g; }); }
    private void prevenir(Groupe g, String s, Object... a) { for (UUID u : g.membres) { Player p = Bukkit.getPlayer(u); if (p != null) ok(p, s, a); } }
    void inviter(Player p, Player o) {
        Groupe g = groupe(p); if (o == null || o == p) { non(p, "Ce joueur n'est pas là."); return; } if (!g.chef.equals(p.getUniqueId())) { non(p, "Seul le chef du groupe invite."); return; } if (g.membres.size() >= TAILLE) { non(p, "Le groupe est complet."); return; } if (partie(p) != null) { non(p, "Trop tard, l'aventure a commencé."); return; }
        var d = invitations.get(o.getUniqueId()); if (g.membres.contains(o.getUniqueId()) || d != null && d.g == g) { non(p, "%s est déjà prévenu.", o.getName()); return; }
        invitations.put(o.getUniqueId(), new Invitation(g, p.getName(), System.currentTimeMillis() + 60_000)); ok(p, "Invitation envoyée à %s.", o.getName()); ok(o, "%s t'invite dans son groupe d'aventure. <click:run_command:'/aventure accepter'><#8fdc7a><b>[Accepter]</b></#8fdc7a></click>", p.getName()); o.playSound(o, Sound.ENTITY_FOX_AMBIENT, 1, 1.2f);
    }
    private void accepter(Player p) {
        var i = invitations.remove(p.getUniqueId()); if (i == null) { non(p, "Aucune invitation en cours."); return; } if (partie(p) != null) { non(p, "Finis d'abord ton aventure."); return; } if (i.g.membres.size() >= TAILLE || !groupes.containsValue(i.g) || Arrays.stream(parties).anyMatch(g -> g != null && g.suivis.containsKey(i.g.chef))) { non(p, "Ce groupe n'est plus disponible."); return; }
        quitterGroupe(p); i.g.membres.add(p.getUniqueId()); groupes.put(p.getUniqueId(), i.g); prevenir(i.g, "%s rejoint le groupe (%s/%s).", p.getName(), i.g.membres.size(), TAILLE);
    }
    private void quitterGroupe(Player p) { Groupe g = groupes.remove(p.getUniqueId()); if (g == null) return; g.membres.remove(p.getUniqueId()); if (g.membres.isEmpty()) { file.remove(g); if (appele != null && appele.g == g) appele = null; return; } if (g.chef.equals(p.getUniqueId())) g.chef = g.membres.iterator().next(); prevenir(g, "%s quitte le groupe.", p.getName()); }
    void quitter(Player p) { Partie g = partie(p); if (g != null) { boolean la = p.getWorld() == monde.w; g.quitter(p); if (la) auSpawn(p); if (g.suivis.isEmpty()) g.fermer(); return; } if (groupe(p).membres.size() > 1) { quitterGroupe(p); ok(p, "Tu as quitté le groupe."); } else if (file.remove(groupe(p))) ok(p, "Tu n'attends plus."); else non(p, "Tu n'es pas en aventure."); }

    // ---------- partir ----------
    private boolean bientotRedemarre() { LocalTime t = LocalTime.now(ZoneId.of("Europe/Paris")); for (String s : getConfig().getStringList("redemarrages")) try { long d = Math.floorMod(Duration.between(t, LocalTime.parse(s)).toMinutes(), 1440L); if (d < 20) return true; } catch (java.time.format.DateTimeParseException e) { getLogger().warning("config.yml, heure illisible : " + s); } return false; }
    private int libre(Chapitre c) { if (monde != null) for (int i = 0; i < parties.length; i++) if (parties[i] == null && monde.prete(c, i)) return i; return -1; }
    private Chapitre choix(Groupe g) { for (UUID u : g.membres) { Player p = Bukkit.getPlayer(u); if (p != null) return chapitre(p); } return chapitres.values().iterator().next(); }
    void partir(Player p) {
        Partie deja = partie(p); if (deja != null) { reprendre(p); return; } Groupe g = groupe(p); g.membres.removeIf(u -> { if (Bukkit.getPlayer(u) != null) return false; groupes.remove(u); return true; });
        if (!g.chef.equals(p.getUniqueId()) && g.membres.contains(g.chef)) { non(p, "C'est au chef du groupe de lancer l'aventure."); return; } g.chef = p.getUniqueId();
        if (monde == null) { non(p, "Le donjon est fermé pour le moment."); return; } if (bientotRedemarre()) { non(p, "Le serveur redémarre bientôt. Reviens juste après."); return; }
        for (UUID u : g.membres) if (partie(Bukkit.getPlayer(u)) != null) { non(p, "%s est déjà en aventure.", Bukkit.getPlayer(u).getName()); return; }
        Chapitre c = chapitre(p); for (UUID u : g.membres) if (!ouvert(Bukkit.getPlayer(u), c)) { non(p, "%s n'a pas encore ouvert ce chapitre.", Bukkit.getPlayer(u).getName()); return; }
        int i = libre(c); boolean tour = appele != null && appele.g == g; if (i < 0 || !tour && (appele != null || !file.isEmpty())) { if (!file.contains(g)) file.add(g); prevenir(g, "Le donjon est occupé. Place dans la file : %s. Continue à jouer, Kitsu te préviendra.", new ArrayList<>(file).indexOf(g) + 1); return; }
        if (tour) appele = null; var l = g.membres.stream().map(Bukkit::getPlayer).toList(); int debut = l.stream().mapToInt(j -> c.numero(fiche(j).reprises.getOrDefault(c.id, ""))).min().orElse(0);
        Partie q = parties[i] = new Partie(this, c, i, l, debut); prevenir(g, debut > 0 ? "On repart de la dernière lanterne : %s." : "En route : %s.", debut > 0 ? c.etapes.get(debut).nom : c.nom); monde.charger(c, i, () -> proteger(q, q::commencer));
    }
    private void reprendre(Player p) { Partie g = partie(p); if (g == null) { non(p, "Aucune aventure en cours."); return; } if (p.getWorld() == monde.w) { non(p, "Tu y es déjà."); return; } if (g.kitsu == null) { non(p, "Le donjon se prépare, un instant."); return; } g.entrer(p); }
    void finie(Partie p) { parties[p.copie] = null; if (isEnabled()) { monde.liberer(p.c, p.copie); placeLibre(); } }
    void placeLibre() { appeler(); }
    private void appeler() { file.removeIf(g -> g.membres.stream().allMatch(u -> Bukkit.getPlayer(u) == null)); if (appele != null || file.isEmpty() || libre(choix(file.peek())) < 0) return; Groupe g = file.poll(); appele = new Attente(g, System.currentTimeMillis() + 60_000); prevenir(g, "Le donjon est libre ! Le chef a 60 secondes : <click:run_command:'/aventure partir'><#8fdc7a><b>[Partir]</b></#8fdc7a></click>"); }

    // ---------- commande ----------
    @SuppressWarnings("UnstableApiUsage") private final class Commande implements BasicCommand {
        private static final List<String> SOUS = List.of("partir", "inviter", "accepter", "reprendre", "quitter");
        @Override public void execute(CommandSourceStack c, String[] a) {
            var s = c.getSender(); if (a.length > 0 && a[0].equals("essai") && s.hasPermission("nuagine.aventure.admin")) { essai(s, a); return; } if (!(s instanceof Player p)) { s.sendMessage("Commande réservée aux joueurs."); return; }
            switch (a.length == 0 ? "" : a[0].toLowerCase(Locale.ROOT)) { case "partir" -> partir(p); case "inviter" -> { if (a.length < 2) non(p, "Écris /aventure inviter et son nom."); else inviter(p, Bukkit.getPlayerExact(a[1])); } case "accepter" -> accepter(p); case "reprendre" -> reprendre(p); case "quitter", "sortir" -> quitter(p); default -> menu.ouvrir(p); }
        }
        @Override public Collection<String> suggest(CommandSourceStack c, String[] a) { return a.length <= 1 ? SOUS.stream().filter(x -> a.length == 0 || x.startsWith(a[0])).toList() : a.length == 2 && a[0].equals("inviter") ? Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(x -> x.toLowerCase(Locale.ROOT).startsWith(a[1].toLowerCase(Locale.ROOT))).toList() : List.of(); }
        /** Essais : /aventure essai etat|salle joueur [numéro]. */
        private void essai(org.bukkit.command.CommandSender s, String[] a) {
            Player p = a.length > 2 ? Bukkit.getPlayerExact(a[2]) : null; Partie g = p == null ? null : partie(p); if (g == null) { s.sendMessage("essai: aucune partie"); return; }
            if (a[1].equals("salle") && a.length > 3) g.sauter(Integer.parseInt(a[3])); s.sendMessage("essai: joueur=" + p.getName() + " copie=" + g.copie + " chapitre=" + g.c.id + " " + g.etat());
        }
    }
}
