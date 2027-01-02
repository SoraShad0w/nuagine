package fr.nuagine;

import fr.nuagine.api.*;
import java.sql.*;
import java.util.*;
import java.util.function.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** L'API côté Nuagine, et ce que les autres plugins y ont branché. */
final class Service implements Api {
    /** Boutons qui ont une place dessinée dans un menu. */
    private static final Set<String> PLACES = Set.of("quetes", "metiers", "classement", "cadeau", "reglages", "nuage", "niveau", "ameliorer", "ambiance");
    private record Ajout<T>(Plugin de, T quoi) {}
    private final Nuagine pl;
    private final Map<String, Ajout<Bouton>> boutons = new LinkedHashMap<>();
    private final Map<String, Ajout<BiConsumer<Player, String[]>>> commandes = new LinkedHashMap<>();
    private final Map<String, Ajout<ToIntFunction<UUID>>> valeurs = new HashMap<>();
    private final Map<String, Map<String, String>> donnees = new HashMap<>();

    Service(Nuagine pl) throws SQLException {
        this.pl = pl;
        try (Statement s = pl.iles.db.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS donnees(espace TEXT NOT NULL, cle TEXT NOT NULL, json TEXT NOT NULL, PRIMARY KEY(espace,cle))");
            try (ResultSet r = s.executeQuery("SELECT espace,cle,json FROM donnees")) { while (r.next()) donnees.computeIfAbsent(r.getString(1), k -> new HashMap<>()).put(r.getString(2), r.getString(3)); }
        }
        fournir(pl, "NIVEAU", u -> { Ile i = pl.iles.de(u); return i == null ? 0 : i.niveau; });
    }

    // ---------- branchements ----------
    private static <T> T actif(Ajout<T> a) { return a != null && a.de.isEnabled() ? a.quoi : null; }
    private <T> void ajouter(Map<String, Ajout<T>> m, Plugin de, String cle, T quoi) {
        var a = m.get(cle); if (a != null && a.de != de && a.de.isEnabled()) { pl.getLogger().warning(de.getName() + " voulait ajouter « " + cle + " », déjà pris par " + a.de.getName() + "."); return; } m.put(cle, new Ajout<>(de, quoi));
    }
    Bouton bouton(String cle) { return actif(boutons.get(cle)); }
    /** Le Grand Nuage : son propre bouton s'il en a branché un, sinon sa commande. */
    Bouton nuage() {
        Bouton b = bouton("nuage"); return b != null || !Bukkit.getPluginManager().isPluginEnabled("NuagineNuage") ? b : new Bouton("Grand Nuage", Material.PINK_WOOL, p -> List.of("Faites grandir le nuage ensemble.", Textes.CLIC + "ouvrir"), p -> p.performCommand("nuage"));
    }
    /** Boutons sans place dessinée. */
    List<Bouton> activites() { var l = new ArrayList<Bouton>(); boutons.forEach((k, v) -> { if (!PLACES.contains(k) && actif(v) != null) l.add(v.quoi); }); return l; }
    BiConsumer<Player, String[]> commande(String nom) { return actif(commandes.get(nom)); }
    List<String> commandes() { var l = new ArrayList<String>(); commandes.forEach((k, v) -> { if (actif(v) != null) l.add(k); }); return l; }
    @Override public void brancher(Plugin de, String cle, Bouton b) { ajouter(boutons, de, cle, b); }
    @Override public void commandeIle(Plugin de, String nom, BiConsumer<Player, String[]> a) { if (Commandes.SOUS.contains(nom)) throw new IllegalArgumentException("/ile " + nom + " existe déjà"); ajouter(commandes, de, nom, a); }
    @Override public void fournir(Plugin de, String type, ToIntFunction<UUID> v) { ajouter(valeurs, de, type, v); }
    @Override public OptionalInt valeur(UUID u, String type) { var f = actif(valeurs.get(type)); return f == null ? OptionalInt.empty() : OptionalInt.of(f.applyAsInt(u)); }
    private final Map<String, Ajout<Ameliorations>> ameliorations = new HashMap<>();
    @Override public void fournirAmeliorations(Plugin de, Ameliorations a) { ajouter(ameliorations, de, "ameliorations", a); }
    @Override public Optional<Ameliorations> ameliorations() { return Optional.ofNullable(actif(ameliorations.get("ameliorations"))); }
    @Override public void action(Player p, String type, int n) { pl.actions.signaler(p, type, n, null); }
    @Override public boolean pose(org.bukkit.block.Block b) { return b.getWorld() == pl.monde && pl.actions.pose(b); }

