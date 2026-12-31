"""Effet des outils sur les gains (calcul, pas une mesure en jeu). Prix version 2 de l'étude Économie."""
# Temps du jeu : casser = dureté × 30 / vitesse, arrondi au-dessus, puis environ 6 battements avant le bloc suivant. 20 battements = 1 s.
import math
def bloc(durete, vitesse, frein=1): return math.ceil(durete * 30 / (vitesse * frein)) + 6
print('PIOCHE (pierre, 1,5)'); FREIN = .234; coup = bloc(1.5, 8, FREIN); PLEIN = 2.6      # 2,6 blocs utiles par coup en moyenne (supposé)
print(f'  un coup : {coup/20:.2f} s pour 3 blocs, soit {coup/PLEIN/20:.2f} s par bloc')
for nom, gain, valeur, vit in (('débutant, fer', 1200, 1.25, 6), ('régulier, diamant', 3600, 1.5, 8), ('régulier, diamant Efficacité III', 3600, 1.5, 18), ('avancé, diamant Efficacité V + Fortune III', 10000, 3.0, 34)):
    v2 = valeur if 'avancé' not in nom else 1.8                                             # sans Fortune, le minerai rapporte moins
    n = gain / valeur; t = bloc(1.5, vit) / 20; reste = 3600 / n - t; a = coup / PLEIN / 20
    bas, haut = v2 * 3600 / (a + reste), v2 * 3600 / (a + reste * .8)                       # .8 : on vise et on marche un peu moins
    print(f'  {nom} : {t:.2f} s par bloc, {gain} -> {bas:.0f} à {haut:.0f} ✿/h ({bas/gain-1:+.0%} à {haut/gain-1:+.0%})')
print('HACHE (arbre de 9 bûches, 3 ✿ la bûche, 4 s pour marcher et replanter)')
main = 9 * bloc(2, 8) / 20 + 4; eff5 = 9 * bloc(2, 34) / 20 + 4; aube = bloc(2, 8) / 20 + 8 * .7 + 1
for nb in (40, 200):
    pousse = nb * 3600 / (2 * 7 * 68.3)                                                       # deux étapes à 1 chance sur 7, un tirage toutes les 68 s
    for nom, t in (('diamant', main), ('Efficacité V', eff5), ('hache du bûcheron', aube)): q = min(pousse, 3600 * .6 / t); print(f'  {nb} pousses, {nom} : {t:.1f} s par arbre, {q*27:.0f} ✿/h, {q*t/60:.0f} min de travail')
print('HOUE (verrue à 2 ✿, une gardée pour replanter)')
for nb in (700, 6000):
    pousse = nb * 3600 / (3 * 10 * 68.3)
    for nom, t, net in (('à la main', .67, 2), ('Fortune III', .67, 3.5), ('houe des semis', .5, 2)): q = min(pousse, 3600 * .6 / t); print(f'  {nb} plants, {nom} : {q*net*2:.0f} ✿/h, {q*t/60:.0f} min de travail')
print('MATIÈRES : jours pour finir'); COUT = dict(forge=(5, 0, 0), pioche=(24, 0, 4), canne=(4, 12, 3), houe=(8, 10, 4), hache=(16, 6, 6))
for nom, e, s, p in (('débutant 1 h', 6, 2.5, 3), ('régulier 2 h', 15, 5, 4), ('avancé 4 h', 15, 5, 5)):
    E = S = Q = 0; l = []
    for o, (a, b, c) in COUT.items(): E += a; S += b; Q += c; l.append(f'{o} jour {max(math.ceil(E/e), math.ceil(S/s), math.ceil(Q/p))}')
    print('  ' + nom + ' : ' + ', '.join(l))
