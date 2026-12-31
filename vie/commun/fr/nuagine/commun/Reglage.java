package fr.nuagine.commun;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/**
 * Choix d'un joueur, gardés dans ses propres données (clé « nuagine:reglage_... »).
 * Chaque plugin lit ceux qui le concernent, même si NuagineReglages, qui les affiche, n'est pas installé. Absent = activé.
 */
public enum Reglage {
    TABLEAU, EVENEMENTS, MESSAGES, MENTIONS, ARRIVEES, AMBIANCE;
    private final NamespacedKey cle = new NamespacedKey("nuagine", "reglage_" + name().toLowerCase(java.util.Locale.ROOT));
    public boolean actif(Player p) { return p.getPersistentDataContainer().getOrDefault(cle, PersistentDataType.BYTE, (byte) 1) != 0; }
    public void mettre(Player p, boolean v) { if (v) p.getPersistentDataContainer().remove(cle); else p.getPersistentDataContainer().set(cle, PersistentDataType.BYTE, (byte) 0); }
}
