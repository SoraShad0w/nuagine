# Reprise : Ingénieur

**Repris le 2 janvier 2027**, branche `pole/ingenieur`.

- **Fait le 2 janvier :** `outils/publier.py` lit `paper-plugin.yml` (NuagineDecor) ; installation et retour arrière de la prochaine sortie répétés en local. Liste à suivre : `ouverture/PROCHAINE-SORTIE.md`.
- **En pause depuis le 2 janvier**, un seul pôle actif à la fois jusqu'à dimanche. Attendre le message du Chef de projet.
- **En cours :** rien, aucun essai ouvert.
- **Reste :** corriger les défauts que Qualité trouverait dans a6d8ef5 ; puis assembler la sortie suivante (Arbre-cœur, ambiances, Houe, Spawn 1.5.0), puis le donjon.
- **Fait :** assemblage fini et figé au commit a6d8ef5, Grand Nuage 1.0.2 compris. Les commits suivants ne touchent que `ingenierie/`. Commit donné à Coordination, à la 7 et à la 7F.
- **En attente :** contrôle de Qualité (menus de la Forge et du Grand Nuage au vrai client, charge à 20 joueurs, coupures), puis publication par Coordination.
- **Reste pour l'Ingénieur :** corriger les défauts trouvés. Sortie suivante : Arbre-cœur (`iles` 3997531, essayé par la 13 avec Nuagine 0.6.2) et Houe.

**Cette branche est l'assemblage de la prochaine sortie**, à partir de main 9ea7f08. `distribution/` n'est pas touché : Coordination publie.

| Plugin | Version | Origine |
|---|---|---|
| Nuagine | 0.6.2 | ici, images d'`interface` 17a4df2 |
| NuagineAmeliorations | 1.1.0 | ici (demande Nuagine 0.6.2) |
| NuagineMetiers | 1.1.1 | 2cb0471, images |
| NuagineNiveaux, NuagineQuetes, NuagineCadeau, NuagineReglages | 1.0.1 | images (Niveaux : nuage pâle au classement vide) |
| NuagineSpawn | 1.4.1 | 56b6c6e |
| NuagineDecor | 1.2.1 | 1621070 |
| NuagineObjets (nouveau) | 1.1.0 | e5b7a07, menus redessinés avec `outils/dessin.py` |
| NuagineNuage (nouveau) | 1.0.2 | 16e7544, menus redessinés |

Inchangés : Equilibre, Chat, Evenements, Tableau. Pas dans cette sortie : Ambiance (images à jour quand même), Arbre-cœur, Houe.

- Nuagine et NuagineAmeliorations sortent ensemble.
- Un petit complément, donné à Coordination et à Qualité, s'ajoute au moment de la sortie.

**Essais avec les 15 plugins ensemble** : progression 1 et 2, economie, iles, lies, menus, limite 1 et 2, Forge 1, coupure, 2, signaux, Grand Nuage 1.0.2 : `api` (avec un plugin témoin qui écrit « ACTION joueur DON n » dans le journal), `dons`, `conservation`, `ensemble`, `reve`, `recettes`, `menu-perime`, `chantier`, `recolte`, `coupure`. Pas rejoués : `foule`, `week-end`.

**Repoussé** : climat des îles (`correctifs/climat-iles.md`), à revoir avec les Ambiances.
