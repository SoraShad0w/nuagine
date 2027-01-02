# Chef Ingénieur

Lire d'abord `PLAN.md` (règles, décisions, niveau attendu). **Ne rien commencer avant « Reprise » du Chef de projet.** Branche à pousser : `pole/ingenieur`.

## Reprend
| Sujet | Où | État |
|---|---|---|
| Assemblage de la prochaine sortie | `ingenierie` a6d8ef5, `ingenierie/REPRISE.md` | **figé**, en contrôle |
| Liste d'installation, retour arrière, règles, ouverture | `etape-6`, `ouverture/` | répétée, à mettre à jour pour la prochaine sortie |
| Enregistrer un monde sans figer le jeu | `ingenierie` | brique essayée |

## Premier travail à la reprise
1. Corriger les défauts trouvés par Qualité dans l'assemblage. Le complément privé est donné par le Chef de projet.
2. Répéter l'installation de la prochaine sortie, à partir des plugins en ligne.
3. `outils/publier.py` refuse NuagineDecor (`paper-plugin.yml`) : à corriger.
4. Assembler la sortie suivante : Arbre-cœur, ambiances, Houe, Spawn 1.5.0 ; puis le donjon.

## À ne pas oublier
Ne jamais écrire dans `distribution/` : c'est le Chef de projet qui publie. Aucune action sur le serveur en ligne. Rien d'exploitable dans le dépôt public.
