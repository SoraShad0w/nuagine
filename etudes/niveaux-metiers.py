"""Courbe des métiers jusqu'au niveau 200. Usage : python3 etudes/niveaux-metiers.py"""
import math
cout = lambda n: round(24 * n ** 1.5) if n <= 25 else 3000 + 45 * (n - 25)   # du niveau n au suivant
prime = lambda n: min(25 * n, 250)                                           # en arrivant au niveau n
chance = lambda n: 10 * math.sqrt(n / 200)                                   # butin doublé, en %
PALIERS = (5, 10, 25, 50, 75, 100, 125, 150, 175, 200)
total = lambda n: sum(cout(k) for k in range(1, n))
# XP par heure d'un joueur régulier (hypothèses), avec XP Fermier 3 au lieu de 2 (cultures), Éleveur x3, Chasseur x3, Pêcheur x2
REGULIER = {'Mineur': 3400, 'Bûcheron': 3200, 'Fermier': 3300, 'Éleveur': 2880, 'Chasseur': 3000, 'Pêcheur': 2880}
def heures(cible, xph):
    """40 % du rythme jusqu'au niveau 10, 80 % jusqu'au 25, puis plein rythme."""
    return sum(cout(k) / (xph * (.4 if k < 10 else .8 if k < 25 else 1)) for k in range(1, cible))
def frein(xph, seuil=4000): return min(xph, seuil) + max(0, xph - seuil) / 4
if __name__ == '__main__':
    print('niveau, points, primes cumulées, butin doublé')
    for n in PALIERS: print(n, total(n), sum(prime(k) for k in range(2, n + 1)), '%.1f %%' % chance(n))
    for m, x in REGULIER.items(): print(m, ['%.1f' % heures(n, x) for n in PALIERS])
    for nom, x in (('Mineur avancé', 6900), ('grosse ferme à monstres', 15000), ('gros élevage', 21600)):
        print(nom, 'niveau 200 : %d h sans frein, %d h avec' % (heures(200, x), heures(200, frein(x))))
