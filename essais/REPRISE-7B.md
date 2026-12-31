# État de la Qualité 7B (contenu et vie du serveur)

Branche `qualite-2`, scénarios 100 à 149. Le banc est celui de la 7 : rien n'y est modifié.

## Mission 1 : les cinq plugins de la Vie, `etape-5` commit fcceeb1 (sans NuagineAmbiance)
Base : Nuagine 0.5.0, NuagineEquilibre 1.0.0, NuagineSpawn 1.2.1. **Contrôle terminé, verdict envoyé à Coordination.**

| Scénario | Contenu |
|---|---|
| `vie-cadeau` | rafales, même compte deux fois, coupure au clic, minuit, inventaire plein, redémarrage, kill -9 |
| `vie-chat` | joueurs ordinaires, sourdine, modérateur, ignorer, textes piégés, prix du marché |
| `vie-evenements` | concours de bûcherons à quatre, pluie, calendrier, arrêt et kill -9 en plein événement |
| `vie-concours` | mine, récolte et pêche à deux, scores et gains exacts |
| `vie-reglages` | réglages, tableau de score, boutons des menus, avec et sans le pack |
| `vie-maj` | vraie mise à jour, kill -9, retour arrière, réinstallation |
| `vie-foule` | vingt joueurs en même temps ; à lancer seul |

Les scénarios existants passent aussi avec ces plugins, charge à 20 robots comprise.

## Relancer
```
essais/lancer.sh vie-cadeau vie-chat --branche vie/cadeau=fcceeb1 --branche vie/evenements=fcceeb1 --branche vie/chat=fcceeb1 --branche vie/tableau=fcceeb1 --branche vie/reglages=fcceeb1
```
- `vie-cadeau` déplace le fuseau pour changer de jour : ne pas le lancer juste avant 10 h ou 11 h UTC.
- Un menu agit un instant après le clic : attendre avant de le fermer, sinon le clic est perdu.
- Pour écouter tableau et chat dès l'arrivée, brancher l'écoute avant la fin de `entrer()`.
- `moments` a raté une fois (« il la rejoint à son retour ») avec cinq serveurs lancés en même temps, puis réussi deux fois avec un ou deux.

## Vie rejouée sur la base en ligne (NuagineSpawn 1.3.0, NuagineDecor 1.1.0)
`vie-maj`, `vie-cadeau`, `vie-reglages`, `maj-spawn`, `habitants`, `vie-concours`, `vie-foule` et `vie-evenements` passent. `vie-evenements` avait raté deux fois avec d'autres serveurs lancés (robot qui compte mal, puis qui ne pose pas ses bûches), puis 20/20 seul. `vie-chat` et la charge n'ont pas été rejoués sur cette base. La Vie 1.0.0 est en ligne.

## Mission 2 : NuagineObjets 7c13d78 avec Nuagine 0.6.1 fa30f44
La version 1.1 la remplace ; la 7E la contrôle. Mes scénarios sur 7c13d78 :

| Scénario | Résultat |
|---|---|
| `objets` : matières, plafond, rafales, pose, fabrication, marché, pouvoir | 27/27 |
| `objets-coupures` : huit gestes coupés par kill -9 (`DELAIS=0,4,14` : secondes avant la coupure) | aucun objet en double ; pertes à 0 et 4 s, déjà documentées ; aucune à 14 s |
| `objets-maj` : vraie mise à jour, retour à l'ancien Nuagine, retour | 13/13 |
| `objets-foule` : vingt Forges, vingt pioches ; à lancer seul | 7/7, tick moyen 7 ms au plus haut |
| `objets-divers` : inventaire plein, autre jour, même compte deux fois, réparation | 12/12 |
| `terrain` : délai avant de voir une île neuve ; à lancer seul | 1 joueur : 2 s ; vingt à la même seconde : 30 à 45 s, déjà vrai avec les versions publiées (robots sur la même machine que le serveur) |

`charge` et `maj-spawn` passent aussi avec ce lot. Pas essayé : l'enclume et les autres établis, le donjon, l'aspect des images.

