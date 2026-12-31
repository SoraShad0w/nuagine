package fr.nuagine;

import java.util.*;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;

/** Menu 6 lignes : fond illustré avec le pack, icônes classiques sans. */
class Menu implements InventoryHolder {
    private static final List<String> ORDRE = List.of("principal", "creation", "gestion", "equipe", "visites", "droits", "confirmer", "boutique", "rayon", "quantite", "vente", "marche", "mesventes", "mise", "metiers", "quetes", "classement", "ameliorations", "niveau");
    private static final Map<String, String> TITRES = titres("principal", "Nuagine", "creation", "Choisis ton île", "gestion", "Mon île", "equipe", "Équipe", "visites", "Visites", "droits", "Droits des visiteurs", "confirmer", "Tu es sûr ?", "boutique", "Boutique", "rayon", "Boutique", "quantite", "Acheter ou vendre", "vente", "Vendre mes objets", "marche", "Marché", "mesventes", "Mes ventes", "mise", "Mettre en vente", "metiers", "Métiers", "quetes", "Quêtes", "classement", "Classement des îles", "ameliorations", "Améliorations", "niveau", "Niveau de l'île");
    private static final Set<String> SOLDE = Set.of("principal", "boutique", "rayon", "quantite", "vente", "marche", "mesventes", "mise", "ameliorations");
    private static final String CHIFFRES = "0123456789 ,Md\u273F"; private static final int[] LARGEURS = {6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 3, 3, 9, 6, 9};
    private static Map<String, String> titres(String... t) { var m = new HashMap<String, String>(); for (int i = 0; i < t.length; i += 2) m.put(t[i], t[i + 1]); return m; }
    /** Nombre écrit dans le fond, aligné à droite sur x. Hauteurs : 0 = solde, 1 = première ligne, 2 = troisième ligne, 3 = deuxième ligne, 4 = cinquième ligne. */
    record Nombre(int hauteur, int x, long valeur, boolean petales) {
        Nombre(int hauteur, int x, long valeur) { this(hauteur, x, valeur, true); }
        String texte() {
            String v = (petales ? "\u273F " : "") + Economie.court(valeur); int l = 0; for (char c : v.toCharArray()) l += LARGEURS[CHIFFRES.indexOf(c)];
            var s = new StringBuilder(); for (int k = 0, d = x - l; k < 8; k++) if ((d >> k & 1) == 1) s.append((char) (0xE010 + k));
            for (char c : v.toCharArray()) s.append((char) (0xE800 + hauteur * 32 + CHIFFRES.indexOf(c))).append('\uE002');
            for (int k = 0; k < x; k++) s.append('\uE002'); return s.toString();     // retour au bord gauche
        }
    }
    static final NamespacedKey STYLE = new NamespacedKey("nuagine", "nuagine");
    final Player p; final boolean pack; private final Inventory inv;
    private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();
    /** Clic sur un objet de l'inventaire du joueur (numéro de case). */
    Consumer<Integer> choisir;
    String fond = "";

    Menu(Nuagine pl, Player p, String fond, Nombre... nombres) {
        this.p = p; pack = pl.pack.a(p); Component t;
        if (pack) {
            int c = 0xE100 + ORDRE.indexOf(fond) * 30; var s = new StringBuilder("\uE000");   // 6 lignes de 5 tuiles (voir outils/pack.py)
            for (int i = 0; i < 30; i++) { s.append((char) (c + i)).append('\uE002'); if (i % 5 == 4) s.append('\uE001'); }
            if (SOLDE.contains(fond)) s.append(new Nombre(0, 181, pl.eco.solde(p.getUniqueId())).texte());
            for (Nombre n : nombres) s.append(n.texte());
            t = Component.text(s.toString(), NamedTextColor.WHITE).font(Key.key("nuagine", "menu"));
        } else t = Component.text(TITRES.get(fond), TextColor.color(0x7a3246));
        inv = Bukkit.createInventory(this, 54, t);
    }
    @Override public Inventory getInventory() { return inv; }
    void ouvrir() { p.openInventory(inv); }

