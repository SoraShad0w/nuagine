"""Fabrique un jar d'essai avec un faux chapitre 2, sans toucher au code : python3 chapitre2.py <NuagineAventure.jar> <jar d'essai>.
Il prouve qu'un chapitre s'ajoute par ses seules données. Ce jar ne va jamais sur le vrai serveur."""
import sys, json, zipfile
a, b = sys.argv[1:]; i = zipfile.ZipFile(a); o = zipfile.ZipFile(b, 'w', zipfile.ZIP_DEFLATED); D = 'chapitres/'
for f in i.namelist():
    t = i.read(f)
    if f == D + 'aventure.json': j = json.loads(t); s = j['saisons'][0]; s['chapitres'].append('essai'); s['mystere'] -= 1; t = json.dumps(j)
    o.writestr(f, t)
c = json.loads(i.read(D + 'racines/chapitre.json')); r = json.loads(i.read(D + 'racines/reperes.json'))
garde = ['seuil', 'carillons', 'veilleur']      # trois salles sur six, dans un autre endroit du monde
c.update(nom='Chapitre d\'essai', zone=1, apres=['racines'], salles=[s for s in c['salles'] if s['id'] in garde], souvenirs=[]); c['salles'][1]['manches'] = [2]; c['fin']['coffre'] = 40; c['fin']['scene'] = []
r['salles'] = {k: v for k, v in r['salles'].items() if k in garde}
o.writestr(D + 'essai/chapitre.json', json.dumps(c)); o.writestr(D + 'essai/reperes.json', json.dumps(r)); o.writestr(D + 'essai/blocs.txt.gz', i.read(D + 'racines/blocs.txt.gz')); o.close()
