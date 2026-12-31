package fr.nuagine.api;

import org.bukkit.event.*;

/** Une île vient d'être supprimée : efface ici ce que ton plugin gardait pour elle. Les numéros ne resservent jamais. */
public final class IleSupprimeeEvent extends Event {
    private static final HandlerList L = new HandlerList(); private final int id;
    public IleSupprimeeEvent(int id) { this.id = id; }
    public int id() { return id; }
    @Override public HandlerList getHandlers() { return L; }
    public static HandlerList getHandlerList() { return L; }
}
