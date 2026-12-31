# Objets et machines : le concept

**En une phrase :** en jouant normalement, tu trouves trois matières du thème ; la Forge de l'aube, posée sur ton île, les transforme en quatre outils beaux et pratiques.

Première version : 1 machine, 3 matières, 4 outils. Images dans `apercus/`. La Forge, la Pioche, la Hache et la Canne sont codées, voir `REPRISE.md`. Tous les nombres sont des réglages, calculés avec `outils/effet.py` ; aucun gain n'est encore mesuré en jeu.

![Les objets](apercus/objets.png)

## Ce qu'un débutant voit
1. Il mine. Au 20e bloc, un éclat d'aube sort de la pierre : « Un éclat d'aube ! La Forge saura quoi en faire. » (clic : ouvre `/objets`)
2. `/objets` (aussi dans le menu « Activités ») montre la Forge et les quatre outils en image, avec ce qui manque.
3. Avec 5 éclats et 1 500 ✿, il achète la Forge dans ce menu, dès sa première ou deuxième heure, et la pose sur son île.
4. Il lance la Pioche de l'aube : le cristal s'illumine, et l'outil est prêt 10 minutes plus tard, même s'il se déconnecte.

## Les matières
Une jauge avance à chaque action et donne la matière quand elle est pleine. Pas de tirage au sort : personne n'a de malchance.

| Matière | On la gagne en | Rythme | Maximum par joueur et par jour |
|---|---|---|---|
| Éclat d'aube | minant de la pierre ou des minerais | 1 tous les 150 blocs (le tout premier au 20e) | 15 |
| Soie de nuage | donnant au Grand Nuage | 1 tous les 20 points donnés | 5 (limite de dons : 100 points) |
| Pétale cristallisé | finissant une quête du jour, montant un métier, réussissant un donjon | 1 par quête, 1 par niveau, 1 pour la première réussite du jour (avec 5 éclats) | 3 quêtes + 5 niveaux ; 8 en tout. Donjons : 5 par semaine |

La boutique ne les achète jamais : elles ne créent aucun pétale. Si le Grand Nuage n'est pas encore ouvert, la soie vient de la pêche (1 toutes les 5 prises), en changeant une ligne de réglage.

## La Forge de l'aube
Une seule par île, commune à toute l'équipe. **Chaque joueur a sa propre fabrication** : on ne se gêne pas et on ne se vole pas. Une fabrication à la fois par joueur.

| Fabriquer | Éclats | Soie | Pétales cristallisés | Autre | Durée | Régulier (2 h par jour) | Débutant (1 h par jour) |
|---|---|---|---|---|---|---|---|
| Forge | 5 | | | 1 500 ✿ | tout de suite | jour 1 | jour 1 |
| Pioche de l'aube | 24 | | 4 | 3 fers, 2 bâtons | 10 min | jour 2 | jour 5 |
| Canne aux nuages | 4 | 12 | 3 | 3 bâtons, 2 ficelles | 20 min | jour 3 | jour 6 |
| Houe des semis | 8 | 10 | 4 | 2 fers, 2 bâtons | 20 min | jour 5 | jour 9 |
| Hache du bûcheron | 16 | 6 | 6 | 3 fers, 2 bâtons | 30 min | jour 6 | jour 12 |

![La Forge](apercus/forge.jpg)

![Le menu de la Forge](apercus/menu-et-inventaire.png)

## Le style : magique, aux couleurs du serveur
Cristaux d'aube, or, runes et étoiles gravées, pétales et petits nuages. La Forge n'est pas un fourneau : c'est un autel avec un cœur de cristal qui flotte. Deux anneaux et des éclats tournent lentement autour.

### Les effets en jeu
| Moment | Ce qu'on voit | Ce qu'on entend |
|---|---|---|
| Forge au repos | Le cœur monte et descend doucement, les anneaux tournent lentement | Rien |
| Fabrication en cours | Cœur plus lumineux, runes qui montent, quelques étincelles | Un tintement de cristal toutes les 10 s environ, audible de près |
| Objet prêt | **Une seule fois** : petite gerbe d'étoiles et de pétales, puis l'outil tourne au-dessus du cœur jusqu'au retrait, visible par son propriétaire seulement | Trois notes douces, pour le propriétaire seulement |
| Éclat trouvé | 3 étincelles sur le bloc | Un tintement léger |
| Pouvoir d'un outil | 2 ou 3 étincelles ou pétales par bloc, vus à 16 blocs au plus | Le son normal du bloc |
| Outil usé | Plus aucun effet | Une note grave, une seule fois |

