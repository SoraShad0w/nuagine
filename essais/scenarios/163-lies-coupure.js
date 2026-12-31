// Lots de métier : une coupure pendant la remise ne les double pas.
const { calme, creer, inviter, NEUFS, W, attendre } = require('../aide-7c'), { METIERS, BLOCS, total, outils } = require('../lies-7c'), { Vec3 } = require('vec3');
module.exports = {
  titre: 'Lots de métier : une coupure pendant la remise ne les double pas', besoin: NEUFS, minutes: 4,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await calme(s);
    // coupure pendant la remise d'un lot
    const c = await e.robot(s, 'Neuve'); for (let n = 0; n < 2; n++) { const [m, o, nb] = [['mineur', 'torch', 32], ['chasseur', 'arrow', 16]][n]; s.dire(`metiers xp Neuve ${m} ${total(5)}`); await attendre(() => c.compte(o) === nb, 4000, 5); await s.tuer(); await s.demarrer(); c.sorti = true; await c.entrer(); await W(4500); t(`coupure ${n + 1} pendant un lot : reçu une seule fois`, c.compte(o) === nb, c.compte(o)); }
  }
};
