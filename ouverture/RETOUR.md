# Mettre à jour Nuagine 0.4.0 → 0.5.0, et revenir en arrière

Répété en local le 31 décembre 2026 (Paper 1.21.11 build 133, branche `etape-4`, commit 6136c9d). Rien n'a été essayé sur le serveur en ligne.

**À retenir : on revient en arrière en restaurant tout le serveur et en annulant la publication. L'un sans l'autre ne marche pas.**

## Mettre à jour
1. **Avant de publier**, vérifier que `plugins/update/` est vide. Prévenir les joueurs, taper `save-all flush`, puis faire la sauvegarde manuelle « avant-0.5.0 » et attendre qu'elle soit terminée.
2. Publier sur `main` (`distribution/`).
3. Taper `/nuagine maj`. Attendu : « Redémarre le serveur pour appliquer 5 mise(s) à jour ».
4. Redémarrer (accord de la personne si un joueur est connecté). Contrôler : Nuagine 0.5.0 et les 4 nouveaux plugins dans la liste, aucune erreur, même nombre d'îles, un solde connu inchangé.

La sauvegarde se fait avant la publication : `/nuagine maj`, ou un simple redémarrage après la publication, dépose déjà la 0.5.0 dans `plugins/update/` et les 4 plugins dans `plugins/`. Une sauvegarde faite ensuite les contiendrait.

Le `boutique.yml` déjà présent sur le serveur n'est pas remplacé par la mise à jour. Si ses prix changent, remplacer le fichier à la main.

## Revenir à la 0.4.0
Demander d'abord l'accord de la personne : ce que les joueurs ont fait depuis la sauvegarde sera effacé.

1. Annuler la publication sur `main` : `distribution/versions.json` redonne la 0.4.0, sans les 4 nouveaux plugins. Attendre au moins 5 minutes (cache de GitHub).
2. Arrêter le serveur.
3. Faire une sauvegarde « avant-retour » : elle garde l'état en 0.5.0, au cas où.
4. Restaurer **tout le serveur** depuis « avant-0.5.0 ». Jamais seulement le monde, les plugins ou les données.
5. Avant de démarrer, contrôler : `plugins/update/` est vide, et `plugins/` ne contient ni NuagineNiveaux, ni NuagineAmeliorations, ni NuagineMetiers, ni NuagineQuetes. Sinon, supprimer ces fichiers `.jar`.
6. Démarrer. Contrôler : Nuagine 0.4.0, « Tout est à jour », aucune erreur, liste blanche active, îles et soldes de la sauvegarde.

Si `main` ne peut pas être corrigé tout de suite : mettre `maj.au-demarrage: false` dans `plugins/Nuagine/config.yml` après l'étape 4 (réglage lu dans le code, non essayé), puis le remettre à `true` ensuite.

### Ce qu'on perd
Tout ce qui s'est passé depuis la sauvegarde : blocs, objets, pétales, ventes du marché, améliorations, niveaux, métiers et quêtes. Ce qui existait avant revient.

| Contrôle | Avant la mise à jour | En 0.5.0 | Après le retour |
|---|---|---|---|
| Taille de l'île | 100 | 140 | 100 |
| Pétales | 9 000 | 3 725 | 9 000 |
| Diamants dans le coffre | 5 | 0 | 5 |
| Bloc posé après la mise à jour | absent | présent | absent |
| Vente au marché | 1 | 1 | 1 |

### Combien de temps
- Démarrage en local : environ 10 secondes. Cache de GitHub : jusqu'à 5 minutes.
- Restauration par Minestrator : **non mesurée**, donc durée totale inconnue. Prévoir large et l'annoncer aux joueurs.

## Les deux pièges
**Restaurer sans annuler la publication.** Le serveur démarre en 0.4.0, retélécharge aussitôt la 0.5.0 et y repasse au redémarrage suivant.

**Remettre seulement l'ancien fichier `.jar`.** Le serveur démarre, l'île et les pétales sont lus, mais :
- les 4 nouveaux plugins plantent (`NoClassDefFoundError: fr/nuagine/api/Api`) ; `/metiers`, `/quetes` et `/classement` affichent une erreur ;
- ce qui a été gagné ou dépensé en 0.5.0 reste : ce n'est pas un vrai retour ;
- si la publication n'est pas annulée, la 0.5.0 revient au redémarrage suivant ;
- dès que la 0.4.0 enregistre une île, elle efface son niveau et son nombre maximum de membres. Au retour en 0.5.0, le nombre de membres revient seul ; le niveau reste à 0 jusqu'à ce que le joueur le recalcule dans `/ile niveau`.

À éviter, mais aucune perte définitive constatée pendant l'essai (une île d'un seul joueur).
