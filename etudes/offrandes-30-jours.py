"""Jour où l'Arbre-cœur atteint chaque âge. Usage : python3 etudes/offrandes-30-jours.py [conseil]
Paniers de la branche iles (iles/plugin/src/main/resources/config.yml, 31 décembre 2026) ; gains de simulation-30-jours.py. Tout est calculé, rien n'est mesuré en jeu."""
from importlib import import_module
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); S = import_module('simulation-30-jours')
V = {'mineur': [96, 512, 1536, 3008, 4480, 5888], 'bûcheron': [96, 480, 1504, 3008, 4512, 6016], 'fermier': [96, 480, 1504, 3008, 4512, 6016], 'éleveur': [72, 336, 1008, 1824, 2736, 3648],
     'chasseur': [48, 240, 734, 1370, 2134, 2928], 'pêcheur': [36, 160, 361, 737, 1113, 1504], 'pétales': [100, 500, 1500, 3000, 4500, 6000]}      # ✿ de vente, trois envies sur sept
V2 = dict(V, **{'mineur': [96, 512, 1504, 2944, 4496, 6016], 'bûcheron': [96, 480, 1424, 2848, 4272, 5696], 'chasseur': [48, 152, 382, 700, 1082, 1464]})     # quantités conseillées dans offrandes-30-jours.md
def cas(v):
    t = [sorted(l[i] for l in v.values()) for i in range(6)]
    return {'trois envies les moins chères': [sum(x[:3]) for x in t], 'trois envies moyennes': [round(sum(x) * 3 / 7) for x in t], 'trois envies les plus chères': [sum(x[-3:]) for x in t]}
QUI = [('débutant 1 h', 1), ('régulier 2 h', 1), ('régulier 2 h', 2), ('régulier 2 h', 4), ('avancé 4 h', 4)]
if __name__ == '__main__':
    J = 180
    print('QUANTITÉS CONSEILLÉES' if 'conseil' in sys.argv else 'QUANTITÉS ACTUELLES')
    for c, l in cas(V2 if 'conseil' in sys.argv else V).items():
        for part in (.125, .2):
            for br in (False, True):
                print('\n%s %s, %g %% des gains, %s branches' % (c, l, part * 100, 'avec les' if br else 'sans'))
                for q, n in QUI:
                    a = S.simuler(S.PROFILS[q], n, J, arbre=(l, part, br))['ages']; print('  %-14s × %d :' % (q, n), '  '.join('%d: j%s' % (k, a.get(k, '180+')) for k in range(2, 8)))
