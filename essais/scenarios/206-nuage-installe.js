// Première installation du Grand Nuage sur un serveur qui a déjà tous les autres plugins et des joueurs : rien ne bouge en dehors du nuage.
const { fs, W, attendre, donneur, nuage, pose, repos, clic } = require('../aide-7d'), path = require('path'), { execFileSync } = require('child_process');
module.exports = {
  titre: 'Grand Nuage : première installation sur un serveur déjà équipé', besoin: ['Nuagine', 'NuagineNuage'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), { NuagineNuage, ...autres } = e.plugins, s = await e.serveur({ plugins: autres }), releve = (n, avant) => JSON.parse(execFileSync('python3', [path.join(__dirname, '..', 'aide-7d-zone.py'), NuagineNuage.jar, s.fichier('nuagine_iles'), s.fichier(n + '.json'), ...(avant ? [s.fichier(avant + '.json')] : [])], { encoding: 'utf8', maxBuffer: 1 << 26 }));
    e.note(`${Object.keys(autres).length} plugins déjà là`); if (autres.NuagineSpawn) t('le spawn est posé', await attendre(() => s.depuis(/Grand spawn posé/), 150000, 200)); const r = await e.robot(s, 'Ancien'); await r.recevoir('wheat', 200); const i = await e.ile(s, r); await W(9000); const argent = await r.solde(); await r.sortir(); await s.arreter();
    const a = releve('avant'); e.note(`avant : ${a.blocs} blocs autour, ${a.nb_recouverts} à l'endroit du nuage`); t('le spawn est bien lu', a.blocs > 1000, a); t('rien du spawn n\'est à la place du nuage', a.nb_recouverts === 0, a.recouverts);
    s.installer({ NuagineNuage }); await s.demarrer(); t('le nuage se pose', await pose(s)); t('le spawn n\'est pas reposé', !s.depuis(/Grand spawn posé/)); await r.entrer(); t('île, blé et solde gardés', s.ile('Ancien').id === i.id && r.compte('wheat') === 200 && await r.solde() === argent, [r.compte('wheat'), argent]);
    await r.ouvrir('/menu'); if (r.case('Grand Nuage') < 0) await r.cliquer('Activités'); await r.cliquer('Grand Nuage'); t('le bouton mène au nuage', r.menu && r.case('Blé') >= 0, r.boutons()); await clic(r, 'Blé'); t('le don est enregistré', await attendre(() => donneur(s, 'Ancien').points === 100, 25000, 200), donneur(s, 'Ancien')); await r.fermer(); await repos(s); await r.sortir(); await s.arreter();
    const b = releve('apres', 'avant'); t('aucun bloc changé en dehors du nuage', b.nb_changes === 0, b.changes); e.note(`après : ${b.blocs} blocs, ${b.nb_changes} changés hors du nuage`);
    await s.demarrer(); await W(6000); await r.entrer(); t('redémarrage : don et blé retrouvés', donneur(s, 'Ancien').points === 100 && r.compte('wheat') === 100, [donneur(s, 'Ancien').points, r.compte('wheat')]);
  }
};
