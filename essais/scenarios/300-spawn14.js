// NuagineSpawn 1.4.0 : le décor (build 2) est reposé une seule fois par la mise à jour, et rien d'autre ne change dans le monde.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { lireMonde, comparer, build } = require('../banc/monde');
/** Vie normale du monde : l'herbe s'étend, les lianes et les feuilles changent. */
const NATUREL = /^(grass_block|dirt|short_grass|vine|weeping_vines|twisting_vines|cave_vines|cherry_leaves|azalea_leaves|flowering_azalea_leaves|spruce_leaves|fire|sweet_berry_bush|bamboo|kelp|sugar_cane|water|farmland|wheat|copper)/;
module.exports = {
  titre: 'Spawn 1.4 : repose unique, îles intactes bloc à bloc', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), NEUF = e.plugins.NuagineSpawn, VIEUX = P.NuagineSpawn, b2 = build(NEUF.jar), b1 = build(VIEUX.jar), G = 'execute in minecraft:nuagine_iles run ', pose = s => { try { return fs.readFileSync(s.fichier('plugins', 'NuagineSpawn', 'pose.txt'), 'utf8').trim(); } catch { return null; } };
    const s = await e.serveur({ plugins: P, xmx: '1500M' }); if (!t('la version publiée pose son spawn', await attendre(() => s.depuis(/Grand spawn posé/), 90000))) return; await attendre(() => s.depuis(/Climat du spawn réglé/), 60000);
    const a = await e.robot(s, 'Insulaire'), v = await e.robot(s, 'Visiteur'), i = await e.ile(s, a); await a.recevoir('gold_ingot', 7); const c = await a.coffre(a.trouver('chest').position); await c.deposit(a.b.registry.itemsByName.gold_ingot.id, null, 7); await c.close();
    // repères tout contre la zone reposée, sur chacune de ses faces, puis dans la zone (celui-là doit disparaître) et sur l'île
    const D = [[b2.x0 - 1, 100, 0], [b2.x0 + b2.W, 100, 0], [0, 100, b2.z0 - 1], [0, 100, b2.z0 + b2.L], [0, b2.y0 - 1, 0], [0, b2.y0 + b2.H, 0], [i.x + 2, 115, i.z]], X = [30, 130, 0];
    for (const q of [...D, X]) { s.dire(`${G}forceload add ${q[0]} ${q[2]}`); await W(150); s.dire(`${G}setblock ${q.join(' ')} gold_block`); } await W(500); s.dire(`${G}forceload remove all`);
    await v.placer(-4.5, 101, 18.5); await W(500); await a.sortir(); await v.sortir(); await s.arreter(); const M0 = lireMonde(s); t('témoin : spawn publié conforme à son build', b1.ecarts(M0).filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4])).length <= 1, b1.ecarts(M0).slice(0, 8));

    // mise à jour, un joueur sur son île et un à la place d'une stèle
    s.installer({ NuagineSpawn: NEUF }); await s.demarrer(); await Promise.all([a.entrer(), v.entrer()]); const ici = a.pos.clone(); t('la 1.4 repose le décor', await attendre(() => s.depuis(/Grand spawn posé/), 90000)); e.note(s.depuis(/Grand spawn posé/)?.replace(/.*: /, '') + `, retards : ${s.retards}`); await W(2500);
    t('joueur au spawn : ramené à l\'arrivée, vivant', v.auSpawn() && Math.hypot(v.pos.x - .5, v.pos.z - 12.5) < 2 && v.b.health === 20, [v.pos, v.b.health]); t('joueur sur son île : pas déplacé', a.pos.distanceTo(ici) < 1.5 && a.surIle(i, 12), [ici, a.pos]); t('noté fait', pose(s) === '2', pose(s));
    await v.placer(.5, 101, 18.5); await W(1500); const textes = v.voit('text_display').map(x => [x.position, JSON.stringify(x.metadata)]).filter(([, m]) => /légendes|Bientôt/.test(m)); t('mur des légendes : deux titres, deux « Bientôt disponible »', textes.filter(([, m]) => /Mur des légendes/.test(m)).length === 2 && textes.filter(([, m]) => /Bientôt disponible/.test(m)).length === 2, textes.map(q => q[0]));
    const n = [await s.compter('type=mannequin'), await s.compter('type=interaction'), await s.compter('type=text_display')]; t('cinq personnages, cinq zones de clic', n[0] === 5 && n[1] === 5, n); await a.sortir(); await v.sortir(); await s.arreter();
    const M1 = lireMonde(s), d = comparer(M0, M1), hors = d.blocs.filter(q => !b2.dedans(...q) && !(NATUREL.test(q[3]) || NATUREL.test(q[4]))), e2 = b2.ecarts(M1).filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4]));
    e.note(`${M0.size} morceaux comparés, ${d.blocs.length} blocs changés dont ${d.blocs.filter(q => !b2.dedans(...q)).length} hors du spawn (nature)`); t('hors du spawn : aucun bloc changé, îles comprises', !hors.length, hors.slice(0, 8)); t('aucun morceau de monde perdu', !d.perdus.length, d.perdus); t('aucun climat changé', !d.climats.length, d.climats.slice(0, 5));
    // de build à build : le compte exact de ce que la mise à jour change, monté en bloc sur bloc
    let ecart = 0; for (let y = b2.y0; y < b2.y0 + b2.H; y++) for (let z = b2.z0; z < b2.z0 + b2.L; z++) for (let x = b2.x0; x < b2.x0 + b2.W; x++) if (b1.bloc(x, y, z) !== b2.bloc(x, y, z)) ecart++;
    const steles = d.blocs.filter(q => b2.dedans(...q) && b1.bloc(...q) !== b2.bloc(...q)), autres = d.blocs.filter(q => b2.dedans(...q) && b1.bloc(...q) === b2.bloc(...q) && q.slice(0, 3).join() !== X.join() && !NATUREL.test(q[3]) && !NATUREL.test(q[4])); t('exactement les 127 blocs des stèles changent', ecart === 127 && steles.length >= 120 && steles.every(q => Math.abs(q[0]) <= 6 && Math.abs(q[0]) >= 4 && q[2] >= 15 && q[2] <= 21) && !autres.length, [ecart, steles.length, autres.slice(0, 5)]);
    t('aucun coffre ni autre contenu changé', !d.boites.length, d.boites.slice(0, 3)); t('le spawn est exactement le build 2', !e2.length, e2.slice(0, 8)); t('le bloc posé à la main dans la zone a bien été repris', d.blocs.some(q => q.slice(0, 3).join() === X.join() && q[4] === 'air'));
    await s.demarrer(); await W(7000); t('démarrage suivant : rien n\'est reposé, climat muet', !s.depuis(/Construction du grand spawn|Climat du spawn|climat du spawn/), s.depuis(/Construction|limat/));
  }
};
