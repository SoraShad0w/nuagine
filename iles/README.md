# Îles et évolution
L'Arbre-cœur : un cerisier magique par île, qui grandit avec les offrandes. Variante choisie : les quatre branches. Le plugin est testé en local, pas encore relu par Qualité.

| | |
|---|---|
| `CONCEPT.md` | Les trois variantes, le chemin, l'esprit, l'économie, la technique |
| `apercus/` | Les images |
| `outils/images.py [etapes esprit menu variantes place]` | Refait les images (Pillow, numpy ; `git fetch origin interface` avant) |
| `outils/modeles.py` | Dessine les vrais modèles du plugin : `6-modeles.png`, `7-croissance.gif` |
| `outils/offrandes.py` | Valeur et rythme des offrandes, avec les prix de la branche de l'Économie |
| `modeles/arbre.py`, `fonds.py` | Refont les modèles, les menus et `pack.zip` |
| `plugin/` | NuagineArbre, demande **Nuagine 0.6.2**. Avant sa sortie : copie de la branche `ingenierie` (3294b8d), puis `NUAGINE=<copie>/plugin gradle build --offline`. Réglages et paniers dans `config.yml` |
| `tests/` | Robots : `arbre.js`, `depart.js`, `cadeau.js`, `offrandes.js`, `duo.js` (deux membres qui offrent ensemble), `foule.js` (et `foule.py`, qui plante les arbres, serveur arrêté) |
| `essai/` | Essai dans le vrai jeu : `essai.sh <dossier>`, puis `vue.sh`. Les captures ne vont jamais dans le dépôt |
