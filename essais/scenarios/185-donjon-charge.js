// Copie de aventure/outils/tests/96-donjon.js (branche aventure), avec deux cœurs annoncés à Java comme sur le vrai serveur.
// Charge du donjon : 20 robots, 0, 2 puis 3 groupes de quatre dans les deux salles les plus lourdes (brumes et Veilleur), les autres jouent sur leur île. À copier dans essais/scenarios/ (branche qualite).
// Même serveur pour toutes les mesures ; la dernière refait « 0 groupe », pour voir si la mémoire ou la lenteur restent. DUREE=100 secondes par mesure.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { Robot } = require('../banc/robot'), { execFileSync } = require('child_process');
let CL; const M = 'execute in minecraft:nuagine_aventure run ';
const med = l => [...l].sort((a, b) => a - b)[l.length >> 1];
module.exports = {
  titre: 'Charge du donjon', besoin: ['Nuagine', 'NuagineAventure'], minutes: 25, aPart: true,
  async jouer(e) {
    CL = JSON.parse(execFileSync('unzip', ['-p', e.plugins.NuagineAventure.jar, 'chapitres/racines/reperes.json'], { encoding: 'utf8' })).salles.veilleur.cloches;
    const duree = +(process.env.DUREE || 100), N = +(process.env.ROBOTS || 20), s = await e.serveur({ xmx: process.env.XMX || '3G', java: ['-XX:ActiveProcessorCount=2'], demarrer: false }), l = [];
    fs.mkdirSync(s.fichier('plugins', 'NuagineAventure')); fs.writeFileSync(s.fichier('plugins', 'NuagineAventure', 'config.yml'), 'copies: 3\n'); await s.demarrer();
    e.T('trois copies bâties', await attendre(() => s.depuis(/Donjon prêt : racines, copie 3/), 90000));
    for (let i = 0; i < N; i++) { const r = new Robot(s, 'Charge' + i); e.robots.push(r); l.push(r); await r.entrer(); r.dire('/ile creer cerisier'); }
    e.T(N + ' îles livrées', await attendre(() => l.every(r => { const i = s.ile(r.nom); return i?.ay && r.surIle(i); }), 180000, 500)); let actif = false, fautes = 0;
    // ---------- sur son île ----------
    const ILE = [async r => { await r.ouvrir('/menu'); await r.fermer(); }, async r => { r.b.look(Math.random() * 6.28, 0, true); r.b.setControlState('forward', true); r.b.setControlState('jump', Math.random() < .5); await W(1200); r.b.clearControlStates(); },
      async r => { const p = r.pos.floored(), k = r.b.findBlocks({ matching: b => ['grass_block', 'dirt', 'cherry_log', 'cherry_leaves', 'stone'].includes(b.name), maxDistance: 4, count: 12 }).find(q => q.x !== p.x || q.z !== p.z); if (k) await r.casser(k, 4000); }, async r => { await r.dire(Math.random() < .5 ? '/spawn' : '/ile'); await W(3600); }];
    const surIle = async r => { while (actif && !r.sorti) { try { await ILE[Math.floor(Math.random() * ILE.length)](r); } catch {} await W(600 + Math.random() * 1500); } };
    // ---------- au donjon ----------
    const etat = async r => { const m = await s.demander('aventure essai etat ' + r.nom, new RegExp('joueur=' + r.nom + ' copie'), 3000); return m && Object.fromEntries(m.slice(m.indexOf('copie=')).trim().split(' ').map(x => x.split('='))); };
    const zones = r => Object.values(r.b.entities).filter(x => x.name === 'interaction'), tours = [0, 0, 0]; let verrou = Promise.resolve(); const seul = f => { const p = verrou.then(f); verrou = p.catch(() => {}); return p; };
    const donjon = async (g, no) => {
      const a = g[0]; for (const r of g.slice(1)) { await a.dire('/aventure inviter ' + r.nom); await r.lu("t'invite"); await r.dire('/aventure accepter'); await W(400); }
      while (actif) {
        const n = a.repere(); await a.dire('/aventure partir'); if (!await a.lu(/En route|dernière lanterne/, 6000, n)) { fautes++; await W(2000); continue; } await W(3500); s.dire(`aventure essai salle ${a.nom} 3`); await W(1500);
        const dx = 512 * +(await seul(() => etat(a))).copie; for (const r of g) s.dire(M + `tp ${r.nom} ${dx + .5} 99 -108`); let salle = 'brumes', suite = null; const t = Date.now();
        for (let f = 0; actif && Date.now() - t < 240000; f++) {
          if (f % 3 === 0) { suite = await seul(() => etat(a)); if (!suite?.salle) break; if (suite.salle !== salle) { salle = suite.salle; if (salle === 'souvenirs') { s.dire(`aventure essai salle ${a.nom} 5`); await W(1200); for (const r of g) s.dire(M + `tp ${r.nom} ${dx + 1.5 + g.indexOf(r)} 99 -168`); salle = 'veilleur'; } if (salle === 'fin') { tours[no]++; await W(18000); break; } } }
          await Promise.all(g.map(async (r, i) => { try {
            if (salle === 'brumes') { const z = zones(r).filter(q => q.position.z < -99 && q.position.z > -129).sort((p, q) => p.position.distanceTo(r.pos) - q.position.distanceTo(r.pos))[0]; if (!z) return; if (z.position.distanceTo(r.pos) > 2.6) { s.dire(M + `tp ${r.nom} ${(z.position.x + 1.4).toFixed(2)} 99 ${z.position.z.toFixed(2)}`); await W(150); } r.b.attack(z); }
            else if (suite?.mousse) { const mo = JSON.parse(suite.mousse), al = JSON.parse(suite.allumees); let k = mo.findIndex(x => x > 0); if (k < 0) k = al.indexOf(1); if (k < 0 || i !== f % g.length) return; const [x, , z] = CL[k]; s.dire(M + `tp ${r.nom} ${dx + x + .5 - Math.sign(x) * 1.8} 99 ${z + .5 + (x ? 0 : 1.8)}`); await W(150); const q = zones(r).filter(q => Math.hypot(q.position.x - dx - x - .5, q.position.z - z - .5) < 1.5)[0]; if (q) r.b.attack(q); }
          } catch { fautes++; } })); await W(380);
        }
        for (const r of g) await r.dire('/aventure quitter'); await W(2500);
      }
    };
    // ---------- mesures ----------
    const pid = () => String(s.proc.pid), rss = () => Math.round(+fs.readFileSync(`/proc/${pid()}/status`, 'utf8').match(/VmHWM:\s+(\d+)/)[1] / 1024), cpu = () => { const v = fs.readFileSync(`/proc/${pid()}/stat`, 'utf8').split(') ')[1].split(' '); return (+v[11] + +v[12]) / 100; };
    let ref; for (const groupes of (process.env.GROUPES || '0,2,3,0').split(',').map(Number)) {
      actif = true; const n0 = s.lignes.length, courses = l.map((r, i) => i < groupes * 4 ? null : surIle(r)).filter(Boolean); for (let i = 0; i < groupes; i++) courses.push(donjon(l.slice(i * 4, i * 4 + 4), i).catch(x => { fautes++; e.note('groupe arrêté : ' + x.message); }));
      await W(groupes ? 20000 : 12000); const ticks = [], c0 = cpu(), t0 = Date.now(); s.lignes.length;
      while (Date.now() - t0 < duree * 1000) { await W(10000); const n = s.lignes.length; s.dire('spark tps'); const v = await attendre(() => s.lignes.slice(n).map(x => x.match(/([\d.]+)\/([\d.]+)\/([\d.]+)\/([\d.]+)[;,]/)).find(Boolean), 4000); if (v) ticks.push(v.slice(1, 5).map(Number)); }
      const coeurs = (cpu() - c0) / ((Date.now() - t0) / 1000), la = groupes ? +((await s.demander('execute in minecraft:nuagine_aventure if entity @a[x=-2000,dx=6000,y=-60,dy=400,z=-600,dz=900]', /Test (passed|failed)/))?.match(/Count: (\d+)/i)?.[1] || 0) : 0; actif = false; await Promise.all(courses); await W(2000);
      let tas = NaN; try { execFileSync('jcmd', [pid(), 'GC.run'], { stdio: 'pipe' }); await W(1500); tas = Math.round(+execFileSync('jcmd', [pid(), 'GC.heap_info'], { encoding: 'utf8' }).match(/used (\d+)K/)[1] / 1024); } catch {}
      const p95 = ticks.map(t => t[2]), retard = s.lignes.slice(n0).filter(x => /Can't keep up/.test(x)).length;
      e.note(`${groupes} groupe(s), ${la} joueurs au donjon : tick médian ${med(ticks.map(t => t[1]))} ms, 95 % sous ${med(p95)} ms (pire tranche de 10 s : ${Math.max(...p95)}), maximum ${Math.max(...ticks.map(t => t[3]))} ms ; ${coeurs.toFixed(2)} cœur(s) ; mémoire utile ${tas} Mo, pic du programme ${rss()} Mo ; ${ticks.length} relevés`);
      e.T(`${groupes} groupe(s) : 95 % des ticks sous 40 ms, à chaque relevé`, ticks.length > 3 && p95.every(x => x < 40), p95); e.T(`${groupes} groupe(s) : aucun retard du serveur`, !retard, retard);
      if (!ref) ref = tas; for (const r of l) if (r.sorti) e.T(r.nom + ' toujours là', false, r.motif || r.erreur);
    }
    e.note(`donjons finis par groupe : ${tours.join(', ')} ; gestes ratés des robots : ${fautes}`); e.T('les robots ont vraiment joué', tours[0] > 0 && tours[1] > 0, tours);
  }
};
