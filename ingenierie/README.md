# Ingénierie

Cherche la vraie cause des problèmes et conçoit les solutions, sans modifier le code des autres. Les réponses partent à Coordination par message. Dépôt public : une faille non corrigée n'est jamais décrite ici.

## Ce que Paper 1.21.11 (build 133) fait vraiment
Lu dans le code de Paper, et mesuré quand c'est indiqué.

- `World.save(true)` attend la fin des écritures ; `World.save(false)` les confie à un autre fil et rend la main avant. Le premier garantit ce qui est sur le disque, pas le second.
- `World.save(...)` n'enregistre pas les joueurs. `Player.saveData()` écrit aussitôt, sur le fil principal, ce joueur seulement.
- Les morceaux déchargés passent par la même file d'écriture : attendre la file suffit, inutile d'écouter leur déchargement.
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
