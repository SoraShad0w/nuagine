package fr.nuagine.arbre;

import com.google.gson.Gson;
import fr.nuagine.api.*;
import java.util.*;
import java.util.stream.Collectors;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Ce que l'équipe offre à l'arbre. Deux lignes par île : « don/12 » (objets, enregistrés avec le monde) et « petales/12 » (tout de suite) ;
 * jamais la même, car une ligne qui attend le monde ne doit pas s'écrire autrement. Rien n'est jamais rendu.
 */
final class Offrandes {
    static final int IL_EN_FAUT = 3;
    static final String PETALES = "PETALES";
    /** tour : celui de l'arbre au moment du don. Un don d'un autre tour ne compte plus. */
    private record Dons(int tour, Map<String, Integer> n) {}
    private static final Map<String, String> NOMS = Map.ofEntries(Map.entry("COAL", "charbons"), Map.entry("IRON_INGOT", "lingots de fer"), Map.entry("COPPER_INGOT", "lingots de cuivre"), Map.entry("GOLD_INGOT", "lingots d'or"), Map.entry("DIAMOND", "diamants"), Map.entry("LOGS", "bûches"), Map.entry("APPLE", "pommes"), Map.entry("WHEAT", "blés"), Map.entry("BEETROOT", "betteraves"), Map.entry("BREAD", "pains"), Map.entry("NETHER_WART", "verrues du Nether"),
        Map.entry("WOOL", "laines"), Map.entry("LEATHER", "cuirs"), Map.entry("COOKED_BEEF", "steaks"), Map.entry("BONE", "os"), Map.entry("STRING", "ficelles"), Map.entry("GUNPOWDER", "poudres à canon"), Map.entry("ENDER_PEARL", "perles de l'Ender"), Map.entry("COD", "morues crues"), Map.entry("SALMON", "saumons crus"), Map.entry("PUFFERFISH", "poissons-globes"), Map.entry(PETALES, "pétales"));
    /** Demandent une confirmation. */
    private static final Set<String> PRECIEUX = Set.of("GOLD_INGOT", "DIAMOND", "ENDER_PEARL");
    private final NuagineArbre pl; private final Gson gson = new Gson(); private final Map<Integer, Dons> dons = new HashMap<>(), petales = new HashMap<>(); private final Map<Integer, Integer> attente = new HashMap<>();

    Offrandes(NuagineArbre pl, Map<String, String> lignes) { this.pl = pl; lignes.forEach((k, v) -> { if (k.startsWith("don/")) dons.put(Integer.parseInt(k.substring(4)), gson.fromJson(v, Dons.class)); else if (k.startsWith("petales/")) petales.put(Integer.parseInt(k.substring(8)), gson.fromJson(v, Dons.class)); }); }

    static String nom(String k) { return NOMS.getOrDefault(k, k.toLowerCase(Locale.ROOT)); }
    private static boolean convient(String k, ItemStack o) { Material m = o.getType(); return (k.equals("LOGS") ? Tag.LOGS.isTagged(m) : k.equals("WOOL") ? Tag.WOOL.isTagged(m) : m.name().equals(k)) && o.isSimilar(new ItemStack(m)); }   // ni renommé, ni enchanté, ni objet spécial

