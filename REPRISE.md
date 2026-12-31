# Étape 4 : où reprendre

## Fait
- En ligne : Nuagine 0.5.0 (API publique, `plugin/API.md`).
- Deuxième sortie prête à contrôler, à publier EN MÊME TEMPS : Nuagine 0.6.1, NuagineNiveaux, NuagineAmeliorations et NuagineQuetes 1.0.0, NuagineMetiers 1.1.0 (fait par Économie, branche `claude/zen-lovelace-ufscr1`).
  - `Limite.java` : prix réduits au-delà d'un montant vendu par île et par jour (`economie.limite` dans config.yml ; un ancien config.yml prend les valeurs d'origine).
  - Métiers à 200 niveaux, tout dans leur config.yml.
  - Prix version 2 : `boutique.yml` est remplacé au démarrage s'il est identique à celui des versions 0.4.0 et 0.5.0 (copie dans `boutique-ancien.yml`). Un fichier modifié à la main n'est pas touché.
  - Deuxième lot de menus d'Interface.
  - Marché : refus des objets portant la clé `nuagine:lie`, même rangés dans un autre objet.
- Tests (`outils/tests/`) : iles 27, menus 56, economie 28 + 7, limite 26 + 8 (`veille.py` entre les deux), progression 35 + 11, coupure 3, lies 16, generateur 9 ; métiers (`metiers/essais/`) : paliers 24, hauts 26 + 4, lies 14 (« reste »).
- Lancer `progression.js` seul : avec d'autres suites en même temps, le robot n'a pas le temps de charger le monde. `limite.js` aussi : il change la configuration pendant un instant.

## Création d'île
- Un joueur voit son sol moins d'une demi-seconde après son arrivée ; 20 joueurs ensemble attendent 0,5 à 2,3 s (`massif.js 20`), même juste après un démarrage.
- Le jeu calculait le climat de chaque morceau vide : `Nuagine.sansClimat()` le coupe. Alentours des îles : climat « plaines ». `Iles.preparer()` fait naître d'avance le terrain des 40 prochaines îles.
- Une île bâtie par tick, enregistrements groupés, attente du disque hors du jeu (`Disque.java`, `Point.java`). Un point coûte 22 ms avec 20 joueurs dispersés.

## Pas testé
- `installer.sh`.

## Ensuite
1. Relire la branche `sauvegarde` (point de sauvegarde, `Disque.java`), puis création d'île sans blocage.
2. Climat de l'île sur toute sa zone : régler le climat seulement, ne jamais retirer neige ou glace.
3. Accès aux améliorations pour NuagineArbre (branche `iles`), place du bouton Ambiance.
