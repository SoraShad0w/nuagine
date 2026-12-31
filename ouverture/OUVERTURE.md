# Feuille d'ouverture de Yunori

À suivre de haut en bas. On ne passe à l'étape suivante que si tout est coché. **La personne** : sa décision à elle. **Équipe** : Coordination et les discussions.

État au 31 décembre 2026 : l'étape A est en cours.

## A. Avant d'inviter qui que ce soit (Équipe)
- [ ] **Protection contre la copie et la perte** d'objets et de pétales : terminée par son responsable, puis contrôlée par Qualité, y compris après un arrêt brutal. Sans elle, pas d'ouverture, même aux amis : une copie fausserait toute l'économie.
- [ ] Deuxième sortie installée : Nuagine 0.6.0, Niveaux, Améliorations, Métiers, Quêtes, avec CoreProtect, l'icône et la purge quotidienne (`REPRISE.md`).
- [ ] Plugins de l'étape 5 installés, avec **NuagineChat 1.0.1 ou plus** (chat, grades, modération).
- [ ] Le livre `/regles` contient la page sur l'enregistrement pendant 30 jours (ajoutée dans NuagineChat 1.0.1). La mise à jour remplace `regles.yml` et `config.yml` s'ils n'ont pas été modifiés : le journal dit « nouvelle version installée » pour les deux (essayé en local depuis la 1.0.0). Sinon, les reprendre à la main.
- [ ] La règle des concours (une seule place gagnante par connexion, `README.md`) est dans `/regles`, et NuagineEvenements 1.0.1 ou plus est installé.
- [ ] Le grade Modérateur permet d'exclure, de bannir et de consulter CoreProtect (NuagineChat 1.0.1, essayé en local, voir `README.md`). Ne pas donner « opérateur » à la place : un opérateur peut tout faire, même se donner des objets.
- [ ] **Essai final de Qualité** : tous les plugins ensemble, les versions exactes du serveur, avec un nouveau joueur et une île existante. Aucun raté, aucune erreur dans la console.
- [ ] Charge mesurée à 5, 10 et 20 robots. Le serveur a 20 places.
- [ ] Une sauvegarde récente démarrée en local : îles, coffres et pétales présents.

## B. Les choix de la personne
Rien ne presse : ils sont nécessaires avant l'étape C ou D.

| Choix | En clair | Conseil | Pour quand |
|---|---|---|---|
| **Adresse** | Ce que les joueurs tapent pour venir | `yunori.mine.fun`, sinon `yunori.minesr.com`. Disponibilité à vérifier | C |
| **Règles** | Lire le texte et dire s'il convient | `README.md` | C |
| **Amis testeurs** | 3 à 5 personnes de confiance, avec leur pseudo Minecraft exact (Java) | Leur dire que c'est un essai | C |
| **Leurs îles** | Les garder à l'ouverture, ou repartir de zéro ? | Les garder, sauf si un bug les a avantagées. À annoncer avant l'essai | C |
| **Modérateurs** | Qui peut rendre muet, exclure et bannir | 1 ou 2 personnes connues, qui ont fait l'essai | D |
| **Date et heure** | Quand tout le monde peut entrer | Un moment où la personne est libre au moins 2 heures. Pas juste après une mise à jour | D |
| **Annonce** | Où en parler, et avec quel texte | Texte proposé plus bas | D |

Sécurité, à faire par la personne elle-même : activer la double authentification sur GitHub et sur Minestrator (si Minestrator la propose). Celui qui prend le compte GitHub peut installer ce qu'il veut sur le serveur. Ne jamais envoyer un mot de passe ou un code dans une discussion.

## C. Essai avec quelques amis
1. **Équipe** : sauvegarde « avant-amis », serveur arrêté. Adresse mise en place et essayée.
2. **Équipe** : ajouter les pseudos donnés par la personne à la liste blanche. Elle reste **active**.
3. Les amis jouent au moins 2 ou 3 jours, dont un moment tous ensemble. À essayer : créer une île, vendre et acheter, inviter quelqu'un, une quête, un métier, se déconnecter et revenir, dire ce qui n'est pas clair.
4. **Équipe**, chaque jour : erreurs dans la console, fluidité, pétales gagnés par rapport aux gains visés, premier passage de la purge, présence des sauvegardes automatiques.
5. Corriger, repasser l'essai de Qualité, réinstaller.

**On peut ouvrir si** : aucun objet, pétale ou bloc perdu ou copié ; aucun plantage ; plus aucun bug gênant connu ; la personne est contente du jeu.

## D. La veille (Équipe, avec l'accord de la personne)
- [ ] Dernière mise à jour installée depuis au moins 24 heures. Plus aucune publication dans `distribution/` jusqu'au lendemain de l'ouverture : un simple redémarrage installerait la nouveauté.
- [ ] `maj.au-demarrage: false` dans `plugins/Nuagine/config.yml` : après l'ouverture, les mises à jour se lancent à la main.
- [ ] Grades donnés aux modérateurs. Liste des opérateurs relue : la personne seulement.
- [ ] Liste blanche toujours active, `online-mode=true`, Nether et End coupés.
- [ ] Texte de l'annonce, date et adresse relus par la personne.

## E. Le jour J
1. **Équipe** : arrêt, sauvegarde « avant-ouverture », démarrage, aucune erreur dans la console.
2. **La personne** entre par la nouvelle adresse et vérifie : spawn, `/menu`, `/regles`, son île.
3. **La personne** dit clairement « on ouvre ».
4. **Équipe** : `whitelist off`. Contrôler dans `server.properties` : `white-list=false`.
5. Vérifier avec un compte qui n'était **pas** sur la liste blanche. Il entre, et reçoit le pack.
6. **La personne** publie l'annonce, seulement après l'étape 5.
7. Pendant 2 heures : surveiller la console, la fluidité et le chat.

**Si ça se passe mal** : `whitelist on`, puis `kick` des joueurs si nécessaire. On ferme sans rien perdre, on explique, on répare. Restaurer une sauvegarde est le dernier recours, avec l'accord de la personne : cela efface ce que les joueurs ont fait depuis (`RETOUR.md`).

## F. La première semaine
- Chaque jour : console, sauvegardes automatiques, signalements des joueurs, plus gros soldes et plus grosses îles (une copie s'y voit vite).
- Pas de nouveauté, seulement des corrections.
- Une sauvegarde à la main avant chaque mise à jour, serveur arrêté.
- Si les 20 places sont souvent pleines : en parler à la personne. Agrandir peut coûter de l'argent, c'est son choix.

## Texte d'annonce proposé
Brouillon, à changer librement. Ne rien publier sans la personne.

> 🌸 **Yunori ouvre ses portes !**
> Un Skyblock détente, en français, sur Minecraft Java 1.21.11.
> Crée ton île dans les nuages, agrandis-la, monte tes métiers et grimpe au classement. Seul ou en équipe, à ton rythme.
> 📅 [date et heure]
> 🔗 Adresse : [adresse]
> Des concours chaque semaine : une seule place gagnante par connexion Internet.
> Accepte le pack de textures en arrivant : les menus sont bien plus beaux avec. Les règles sont dans `/regles`.
> C'est un petit serveur qui démarre : 20 places, et tes idées sont les bienvenues !
