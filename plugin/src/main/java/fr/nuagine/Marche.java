package fr.nuagine;

import com.google.gson.Gson;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

/** Marché entre joueurs. Un objet en vente n'est plus dans aucun inventaire : il vit ici jusqu'à sa vente ou son retour. « attente » : pas encore dans la base, visible du vendeur seul. */
final class Marche implements Listener {
    static final class Offre { int id; UUID vendeur; String nom, objet; long prix, fin; transient ItemStack it; transient Point.Entree attente; boolean finie() { return System.currentTimeMillis() >= fin; } }
    /** Objet que le joueur prépare à la vente : il reste dans son inventaire jusqu'à la validation. */
    record Mise(int place, ItemStack it, long prix) {}
    enum Tri { RECENTS("les plus récents"), PRIX("les moins chers"), CHERS("les plus chers"); final String nom; Tri(String n) { nom = n; } }

    private final Nuagine pl; private final Gson gson = new Gson(); private final Map<Integer, Offre> offres = new LinkedHashMap<>(); private int prochain = 1;
    final Map<UUID, Tri> tri = new HashMap<>(); private final Map<UUID, Mise> saisie = new ConcurrentHashMap<>();

    Marche(Nuagine pl) throws SQLException {
        this.pl = pl;
        try (Statement s = pl.iles.db.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS marche(id INTEGER PRIMARY KEY, json TEXT NOT NULL)");
            try (ResultSet r = s.executeQuery("SELECT id,json FROM marche ORDER BY id")) {
                while (r.next()) {
                    prochain = Math.max(prochain, r.getInt(1) + 1);
                    try { Offre o = gson.fromJson(r.getString(2), Offre.class); o.it = ItemStack.deserializeBytes(Base64.getDecoder().decode(o.objet)); offres.put(o.id, o); }
                    catch (Exception e) { pl.getLogger().warning("Marché : objet n° " + r.getInt(1) + " illisible, gardé dans la base sans être affiché."); }
                }
            }
        }
    }
    List<Offre> enVente() { var l = new ArrayList<Offre>(); for (Offre o : offres.values()) if (!o.finie() && o.attente == null) l.add(o); return l; }
    List<Offre> triees(UUID u) {
        var l = enVente(); switch (tri.getOrDefault(u, Tri.RECENTS)) { case PRIX -> l.sort(Comparator.comparingLong(o -> o.prix)); case CHERS -> l.sort(Comparator.comparingLong((Offre o) -> o.prix).reversed()); default -> Collections.reverse(l); }
        return l;
    }
    List<Offre> de(UUID u) { var l = new ArrayList<Offre>(); for (Offre o : offres.values()) if (o.vendeur.equals(u)) l.add(o); return l; }
    static Component nom(ItemStack i) { return i.effectiveName().hoverEvent(null).clickEvent(null); }

    private static final NamespacedKey LIE = new NamespacedKey("nuagine", "lie");
    /** Vrai si l'objet porte la marque « nuagine:lie », ou s'il en contient un (boîte, sac, arbalète chargée...). */
    static boolean lie(ItemStack i) {
        if (i == null || i.isEmpty()) return false; if (i.getPersistentDataContainer().has(LIE)) return true;
        var l = new ArrayList<ItemStack>(); var c = i.getData(DataComponentTypes.CONTAINER); if (c != null) l.addAll(c.contents());
        var s = i.getData(DataComponentTypes.BUNDLE_CONTENTS); if (s != null) l.addAll(s.contents()); var a = i.getData(DataComponentTypes.CHARGED_PROJECTILES); if (a != null) l.addAll(a.projectiles());
        return l.stream().anyMatch(Marche::lie);
    }
    static boolean refuser(Player p, ItemStack i) { if (!lie(i)) return false; Msg.non(p, i.getPersistentDataContainer().has(LIE) ? "Cet objet est lié à toi." : "Il y a dedans un objet lié à toi."); return true; }

    boolean vendre(Player p, Mise m) {
        if (!Economie.permis(p)) return false; UUID u = p.getUniqueId(); ItemStack i = p.getInventory().getItem(m.place);
        if (m.it.isEmpty()) { Msg.non(p, "Prends d'abord un objet en main."); return false; }
        if (i == null || !i.equals(m.it)) { Msg.non(p, "Cet objet a changé de place, choisis-le de nouveau."); return false; }
        if (refuser(p, i)) return false;
        if (m.prix < 1) { Msg.non(p, "Ce prix n'est pas valable."); return false; }
        if (de(u).size() >= pl.cfg("marche.ventes-max")) { Msg.non(p, "Tu as déjà %s objets au marché. Récupère-en un d'abord.", de(u).size()); return false; }
        Offre o = new Offre(); o.id = prochain++; o.vendeur = u; o.nom = p.getName(); o.prix = m.prix; o.fin = System.currentTimeMillis() + pl.cfg("marche.duree") * 3_600_000L; o.it = i.clone();
        try { o.objet = Base64.getEncoder().encodeToString(o.it.serializeAsBytes()); } catch (Exception e) { Msg.non(p, "Cet objet ne peut pas être vendu."); return false; }
        p.getInventory().setItem(m.place, null); offres.put(o.id, o); o.attente = pl.point.ensuite(ajouter(o), () -> o.attente = null);
        Msg.ok(p, "En vente dans quelques secondes : %s × %s pour <#ffd9a8>%s</#ffd9a8>.", o.it.getAmount(), nom(o.it), Economie.f(o.prix)); return true;
    }
    private String[] ajouter(Offre o) { return new String[]{"INSERT OR REPLACE INTO marche(id,json) VALUES(?,?)", "" + o.id, gson.toJson(o)}; }
    private static String[] effacer(Offre o) { return new String[]{"DELETE FROM marche WHERE id=?", "" + o.id}; }

