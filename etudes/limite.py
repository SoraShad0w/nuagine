"""Simule la limite de vente par île et par jour. Usage : python3 etudes/limite.py"""
ACTUEL = ([2500,7500,20000,60000,150000,3000,8000,25000,75000,2000,8000,25000,80000], [1500,6000,20000,60000,160000])
PROPOSE = ([2500,7500,20000,60000,260000,3000,8000,25000,130000,2000,8000,25000,135000], [1500,6000,20000,60000,260000])
GAIN_H = [1500,2500,4000,6000,8000,10000]      # par joueur selon le niveau du générateur (hypothèse)
# nom, joueurs, heures par jour, gain maximal par heure, gain par jour hors boutique
PROFILS = [('débutant',1,1,1500,900),('régulier',1,2,4000,1500),('avancé',1,4,10000,1500),('4 réguliers',4,2,4000,1500),('4 avancés',4,4,10000,1500)]

def net(brut, quota, p2, p3):
    a = min(brut, quota); b = min(brut - a, quota / 2)
    return a + p2 * b + p3 * (brut - a - b)

def simuler(n, h, cap, hors, prix, base, plus, p2, p3):
    reste, gen = sorted(prix[0]), prix[1]; solde, g, limites, brut_t, net_t = 100 * n, 0, 0, 0, 0
    for jour in range(1, 200):
        quota = base + (plus * (n - 1) if jour > 3 else 0); brut = n * h * min(cap, GAIN_H[g]); r = net(brut, quota, p2, p3)
        limites += brut > quota; brut_t += brut; net_t += r; solde += r + n * (hors + (760 if jour <= 15 else 0))
        while True:                              # le générateur d'abord, puis le moins cher
            if g < 5 and gen[g] <= solde: solde -= gen[g]; g += 1
            elif reste and reste[0] <= solde: solde -= reste.pop(0)
            else: break
        if g == 5 and not reste: return jour, limites, round(100 * (1 - net_t / brut_t)), round(net(n * h * cap, base + plus * (n - 1), p2, p3) / (n * h))
    return '>199', limites, round(100 * (1 - net_t / brut_t)), round(net(n * h * cap, base + plus * (n - 1), p2, p3) / (n * h))

for nom, prix in (('améliorations actuelles', ACTUEL), ('derniers paliers montés', PROPOSE)):
    for regle in ((1e12, 0, 1, 1), (20000, 4000, .3, .1)):
        print(nom, sum(prix[0] + prix[1]), regle)
        for p in PROFILS: print('  %-12s fin jour %s, %d jours limités, %d %% perdu, %d par heure' % ((p[0],) + simuler(*p[1:], prix, *regle)))
