// Charge : 5, 10 puis 20 robots qui jouent vraiment, chacun sur son île, la moitié avec le pack. À lancer seul : essais/lancer.sh charge (PALIERS=5,10 et DUREE=30 pour régler).
const { execFileSync } = require('child_process'), { W, attendre } = require('../banc/outils'), { Robot } = require('../banc/robot');
const mediane = l => { const t = [...l].sort((a, b) => a - b); return t.length ? t[t.length >> 1] : NaN; }, pire = l => l.length ? Math.max(...l) : NaN;
module.exports = {
  titre: 'Charge : des joueurs de plus en plus nombreux', besoin: ['Nuagine'], minutes: 14, aPart: true,
  async jouer(e) {
    const paliers = (process.env.PALIERS || '5,10,20').split(',').map(Number), duree = +(process.env.DUREE || 40), s = await e.serveur({ xmx: '4G' }), joueurs = [];   // 4 Go : serveur/demarrer.sh
    if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000); let attentes = [], gestes = {}, ratees = [], actif = false;
    const compte = q => { gestes[q] = (gestes[q] || 0) + 1; };
    // délai ressenti entre la demande et le menu à l'écran
    const menu = async (r, f, q) => { const t = Date.now(); const vu = new Promise(ok => r.b.once('windowOpen', () => ok(Date.now() - t))); await f(); const d = await Promise.race([vu, W(5000).then(() => null)]); if (d == null) ratees.push(`${r.nom} : ${q}`); else attentes.push(d); await W(150); compte('menus'); };
    const FAIRE = [
      async r => { await menu(r, () => r.b.chat('/menu'), '/menu'); const c = r.case('Boutique'); if (c >= 0) await menu(r, () => { r.clicBrut(c); }, 'Boutique'); await r.fermer(); },
      async r => { await menu(r, () => r.b.chat('/marche'), '/marche'); await r.fermer(); },
      async r => { r.b.look(Math.random() * 6.28, 0, true); r.b.setControlState('forward', true); r.b.setControlState('jump', Math.random() < .5); await W(1200); r.b.clearControlStates(); compte('marches'); },
      async r => { const p = r.pos.floored(), k = r.b.findBlocks({ matching: b => ['grass_block', 'dirt', 'cherry_log', 'cherry_leaves', 'stone'].includes(b.name), maxDistance: 4, count: 12 }).find(q => q.x !== p.x || q.z !== p.z); if (k && await r.casser(k, 4000)) compte('blocs cassés'); },
      async r => { r.b.chat(Math.random() < .5 ? '/spawn' : '/ile'); await W(3600); compte('téléportations'); }
    ];
    const jouer = async r => { while (actif && !r.sorti) { try { await FAIRE[Math.floor(Math.random() * FAIRE.length)](r); } catch {} await W(600 + Math.random() * 1500); } };
    for (const n of paliers) {
      const neufs = []; while (joueurs.length < n) { const r = new Robot(s, 'Charge' + joueurs.length, { pack: joueurs.length % 2 ? 'accepte' : 'refuse' }); e.robots.push(r); joueurs.push(r); neufs.push(r); await r.entrer(); }
      // tous les nouveaux demandent leur île au même moment, comme un soir d'ouverture
      const delais = await Promise.all(neufs.map(async r => { const t = Date.now(); r.b.chat('/ile creer cerisier'); return await attendre(() => { const i = s.ile(r.nom); return i?.ay && r.surIle(i); }, 120000, 200) ? Date.now() - t : null; }));
      e.T(`${n} joueurs : les ${neufs.length} nouvelles îles sont livrées`, delais.every(d => d != null), delais); e.note(`${n} joueurs : île prête en ${(mediane(delais) / 1000).toFixed(1)} s (médiane), ${(pire(delais) / 1000).toFixed(1)} s au pire, ${neufs.length} demandes en même temps`);
      await W(4000); attentes = []; gestes = {}; ratees = []; actif = true; const lignes = s.lignes.length, courses = joueurs.map(jouer), ticks = []; await W(10000);
      for (const fin = Date.now() + (duree - 10) * 1000; Date.now() < fin;) { const l = await s.demander('mspt', /◴/, 3000), m = l?.match(/, ([\d.]+)\/([\d.]+)\/([\d.]+),/); if (m) ticks.push(m.slice(1).map(Number)); await W(10000); }
      actif = false; await Promise.all(courses); const partis = joueurs.filter(r => r.sorti).map(r => `${r.nom} ${r.motif || r.erreur || ''}`), sauts = s.lignes.slice(lignes).filter(l => /Can't keep up/.test(l));
      let tas = '?'; try { const pid = String(s.proc.pid); execFileSync('jcmd', [pid, 'GC.run'], { stdio: 'pipe' }); await W(1500); tas = Math.round(+execFileSync('jcmd', [pid, 'GC.heap_info'], { encoding: 'utf8', stdio: 'pipe' }).match(/used (\d+)K/)[1] / 1024); } catch {}
      e.note(`${n} joueurs : tick ${mediane(ticks.map(t => t[0]))} ms en moyenne, ${pire(ticks.map(t => t[2]))} ms au pire (50 = limite) ; menu en ${mediane(attentes)} ms, ${pire(attentes)} ms au pire ; mémoire ${tas} Mo ; ${Object.entries(gestes).map(([k, v]) => `${v} ${k}`).join(', ')}`);
      e.T(`${n} joueurs : personne n'est expulsé`, !partis.length, partis); e.T(`${n} joueurs : tous les menus s'ouvrent`, attentes.length && !ratees.length, ratees.slice(0, 5));
      e.T(`${n} joueurs : le serveur tient ses 20 ticks par seconde`, ticks.length && ticks.every(t => t[0] < 50) && !sauts.length, [ticks, sauts.slice(0, 2)]);
    }
  }
};
