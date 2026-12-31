# État de la Qualité 7E (Objets 1.1, puis Arbre-cœur)

Branche `qualite-5`, scénarios 250 à 299. Le banc commun n'est pas modifié ; mes raccourcis sont dans `aide/objets.js`.

## Pause du 31 décembre, 12 h 17 UTC : où reprendre
**Aucun verdict rendu sur Objets 1.1.** À juger : Objets e5b7a07, Nuagine 7be615c, Grand Nuage 90bd371, Métiers 2cb0471. Ensuite l'Arbre-cœur 0.3.0 (`iles`, Java inchangé depuis a808874) avec le correctif 0.6.2 de la branche `ingenierie`, puis contrôle final sur la 0.6.2 assemblée.

| État | Sur e5b7a07 |
|---|---|
| Réussis | `objets-panne` 8/8, `objets-arrets-serres` 12/12 |
| Raté, à refaire | `metiers-trophee` 10/11 : mon essai ne se disait pas accroupi, donc « repris » n'était pas joué. Corrigé, pas rejoué. Les deux cas « posé puis coupure » sont bons |
| Interrompu par la pause | `objets-foule` |
| Restants, avec le Grand Nuage | `objets-coupures`, `objets-coupures-outils`, `objets-arret`, `objets-canne`, `objets-soie` (aussi sans le Grand Nuage), `objets-atelier`, `objets-visiteur`, `objets-metiers`, `objets-hache`, `objets`, `objets-divers`, `objets-maj`, `objets-grands-arbres`, `maj-spawn`, `mise-a-jour`, puis `objets-charge` seul |
| Jamais joués | `arbre-offrandes`, `arbre-iles` |

Sur le commit précédent 1a0ed09 (Nuagine df84741, Métiers 657dd7b), les restants étaient passés, sauf `objets-coupures` (île lente à créer, pas rejoué ; 28/29 sur e295490, le raté venait d'une sauvegarde forcée par l'essai) et le trophée posé sur la Forge (Métiers corrigé depuis).

**Forges non posées à vingt joueurs : pas un défaut du plugin.** Sur e5b7a07 avec `objets-foule-cause`, une pierre ordinaire posée avec le même geste est parfois refusée aussi. Toutes les Forges posées 2 s après la téléportation du robot ont tenu. Les refusées restent dans le sac et se posent au deuxième essai. Écarté par la mesure : Forge plus en main, téléportation reçue après le clic. Le détail exact côté robot ou jeu reste inconnu. `objets-foule` (7B) gagnerait à attendre 2 s avant de poser.

Pour relancer : compiler les quatre commits, puis `lancer.sh --jar Nom=fichier` ; le Grand Nuage se compile avec le `plugin/` de 7be615c, pas avec celui de sa branche.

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
| `objets-houe` | Houe 1.2 : cinq cultures, rafale, sac plein, réparation, visiteur, coupures ; pas encore joué |
| `objets-charge` | dix Haches et dix Cannes ; à lancer seul |
| `arbre-offrandes`, `arbre-iles` | écrits, pas encore joués |

Les scénarios 110 à 114 viennent de la 7B (branche `qualite-2`, commit 31e55d8), copiés sans changement pour être rejoués ici : les modifier là-bas, pas ici.

## Pièges
- « Protection levée » : attendre la réponse de `op` avant `/nuagine bypass`, puis vérifier le message (`lever()`). Sinon on ne prouve que la protection de Nuagine.
- Vider un sac à côté d'objets au sol : le robot les ramasse aussitôt. Effacer le sol d'abord.
- La Pioche est lente : attendre 3 secondes avant de conclure qu'un bloc n'a pas cassé.
- Un joueur retiré d'une île perd son sac : lui redonner ses outils.
- Compter des bûches avec Métiers installé : il en double une de temps en temps. Mettre `butin-double: 0`.
- Compter deux sortes d'objets au sol avec un tableau de scores : effacer les scores entre les deux.
- Prendre `PORT` sous 32000 : au-dessus, le port du pack peut déjà servir à un robot (« Address already in use »).
