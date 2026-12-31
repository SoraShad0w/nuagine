# Reprise 7D (Qualité) : pause du 31 décembre 2026, 16 h 52 UTC

Branche `qualite-4`. Mes scénarios : 200 à 218, avec `aide-7d.js`, `aide-7d-donjon.js`, `aide-7d-zone.py`. Aucun plugin modifié. Plus aucun essai ne tourne.

Tout est joué avec les 13 jars de `publication-060` (9ea7f08, Nuagine 0.6.1 = 7be615c).

## Verdicts donnés
| Plugin | Commit | Verdict | Contrôles |
|---|---|---|---|
| Grand Nuage 1.0.1 | 90bd371 | FEU VERT | `nuage-installe` relancé : 11/11 |
| Grand Nuage 1.0.2 | 16e7544 | FEU VERT | 109, aucun raté : maj 20, barre 9, rêve 11, `nuage` 22, coupures 17, retour 14, foule 16 |
| Donjon | af5bdb1 | FEU VERT | seul 25/25, groupe 28/28, souvenirs 22/22, erreurs 19/19, charge 12/12 |

- Grand Nuage 1.0.2, joué sur f5def44 seulement (seul l'affichage a changé depuis) : installation 11/11, week-end 21/21, coffre 5/5, ticks 3/3, récolte dorée 120 sur 120.
- Donjon seul, groupe et souvenirs : sans Spawn ni Decor. Erreurs et charge : avec les 13.
- Restent, sans bloquer : dons perdus à la coupure brutale (jamais de copie) ; un tick isolé à 363 ms à vingt donneurs, sans retard du serveur, cause pas cherchée.
- Le métier Aventurier ajoute 675 à 875 pétales le premier jour du donjon : confié à l'Économie par Coordination.

## Interrompu par la pause (demandé par Coordination, en plus du verdict)
Avec 16 plugins : les 13, Grand Nuage 16e7544, Objets 1.1 (e5b7a07), donjon af5bdb1.

| Scénario | État |
|---|---|
| `donjon-complet` (sac plein) | 11 bons, 1 raté, arrêté pendant le contrôle « une place libre » |
| `donjon-minuit` | 1 bon (la veille : 900 puis 200), arrêté 160 s avant minuit : le passage lui-même n'est **pas joué** |

Le raté de `donjon-complet` : juste après le coffre, sac plein, les 5 éclats n'étaient pas encore dans la base. Ils y étaient ensuite, et les 5 ont été donnés une fois la place faite, après une coupure. Sans doute mon essai qui lit trop tôt ; **pas prouvé**. À faire : attendre l'écriture dans l'essai, et mesurer son délai en coupant juste après le coffre, sac plein.

## Pas commencé
- Comparaison demandée par l'Ingénieur (voir ses messages, rien dans le dépôt).
- Jamais joués avec le nuage : `maj-spawn`, `mise-a-jour`. Pas de vrai client ni de serveur en ligne.

## Relancer
1. Compiler `nuage/plugin` (16e7544), `aventure/plugin` (af5bdb1) et `objets/plugin` (e5b7a07) avec le `plugin/` de 7be615c. Prendre les 13 jars de `distribution/` à 9ea7f08, sommes de `versions.json` vérifiées.
2. `essais/lancer.sh <scénarios> --jar Nom=/chemin.jar ...`, un `--jar` par plugin ; pour un même nom, le dernier gagne. `nuage-maj` demande `ANCIEN=/chemin/du/jar/90bd371`.
3. Trois serveurs au plus en même temps ; foule, ticks et charge seuls sur la machine.
4. D'abord `donjon-complet` et `donjon-minuit` (`--ensemble 2`), puis une ligne à la discussion 12 et à Coordination.
