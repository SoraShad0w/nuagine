package fr.nuagine.objets;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.api.IleInfo;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.persistence.PersistentDataType;

/** Ce que les outils ont en commun : numéro, usure, extinction. Un outil s'éteint, il ne casse jamais. */
final class Outils implements Listener {
    private final Jeu jeu; private final Hache hache;
    Outils(Jeu jeu, Hache hache) { this.jeu = jeu; this.hache = hache; }

    static int usure(ItemStack o) { return o.getItemMeta() instanceof Damageable d && d.hasDamage() ? d.getDamage() : 0; }
    static int max(ItemStack o) { return o.getItemMeta() instanceof Damageable d && d.hasMaxDamage() ? d.getMaxDamage() : o.getType().getMaxDurability(); }
    /** Usages encore possibles avant l'extinction. */
    static int reste(ItemStack o) { return max(o) - 1 - usure(o); }
    static String numero(ItemStack o) { return Objets.outil(Objets.id(o)) ? o.getPersistentDataContainer().getOrDefault(Objets.NUMERO, PersistentDataType.STRING, "") : null; }
    /** Où est cet outil dans l'inventaire, ou -1. */
    static int trouver(Player p, String n) { for (int k = 0; k < p.getInventory().getSize(); k++) if (n.equals(numero(p.getInventory().getItem(k)))) return k; return -1; }
    static boolean chezLui(Jeu jeu, Player p, Location l) { if (l.getWorld() != jeu.api.monde()) return false; IleInfo i = jeu.api.ileEn(l); return i != null && i.estMembre(p.getUniqueId()); }

    /** Use l'outil d'un cran, sans passer par le jeu. Faux s'il est éteint ou n'est plus dans l'inventaire. */
    static boolean user(Jeu jeu, Player p, String n) {
        int k = trouver(p, n); if (k < 0) return false; ItemStack o = p.getInventory().getItem(k); if (reste(o) < 1) return false;
        o.editMeta(Damageable.class, m -> m.setDamage(usure(o) + 1)); p.getInventory().setItem(k, o); if (reste(o) < 1) eteindre(jeu, p, n); return true;
    }
    private static void eteindre(Jeu jeu, Player p, String n) {
        int k = trouver(p, n); if (k < 0) return; ItemStack o = p.getInventory().getItem(k); String id = Objets.id(o); jeu.objets.etat(o, true); p.getInventory().setItem(k, o);
        non(p, "%s s'est éteinte. Répare-la à la Forge avec %s.", "Ta " + id, Objets.matiere(id).equals("eclat") ? "un éclat d'aube" : "une soie de nuage"); if (!jeu.de(p.getUniqueId()).muet) p.playSound(p, Sound.BLOCK_NOTE_BLOCK_BASS, .5f, .7f);
    }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void user(PlayerItemDamageEvent e) {
        if (hache.encours()) { e.setCancelled(true); return; }                     // bûche tombée toute seule : la hache est déjà comptée, l'objet en main n'y est pour rien
        ItemStack o = e.getItem(); String id = Objets.id(o); if (!Objets.outil(id)) return; if (id.equals("canne")) e.setDamage(1); int r = reste(o); if (e.getDamage() < r) return;
        e.setDamage(Math.max(0, r)); if (r <= 0) { e.setCancelled(true); return; } Player p = e.getPlayer(); String n = numero(o); Bukkit.getScheduler().runTask(jeu.pl, () -> eteindre(jeu, p, n));
    }
    static void petales(Jeu jeu, Location c) { for (Player q : c.getNearbyPlayers(16)) if (!jeu.de(q.getUniqueId()).muet) q.spawnParticle(Particle.CHERRY_LEAVES, c, 2, .3, .3, .3, 0); }
}
