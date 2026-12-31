# Étape 4 : où reprendre

## Fait
- L'étape 4 est sortie de Nuagine : `niveaux/`, `ameliorations/`, `metiers/`, `quetes/`. Tout compile.
- API publique `fr.nuagine.api`, expliquée dans `plugin/API.md`. Chaque plugin apporte ses fonds (`fonds.py`), Nuagine réunit le pack au démarrage.
- Testé avec des robots sur Paper 1.21.11 : île créée en 0.4.0 rechargée en 0.5.0, pourcentages du générateur, posé puis cassé (pistons et redémarrage compris), butin doublé, achats, niveau, quêtes, sauvegarde, trois îles neuves au niveau 0.

## À éclaircir
- `progression.js 1` : « bloc posé » et « posé, poussé, tiré, poussé » échouent parfois (+1 point). Un test dédié aux pistons, 6 essais, n'a montré aucun gain : cause non trouvée.
- `progression.js 1` : « chasseur +5 » a échoué dans deux passages sur quatre.
- `progression.js 2` : « bloc posé retrouvé » échoue, alors qu'un test dédié (poser, redémarrer, casser) réussit : cause non trouvée.

## Pas testé
- `iles.js` et `economie.js` sur la 0.5.0.
- Les menus et le pack réuni dans le vrai client.
- Avec NuagineEquilibre (il écoute aussi `BlockGrowEvent`).
- `installer.sh`.

## Ensuite
1. Éclaircir les échecs, puis faire les tests manquants.
2. Demandes reçues : `fournir("RANG")` avec valeur en cache dans niveaux ; bouton « Grand Nuage » (il peut utiliser `brancher`, menu Activités, ou une place dessinée en (4,5)) ; butin doublé à 10 % au niveau 50 ; dernière ligne du générateur (COAL 9, COPPER 4, IRON 9, REDSTONE 3, GOLD 3, LAPIS 1, DIAMOND 0.4, EMERALD 0.3).
3. Fusionner `origin/main`, publier l'API, puis les 4 plugins. Rien n'est publié : `distribution/` n'a pas changé.
4. Après l'API : limite de vente par île et par jour.
