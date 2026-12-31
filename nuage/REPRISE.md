# État du Grand Nuage

**Rien n'est publié** : ni `distribution/`, ni serveur en ligne.
- **1.0.0** : commit c073a13, remplacée par la 1.0.1.
- **1.0.1** : commit **90bd371**, feu vert de Qualité, accord de Coordination. Référence de la prochaine sortie ; c'est Coordination qui publie, après Nuagine 0.6.1.
- **1.0.2** : code au commit f5def44. Pas jugée par Qualité, essais complets non terminés.

## En pause depuis le 31 décembre 2026
Reprendre au message « Reprise » de Coordination.

**Fait (1.0.2)** : dons sans fin codés, menu dessiné, essai `reve` sans échec avec deux robots, `recettes` sans échec ; corrections de fluidité mesurées sur le code d'avant le rêve (`foule`, 20 robots).

**Arrêté en route** : la suite complète sur f5def44. Aucun de ses résultats ne compte : tout est à relancer.

**Reste**
1. Sur f5def44 : `api`, `dons`, `chantier`, `recettes`, `reve`, `redemarrage` ; avec les plugins de l'étape 4, `ensemble`, `conservation`, `menu-perime`, `recolte` ; `coupure`, `week-end` ; reprise d'un fichier de la 1.0.1 ; mesure des ticks à vingt robots ; scénarios de Qualité (`nuage`, `nuage-foule`, `nuage-coupures`, `nuage-retour`).
2. Menu du rêve dans le vrai client, avec et sans le pack.
3. Dire à Qualité que seule 90bd371 est à publier, et que 383b8bf fait partie de la 1.0.2 (sa question est restée sans réponse à cause de la pause). Lui donner ensuite le commit final de la 1.0.2.
4. Donner ce commit à Objets, qui refera l'essai de la soie à deux.
5. Avis d'Économie sur les gouttes pendant le rêve : 1 pour 5 points, 20 par jour au plus. Question transmise à Coordination.
6. Compiler avec la branche de Nuagine 0.6.1 tant qu'elle n'est pas sur `main` : `./gradlew build -Pnuagine=<dossier plugin de cette branche>`.

## 1.0.2 : ce qui change
- `Etape.REVE` : après le dernier vœu, blé (1 point), bûches (2) et pierre (1), jamais complets. Une barre commune (`reve`, `reves` dans `nuage.json`) ; pleine, elle fait une annonce et un feu d'artifice, puis recommence en gardant le surplus. Même limite par jour, mêmes gouttes par point, même signal DON. Ni cadeau, ni récolte dorée, ni titre à l'écran.
- Fluidité, vingt robots, un tick mesuré : fin du 2e vœu 100 à 150 ms avant, sous 60 ms après (les recettes sont ajoutées au démarrage et bloquées jusqu'à l'étape 2, essai `recettes`). Un menu cliqué se redessine une fois par joueur, 5 ms par tick au plus ; le chantier suit une fois par seconde. Le tick à 492 ms vu par Qualité n'a pas été reproduit, ni ici ni chez elle (50 ms au pire avec 20 donneurs sur 90bd371) : cause non trouvée.

## 1.0.1 : essayée
Relue par l'Ingénieur (5e99a28) : rien à corriger. Depuis, seulement la ligne « Don de » au journal.
- **Branche `sauvegarde` fa30f44 (Nuagine 0.6.1)**, sans échec : `api`, `dons`, `chantier` ; avec niveaux, améliorations, métiers et quêtes : `ensemble`, `conservation`, `menu-perime`, `recolte` ; `coupure` à 4000 et 9500 ms. Vrai client, échelle 3 : don, achat refusé avant l'enregistrement, achat après.
- **Branche `sauvegarde` 1f9e27b**, sans échec : `week-end` (`ven` et `dim`), `redemarrage`, `coupure` à 200, 7600 et 8300 ms et avec un arrêt normal, reprise d'un fichier de la 1.0.0. Arrêt propre avec Nuagine 0.5.0.
- **Limite assumée** : une coupure brutale pendant l'enregistrement perd le don (vu à 8000 ms, début du point). `fenetre` : environ 0,1 s entre le joueur et `nuage.json` avec fa30f44, un seul joueur ; 0,15 s avant.
- **Depuis b0847ab** (b447f5a) : ordre d'enregistrement à l'arrêt, et réponse de `/nuage` si le nuage est endormi. Scénarios de Qualité rejoués avec `sauvegarde` df84741 : `nuage-retour` 14 sur 14, `nuage-coupures` 16 sur 18.
- **Les 2 contrôles restants sont des pertes sur coupure brutale** : don puis départ aussitôt (environ 8 s, jusqu'au point suivant), et arrêt interrompu entre les joueurs et les dons. Limite acceptée par Coordination. Le journal donne le total du joueur : marche à suivre dans README.md, essayée une fois.
- **Foule** (Qualité, 21 robots) : 16 sur 16. À surveiller : un tick à 174 ms et un à 492 ms pendant la rafale de dons, cause non prouvée ; Qualité fera une mesure à part.
- **Pas essayé** : beaucoup de vrais joueurs, serveur en ligne, mise à jour automatique.

## 1.0.0 : essayée avec les versions publiées
Nuagine 0.5.0, NuagineSpawn 1.2.1 et NuagineEquilibre 1.0.0, sur un monde existant et un monde neuf : `api`, `dons`, `conservation`, `chantier`. `api` demande un petit plugin de test qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`.

## 1.0.0 : essayée avec les plugins de l'étape 4
Niveaux, améliorations, métiers et quêtes ensemble (`ensemble`, plus `api`, `recolte`, `dons`, `conservation`, `menu-perime`, `chantier`). Lancer `api` en premier sur un serveur qui vient de démarrer : il lit tout le journal.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), clic sur le cœur. Menus illustrés aux échelles 2 et 4, et sans le pack : les deux vœux, tous les vœux exaucés, l'échoppe. À l'échelle 3 et en 1280 × 720 : le jardin, l'échoppe, les noms. Des dons à la souris à l'échelle 3.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2. `coupure` se lance en deux fois autour d'un redémarrage, avec `dons-par-jour: 1000`. Un point a lieu environ 8 s après un don : les essais l'attendent (`pt`). Un seul essai à la fois par serveur.

`foule` : vingt robots, `max-players` à 60 et `dons-par-jour: 1000`. Il ne mesure pas les ticks : il faut un petit plugin de test qui note les ticks de plus de 60 ms.

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
