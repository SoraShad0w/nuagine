package fr.nuagine.arbre;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Les améliorations d'île (NuagineAmeliorations reste seul maître des achats et des effets), par l'API de Nuagine, et NuagineAmbiance, appelé par son nom.
 * L'arbre marche sans eux.
 */
final class Voisins {
    private static final String AMBIANCE = "NuagineAmbiance";
    private final NuagineArbre pl; private final Set<String> signales = new HashSet<>();
    Voisins(NuagineArbre pl) { this.pl = pl; }

    /** Vide si le plugin manque, est trop ancien, ou a échoué. */
    private Optional<Object> appeler(String plugin, String methode, Class<?>[] types, Object... valeurs) {
        Plugin x = Bukkit.getPluginManager().getPlugin(plugin); if (x == null || !x.isEnabled()) return Optional.empty();
        try { return Optional.ofNullable(x.getClass().getMethod(methode, types).invoke(x, valeurs)); }
        catch (NoSuchMethodException e) { if (signales.add(plugin + methode)) pl.getLogger().warning(plugin + " est trop ancien : « " + methode + " » manque."); }
        catch (ReflectiveOperationException e) { pl.getLogger().log(java.util.logging.Level.WARNING, plugin + "." + methode, e.getCause() == null ? e : e.getCause()); }
        return Optional.empty();
    }
    private static final Class<?>[] ILE = {int.class, String.class};

    /** Niveaux achetés ; ceux déjà connus si NuagineAmeliorations n'est pas là. */
    int[] niveaux(int ile, int[] connus) { int[] n = connus.clone(); pl.api.ameliorations().ifPresent(x -> { for (Branche b : Branche.values()) n[b.ordinal()] = x.niveau(ile, b.cle); }); return n; }
    /** 0 si on ne sait pas : rien à acheter. */
    int maximum(Branche b) { return pl.api.ameliorations().map(x -> x.maximum(b.cle)).orElse(0); }
    /** Effet, prix et niveau d'île demandé, pour l'infobulle. */
    List<String> details(Player p, Branche b) { return pl.api.ameliorations().map(x -> List.of(x.details(p, b.cle))).orElse(List.of("Bientôt disponible.")); }
    /** Vérifie, demande confirmation, achète, puis lance « retour » (pas si le joueur ferme lui-même la fenêtre). */
    void proposer(Player p, Branche b, Runnable retour) { pl.api.ameliorations().ifPresent(x -> x.proposer(p, b.cle, retour)); }

    boolean ambiances() { return Bukkit.getPluginManager().isPluginEnabled(AMBIANCE); }
    /** Vrai si l'ambiance vient d'être offerte. Rappeler ne risque rien. */
    boolean debloquer(int ile, String cle) { return (boolean) appeler(AMBIANCE, "debloquer", ILE, ile, cle).orElse(false); }
}
