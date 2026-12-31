# Reprise du pôle Interface

En pause depuis le 31 décembre 2026, à la demande de la personne. Ne rien reprendre avant qu'elle ou Coordination dise « reprise ».

## Fait
- Lecture de `PLAN.md`, `README.md`, `outils/`, des menus, de `etape-4`, `etape-5` et du Grand Nuage.
- Banc d'images dans `banc/`, pour photographier les menus dans le vrai client Minecraft 1.21.11 :
  - `Essai.java` ouvre chaque menu avec des données inventées (commande `essai`), dont les menus prévus Cadeau et Réglages ;
  - `client.py` télécharge le client officiel ; `preparer.sh` prépare le tout dans un dossier hors du dépôt.
- Essayé : les plugins (étape 4 + `Essai.java`, Grand Nuage) se compilent et le serveur Paper local démarre avec eux.
- Pas essayé : `preparer.sh` lui-même (il regroupe les commandes lancées à la main), la commande `essai` et le lancement du client.

## En cours
**Aucune image n'est encore faite.** Il manque aussi l'étude, le guide de style, la liste d'améliorations et les images avant / après.

Pistes venues de la lecture du code et du calcul, **à vérifier en image** avant d'en conclure quoi que ce soit :
1. **Textes flous ou abîmés.** Les fonds ont 6 points par pixel d'interface. Aux échelles 2 et 3, le jeu en garde 1 sur 3 et 1 sur 2. À l'échelle 4, le rapport est de 1,5, donc irrégulier. Si le jeu ne lisse pas, les lettres sortent abîmées. Vérifier d'abord comment il réduit ces images.
2. **Titre coupé en haut.** Le fond dépasse de 18 pixels au-dessus du coffre. Quand l'écran ne fait que 240 pixels d'interface de haut (854 × 480 à l'échelle 2, 1280 × 720 à l'échelle 3, 2560 × 1440 à l'échelle 6), il en sortirait environ 9.
3. **Titres différents avec et sans le pack** : « Droits » / « Droits des visiteurs », « Améliorer » / « Améliorations », « Vendre » / « Mettre en vente », « Boutique » / « Acheter ou vendre ».
4. **Pas de fond illustré** pour Cadeau, Réglages et les trois écrans du Grand Nuage : ils s'ouvrent en coffre classique, même avec le pack.
5. **États** : dans le menu principal, Cadeau et Réglages sont « Bientôt disponible » mais dessinés comme des boutons actifs.
6. **Mot « Inventaire »** écrit par le jeu par-dessus le fond, à gauche du solde : voir s'il gêne.
7. « Cerisier » est bien écrit dans `outils/pack.py` : reste à relire tous les autres textes.

## Prochaine étape précise
1. `interface/banc/preparer.sh <dossier vide hors du dépôt>`, puis `srv/lance.sh`.
2. Lancer le client sous Xvfb en 1920 × 1080 (`xdotool` et `imagemagick` à installer après `apt-get update`), un par échelle (2, 3, 4), plus un qui refuse le pack. Classe principale `net.minecraft.client.main.Main`, bibliothèques dans `mc/cp.txt`, options `guiScale`, `lang:fr_fr`, `pauseOnLostFocus:false`.
3. Écrire dans `srv/in` : `essai ile`, `essai graines`, `essai preparer`, puis `essai principal`, `essai creation`, etc., et photographier chaque menu avec et sans infobulle.
4. Juger, écrire le guide, classer les améliorations, faire les trois avant / après, envoyer la liste à Coordination.

Les captures contiennent des images de Mojang : ne pas les mettre dans le dépôt. N'y déposer que des images dessinées par le code.
