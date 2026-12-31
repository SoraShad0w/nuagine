package fr.nuagine.spawn;

import fr.nuagine.api.*;
import java.util.*;

/** Seule classe qui touche à l'API de Nuagine : ne pas l'appeler si l'API est absente (Nuagine 0.4.0). */
final class Classement {
    record Rang(UUID chef, String nom, int niveau) {}
    private Classement() {}

    /** Les dix meilleures îles, dans l'ordre. */
    static List<Rang> dix() {
        return Api.get().iles().stream().filter(i -> i.prete() && i.niveau() > 0)
            .sorted(Comparator.comparingInt(IleInfo::niveau).reversed().thenComparingInt(IleInfo::id)).limit(10)
            .map(i -> new Rang(i.chef(), Objects.requireNonNullElse(i.nomChef(), "?"), i.niveau())).toList();
    }
}
