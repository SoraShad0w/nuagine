"""Plante un grand arbre (âge 6, branches au niveau 4) sur chaque île du banc, serveur arrêté : foule.py <nuagine.db>"""
import json, sqlite3, sys
d=sqlite3.connect(sys.argv[1]); n=0
for k,j in d.execute('SELECT id,json FROM iles').fetchall():
    i=json.loads(j); x,y,z=int(i['x'])+4,int(i.get('ay') or 101),int(i['z'])+4
    d.execute('INSERT OR REPLACE INTO donnees VALUES(?,?,?)',('NuagineArbre',str(k),json.dumps(dict(x=x,y=y,z=z,cote=0,age=6,taille=0,niveaux=[4]*4,prenom='Mochi',deplace=0)))); d.execute('INSERT OR REPLACE INTO donnees VALUES(?,?,?)',('NuagineAmeliorations',str(k),json.dumps(dict(zone=4,equipe=4,generateur=4,cultures=4)))); n+=1
d.commit(); print(n,'arbres')
