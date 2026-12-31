# L'aventure de Yunori : le concept

**En une phrase :** avec Kitsu, un petit renard, tu descends dans un sanctuaire caché sous un cerisier géant, tu résous, tu sautes, tu combats un peu, et tu réveilles une cloche oubliée.

Seul le chapitre 1 est programmé (voir `REPRISE.md`). Les durées et les gains sont calculés, jamais essayés par de vrais joueurs.

## 1. L'histoire : « Les cloches de l'aube »
Choisie par la personne le 31 décembre 2026, parmi trois. **La fin n'est racontée que dans `FIN.md`** : elle préfère peut-être la découvrir en jouant.
- **Le mystère :** autrefois, cinq cloches chantaient à l'aube. Une nuit, elles se sont tues, et plus personne ne se souvient de cette nuit-là.
- **Kitsu :** petit renard au grelot muet, qui parle peu, par phrases courtes. « Il est timide. »
- **Ce qu'on découvre :** chaque cloche est veillée par un gardien endormi. Il ne protège pas un trésor, mais un souvenir.

## 2. Le déroulement (histoire A)
Un chapitre = une cloche = un donjon = une fin satisfaisante.

| Chapitre | Lieu | Cloche |
|---|---|---|
| **1. Sous les racines** (seul prévu maintenant) | sanctuaire de mousse et de cristal, sous un cerisier géant | celle qui réveille |
| 2 à 4 (plus tard) | jardin de pluie, moulins du vent, observatoire de cristal | pluie, vent, étoiles |
| 5 (plus tard) | la nuit oubliée | personne ne l'a trouvée |

Ces cinq cloches forment la **première saison** : elle a une vraie fin, puis l'histoire peut continuer. Dans le menu, un chapitre à venir est un « ? », sans date ni nom.

**Pistes pour une saison 2** (rien de décidé, rien ici ne dévoile la fin de la première) :
- *La réponse.* Un matin, une cloche inconnue répond, de très loin sous les nuages. On descend au lieu de monter.
- *Les gardiens en promenade.* Réveillés, ils visitent les îles et ont chacun perdu quelque chose : de petits donjons plus courts, un par gardien.

### Chapitre 1, salle par salle : environ 13 minutes
![Plan du chapitre 1](plan.svg)

| Salle | Ce qu'on fait | Durée |
|---|---|---|
| **1. Le seuil** | Kitsu montre le chemin. On apprend à allumer une lanterne : c'est le point de retour. | 1 min |
| **2. Les carillons** (énigme) | Quatre cloches s'allument dans un ordre ; on les frappe dans le même ordre : 3 notes, puis 4, puis 5. L'ordre change à chaque partie. La lumière suffit, pas besoin du son. | 2 min |
| **3. Le puits aux racines** (saut) | On remonte de racine en racine au-dessus des nuages. Tomber ramène à la dernière lanterne, sans rien perdre. | 3 min |
| **4. La clairière des brumes** (combat) | Trois vagues de petites brumes rondes. Touchées trois fois, elles deviennent des pétales. | 2 min |
| **5. La chambre des souvenirs** (trésor) | Une salle calme : une fresque à regarder, un souvenir à prendre, un passage secret. | 1 min |
| **6. Le Veilleur** (gardien) | Voir plus bas. | 3 min |
| **7. L'éveil** | La grande cloche sonne, on voit le premier souvenir, le coffre s'ouvre. | 1 min |

**Le Veilleur ne meurt pas, on le réveille.** Il se balance dans son sommeil : ses mains tombent (une ombre au sol prévient 1,5 seconde avant), puis une vague part en rond et il faut sauter. Une des trois petites cloches s'allume : la faire sonner remplit sa jauge d'éveil. Au milieu du combat, la mousse recouvre les cloches et il faut la frapper. À la fin, il ouvre les yeux, sourit, et sonne lui-même la grande cloche.

**Seul, à deux ou à quatre :**

| | Seul | À 2 | À 3 ou 4 |
|---|---|---|---|
| Carillons | l'ordre reste visible 2 fois | chacun voit la moitié de l'ordre | chacun voit une partie |
| Puits | chemin simple | un raccourci : tant que l'un reste sur une dalle rose, un souffle de pétales porte les autres jusqu'à la troisième lanterne ; la dalle du haut porte ensuite celui qui est resté en bas | pareil |
| Brumes par vague | 3, 4, 5 | 5, 7, 8 | 8, 11, 14 |
| Cloches du Veilleur | 1 allumée, 12 s | 2 en même temps | 3 en même temps |

**Même force pour tous :** une brume se touche trois fois, avec une épée en diamant ou à mains nues. Un débutant peut venir dès son premier jour.

## 3. Kitsu en jeu
Un modèle à nous : collier rose, grelot d'or, marque dorée au front, cristal violet au bout de la queue (Kitsu est lié à la magie). Un joueur sans le pack voit un vrai renard à la place. Tout se change dans `outils/kitsu.py` : couleurs, tailles, mouvements.

