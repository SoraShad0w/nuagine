// Arrêt normal ou kill -9 pendant la chute d'un arbre, et juste après un lancer de Canne. Après retour : jamais plus que le compte de départ.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { chezSoi, NOMS } = require('../aide/objets');
module.exports = {
  titre: 'Objets : coupure pendant la chute d\'un arbre et avec la Canne', besoin: ['Nuagine', 'NuagineObjets'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), M = s.fichier('plugins', 'NuagineMetiers', 'config.yml'); if (fs.existsSync(M)) fs.writeFileSync(M, fs.readFileSync(M, 'utf8').replace(/butin-double: \d+/, 'butin-double: 0')); s.dire('nuagine recharger'); /* sinon une bûche en plus de temps en temps, qui ressemble à une copie */
    const [a, o] = await chezSoi(e, s, 'Coupeur'), sauver = async () => { const n = s.lignes.length; s.dire('save-all flush'); await attendre(() => s.depuis(/Saved the game/, n), 20000); await W(300); };
    const revenir = async () => { await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(4500); await o.ici(); await attendre(() => a.bloc(o.P(2, -1, 0))?.name === 'dirt', 15000); await W(1500); }, finir = async comment => { if (comment === 'stop') { s.dire('stop'); await s.fin; } else await s.tuer(); a.sorti = true; };
    // comment, attente en ms pendant la chute, sauvegarde du monde juste avant la coupure
    for (const [comment, ms, sauve] of process.env.CHUTES ? Array(+process.env.CHUTES).fill(0).map((_, k) => ['kill', 9000 + 1500 * (k % 5), false]) : [['kill', 2500, false], ['kill', 2500, true], ['kill', 12000, false], ['stop', 2500, false]]) {
      await o.vider(); await o.plat(); await o.ici(); await o.donner('hache'); await o.arbre(2, 0, 12); await sauver(); await a.tenir('diamond_axe'); const coupe = await o.couper(o.P(2, 0, 0)); await W(ms); if (sauve) await sauver(); const vu = 12 - o.debout(); await finir(comment); await revenir();
      const debout = o.debout(), sac = await o.vrai('oak_log'), h = await o.vrai(NOMS.hache), use = o.use('hache') ?? 0, quoi = `${comment} ${ms / 1000} s dans la chute${sauve ? ', monde sauvé juste avant' : ''}`; e.note(`${quoi} : ${vu} tombées avant ; après : ${debout} debout, ${sac} ramassées, usure ${use}, ${h} hache`);
      t(`${quoi} : jamais plus de 12 bûches, une seule hache`, coupe && vu > 0 && debout + sac <= 12 && h === 1, [vu, debout, sac, h]); if (comment === 'stop' || sauve) t(`${quoi} : rien de perdu, usure juste`, debout + sac === 12 && use === sac, [debout, sac, use]);
      const d0 = o.debout(); await W(3000); t(`${quoi} : la chute ne reprend pas seule`, o.debout() === d0, [d0, o.debout()]);
    }
    for (const [comment, ms, sauve] of process.env.CHUTES ? [] : [['kill', 300, false], ['kill', 300, true], ['kill', 12000, false], ['stop', 300, false]]) {
      await o.vider(); await o.plat(); o.ordre(`fill ${o.at(3, -2, -2)} ${o.at(6, -2, 2)} dirt`); o.ordre(`fill ${o.at(3, -1, -2)} ${o.at(6, -1, 2)} water`); o.ordre(`fill ${o.at(7, -1, -3)} ${o.at(7, 6, 3)} glass`); await o.ici(); await o.donner('canne'); await a.tenir('fishing_rod'); for (let k = 0; k < 3; k++) o.ordre(`summon item ${o.h.x + 5} ${o.h.y}.2 ${o.h.z + k - 1} {Item:{id:"minecraft:diamond",count:5}}`); await W(700); await sauver();
      await a.b.look(-Math.PI / 2, -.15, true); await W(200); a.b.activateItem(); await W(1500); const vu = a.voit('fishing_bobber').length > 0; a.b.activateItem(); await W(ms); if (sauve) await sauver(); const avant = a.compte('diamond'); await finir(comment); await revenir();
      const n = await o.vrai('diamond'), c = await o.vrai(NOMS.canne), quoi = `Canne, ${comment} à ${ms / 1000} s${sauve ? ', monde sauvé juste avant' : ''}`; e.note(`${quoi} : ${avant} en sac avant ; ${n} après, usure ${o.use('canne')}`); t(`${quoi} : jamais plus de 15 diamants, une seule canne`, vu && n <= 15 && c === 1, [vu, avant, n, c]); if (comment === 'stop' || sauve) t(`${quoi} : les 15 sont là`, n === 15, n);
    }
  }
};
