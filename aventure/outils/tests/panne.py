"""Fabrique un jar d'essai où la dernière scène provoque une erreur : python3 panne.py <NuagineAventure.jar> <jar d'essai>. Ne va jamais sur le vrai serveur."""
import sys,json,zipfile
i=zipfile.ZipFile(sys.argv[1]);o=zipfile.ZipFile(sys.argv[2],'w',zipfile.ZIP_DEFLATED)
for f in i.namelist():
    t=i.read(f)
    if f=='chapitres/racines/chapitre.json': j=json.loads(t); del j['fin']['cloche']; t=json.dumps(j)
    o.writestr(f,t)
o.close()
