# Mettre à jour Nuagine 0.4.0 → 0.5.0, et revenir en arrière

Répété en local le 31 décembre 2026 (Paper 1.21.11 build 133, branche `etape-4`, commit 6136c9d). Rien n'a été essayé sur le serveur en ligne.

**À retenir : on revient en arrière en restaurant tout le serveur et en annulant la publication. L'un sans l'autre ne marche pas.**

## Mettre à jour
L'ordre compte : **arrêt, sauvegarde, publication, puis deux démarrages.**

1. Vérifier que `plugins/update/` est vide. Prévenir les joueurs (accord de la personne si quelqu'un est connecté), puis **arrêter** le serveur et attendre l'arrêt complet.
2. Serveur arrêté : faire la sauvegarde manuelle « avant-0.5.0 » et attendre qu'elle soit terminée.
3. Publier sur `main` (`distribution/`). Attendre au moins 5 minutes (cache de GitHub), sinon le démarrage peut encore lire l'ancienne liste.
4. **Premier démarrage** : il tourne encore en 0.4.0 et télécharge la suite. Attendre « Redémarre le serveur pour appliquer 5 mise(s) à jour ». Si le message n'apparaît pas, taper `/nuagine maj`.
5. **Second démarrage** (redémarrer) : Nuagine 0.5.0 et les 4 nouveaux plugins. Contrôler : « Tout est à jour », aucune erreur, même nombre d'îles, un solde connu inchangé.

Garder la liste blanche active et ne laisser entrer personne avant la fin du second démarrage.

Pourquoi cet ordre :
- Serveur allumé, une sauvegarde peut mélanger des données récentes et un monde plus ancien.
- Après la publication, un démarrage ou `/nuagine maj` dépose déjà la 0.5.0 dans `plugins/update/` et les 4 plugins dans `plugins/`. Une sauvegarde faite ensuite les contiendrait.

Répété en local : premier démarrage en 0.4.0, second en 0.5.0, sans erreur ; île, coffre, pétales et marché intacts.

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

Minestrator indique que ses sauvegardes peuvent ne pas contenir les journaux ni l'historique CoreProtect, et que la restauration retire alors ces fichiers du serveur. Non vérifié sur le nôtre : considérer que le journal des blocs peut être perdu.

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
