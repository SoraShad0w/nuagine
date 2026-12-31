package fr.nuagine.aventure;

import java.util.*;
import java.util.function.BiFunction;
import org.bukkit.entity.Player;

/** Un type de salle, réutilisable par tous les chapitres. Pour un nouveau type : une classe ici, une ligne dans TYPES. */
abstract class Salle {
    private static final Map<String, BiFunction<Partie, Chapitre.Salle, Salle>> TYPES = Map.of(
        "lanterne", SalleLanterne::new, "ordre", SalleOrdre::new, "montee", SalleMontee::new, "vagues", SalleVagues::new, "choix", SalleChoix::new, "gardien/veilleur", GardienVeilleur::new);
    static Salle creer(Partie p, Chapitre.Salle d) { var f = TYPES.get(d.type); if (f == null) throw new IllegalStateException("type de salle inconnu : " + d.type); return f.apply(p, d); }

    final Partie g; final Chapitre.Salle d; int numero;
    Salle(Partie g, Chapitre.Salle d) { this.g = g; this.d = d; }
    <T> T reglages(Class<T> t) { return Chapitre.GSON.fromJson(d.tout, t); }
    boolean enCours() { return g.salle == this; }

    /** Pose le décor animé, dès l'ouverture du donjon. */
    void poser() {}
    /** Remet les blocs que cette salle a changés. */
    void remettre() {}
    /** La salle commence. */
    void ouvrir() {}
    /** À chaque tour, seulement pendant cette salle. */
    void tick(List<Player> l) {}
    /** À chaque tour, aussi quand le groupe est déjà plus loin : pour les retardataires. */
    void toujours(List<Player> l) {}
    /** Une lanterne vient d'être allumée. */
    void lanterne(int i) {}
    /** Un joueur s'est endormi. */
    void endormi(Player p) {}
    /** Ce joueur est renvoyé à sa lanterne, ou s'en va : ne plus agir sur lui. */
    void oublier(Player p) {}
    /** Arrêt net (essai d'un admin). */
    void nettoyer() {}
    /** Ce que les robots d'essai peuvent lire. */
    String etat() { return ""; }
}
