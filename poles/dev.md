# Chef Dev

Lire d'abord `PLAN.md` (règles, décisions, niveau attendu). **Ne rien commencer avant « Reprise » du Chef de projet.** Branche à pousser : `pole/dev`.

## Reprend
| Sujet | Où | État |
|---|---|---|
| Base 0.6.2, améliorations 1.1.0, niveaux, quêtes, métiers 1.1.1 | `ingenierie` a6d8ef5 | assemblés, en contrôle |
| Point de reprise de la base | `etape-4`, `REPRISE.md` | le code suit `ingenierie` |
| Chat et événements 1.0.1 | `main` | en ligne |
| Ambiances des îles | `ambiance/`, `etape-5`, `vie/REPRISE.md` | prêtes, à essayer avec le vrai Arbre-cœur |
| Arbre-cœur 0.3.2 | `iles` 5977cbb, `iles/REPRISE.md` | défaut corrigé, à revérifier |
| Climat des îles | `etape-4`, `outils/correctifs/climat-iles.patch` | reporté : ne pas l'appliquer |

## Premier travail à la reprise
1. Corriger ce que Qualité trouve sur la base 0.6.2.
2. Arbre-cœur et ambiances ensemble, sur la 0.6.2, puis Qualité.

## À ne pas oublier
L'API (`plugin/API.md`) sert à tous : ne jamais la casser. Aucun objet ni pétale copié, même avec une coupure. Le serveur est ouvert : de vraies îles existent.