Un joueur peut couper ces effets dans `/objets`.

## Les outils
![Les outils en main](apercus/en-main.jpg)

**La règle :** un outil de l'aube fait gagner des gestes, pas une fortune. Il ne rapporte jamais nettement plus que le meilleur outil enchanté du jeu. Il ne prend aucun enchantement, donc jamais « 3 blocs » et « Fortune » ensemble.

| Outil | Pouvoir exact | Limites | Usure |
|---|---|---|---|
| **Pioche de l'aube** | Casse le bloc visé, plus un au-dessus et un en dessous (à gauche et à droite si on vise le sol ou le plafond) | 1,5 s par coup sur la pierre. Accroupi : 1 seul bloc, à la vitesse du diamant. Pierres et minerais seulement, jamais l'obsidienne ni un bloc posé à la main | 6 000 blocs |
| **Houe des semis** | Clic droit sur une culture mûre : elle est récoltée et replantée avec une graine de la récolte | 2 plants par seconde. Blé, carottes, patates, betteraves, verrues | 4 000 plants |
| **Hache du bûcheron** | Casse la première bûche : le reste de l'arbre tombe tout seul, du bas vers le haut | 1 bûche toutes les 0,7 s, 64 bûches au plus, un arbre à la fois. Vrais arbres seulement, jamais une maison. Accroupi : hache normale. Si le joueur casse autre chose, l'arbre attend | 2 000 bûches |
| **Canne aux nuages** | Pêche normalement. En ramenant le fil, attire aussi les objets au sol à 5 blocs du bouchon | Son île seulement, 32 piles par lancer, jamais l'objet qu'un autre joueur vient de jeter | 500 lancers |

**Usés, ils ne cassent pas.** Ils s'éteignent, puis se réparent à la Forge : 1 éclat (pioche, hache) ou 1 soie (houe, canne) par quart d'usure.

**Échange :** outils et matières se donnent et se vendent au marché entre joueurs. Le prix vient des joueurs, aucun pétale n'est créé.

## Effet sur les gains
Calcul relu par la discussion Économie. Cibles de l'économie : 1 500 / 4 000 / 10 000 ✿ par heure. Prix version 2, calcul et non mesure.

| Outil | Sans | Avec | À retenir |
|---|---|---|---|
| Pioche, débutant (fer) | 1 200 | 1 230 à 1 480 | reste sous 1 500 |
| Pioche, régulier (diamant) | 3 600 | 3 610 à 4 100 | au niveau de la cible |
| Pioche, avancé (Efficacité V, Fortune III) | 10 000 | 5 100 à 5 700 | il garde sa pioche pour gagner, et prend la nôtre pour creuser et construire |
| Houe, champ de 700 verrues | 4 900 | 4 900 | 10 min de travail au lieu de 14 |
| Houe, champ de 6 000 verrues | 12 900 | 17 300 | **au-dessus de la cible**, voir plus bas |
| Hache, 40 pousses | 4 070 | 4 070 | 18 min de travail au lieu de 26 |
| Hache, 200 pousses | 5 660 | 7 990 | proche d'une hache Efficacité V (7 670) |
| Canne | inchangé | inchangé | évite de perdre des objets |

Sur un générateur d'un seul bloc, la Pioche est plus lente que le diamant : le joueur s'accroupit et retrouve la vitesse normale.

Pour les cultures et le bois, c'est la pousse qui limite les gains : l'outil libère du temps. **Point à surveiller :** les champs géants de verrues dépassent déjà la cible sans la houe (22 600 avec Fortune III). C'est la limite de vente par île qui les tient, donc **la houe ne doit pas sortir avant elle**.

## Décidé
- **Style** choisi par la personne : magique, violet, rose et or. Forge spectaculaire, pioche sobre, Hache à deux ailes, Canne à lune et petit nuage.
- **Ordre de sortie** : Forge et Pioche, puis Canne et Hache, puis Houe. La Hache et la Houe attendent la limite de vente par île.

## À choisir
La Houe : A, le dessin actuel, ou B, accordé à la Hache et à la Canne choisies.

![Houe, deux dessins](apercus/choix-houe.jpg)

## Plus tard
Métier à nuages (tenues), Alambic à pétales (potions). Rien n'est commencé.
