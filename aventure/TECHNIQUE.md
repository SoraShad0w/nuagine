# Le donjon : choix techniques

Avant tout code. « Calculé » veut dire non mesuré. Relu par l'Ingénieur le 31 décembre 2026, ses corrections sont intégrées.

**Une copie par groupe.** Dans un donjon partagé, l'énigme serait déjà résolue, les monstres déjà battus et les portes déjà ouvertes par d'autres. La copie est construite une fois pour toutes dans un monde vide à part, `nuagine_aventure`, à 512 blocs des autres, sans sauvegarde automatique. On ne reconstruit jamais les murs : on remet en place une liste courte de portes, lanternes et mousses.

**Trois groupes au plus, 12 joueurs. On commence à deux copies** (`copies: 2`), trois après la mesure. Le serveur a 2 cœurs, 4 096 Mo et 20 places. Monde du donjon en vue 5 et simulation 3 : 121 morceaux de terrain autour d'un joueur, contre 289 sur une île en vue 8 (calculé). Un joueur au donjon devrait donc coûter moins qu'ailleurs. Au plus 14 monstres et une quarantaine de décors animés par groupe. Si tout est pris : une file d'attente, on continue à jouer et Kitsu prévient ; 60 secondes pour accepter.

**L'inventaire n'est jamais touché.** On entre avec ses affaires, rien n'est retiré ni rangé : il n'y a donc rien à perdre ni à rendre. L'équipement n'a simplement aucun effet sur la difficulté, et rien ne s'use : usure et faim annulées. Le mode de jeu ne change pas, et tout bonus du donjon est temporaire (`addTransientModifier`).

| Il arrive ceci | Ce qui se passe |
|---|---|
| Plus de vie, chute | Le coup mortel est annulé : pas de mort, retour à la dernière lanterne, vie pleine. Par sécurité, une vraie mort garde aussi l'inventaire |
| Déconnexion | Nuagine ramène déjà au spawn quiconque revient hors du monde des îles, mais n'essaie qu'une fois. En plus : **une ronde chaque seconde** renvoie au spawn tout joueur présent dans ce monde sans partie en cours (hors admin). La place est gardée 5 minutes ; un bouton « Reprendre » ramène au groupe |
| Sortie par `/ile`, `/spawn` ou un admin | Une seule fonction de sortie, appelée au changement de monde et au départ du serveur |
| Chute dans le vide | Annulée par nous : la protection de Nuagine ne joue que dans le monde des îles |
| Tout le groupe parti ou immobile 5 min | La copie est libérée |
| Redémarrage prévu | Plus d'entrée 20 minutes avant. Rien à faire à l'arrêt : l'arrivée suivante ramène au spawn |
| Plantage | Les joueurs reviennent au spawn. La dernière lanterne est enregistrée : on reprend là, le même jour. Au démarrage, chaque copie est remise à zéro |
| Coffre et plantage | Voir « Récompenses » |
| Inventaire plein | Le sac garde tout, sans limite de temps |
| Départ de l'île, joueur banni, plugin voisin absent | L'aventure ne dépend pas de l'île. Sans NuagineMetiers : pas de points. Sans Objets : pas de matières. Le reste marche |

**Récompenses sans perte ni copie.** Une seule ligne en base par joueur : date, salles payées, dernière lanterne, souvenirs et sac. Elle s'écrit en entier ou pas du tout.
- *Gagner* : les pétales passent par `api.gagner(joueur, n, ligne)`, le sac se remplit dans la même ligne.
- *Retirer du sac* : vérifier la place, marquer « retrait en cours », écrire la ligne sans l'objet, attendre la confirmation, donner, demander un point de sauvegarde. En cas d'échec ou de départ, rajouter l'objet au sac actuel, jamais remettre une ancienne copie. Au pire, une coupure fait manquer un objet, noté au journal ; jamais deux.
- *Contenu du sac* : « type et nombre ». La matière est demandée au plugin Objets au moment du retrait ; s'il est absent, elle attend.
- *Points du métier* : NuagineMetiers ne les écrit que toutes les 30 secondes. Il devra écrire tout de suite pour l'action `AVENTURE`, signalée juste avant notre écriture.

**Rien à voler.** Tout est interdit dans ce monde, sauf une liste courte : marcher, frapper une brume, toucher une cloche, une lanterne ou Kitsu. Pas de coffre réel (c'est un menu), pas de butin, pas d'objet jeté au sol (refus selon le monde, pas selon la partie : au départ d'un joueur, le jeu jette l'objet tenu par la souris). Lits et ancres interdits. Explosions, feu, pousse et apparitions naturelles coupés. Les actions du donjon ne comptent pas pour les autres métiers ni les quêtes : Nuagine ne compte que dans le monde des îles.

**Triche.**
- Perles, fruits de chorus, élytres, tridents, charges de vent, lits, seaux, bateaux, blocs, arcs et potions : refusés avec un message court. Le blocage des téléportations filtre par cause et laisse passer celles des plugins.
- Effets de potion déjà actifs : on n'y touche pas, ils s'éteignent seuls. Au pire, le puits est plus facile ce jour-là.
- Vol avec un client modifié : chaque salle est fermée et le serveur vérifie des étapes dans l'ordre. Arriver en haut du puits sans être passé par les racines ramène à la lanterne. Il n'y a donc rien à gagner à voler.
- Plusieurs comptes, joueurs inactifs : une salle ne paie que ceux qui y ont fait un geste utile et qui étaient là dès le départ.

## Demandes à la discussion 1
Coordination les transmet en une fois, après la sortie de l'étape 4.
1. **7e métier `AVENTURIER`** dans NuagineMetiers : une 7e carte dans le menu, les 200 niveaux et les dix paliers de `CONCEPT.md`, partie 4.
2. **Action `AVENTURE`** : `api.action(joueur, "AVENTURE", n)` donne n points d'Aventurier.
3. **Écriture immédiate** des points pour cette action, sans attendre les 30 secondes.
4. **Confirmation d'écriture et demande de point de sauvegarde** : déjà prévues, il me faut seulement leurs noms dans `API.md`.

## Demandes aux autres
| À qui | Quoi |
|---|---|
| Objets | donner des éclats et des pétales cristallisés, dans leurs maximums du jour (question posée) |
| Vie du serveur | afficher les titres du métier et « Oreille fine » |
| Spawn | rien : la place de Kitsu est prête (`pnj.kitsu` dans `spawn/positions.yml`) |

## Points à vérifier en premier
1. Mesure par Qualité : 2 cœurs, mémoire réelle, 20 robots dont 12 au donjon, îles actives, 10 minutes, avec 0, 2 puis 3 copies. Accepté si 95 % des tours durent moins de 40 ms et si la mémoire ne grimpe pas. 2. Le Veilleur en modèle du pack : 6 à 8 pièces animées, à la place des 700 cubes de la maquette. 3. Le ciel rose vient d'un réglage de biome : à poser sur le monde du donjon seulement. 4. La bordure d'île de Nuagine se réaffiche-t-elle après un aller-retour ?