    // ---------- ce qu'il demande ----------
    /** objet -> nombre, pour passer à l'âge suivant. */
    Map<String, Integer> panier(Arbre a, Envie e) {
        var o = new LinkedHashMap<String, Integer>(); if (a.age >= 7) return o; double f = 1 + (a.age == 5 ? .25 : a.age == 6 ? .5 : 0) * (Math.clamp(a.equipe, 1, 4) - 1); var l = pl.getConfig().getStringList("envies." + e.cle); if (l.size() < a.age) return o; String[] m = l.get(a.age - 1).trim().split("\\s+");
        if (e == Envie.PETALES) o.put(PETALES, (int) Math.ceil(Integer.parseInt(m[0]) * f)); else for (int k = 0; k + 1 < m.length; k += 2) o.put(m[k], (int) Math.ceil(Integer.parseInt(m[k + 1]) * f)); return o;
    }
    int donne(int ile, Arbre a, String k) { Dons d = (k.equals(PETALES) ? petales : dons).get(ile); return d == null || d.tour != a.tour ? 0 : d.n.getOrDefault(k, 0); }
    double part(int ile, Arbre a, Envie e) { double fait = 0, total = 0; for (var x : panier(a, e).entrySet()) { total += x.getValue(); fait += Math.min(x.getValue(), donne(ile, a, x.getKey())); } return total == 0 ? 0 : fait / total; }
    boolean comblee(int ile, Arbre a, Envie e) { var p = panier(a, e); return !p.isEmpty() && p.entrySet().stream().allMatch(x -> donne(ile, a, x.getKey()) >= x.getValue()); }
    int comblees(int ile, Arbre a) { return (int) Arrays.stream(Envie.values()).filter(e -> comblee(ile, a, e)).count(); }
    /** Des objets offerts ne sont pas encore enregistrés. */
    boolean attend(int ile) { return attente.getOrDefault(ile, 0) > 0; }
    /** « de betteraves » : une envie pas encore comblée, ou null. */
    String idee(int ile, Arbre a) {
        if (a.age >= 7 || comblees(ile, a) >= IL_EN_FAUT) return null; var l = new ArrayList<String>(); for (Envie e : Envie.values()) if (e != Envie.PETALES) panier(a, e).forEach((k, n) -> { if (donne(ile, a, k) < n) l.add(nom(k)); });
        if (l.isEmpty()) return null; String s = l.get(NuagineArbre.hasard(l.size())); return ("aeiouhéê".indexOf(s.charAt(0)) >= 0 ? "d'" : "de ") + s;
    }

    // ---------- offrir ----------
    /** Tout ce que le joueur a sur lui et qui sert ; « retour » rouvre le menu. */
    void offrir(Player p, Envie e, Runnable retour) {
        IleInfo i = pl.api.ile(p.getUniqueId()); Arbre a = i == null ? null : pl.arbre(i.id()); if (!possible(p, i, a, e)) { retour.run(); return; } int age = a.age, tour = a.tour, id = i.id();
        if (e == Envie.PETALES) { int n = (int) Math.min(pl.api.solde(p.getUniqueId()), manque(id, a, PETALES)); if (n <= 0) { Textes.non(p, "Tu n'as pas de pétales sur ton compte."); return; } pl.api.confirmer(p, "Offrir " + Textes.petales(n), "Ce qui est offert n'est jamais rendu.", () -> { if (encore(p, id, age, tour)) petales(p, i, a, n); retour.run(); }, retour); return; }
        var prevu = compter(p, id, a, e); if (prevu.isEmpty()) { Textes.non(p, "Tu n'as rien sur toi pour cette envie."); return; }
        if (prevu.keySet().stream().noneMatch(PRECIEUX::contains)) { donner(p, i, a, e); retour.run(); return; }
        pl.api.confirmer(p, "Offrir " + liste(prevu), "Ce qui est offert n'est jamais rendu.", () -> { if (encore(p, id, age, tour)) donner(p, i, a, e); retour.run(); }, retour);
    }
    private boolean possible(Player p, IleInfo i, Arbre a, Envie e) {
        if (i == null || !i.existe() || a == null || a.age >= 7 || comblee(i.id(), a, e)) return false; if (comblees(i.id(), a) >= IL_EN_FAUT) { Textes.non(p, "Trois envies sont déjà comblées : fais-le grandir !"); return false; } return true;
    }
    /** Rien n'a changé depuis l'ouverture du menu : même équipe, même âge. */
    private boolean encore(Player p, int ile, int age, int tour) { IleInfo i = pl.api.ile(p.getUniqueId()); Arbre a = pl.arbre(ile); return i != null && i.id() == ile && a != null && a.age == age && a.tour == tour; }
    private int manque(int ile, Arbre a, String k) { for (Envie e : Envie.values()) { Integer n = panier(a, e).get(k); if (n != null) return Math.max(0, n - donne(ile, a, k)); } return 0; }
    private Map<String, Integer> compter(Player p, int ile, Arbre a, Envie e) {
        var o = new LinkedHashMap<String, Integer>(); for (String k : panier(a, e).keySet()) { int n = 0; for (ItemStack s : p.getInventory().getStorageContents()) if (s != null && convient(k, s)) n += s.getAmount(); n = Math.min(n, manque(ile, a, k)); if (n > 0) o.put(k, n); } return o;
    }
    private static String liste(Map<String, Integer> m) { return m.entrySet().stream().map(x -> x.getValue() + " " + nom(x.getKey())).collect(Collectors.joining(", ")); }

