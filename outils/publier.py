#!/usr/bin/env python3
"""Prépare distribution/ : une copie de chaque plugin et versions.json. Usage : publier.py plugin/build/libs/Nuagine.jar [autres.jar]
Un plugin déjà listé et non cité garde sa version."""
import hashlib, json, pathlib, re, shutil, sys, zipfile
d = pathlib.Path(__file__).resolve().parent.parent / 'distribution'; d.mkdir(exist_ok=True)
v = d / 'versions.json'
liste = {p['nom']: p for p in json.loads(v.read_text('utf-8'))['plugins']} if v.exists() else {}
for j in map(pathlib.Path, sys.argv[1:]):
    z = zipfile.ZipFile(j); y = z.read('paper-plugin.yml' if 'paper-plugin.yml' in z.namelist() else 'plugin.yml').decode()   # même ordre que Paper et MiseAJour.java
    nom, ver = (re.search(rf"^{k}: *['\"]?([^'\"\n]+)", y, re.M).group(1).strip() for k in ('name', 'version'))
    f, s = f'{nom}-{ver}.jar', hashlib.sha256(j.read_bytes()).hexdigest()
    if (d / f).exists() and hashlib.sha256((d / f).read_bytes()).hexdigest() != s: sys.exit(f'{f} est déjà publié avec un autre contenu : change le numéro de version.')
    shutil.copy(j, d / f); liste[nom] = dict(nom=nom, version=ver, fichier=f, sha256=s); print(nom, ver, s[:12])
v.write_text(json.dumps({'plugins': sorted(liste.values(), key=lambda p: p['nom'])}, indent=2, ensure_ascii=False) + '\n', 'utf-8')
