# État de la Qualité 7B (contenu et vie du serveur)

Branche `qualite-2`, scénarios 100 à 149. Le banc est celui de la 7 : rien n'y est modifié.

## Mission 1 : les cinq plugins de la Vie, `etape-5` commit fcceeb1 (sans NuagineAmbiance)
Base : Nuagine 0.5.0, NuagineEquilibre 1.0.0, NuagineSpawn 1.2.1. **Contrôle terminé, verdict envoyé à Coordination.**

| Scénario | Contenu |
|---|---|
| `vie-cadeau` | rafales, même compte deux fois, coupure au clic, minuit, inventaire plein, redémarrage, kill -9 |
| `vie-chat` | joueurs ordinaires, sourdine, modérateur, ignorer, textes piégés, prix du marché |
| `vie-evenements` | concours de bûcherons à quatre, pluie, calendrier, arrêt et kill -9 en plein événement |
| `vie-concours` | mine, récolte et pêche à deux, scores et gains exacts |
| `vie-reglages` | réglages, tableau de score, boutons des menus, avec et sans le pack |
| `vie-maj` | vraie mise à jour, kill -9, retour arrière, réinstallation |
| `vie-foule` | vingt joueurs en même temps ; à lancer seul |

Les scénarios existants passent aussi avec ces plugins, charge à 20 robots comprise.

## Relancer
```
essais/lancer.sh vie-cadeau vie-chat --branche vie/cadeau=fcceeb1 --branche vie/evenements=fcceeb1 --branche vie/chat=fcceeb1 --branche vie/tableau=fcceeb1 --branche vie/reglages=fcceeb1
```
- `vie-cadeau` déplace le fuseau pour changer de jour : ne pas le lancer juste avant 10 h ou 11 h UTC.
- Un menu agit un instant après le clic : attendre avant de le fermer, sinon le clic est perdu.
- Pour écouter tableau et chat dès l'arrivée, brancher l'écoute avant la fin de `entrer()`.
- `moments` a raté une fois (« il la rejoint à son retour ») avec cinq serveurs lancés en même temps, puis réussi deux fois avec un ou deux.

## Ensuite
Grand Nuage 1.0.1, quand Coordination le dira ; puis Objets et machines, l'Arbre-cœur et l'Aventure.
