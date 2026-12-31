package fr.nuagine.objets;

import fr.nuagine.api.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;
import org.bukkit.block.Block;

/**
 * Tout ce qui touche à la sauvegarde sûre, isolé ici tant que Nuagine ne l'a pas livré. Noms supposés, à remplacer par des appels directs :
 * <pre>Donnees.ecrire(Consumer&lt;Boolean&gt; apres, Ecriture...)                   écrit tout de suite ; vrai = c'est sur le disque
 * Api.gagnerContreObjets(UUID, long, Consumer&lt;Boolean&gt; valide, Ecriture...)   écrit après la prochaine sauvegarde du monde
 * Api.demanderSauvegarde()                                                    facultatif : avance la prochaine sauvegarde</pre>
 * Les retours arrivent sur le fil principal. Règle : ce qui ENTRE dans la base en échange d'un objet attend la sauvegarde du monde ;
 * ce qui en SORT est effacé et confirmé avant que l'objet soit donné.
 */
final class Pont {
    private static Method ecrire, contre, point;
    private Pont() {}

    static String manque(Class<?> api, Class<?> donnees) {
        if (trouver(api, "pose", Block.class) == null) return "Api.pose";
        if ((ecrire = trouver(donnees, "ecrire", Consumer.class, Ecriture[].class)) == null) return "l'écriture confirmée";
        if ((contre = trouver(api, "gagnerContreObjets", UUID.class, long.class, Consumer.class, Ecriture[].class)) == null) return "l'écriture après la sauvegarde du monde";
        point = trouver(api, "demanderSauvegarde"); return null;
    }
    private static Method trouver(Class<?> c, String nom, Class<?>... a) { try { return c.getMethod(nom, a); } catch (NoSuchMethodException e) { return null; } }
    static void ecrire(Donnees d, Consumer<Boolean> apres, Ecriture... l) { appeler(ecrire, d, apres, l); }
    static void contreObjets(Api api, UUID u, Consumer<Boolean> valide, Ecriture... l) { appeler(contre, api, u, 0L, valide, l); }
    static void point(Api api) { if (point != null) appeler(point, api); }
    private static void appeler(Method m, Object o, Object... a) { try { m.invoke(o, a); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
}
