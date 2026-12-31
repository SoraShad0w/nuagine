# Reprise 7F · Qualité visuelle

Repris le 31 décembre 2026 après une pause. Tout ce qui était demandé est fait ; aucun essai ne tourne.

## Verdicts envoyés
| Quoi | Commit | Verdict |
|---|---|---|
| NuagineSpawn 1.4.0 | 8ea8888 | FEU VERT |
| NuagineDecor 1.2.0 | 9c7b92a | FEU VERT |
| NuagineDecor 1.2.1 | 1621070 | FEU VERT |
| Grande mise à jour, passage visuel (13 plugins) | 9ea7f08, `publication-060` | FEU VERT, envoyé à la 7 |

## NuagineSpawn 1.4.1 (56b6c6e) : FEU VERT envoyé à la Coordination et à la 5
Tout est bon, avec Nuagine 0.6.1 et NuagineNuage 1.0.1 :
- `spawn141-nuage` 16/16 : passage 1.4.0 -> 1.4.1 en même temps que l'arrivée du Grand Nuage, joueur présent, trois coupures brutales.
- `spawn141-avance` 10/10 : repose avec un nuage aux moments 500, 1400 et 2000. Témoin : la 1.4.0 rate 3 contrôles (450 à 456 blocs effacés).
- `spawn141-pseudo` 7/7, `spawn14-legendes` 10/10, `spawn14-coupe-climat` 9/9, `demarrage` 8/8, `voisins` 12/12.
- `habitants` 25/25, trois fois de suite, seul sur la machine.
- Vrai client : titre du mur des légendes entier depuis z = 8, 11, 18,5 et 26.

Ratés expliqués, pas des défauts du plugin :
- Plusieurs ratés au premier passage : jusqu'à six serveurs à la fois (un lancement joue déjà trois scénarios ensemble). Tous bons une fois rejoués seuls.
- `habitants`, « personnages revenus, sans double : 4 » : deux fois, seulement machine chargée. Cinq personnages sont attendus : 4, c'est un personnage pas encore revenu au moment du compte, pas un doublon. Cause exacte non prouvée. Si cela revient, garder le journal.
- `spawn14-legendes`, 27 légendes : l'essai donnait le même identifiant à plusieurs pseudos. Corrigé dans l'essai.

Pas joué : passage direct de la 1.3.0 à la 1.4.1 ; vue de nuit de la 1.4.1.

## Défauts mineurs signalés, non bloquants
- Mur du classement et menu /classement : le mur ignore les îles de niveau 0, le menu les montre. À niveau égal, le tri diffère aussi (lu dans le code, pas joué).
- Classement vide avec le pack : croix rouge sur la première marche, semblable au bouton Fermer.
- Fabricateur : flèche grise. Corrigé dans la 1.2.1, contrôlé.

## Complément du passage visuel (9ea7f08), après la reprise
Bon, en vrai client avec et sans pack :
- nos menus aux échelles 2 et 4, sous-menus compris ;
- marché avec six vraies annonces, mes ventes, mettre en vente ;
- îles dune et givre ;
- les 14 trophées et 7 décors : modèle avec pack, objet du jeu sans. Montrés par commande, sauf celui du mineur doré, pris et posé pour de vrai.

## Prochaine sortie, vue en vrai client (31 décembre)
Mise à jour de la version en ligne (9ea7f08) avec Objets e5b7a07, Grand Nuage 90bd371, Métiers 2cb0471, Spawn 1.4.1 et Décor 1.2.1. Pack réuni 4 262 Ko, 4 367 Ko avec le donjon.
- Objets : FEU VERT visuel. Achat, pose, fabrication, retrait, réparation refusée sans éclat, outils en main, au sol, en icône.
- Grand Nuage : NON pour un défaut d'affichage. À l'arrivée de `/nuage aller`, le titre de la barre du haut recouvre le texte flottant du cœur (échelles 2 et 3). Encore présent dans le code de la 1.0.2.
- Métiers : rien vu de cassé, mais le numéro de version reste 1.1.0, comme celle en ligne.
- Donjon af5bdb1 : affichage bon, un défaut. Le souvenir choisi est oublié si le joueur quitte puis repart du gardien, sans message.

## Restant
1. Revoir le Grand Nuage et le donjon quand ils sont corrigés.
2. Pas vu : donjon à plusieurs, la montée et les brumes jouées en entier, la fin avec le pack ; Grand Nuage à l'échelle 4 ; pouvoir de la Pioche et de la Canne en action.
3. Limite de climat ailleurs que sur deux bords, vraie carte graphique, vrai compte Minecraft.

Les scripts du vrai client et les photos étaient hors du dépôt : ils disparaissent avec la machine. Le banc de la 10 (`pack/banc/`, branche `pack`) permet de les refaire.