Pièges : une seule question à la fois à la console (en parallèle, les réponses se mélangent) ; une vente n'apparaît au marché qu'après le point de sauvegarde (une dizaine de secondes) ; `/objets nettoyer` garde les fabrications en cours ; à vingt îles neuves, attendre que les robots reçoivent le terrain.

## Mission 3 : NuagineChat et NuagineEvenements 1.0.1, `etape-5` commit 2fa8479
Base : versions en ligne (Nuagine 0.5.0, Spawn 1.3.0, Decor 1.1.0, Vie 1.0.0). **Contrôle terminé, verdict envoyé.**

| Scénario | Résultat |
|---|---|
| `vie-moderation` : équipe protégée, sanctions de l'équipe intouchables, bannissements | 29/29 |
| `vie-ecrits` : sourdine sur les panneaux et les livres | 5/5 |
| `vie-maison` : une place par connexion au concours, trois maisons | 8/8 |
| `vie-maj2` : mise à jour depuis la 1.0.0, fichiers d'origine puis modifiés, retour arrière | 12/12 |
| `vie-chat`, `vie-evenements`, `vie-concours`, `vie-foule` | 19/19, 20/20, 7/7, 9/9 |

Pas essayé : IPv6 (absent de la machine d'essai), CoreProtect. Avec Nuagine 0.6.1 : voir la mission 4.

- `aides-7b/adresses.js` donne à chaque robot sa propre adresse locale : obligatoire pour un concours à plusieurs, sinon tous comptent pour une seule maison.
- Pour un score, l'arbitre est le compteur du jeu (`scoreboard`), pas le robot : il se trompe parfois d'un bloc.

## Mission 4 : la grande mise à jour, fichiers exacts de `publication-060` 9ea7f08 (13 plugins, Nuagine 7be615c)
Partage avec la 7 : elle envoie le verdict commun. Ma part :

| Scénario | Résultat |
|---|---|
| `terrain` (à lancer seul) | seul : 0,4 s ; vingt ensemble : 0,8 à 3,6 s jusqu'à voir l'île ; vingt dès l'ouverture d'un monde neuf (`VITE=1`) : 4,0 à 4,8 s |
| `reserve` (à lancer seul) | terrain d'avance presque prêt en 14 s, fini vers 32 s ; environ 146 Mo sur le disque |
| `charge` à 5, 10 et 20 | 13/13, tick moyen 6 ms à vingt |
| `vie-metiers` : concours, métiers, butin doublé, limite de vente, tableau | 20/20 |
| `vie-moderation`, `vie-ecrits`, `vie-maison`, `vie-chat`, `vie-cadeau`, `vie-reglages`, `vie-concours`, `vie-maj2`, `vie-foule` | tout réussi |
| `vie-evenements` | **19/20, deux fois, dont une seul sur la machine.** Contrôle raté : « le tricheur a bien posé et recassé des bûches » (0 posée). La triche « poser puis recasser » n'est donc pas vérifiée pendant un concours sur ce lot. Cause non trouvée : robot ou vrai défaut |

`vie-maj2` garde Nuagine 0.5.0 : la mise à jour de tout le lot est l'affaire de `33-vieille-config` et `32-maj-spawn` (la 7).

## PAUSE demandée par la personne
Aucun essai ni serveur en cours. Ne rien commencer avant le message « Reprise » de Coordination.

- **Réussis** sur 9ea7f08 : tout le tableau de la mission 4, sauf la ligne `vie-evenements`.
- **Raté** : un contrôle de `vie-evenements`, à expliquer en premier. Il passait 20/20 avec les versions en ligne et, seul, avec df84741.
- **Interrompu** : aucun.
- **Restants** :
  1. trouver pourquoi le robot ne pose aucune bûche, puis rejouer ;
  2. envoyer ma part du verdict à la 7 (pas encore fait) ;
  3. comparer le temps par tick à 20 joueurs entre les 9 plugins en ligne et les 13 nouveaux, coup sur coup sur la même machine, avec `terrain` à vingt (demande de Coordination, pas commencée).
- Grand Nuage et Aventure : 7D. Objets 1.1 et Arbre-cœur : 7E.
