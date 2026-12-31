package fr.nuagine.nuage;

import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Un menu de 6 lignes : c = colonne (0 à 8), l = ligne (0 à 5). Illustré par l'API de Nuagine (Lien), ou coffre classique (Ecran). */
interface Vue {
    /** Vrai si les boutons sont dessinés dans le fond. */
    boolean illustre();
    /** Zone cliquable de w×1 cases, dessinée dans le fond ; sinon une seule icône, au milieu. */
    Vue bouton(int c, int l, int w, Material icone, Consumer<ClickType> a, String nom, String... lignes);
    /** Vrai objet dans une case. */
    Vue objet(int c, int l, ItemStack o, Consumer<ClickType> a, String nom, String... lignes);
    Vue barre(int c, int l, int n, double part, Consumer<ClickType> a, String nom, String... lignes);
    /** Retour et Fermer. retour peut être null dans un coffre classique. */
    void ouvrir(Runnable retour);
}
