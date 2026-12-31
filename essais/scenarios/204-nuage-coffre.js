// Le blé donné sort d'un coffre : après une coupure, coffre + sac + points doivent faire le compte de départ, jamais plus.
const { fs, W, attendre, donneur, nuage, pose, clic } = require('../aide-7d'), G = 'execute in minecraft:nuagine_iles run ';
module.exports = {
  titre: 'Grand Nuage : blé sorti d\'un coffre, puis coupure', besoin: ['Nuagine', 'NuagineNuage'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await pose(s); const r = await e.robot(s, 'Coffre'); const i = await e.ile(s, r), c = { x: Math.floor(i.ax) + 2, y: Math.floor(i.ay), z: Math.floor(i.az) }; s.dire(`${G}setblock ${c.x} ${c.y} ${c.z} barrel`); await W(600);
    const mt = () => { try { return fs.statSync(nuage(s)).mtimeMs; } catch { return 0; } }, dedans = async () => +((await s.demander(`${G}data get block ${c.x} ${c.y} ${c.z} Items`, /has the following block data|Found no elements/, 5000))?.match(/count: (\d+)/)?.[1] || 0);
    for (const [nom, quand] of [['deux secondes après le don', () => W(2000)], ['dès que les dons sont écrits', a => attendre(() => mt() > a, 30000, 2)], ['trois secondes après l\'écriture', async a => { await attendre(() => mt() > a, 30000, 5); await W(3000); }], ['joueur parti aussitôt, trois secondes après', async () => { await r.sortir(); await W(3000); }]]) {
      s.dire('clear Coffre'); s.dire(`${G}data merge block ${c.x} ${c.y} ${c.z} {Items:[{Slot:0b,id:"minecraft:wheat",count:20}]}`); await s.demander('save-all flush', /Saved the game/, 20000); const p0 = donneur(s, 'Coffre').points; await W(9000);
      const w = await r.coffre(c); if (!w) throw Error('baril fermé'); await r.clicBrut(0, 0, 1); await W(400); await r.fermer(); await W(200); const pris = r.compte('wheat'); await r.ouvrir('/nuage'); const a = mt(); await clic(r, 'Blé', 1); await attendre(() => r.compte('wheat') === 0, 3000); await quand(a); await s.tuer(); await W(500); await s.demarrer(); await W(3000); await r.entrer(); await r.dire('/ile'); await W(5000);
      const q = { coffre: await dedans(), sac: r.compte('wheat'), points: donneur(s, 'Coffre').points - p0 }, n = q.coffre + q.sac + q.points; t(`${nom} : aucune copie`, pris === 20 && n <= 20, [pris, q]); if (n < 20) e.note(`${nom} : ${20 - n} blé(s) perdu(s)`); else e.note(`${nom} : compte exact ${JSON.stringify(q)}`);
    }
  }
};
