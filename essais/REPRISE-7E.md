# État de la Qualité 7E (Objets 1.1, puis Arbre-cœur)

Branche `qualite-5`, scénarios 250 à 299. Le banc commun n'est pas modifié ; mes raccourcis sont dans `aide/objets.js`.

## Pause du 31 décembre, 17 h 10
Aucun essai ne tourne. Ne rien relancer avant le message « Reprise » de la Coordination.

**Arbre-cœur 0.3.1 (`iles` 3997531) sur `ingenierie` 3294b8d : NON**, pour un défaut : cadeau et annonce perdus si on part pendant l'animation. La 13 annonce la correction dans `iles` 5977cbb (0.3.2), **pas encore vérifiée ici**.

| État sur 3997531 | Scénarios |
|---|---|
| Réussi | `arbre-offrandes` 13/13, `arbre-iles` 10/10, `arbre-achats` 16/16, `arbre-coupures-achat` 8/8, `maj-spawn` 19/19, `mise-a-jour` 25/25 |
| Raté, défaut du plugin | `arbre-cadeau` 4/6 ; `arbre-grands-ages` 12/13, même cause |
| Raté, cause pas établie | `arbre-foule` : 6 arbres sur 20 non plantés, même au second geste. Trois joueurs lisent « Regarde un bloc un peu plus près », trois restent sur « Clic gauche : planter ici ». Mon robot vise et clique à l'aveugle : à regarder d'abord de ce côté. Aucune mesure de charge obtenue |
| Jamais joué | vrai client, Bedrock |

**À la reprise, dans l'ordre :**
1. Compiler `iles` 5977cbb contre `ingenierie` 3294b8d, rejouer `arbre-cadeau` et `arbre-grands-ages`, puis les autres `arbre-*`.
2. Réparer la plantation dans `arbre-foule`, le lancer seul, puis rendre le verdict.
3. Forge dans la prochaine sortie réunie (`ingenierie` 8485ee6) : suivre le message de la 7A du 31 décembre, 16 h 52, et lui répondre sur les coupures de la Forge.

## Verdict du 31 décembre : Houe des semis (Objets 1.2), FEU VERT
Objets 7f7c432, sur Nuagine 7be615c, Métiers 2cb0471 et Grand Nuage 90bd371, puis par-dessus la version en ligne (main 9ea7f08, Nuagine 0.6.1).

- **Joué, réussi :** `objets-houe` (deux fois sur 7be615c, une fois sur la version en ligne), `objets-houe-foule`, la série Objets, `maj-spawn` et `objets-maj` par-dessus la version en ligne.
- **Vingt Houes :** 11,4 ms par tick au plus haut, pire tick 136,7 ms.
- **Ratés de mes essais, corrigés et rejoués :** bouton renommé « Réparer » ; terre labourée absente sous une case ; annonce du marché lue avant son enregistrement ; pause attendue alors que Nuagine 0.6.1 convient à Objets.
- **Pas rejoué sur la 1.2 :** `objets-charge`, `objets-soie`, `objets-foule`, `metiers-trophee`, le palétuvier (arbre non posé). Jamais joué : vrai client, Bedrock.

## Verdict du 31 décembre : Objets 1.1, FEU VERT
Objets e5b7a07, avec Nuagine 7be615c, Grand Nuage 90bd371, Métiers 2cb0471 (feu vert aussi pour ses trophées).

- **Joué, réussi :** tous les scénarios `objets*` ci-dessous sauf `objets-houe` et `objets-foule`, `metiers-trophee`, `maj-spawn`, `mise-a-jour`. Vingt joueurs avec Hache et Canne : 14,6 ms par tick au plus haut.
- **`objets-hache` 12/13 :** une bûche de plus après une déconnexion. C'est le butin doublé de Métiers : éteint, `objets-hache-depart` donne douze départs justes sur douze.
- **`objets-foule` (7B) :** interrompu par la pause sur ce commit ; remplacé par `objets-foule-cause` pour la pose. Vingt Pioches ensemble : jouées sur 1a0ed09 seulement.
- **Pas joué :** vrai client, Bedrock, donjon avec sac plein, villageois et soie (mes robots n'ouvrent pas la fenêtre ; essayé par l'auteur), Grand Nuage 1.0.2.
- **Accepté :** une coupure brutale dans les secondes qui suivent une action peut faire perdre l'objet ou les matières ; aucune copie vue.

**Ensuite :** Arbre-cœur 0.3.1 (`iles` 3997531) sur Nuagine 0.6.2 et Améliorations 1.1.0 (`ingenierie` 3294b8d).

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
| `objets-hache-depart` | douze déconnexions pendant une chute, butin doublé éteint |
| `objets-houe` | Houe 1.2 : cinq cultures, rafale, sac plein, réparation, visiteur, coupures |
| `objets-houe-foule` | Houe avec Fermier au niveau 200, puis vingt Houes ; à lancer seul |
| `objets-charge` | dix Haches et dix Cannes ; à lancer seul |
| `arbre-achats`, `arbre-coupures-achat` | achat depuis l'arbre ; départ, coupure et arrêt pendant l'achat |
| `arbre-grands-ages`, `arbre-cadeau` | âges 6 et 7 à deux ; départ pendant l'animation |
| `arbre-foule` | vingt arbres ; à lancer seul, à réparer |
| `arbre-offrandes`, `arbre-iles` | dons, croissance, coupures, deux îles, retrait du plugin |

Les scénarios 110 à 114 viennent de la 7B (branche `qualite-2`, commit 31e55d8), copiés sans changement pour être rejoués ici : les modifier là-bas, pas ici.

## Pièges
- « Protection levée » : attendre la réponse de `op` avant `/nuagine bypass`, puis vérifier le message (`lever()`). Sinon on ne prouve que la protection de Nuagine.
- Vider un sac à côté d'objets au sol : le robot les ramasse aussitôt. Effacer le sol d'abord.
- La Pioche est lente : attendre 3 secondes avant de conclure qu'un bloc n'a pas cassé.
- Un joueur retiré d'une île perd son sac : lui redonner ses outils.
- Compter des bûches avec Métiers installé : il en double une de temps en temps. Mettre `butin-double: 0`.
- Compter deux sortes d'objets au sol avec un tableau de scores : effacer les scores entre les deux.
- Prendre `PORT` sous 32000 : au-dessus, le port du pack peut déjà servir à un robot (« Address already in use »).
