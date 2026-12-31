# NuagineAmbiance
Un décor pour l'île. L'Arbre-cœur débloque des ambiances ; le chef en choisit une, et toute personne présente sur l'île la voit, visiteurs compris. Rien ne change dans le monde et rien n'aide à jouer.

Statut : codé et testé sur le banc, **pas publié**. Sort avec l'Arbre-cœur : sans lui, rien ne se débloque. Les cinq plugins de `vie/` n'en ont pas besoin.

| Ambiance | Clé | Âge de l'arbre | Ciel |
|---|---|---|---|
| Pluie de cerisier | `cerisier` | 2 | plein jour |
| Nuit des lucioles | `lucioles` | 4 | nuit |
| Premiers flocons | `flocons` | 5 | matin |
| Aube éternelle | `aube` | 6 | lever du soleil |

- **Menu** : `/ile ambiance`, ou le bouton `ambiance` de l'API. Clic : choisir ou éteindre. L'âge y est seulement écrit (`Ambiance.java`) ; c'est l'arbre qui décide.
- **Débloquer** : `debloquer(idIle, "aube")` sur la classe `NuagineAmbiance`, sans annonce ni changement de l'ambiance choisie. `debloquee(...)` le vérifie. Rappeler `debloquer` ne risque rien : l'arbre peut le refaire à chaque démarrage.
- **Ciel** : heure et météo montrées au joueur seulement. Rendues en quittant l'île, à la déconnexion, à l'arrêt et pendant un événement (marque `nuagine_evenement_en_cours`, posée par NuagineEvenements).
- **Couper pour soi** : dans ce menu ou dans `/reglages` (la ligne n'y est que si ce plugin est installé).
- **Effets** : `Ambiance.jouer`, cinq fois par seconde, envoyés à chaque joueur autour de lui.
- **Avec NuagineDecor 1.1.0** : le ciel de l'Aube éternelle est rose, avec des points d'or. Sans son aube rose, il est orange.

Images du menu : `python3 fonds.py`. Compiler : `gradle jar`. Essais (même banc que `vie/tests`, avec le petit plugin `tests/essai/` à la place de l'arbre) : `tests/ambiance.js`, puis `tests/ambiance.js 2 NOM` après un redémarrage ; `tests/foule.js` pour 20 joueurs.
