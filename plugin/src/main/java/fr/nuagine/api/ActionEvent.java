package fr.nuagine.api;

import org.bukkit.entity.Player;
import org.bukkit.event.*;

/**
 * Un joueur a fait quelque chose d'utile sur une île, en survie. Les blocs posés à la main puis recassés sont déjà écartés.
 * <pre>
 * MINER      pierre ou minerai, avec le bon outil     MINERAI    minerai (en plus de MINER)
 * BOIS       bûche                                    RECOLTE    culture mûre, melon, canne...
 * CHASSE     monstre tué                              ABATTAGE   animal adulte tué
 * NAISSANCE  animal né                                DRESSAGE   animal apprivoisé
 * TONTE      mouton tondu                             PECHE      prise à la pêche
 * CUISSON    objets sortis d'un four                  VENTE      pétales gagnés à la boutique
 * NIVEAU     l'île change de niveau                   METIER, AMELIORATION : signalés par leur plugin
 * </pre>
 * source() = événement Minecraft d'origine, ou null.
 */
public final class ActionEvent extends Event {
    private static final HandlerList L = new HandlerList();
    private final Player joueur; private final String type; private final int nombre; private final Event source;
    public ActionEvent(Player joueur, String type, int nombre, Event source) { this.joueur = joueur; this.type = type; this.nombre = nombre; this.source = source; }
    public Player joueur() { return joueur; }
    public String type() { return type; }
    public int nombre() { return nombre; }
    public Event source() { return source; }
    @Override public HandlerList getHandlers() { return L; }
    public static HandlerList getHandlerList() { return L; }
}
