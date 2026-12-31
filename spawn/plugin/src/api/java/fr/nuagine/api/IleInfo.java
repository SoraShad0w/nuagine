package fr.nuagine.api;

/** Extrait, voir {@link Api}. */
public interface IleInfo {
    int id();
    java.util.UUID chef();
    String nomChef();
    boolean prete();
    int niveau();
}
