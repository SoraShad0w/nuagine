package fr.nuagine.api;

import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Menu de 6 lignes. c = colonne (0 à 8), l = ligne (0 à 5). Action null = rien au clic. Une ligne de texte null est ignorée. */
public interface Page {
    Player joueur();
    /** Vrai si le joueur a le pack : les boutons sont alors dessinés dans le fond. */
    boolean illustre();
    /** Bouton dessiné dans le fond, sur w×h cases ; sans le pack, une seule icône « secours ». */
    Page bouton(int c, int l, int w, int h, Material secours, Consumer<ClickType> a, String nom, String... lignes);
    /** Petite icône du pack : on, off, prec, suiv, plus, oui, cross, maison. */
    Page icone(int c, int l, String modele, Material secours, Consumer<ClickType> a, String nom, String... lignes);
    /** Objet du jeu utilisé comme image, avec un nombre. */
    Page image(int c, int l, Material image, int nombre, Consumer<ClickType> a, String nom, String... lignes);
    /** Barre de progression sur n cases, part de 0 à 1. */
    Page barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes);
    /** Objet tout prêt (voir habiller et montrer). */
    Page poser(int c, int l, ItemStack o, Consumer<ClickType> a);
    /** Dans la première case vide des 5 premières lignes. */
    Page suite(ItemStack o, Consumer<ClickType> a);
    /** Tête d'un joueur. */
    ItemStack tete(java.util.UUID joueur);
    /** Donne un nom et des lignes au style Nuagine. */
    ItemStack habiller(ItemStack o, String nom, String... lignes);
    /** Vrai objet montré tel quel, avec des lignes en plus. */
    ItemStack montrer(ItemStack o, String... lignes);
    /** Boutons Retour et Fermer. */
    Page bas(Runnable retour);
    void ouvrir();
}
