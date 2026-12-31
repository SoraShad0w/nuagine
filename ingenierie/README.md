# Ingénierie

Cherche la vraie cause des problèmes et conçoit les solutions, sans modifier le code des autres. Les réponses partent à Coordination par message. Dépôt public : une faille non corrigée n'est jamais décrite ici.

## Ce que Paper 1.21.11 (build 133) fait vraiment
Lu dans le code de Paper, et mesuré quand c'est indiqué.

- `World.save(true)` attend la fin des écritures ; `World.save(false)` les confie à un autre fil et rend la main avant. Le premier garantit ce qui est sur le disque, pas le second.
- `World.save(...)` n'enregistre pas les joueurs. `Player.saveData()` écrit aussitôt, sur le fil principal, ce joueur seulement.
- Les morceaux déchargés passent par la même file d'écriture : inutile d'écouter leur déchargement.
- Ne pas attendre que cette file soit vide (`MoonriseRegionFileIO.flush`) hors du fil principal : si le jeu la remplit sans cesse, l'attente ne finit pas (vu : plus de 25 s). Relever les écritures en cours, puis attendre chacune : c'est ce que fait `essais/disque/Disque.java`.
- Une écriture ratée (disque plein) fait finir `flush` comme si tout allait bien. `Disque` la signale.
- À l'arrêt, l'ordre est : plugins coupés, joueurs enregistrés, mondes enregistrés. Dans `onDisable`, le monde n'est donc pas encore écrit, mais on peut y appeler `World.save(true)`.
- Au départ d'un joueur, `PlayerQuitEvent` passe avant l'enregistrement de son inventaire.

### Mesures
400 morceaux avec un coffre plein chacun, machine de développement, 2 Go, aucun joueur. Ordre de grandeur seulement.

| Sauvegarde | Fil principal bloqué |
|---|---|
| Rien n'a changé, `save(true)` | 3 à 30 ms |
| 400 morceaux changés, `save(true)` | 190 à 320 ms |
| 400 morceaux changés, `save(false)` | 18 à 32 ms, écriture finie après 190 à 300 ms |

`essais/sauvegardes/` contient le plugin jetable utilisé. Il se lance sur un serveur de test vide avec `-Dmode=vrai`, `faux`, `horsfil`, `decharge`, `arret-nu`, `arret-sauve` ou `mesure`, puis `-Dmode=lire` pour voir ce qui est resté sur le disque. Il arrête la machine virtuelle d'un coup : jamais sur un vrai serveur.

## `essais/disque/` : enregistrer sans figer le jeu
`Disque.java` est prêt à copier dans `plugin/src/main/java/fr/nuagine/`. `Sonde2.java` est l'essai jetable : 8 constructions de suite, pendant qu'un autre morceau est modifié et déchargé à chaque battement, puis arrêt net dès la dernière confirmation.

| Façon | Fil principal occupé (hors première fois) | Prêt après | Retrouvé après l'arrêt net |
|---|---|---|---|
| `save(true)` | 17 à 66 ms (212 la première) | pareil | non vérifié ici |
| `Disque`, tout le monde | 6 à 15 ms (53 la première) | 36 à 63 ms (248 la première) | 8 sur 8 |
| `Disque`, quatre morceaux | 6 à 14 ms (59 la première) | 10 à 64 ms (141 la première) | 8 sur 8 |

Avec un disque très en retard (terrain neuf généré à chaque battement), quatre morceaux : 158 à 282 ms ; tout le monde : 2,7 à 9 s. Machine de développement à 4 cœurs, sans joueur. Non essayés : le repli si Paper change, et un disque plein.