    private void petales(Player p, IleInfo i, Arbre a, int voulu) {
        if (!possible(p, i, a, Envie.PETALES)) return; int id = i.id(), avant = comblees(id, a), n = Math.min(voulu, manque(id, a, PETALES)); if (n <= 0) return; Dons d = new Dons(a.tour, Map.of(PETALES, donne(id, a, PETALES) + n));
        if (!pl.api.depenser(p.getUniqueId(), n, pl.donnees.ligne("petales/" + id, gson.toJson(d)))) { Textes.non(p, "Tes pétales ne sont pas encore disponibles. Réessaie dans quelques secondes."); return; }
        petales.put(id, d); apres(p, i, a, Envie.PETALES, Textes.petales(n), avant);
    }
    /** Retrait des objets et écriture dans le même tick : une coupure annule les deux, ou garde les deux. */
    private void donner(Player p, IleInfo i, Arbre a, Envie e) {
        if (!possible(p, i, a, e)) return; int id = i.id(), avant = comblees(id, a); var pris = compter(p, id, a, e); if (pris.isEmpty()) return; var n = new HashMap<String, Integer>(); Dons vieux = dons.get(id); if (vieux != null && vieux.tour == a.tour) n.putAll(vieux.n); pris.forEach((k, x) -> n.merge(k, x, Integer::sum)); Dons d = new Dons(a.tour, n);
        if (!pl.api.gagnerContreObjets(p.getUniqueId(), 0, () -> confirme(id, d.tour), pl.donnees.ligne("don/" + id, gson.toJson(d)))) { Textes.non(p, "Réessaie dans quelques secondes."); return; }
        pris.forEach((k, x) -> { int reste = x; var inv = p.getInventory(); for (int s = 0; s < 36 && reste > 0; s++) { ItemStack o = inv.getItem(s); if (o == null || !convient(k, o)) continue; int q = Math.min(reste, o.getAmount()); reste -= q; o.setAmount(o.getAmount() - q); inv.setItem(s, o.getAmount() == 0 ? null : o); } });
        dons.put(id, d); attente.merge(id, 1, Integer::sum); apres(p, i, a, e, liste(pris), avant);
    }
    private void apres(Player p, IleInfo i, Arbre a, Envie e, String quoi, int avant) {
        Textes.ok(p, "Tu offres à l'arbre : <#ffd9a8>%s</#ffd9a8>.", quoi); p.playSound(p, Sound.ENTITY_GENERIC_EAT, .5f, 1.4f); pl.getLogger().info("Offrande : île " + i.id() + ", " + p.getName() + ", " + quoi); int n = comblees(i.id(), a); Vue v = pl.vue(i.id());
        if (v != null && !v.fete) { v.joie(); if (n < IL_EN_FAUT) v.dire("don"); } if (n > avant) { i.annoncer("Envie comblée : <#ff9fc0>%s</#ff9fc0> (%s sur 3), grâce à %s.", e.nom, n, p.getName()); if (n >= IL_EN_FAUT && !attend(i.id())) pret(i, a); }
    }
    private void confirme(int ile, int tour) { attente.computeIfPresent(ile, (k, n) -> n > 1 ? n - 1 : null); IleInfo i = pl.api.ileParId(ile); Arbre a = pl.arbre(ile); if (i != null && a != null && a.tour == tour && !attend(ile) && a.age < 7 && comblees(ile, a) >= IL_EN_FAUT) pret(i, a); }
    private void pret(IleInfo i, Arbre a) { i.annoncer("Ton arbre est prêt à grandir ! <#ffd9a8><click:run_command:'/ile arbre'>/ile arbre</click></#ffd9a8>"); Vue v = pl.vue(i.id()); if (v != null && !v.fete) v.dire("pret"); }

    /** Lignes d'îles qui n'existent plus. */
    void nettoyer() { var l = new HashSet<>(dons.keySet()); l.addAll(petales.keySet()); for (int id : l) if (pl.api.ileParId(id) == null) oublier(id); }
    /** Île supprimée ou arbre grandi. La ligne d'objets peut encore attendre le monde : on n'y touche que si ce n'est pas le cas ; sinon son ancien tour suffit à l'annuler. */
    void oublier(int ile) {
        if (petales.remove(ile) != null) pl.donnees.ecrire(pl.donnees.ligne("petales/" + ile, null)); if (dons.remove(ile) != null && !attend(ile)) pl.donnees.ecrire(pl.donnees.ligne("don/" + ile, null));
    }
}
