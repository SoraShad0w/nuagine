"""Simule 30 jours d'économie avec tout ce qui sort avant l'ouverture. Usage : python3 etudes/simulation-30-jours.py
Réglages recopiés de etape-4 c038d6d, etape-5 fcceeb1, iles d8c0453, objets 7c13d78, aventure f275773, metiers bf3e462.
Les quantités par heure et les habitudes sont des HYPOTHÈSES (dictionnaire PROFILS), rien n'est mesuré en jeu."""
import math, sys
GEN = [dict(c=4, cu=2), dict(c=7, cu=4, f=3), dict(c=8, cu=4, f=6, r=1), dict(c=9, cu=4, f=8, r=2, o=2, l=.5), dict(c=9, cu=4, f=8.5, r=2.5, o=2.5, l=.7, d=.2), dict(c=9, cu=4, f=9, r=3, o=3, l=1, d=.4, e=.3)]
VAUT = dict(c=3, cu=3.5 * 2, f=5, r=4.5, o=8, l=6.5, d=40, e=0)            # ✿ par minerai cassé, métaux fondus, prix version 2
def bloc(g, fortune):                                                      # ✿ par bloc cassé au générateur
    m = GEN[g]; return (100 - sum(m.values())) / 100 + sum(p / 100 * VAUT[k] * (1 if not fortune else 1.33 if k == 'r' else 2.2) for k, p in m.items())
AMELIO = {'zone': [(2500, 3), (7500, 8), (20000, 15), (60000, 25), (150000, 40)], 'equipe': [(3000, 2), (8000, 6), (25000, 14), (75000, 25)],
          'generateur': [(1500, 2), (6000, 6), (20000, 12), (60000, 20), (160000, 35)], 'cultures': [(2000, 3), (8000, 8), (25000, 16), (80000, 28)]}
AVENTURE = [('', 0, 50), ('', 0, 50), ('vente', 30, 50), ('', 0, 75), ('', 0, 100), ('', 0, 100), ('ile', 2, 250), ('amelio', 1, 250), ('', 0, 200), ('', 0, 250), ('metier', 5, 300), ('', 0, 300), ('', 0, 400),
            ('ile', 10, 750), ('vente', 5000, 750), ('metier', 15, 1000), ('amelio', 6, 1500), ('ile', 30, 5000)]
CADEAU = [50, 60, 70, 80, 100, 100, 250]
OFFRANDES = [180, 700, 2200, 4400, 6700, 9000]                             # trois paniers de prix moyen, en ✿ de vente manquée (iles/outils/offrandes.py)
cout = lambda n: round(24 * n ** 1.5) if n <= 25 else 3000 + 45 * (n - 25)
prime = lambda n: min(25 * n, 250)
def niveau(xp):
    n = 1
    while n < 200 and xp >= cout(n): xp -= cout(n); n += 1
    return n
# h : heures par jour ; vend / bat : part du temps ; blocs : par heure ; autre : autre activité (cultures, bois), ✿ par heure ; cap : pour ne pas compter plus que la cible ;
# xp : points de métier par heure ; pts : points d'île par heure de construction ; quetes : par jour ; sem : concours + pluies et donjons par semaine
PROFILS = {
 'débutant 1 h':  dict(h=1, vend=.55, bat=.25, blocs=1000, autre=800, cap=1500, xp=1500, pts=700, fortune=9, quetes=2, concours=1, pluie=1, donjon=1, donjon2=0),
 'régulier 2 h':  dict(h=2, vend=.55, bat=.25, blocs=2000, autre=4500, cap=5000, xp=3000, pts=1500, fortune=3, quetes=3, concours=2, pluie=1, donjon=4, donjon2=1),
 'avancé 4 h':    dict(h=4, vend=.6, bat=.2, blocs=3000, autre=10000, cap=12000, xp=4000, pts=2500, fortune=2, quetes=3, concours=4, pluie=2, donjon=7, donjon2=5),
 'acharné 8 h':   dict(h=8, vend=.75, bat=.1, blocs=3000, autre=22000, cap=22000, xp=4500, pts=2500, fortune=1, quetes=3, concours=4, pluie=2, donjon=7, donjon2=7)}