    /** Bouton dessiné dans le fond, sur w×h cases. */
    Menu bouton(int c, int l, int w, int h, Material secours, Consumer<ClickType> a, String nom, String... lignes) {
        if (pack) { ItemStack it = habiller(new ItemStack(Material.PAPER), "vide", nom, lignes); for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) poser(c + x, l + y, it, a); }
        else poser(c + (w - 1) / 2, l + (h - 1) / 2, habiller(new ItemStack(secours), null, nom, lignes), a);
        return this;
    }
    /** Icône posée dans une case. */
    Menu icone(int c, int l, String modele, Material secours, Consumer<ClickType> a, String nom, String... lignes) { return poser(c, l, habiller(new ItemStack(secours), modele, nom, lignes), a); }
    Menu poser(int c, int l, ItemStack it, Consumer<ClickType> a) { int s = l * 9 + c; inv.setItem(s, it); if (a != null) actions.put(s, a); else actions.remove(s); return this; }

    /** Barre de progression sur n cases, de 0 à 1. */
    void barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes) {
        int q = (int) Math.floor(Math.clamp(part, 0, 1) * n * 4 + 1e-9); if (part > 0 && q == 0) q = 1;
        for (int k = 0; k < n; k++) { int v = Math.clamp(q - k * 4, 0, 4); icone(c + k, l, "barre_" + (k == 0 ? "g" : k == n - 1 ? "d" : "m") + v, v == 4 ? Material.LIME_STAINED_GLASS_PANE : v > 0 ? Material.YELLOW_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE, a, nom, lignes); }
    }
    /** Objet du jeu utilisé comme image, avec un nombre facultatif. */
    void image(int c, int l, Material im, int nombre, Consumer<ClickType> a, String nom, String... lignes) {
        ItemStack it = habiller(new ItemStack(Material.PAPER), null, nom, lignes); it.editMeta(m -> m.setItemModel(im.getKey())); it.setAmount(Math.clamp(nombre, 1, 64)); poser(c, l, it, a);
    }

    ItemStack habiller(ItemStack it, String modele, String nom, String... lignes) {
        it.editMeta(m -> {
            m.itemName(net(nom, "<#ffb4cf>")); var l = new ArrayList<Component>();
            for (String s : lignes) if (s != null) l.add(net(s, "<#ffffff>"));
            m.lore(l); m.addItemFlags(ItemFlag.values());
            if (pack) { m.setTooltipStyle(STYLE); if (modele != null) m.setItemModel(new NamespacedKey("nuagine", modele)); }
        });
        return it;
    }
    /** Vrai objet montré tel quel, avec des lignes en plus. */
    ItemStack montrer(ItemStack o, String... lignes) {
        ItemStack it = o.clone();
        it.editMeta(m -> { var l = new ArrayList<Component>(); if (m.lore() != null) l.addAll(m.lore()); for (String s : lignes) if (s != null) l.add(net(s, "<#ffffff>")); m.lore(l); if (pack) m.setTooltipStyle(STYLE); });
        return it;
    }
    private static Component net(String s, String couleur) { return Msg.MM.deserialize(couleur + s).decoration(TextDecoration.ITALIC, false); }

    record Clics(Nuagine pl) implements Listener {
        @EventHandler(priority = EventPriority.LOWEST) public void clic(InventoryClickEvent e) {
            if (!(e.getView().getTopInventory().getHolder(false) instanceof Menu m)) return;
            e.setCancelled(true);
            if (m.choisir != null && e.getClickedInventory() == m.p.getInventory() && e.getSlot() < 36 && e.getCurrentItem() != null && (e.isLeftClick() || e.isRightClick())) {
                int k = e.getSlot(); Bukkit.getScheduler().runTask(pl, () -> { if (m.p.isOnline() && m.p.getOpenInventory().getTopInventory() == m.inv) m.choisir.accept(k); }); return;
            }
            if (e.getClickedInventory() != m.inv || !(e.isLeftClick() || e.isRightClick())) return;
            var a = m.actions.get(e.getSlot()); if (a == null) return;
            m.p.playSound(m.p, Sound.UI_BUTTON_CLICK, .4f, 1.4f);
            ClickType t = e.getClick(); Bukkit.getScheduler().runTask(pl, () -> { if (m.p.isOnline() && m.p.getOpenInventory().getTopInventory() == m.inv) a.accept(t); });
        }
        @EventHandler(priority = EventPriority.LOWEST) public void glisser(InventoryDragEvent e) { if (e.getView().getTopInventory().getHolder(false) instanceof Menu) e.setCancelled(true); }
    }
}
