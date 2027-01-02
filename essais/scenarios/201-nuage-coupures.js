// Coupures brutales (kill -9) à des instants choisis d'après les fichiers écrits : objets en main + points donnés doivent rester constants.
const path = require('path'), { fs, W, attendre, etat, donneur, regler, pose, nuage, repos, entrer, clic } = require('../aide-7d');
const N = 6, LOT = 64, DON = 16;
// Troisième valeur vraie : perte connue, seulement notée (le don est au journal, à rendre à la main). Coordination a accepté les coupures dans les 8 s qui suivent un don ; l'arrêt coupé au premier joueur enregistré est jugé pareil par les essais. Une copie n'est jamais acceptée.
module.exports = {
  titre: 'Grand Nuage : coupures brutales à des instants précis', besoin: ['Nuagine', 'NuagineNuage'], minutes: 16,
  async jouer(e) {
    const t = e.T.bind(e);
    const mt = f => { try { return fs.statSync(f).mtimeMs; } catch { return 0; } };
    /** Un moment : donne le signal de couper, quand le don vient d'être fait à « t0 ». */
    const vite = async (f, ms = 30000) => { const t0 = Date.now(); while (Date.now() - t0 < ms) { if (f()) return true; await new Promise(r => setImmediate(r)); } return false; };
    const jouer = async (liste, nom0) => {
      const s = await e.serveur({ demarrer: false }); regler(s, e.plugins.NuagineNuage.jar, { 'dons-par-jour': 1000, 'points-par-joueur': 30000 }); await s.demarrer(); await pose(s);
      let tous = await entrer(e, s, Array.from({ length: N }, (_, i) => nom0 + (i + 1))); const dat = r => s.fichier('world', 'playerdata', r.b._client.uuid + '.dat'), tours = [];
      for (const [nom, quand, perteConnue] of liste) {
        for (const r of tous) { if (r.sorti) await r.entrer(); } await repos(s); s.dire('clear @a'); await W(500); await Promise.all(tous.map(r => r.recevoir('wheat', LOT))); if (!await s.demander('save-all flush', /Saved the game/, 20000)) throw Error('save-all sans réponse'); await W(500);
        const p0 = tous.map(r => donneur(s, r.nom).points); await Promise.all(tous.map(r => r.ouvrir('/nuage'))); await W(200);
        const t0 = Date.now(); await Promise.all(tous.map(r => clic(r, 'Blé', 0))); await attendre(() => tous.every(r => r.compte('wheat') === LOT - DON), 3000); const partis = tous.every(r => r.compte('wheat') === LOT - DON);
        const ok = await quand({ s, tous, t0, dats: () => tous.map(r => mt(dat(r))), json: () => mt(nuage(s)) }); await s.tuer(); for (const r of tous) try { r.b.end(); } catch {} await W(500); await s.demarrer(); await W(3000); for (const r of tous) await r.entrer(); await W(1200);
        const q = tous.map((r, i) => ({ ble: r.compte('wheat'), points: donneur(s, r.nom).points - p0[i] })), total = q.map(x => x.ble + x.points), copie = q.filter((x, i) => total[i] > LOT).length, perte = q.filter((x, i) => total[i] < LOT).length;
        t(`${nom} : aucune copie`, partis && ok && !copie, { partis, ok, q }); if (perteConnue) e.note(`${nom} : ${perte} don(s) perdu(s) sur ${N}`); else t(`${nom} : aucune perte`, !perte, q); tours.push(q);
      }
    };
    const D = DON;
    const enLigne = [
      ['deux secondes après le don', async () => { await W(2000); return true; }],
      ['premier joueur enregistré', async x => { const a = x.dats(); return vite(() => x.dats().some((m, i) => m > a[i])); }, true],
      ['tous les joueurs enregistrés', async x => { const a = x.dats(); return vite(() => x.dats().every((m, i) => m > a[i])); }, true],
      ['nuage.json à peine écrit', async x => { const a = x.json(); return vite(() => x.json() > a); }],
      ['deux secondes après l\'écriture', async x => { const a = x.json(); const ok = await vite(() => x.json() > a); await W(2000); return ok; }]
    ];
    const sorties = [
      ['donneurs partis aussitôt, coupure deux secondes après', async x => { await Promise.all(x.tous.map(r => r.sortir())); await W(2000); return true; }, true],
      ['donneurs partis, coupure quinze secondes après', async x => { await Promise.all(x.tous.map(r => r.sortir())); await W(15000); return true; }],
      ['pendant l\'arrêt normal, nuage.json à peine écrit', async x => { const a = x.json(); x.s.dire('stop'); return vite(() => x.json() > a); }],
      ['pendant l\'arrêt normal, premier joueur enregistré', async x => { const a = x.dats(); x.s.dire('stop'); return vite(() => x.dats().some((m, i) => m > a[i])); }, true],
      ['le jeu enregistre les joueurs avant les dons', async x => { await x.s.demander('save-all', /Saved the game/, 9000); await W(300); return true; }, true]
    ];
    // DEPARTS=1,2,4 : seulement « donneurs partis aussitôt », coupés après ces délais en secondes
    if (process.env.DEPARTS) return jouer(process.env.DEPARTS.split(',').map(n => [`donneurs partis aussitôt, coupure ${n} s après`, async x => { await Promise.all(x.tous.map(r => r.sortir())); await W(n * 1000); return true; }, true]), 'Delai');
    await Promise.all([jouer(enLigne, 'Coupe'), jouer(sorties, 'Parti')]);
  }
};
