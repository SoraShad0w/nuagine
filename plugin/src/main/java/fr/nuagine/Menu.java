package fr.nuagine;

import fr.nuagine.api.*;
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
final class Menu implements InventoryHolder, Page {
    private static final Map<String, Fond> FONDS = new HashMap<>();
    static { String[] t = {"principal", Textes.NOM, "creation", "Choisis ton île", "gestion", "Mon île", "equipe", "Équipe", "visites", "Visites", "droits", "Droits", "inviter", "Inviter", "gestion_ambiance", "Mon île", "confirmer", "Tu es sûr ?", "boutique", "Boutique", "rayon", "Boutique", "quantite", "Acheter ou vendre", "vente", "Vendre mes objets", "marche", "Marché", "mesventes", "Mes ventes", "mise", "Mettre en vente", "activites", "Activités"};
        var solde = Set.of("principal", "boutique", "rayon", "quantite", "vente", "marche", "mesventes", "mise"); for (int i = 0; i < t.length; i += 2) FONDS.put(t[i], new Fond("nuagine:" + t[i], t[i + 1], solde.contains(t[i]))); }
    private static final String CHIFFRES = "0123456789 ,Md\u273F"; private static final int[] LARGEURS = {6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 3, 3, 9, 6, 9};
    /** Suite de caractères qui écrit ce nombre dans le fond, puis revient au bord gauche. */
    private static String ecrire(Nombre n) {
        String v = (n.petales() ? "\u273F " : "") + Economie.court(n.valeur()); int l = 0; for (char c : v.toCharArray()) l += LARGEURS[CHIFFRES.indexOf(c)];
        var s = new StringBuilder(); for (int k = 0, d = n.x() - l; k < 8; k++) if ((d >> k & 1) == 1) s.append((char) (0xE010 + k));
        for (char c : v.toCharArray()) s.append((char) (0xE800 + n.hauteur() * 32 + CHIFFRES.indexOf(c))).append('\uE002');
        for (int k = 0; k < n.x(); k++) s.append('\uE002'); return s.toString();
    }
    static final NamespacedKey STYLE = new NamespacedKey("nuagine", "nuagine");
    final Player p; final boolean pack; private final Inventory inv;
    private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();
    /** Clic sur un objet de l'inventaire du joueur (numéro de case). */
    Consumer<Integer> choisir;
    final Fond fond;

    Menu(Nuagine pl, Player p, String fond, Nombre... nombres) { this(pl, p, FONDS.get(fond), nombres); }
    Menu(Nuagine pl, Player p, String fond, Dessin dessin, Nombre... nombres) { this(pl, p, FONDS.get(fond), dessin, nombres); }
    Menu(Nuagine pl, Player p, Fond fond, Nombre... nombres) { this(pl, p, fond, null, nombres); }
    Menu(Nuagine pl, Player p, Fond fond, Dessin dessin, Nombre... nombres) {
        this.p = p; this.fond = fond; pack = pl.pack.a(p); Component t;
        if (pack) {
            var s = new StringBuilder("\uE000");   // 6 lignes de 5 tuiles, une police par fond (voir outils/fonds.py)
            for (int i = 0; i < 30; i++) { s.append((char) (0xE100 + i)).append('\uE002'); if (i % 5 == 4) s.append('\uE001'); }
            var c = new StringBuilder(); if (fond.solde()) c.append(ecrire(new Nombre(0, 181, pl.eco.solde(p.getUniqueId())))); for (Nombre n : nombres) c.append(ecrire(n));
            t = Component.text().color(NamedTextColor.WHITE).append(Component.text(s.toString()).font(Key.key(fond.cle())), Component.text(c.toString()).font(Key.key("nuagine", "chiffres")), dessin == null ? Component.empty() : dessin.texte()).build();
        } else t = Component.text(fond.titre(), TextColor.color(0x7a3246));
        inv = Bukkit.createInventory(this, 54, t);
    }
    @Override public Inventory getInventory() { return inv; }
    @Override public Player joueur() { return p; }
    @Override public boolean illustre() { return pack; }
    @Override public void ouvrir() { p.openInventory(inv); }

    /** Bouton dessiné dans le fond, sur w×h cases. */
    @Override public Menu bouton(int c, int l, int w, int h, Material secours, Consumer<ClickType> a, String nom, String... lignes) {
        if (pack) { ItemStack it = decorer(new ItemStack(Material.PAPER), "vide", nom, lignes); for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) poser(c + x, l + y, it, a); }
        else poser(c + (w - 1) / 2, l + (h - 1) / 2, decorer(new ItemStack(secours), null, nom, lignes), a);
        return this;
    }
    /** Icône posée dans une case. */
    @Override public Menu icone(int c, int l, String modele, Material secours, Consumer<ClickType> a, String nom, String... lignes) { return poser(c, l, decorer(new ItemStack(secours), modele, nom, lignes), a); }
    @Override public Menu poser(int c, int l, ItemStack it, Consumer<ClickType> a) { int s = l * 9 + c; inv.setItem(s, it); if (a != null) actions.put(s, a); else actions.remove(s); return this; }

    /** Barre de progression sur n cases, de 0 à 1. */
    @Override public Menu barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes) {
        int q = (int) Math.floor(Math.clamp(part, 0, 1) * n * 4 + 1e-9); if (part > 0 && q == 0) q = 1;
        for (int k = 0; k < n; k++) { int v = Math.clamp(q - k * 4, 0, 4); icone(c + k, l, "barre_" + (k == 0 ? "g" : k == n - 1 ? "d" : "m") + v, v == 4 ? Material.LIME_STAINED_GLASS_PANE : v > 0 ? Material.YELLOW_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE, a, nom, lignes); }
        return this;
    }
    /** Objet du jeu utilisé comme image, avec un nombre facultatif. */
    @Override public Menu image(int c, int l, Material im, int nombre, Consumer<ClickType> a, String nom, String... lignes) {
        ItemStack it = decorer(new ItemStack(Material.PAPER), null, nom, lignes); it.editMeta(m -> m.setItemModel(im.getKey())); it.setAmount(Math.clamp(nombre, 1, 64)); return poser(c, l, it, a);
    }

    @Override public Menu suite(ItemStack it, Consumer<ClickType> a) { Menus.suite(this, it, a); return this; }
    @Override public Menu bas(Runnable retour) { return Menus.bas(this, p, retour); }
    @Override public ItemStack tete(UUID u) { return Menus.tete(u); }
    @Override public ItemStack habiller(ItemStack it, String nom, String... lignes) { return decorer(it, null, nom, lignes); }
    /** Avec une icône du pack. */
    ItemStack decorer(ItemStack it, String modele, String nom, String... lignes) {
        it.editMeta(m -> {
            m.itemName(net(nom, "<#ffb4cf>")); var l = new ArrayList<Component>();
            for (String s : lignes) if (s != null) l.add(net(s, "<#ffffff>"));
            m.lore(l); m.addItemFlags(ItemFlag.values());
            if (pack) { m.setTooltipStyle(STYLE); if (modele != null) m.setItemModel(new NamespacedKey("nuagine", modele)); }
        });
        return it;
    }
    /** Vrai objet montré tel quel, avec des lignes en plus. */
    @Override public ItemStack montrer(ItemStack o, String... lignes) {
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
