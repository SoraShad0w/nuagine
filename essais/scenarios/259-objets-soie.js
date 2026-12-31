// La soie par la pêche : une toutes les cinq prises, seulement si le Grand Nuage n'est pas installé.
const { W, attendre } = require('../banc/outils'), { chezSoi } = require('../aide/objets'), fs = require('fs');
module.exports = {
  titre: 'Objets : la soie gagnée à la pêche', besoin: ['Nuagine', 'NuagineObjets'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), c = fs.readFileSync(s.fichier('plugins', 'NuagineObjets', 'config.yml'), 'utf8'); if (!/^  PECHE:.*soie/m.test(c)) return e.note('pas de soie par la pêche dans cette version : rien à jouer');
    const [a, o] = await chezSoi(e, s, 'Ligne'), nuage = !!e.plugins.NuagineNuage; o.ordre(`fill ${o.at(1, -3, -4)} ${o.at(8, -3, 4)} dirt`); o.ordre(`fill ${o.at(2, -2, -3)} ${o.at(7, -1, 3)} water`); await o.ici(); await a.recevoir('fishing_rod[enchantments={"minecraft:lure":3}]', 1); await a.tenir('fishing_rod'); await W(800);
    if (nuage) { // le vrai don : 100 blés = 100 points, donc 5 soies, une fois le don enregistré ; rien de plus ensuite
      await a.recevoir('wheat', 120); await W(1500); await a.ouvrir('/nuage'); const c = (a.menu?.cases || []).findIndex(i => i?.name === 'wheat'); if (c >= 0) await a.clicBrut(c, 1); await W(1000); const ble = await o.vrai('wheat'); await a.fermer(); t('Grand Nuage : 100 blés pris', ble === 20, [c, ble, a.dit.slice(-2)]); await W(16000); const n = await o.vrai('feather'); t('100 points donnés : 5 soies, une seule fois', n === 5, n); s.dire('clear Ligne feather'); s.dire('clear Ligne wheat'); await W(500); await a.tenir('fishing_rod'); }
    let prises = 0; const soies = []; a.b.on('error', () => {}); const fin = Date.now() + 200000; while (prises < (nuage ? 6 : 10) && Date.now() < fin) { await a.b.look(-Math.PI / 2, -.1, true); await W(300); const ok = await Promise.race([a.b.fish().then(() => true, () => false), W(30000).then(() => false)]); if (ok) { prises++; await W(1200); soies.push(await o.vrai('feather')); } else { a.b.activateItem(); await W(800); } }
    e.note(`${prises} prises ; soies après chacune : ${soies}`); if (nuage) t('Grand Nuage installé : la pêche ne donne pas de soie', prises >= 5 && soies.at(-1) === 0, [prises, soies]); else t('une soie à la 5e prise, une autre à la 10e', prises === 10 && soies[3] === 0 && soies[4] === 1 && soies[9] === 2, [prises, soies]);
  }
};
