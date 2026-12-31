# Reprise : Ingénieur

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
| NuagineNuage (nouveau) | 1.0.1 | 90bd371, menus redessinés ; 1.0.2 (f5def44) après l'accord de la 7D |

Inchangés : Equilibre, Chat, Evenements, Tableau. Pas dans cette sortie : Ambiance (images à jour quand même), Arbre-cœur, Houe.

- Nuagine et NuagineAmeliorations sortent ensemble.
- Un petit complément, donné à Coordination et à Qualité, s'ajoute au moment de la sortie.
- Pour le Grand Nuage 1.0.2 : fusionner, relancer `nuage/fonds.py`, vérifier la version.

**Essais avec les 15 plugins ensemble** : progression 1 et 2, economie, iles, lies, menus, limite 1 et 2, Forge 1, coupure, 2, signaux, Grand Nuage `ensemble`, `dons`, `api` (avec un plugin témoin qui écrit « ACTION joueur DON n » dans le journal).

**Repoussé** : climat des îles (`correctifs/climat-iles.md`), à revoir avec les Ambiances.
