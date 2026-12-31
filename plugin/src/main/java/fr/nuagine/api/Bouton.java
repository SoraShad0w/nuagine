package fr.nuagine.api;

import java.util.List;
import java.util.function.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Bouton ajouté à un menu de Nuagine. Les lignes sont recalculées à chaque ouverture. */
public record Bouton(String nom, Material icone, Function<Player, List<String>> lignes, Consumer<Player> ouvrir) {}
