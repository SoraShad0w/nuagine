// De Spawn 1.4.0 à 1.4.1 en même temps que l'arrivée du Grand Nuage : normal, joueur présent, coupures brutales. Il faut --jar NuagineSpawn=1.4.1 et l'ancien jar dans SPAWN140.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { lireMonde, comparer, climat, build } = require('../banc/monde');
const NATUREL = /^(grass_block|dirt|short_grass|vine|weeping_vines|twisting_vines|cave_vines|cherry_leaves|azalea_leaves|flowering_azalea_leaves|spruce_leaves|fire|sweet_berry_bush|bamboo|kelp|sugar_cane|water|farmland|wheat|copper)/, net = l => l.filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4]));
module.exports = {
  titre: 'Spawn 1.4.1 et Grand Nuage arrivent ensemble', besoin: ['Nuagine', 'NuagineSpawn', 'NuagineNuage'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), { NuagineNuage, ...sans } = e.plugins, VIEUX = { jar: process.env.SPAWN140 }, NEUF = e.plugins.NuagineSpawn, b2 = build(VIEUX.jar), b3 = build(NEUF.jar);
    const s = await e.serveur({ plugins: { ...sans, NuagineSpawn: VIEUX }, xmx: '1500M' }), pose = () => { try { return fs.readFileSync(s.fichier('plugins', 'NuagineSpawn', 'pose.txt'), 'utf8').trim(); } catch { return null; } };
    await attendre(() => s.depuis(/Climat du spawn réglé/), 90000); const a = await e.robot(s, 'Insulaire'); await e.ile(s, a); await a.sortir(); await s.arreter(); const garde = s.dossier + '-depart'; fs.rmSync(garde, { recursive: true, force: true }); fs.cpSync(s.dossier, garde, { recursive: true }); const M0 = lireMonde(s);
    const depart = () => { fs.rmSync(s.dossier, { recursive: true, force: true }); fs.cpSync(garde, s.dossier, { recursive: true }); }, deux = { NuagineSpawn: NEUF, NuagineNuage };
    // référence : le nuage posé seul par lui-même, avec le spawn 1.4.0 déjà en place
    s.installer({ NuagineNuage }); await s.demarrer(); await attendre(() => s.depuis(/Nuage au moment 0/), 40000); await W(1000); await s.demander('nuage admin redessiner', /redessiné/, 30000); await W(500); await s.arreter(); const ref = lireMonde(s), lampes = new Set(); for (let y = b3.y0; y < b3.y0 + b3.H; y++) for (let z = b3.z0; z < b3.z0 + b3.L; z++) for (let x = b3.x0; x < b3.x0 + b3.W; x++) if (b3.bloc(x, y, z) !== b2.bloc(x, y, z)) lampes.add([x, y, z].join());
    t('entre 1.4.0 et 1.4.1, seules les lanternes changent', lampes.size === 8, [...lampes]);
    const juger = quand => { const M = lireMonde(s), d = net(comparer(ref, M).blocs).filter(q => !lampes.has(q.slice(0, 3).join())), l = b3.ecarts(M).filter(q => lampes.has(q.slice(0, 3).join())), h = comparer(M0, M); let c = 0; for (const q of comparer(ref, M).climats) if (b3.dedans(q[0], 100, q[2])) c++;
      t(`${quand} : nuage et spawn entiers, bloc à bloc`, !d.length && !l.length, [d.length, d.slice(0, 4), l.slice(0, 4)]); t(`${quand} : îles et coffres intacts, climat du spawn gardé`, !h.perdus.length && !h.boites.length && !c, [h.perdus, h.boites.slice(0, 2), c]); t(`${quand} : pose notée`, pose() === '3', pose()); };
    const finir = async () => { await attendre(() => s.depuis(/Climat du spawn réglé/) || (pose() === '3' && !s.depuis(/Construction du grand/)), 60000); await W(8000); };

    depart(); s.installer(deux); await s.demarrer(); const v = await e.robot(s, 'Present'); await v.placer(.5, 101, 40.5); const vivant = await attendre(() => s.depuis(/Grand spawn posé/), 60000); await finir(); t('joueur présent pendant la pose : ni mort ni tombé', vivant && v.pos.y > 95 && !s.depuis(/Present (fell|died|was|suffocated|hit)/), [v.pos, s.depuis(/Present (fell|died|was|suffocated|hit)/)]);
    e.note(s.lignes.slice(s.debutLignes).filter(l => /Construction du|Grand spawn posé|Nuage au moment|redessiné|Climat du/.test(l)).map(l => l.slice(1, 9) + ' ' + l.replace(/.*\] ?/, '')).join(' ; ')); await v.sortir(); await s.arreter(); juger('arrivée ensemble');
    await s.demarrer(); await W(9000); const encore = s.depuis(/Construction du grand spawn|Nuage au moment/); await s.arreter(); t('redémarrage : rien à refaire', !encore, encore);

    for (const [quand, r, ms] of [['0,2 s après le début de la pose', /Construction du grand spawn/, 200], ['dès « posé »', /Grand spawn posé/, 0], ['pendant la pose du nuage', /Grand spawn posé/, 900]]) {
      depart(); s.installer(deux); await s.demarrer({ pret: false }).catch(() => {}); await attendre(() => s.depuis(r), 60000, 3); if (ms) await W(ms); const note = pose(); await s.tuer(); e.note(`coupure ${quand} : pose.txt = ${note}, ${s.depuis(/Nuage au moment/) ? 'nuage déjà posé' : 'nuage pas encore fini'}`); await s.demarrer(); if (note !== '3') await attendre(() => s.depuis(/Grand spawn posé/), 60000); await finir(); await s.arreter(); juger(`coupure ${quand}`);
    }
    fs.rmSync(garde, { recursive: true, force: true });
  }
};
