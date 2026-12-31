"""Serveur arrêté : date de la veille les ventes et l'activité d'un joueur. Usage : veille.py .../plugins/Nuagine/donnees.db JOUEUR"""
import json, sqlite3, sys
c = sqlite3.connect(sys.argv[1]); u, = c.execute("select uuid from comptes where nom=?", (sys.argv[2],)).fetchone()
iles = [f"ile{i}" for i, j in c.execute("select id,json from iles") if json.loads(j)["chef"] == u]
for k in [u] + iles:
    r = c.execute("select json from donnees where espace='Nuagine:ventes' and cle=?", (k,)).fetchone()
    if r: d, v = json.loads(r[0]); c.execute("update donnees set json=? where espace='Nuagine:ventes' and cle=?", (json.dumps([d - 1, v]), k))
r = c.execute("select json from donnees where espace='NuagineMetiers' and cle=?", (u,)).fetchone(); m = json.loads(r[0]); m["jour"] -= 1
c.execute("update donnees set json=? where espace='NuagineMetiers' and cle=?", (json.dumps(m), u)); c.commit(); print("fait")
