package fr.nuagine.api;

import org.bukkit.event.*;

/** Une île vient d'acheter une amélioration : c'est écrit dans la base et l'effet est en place. Clés : voir {@link Ameliorations}. */
public final class AmeliorationEvent extends Event {
    private static final HandlerList L = new HandlerList(); private final int ile, avant, apres; private final String cle;
    public AmeliorationEvent(int ile, String cle, int avant, int apres) { this.ile = ile; this.cle = cle; this.avant = avant; this.apres = apres; }
    public int ile() { return ile; }
    public String cle() { return cle; }
    public int avant() { return avant; }
    public int apres() { return apres; }
    @Override public HandlerList getHandlers() { return L; }
    public static HandlerList getHandlerList() { return L; }
}