def paye(brut, quota): a = min(brut, quota); b = min(brut - a, quota / 2); return a + .3 * b + .1 * (brut - a - b)
EQUIPE = (0, 0, 0, 0, .25, .5)                                             # offrandes en plus par coéquipier, pour les âges 6 et 7
BRANCHES = [1, 4, 8, 12, 16]                                               # améliorations achetées, au total, pour les âges 2 à 6
def simuler(p, n, jours=30, base=20000, plus=4000, arbre=None):
    # arbre : (six paniers en ✿, part des gains offerte, les branches font grandir) ; rien : les réglages de l'étude, sans les branches
    ages, hier = {}, 0
    s = dict(vente=0, quetes=0, aventure=0, cadeau=0, evenements=0, metiers=0, donjon=0); d = dict(ameliorations=0, forge=0); offert = 0
    solde = 100 * n; g = 0; fait = {k: 0 for k in AMELIO}; ile = 0; xp = [0] * 7; brut_t = 0; etape = 0; age = 0; panier = 0; limites = 0; fini = None; suivi = []; age5 = None
    for j in range(1, jours + 1):
        monte = min(1, .35 + j * .06)                                      # installation : le débit monte sur dix jours
        g = fait['generateur']; h = max(min(p['cap'], p['blocs'] * bloc(g, g >= p['fortune'])), min(p['autre'], p['autre'] * monte))
        brut = n * p['h'] * p['vend'] * h * monte
        if arbre:                                                          # plusieurs âges possibles le même jour
            panier += arbre[1] * (hier or brut); don = arbre[1] * (hier or brut); offert += don; brut -= min(brut, don)
            while age < 6 and panier >= arbre[0][age] * (1 + EQUIPE[age] * (n - 1)): panier -= arbre[0][age] * (1 + EQUIPE[age] * (n - 1)); age += 1; ages.setdefault(age + 1, j)
            if age == 6: panier = 0
        part = 0 if arbre else min(OFFRANDES[age] * (1 + (0, 0, 0, 0, .25, .5)[age] * (n - 1)) - panier, .12 * brut) if age < 6 else 0
        offert += part; panier += part; brut -= part                       # on offre avant de vendre, 12 % au plus
        while not arbre and age < 6 and panier >= OFFRANDES[age] * (1 + (0, 0, 0, 0, .25, .5)[age] * (n - 1)) - 1: panier = 0; age += 1
        if age >= 4 and age5 is None: age5 = j
        quota = base + (plus * (n - 1) if j > 3 else 0); limites += brut > quota; r = paye(brut, quota); brut_t += brut; s['vente'] += r; gain = r
        q = n * (p['quetes'] * 270 + (300 if p['quetes'] == 3 else 0)); s['quetes'] += q; gain += q
        c = n * CADEAU[(j - 1) % 7]; s['cadeau'] += c; gain += c
        e = n * (p['concours'] * 160 + p['pluie'] * 90) / 7; s['evenements'] += e; gain += e
        o = n * (p['donjon'] * 400 + p['donjon2'] * 200) / 7 + (n * 500 if j == 3 else 0); s['donjon'] += o; gain += o
        total = p['h'] * p['xp'] * (.5 if j <= 3 else 1)                   # un joueur-type ; 55 % dans son métier, le reste dans les cinq autres
        for k in range(7):
            avant = niveau(xp[k]); xp[k] += total * (.55 if k == 0 else .09) if k < 6 else (800 * p['donjon'] + 200 * p['donjon2']) / 7 + (1000 if j == 3 else 0)
            m = n * sum(prime(x) for x in range(avant + 1, niveau(xp[k]) + 1)); s['metiers'] += m; gain += m
        ile += n * p['h'] * p['bat'] * p['pts'] * .8                       # maximum par type de bloc : un peu de perte
        niv = int((ile / 40) ** (1 / 1.6)); solde += gain
        if j == (1 if p['h'] > 1 else 2): solde -= 1500; d['forge'] += 1500
        while True:
            dispo = [(l[fait[k]][0], k) for k, l in AMELIO.items() if fait[k] < len(l) and l[fait[k]][1] <= niv]
            dispo.sort(key=lambda x: (x[1] != 'generateur', x[0]))
            ok = next((x for x in dispo if x[0] <= solde), None) if not dispo or dispo[0][0] > solde * 4 else (dispo[0] if dispo[0][0] <= solde else None)
            if not ok: break
            solde -= ok[0]; d['ameliorations'] += ok[0]; fait[ok[1]] += 1
        if arbre and arbre[2]:
            while age < 5 and sum(fait.values()) >= BRANCHES[age]: age += 1; ages.setdefault(age + 1, j)      # les dons déjà faits restent comptés
        hier = gain
        if fini is None and all(fait[k] == len(AMELIO[k]) for k in AMELIO): fini = j
        while etape < len(AVENTURE):
            t, b, v = AVENTURE[etape]
            if {'': 99, 'vente': brut_t / n, 'ile': niv, 'amelio': sum(fait.values()), 'metier': niveau(xp[0])}[t] < b or (t == '' and etape > 3 * j * p['h']): break
            solde += n * v; s['aventure'] += n * v; etape += 1
        suivi.append(solde)
    return dict(ages=ages, s=s, d=d, solde=solde, offert=offert, age=age + 1, fini=fini, limites=limites, brut=brut_t, fait=fait, niv=niv, metier=niveau(xp[0]), autres=niveau(xp[1]), aventurier=niveau(xp[6]), suivi=suivi, h=p['h'] * n * jours)
if __name__ == '__main__':
    print('✿ par bloc au générateur, sans / avec Fortune III :', ['%.2f / %.2f' % (bloc(g, 0), bloc(g, 1)) for g in range(6)])
    J = int(sys.argv[1]) if len(sys.argv) > 1 else 30
    for nom, p in PROFILS.items():
        for n in (1, 2, 4):
            r = simuler(p, n, J); t = sum(r['s'].values()); hors = (t - r['s']['vente']) / n / J
            print('\n%s × %d : gagné %d par joueur (%d par heure), hors boutique %d par jour ; dépensé %d %% ; solde de l\'île %d' % (nom, n, t / n, t / r['h'], hors, 100 * sum(r['d'].values()) / t, r['solde']))
            print('   sources %%', {k: round(100 * v / t) for k, v in r['s'].items()}, '| offrandes %d, arbre âge %d' % (r['offert'], r['age']))
            print('   jours limités %d, perdu %d %% | améliorations %s, finies %s | île %d, métier %d, autres %d, Aventurier %d' % (r['limites'], 100 - 100 * r['s']['vente'] / r['brut'], list(r['fait'].values()), r['fini'], r['niv'], r['metier'], r['autres'], r['aventurier']))
