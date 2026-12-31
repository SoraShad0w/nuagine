# NuagineAmbiance
Une amélioration décorative de l'île. Le chef débloque des ambiances en pétales, puis en choisit une : toute personne présente sur l'île la voit, visiteurs compris. Rien ne change dans le monde et rien n'aide à jouer.

Statut : codé et testé sur le banc, **pas publié**. Les cinq plugins de `vie/` n'en ont pas besoin.

| Ambiance | Prix | Niveau d'île | Ciel |
|---|---|---|---|
| Pluie de cerisier | 2 500 | 2 | plein jour |
| Premiers flocons | 15 000 | 10 | matin |
| Nuit des lucioles | 60 000 | 22 | nuit |
| Aube dorée | 200 000 | 40 | lever du soleil |

- **Menu** : `/ile ambiance`, ou le bouton `ambiance` de l'API. Clic : acheter, choisir ou éteindre. Clic droit : aperçu gratuit de 30 s, vu par le chef seul.
- **Achat** : une fois par île, sans remboursement. Le paiement et l'ambiance sont écrits dans le même lot.
- **Ciel** : heure et météo montrées au joueur seulement. Rendues en quittant l'île, à la déconnexion, à l'arrêt et pendant un événement (marque `nuagine_evenement_en_cours`, posée par NuagineEvenements).
- **Depuis un autre plugin** : `debloquer(idIle, "aube")` débloque sans paiement ni annonce, `debloquee(...)` le vérifie, `cles()` donne les noms. Rappeler `debloquer` ne risque rien.
- **Couper pour soi** : dans ce menu ou dans `/reglages` (la ligne n'y est que si ce plugin est installé).
- **Effets** : `Ambiance.jouer`, cinq fois par seconde, envoyés à chaque joueur autour de lui.
- **Prix** : `config.yml`, puis `/nuagine recharger`.
- **Avec NuagineDecor 1.1.0** : son aube rose colore aussi l'Aube dorée, qui devient rose avec des points d'or.

Images du menu : `python3 fonds.py`. Compiler : `gradle jar`. Essais (même banc que `vie/tests`) : `tests/ambiance.js`, puis `tests/ambiance.js 2 NOM` après un redémarrage ; `tests/foule.js` pour 20 joueurs.
