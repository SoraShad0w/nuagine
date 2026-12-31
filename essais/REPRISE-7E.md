# État de la Qualité 7E (Objets 1.1, puis Arbre-cœur)

Branche `qualite-5`, scénarios 250 à 299. Le banc commun n'est pas modifié ; mes raccourcis sont dans `aide/objets.js`.

| Scénario | Contenu |
|---|---|
| `objets-hache` | arbre planté à la main, sac plein, hache jetée, déconnexion, deux haches, extinction, bord de l'île protection levée |
| `objets-canne` | comptes exacts, 40 piles, deux cannes sur les mêmes objets, four |
| `objets-arret` | arrêt normal et kill -9 pendant une livraison, un lancement, un retrait, une réparation, un rangement |
| `objets-metiers` | pouvoirs de Métiers au niveau 200, objets liés, trophée et Forge |
| `objets-visiteur` | Pioche, Hache et Canne chez un autre, protection levée |
| `objets-atelier` | établi, enclume, meule, forgeron, allay, chacun avec un témoin ordinaire |
| `objets-grands-arbres` | onze vrais arbres du jeu et un champignon géant : bûches et usure exactes (butin doublé de Métiers coupé) |
| `objets-coupures-outils` | kill -9 et arrêt normal pendant la chute d'un arbre et après un lancer de Canne |
| `objets-soie` | une soie toutes les cinq prises, seulement sans le Grand Nuage |
| `objets-panne` | base verrouillée pendant un rangement de Forge et un retrait |
| `objets-arrets-serres` | arrêt normal 0 à 250 ms après un retrait et un rangement |
| `metiers-trophee` | trophée posé ou repris juste avant une coupure : jamais deux |
| `objets-foule-cause` | vingt Forges ensemble : dit pourquoi chaque pose refusée l'a été ; à lancer seul |
| `objets-charge` | dix Haches et dix Cannes ; à lancer seul |
| `arbre-offrandes`, `arbre-iles` | écrits, pas encore joués : attendent le commit final de l'Arbre-cœur |

Les scénarios 110 à 114 viennent de la 7B (branche `qualite-2`, commit 31e55d8), copiés sans changement pour être rejoués ici : les modifier là-bas, pas ici.

## Pièges
- « Protection levée » : attendre la réponse de `op` avant `/nuagine bypass`, puis vérifier le message (`lever()`). Sinon on ne prouve que la protection de Nuagine.
- Vider un sac à côté d'objets au sol : le robot les ramasse aussitôt. Effacer le sol d'abord.
- La Pioche est lente : attendre 3 secondes avant de conclure qu'un bloc n'a pas cassé.
- Un joueur retiré d'une île perd son sac : lui redonner ses outils.
- Compter des bûches avec Métiers installé : il en double une de temps en temps. Mettre `butin-double: 0`.
- Compter deux sortes d'objets au sol avec un tableau de scores : effacer les scores entre les deux.
