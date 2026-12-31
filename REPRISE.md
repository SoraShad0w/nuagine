# Étape 4 : où reprendre

## Fait
- En ligne : Nuagine 0.5.0 (API publique, `plugin/API.md`).
- Deuxième sortie prête à contrôler, à publier EN MÊME TEMPS : Nuagine 0.6.0, NuagineNiveaux, NuagineAmeliorations, NuagineMetiers et NuagineQuetes 1.0.0.
  - `Limite.java` : prix réduits au-delà d'un montant vendu par île et par jour (`economie.limite` dans config.yml ; un ancien config.yml prend les valeurs d'origine).
  - Métiers à 200 niveaux, tout dans leur config.yml.
  - Prix version 2 : `boutique.yml` est remplacé au démarrage s'il est identique à celui des versions 0.4.0 et 0.5.0 (copie dans `boutique-ancien.yml`). Un fichier modifié à la main n'est pas touché.
  - Deuxième lot de menus d'Interface.
- Tests (`outils/tests/`) : iles 27, menus 52, economie 27 + 7, limite 15 + 4, progression 35 + 11, coupure 3.
- Lancer `progression.js` seul : avec d'autres suites en même temps, le robot n'a pas le temps de charger le monde.

## Pas élucidé
- `limite.js`, « objet gardé » : deux fois, le clic du robot est resté sans réponse, sans rien perdre. Pas reproduit ensuite. Le test réessaie et l'affiche.

## Pas testé
- Paliers hauts du générateur, `installer.sh`.

## Ensuite
1. Relire la branche `sauvegarde` (point de sauvegarde, `Disque.java`), puis création d'île sans blocage.
2. Climat de l'île sur toute sa zone : régler le climat seulement, ne jamais retirer neige ou glace.
3. Accès aux améliorations pour NuagineArbre (branche `iles`), place du bouton Ambiance.
