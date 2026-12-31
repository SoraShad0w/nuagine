#!/usr/bin/env python3
"""Contrôle le chapitre 1 sans le jeu : peut-on aller du départ au Veilleur, à pied partout sauf dans le puits ?"""
import collections, math, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); import donjon as D
B = D.B; MOU = ('petals', 'fern', 'short_grass', 'carpet', 'light[', 'vines', 'tulip', 'lily_of', 'bluet', 'cluster', 'vine[', 'water', 'lily_pad')
dur = lambda p: (b := B.get(p)) is not None and not any(m in b for m in MOU)
def tient(x, y, z): return dur((x, y - 1, z)) and not dur((x, y, z)) and not dur((x, y + 1, z)) and 'wall' not in B[(x, y - 1, z)] and 'azalea' not in B[(x, y - 1, z)]
def voisins(p, saut):
    x, y, z = p; q = 4 if saut else 1
    for a in range(-q, q + 1):
        for c in range(-q, q + 1):
            d = math.hypot(a, c)
            if not d or d > (4.2 if saut else 1.5) : continue
            for b in (1, 0, -1, -2, -3):
                n = (x + a, y + b, z + c)
                if b == 1 and d > 3.7: continue            # saut réaliste : 2 à 3 blocs de vide en montant d'un bloc
                if tient(*n) and not dur((x, y + 2, z)) * (b == 1) and libre(p, n): yield n; break
def libre(p, n):
    k = max(abs(n[0] - p[0]), abs(n[2] - p[2])); h = max(p[1], n[1])
    return all(not dur((round(p[0] + (n[0] - p[0]) * i / k), h + e, round(p[2] + (n[2] - p[2]) * i / k))) for i in range(1, k) for e in (0, 1))
def atteint(dep, saut=lambda p: False, stop=lambda p: False):
    vu = {dep: None}; f = collections.deque([dep])
    while f:
        p = f.popleft()
        for n in voisins(p, saut(p)):
            if n not in vu and not stop(n): vu[n] = p; f.append(n)
    return vu
dep = (0, 101, 24); assert tient(*dep), 'départ'
puits = lambda p: -89 < p[2] < -65 and p[1] > 66; ok = True
def dis(nom, v): global ok; ok &= bool(v); print('OK ' if v else 'NON', nom)
V = atteint(dep, puits)
for nom, p in (('carillons', (1, 73, -45)), ('corniche du bas', (0, 73, -70)), ('corniche du haut', (0, 99, -86)), ('brumes', (0, 99, -111)), ('souvenirs', (0, 99, -143)), ('chez le Veilleur', (0, 99, -166)), ('centre du Veilleur', (0, 99, -172))): dis('on atteint : ' + nom, any((p[0] + a, p[1] + b, p[2] + c) in V for a in (-1, 0, 1) for b in (0, 1) for c in (-1, 0, 1)))
dis('le puits demande de sauter', not any(p[2] < -90 for p in atteint(dep)))
dis('aucune sortie : on reste dans le donjon', all(abs(p[0]) < 34 and p[2] > -204 for p in V) and not any(p[2] < -30 and p[1] > 125 for p in V))
S = atteint((12, 99, D.ZS)) if tient(12, 99, D.ZS) else {}; dis('passage secret derrière le feuillage', (15, 99, D.ZS) in S or any(p[0] > 14 for p in S)); dis('le secret est bien fermé', not any(p[0] > 12 and abs(p[2] - D.ZS) < 5 and p[1] < 103 for p in V))
if ok:
    n = next(p for p in V if p[2] == -86 and p[1] == 99); s = []
    while n and n[2] < -65: s.append(n); n = V[n]
    print('chemin le plus court dans le puits :', len(s), 'pas, dont', sum(max(abs(a[0] - b[0]), abs(a[2] - b[2])) > 1 for a, b in zip(s, s[1:])), 'sauts')
sys.exit(not ok)
