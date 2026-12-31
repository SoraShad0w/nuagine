package fr.nuagine.api;

import java.util.Map;
import java.util.function.Consumer;

/** Rangement clé -> JSON d'un plugin. Lire une fois au démarrage, puis garder en mémoire ; l'écriture se fait hors du thread principal. */
public interface Donnees {
    Map<String, String> tout();
    /** Prépare une écriture, à passer à ecrire, depenser ou gagner. Un json null efface la clé. */
    Ecriture ligne(String cle, String json);
    /** Tout ou rien. */
    void ecrire(Ecriture... l);
    /**
     * Tout ou rien, puis appelle « fin » sur le thread principal : vrai si c'est écrit, faux si rien ne l'est.
     * Pour donner un objet qui sort de la base : efface sa ligne ici, et donne-le seulement quand fin reçoit vrai.
     */
    void ecrire(Consumer<Boolean> fin, Ecriture... l);
}
