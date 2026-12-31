# Reprise du Grand Nuage

Pause demandée le 31 décembre 2026. Rien n'est publié : ni `distribution/`, ni serveur en ligne.

## Fait
- Plugin `NuagineNuage` 1.0.0, avec le build 712b825.
- Menu resté ouvert à la fin d'un vœu : corrigé. Le test échoue avec l'ancien jar et passe avec le nouveau.
- L'inventaire du joueur est écrit en même temps que son don ou son achat (toutes les 2 s au plus). Plantage simulé (`kill -9`) : rien de perdu ni de dupliqué. Coût mesuré : 1,3 à 1,5 ms par sauvegarde (2 mesures).
- Week-end : calcul isolé et testé (4 tests JUnit : vendredi/samedi, dimanche/lundi, deux fuseaux, changement d'heure, 7 jours).
- Rejoués sans échec sur ce code avec Nuagine 0.4.0, NuagineEquilibre 1.0.0 et NuagineSpawn 1.0.0 : dons, limite par jour, cadeaux, rattrapage, échoppe, protection, chantier, conservation des objets, dons simultanés, recettes, redémarrage.

## En cours, non réglé
- **Récolte dorée : dernier essai en échec** (0 blé ramassé, 2 attendus). Il passait avant, et ce code n'a pas changé depuis. Cause inconnue : le test ne compte pas le blé resté au sol. À rejouer.
- **Week-end sur un vrai serveur à l'horloge décalée : pas encore vérifié.** Les deux essais n'ont pas pu se connecter (connexion refusée) et les serveurs avaient déjà passé minuit au démarrage. Partir plus tôt, vers 22:56 UTC, et attendre que le port réponde.

## Prochaines étapes, dans l'ordre
1. Intégrer `claude/grand-nuage-build` 5e5deb8 (passerelle et pergola).
2. Remplacer l'azalée fleurie et la fleur de cactus dans `Ecran.java` : elles s'obtiennent sans le nuage. Vérifier `boutique.yml`, les coffres de départ et la pousse naturelle. Revoir aussi les quatre autres plantes.
3. Régler les deux points ci-dessus.
4. Refaire tous les scénarios de `essais/` sur le jar final, puis donner sa somme de contrôle à Coordination.
5. Vrai client : textes du cœur, tableaux des noms, menus avec le pack. Pas encore étudié ici ; les robots ne voient pas l'apparence.
6. Attendre le bouton de `/menu` (discussion 1) et l'accord de Coordination avant toute publication.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2, `plantage-apres` suit `plantage-avant` (qui lit `java.pid`).
