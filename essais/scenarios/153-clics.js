// Fermer un menu et taper une commande dans la même milliseconde perd le menu suivant : Paper traite la commande avant la fermeture.
// Un joueur ne va pas si vite ; le robot attend donc 150 ms après chaque fermeture.
// Clics sans réponse vus dans limite.js : beaucoup de clics, chacun suivi du paquet envoyé jusqu'au message reçu.
const { calme, creer, NEUFS, W, attendre, vider, vendre } = require('../aide-7c');
module.exports = {
  titre: 'Clics dans le menu de vente : aucun ne reste sans réponse', besoin: NEUFS, minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), _ = await calme(s), N = +(process.env.CLICS || 100), rs = [await e.robot(s, 'Clic0'), await e.robot(s, 'Clic1'), await e.robot(s, 'Clic2')]; const rates = []; let clics = 0; const delais = [];
    await Promise.all(rs.map(async (r, q) => {
      await creer(s, r); const trace = [], z0 = Date.now(), noter = (sens, n, p) => { if (/window|command|system_chat|set_slot/.test(n) && n !== 'declare_commands') { trace.push(`${Date.now() - z0} ${sens} ${n} ${p.windowId ?? p.command ?? ''}`); if (trace.length > 40) trace.shift(); } };
      r.b._client.on('packet', (p, m) => noter('<', m.name, p)); const brut = r.b._client.write; r.b._client.write = function (n, p) { noter('>', n, p); return brut.apply(this, arguments); };
      await vendre(r, 1000); r.srv.dire(`give ${r.nom} cobblestone 1`); await attendre(() => r.compte('cobblestone') === 1);
      for (let k = 0; k < N; k++) {
        // comme limite.js : clic dès l'ouverture, sans attendre ; un tour sur trois après une vente (le menu se rouvre tout seul) refermée 200 ms plus tard
        if (k % 3 === 2) { r.srv.dire(`clear ${r.nom}`); r.srv.dire(`give ${r.nom} diamond 1`); await attendre(() => r.compte('diamond') === 1 && !r.compte('cobblestone')); await r.ouvrir('/vendre'); r.b.clickWindow(40, 0, 0).catch(() => {}); await attendre(() => !r.compte('diamond')); await W(k % 2 ? 200 : 0); await r.fermer(); }
        // attendre que le serveur ait fini : sinon l'ancien bloc suffit au robot, et le clic tombe entre « clear » et « give »
        if (k % 3) { r.srv.dire(`clear ${r.nom}`); await r.srv.demander(`give ${r.nom} cobblestone 1`, new RegExp(`Gave 1 .*Cobblestone.*${r.nom}`)); await W(120); await attendre(() => r.compte('cobblestone') === 1); }
        let envoye = 0, erreur = null; const ecrire = r.b._client.write; r.b._client.write = function (n, p) { if (n === 'window_click') envoye = { fenetre: p.windowId, etat: p.stateId, case: p.slot }; return ecrire.apply(this, arguments); };
        const w = await new Promise(ok => { const z = setTimeout(() => ok(null), 4000); r.b.once('windowOpen', x => { clearTimeout(z); ok(x); }); r.dire('/vendre'); });
        const n = r.repere(), d = Date.now(); if (!w) { rates.push([r.nom, k, 'menu non ouvert']); continue; }
        r.b.clickWindow(40, 0, 0).catch(x => { erreur = x.message; }); const m = await r.lu('vends-en plus', 2500, n); clics++; if (m) delais.push(Date.now() - d); else rates.push([r.nom, k, { envoye, erreur, fenetre: r.b.currentWindow?.id, ouverte: w.id, trace: trace.slice(-26), dit: r.dit?.slice?.(n), bouton: JSON.stringify(w.slots[40]?.components || '').slice(0, 300) }]);
        r.b._client.write = ecrire; await r.fermer();
      }
    }));
    e.note(`${clics} clics, réponse la plus lente ${Math.max(...delais)} ms`); t('chaque clic reçoit une réponse', !rates.length, rates.slice(0, 6));
  }
};
