# Reprise 7D (Qualité) : pause du 31 décembre 2026, 12 h 17 UTC

Branche `qualite-4`. Mes scénarios : 200 à 215, avec `aide-7d.js`, `aide-7d-donjon.js`, `aide-7d-zone.py`. Aucun plugin modifié. Plus aucun essai ne tourne.

## Grand Nuage 1.0.1, commit 90bd371 : FEU VERT
Avec les 13 jars de `publication-060` (9ea7f08, Nuagine 0.6.1 = 7be615c) :

| Scénario | Résultat |
|---|---|
| `nuage-coupures` | 17/17, aucune copie |
| `nuage-foule` (21 robots) | 16/16 |
| `nuage-installe` | 10/11 : contrôle trop sévère (ouverture prévue du belvédère), corrigé, **pas relancé** |

Avec Nuagine df84741 : `nuage` 22/22, `nuage-retour` 14/14, `nuage-coffre` 5/5, `nuage-ticks` 3/3 (50 ms au pire). `nuage-week-end` 21/21 sur b0847ab, code inchangé jusqu'à 90bd371.

Reste :
- relancer `nuage-installe` (demandé par Coordination) ;
- 383b8bf, plus récent, **n'est pas jugé** : demander à la discussion 3 s'il doit être publié. Si oui, rejouer dons, foule, coupures, retour, et vérifier que les recettes restent fermées avant l'étape 2 ;
- comparaison demandée par l'Ingénieur (leur message, rien dans le dépôt), pas commencée ;
- jamais joués avec le nuage : `maj-spawn`, `mise-a-jour`.

## Donjon, commit final af5bdb1 : PAS DE VERDICT
Essais interrompus par la pause, aucun raté jusque-là. À reprendre depuis le début :

| Scénario | État sur af5bdb1 | Dernier résultat complet |
|---|---|---|
| `donjon-souvenirs` | interrompu après 19 contrôles bons ; les deux derniers cas de coupure (ramassé, sac d'avant la pose) ne sont pas joués | fac515d : 21/22, le raté est le défaut que af5bdb1 doit corriger |
| `donjon-seul` | interrompu après 16 contrôles bons | fac515d : 24/25, raté dû à l'essai ; passage corrigé rejoué, 7/7 |
| `donjon-groupe` | interrompu après 19 contrôles bons | fac515d : 28/28 |
| `donjon-erreur` | pas commencé | fac515d : 19/19 |
| `donjon-charge` (20 robots, seul sur la machine) | pas commencé | jamais joué par 7D |

De fac515d à af5bdb1, seul `Souvenirs.java` change dans le plugin. Pas joué : sac plein à l'ouverture du coffre avec NuagineObjets.

## Relancer
1. Compiler `aventure/plugin` (af5bdb1) et `nuage/plugin` (90bd371) à côté de `plugin/` de 7be615c. Prendre les 13 jars de `distribution/` à 9ea7f08, sommes de `versions.json` vérifiées.
2. `essais/lancer.sh <scénarios> --jar Nom=/chemin.jar ...`, un `--jar` par plugin ; pour un même nom, le dernier gagne. Donjon seul, groupe et souvenirs : ajouter `--sans NuagineSpawn --sans NuagineDecor`.
3. Trois serveurs au plus en même temps ; foule, ticks et charge seuls sur la machine.
4. Puis verdict du donjon à la discussion 12 et une ligne à Coordination.
