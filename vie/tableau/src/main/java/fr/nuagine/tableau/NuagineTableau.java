package fr.nuagine.tableau;

import fr.nuagine.api.*;
import fr.nuagine.commun.*;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.*;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.metadata.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;

/**
 * Tableau à droite de l'écran, propre à chaque joueur, et en-tête de la liste des joueurs.
 * Les autres plugins de Nuagine y ajoutent leurs lignes par des « metadata », voir vie/README.md.
 */
public final class NuagineTableau extends JavaPlugin implements Listener {
    private static final String NOM = "Yunori";      // nom du serveur montré aux joueurs
    private static final class Vue { final Scoreboard s = Bukkit.getScoreboardManager().getNewScoreboard(); final Objective o = s.registerNewObjective("nuagine", Criteria.DUMMY, Textes.mm("<#ff7f9f><b>%s", NOM)); List<Component> lignes = List.of(); int joueurs = -1; }
    private final Map<UUID, Vue> vues = new HashMap<>();

    private Api api;

    @Override public void onEnable() { api = Api.get(); getServer().getPluginManager().registerEvents(this, this); Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::dessiner), 20, 20); }
    @Override public void onDisable() { for (Player p : Bukkit.getOnlinePlayers()) { cacher(p); p.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty()); } }
    @EventHandler public void part(PlayerQuitEvent e) { cacher(e.getPlayer()); }

    private void cacher(Player p) { Vue v = vues.remove(p.getUniqueId()); if (v != null && p.getScoreboard() == v.s) p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard()); }
    private static Object lire(Metadatable m, String cle) { for (MetadataValue v : m.getMetadata(cle)) if (v.getOwningPlugin() != null && v.getOwningPlugin().isEnabled()) return v.value(); return null; }

    private void dessiner(Player p) {
        Vue v = vues.get(p.getUniqueId()); boolean voulu = Reglage.TABLEAU.actif(p);
        int n = 0; for (Player j : Bukkit.getOnlinePlayers()) if (p.canSee(j)) n++;
        if (!voulu) { if (v != null) cacher(p); } else {
            if (v == null) { v = new Vue(); v.o.numberFormat(NumberFormat.blank()); v.o.setDisplaySlot(DisplaySlot.SIDEBAR); vues.put(p.getUniqueId(), v); p.setScoreboard(v.s); }
            var l = lignes(p, n);
            if (!l.equals(v.lignes)) {
                for (int k = 0; k < Math.max(l.size(), v.lignes.size()); k++) {
                    if (k >= l.size()) { v.s.resetScores("l" + k); continue; }
                    boolean neuf = k >= v.lignes.size(); if (!neuf && l.get(k).equals(v.lignes.get(k))) continue;
                    Score s = v.o.getScore("l" + k); if (neuf) s.setScore(100 - k); s.customName(l.get(k));
                }
                v.lignes = l;
            }
        }
        p.sendPlayerListHeaderAndFooter(Textes.mm("\n<#ff7f9f><b>%s</b>\n<#ffe9dc>Skyblock parmi les nuages\n", NOM), Textes.mm("\n<#ffe9dc>%s en ligne   <#ffd9a8>/menu</#ffd9a8> pour tout ouvrir\n", n));
    }

    private List<Component> lignes(Player p, int n) {
        var l = new ArrayList<Component>(); UUID u = p.getUniqueId(); IleInfo i = api.ile(u); int niveau = i == null ? -1 : i.niveau(), rang = api.valeur(u, "RANG").orElse(0);
        l.add(Component.empty());
        if (lire(p, "nuagine_grade") instanceof Component g) l.add(Textes.mm("<#e8cdd6>Grade  %s", g));
        l.add(Textes.mm("<#e8cdd6>Pétales  <#ffb4cf>%s", Textes.petales(api.solde(u))));
        if (niveau < 0) l.add(Textes.mm("<#e8cdd6>Île  <#ffd9a8>/ile</#ffd9a8> pour commencer")); else l.add(rang > 0 ? Textes.mm("<#e8cdd6>Île  <white>niveau %s</white>  <#ffd9a8>n° %s", niveau, rang) : Textes.mm("<#e8cdd6>Île  <white>niveau %s", niveau));
        if (Boolean.TRUE.equals(lire(p, "nuagine_cadeau"))) l.add(Textes.mm("<#8fdc7a>Cadeau prêt  <#ffd9a8>/cadeau"));
        if (Reglage.EVENEMENTS.actif(p) && lire(api.monde(), "nuagine_evenement") instanceof List<?> ev && !ev.isEmpty()) { l.add(Component.empty()); for (Object o : ev) if (o instanceof Component c) l.add(c); }
        l.add(Component.empty()); l.add(Textes.mm("<#e8cdd6>En ligne  <white>%s", n)); return l;
    }

    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!(s instanceof Player p)) { s.sendMessage("Commande réservée aux joueurs."); return true; }
        boolean v = !Reglage.TABLEAU.actif(p); Reglage.TABLEAU.mettre(p, v); dessiner(p); Textes.ok(p, v ? "Tableau de score affiché." : "Tableau de score caché. Refais /tableau pour le revoir."); return true;
    }
}
