// Combien de temps avant de voir son île ? Un seul nouveau, puis vingt à la même seconde. ATTENTE=60 : secondes laissées au serveur pour préparer du terrain d'avance entre les deux.
const { W, attendre } = require('../banc/outils'), { Robot } = require('../banc/robot');
module.exports = {
  titre: 'Terrain : délai avant de voir son île neuve, seul puis à vingt', minutes: 6, aPart: true,
  async jouer(e) {
    const s = await e.serveur({ xmx: '4G' }), n = +(process.env.JOUEURS || 20); if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000); await W(5000);
    const groupe = async (nom, k) => { const R = []; for (let q = 0; q < k; q++) { const r = new Robot(s, nom + q); e.robots.push(r); R.push(r); await r.entrer(); } await W(5000);
      const l = await Promise.all(R.map(async r => { const d = Date.now(); r.b.chat('/ile creer cerisier'); if (!await attendre(() => { const i = s.ile(r.nom); return i?.ay && r.surIle(i); }, 120000, 200)) return null; const a = Date.now() - d; if (!await attendre(() => r.bloc(r.pos.floored().offset(0, -1, 0)), 90000, 200)) return null; return [a, Date.now() - d - a]; }));
      e.T(`${k} joueur(s) : chacun voit son île`, l.every(Boolean), l); const c = l.filter(Boolean), m = i => `${Math.min(...c.map(x => x[i])) / 1000} à ${Math.max(...c.map(x => x[i])) / 1000} s`, med = i => [...c.map(x => x[i])].sort((x, y) => x - y)[c.length >> 1] / 1000; e.note(`${k} joueur(s) : médianes ${med(0)} s puis ${med(1)} s ; arrivée en ${m(0)}, puis terrain visible après ${m(1)}`);
      // retour au spawn, puis tous sur leur île déjà générée : dit si l'attente vient de la naissance du terrain ou de l'envoi aux robots
      if (k > 1) { await W(20000); for (const r of R) r.b.chat('/spawn'); await W(15000); const u = await Promise.all(R.map(async r => { const i = s.ile(r.nom), d = Date.now(); r.b.chat('/ile'); if (!await attendre(() => r.surIle(i), 60000, 100)) return null; const a = Date.now(); return await attendre(() => r.bloc(r.pos.floored().offset(0, -1, 0)), 90000, 100) ? [(a - d) / 1000, (Date.now() - a) / 1000] : null; })); e.T('retour sur une île déjà née : tous la voient', u.every(Boolean), u); const v = u.filter(Boolean).map(x => x[1]).sort((x, y) => x - y); e.note(`île déjà née : terrain visible ${v[0]} à ${v.at(-1)} s après l'arrivée`); } };
    await groupe('Seul', 1); await W(+(process.env.ATTENTE || 0) * 1000); await groupe('Foule', n);
  }
};
