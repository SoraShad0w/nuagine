package fr.nuagine.arbre;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * NuagineAmeliorations (seul maître des achats et des effets) et NuagineAmbiance, s'ils sont installés.
 * Appelés par leur nom : l'arbre marche sans eux, et se compile sans leur code.
 */
final class Voisins {
    private static final String AMELIORATIONS = "NuagineAmeliorations", AMBIANCE = "NuagineAmbiance";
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
    private static final Class<?>[] CLE = {String.class}, ILE = {int.class, String.class};

    /** Niveaux achetés ; ceux déjà connus si NuagineAmeliorations ne répond pas. */
    int[] niveaux(int ile, int[] connus) { int[] n = connus.clone(); for (Branche b : Branche.values()) n[b.ordinal()] = (int) appeler(AMELIORATIONS, "niveau", ILE, ile, b.cle).orElse(n[b.ordinal()]); return n; }
    /** 0 si on ne sait pas : rien à acheter. */
    int maximum(Branche b) { return (int) appeler(AMELIORATIONS, "maximum", CLE, b.cle).orElse(0); }
    /** Effet, prix et niveau d'île demandé, pour l'infobulle. */
    List<String> details(Player p, Branche b) { return appeler(AMELIORATIONS, "details", new Class<?>[]{Player.class, String.class}, p, b.cle).map(x -> List.of((String[]) x)).orElse(List.of("Bientôt disponible.")); }
    /** Vérifie, demande confirmation, achète, puis lance « retour ». */
    void proposer(Player p, Branche b, Runnable retour) { appeler(AMELIORATIONS, "proposer", new Class<?>[]{Player.class, String.class, Runnable.class}, p, b.cle, retour); }

    boolean ambiances() { return Bukkit.getPluginManager().isPluginEnabled(AMBIANCE); }
    /** Vrai si l'ambiance vient d'être offerte. Rappeler ne risque rien. */
    boolean debloquer(int ile, String cle) { return (boolean) appeler(AMBIANCE, "debloquer", ILE, ile, cle).orElse(false); }
}
