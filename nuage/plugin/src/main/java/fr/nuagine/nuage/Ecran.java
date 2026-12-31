package fr.nuagine.nuage;

import java.util.*;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;

/** Les menus du nuage : don, échoppe, noms. */
final class Ecran implements InventoryHolder {
    private static final String CLIC = "<#ffd9a8>Clic : ";
    final Player p; private final Inventory inv; private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();
    private Ecran(Player p, String titre) { this.p = p; inv = Bukkit.createInventory(this, 54, Component.text(titre, TextColor.color(0x7a3246))); }
    @Override public Inventory getInventory() { return inv; }

    private void poser(int s, ItemStack it, Consumer<ClickType> a, String nom, String... lignes) {
        it.editMeta(m -> {
            m.itemName(net("<#ffb4cf>" + nom)); var l = new ArrayList<Component>(); for (String x : lignes) if (x != null) l.add(net("<#ffffff>" + x));
            m.lore(l); m.addItemFlags(ItemFlag.values());
        });
        inv.setItem(s, it); if (a != null) actions.put(s, a);
    }
    private void poser(int s, Material t, Consumer<ClickType> a, String nom, String... lignes) { poser(s, new ItemStack(t), a, nom, lignes); }
    private static Component net(String s) { return Msg.MM.deserialize(s).decoration(TextDecoration.ITALIC, false); }

    private void bas(NuagineNuage pl, Runnable retour) {
        if (retour != null) poser(45, Material.ARROW, c -> retour.run(), "Retour");
        poser(53, Material.BARRIER, c -> p.closeInventory(), "Fermer");
        p.openInventory(inv);
    }

    static void nuage(NuagineNuage pl, Player p) {
        Etat t = pl.etat; Etat.Donneur d = pl.donneur(p); Ecran m = new Ecran(p, "Le Grand Nuage"); double part = t.total(); boolean fini = t.etape >= Etape.TOUTES.size();
        if (fini) m.poser(4, Material.PINK_WOOL, null, "Le nuage est réveillé", "Tous ses vœux sont exaucés.", "Il en fera bientôt de nouveaux.");
        else {
            Etape e = Etape.TOUTES.get(t.etape);
            m.poser(4, e.icone(), null, "Vœu " + (t.etape + 1) + " : " + e.nom(), "<#ffe9dc><i>« " + e.voeu() + " »", "", "Débloque : <#ffd9a8>" + e.debloque(), pl.double_() ? "<#8fdc7a>Ce week-end, les dons comptent double !" : null);
            for (int i = 0; i < 9; i++) m.poser(9 + i, part * 9 >= i + 1 - 1e-9 ? Material.PINK_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE, null, "Réveil : " + pct(part), "Cadeaux à 25, 50, 75 et 100 %", "pour ceux qui ont donné au moins " + pl.cfg("seuil-cadeau") + " points.");
            for (int i = 0; i < 3; i++) {
                int k = i, vu = t.etape; var r = e.demandes().get(i); int reste = pl.reste(i), ai = pl.compter(p, r);
                m.poser(29 + 2 * i, r.icone(), reste <= 0 ? null : c -> { pl.donner(p, vu, k, c.isRightClick() ? Integer.MAX_VALUE : 16); nuage(pl, p); }, r.nom(),
                    "Rempli à " + pct(t.avance[i]), reste <= 0 ? "<#8fdc7a>C'est complet, merci !" : "Il en faut encore environ <#ffd9a8>" + reste, "Une unité vaut " + r.points() + (r.points() > 1 ? " points" : " point"), reste <= 0 ? null : "Tu en as " + ai,
                    reste <= 0 ? null : "", reste <= 0 ? null : "<#ffd9a8>Clic gauche : en donner 16", reste <= 0 ? null : "<#ffd9a8>Clic droit : donner tout ce que tu peux");
            }
        }
        int seuil = pl.cfg("seuil-cadeau");
        m.poser(46, Material.GHAST_TEAR, c -> echoppe(pl, p), "Échoppe du nuage", "Tu as <#ffd9a8>" + d.gouttes + "</#ffd9a8> goutte(s) de nuage.", CLIC + "les échanger");
        m.poser(48, Material.WRITABLE_BOOK, null, "Tes dons", "Aujourd'hui : " + pl.donDuJour(d) + "/" + pl.cfg("dons-par-jour") + " points", fini ? null : "Pour ce vœu : " + d.points(t.etape) + " points" + (d.points(t.etape) < seuil ? " (cadeaux dès " + seuil + ")" : ""), "En tout : " + d.points + " points");
        m.poser(50, Material.CHERRY_HANGING_SIGN, c -> noms(pl, p, 0), "Tableau des noms", "Ceux qui ont réveillé le nuage.", CLIC + "lire");
        m.poser(52, Material.FEATHER, c -> { p.closeInventory(); pl.aller(p); }, "Aller sur le nuage", CLIC + "partir");
        if (pl.bonus()) m.poser(8, Material.GOLDEN_HOE, null, "Récolte dorée", "Chaque culture mûre donne un peu plus.", "Encore " + pl.dureeBonus() + ".");
        m.bas(pl, null);
    }
    private static String pct(double v) { return (int) Math.floor(Math.min(1, v) * 100 + 1e-9) + " %"; }

