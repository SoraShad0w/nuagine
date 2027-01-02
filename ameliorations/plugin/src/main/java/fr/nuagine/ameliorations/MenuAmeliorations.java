package fr.nuagine.ameliorations;

import static fr.nuagine.api.Textes.*;
import fr.nuagine.ameliorations.NuagineAmeliorations.*;
import fr.nuagine.api.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

/** Une ligne par amélioration : image, nom, barre, bouton. */
final class MenuAmeliorations {
    private static final Fond FOND = new Fond("nuagine_ameliorations:ameliorations", "Améliorations", true);
    private static final Map<Material, String> NOMS = Map.of(Material.COAL_ORE, "Charbon", Material.COPPER_ORE, "Cuivre", Material.IRON_ORE, "Fer", Material.REDSTONE_ORE, "Redstone", Material.GOLD_ORE, "Or", Material.LAPIS_ORE, "Lapis", Material.DIAMOND_ORE, "Diamant", Material.EMERALD_ORE, "Émeraude");
    private final NuagineAmeliorations pl; private final Api api;
    MenuAmeliorations(NuagineAmeliorations pl) { this.pl = pl; api = pl.api; }

    void ouvrir(Player p) {
        UUID u = p.getUniqueId(); IleInfo i = api.ile(u); if (i == null) { api.menu(p, "creation"); return; }
        Page m = api.page(p, FOND, new Nombre(4, 177, i.niveau(), false)); boolean chef = i.chef().equals(u);
        for (Type t : Type.values()) {
            int k = t.ordinal(), v = pl.niveau(i, t), n = pl.paliers.get(t).size(); boolean max = v >= n; String[] s = details(p, i, t); Consumer<ClickType> a = max || !chef ? null : c -> proposer(p, t, () -> ouvrir(p));
            if (m.illustre()) m.bouton(1, k, 3, 1, t.icone, a, t.titre, s);
            m.image(0, k, t.icone, 1, a, t.titre, s).barre(4, k, 4, n == 0 ? 1 : (double) Math.min(v, n) / n, a, t.titre, s).icone(8, k, max ? "oui" : "plus", max ? Material.GRAY_DYE : Material.LIME_DYE, a, t.titre, s);
        }
        m.bouton(0, 4, 9, 1, Material.EXPERIENCE_BOTTLE, c -> p.performCommand("ile niveau"), "Niveau de l'île : " + i.niveau(), "Pose des blocs de valeur pour l'augmenter.", CLIC + "voir le détail");
        m.bas(() -> api.menu(p, "gestion")).ouvrir();
    }
    /** Lignes de l'infobulle : effet, prix, niveau d'île demandé. */
    String[] details(Player p, IleInfo i, Type t) {
        UUID u = p.getUniqueId(); boolean chef = i.chef().equals(u);
        var l = pl.paliers.get(t); int v = Math.min(pl.niveau(i, t), l.size()); boolean max = v >= l.size(); Palier x = max ? null : l.get(v);
        var d = new ArrayList<String>(); d.add("Niveau " + v + " sur " + l.size());
        switch (t) {
            case ZONE -> { d.add("Actuellement : " + i.taille() + " × " + i.taille() + " blocs"); if (!max) d.add("Ensuite : " + x.valeur() + " × " + x.valeur()); }
            case EQUIPE -> { d.add("Actuellement : " + i.membresMax() + " membres"); if (!max) d.add("Ensuite : " + x.valeur() + " membres"); }
            case GENERATEUR -> {
                d.add("Eau + lave = pierre et minerais."); var a = pl.minerais(pl.valeur(i, t, 0)); var b = max ? a : pl.minerais(x.valeur());
                for (Material q : b.keySet()) d.add(NOMS.getOrDefault(q, q.name()) + " : " + pourcent(a.getOrDefault(q, 0.0)) + (b.get(q).equals(a.get(q)) ? "" : OUI + " > " + pourcent(b.get(q))));
            }
            case CULTURES -> { d.add("Chances de pousser plus vite : " + pl.valeur(i, t, 0) + " %"); if (!max) d.add("Ensuite : " + x.valeur() + " %"); }
        }
        boolean assez = !max && api.solde(u) >= x.prix();
        if (max) d.add(OUI + "Niveau maximum !");
        else { d.add("Prix : " + (assez ? OUI : NON) + petales(x.prix())); d.add("Niveau d'île demandé : " + (i.niveau() >= x.niveau() ? OUI : NON) + x.niveau()); d.add(chef ? CLIC + "acheter" : GRIS + "Seul le chef peut acheter."); }
        return d.toArray(String[]::new);
    }
    /** Voir {@link Ameliorations#proposer}. */
    void proposer(Player p, Type t, Runnable retour) {
        UUID u = p.getUniqueId(); IleInfo i = api.ile(u); String non = pl.refus(u, i, t); if (non != null) { Textes.non(p, "%s", non); retour.run(); return; }
        int v = pl.niveau(i, t); Palier x = pl.paliers.get(t).get(v);
        api.confirmer(p, t.nom + " niveau " + (v + 1), "Prix : " + petales(x.prix()), () -> { if (i.equals(api.ile(u)) && pl.niveau(i, t) == v) pl.acheter(p, t, retour); else retour.run(); }, retour);
    }
}
