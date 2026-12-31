// Huit tricheurs posent puis recassent leurs propres bûches pendant un concours : aucun point, aucun pétale. Un témoin honnête marque.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { Vec3 } = require('../banc/robot');
module.exports = {
  titre: 'Vie, concours : poser puis recasser ne rapporte rien, à huit', besoin: ['Nuagine', 'NuagineEvenements'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), C = s.fichier('plugins', 'NuagineEvenements', 'config.yml'), I = 'execute in minecraft:nuagine_iles run '; if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    fs.writeFileSync(C, fs.readFileSync(C, 'utf8').replace(/bois: 40/, 'bois: 4')); s.dire('nuagine recharger'); const R = [], n = 9, noms = Array.from({ length: n }, (_, k) => k ? 'Triche' + k : 'Honnete'); require('../aides-7b/adresses')(Object.fromEntries(noms.map((x, k) => [x, '127.0.0.' + (k + 1)]))); for (const x of noms) R.push(await e.robot(s, x)); await Promise.all(R.map(r => e.ile(s, r)));
    for (const r of R) { r.p = r.pos.floored(); s.dire(`give ${r.nom} golden_axe[unbreakable={}]`); s.dire(`give ${r.nom} oak_log 12`); s.dire(`effect give ${r.nom} haste 600 9 true`); } for (const r of R) s.dire(`${I}setblock ${r.p.x} ${r.p.y} ${r.p.z + 2} air`);      // une fleur de l'île peut pousser là
    await W(1200); s.dire('evenement lancer bois 5'); await W(800); const refus = {};
    const casser = async (r, q) => { await Promise.race([r.b.dig(r.bloc(q), true).catch(() => {}), W(3000)]); return attendre(() => r.bloc(q)?.name === 'air', 1500); };
    const faits = await Promise.all(R.map(async (r, k) => { let c = 0; const q = r.p.offset(0, 0, 2); for (let i = 0; i < 8; i++) {
      if (!k) { s.dire(`${I}setblock ${q.x} ${q.y} ${q.z} oak_log`); await attendre(() => r.bloc(q)?.name === 'oak_log', 2000); }
      else { await r.tenir('oak_log'); let err = ''; const b = r.barre.length; await r.b.placeBlock(r.bloc(q.offset(0, -1, 0)), new Vec3(0, 1, 0)).catch(x => { err = x.message; }); if (!await attendre(() => r.bloc(q)?.name === 'oak_log', 1200)) { (refus[r.nom] ??= []).push([err, String(r.pos), String(q), r.bloc(q)?.name, r.bloc(q.offset(0, -1, 0))?.name, r.b.heldItem?.name, r.compte('oak_log'), r.barre.slice(b), (await s.demander(`${I}execute if block ${q.x} ${q.y} ${q.z} air`, /Test (passed|failed)/))?.slice(-12)]); continue; } }
      await r.tenir('golden_axe'); if (await casser(r, q)) c++; await W(150); } return c; }));
    await W(700); e.note(`bûches cassées : ${faits.join(', ')}`); if (Object.keys(refus).length) e.note(`poses refusées : ${JSON.stringify(Object.fromEntries(Object.entries(refus).map(([k, v]) => [k, [v.length, v[0]]])))}`); t('chaque tricheur a posé et recassé au moins 4 bûches', faits.slice(1).every(x => x >= 4), faits);
    const av = R.map(r => s.soldeBase(r.nom)), k = R[0].repere(); s.dire('evenement arreter'); await W(2000); const g = R.map((r, i) => s.soldeBase(r.nom) - av[i]); t('seul le joueur honnête est payé et classé', g[0] === 75 && g.slice(1).every(x => !x) && !R[0].dit.slice(k).some(m => /Triche/.test(m)), [g, R[0].dit.slice(k)]);
  }
};
