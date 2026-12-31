// Trophée de Métiers : posé ou repris juste avant une coupure brutale, il n'y en a jamais deux de bons, et le menu en rend toujours un.
const { W, attendre } = require('../banc/outils'), { Vec3 } = require('../banc/robot'), { chezSoi } = require('../aide/objets');
module.exports = {
  titre: 'Métiers : trophée posé, repris, coupure', besoin: ['Nuagine', 'NuagineMetiers'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), [a, o] = await chezSoi(e, s, 'Vitrine'); s.dire('metiers xp Vitrine mineur 1240000'); await W(3500); await o.vider(); await W(3500); await o.vider();
    const lies = () => a.b.inventory.slots.filter(i => i && JSON.stringify(i.components || '').includes('nuagine:lie')), poses = () => Object.values(a.b.entities).filter(x => x.name === 'interaction' && x.position.distanceTo(o.P(2, 0, 0)) < 2), sauver = async () => { const n = s.lignes.length; s.dire('save-all flush'); await attendre(() => s.depuis(/Saved the game/, n), 20000); await W(200); };
    const prendre = async () => { await a.ouvrir('/metiers'); await a.cliquer(0); await a.appuyer(3 * 9 + 8); await attendre(() => lies().length, 4000); await W(300); await a.fermer(); };
    const poser = async () => { await a.b.equip(lies()[0], 'hand'); await W(300); await a.b.lookAt(o.P(2, 0, 0).offset(.5, 0, .5), true); await a.b.activateBlock(a.bloc(o.P(2, -1, 0)), new Vec3(0, 1, 0)).catch(() => {}); return attendre(() => poses().length === 1 && !lies().length, 3000); };
    const reprendre = async () => { const x = poses()[0]; a.b.setControlState('sneak', true); await W(300); /* le clic dit lui-même s'il est accroupi */ if (x) a.b._client.write('use_entity', { target: x.id, mouse: 0, hand: 0, sneaking: true }); await W(600); a.b.setControlState('sneak', false); return attendre(() => !poses().length && lies().length === 1, 3000); };
    const coupure = async () => { await s.tuer(); a.sorti = true; await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(4500); await o.ici(); await W(3500); };
    await prendre(); t('trophée pris, posé sur l\'île', lies().length === 1 && await poser(), [lies().length, poses().length]); t('repris accroupi', await reprendre(), [lies().length, poses().length]);
    for (const [quoi, preparer] of [
      ['posé, coupure aussitôt', async () => { await sauver(); await poser(); }], ['posé, monde sauvé, coupure', async () => { await poser(); await sauver(); }],
      ['repris, coupure aussitôt', async () => { await poser(); await sauver(); await reprendre(); }], ['repris, départ, coupure', async () => { await poser(); await sauver(); await reprendre(); await a.sortir(); }],
    ]) {
      if (lies().length !== 1) await prendre(); await preparer(); await coupure(); const n = [lies().length, poses().length]; t(`${quoi} : un trophée au plus`, n[0] + n[1] <= 1, n); if (n[0] + n[1] === 0) e.note(`${quoi} : perdu, à reprendre au menu`);
      await prendre(); await W(1500); t(`${quoi} : repris au menu, un seul en tout`, lies().length === 1 && !poses().length, [lies().length, poses().length]);
    }
  }
};
