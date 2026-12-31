package fr.nuagine.spawn;

import fr.nuagine.api.*;
import java.util.*;

/** Seule classe qui touche à l'API de Nuagine : ne pas l'appeler si l'API est absente (Nuagine 0.4.0). */
final class Classement {
    record Rang(UUID chef, String nom, int niveau) {}
    private static final Fond RIEN = new Fond("nuagine_spawn:rien", "", false);
    private Classement() {}

    /** Ce joueur a chargé le pack. L'API ne le dit que par un menu : on en demande un sans l'ouvrir. */
    static boolean pack(org.bukkit.entity.Player p) { return Api.get().page(p, RIEN).illustre(); }

    /** Les dix meilleures îles, dans l'ordre de /classement : la place « RANG » donnée par NuagineNiveaux (0 : pas classée). Sans lui, par niveau. */
    static List<Rang> dix() {
        Api api = Api.get(); var place = new HashMap<Integer, Integer>();
        for (IleInfo i : api.iles()) if (i.prete()) { OptionalInt r = api.valeur(i.chef(), "RANG"); place.put(i.id(), r.isPresent() ? r.getAsInt() : i.niveau() > 0 ? Integer.MAX_VALUE : 0); }
        return api.iles().stream().filter(i -> place.getOrDefault(i.id(), 0) > 0)
            .sorted(Comparator.comparingInt((IleInfo i) -> place.get(i.id())).thenComparingInt(i -> -i.niveau()).thenComparingInt(IleInfo::id)).limit(10)
            .map(i -> new Rang(i.chef(), Objects.requireNonNullElse(i.nomChef(), "?"), i.niveau())).toList();
    }
}
