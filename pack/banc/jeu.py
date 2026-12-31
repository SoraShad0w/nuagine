"""Lance le vrai client 1.21.11 sans écran. Rien de ce qui en sort (captures, fichiers du jeu) ne va dans le dépôt."""
import os, re, shutil, subprocess, tempfile, time
def lancer(jeu, dossier, pack=None, affichage=90, extra=(), taille=(1280, 720), options=(), nom='Essai', numero=1):
    """Client dans son propre dossier ; pack = zip à activer. Renvoie (écran, client)."""
    jeu = os.path.abspath(jeu); os.makedirs(dossier + '/resourcepacks', exist_ok=True); packs = '["vanilla"]'
    if pack: shutil.copy(pack, dossier + '/resourcepacks/essai.zip'); packs = '["vanilla","file/essai.zip"]'
    o = ['version:4671', 'lang:fr_fr', 'guiScale:3', 'pauseOnLostFocus:false', 'onboardAccessibility:false', 'skipMultiplayerWarning:true', 'tutorialStep:none', 'joinedFirstServer:true', 'narrator:0', 'renderDistance:6', 'maxFps:30',
         'soundCategory_master:0.0', 'resourcePacks:' + packs, 'incompatibleResourcePacks:[]', *options]
    open(dossier + '/options.txt', 'w').write('\n'.join(o) + '\n')
    ecran = subprocess.Popen(['Xvfb', f':{affichage}', '-screen', '0', f'{taille[0]}x{taille[1]}x24', '+extension', 'GLX'], stderr=subprocess.DEVNULL); time.sleep(1)
    cp = ':'.join(os.path.join(jeu, x) for x in open(jeu + '/cp.txt').read().split(':')); idx = os.listdir(jeu + '/assets/indexes')[0][:-5]
    c = subprocess.Popen(['java', '-Xmx2G', '-cp', cp, 'net.minecraft.client.main.Main', '--username', nom, '--version', '1.21.11', '--accessToken', '0', '--uuid', f'0000000000004000800000000000000{numero}', '--gameDir', os.path.abspath(dossier),
        '--assetsDir', jeu + '/assets', '--assetIndex', idx, '--width', str(taille[0]), '--height', str(taille[1]), *extra], cwd=dossier, stdout=open(dossier + '/sortie.txt', 'w'), stderr=subprocess.STDOUT,
        env={**os.environ, 'DISPLAY': f':{affichage}', 'LIBGL_ALWAYS_SOFTWARE': '1', 'ALSOFT_DRIVERS': 'null'})
    return ecran, c
def journal(d):
    try: return open(d + '/logs/latest.log', encoding='utf-8', errors='replace').read()
    except FileNotFoundError: return ''
def problemes(t):
    """Lignes d'avertissement ou d'erreur, avec la première ligne qui les suit."""
    r = []; l = t.splitlines()
    for i, x in enumerate(l):
        if m := re.match(r'\[[^]]*\] \[[^]]*/(WARN|ERROR|FATAL)\]:? ?(.*)', x): r.append(m[2] + (' | ' + l[i + 1].strip() if i + 1 < len(l) and not l[i + 1].startswith('[') else ''))
    return r
def comparer(jeu, pack, attente=45):
    """Charge le jeu avec et sans le pack, en même temps ; renvoie les problèmes que seul le pack provoque."""
    base = tempfile.mkdtemp(); p = []
    try:
        for k, x in enumerate((None, pack)): p.append((f'{base}/{k}', *lancer(jeu, f'{base}/{k}', x, 90 + k)))
        fin = time.time() + attente
        def pret(d): t = journal(d); return 'atlas/gui.png' in t and 'Sound engine started' in t
        while time.time() < fin and not all(pret(d) for d, _, _ in p) and all(c.poll() is None for _, _, c in p): time.sleep(1)
        time.sleep(5); (a, b) = (journal(d) for d, _, _ in p); r = []
        if p[1][2].poll() is not None: r.append('le jeu s’est arrêté')
        if not pret(p[0][0]): r.append('le jeu ne démarre pas, même sans pack : le banc est à réparer')
        if not pret(p[1][0]): r.append('chargement non terminé')
        if 'file/essai.zip' not in b: r.append('pack refusé par le jeu')
        if len(re.findall('Reloading ResourceManager', b)) > len(re.findall('Reloading ResourceManager', a)): r.append('le jeu a rechargé ses ressources : pack abandonné ?')
        chiffres = lambda s: re.sub(r'[0-9a-f]{6,}|\d+', '#', s); connus = {chiffres(x) for x in problemes(a)}
        return r + [x for x in dict.fromkeys(problemes(b)) if chiffres(x) not in connus]
    finally:
        for _, e, c in p: c.kill(); c.wait(); e.terminate(); e.wait()
        shutil.rmtree(base, ignore_errors=True)
