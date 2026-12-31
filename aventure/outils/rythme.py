#!/usr/bin/env python3
"""Rythme de l'Aventurier avec la courbe à 200 niveaux (etudes/metiers-200.md). Calcul, pas mesure."""
PARTIE, MIN, UNIQUE = 800, 13, 1000      # points et minutes d'un donjon, prime de première fin d'un chapitre
cout = lambda n: 24 * n ** 1.5 if n <= 25 else 3000 + 45 * (n - 25)
total = [0, 0]
for n in range(1, 200): total.append(total[-1] + cout(n))
prime = lambda n: min(250, 25 * n)
print('points niveau 25/50/100/200 :', [round(total[n]) for n in (25, 50, 100, 200)], '| points par heure :', round(PARTIE * 60 / MIN))
for nom, chap, jours, aide in (('1 chapitre, 7 j', 1, 7, 0), ('1 chapitre + 3 aides', 1, 7, 3), ('1 chapitre, 3 j', 1, 3, 0), ('5 chapitres, 7 j', 5, 7, 0), ('5 chapitres, 3 j', 5, 3, 0)):
    j = (PARTIE * chap + 200 * aide) * jours / 7
    print(f'{nom:22}', {n: f'{(total[n] - UNIQUE * chap) / j:.0f} j, {(total[n] - UNIQUE * chap) / j * jours / 7 * (chap + aide) * MIN / 60:.0f} h' for n in (10, 25, 50, 75, 100, 200)})
x = PARTIE + UNIQUE; n = max(i for i in range(1, 201) if total[i] <= x); print('jour 1 : niveau', n, 'primes', sum(prime(i) for i in range(2, n + 1)), '| primes en tout', sum(prime(i) for i in range(2, 201)))
