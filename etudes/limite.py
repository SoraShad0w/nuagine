UP=sorted([2500,7500,20000,60000,150000,3000,8000,25000,75000,2000,8000,25000,80000]); GEN=[1500,6000,20000,60000,160000]
RATE=[1500,2500,4000,6000,8000,10000]
def net(b,a1,a2,p2,p3): return min(b,a1)+p2*max(0,min(b,a1+a2)-a1)+p3*max(0,b-a1-a2)
def sim(n,h,cap,L,mult=1.0,hors=1500,jours=120,plein=False):
    solde=100*n; g=0; reste=list(UP); fini=None; touche=0; tot30=0; der=0; perte=0
    for d in range(1,jours+1):
        r=min(cap,RATE[5 if plein else g])*mult; brut=n*h*r; q=net(brut,*L); aide=n*(hors+(760 if d<=15 else 0))
        if d<=30: touche+=brut>L[0]; tot30+=q+aide; der=q/(n*h); perte+=brut-q
        solde+=q+aide
        while True:                       # générateur d'abord s'il est abordable, sinon le moins cher
            c=[]; 
            if g<5: c.append((GEN[g],'g'))
            if reste: c.append((reste[0],'u'))
            c=[x for x in c if x[0]<=solde]
            if not c: break
            x=next((y for y in c if y[1]=='g'),c[0]); solde-=x[0]
            if x[1]=='g': g+=1
            else: reste.pop(0)
        if g==5 and not reste: fini=d; break
    return fini,touche,round(tot30),round(der)
P=[('débutant 1h',1,1,1500,900),('régulier 2h',1,2,4000,1500),('avancé 4h',1,4,10000,1500),('équipe 4 réguliers 2h',4,2,4000,1500),('équipe 4 avancés 4h',4,4,10000,1500)]
for L in((8000,8000,.5,.05),(20000,20000,.5,.15),(15000,15000,.5,.10),(20000,15000,.4,.05),(20000,10000,.3,.05),(15000,10000,.5,.10),(20000,20000,.25,.05),(1e12,1,1,1)):
    print(L)
    for nom,n,h,cap,x in P:
        o=sim(n,h,cap,L,1,x); w=sim(n,h,cap,L,1.35,x); print('  %-23s fini j%s | jours limités/30: %d | 30j: %d | dernier gain boutique/h/joueur %d || +35%%: fini j%s'%(nom,o[0],o[1],o[2],o[3],w[0]))
