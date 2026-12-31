// L'arrêt normal ou brutal tombe juste après l'action : l'objet doit exister une fois, ici ou en attente. Jamais deux.
const { W, attendre } = require('../banc/outils'), { chezSoi, NOMS } = require('../aide/objets'), fs = require('fs');
module.exports = {
  titre: 'Objets : arrêt et coupure en plein milieu d\'une action', besoin: ['Nuagine', 'NuagineObjets'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), C = s.fichier('plugins', 'NuagineObjets', 'config.yml'); fs.writeFileSync(C, fs.readFileSync(C, 'utf8').replace(/minutes: \d+/g, 'minutes: 0').replace(/^bientot:.*$/m, 'bientot: []')); s.dire('nuagine recharger');
    const [a, o] = await chezSoi(e, s, 'Coupe'), donnees = () => { const u = s.sql("SELECT uuid FROM comptes WHERE nom='Coupe'")[0].uuid, l = k => JSON.parse(s.sql("SELECT json FROM donnees WHERE espace='NuagineObjets' AND cle=?", k + u)[0]?.json || 'null'); return { j: l('j:'), fab: l('fab:') }; };
    const bilan = async q => { await W(4500); const d = donnees(); return a.compte(NOMS[q]) + (d.j?.du?.[q] || 0) + (d.fab?.quoi === q ? 1 : 0); };
    const revenir = async () => { await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(4500); await o.ici(); };
    const arret = async (comment, action) => { await action(); if (comment === 'stop') { s.dire('stop'); await s.fin; } else await s.tuer(); a.sorti = true; };
    // une livraison est en route quand le serveur s'arrête (première du serveur : aucune classe n'est encore chargée)
    await o.vider(); await arret('stop', async () => s.dire('objets donner Coupe hache 1')); await revenir(); t('arrêt normal pendant une livraison : une hache, pas zéro ni deux', await bilan('hache') === 1, [a.compte('diamond_axe'), donnees()]);
    // fabrication prête, retrait au moment de l'arrêt
    await o.vider(); await o.donner('forge'); await o.poserSur(o.P(2, 0, 2), 'blast_furnace'); t('Forge posée', await o.est(o.P(2, 0, 2), 'barrier'));
    const matieres = async () => { await o.donner('eclat', 16); await o.donner('soie', 6); await o.donner('petale', 6); await a.recevoir('iron_ingot', 3); await a.recevoir('stick', 2); }, choisir = async () => { await a.ouvrir('/objets'); if (a.case('Récupérer') < 0) await a.cliquer('Hache du bûcheron'); };
    const lancer = async () => { await matieres(); await choisir(); await a.appuyer('Fabriquer'); await attendre(() => !a.compte('amethyst_shard'), 4000); await a.fermer(); };
    await lancer(); await W(12000); await choisir(); await arret('stop', async () => { a.clicBrut(a.case('Récupérer')); await W(60); }); await revenir(); t('arrêt normal pendant le retrait : une seule hache', await bilan('hache') === 1, [a.compte('diamond_axe'), donnees()]);
    // lancement puis arrêt normal immédiat : fabrication gardée, matières dépensées
    await a.ouvrir('/objets'); if (a.case('Récupérer') >= 0) await a.appuyer('Récupérer'); await W(1500); await o.vider(); await matieres(); await choisir(); await arret('stop', async () => { a.clicBrut(a.case('Fabriquer')); await W(100); }); await revenir(); let n = await bilan('hache'), m = a.compte('amethyst_shard'); t('arrêt normal au lancement : la hache ou les matières, jamais les deux', n * 16 + m === 16, [n, m, donnees()]);
    // coupures brutales
    if (donnees().fab) { await a.ouvrir('/objets'); await a.appuyer('Récupérer'); await W(1500); } await o.vider(); await lancer(); await W(12000); await choisir(); await arret('kill', async () => { a.clicBrut(a.case('Récupérer')); await W(150); }); await revenir(); n = await bilan('hache'); t('coupure pendant le retrait : jamais deux haches', n <= 1, [n, donnees()]); if (!n) e.note('coupure pendant le retrait : hache perdue (admis, notée au journal)');
    // réparation : l'éclat et l'usure sont dans le même sac
    await o.vider(); s.dire('objets donner Coupe hache'); await attendre(() => a.compte('diamond_axe'), 6000); await o.donner('eclat', 2); await o.user('hache', .2); const u0 = o.use('hache'); s.dire('save-all flush'); await W(2500); await arret('kill', async () => { await a.ouvrir('/objets'); await a.appuyer('Réparer mon outil'); }); await revenir(); const e1 = a.compte('amethyst_shard'), u1 = o.use('hache'); t('coupure après une réparation : un éclat vaut toujours 500 usages', e1 * 500 + (u0 - u1) === 1000 || (e1 === 2 && u1 === u0) || (e1 === 1 && Math.abs(u0 - u1 - 500) < 2), [u0, u1, e1]);
    // Forge rangée puis arrêt normal
    await o.vider(); await a.ouvrir('/objets'); await a.cliquer('Forge de l\'aube'); await arret('stop', async () => { a.clicBrut(a.case('Ranger la Forge')); await W(60); }); await revenir(); const posee = await o.est(o.P(2, 0, 2), 'barrier') ? 1 : 0; n = await bilan('forge'); t('arrêt normal pendant le rangement : une seule Forge', n + posee === 1, [n, posee, donnees()]);
  }
};
