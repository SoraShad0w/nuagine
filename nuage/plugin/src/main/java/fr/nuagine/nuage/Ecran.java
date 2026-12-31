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

/** Les menus du nuage (don, échoppe, noms), et leur version en coffre classique. */
final class Ecran implements InventoryHolder, Vue {
    private static final String CLIC = "<#ffd9a8>Clic : ", OR = "<#ffd9a8>";
    final Player p; private final Inventory inv; private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();
    private Ecran(Player p, String titre) { this.p = p; inv = Bukkit.createInventory(this, 54, Component.text(titre, TextColor.color(0x7a3246))); }
    /** Fond illustré si Nuagine le permet, sinon coffre classique. */
    private static Vue vue(NuagineNuage pl, Player p, String fond, String titre, int gouttes) { return pl.lien != null ? pl.lien.vue(p, fond, titre, gouttes) : new Ecran(p, titre); }
    @Override public Inventory getInventory() { return inv; }
    @Override public boolean illustre() { return false; }
    @Override public Vue objet(int c, int l, ItemStack it, Consumer<ClickType> a, String nom, String... lignes) {
        it.editMeta(m -> {
            m.itemName(net("<#ffb4cf>" + nom)); var t = new ArrayList<Component>(); for (String x : lignes) if (x != null) t.add(net("<#ffffff>" + x));
            m.lore(t); m.addItemFlags(ItemFlag.values());
        });
        int s = l * 9 + c; inv.setItem(s, it); if (a != null) actions.put(s, a); else actions.remove(s); return this;
    }
    @Override public Vue bouton(int c, int l, int w, Material icone, Consumer<ClickType> a, String nom, String... lignes) { return objet(c + (w - 1) / 2, l, new ItemStack(icone), a, nom, lignes); }
    @Override public Vue barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes) {
        for (int k = 0; k < n; k++) objet(c + k, l, new ItemStack(part * n >= k + 1 - 1e-9 ? Material.PINK_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE), a, nom, lignes); return this;
    }
    @Override public void ouvrir(Runnable retour) {
        if (retour != null) bouton(0, 5, 1, Material.ARROW, c -> retour.run(), "Retour"); bouton(8, 5, 1, Material.BARRIER, c -> p.closeInventory(), "Fermer"); p.openInventory(inv);
    }
    private static Component net(String s) { return Msg.MM.deserialize(s).decoration(TextDecoration.ITALIC, false); }
    private static String pct(double v) { return (int) Math.floor(Math.min(1, v) * 100 + 1e-9) + " %"; }
    static String n(int n, String mot) { return n + " " + mot + (n > 1 ? "s" : ""); }

    static void nuage(NuagineNuage pl, Player p) {
        Etat t = pl.etat; Etat.Donneur d = pl.donneur(p); double part = t.total(); boolean fini = t.etape >= Etape.TOUTES.size(); int seuil = pl.cfg("seuil-cadeau");
        Vue m = vue(pl, p, fini ? "reveille" : t.etape == 0 ? "jardin" : "moulin", "Le Grand Nuage", d.gouttes);
        if (fini) for (int l = 0; l < (m.illustre() ? 4 : 1); l++) m.bouton(0, l, 9, Material.PINK_WOOL, null, "Le nuage est réveillé", "Tous ses vœux sont exaucés.", "Il en fera bientôt de nouveaux.");
        else {
            Etape e = Etape.TOUTES.get(t.etape);
            String[] voeu = {"<#ffe9dc><i>« " + e.voeu() + " »", "", "Débloque : " + OR + e.debloque(), pl.double_() ? "<#8fdc7a>Ce week-end, les dons comptent double !" : null};
            m.bouton(0, 0, 9, e.icone(), null, "Vœu " + (t.etape + 1) + " : " + e.nom(), voeu); if (m.illustre()) m.bouton(0, 1, 2, e.icone(), null, "Vœu " + (t.etape + 1) + " : " + e.nom(), voeu);
            m.barre(2, 1, 7, part, null, "Réveil : " + pct(part), "Cadeaux à 25, 50, 75 et 100 %", "pour ceux qui ont donné au moins " + seuil + " points.");
            for (int i = 0; i < 3; i++) {
                int k = i, vu = t.etape; var r = e.demandes().get(i); int reste = pl.reste(i), ai = pl.compter(p, r); boolean plein = reste <= 0;
                Consumer<ClickType> a = plein ? null : c -> { pl.donner(p, vu, k, c.isRightClick() ? Integer.MAX_VALUE : 16); nuage(pl, p); };
                String[] l = {"Rempli à " + pct(t.avance[i]), plein ? "<#8fdc7a>C'est complet, merci !" : "Il en faut encore environ " + OR + reste, "Une unité vaut " + n(r.points(), "point"), plein ? null : "Tu en as " + ai,
                    plein ? null : "", plein ? null : OR + "Clic gauche : en donner 16", plein ? null : OR + "Clic droit : donner tout ce que tu peux"};
                if (m.illustre()) m.bouton(3 * i, 2, 3, r.icone(), a, r.nom(), l);
                m.objet(3 * i, 2, new ItemStack(r.icone()), a, r.nom(), l).barre(3 * i, 3, 3, t.avance[i], a, r.nom(), l);
            }
            int jour = pl.donDuJour(d), max = pl.cfg("dons-par-jour");
            String[] l = {"Aujourd'hui : " + jour + " points sur " + max, "Pour ce vœu : " + n(d.points(t.etape), "point") + (d.points(t.etape) < seuil ? " (cadeaux dès " + seuil + ")" : ""), "En tout : " + n(d.points, "point")};
            m.bouton(1, 5, 4, Material.WRITABLE_BOOK, null, "Mes dons du jour", l).barre(5, 5, 3, (double) jour / max, null, "Mes dons du jour", l);
        }
        if (pl.bonus()) m.objet(8, 0, new ItemStack(Material.GOLDEN_HOE), null, "Récolte dorée", "Chaque culture mûre donne un peu plus.", "Encore " + pl.dureeBonus() + ".");
        m.bouton(0, 4, 3, Material.GHAST_TEAR, c -> echoppe(pl, p), "Échoppe du nuage", "Tu as " + OR + n(d.gouttes, "goutte") + "</#ffd9a8> de nuage.", CLIC + "les échanger")
            .bouton(3, 4, 3, Material.CHERRY_HANGING_SIGN, c -> noms(pl, p, Math.min(t.etape, Etape.TOUTES.size() - 1)), "Les noms", "Ceux qui ont réveillé le nuage.", CLIC + "lire")
            .bouton(6, 4, 3, Material.FEATHER, c -> { p.closeInventory(); pl.aller(p); }, "Aller sur le nuage", CLIC + "partir").ouvrir(null);
    }

    private record Article(Material t, int n, int prix, int etape, String nom) {}
    private static final List<Article> ARTICLES = List.of(
        new Article(Material.PINK_PETALS, 8, 6, 0, "Pétales roses"), new Article(Material.LANTERN, 4, 8, 0, "Lanternes"), new Article(Material.CHERRY_SAPLING, 2, 10, 0, "Pousses de cerisier"),
        new Article(Material.AMETHYST_BLOCK, 4, 12, 0, "Blocs d'améthyste"), new Article(Material.PINK_WOOL, 16, 12, 0, "Laine rose"), new Article(Material.PEARLESCENT_FROGLIGHT, 2, 20, 0, "Lumières nacrées"), new Article(Material.BELL, 1, 40, 0, "Cloche"),
        // Débloqué par le jardin : introuvable autrement sur le serveur (ni boutique.yml, ni coffres, ni pousse sous les trois climats des îles). Le chorus pousse sur la pierre de l'End, vendue en boutique.
        new Article(Material.TORCHFLOWER_SEEDS, 2, 12, 1, "Graines de fleur-torche"), new Article(Material.PITCHER_POD, 2, 12, 1, "Bulbes de plante cruche"), new Article(Material.SMALL_DRIPLEAF, 2, 10, 1, "Petites foliogouttes"),
        new Article(Material.WILDFLOWERS, 8, 8, 1, "Fleurs sauvages"), new Article(Material.OPEN_EYEBLOSSOM, 2, 15, 1, "Fleurs de nuit"), new Article(Material.CHORUS_FLOWER, 1, 15, 1, "Fleur de chorus"));

    /** Article pas encore débloqué : cadenas du pack, ou colorant gris. */
    private static ItemStack verrou(boolean pack) { var it = new ItemStack(Material.GRAY_DYE); if (pack) it.editMeta(m -> m.setItemModel(new NamespacedKey("nuagine_nuage", "cadenas"))); return it; }
    static void echoppe(NuagineNuage pl, Player p) {
        Etat.Donneur d = pl.donneur(p); Vue m = vue(pl, p, "echoppe", "Échoppe du nuage", d.gouttes); int[] c = {1, 1}; String jardin = Etape.TOUTES.getFirst().nom();
        if (m.illustre()) m.bouton(0, 0, 9, Material.LANTERN, null, "Toujours en vente").bouton(0, 2, 9, Material.PINK_TULIP, null, "Débloqué par le jardin", "Des plantes introuvables ailleurs.");
        for (Article a : ARTICLES) {
            boolean ouvert = pl.etat.etape >= a.etape;
            m.objet(c[a.etape]++, 1 + 2 * a.etape, ouvert ? new ItemStack(a.t, a.n) : verrou(m.illustre()), !ouvert ? null : x -> { acheter(pl, p, a); echoppe(pl, p); }, a.nom + " ×" + a.n,
                ouvert ? "Prix : " + OR + n(a.prix, "goutte") : "<#ff8a80>Se débloque avec « " + jardin + " »", !ouvert ? null : d.gouttes < a.prix ? "<#ff8a80>Il te manque " + n(a.prix - d.gouttes, "goutte") : CLIC + "échanger");
        }
        m.bouton(0, 4, 9, Material.GHAST_TEAR, x -> nuage(pl, p), "Gagner des gouttes", "Tu as " + OR + n(d.gouttes, "goutte") + "</#ffd9a8>.", "Donne au nuage : une goutte tous les " + pl.cfg("points-par-goutte") + " points,", "et des cadeaux à 25, 50, 75 et 100 %.", CLIC + "donner").ouvrir(() -> nuage(pl, p));
    }
    private static void acheter(NuagineNuage pl, Player p, Article a) {
        Etat.Donneur d = pl.donneur(p);
        if (d.gouttes < a.prix) { Msg.non(p, "Il te manque %s.", n(a.prix - d.gouttes, "goutte")); return; }
        if (p.getInventory().firstEmpty() < 0) { Msg.non(p, "Fais d'abord de la place dans ton inventaire."); return; }
        d.gouttes -= a.prix; p.getInventory().addItem(new ItemStack(a.t, a.n)); pl.sauver(p);
        p.playSound(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .7f, 1.4f);
    }

    static void noms(NuagineNuage pl, Player p, int e) {
        Vue m = vue(pl, p, "noms" + e, "Les noms", -1);
        for (int i = 0; i < Etape.TOUTES.size(); i++) {
            int k = i; boolean ouvert = i <= pl.etat.etape; m.bouton(5 * i, 0, 4, Etape.TOUTES.get(i).icone(), !ouvert || i == e ? null : c -> noms(pl, p, k), Etape.TOUTES.get(i).nom(), i < pl.etat.etape ? "<#8fdc7a>Vœu exaucé" : ouvert ? "En cours" : "<#ff8a80>Pas encore commencé", !ouvert || i == e ? null : CLIC + "voir les noms");
        }
        var l = pl.participants(e); int s = 9;
        for (var x : l) { if (s >= (l.size() > 36 ? 44 : 45)) break; m.objet(s % 9, s / 9, new ItemStack(Material.NAME_TAG), null, Msg.MM.escapeTags(x.nom)); s++; }
        if (l.isEmpty()) m.objet(4, 2, new ItemStack(Material.PAPER), null, "Personne pour l'instant", "Donne " + pl.cfg("seuil-cadeau") + " points pour inscrire ton nom.");
        else if (l.size() > 36) m.objet(8, 4, new ItemStack(Material.PAPER), null, "Et " + (l.size() - 35) + " autres");
        m.ouvrir(() -> nuage(pl, p));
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
