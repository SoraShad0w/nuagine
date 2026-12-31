// Le serveur en ligne tel qu'il est (versions publiées, spawn posé, île existante) reçoit les plugins testés par la vraie mise à jour.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { depot } = require('../banc/depot'), { somme } = require('../banc/paper');
module.exports = {
  titre: 'NuagineSpawn : mise à jour, plantage et retour arrière sans toucher au spawn ni aux îles', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), d = await depot(P), s = await e.serveur({ plugins: P, demarrer: false, java: ['-Dnuagine.maj.test=' + d.adresse] });
    for (const n of Object.keys(P)) fs.renameSync(s.fichier('plugins', n + '.jar'), s.fichier('plugins', `${n}-${P[n].version}.jar`));   // noms de distribution/, comme après une copie à la main
    await s.demarrer(); if (!t('spawn publié posé', await attendre(() => s.depuis(/Grand spawn posé/), 90000))) return;
    const a = await e.robot(s, 'Ancien'), v = await e.robot(s, 'AuSpawn'), i = await e.ile(s, a), W1 = 'execute in minecraft:nuagine_iles run '; await a.recevoir('gold_ingot', 7); const c = await a.coffre(a.trouver('chest').position); await c.deposit(a.b.registry.itemsByName.gold_ingot.id, null, 7); await c.close();
    const marques = [[i.x, 110, i.z, 'gold_block'], [i.x + 1, 111, i.z, 'oak_sign'], [3, 103, 14, 'diamond_block'], [-22, 107, -14, 'emerald_block'], [57, 107, 0, 'lapis_block'], [0, 100, 14, 'red_wool']]; for (const [x, y, z, b] of marques) s.dire(`${W1}setblock ${x} ${y} ${z} ${b}`);
    s.dire('nuagine argent Ancien definir 4321'); await a.recevoir('diamond', 5); await a.tenir('diamond'); await a.demander('/marche vendre 50', 'En vente'); await W(500); const base = JSON.stringify([s.iles(), s.offres(), s.soldeBase('Ancien')]);
    // 1er démarrage : télécharge ; 2e : applique
    d.publier(e.plugins); await a.sortir(); await s.redemarrer(); t('1er démarrage : la nouvelle version est préparée, l\'ancienne tourne encore', await attendre(() => s.depuis(/Redémarre le serveur pour appliquer/), 20000) && s.depuis(/Enabling NuagineSpawn v/)?.includes('v' + P.NuagineSpawn.version)); await s.redemarrer(); d.h.close();
    t('2e démarrage : nouvelle version en service, un seul fichier par plugin', somme(s.fichier('plugins', `NuagineSpawn-${P.NuagineSpawn.version}.jar`)) === somme(e.plugins.NuagineSpawn.jar) && fs.readdirSync(s.fichier('plugins')).filter(f => f.endsWith('.jar')).length === Object.keys(e.plugins).length, fs.readdirSync(s.fichier('plugins')));
    await attendre(() => s.depuis(/Tout est à jour/), 8000); const etat = async quand => {
      await W(3000); t(`${quand} : le spawn n'est pas reposé`, !s.depuis(/Construction du grand spawn/)); const m = []; for (const [x, y, z, b] of marques) { s.dire(`${W1}forceload add ${x} ${z}`); await W(250); if (!await s.demander(`execute in minecraft:nuagine_iles if block ${x} ${y} ${z} ${b}`, /Test passed/, 2500)) m.push([x, y, z, b]); } s.dire(`${W1}forceload remove all`); t(`${quand} : blocs posés à la main intacts, au spawn et sur l'île`, !m.length, m);
      t(`${quand} : îles, annonces et soldes identiques`, JSON.stringify([s.iles(), s.offres(), s.soldeBase('Ancien')]) === base); };
    await etat('après la mise à jour'); v.sorti = true; await v.entrer(); await W(2500); const n = await s.compter('type=mannequin'), z = await s.compter('type=interaction'), x = await s.compter('type=text_display'); e.note(`${n} personnages, ${z} zones de clic, ${x} textes`); t('les personnages sont là', n === 4 && z === 4, [n, z, x]);
    await a.entrer(); await a.dire('/ile'); t('l\'île se rejoint', await attendre(() => a.surIle(i), 9000)); await attendre(() => a.trouver('chest'), 8000); const k = await a.coffre(a.trouver('chest').position); t('coffre intact', k?.containerItems().some(q => q.name === 'gold_ingot' && q.count === 7)); await k?.close();
    // plantage, avec le monde enregistré pendant que les personnages sont présents
    await s.demander('save-all flush', /Saved the game/, 20000); await W(500); await s.tuer(); await s.demarrer(); await v.entrer(); await W(3000); const n2 = [await s.compter('type=mannequin'), await s.compter('type=interaction'), await s.compter('type=text_display')]; t('après une coupure brutale : aucun double', n2.join() === [n, z, x].join(), n2); await etat('après une coupure brutale');
    // retour arrière : si la nouvelle version déplaît, remettre l'ancienne ne doit rien laisser
    await s.arreter(); fs.copyFileSync(P.NuagineSpawn.jar, s.fichier('plugins', `NuagineSpawn-${P.NuagineSpawn.version}.jar`)); await s.demarrer(); await v.entrer(); await W(3000); const n3 = [await s.compter('type=mannequin'), await s.compter('type=interaction'), await s.compter('type=text_display')]; t('retour à la version publiée : plus aucun personnage, seul le texte de Nuagine reste', n3.join() === '0,0,1', n3); await etat('après le retour arrière');
  }
};
