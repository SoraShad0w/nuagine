// Points de métier : les mêmes sur un serveur neuf et sur le serveur en ligne mis à jour, avec une île d'avant.
const fs = require('fs'), { publies } = require('../banc/plugins'), { depot } = require('../banc/depot'), { creer, calme, NEUFS, ILES, W, attendre, donnees, actives } = require('../aide-7c');
// [métier, points attendus, bloc ou créature, outil]
const GESTES = [['MINEUR', 1, 'stone', 'diamond_pickaxe'], ['MINEUR', 3, 'coal_ore', 'diamond_pickaxe'], ['MINEUR', 5, 'deepslate_iron_ore', 'diamond_pickaxe'], ['MINEUR', 8, 'gold_ore', 'diamond_pickaxe'], ['MINEUR', 20, 'diamond_ore', 'diamond_pickaxe'],
  ['BUCHERON', 4, 'oak_log', 'diamond_axe'], ['BUCHERON', 4, 'cherry_log', 'diamond_axe'], ['FERMIER', 3, 'wheat[age=7]', 'diamond_hoe'], ['FERMIER', 0, 'wheat[age=2]', 'diamond_hoe'], ['FERMIER', 3, 'carrots[age=7]', 'diamond_hoe']];
const BETES = [['ELEVEUR', 12, 'cow', 'diamond_sword'], ['ELEVEUR', 12, 'chicken', 'diamond_sword'], ['CHASSEUR', 15, 'zombie', 'diamond_sword'], ['CHASSEUR', 12, 'spider', 'diamond_sword']];
const jouer = async (s, r) => {
  const id = r.b._client.uuid, u = () => donnees(s, 'NuagineMetiers')[id] || {}, faits = {}, p = r.pos.floored(), q = { x: p.x + 2, y: p.y, z: p.z }, F = c => s.dire(ILES + c); s.dire('gamerule mob_griefing false'); s.dire(`effect give ${r.nom} strength infinite 9 true`); s.dire(`effect give ${r.nom} resistance infinite 4 true`); s.dire('difficulty easy');
  F(`fill ${p.x - 3} ${p.y - 1} ${p.z - 3} ${p.x + 4} ${p.y - 1} ${p.z + 3} stone`); F(`fill ${p.x - 3} ${p.y} ${p.z - 3} ${p.x + 4} ${p.y + 3} ${p.z + 3} air`); await W(500);
  const gain = async (f, att) => { const n = r.barre.length; await f(); if (att) await attendre(() => r.barre.slice(n).some(m => /\+\d+\s*$/.test(m)), 3000); await W(450); return r.barre.slice(n).map(m => m.match(/(Mineur|Bûcheron|Fermier|Éleveur|Chasseur|Pêcheur) \d+.*?(?:\+(\d+))?\s*$/)).filter(Boolean).reduce((x, m) => x + +(m[2] || 0), 0); };
  for (const o of ['diamond_pickaxe', 'diamond_axe', 'diamond_hoe', 'diamond_sword']) await r.recevoir(o);
  for (const [m, n, bloc, outil] of GESTES) { await r.tenir(outil); F(`setblock ${q.x} ${q.y - 1} ${q.z} farmland[moisture=7]`); F(`setblock ${q.x} ${q.y} ${q.z} ${bloc}`); await attendre(() => r.bloc(q)?.name === bloc.split('[')[0], 3000); faits[bloc] = [m, n, await gain(() => r.casser(q), n)]; }
  F(`setblock ${q.x} ${q.y - 1} ${q.z} stone`); await r.tenir('diamond_sword'); for (const [m, n, bete] of BETES) { F(`summon ${bete} ${q.x + .5} ${q.y} ${q.z + .5} {NoAI:1b,PersistenceRequired:1b,CustomName:"x"}`); const x = await attendre(() => r.voit(bete, [q.x + .5, q.y, q.z + .5], 1.5)[0], 3000); faits[bete] = [m, n, !x ? 'absente' : await gain(async () => { await r.b.lookAt(x.position.offset(0, .5, 0), true); for (let c = 0; c < 5 && r.b.entities[x.id]; c++) { r.b.attack(x); await W(700); } }, n)]; await W(500); }
  // un bloc posé par le joueur ne rapporte rien
  await r.recevoir('cobblestone'); await r.tenir('cobblestone'); await r.b.placeBlock(r.b.blockAt(r.pos.floored().offset(2, -1, 0)), { x: 0, y: 1, z: 0 }).catch(() => {}); await W(400); await r.tenir('diamond_pickaxe'); faits['pierre posée'] = ['MINEUR', 0, r.bloc(q)?.name === 'cobblestone' ? await gain(() => r.casser(q)) : 'pas posée'];
  await r.sortir(); await W(500); const total = u(), att = {}; for (const [m, n] of Object.values(faits)) att[m] = (att[m] || 0) + n; return { faux: Object.entries(faits).filter(([, [, n, x]]) => n !== x).map(([k, [, n, x]]) => `${k} : ${x} au lieu de ${n}`), ecrit: Object.entries(att).filter(([m, n]) => (total[m] || 0) !== n).map(([m, n]) => `${m} : ${total[m]} au lieu de ${n}`) };
};
module.exports = {
  titre: 'Points de métier sur un serveur neuf et sur le serveur en ligne mis à jour', besoin: NEUFS, minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e); const neuf = async () => { const s = await e.serveur(); await calme(s); const r = await e.robot(s, 'Neuf'); await creer(s, r); const x = await jouer(s, r); t('serveur neuf : chaque geste rapporte ses points', !x.faux.length, x.faux); t('serveur neuf : points écrits', !x.ecrit.length, x.ecrit); await s.arreter();
      // réglages d'une version de Métiers d'avant la partie « points: » : les valeurs livrées doivent servir
      const f = s.fichier('plugins', 'NuagineMetiers', 'config.yml'), y = fs.readFileSync(f, 'utf8'); fs.writeFileSync(f, y.replace(/^(points|frein):.*$/gm, '')); await s.demarrer(); const v = await e.robot(s, 'Vieux'); await creer(s, v); const z = await jouer(s, v); t('ancien fichier de réglages sans « points: » : mêmes points', !z.faux.length, z.faux); await s.arreter(); };
    await neuf();
    const P = publies(), d = await depot(P), s = await e.serveur({ plugins: P, demarrer: false, java: ['-Dnuagine.maj.test=' + d.adresse] }); s.tolere.push(/Mise à jour impossible/); fs.renameSync(s.fichier('plugins', 'Nuagine.jar'), s.fichier('plugins', 'Nuagine-0.3.0.jar'));
    await s.demarrer(); await calme(s); const r = await e.robot(s, 'Ancien'); await creer(s, r); await r.sortir(); d.publier(e.plugins); await s.redemarrer(); await attendre(() => s.depuis(/Redémarre le serveur pour appliquer/), 20000); await s.redemarrer(); d.h.close(); t('les nouvelles versions tournent', !actives(s, e.plugins).length, actives(s, e.plugins)); await r.entrer(); await W(2500);
    const x = await jouer(s, r); t('serveur mis à jour : chaque geste rapporte ses points', !x.faux.length, x.faux); t('serveur mis à jour : points écrits', !x.ecrit.length, x.ecrit);
  }
};
