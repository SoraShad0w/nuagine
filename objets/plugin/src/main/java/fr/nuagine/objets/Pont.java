package fr.nuagine.objets;

import fr.nuagine.api.*;
import java.lang.reflect.*;
import java.util.Arrays;
import java.util.function.Consumer;
import org.bukkit.block.Block;

/**
 * Les deux nouveautés demandées à Nuagine, isolées ici tant qu'elles ne sont pas livrées :
 * <pre>Api.pose(Block) : ce bloc a-t-il été posé à la main ?
 * Donnees.ecrire(Consumer&lt;Boolean&gt; apres, Ecriture...) : prévient sur le fil principal, vrai = c'est sur le disque.</pre>
 * Une fois livrées, remplacer par des appels directs.
 */
final class Pont {
    private static Method pose, ecrire;
    private Pont() {}

    static String manque(Class<?> api, Class<?> donnees) {
        pose = Arrays.stream(api.getMethods()).filter(m -> m.getName().equals("pose") && m.getParameterCount() == 1 && m.getReturnType() == boolean.class).findFirst().orElse(null);
        ecrire = Arrays.stream(donnees.getMethods()).filter(m -> m.getName().equals("ecrire") && m.getParameterCount() == 2 && m.getParameterTypes()[0] == Consumer.class).findFirst().orElse(null);
        return pose == null ? "Api.pose" : ecrire == null ? "Donnees.ecrire avec confirmation" : null;
    }
    static boolean pose(Api api, Block b) { return (boolean) appeler(pose, api, b); }
    static void ecrire(Donnees d, Consumer<Boolean> apres, Ecriture... l) { appeler(ecrire, d, apres, l); }
    private static Object appeler(Method m, Object o, Object... a) { try { return m.invoke(o, a); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
}
