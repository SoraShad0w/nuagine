# Le donjon : choix techniques

Une page, avant tout code. « Calculé » veut dire non mesuré.

**Une copie par groupe.** Dans un donjon partagé, l'énigme serait déjà résolue, les monstres déjà battus et les portes déjà ouvertes par d'autres. La copie est construite une fois pour toutes dans un monde vide à part, `nuagine_aventure`, à 512 blocs des autres. On ne reconstruit jamais les murs : on remet en place une liste courte de portes, lanternes et mousses.

**Trois groupes en même temps, 12 joueurs au plus.** Le serveur a 2 cœurs, 4 096 Mo et 20 places. Monde du donjon en vue 5 et simulation 3 : 121 morceaux de terrain autour d'un joueur, contre 289 sur une île en vue 8 (calculé). Un joueur au donjon devrait donc coûter moins qu'ailleurs. Au plus 14 monstres et une quarantaine de décors animés par groupe. Si tout est pris : une file d'attente, on continue à jouer et Kitsu prévient ; 60 secondes pour accepter. Le nombre de copies est un réglage, à confirmer par une mesure à 20 robots.

**L'inventaire n'est jamais touché.** On entre avec ses affaires, rien n'est retiré ni rangé : il n'y a donc rien à perdre ni à rendre. L'équipement n'a simplement aucun effet sur la difficulté, et rien ne s'use.

| Il arrive ceci | Ce qui se passe |
|---|---|
| Plus de vie, chute | Le coup mortel est annulé : pas de mort, retour à la dernière lanterne, vie pleine. Par sécurité, une vraie mort garde aussi l'inventaire |
| Déconnexion | Nuagine ramène déjà au spawn quiconque revient hors du monde des îles. La place est gardée 5 minutes ; un bouton « Reprendre » ramène au groupe |
| Tout le groupe parti ou immobile 5 min | La copie est libérée |
| Redémarrage prévu | Plus d'entrée 20 minutes avant ; à l'arrêt, tout le monde est ramené |
| Plantage | Les joueurs reviennent au spawn. La dernière lanterne est enregistrée : on reprend là, le même jour. Au démarrage, chaque copie est remise à zéro |
| Coffre et plantage | Les points d'une salle et leur date s'écrivent ensemble. Les récompenses vont dans un sac d'aventure en base, avec un numéro de partie payé une seule fois. Retrait selon la règle commune (crédit après sauvegarde), à fixer avec l'Ingénieur |
| Inventaire plein | Le sac garde tout, sans limite de temps |
| Départ de l'île, joueur banni, plugin voisin absent | L'aventure ne dépend pas de l'île. Sans NuagineMetiers : pas de points. Sans Objets : pas de matières. Le reste marche |

**Rien à voler.** Tout est interdit dans ce monde, sauf une liste courte : marcher, frapper une brume, toucher une cloche, une lanterne ou Kitsu. Pas de coffre réel (c'est un menu), pas de butin, pas d'objet jeté au sol. Explosions, feu, pousse et apparitions naturelles coupés. Les actions du donjon ne comptent pas pour les autres métiers ni les quêtes : Nuagine ne compte que dans le monde des îles.

**Triche.**
- Perles, fruits de chorus, élytres, tridents, charges de vent, lits, seaux, bateaux, blocs, arcs et potions : refusés avec un message court. Les effets de potion sont suspendus à l'entrée et rendus à la sortie.
- Vol avec un client modifié : chaque salle est fermée et le serveur vérifie des étapes dans l'ordre. Arriver en haut du puits sans être passé par les racines ramène à la lanterne. Il n'y a donc rien à gagner à voler.
- Plusieurs comptes, joueurs inactifs : une salle ne paie que ceux qui y ont fait un geste utile et qui étaient là dès le départ.

## Ce qu'il me faudrait des autres (rien n'est demandé avant l'accord)
| À qui | Quoi |
|---|---|
| Métiers | un 7e métier `AVENTURIER`, qui reçoit ses points de l'action `AVENTURE` déjà possible avec `api.action` ; une 7e carte dans le menu ; le pouvoir au niveau 25 |
| Objets | donner des éclats et des pétales cristallisés, en respectant leurs maximums par jour |
| Vie du serveur | les titres « Maître aventurier » et « Oreille fine » |
| Spawn | rien : la place de Kitsu est prête (`pnj.kitsu` dans `spawn/positions.yml`) |
| Ingénieur | la méthode commune de crédit sans perte ni copie |

## Points à vérifier en premier
1. Mesurer trois copies pleines, avec îles et Grand Nuage actifs. 2. Le Veilleur en modèle du pack : 6 à 8 pièces animées, à la place des 700 cubes de la maquette. 3. Le ciel rose vient d'un réglage de biome : à poser sur le vrai monde sans toucher aux îles.