    void acheter(Player p, int id) {
        Offre o = offres.get(id); UUID u = p.getUniqueId(); if (!Economie.permis(p)) return;
        if (o == null || o.finie() || o.attente != null) { Msg.non(p, "Cet objet n'est plus en vente."); return; }
        if (o.vendeur.equals(u)) { Msg.non(p, "C'est ta propre vente."); return; }
        if (Economie.place(p, o.it) < o.it.getAmount()) { Msg.non(p, "Ton inventaire est trop plein."); return; }
        long recu = o.prix - o.prix * Math.clamp(pl.cfg("marche.taxe"), 0, 100) / 100;
        if (!pl.eco.disponible(u, o.prix)) { pl.eco.refuser(p, o.prix); return; }
        if (!pl.eco.transferer(u, o.vendeur, o.prix, recu, true, ok -> livrer(p, o, recu, ok), effacer(o))) { Msg.non(p, "Achat impossible."); return; }
        offres.remove(id);                    // plus personne ne peut l'acheter ; l'objet est donné une fois l'écriture confirmée
    }
    private void livrer(Player acheteur, Offre o, long recu, boolean ok) {
        if (!ok) { offres.put(o.id, o); Msg.non(acheteur, "Achat impossible pour l'instant, tes pétales sont rendus."); return; }
        Player p = Bukkit.getPlayer(acheteur.getUniqueId()); if (p == null) { garder(o, acheteur); return; }
        Economie.ranger(p, o.it.clone()); pl.point.demander(); pl.getLogger().info("Marché : " + p.getName() + " achète à " + o.nom + " " + o.it.getAmount() + " x " + o.it.getType() + " pour " + o.prix);
        Msg.ok(p, "Acheté : %s × %s pour <#ffd9a8>%s</#ffd9a8>.", o.it.getAmount(), nom(o.it), Economie.f(o.prix)); p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .4f, 1.2f);
        Player v = Bukkit.getPlayer(o.vendeur); if (v != null) { Msg.ok(v, "%s a acheté %s × %s : <#ffd9a8>+%s</#ffd9a8>", p.getName(), o.it.getAmount(), nom(o.it), Economie.f(recu)); v.playSound(v, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .6f, 1.4f); }
    }
    /** L'acheteur est parti pendant l'écriture : l'objet l'attend dans ses ventes, à récupérer. */
    private void garder(Offre o, Player p) { var n = new Offre(); n.id = prochain++; n.vendeur = p.getUniqueId(); n.nom = p.getName(); n.objet = o.objet; n.prix = o.prix; n.it = o.it; offres.put(n.id, n); pl.iles.ensemble(List.<String[]>of(ajouter(n))); }
    /** À la connexion : vente expirée, ou achat arrivé après le départ du joueur. */
    void prevenir(Player p) {
        long n = de(p.getUniqueId()).stream().filter(Offre::finie).count(); if (n == 0) return;
        Msg.ok(p, (n == 1 ? "Un objet t'attend" : n + " objets t'attendent") + " dans Mes ventes. <click:run_command:'/marche'><#8fdc7a><b>[Ouvrir le marché]</b></#8fdc7a></click>");
    }
    void reprendre(Player p, int id) {
        Offre o = offres.get(id); if (o == null || !o.vendeur.equals(p.getUniqueId())) { Msg.non(p, "Cet objet vient d'être vendu."); return; }
        if (Economie.place(p, o.it) < o.it.getAmount()) { Msg.non(p, "Ton inventaire est trop plein."); return; }
        if (o.attente != null) { if (!pl.point.retirer(o.attente)) { Msg.non(p, "Ta vente s'enregistre, réessaie dans quelques secondes."); return; } offres.remove(id); rendre(p, o); return; }
        offres.remove(id); pl.iles.ensemble(List.<String[]>of(effacer(o)), ok -> {
            Player j = Bukkit.getPlayer(o.vendeur); if (ok && j != null) { rendre(j, o); return; }
            offres.put(id, o); if (ok) pl.iles.ensemble(List.<String[]>of(ajouter(o))); else Msg.non(p, "Reprise impossible pour l'instant.");
        });
    }
    private void rendre(Player p, Offre o) { Economie.ranger(p, o.it.clone()); pl.point.demander(); Msg.ok(p, "Repris : %s × %s.", o.it.getAmount(), nom(o.it)); }

    // ---------- prix écrit dans le chat ----------
    void demander(Player p, Mise m) {
        p.closeInventory(); saisie.put(p.getUniqueId(), m); Msg.ok(p, "Écris le prix du lot dans le chat, ou <#ffd9a8>non</#ffd9a8> pour annuler.");
        Bukkit.getScheduler().runTaskLater(pl, () -> { if (saisie.remove(p.getUniqueId(), m) && p.isOnline()) Msg.non(p, "Temps écoulé, vente annulée."); }, 1200);
    }
    @EventHandler(priority = EventPriority.LOWEST) public void ecrire(AsyncChatEvent e) {
        Player p = e.getPlayer(); Mise m = saisie.remove(p.getUniqueId()); if (m == null) return; e.setCancelled(true);
        String t = PlainTextComponentSerializer.plainText().serialize(e.message()).trim();
        Bukkit.getScheduler().runTask(pl, () -> { if (!p.isOnline()) return; long n = Economie.lire(t); if (n < 1) Msg.non(p, t.equalsIgnoreCase("non") ? "Vente annulée." : "Ce prix n'est pas valable."); MenusEco.mise(pl, p, n < 1 ? m : new Mise(m.place, m.it, n)); });
    }
    @EventHandler public void depart(PlayerQuitEvent e) { saisie.remove(e.getPlayer().getUniqueId()); tri.remove(e.getPlayer().getUniqueId()); }
}
