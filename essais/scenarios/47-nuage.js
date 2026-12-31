// Le Grand Nuage : dons, échoppe, vœu fini à deux, récolte dorée, coupure brutale. Rien ne doit se perdre ni se copier.
const fs = require('fs'), { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Grand Nuage : dons, échoppe, vœu exaucé, coupure brutale', besoin: ['Nuagine', 'NuagineNuage'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), G = 'execute in minecraft:nuagine_iles run '; if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    t('le nuage se pose', await attendre(() => s.depuis(/Nuage au moment 0 : \d+ blocs/), 40000));
    const a = await e.robot(s, 'Donneuse'), b = await e.robot(s, 'Donneur', { pack: 'accepte' }), etat = () => JSON.parse(fs.readFileSync(s.fichier('plugins', 'NuagineNuage', 'nuage.json'), 'utf8')), lireDep = () => { try { return JSON.parse(fs.readFileSync(s.fichier('plugins', 'NuagineNuage', 'depenses.json'), 'utf8')); } catch { return {}; } };
    // depuis la 1.0.1 : gagnées dans nuage.json (au point de sauvegarde, une dizaine de secondes après), dépensées dans depenses.json
    const D = n => { const x = etat(), y = lireDep(), k = Object.entries(x.donneurs).find(([, d]) => d.nom === n); return k ? { ...k[1], gouttes: k[1].gouttes - (y.partie === x.partie && y.par?.[k[0]] || 0) } : {}; };
    const droit = async (r, q) => { await r.clicBrut(r.case(q), 1); await W(700); };
    await a.ouvrir('/menu'); if (a.case('Grand Nuage') < 0) await a.cliquer('Activités'); await a.cliquer('Grand Nuage'); t('le bouton de /menu mène au nuage', a.menu && a.case('Blé') >= 0, a.boutons()); await a.fermer();
    await b.ouvrir('/nuage'); t('menu illustré avec le pack', /[\uE000-\uF8FF]/.test(b.menu?.titre || ''), b.menu?.titre); await b.fermer();
    // dons
    await a.recevoir('wheat', 200); await a.recevoir('wheat[custom_name="Souvenir"]', 5); await a.ouvrir('/nuage'); await a.cliquer('Blé'); t('clic gauche : 16 blés donnés', a.compte('wheat') === 189, a.compte('wheat'));
    await droit(a, 'Blé'); t('clic droit : jusqu\'à la limite de 100 points du jour', a.compte('wheat') === 105, a.compte('wheat')); await droit(a, 'Blé'); t('ensuite refusé et expliqué', a.compte('wheat') === 105 && await a.lu('assez donné pour aujourd', 1500));
    await attendre(() => D('Donneuse').points === 100, 20000); t('100 points, 20 gouttes', D('Donneuse').points === 100 && D('Donneuse').gouttes === 20, D('Donneuse')); t('l\'objet renommé est gardé', a.objets('wheat').some(i => i.count === 5)); await a.fermer();
    // échoppe : rafale de clics avec de quoi acheter trois fois
    await a.ouvrir('/nuage boutique'); const k = a.case('Pétales roses'); for (let i = 0; i < 25; i++) { if (a.menu) a.clicBrut(a.case('Pétales roses') >= 0 ? a.case('Pétales roses') : k); await W(70); } await W(3500);
    t('25 clics rapides : jamais plus que ses gouttes', a.compte('pink_petals') === 24 && D('Donneuse').gouttes === 2, [a.compte('pink_petals'), D('Donneuse').gouttes]); t('les plantes du jardin sont verrouillées', a.case('Fleur de chorus') >= 0 && a.menu.cases[a.case('Fleur de chorus')].name === 'gray_dye'); await a.fermer();
    // sur place
    await a.dire('/nuage aller'); t('/nuage aller y conduit en 3 secondes', await attendre(() => Math.abs(a.pos.z - 74.5) < 2 && Math.abs(a.pos.x - .5) < 2, 9000), a.pos); await W(1500);
    const sol = a.b.findBlock({ matching: x => !['air', 'barrier'].includes(x.name) && x.boundingBox === 'block', maxDistance: 3 }); t('un joueur ne peut rien casser au nuage', sol && !await a.casser(sol.position, 4000), sol?.name);
    await a.placer(43.5, 95, 125.5); t('tomber du nuage ramène au spawn', await attendre(() => a.auSpawn() && a.b.entity.onGround, 20000), a.pos);
    // deux joueurs finissent la même demande au même instant
    const c = await e.robot(s, 'Voisin'); s.dire('nuage admin avancer 80'); await attendre(() => etat().avance[0] > .5, 25000); const ble = etat().avance[0]; await b.recevoir('wheat', 64); await c.recevoir('wheat', 64); await b.ouvrir('/nuage'); await c.ouvrir('/nuage'); await Promise.all([b.clicBrut(b.case('Blé'), 1), c.clicBrut(c.case('Blé'), 1)]); await attendre(() => etat().avance[0] === 1, 25000); await W(500);
    const pris = 128 - b.compte('wheat') - c.compte('wheat'), pts = (D('Donneur').points || 0) + (D('Voisin').points || 0); t('demande finie à deux : chaque blé pris est compté', pris > 0 && pris === pts && pris < 64 && etat().avance[0] === 1, [ble, pris, pts, etat().avance]); await b.fermer(); await c.fermer();
    s.dire('nuage admin avancer 100'); t('vœu exaucé : annoncé à tous', await a.lu('Vœu exaucé', 5000) && etat); await attendre(() => etat().etape === 1, 25000); t('le jardin est compté', etat().etape === 1, etat().etape); await a.ouvrir('/nuage boutique'); t('les plantes du jardin se débloquent', a.case('Fleur de chorus') >= 0 && a.menu.cases[a.case('Fleur de chorus')].name === 'chorus_flower'); await a.fermer();
    // récolte dorée, sur l'île
    s.dire('clear Donneuse wheat'); const i = await e.ile(s, a), x = Math.floor(i.ax) + 1, y = Math.floor(i.ay), z = Math.floor(i.az); s.dire(`${G}setblock ${x} ${y - 1} ${z} farmland`); s.dire(`${G}setblock ${x} ${y} ${z} wheat[age=7]`); await W(800); await a.casser({ x, y, z }); await a.approcher({ x, y, z }, .4, 1500); t('récolte dorée : un blé mûr en donne deux', await attendre(() => a.compte('wheat') === 2, 5000), a.compte('wheat'));
    // coupure brutale juste après l'enregistrement d'un don
    await a.recevoir('chest', 1); await a.ouvrir('/nuage'); await W(300); await a.fermer(); await c.recevoir('cobblestone', 64); await c.ouvrir('/nuage'); await droit(c, 'Pierre'); await c.fermer(); const pv = D('Voisin').points; await attendre(() => D('Voisin').points > pv, 25000); await W(1000); const av = [c.compte('cobblestone'), D('Voisin').points, D('Voisin').gouttes, etat().avance.join()]; await s.tuer(); await s.demarrer(); await c.entrer(); await W(1000);
    const ap = [c.compte('cobblestone'), D('Voisin').points, D('Voisin').gouttes, etat().avance.join()]; t('après une coupure brutale : ni perdu, ni copié', av.join('|') === ap.join('|') && av[0] < 64, [av, ap]);
    t('le nuage retrouve son étape', await attendre(() => c.pos && s.depuis(/Done/), 1000) && etat().etape === 1); await W(9000); t('texte au-dessus du cœur : un seul', await (async () => { await c.dire('/nuage aller'); await W(7000); return (await s.compter('type=text_display,x=0,y=109,z=84,distance=..4').catch(() => NaN)) !== 0 && c.voit('text_display', [.5, 109.2, 84.5], 1.5).length === 1; })(), c.voit('text_display').map(q => q.position));
  }
};
