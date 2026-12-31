package fr.nuagine.api;

import org.bukkit.event.*;

/** « /nuagine recharger » : relis ta configuration. */
public final class RechargerEvent extends Event {
    private static final HandlerList L = new HandlerList();
    @Override public HandlerList getHandlers() { return L; }
    public static HandlerList getHandlerList() { return L; }
}
