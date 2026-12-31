package fr.nuagine.api;

import java.util.Map;

/** Rangement clé -> JSON d'un plugin. Lire une fois au démarrage, puis garder en mémoire ; l'écriture se fait hors du thread principal. */
public interface Donnees {
    Map<String, String> tout();
    /** Prépare une écriture, à passer à ecrire, depenser ou gagner. Un json null efface la clé. */
    Ecriture ligne(String cle, String json);
    /** Tout ou rien. */
    void ecrire(Ecriture... l);
}
