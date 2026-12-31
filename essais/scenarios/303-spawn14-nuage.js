// La zone reposée par NuagineSpawn mord sur la passerelle du Grand Nuage (z 44 à 56) : après la pose, le nuage doit être entier.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { lireMonde, comparer, build } = require('../banc/monde');
module.exports = {
  titre: 'Spawn 1.4 et Grand Nuage : la repose n\'efface pas la passerelle', besoin: ['Nuagine', 'NuagineSpawn', 'NuagineNuage'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), { NuagineNuage, ...sans } = e.plugins, b = build(e.plugins.NuagineSpawn.jar), s = await e.serveur({ plugins: { ...sans, NuagineSpawn: publies().NuagineSpawn }, xmx: '1500M' }), noter = v => fs.writeFileSync(s.fichier('plugins', 'NuagineSpawn', 'pose.txt'), v); await attendre(() => s.depuis(/Climat du spawn réglé/), 90000); await s.arreter();
    const etapes = async (quand) => { await s.demarrer(); await attendre(() => s.depuis(/Grand spawn posé/), 90000); await attendre(() => s.depuis(/Nuage au moment 0/), 15000); await W(6000); e.note(`${quand} : ` + s.lignes.slice(s.debutLignes).filter(l => /Construction du|Grand spawn posé|Nuage au moment/.test(l)).map(l => l.slice(1, 9) + ' ' + l.replace(/.*\] ?/, '')).join(' ; ')); await s.arreter(); return lireMonde(s); };
    s.installer({ NuagineNuage, NuagineSpawn: e.plugins.NuagineSpawn }); const A = await etapes('nuage et Spawn 1.4 installés ensemble');
    await s.demarrer(); await W(7000); await s.demander('nuage admin redessiner', /redessiné/, 30000); await W(1000); await s.arreter(); const ref = lireMonde(s), trous = M => comparer(M, ref).blocs.filter(q => q[2] >= 43 && Math.abs(q[0]) <= 45 && !/vine|leaves|grass|dirt/.test(q[3] + q[4]));
    const x = trous(A); t('installés ensemble : nuage entier après la pose', !x.length, [x.length + ' blocs manquants', x.slice(0, 4)]);
    noter('1'); const y = trous(await etapes('Spawn 1.4 arrive, nuage déjà là')); t('nuage déjà là : entier après la pose', !y.length, [y.length + ' blocs manquants', y.slice(0, 4)]);
    // repose demandée à la main, serveur ouvert : le nuage ne se répare que toutes les dix minutes
    await s.demarrer(); await W(9000); s.dire('nuaginespawn poser'); await attendre(() => s.depuis(/Grand spawn posé/), 60000); await W(3000); await s.arreter(); const z = trous(lireMonde(s)); t('repose à la main (/nuaginespawn poser) : nuage entier', !z.length, [z.length + ' blocs manquants', z.slice(0, 4)]);
  }
};
