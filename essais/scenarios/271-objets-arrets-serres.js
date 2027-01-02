// Arrêt normal à plusieurs instants d'un retrait et d'un rangement : l'objet existe une fois, jamais zéro ni deux.
const { W, attendre } = require('../banc/outils'), { chezSoi, NOMS } = require('../aide/objets'), fs = require('fs');
module.exports = {
  titre: 'Objets : arrêt normal à plusieurs instants d\'un retrait et d\'un rangement', besoin: ['Nuagine', 'NuagineObjets'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), C = s.fichier('plugins', 'NuagineObjets', 'config.yml'); fs.writeFileSync(C, fs.readFileSync(C, 'utf8').replace(/minutes: \d+/g, 'minutes: 0').replace(/^bientot:.*$/m, 'bientot: []')); s.dire('nuagine recharger');
    const [a, o] = await chezSoi(e, s, 'Serre'), lignes = () => { const u = s.sql("SELECT uuid FROM comptes WHERE nom='Serre'")[0].uuid, l = k => JSON.parse(s.sql("SELECT json FROM donnees WHERE espace='NuagineObjets' AND cle=?", k + u)[0]?.json || 'null'); return { du: l('j:')?.du || {}, fab: l('fab:')?.quoi }; };
    const arret = async (k, ms) => { a.clicBrut(k); if (ms) await W(ms); s.dire('stop'); await s.fin; a.sorti = true; await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(4500); await o.ici(); await W(4500); };
    await o.donner('forge'); await o.poserSur(o.P(2, 0, 2), 'blast_furnace'); t('Forge posée', await o.est(o.P(2, 0, 2), 'barrier'));
    for (const ms of [0, 20, 60, 120, 250]) {
      await o.vider(); if (!await o.est(o.P(2, 0, 2), 'barrier')) { await o.donner('forge'); await o.poserSur(o.P(2, 0, 2), 'blast_furnace'); }
      await o.donner('eclat', 16); await o.donner('soie', 6); await o.donner('petale', 6); await a.recevoir('iron_ingot', 3); await a.recevoir('stick', 2); await a.ouvrir('/objets'); await a.cliquer('Hache du bûcheron'); await a.appuyer('Fabriquer'); await a.fermer(); await W(12500); await a.ouvrir('/objets'); const k = a.case('Récupérer');
      await arret(k, ms); const l = lignes(), n = await o.vrai(NOMS.hache); t(`arrêt ${ms} ms après « Récupérer » : une hache`, k >= 0 && n + (l.du.hache || 0) + (l.fab === 'hache' ? 1 : 0) === 1, [k, n, l]);
      if (l.fab) { await a.ouvrir('/objets'); if (a.case('Récupérer') >= 0) await a.appuyer('Récupérer'); await a.fermer(); await W(2500); } await o.vider(); await a.ouvrir('/objets'); await a.cliquer('Forge de l\'aube'); const r = a.case('Ranger la Forge'); await arret(r, ms); const f = await o.vrai('blast_furnace'), p = await o.est(o.P(2, 0, 2), 'barrier') ? 1 : 0, d = lignes().du.forge || 0; t(`arrêt ${ms} ms après « Ranger » : une Forge`, r >= 0 && f + p + d === 1, [r, f, p, d]);
    }
  }
};