    private record Article(Material t, int n, int prix, int etape, String nom) {}
    private static final List<Article> ARTICLES = List.of(
        new Article(Material.PINK_PETALS, 8, 6, 0, "Pétales roses"), new Article(Material.LANTERN, 4, 8, 0, "Lanternes"), new Article(Material.CHERRY_SAPLING, 2, 10, 0, "Pousses de cerisier"),
        new Article(Material.AMETHYST_BLOCK, 4, 12, 0, "Blocs d'améthyste"), new Article(Material.PINK_WOOL, 16, 12, 0, "Laine rose"), new Article(Material.PEARLESCENT_FROGLIGHT, 2, 20, 0, "Lumières nacrées"), new Article(Material.BELL, 1, 40, 0, "Cloche"),
        // Débloqué par le jardin : introuvable autrement sur le serveur (ni boutique.yml, ni coffres, ni pousse sous les trois climats des îles). Le chorus pousse sur la pierre de l'End, vendue en boutique.
        new Article(Material.TORCHFLOWER_SEEDS, 2, 12, 1, "Graines de fleur-torche"), new Article(Material.PITCHER_POD, 2, 12, 1, "Bulbes de plante cruche"), new Article(Material.SMALL_DRIPLEAF, 2, 10, 1, "Petites foliogouttes"),
        new Article(Material.WILDFLOWERS, 8, 8, 1, "Fleurs sauvages"), new Article(Material.OPEN_EYEBLOSSOM, 2, 15, 1, "Fleurs de nuit"), new Article(Material.CHORUS_FLOWER, 1, 15, 1, "Fleur de chorus"));

    static void echoppe(NuagineNuage pl, Player p) {
        Etat.Donneur d = pl.donneur(p); Ecran m = new Ecran(p, "Échoppe du nuage"); int s = 10;
        m.poser(4, Material.GHAST_TEAR, null, d.gouttes + " goutte(s) de nuage", "Une goutte tous les " + pl.cfg("points-par-goutte") + " points donnés,", "et des cadeaux à chaque palier.");
        for (Article a : ARTICLES) {
            if (a.etape == 1 && s < 28) s = 28;
            boolean ouvert = pl.etat.etape >= a.etape;
            m.poser(s++, ouvert ? new ItemStack(a.t, a.n) : new ItemStack(Material.GRAY_DYE), !ouvert ? null : c -> { acheter(pl, p, a); echoppe(pl, p); }, a.nom + " ×" + a.n,
                ouvert ? "Prix : <#ffd9a8>" + a.prix + " gouttes" : "<#ff8a80>Se débloque avec « " + Etape.TOUTES.get(a.etape - 1).nom() + " »", ouvert ? CLIC + "échanger" : null);
        }
        m.bas(pl, () -> nuage(pl, p));
    }
    private static void acheter(NuagineNuage pl, Player p, Article a) {
        Etat.Donneur d = pl.donneur(p);
        if (d.gouttes < a.prix) { Msg.non(p, "Il te manque %s goutte(s).", a.prix - d.gouttes); return; }
        if (p.getInventory().firstEmpty() < 0) { Msg.non(p, "Fais d'abord de la place dans ton inventaire."); return; }
        d.gouttes -= a.prix; p.getInventory().addItem(new ItemStack(a.t, a.n)); pl.sauver(p);
        p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .7f, 1.4f);
    }

    static void noms(NuagineNuage pl, Player p, int e) {
        Ecran m = new Ecran(p, "Ils ont réveillé le nuage"); int s = 9;
        for (int i = 0; i < Etape.TOUTES.size(); i++) { int k = i; if (i <= pl.etat.etape) m.poser(i, Etape.TOUTES.get(i).icone(), c -> noms(pl, p, k), (i == e ? "<#ffd9a8>" : "") + Etape.TOUTES.get(i).nom(), i < pl.etat.etape ? "<#8fdc7a>Vœu exaucé" : "En cours"); }
        var l = pl.participants(e);
        for (var x : l) { if (s >= 44) break; m.poser(s++, Material.NAME_TAG, null, Msg.MM.escapeTags(x.nom)); }
        if (l.isEmpty()) m.poser(22, Material.PAPER, null, "Personne pour l'instant", "Donne " + pl.cfg("seuil-cadeau") + " points pour inscrire ton nom.");
        else if (l.size() > 35) m.poser(44, Material.PAPER, null, "Et " + (l.size() - 35) + " autres");
        m.bas(pl, () -> nuage(pl, p));
    }

    record Clics(NuagineNuage pl) implements Listener {
        @EventHandler(priority = EventPriority.LOWEST) public void clic(InventoryClickEvent e) {
            if (!(e.getView().getTopInventory().getHolder(false) instanceof Ecran m)) return;
            e.setCancelled(true);
            if (e.getClickedInventory() != m.inv || !(e.getClick() == ClickType.LEFT || e.getClick() == ClickType.RIGHT)) return;
            var a = m.actions.get(e.getSlot()); if (a == null) return;
            m.p.playSound(m.p, Sound.UI_BUTTON_CLICK, .4f, 1.4f);
            ClickType t = e.getClick(); Bukkit.getScheduler().runTask(pl, () -> { if (m.p.isOnline() && m.p.getOpenInventory().getTopInventory() == m.inv) a.accept(t); });
        }
        @EventHandler(priority = EventPriority.LOWEST) public void glisser(InventoryDragEvent e) { if (e.getView().getTopInventory().getHolder(false) instanceof Ecran) e.setCancelled(true); }
    }
}
