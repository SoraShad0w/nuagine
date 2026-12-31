"""Parcours réel : un serveur local avec tous les plugins, un joueur qui accepte le pack et un qui le refuse.
    python3 pack/banc/serveur_complet.py <jeu> <dossier avec paper.jar et plugins/> <dossier des photos>
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, OUT = map(os.path.abspath, sys.argv[1:4]); os.makedirs(OUT, exist_ok=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25597\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=5\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); clients = []
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, f, n=40):
    for _ in range(n * 2):
        if os.path.exists(f) and re.search(motif, open(f, errors='replace').read()): return True
        time.sleep(.5)
    print('attente dépassée :', motif); return False
def clavier(k, *a): subprocess.run(['xdotool', *a], env={**os.environ, 'DISPLAY': f':{92 + k}'})
def photo(nom):
    for k, n in enumerate(('accepte', 'refuse')): subprocess.run(['import', '-display', f':{92 + k}', '-window', 'root', f'{OUT}/{nom}-{n}.png'])
try:
    if not attendre(r'Done \(', SRV + '/srv.log'): sys.exit(1)
    for k, n in enumerate(('Accepte', 'Refuse')): clients.append(jeu.lancer(J, f'{SRV}/client{k}', None, 92 + k, ['--quickPlayMultiplayer', '127.0.0.1:25597'], nom=n, numero=5 + k))
    for k in (0, 1): attendre('Connecting to', f'{SRV}/client{k}/logs/latest.log')
    time.sleep(5); photo('question')
    clavier(0, 'mousemove', '408', '473', 'sleep', '0.3', 'click', '1'); clavier(1, 'mousemove', '868', '473', 'sleep', '0.3', 'click', '1')
    if not all(attendre(n + r'.* logged in with entity id', SRV + '/srv.log', 20) for n in ('Accepte', 'Refuse')): sys.exit(1)
    time.sleep(6); photo('arrivee'); dire('playsound nuagine_decor:petales master @a', 'playsound nuagine_decor:reussite master @a')
    for k in (0, 1): clavier(k, 'key', 't'); time.sleep(.5); clavier(k, 'type', '/menu'); clavier(k, 'key', 'Return')
    time.sleep(3); photo('menu')
    print(*[l for l in open(SRV + '/srv.log', errors='replace') if re.search(r'[Pp]ack|ERROR.*uagine|Exception', l)], sep='')
    for k in (0, 1): print(k, [l[:220] for l in jeu.problemes(jeu.journal(f'{SRV}/client{k}'))])
    if '--lieux' in sys.argv:                                  # spawn et Grand Nuage, avec et sans le pack : même endroit, même regard
        for k in (0, 1): clavier(k, 'key', 'Escape'); clavier(k, 'key', 'F1')
        dire('time set 3000', 'gamemode spectator Accepte', 'gamemode spectator Refuse', 'nuage admin avancer 100'); time.sleep(4)
        for nom, pos in (('arrivee-spawn', '0.5 103 14.5 180 0'), ('cerisier', '14.5 108 -12.5 142 -8'), ('boutique', '-13.5 103 -4.5 128 2'), ('nuage-loin', '0.5 112 52.5 0 14'), ('nuage-jardin', '-6.5 106 72.5 45 12')):
            for n in ('Accepte', 'Refuse'): dire(f'execute as {n} at @s run tp @s {pos}')
            time.sleep(5); photo(nom)
finally:
    for e, c in clients: c.kill(); c.wait(); e.terminate()
    dire('stop'); s.wait(30)
