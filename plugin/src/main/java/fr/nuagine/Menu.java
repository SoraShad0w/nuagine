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
    private static final List<String> ORDRE = List.of("principal", "creation", "gestion", "equipe", "visites", "droits", "confirmer");
    private static final Map<String, String> TITRES = Map.of("principal", "Nuagine", "creation", "Choisis ton île", "gestion", "Mon île", "equipe", "Équipe", "visites", "Visites", "droits", "Droits des visiteurs", "confirmer", "Tu es sûr ?");
    static final NamespacedKey STYLE = new NamespacedKey("nuagine", "nuagine");
    final Player p; final boolean pack; private final Inventory inv;
    private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();

    Menu(Nuagine pl, Player p, String fond) {
        this.p = p; pack = pl.pack.a(p); Component t;
        if (pack) {
            int c = 0xE100 + ORDRE.indexOf(fond) * 30; var s = new StringBuilder("\uE000");   // 6 lignes de 5 tuiles (voir outils/pack.py)
            for (int i = 0; i < 30; i++) { s.append((char) (c + i)).append('\uE002'); if (i % 5 == 4) s.append('\uE001'); }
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

    ItemStack habiller(ItemStack it, String modele, String nom, String... lignes) {
        it.editMeta(m -> {
            m.itemName(net(nom, "<#ffb4cf>")); var l = new ArrayList<Component>();
            for (String s : lignes) if (s != null) l.add(net(s, "<#ffffff>"));
            m.lore(l); m.addItemFlags(ItemFlag.values());
            if (pack) { m.setTooltipStyle(STYLE); if (modele != null) m.setItemModel(new NamespacedKey("nuagine", modele)); }
        });
        return it;
    }
    private static Component net(String s, String couleur) { return Msg.MM.deserialize(couleur + s).decoration(TextDecoration.ITALIC, false); }

    record Clics(Nuagine pl) implements Listener {
        @EventHandler(priority = EventPriority.LOWEST) public void clic(InventoryClickEvent e) {
            if (!(e.getView().getTopInventory().getHolder(false) instanceof Menu m)) return;
            e.setCancelled(true);
            if (e.getClickedInventory() != m.inv || !(e.isLeftClick() || e.isRightClick())) return;
            var a = m.actions.get(e.getSlot()); if (a == null) return;
            m.p.playSound(m.p, Sound.UI_BUTTON_CLICK, .4f, 1.4f);
            ClickType t = e.getClick(); Bukkit.getScheduler().runTask(pl, () -> { if (m.p.isOnline() && m.p.getOpenInventory().getTopInventory() == m.inv) a.accept(t); });
        }
        @EventHandler(priority = EventPriority.LOWEST) public void glisser(InventoryDragEvent e) { if (e.getView().getTopInventory().getHolder(false) instanceof Menu) e.setCancelled(true); }
    }
}
