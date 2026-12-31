// Barre du haut du Grand Nuage : cachée tout près du cœur, montrée ailleurs sur le nuage, absente au spawn ; arrivée par /nuage aller, le regard vers le haut du cœur.
const { W, attendre, pose } = require('../aide-7d'), G = 'execute in minecraft:nuagine_iles run ';
module.exports = {
  titre: 'Grand Nuage : barre du haut et arrivée', besoin: ['Nuagine', 'NuagineNuage'], minutes: 4,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await pose(s); const r = await e.robot(s, 'Barre'), vues = new Set(); let erreurs = 0; const suivre = () => { vues.clear(); r.b._client.on('boss_bar', p => { if (p.action === 0) { if (vues.has(p.entityUUID)) erreurs++; vues.add(p.entityUUID); } else if (p.action === 1) vues.delete(p.entityUUID); }); }; suivre();
    const la = async (x, y, z) => { s.dire(`${G}tp Barre ${x} ${y} ${z}`); await W(2600); return vues.size; }, regard = () => s.demander('data get entity Barre Rotation', /has the following entity data: \[/);
    t('au spawn : pas de barre', await la(.5, 101, 12.5) === 0, vues.size); await r.dire('/nuage aller'); t('/nuage aller : arrivé', await attendre(() => Math.abs(r.pos.z - 74.5) < 2, 9000), r.pos); const g = (await regard())?.replace(/\x1b?\[[0-9;]*m/g, '').match(/\[(-?[\d.]+)f, (-?[\d.]+)f\]/); t('regard vers le haut du cœur', g && Math.abs(+g[2] + 14) < 1 && Math.abs(+g[1]) < 1, g?.slice(1)); await W(2600); t('à l\'arrivée : pas de barre', vues.size === 0, vues.size);
    s.dire(`${G}gamemode spectator Barre`); const loin = []; for (let k = 0; k < 3; k++) loin.push(await la(.5, 104, 66), await la(.5, 104, 80)); t('loin du cœur puis tout près, trois fois : montrée, cachée', loin.join() === '1,0,1,0,1,0', loin); await la(.5, 104, 66); t('retour au spawn : la barre disparaît', await la(.5, 101, 12.5) === 0, vues.size);
    await la(.5, 104, 66); r.b.end(); await W(1500); await r.entrer(); suivre(); await W(3000); const revenu = r.pos.z > 50 ? 1 : 0; t('reconnecté : une barre au plus, selon la place', vues.size <= 1 && (revenu || vues.size === 0), [r.pos, vues.size]); t('jamais deux fois la même barre', erreurs === 0, erreurs);
  }
};
