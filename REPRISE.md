# Étape 4 : où reprendre

## Fait
- En ligne : Nuagine 0.5.0 (API publique, `plugin/API.md`).
- Deuxième sortie prête à contrôler, à publier EN MÊME TEMPS : Nuagine 0.6.0, NuagineNiveaux, NuagineAmeliorations et NuagineQuetes 1.0.0, NuagineMetiers 1.1.0 (fait par Économie, branche `claude/zen-lovelace-ufscr1`).
  - `Limite.java` : prix réduits au-delà d'un montant vendu par île et par jour (`economie.limite` dans config.yml ; un ancien config.yml prend les valeurs d'origine).
  - Métiers à 200 niveaux, tout dans leur config.yml.
  - Prix version 2 : `boutique.yml` est remplacé au démarrage s'il est identique à celui des versions 0.4.0 et 0.5.0 (copie dans `boutique-ancien.yml`). Un fichier modifié à la main n'est pas touché.
  - Deuxième lot de menus d'Interface.
  - Marché : refus des objets portant la clé `nuagine:lie`, même rangés dans un autre objet.
- Tests (`outils/tests/`) : iles 27, menus 56, economie 27 + 7, limite 15 + 4, progression 35 + 11, coupure 3, lies 16, generateur 9 ; métiers (`metiers/essais/`) : paliers 24, hauts 23 + 4.
- Lancer `progression.js` seul : avec d'autres suites en même temps, le robot n'a pas le temps de charger le monde. `limite.js` aussi : il change la configuration pendant un instant.

## Créations d'île simultanées (`massif.js`), à traiter en premier ensuite
- Île seule : environ 1,6 s. Huit en même temps : 9 à 13 s chacune. Pire cas vu, avec d'autres essais en même temps : 45 s.
- Cause : pour chaque morceau neuf, le jeu calcule un bruit de terrain sur un seul fil, même dans un monde vide et même avec un climat imposé. Demander les morceaux en urgence ne change rien.
- Piste : préparer à l'avance 8 × 8 morceaux autour des prochains emplacements (sinon le joueur arrive avant son terrain). Confié à l'Ingénieur, branche `sauvegarde`.
- `save(true)` a aussi bloqué le fil principal 4 à 6 s dans ce pire cas : un menu ne répond plus pendant ce temps. À remplacer par `Disque.java` (branche `sauvegarde`).

## Pas élucidé
- `paliers.js` a eu deux échecs isolés, jamais deux fois le même (« droit au sac », « vitesse sur la terre labourée »).

## Pas testé
- `installer.sh`.

## Ensuite
1. Relire la branche `sauvegarde` (point de sauvegarde, `Disque.java`), puis création d'île sans blocage.
2. Climat de l'île sur toute sa zone : régler le climat seulement, ne jamais retirer neige ou glace.
3. Accès aux améliorations pour NuagineArbre (branche `iles`), place du bouton Ambiance.
