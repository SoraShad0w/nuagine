# Plan technique : `NuagineObjets`

Plugin séparé, dossier `objets/plugin/`, `depend: [Nuagine]`. Il ne dépend pas des autres : si Métiers, Quêtes ou Grand Nuage manquent, seule la matière concernée ne tombe pas.

## Format des modèles (vérifié)
- Sources : [notes de la 25w45a et de la 25w46a](https://minecraft.wiki/w/Java_Edition_25w46a), [format des modèles](https://minecraft.wiki/w/Model), et le client 1.21.11 lui-même.
- La 1.21.11 (pack 75) accepte des cubes tournés sur plusieurs axes et de n'importe quel angle. Cubes entre -16 et 32 unités.
- Nouveau : les images d'objets ont leur propre planche. Un modèle ne peut pas mélanger `textures/item` et `textures/block`. Outils et matières utilisent `item` ; la Forge utilise `block`, plus propre vue de loin.
- `outils/verifier.sh` fait lire nos fichiers par le vrai code du jeu : 20 modèles et 8 objets acceptés, et un fichier faussé exprès est bien refusé.
- `outils/banc.sh` les montre dans le **vrai client 1.21.11** : Forges posées, outils en main, icônes, objets du jeu inchangés. Aucune image manquante vue. Les mouvements, les sons et les pouvoirs n'y sont pas : il faut le plugin.

| Modèle | Cubes | | Modèle | Cubes |
|---|---|---|---|---|
| Pioche | 57 | | Socle de la Forge | 72 |
| Houe | 73 | | Cœur | 24 |
| Hache | 82 | | Anneau (deux fois) | 12 |
| Canne | 54 (44 lancée) | | Éclats flottants | 23 |
| Éclat, soie, pétale | 41, 36, 53 | | Forge en objet | 96 |

## Comment c'est fait
- **Objet** : objet du jeu + `custom_model_data` (`nuagine:pioche`) + marque cachée avec un numéro unique. Le pack remplace `assets/minecraft/items/diamond_pickaxe.json` et sept autres, qui gardent l'image d'origine par défaut. Aucun autre plugin ne doit fournir ces huit fichiers : Nuagine garde le premier arrivé.
- **Forge** : un bloc barrière + cinq `item_display` non enregistrés (socle, cœur, deux anneaux, éclats), recréés au chargement de la zone.
- **Mouvement** : le serveur envoie une position d'arrivée toutes les 2 à 3 secondes et le client dessine le trajet (`setInterpolationDuration`). Un anneau tourne d'un tiers de tour au plus par envoi, sinon il repartirait en arrière. Rien n'est envoyé si aucun joueur n'est à moins de 24 blocs.
- **Objet prêt** : un `item_display` de plus, caché à tous sauf au propriétaire (`setVisibleByDefault(false)`, `showEntity`).
- **Noms** : nos fichiers sont dans `assets/nuagine_objets/`, selon la règle « nuagine_xxx » de l'API. À ajuster si le pôle Pack de textures en choisit une autre.
- **Pioche** : vitesse du diamant, ralentie par un attribut porté par l'objet ; l'accroupissement annule ce ralentissement. Blocs en plus : `Player#breakBlock` au battement suivant, avec un drapeau contre les appels en boucle.
- **Hache** : recherche de proche en proche (512 bûches regardées, 64 coupées au plus), puis une bûche tous les 14 battements par la casse normale du jeu : protections, métiers et quêtes suivent. Il faut 4 feuilles qui ont poussé.
- **Canne** : au retour du fil, vitesse donnée aux objets au sol ; ceux qui se coincent finissent aux pieds du joueur.
- **Houe** : casse normale du jeu, une graine retirée de `BlockDropItemEvent` avant tout autre plugin (sinon prise dans l'inventaire), puis la culture est reposée. Un plant tous les 10 battements au plus.
- **Matières** : `ActionEvent` vers une jauge par joueur. Le lien entre action et matière est dans `config.yml`.
- **Données** : `j:<joueur>` (jauges, compteurs du jour, objets à livrer), `fab:<joueur>` (fabrication), `i:<île>` (place de la Forge).
- **Code** : `Jeu` (matières, fabrication), `Forge` (bloc, images, mouvement), `Pioche`, `Hache`, `Canne`, `Houe`, `Outils` (usure commune), `Objets` (création, établi et enclume), `MenuObjets`, `NuagineObjets` (démarrage, version de Nuagine).

## Ce qui manque à l'API
La sauvegarde sûre des objets et `pose(Block)` sont livrés, comme les signaux `QUETE` et `METIER`. `DONJON` est prêt chez Aventure. Avec un Nuagine plus ancien, le plugin se met en pause.

| Demande | À qui | Pourquoi |
|---|---|---|
| `api.action(p, "DON", points)` à chaque don | Grand Nuage | Soie de nuage |

`METIER` est déjà signalé, mais une seule fois si le joueur gagne plusieurs niveaux d'un coup : acceptable. Le reste (menus, îles, pétales, pack réuni) suffit.

## Coût en performance (estimé, à mesurer)
| Élément | Coût |
|---|---|
| Pioche | Un joueur casse environ 2 blocs par seconde, comme avec une pioche en diamant |
| Hache | Une recherche par arbre, 64 bûches au plus, puis moins de 2 blocs par seconde |
| Canne | Une recherche d'objets par lancer, 1 par seconde au plus |
| Forge | 5 entités sans calcul de monde. Mesuré avec 20 joueurs et 20 Forges qui travaillent : 0,37 ms par seconde pour le serveur, 74 octets par seconde et par joueur. Rien si personne n'est à 24 blocs |
| Pack | 218 Ko, dont les sept fonds de menu |

Rien n'est lu ni écrit sur le disque par le fil principal, sauf l'inventaire du joueur au lancement et au retrait, comme à la boutique.

## Étapes
1. L'API publiée avec `pose` et `ecrire` ; style choisi.
2. Matières, menu `/objets`, Forge, Pioche. Essais avec robots : protection, arrêt brutal, double clic, deux joueurs, établi et table de forgeron. Vérification dans le vrai client, avec et sans pack.
3. Canne et Hache, une fois les signaux `DON` et `QUETE` en place.
4. Houe : version 1.2, fermée par `bientot: [houe]` jusqu'à l'accord d'Économie.
5. Mesure des vrais gains par heure, puis réglage de `config.yml`.
