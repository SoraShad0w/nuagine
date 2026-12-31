// Vingt robots avec les menus et les actions de la deuxième sortie. À lancer seul : essais/lancer.sh vingt (DUREE=60 pour régler).
const { creer, calme, NEUFS, W, attendre, argent, donnees, vendre } = require('../aide-7c');
const mediane = l => [...l].sort((a, b) => a - b)[l.length >> 1], centieme = (l, p) => [...l].sort((a, b) => a - b)[Math.min(l.length - 1, Math.floor(l.length * p))];
module.exports = {
  titre: 'Vingt joueurs avec niveaux, améliorations, métiers et quêtes', besoin: NEUFS, minutes: 14, aPart: true,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ xmx: '4G' }), N = +(process.env.JOUEURS || 20), duree = +(process.env.DUREE || 60), rs = []; await calme(s);
    for (let k = 0; k < N; k++) rs.push(await e.robot(s, 'Foule' + k)); for (let k = 0; k < N; k += 4) await Promise.all(rs.slice(k, k + 4).map(r => creer(s, r)));
    const n0 = s.lignes.length, menus = [], rates = []; let actif = true, gestes = 0; const ouvrir = async (r, c) => { while (r.jetons < 1) { const d = Date.now(); r.jetons = Math.min(8, r.jetons + (d - r.jetonsA) / 1050); r.jetonsA = d; await W(50); } const d = Date.now(), w = await r.ouvrir(c); if (w) menus.push(Date.now() - d - 120); else rates.push(r.nom + ' ' + c); return w; };
    const FAIRE = [
      async r => { await ouvrir(r, '/metiers'); await r.cliquer('Mineur'); await r.fermer(); }, async r => { await ouvrir(r, '/quetes'); await r.fermer(); }, async r => { await ouvrir(r, '/classement'); await r.fermer(); }, async r => { await ouvrir(r, '/ile ameliorer'); await r.fermer(); },
      async r => { await ouvrir(r, '/ile niveau'); await r.appuyer('Calculer le niveau'); await r.fermer(); },
      async r => { s.dire(`give ${r.nom} wheat 32`); await attendre(() => r.compte('wheat'), 2000); await ouvrir(r, '/vendre'); await r.appuyer('Tout vendre'); await r.fermer(); },
      async r => { const p = r.pos.floored(), k = r.b.findBlocks({ matching: b => ['stone', 'cherry_log', 'dirt'].includes(b.name), maxDistance: 4, count: 9 }).find(q => q.x !== p.x || q.z !== p.z); if (k) await r.casser(k, 4000); },
      async r => { s.dire(`metiers xp ${r.nom} mineur ${50 + Math.floor(Math.random() * 400)}`); }
    ];
    const courses = rs.map(async r => { while (actif && !r.sorti) { try { await FAIRE[Math.floor(Math.random() * FAIRE.length)](r); gestes++; } catch {} await W(500 + Math.random() * 1200); } }), ticks = [];
    for (const fin = Date.now() + duree * 1000; Date.now() < fin;) { await W(10000); const l = await s.demander('mspt', /◴/, 3000), m = l?.match(/, ([\d.]+)\/([\d.]+)\/([\d.]+),/); if (m) ticks.push(m.slice(1).map(Number)); } actif = false; await Promise.all(courses);
    e.note(`${gestes} gestes ; tick ${mediane(ticks.map(x => x[0]))} ms en moyenne, ${Math.max(...ticks.map(x => x[2]))} ms au pire (50 = limite) ; menu ${mediane(menus)} ms, 95 % sous ${centieme(menus, .95)} ms`);
    t('personne n\'est expulsé', rs.every(r => !r.sorti), rs.filter(r => r.sorti).map(r => r.nom + ' ' + r.motif)); t('tous les menus s\'ouvrent', menus.length && !rates.length, rates.slice(0, 5)); t('le serveur tient ses 20 ticks par seconde', ticks.length && ticks.every(x => x[0] < 50) && !s.lignes.slice(n0).some(l => /Can't keep up/.test(l)), ticks);
    // tout le monde coupé d'un coup, puis de retour : rien ne manque
    await W(1000); await s.demander('save-all flush', /Saved the game/, 20000); for (const r of rs) await r.sortir(); await W(800); const photo = () => JSON.stringify([s.iles(), s.sql('SELECT nom,solde FROM comptes ORDER BY nom'), ...['Nuagine:ventes', 'NuagineNiveaux', 'NuagineMetiers', 'NuagineQuetes'].map(x => donnees(s, x))]), avant = photo(); await s.tuer(); await s.demarrer(); t('coupure brutale à vingt : îles, soldes, points et quêtes identiques', photo() === avant);
  }
};
