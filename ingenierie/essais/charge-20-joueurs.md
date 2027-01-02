# Charge à 20 joueurs : 0.5.0 contre 0.6.1 (31/12/2026)

20 robots immobiles, chacun sur son île, Nuagine seul, 4 cœurs. Un essai par ligne ; tick moyen sur 30 s, après 30 à 40 s de chauffe.

| Version | Terrain | Morceaux chargés | Tick moyen | Médiane |
|---|---|---|---|---|
| 0.5.0 | monde neuf | 80 à 585 | 1,2 à 3,9 ms | 0,8 à 1,3 ms |
| 0.6.1 | monde neuf | 8 820 | 10,0 ms | 9,1 ms |
| 0.5.0 | même monde déjà prêt | 8 820 | 8,1 ms | 6,9 ms |
| 0.6.1 | même monde déjà prêt | 8 820 | 8,2 ms | 7,2 ms |
| 0.6.1, `simulation-distance=4` | même monde déjà prêt | 8 820 | 4,3 ms | 4,1 ms |

La 0.6.1 ne coûte pas plus cher : elle livre tout de suite le terrain autour des joueurs, que la 0.5.0 mettait des minutes à préparer.
Profil : environ 93 % du tick est le travail du jeu sur les morceaux chargés (apparition des monstres, tirages au hasard). Nuagine n'y apparaît pas quand les joueurs ne font rien.

Robot : `charge20.js`. Pour comparer deux versions, leur donner le même monde et la même base.