    // ---------- îles ----------
    IleInfo vue(Ile i) { return i == null ? null : new Vue(pl, i); }
    private record Vue(Nuagine pl, Ile i) implements IleInfo {
        public int id() { return i.id; } public UUID chef() { return i.chef; } public String nomChef() { return i.nomChef; } public List<UUID> joueurs() { return i.tous(); }
        public boolean estMembre(UUID u) { return i.estMembre(u); } public boolean ouverte() { return i.ouverte; } public boolean prete() { return !i.enConstruction; } public boolean existe() { return pl.iles.existe(i); }
        public int centreX() { return i.x; } public int centreZ() { return i.z; } public int taille() { return i.taille; } public int membresMax() { return pl.iles.membresMax(i); } public int niveau() { return i.niveau; }
        public void agrandir(int t) { t = Math.min(t, pl.cfg("ile.taille-max")); if (t <= i.taille || !existe()) return; i.taille = t; pl.iles.sauver(i); }
        public void membresMax(int n) { if (n == i.membresMax || !existe()) return; i.membresMax = n; pl.iles.sauver(i); }
        public void niveau(int n) { if (n == i.niveau || !existe()) return; i.niveau = n; pl.iles.sauver(i); for (UUID u : i.tous()) { Player j = Bukkit.getPlayer(u); if (j != null) pl.actions.signaler(j, "NIVEAU", 1, null); } }
        public void annoncer(String s, Object... a) { pl.iles.annoncer(i, s, a); }
    }
    @Override public World monde() { return pl.monde; }
    @Override public Location spawn() { return pl.spawn.clone(); }
    @Override public IleInfo ile(UUID u) { return vue(pl.iles.de(u)); }
    @Override public IleInfo ileEn(Location l) { return vue(pl.iles.a(l)); }
    @Override public IleInfo ileParId(int id) { return vue(pl.iles.parId(id)); }
    @Override public List<IleInfo> iles() { return pl.iles.toutes().stream().map(this::vue).toList(); }
    @Override public void visiter(Player p, IleInfo i) { Menus.visiter(pl, p, i == null ? null : pl.iles.parId(i.id())); }

    // ---------- pétales et données ----------
    @Override public long solde(UUID u) { return pl.eco.solde(u); }
    @Override public boolean depenser(UUID u, long n, Ecriture... l) { return pl.eco.depenser(u, n, sql(l)); }
    @Override public void gagner(UUID u, long n, Ecriture... l) { if (n < 0) throw new IllegalArgumentException("montant négatif"); pl.eco.gagner(u, n, sql(l)); }
    @Override public boolean depenser(UUID u, long n, Consumer<Boolean> fin, Ecriture... l) { return pl.eco.depenser(u, n, sql(l), Objects.requireNonNull(fin)); }
    @Override public boolean gagnerContreObjets(UUID u, long n, Ecriture... l) { return pl.eco.gagnerContre(u, n, sql(l), null); }
    @Override public boolean gagnerContreObjets(UUID u, long n, Runnable confirme, Ecriture... l) { return pl.eco.gagnerContre(u, n, sql(l), confirme); }
    @Override public void auPoint(Plugin de, Supplier<Runnable> figer) { pl.point.brancher(de, figer); }
    @Override public void demanderPoint() { pl.point.demander(); }
    @Override public void ranger(Player p, ItemStack o) { Economie.ranger(p, o); }
    private static List<String[]> sql(Ecriture... l) {
        var r = new ArrayList<String[]>();
        for (Ecriture e : l) r.add(e.json() == null ? new String[]{"DELETE FROM donnees WHERE espace=? AND cle=?", e.espace(), e.cle()} : new String[]{"INSERT OR REPLACE INTO donnees(espace,cle,json) VALUES(?,?,?)", e.espace(), e.cle(), e.json()});
        return r;
    }
    @Override public Donnees donnees(Plugin de) {
        String espace = de.getName(); var lu = Map.copyOf(donnees.getOrDefault(espace, Map.of()));
        return new Donnees() {
            @Override public Map<String, String> tout() { return lu; }
            @Override public Ecriture ligne(String cle, String json) { return new Ecriture(espace, cle, json); }
            @Override public void ecrire(Ecriture... l) { if (l.length > 0) pl.iles.ensemble(sql(l)); }
            @Override public void ecrire(Consumer<Boolean> fin, Ecriture... l) { pl.iles.ensemble(sql(l), Objects.requireNonNull(fin)); }
        };
    }

    // ---------- menus ----------
    @Override public Page page(Player p, Fond f, Nombre... n) { return new Menu(pl, p, f, n); }
    @Override public Page page(Player p, Fond f, Dessin d, Nombre... n) { return new Menu(pl, p, f, d, n); }
    @Override public Fond ouvert(Player p) { return p.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu m ? m.fond : null; }
    @Override public void confirmer(Player p, String nom, String detail, Runnable oui) { Menus.confirmer(pl, p, nom, detail, oui); }
    @Override public void confirmer(Player p, String nom, String detail, Runnable oui, Runnable non) { Menus.confirmer(pl, p, nom, detail, oui, non); }
    @Override public void menu(Player p, String nom) {
        switch (nom) {
            case "principal" -> Menus.principal(pl, p); case "creation" -> Menus.creation(pl, p); case "gestion" -> Menus.gestion(pl, p); case "equipe" -> Menus.equipe(pl, p); case "visites" -> Menus.visites(pl, p, 0);
            case "boutique" -> MenusEco.boutique(pl, p); case "vente" -> MenusEco.vente(pl, p); case "marche" -> MenusEco.marche(pl, p, 0); default -> throw new IllegalArgumentException("menu inconnu : " + nom);
        }
    }
}