![Kitsu et ses quatre mouvements](apercus/kitsu.png)

Quelques phrases : « Chut. Il dort. Enfin... il dort fort. » · « Je connais le chemin. Je connaissais. » · « Tu es tombé ? Moi aussi. Exprès. »

## 4. Le métier Aventurier
Mêmes règles que les autres métiers : 200 niveaux, même courbe, mêmes primes, dix paliers (`etudes/metiers-200.md`, pôle Économie).

| Ce qui rapporte | Points |
|---|---|
| Salles 2, 3 et 4, première fois du jour | 130 chacune |
| Chambre des souvenirs, première fois du jour | 60 |
| Veilleur réveillé, première fois du jour | 350 |
| Refaire un donjon entier déjà payé ce jour-là (aider un ami) | 200 à la fin, 3 fois par jour au plus, tous chapitres réunis |
| Chapitre terminé pour la toute première fois | 1 000 |

**Impossible de répéter la salle la plus rentable :** chaque salle ne paie qu'une fois par jour et par joueur, et il faut y avoir vraiment participé. Un donjon donne donc 800 points en 13 minutes, soit 3 700 par heure : sous le frein commun de 4 000.

**Rythme calculé** (`outils/rythme.py`), chaque donjon fait une fois par jour :

| Niveau | Un seul chapitre | Cinq chapitres | Temps de jeu | Autres métiers |
|---|---|---|---|---|
| 25 | 34 jours | 6 jours | 6 à 7 h | 11 à 14 h |
| 50 | 145 jours | 28 jours | 30 h | 37 à 44 h |
| 100 | 472 jours | 93 jours | 101 h | 114 à 135 h |
| 200 | plus de 4 ans | 308 jours | 334 h | 367 à 434 h |

Avec cinq chapitres, le niveau 200 demande un temps comparable. **Avec le seul chapitre 1, il est hors de portée :** la première version mène vers le niveau 50 en cinq mois environ. C'est à dire clairement dans le menu, et les chapitres suivants ouvrent la suite. Je déconseille de gonfler les points en attendant.

| Palier | Récompense de l'Aventurier |
|---|---|
| 5 | 4 lanternes et 6 pains (revente à vérifier : 50 ✿ au plus) |
| 10 | Titre « Apprenti aventurier » |
| 25 | Pouvoir **« Pas de nuage »** : un petit nuage amortit une chute, une fois toutes les 30 secondes |
| 50 | Titre « Maître aventurier » |
| 75 | Trophée : une lanterne pendue à un bâton de marche |
| 100 | Pas de nuage revient en 10 secondes ; annonce au serveur |
| 125 | Des empreintes de pattes lumineuses derrière toi |
| 150 | Décor rare : une carte en relief des sanctuaires |
| 175 | La lanterne dorée |
| 200 | Titre « Légende des sanctuaires », nom sur le mur des légendes |

- **Pas de nuage** marche partout sauf dans les donjons, se coupe dans le menu et ne rapporte rien. Le vide est déjà sans danger sur Yunori.
- **Butin doublé :** il double les 5 éclats d'aube du coffre, toujours dans le maximum du jour. Jamais les pétales ni les souvenirs.
- **Second souffle** (Chasseur) reste coupé dans les donjons, pour garder la même force à tous.

## 5. Les récompenses
Chacun a les siennes : rien à partager, rien à se disputer. Limites données par le pôle Économie.

| Récompense | Combien |
|---|---|
| Pétales | 400 à la 1re réussite du jour, 200 à la 2e, 0 ensuite |
| Matières de la Forge (accord du pôle Objets reçu ; c'est son plugin qui les donne) | 5 éclats d'aube et 1 pétale cristallisé à la 1re réussite du jour (5 pétales cristallisés par semaine au plus) |
| Première fin du chapitre, une seule fois | 500 pétales et la **clochette du Veilleur**, à poser sur son île |
| Souvenirs à collectionner | 6 petites décorations : une nouvelle à chaque réussite du jour, jamais en double |
| Passage secret | le titre « Oreille fine » |
| La cloche réveillée | tu l'entends chanter doucement à chaque aube, au spawn et sur ton île |

**Limites communes à tous les donjons :** les réussites du jour se comptent tous chapitres réunis. Plus de contenu ne veut pas dire plus de pétales par jour. Seule la première fin de chaque chapitre donne sa prime, une fois.

Souvenirs et clochettes sont liés au joueur, et la boutique ne les achète pas. Aucun monstre du donjon ne laisse de butin.

Les matières comptent dans les maximums du pôle Objets, pas en plus. Les primes de niveau suivent la règle commune, décidée par Coordination : 875 pétales le premier jour (niveau 8), 48 850 en tout sur 200 niveaux.

## 6. Gardé pour plus tard
Chapitres 2 à 5 · mode difficile et chronomètre · classement des groupes · donjon qui change selon la semaine · recherche automatique de coéquipiers · tenues et compagnons · doublage de Kitsu · jours manqués à rattraper · donjon d'événement pour tout le serveur.
