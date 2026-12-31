package fr.nuagine.api;

import java.util.List;
import java.util.function.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Voir Api : pour compiler seulement. */
public record Bouton(String nom, Material icone, Function<Player, List<String>> lignes, Consumer<Player> ouvrir) {}
