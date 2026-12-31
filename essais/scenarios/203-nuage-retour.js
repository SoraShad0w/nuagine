// Installation, retour en arrière et réinstallation : le Grand Nuage s'arrête proprement et retrouve tout.
const { fs, W, attendre, etat, donneur, pose, nuage, repos, clic } = require('../aide-7d'), { publies } = require('../banc/plugins'), { Robot } = require('../banc/robot');
module.exports = {
  titre: 'Grand Nuage : installation, retour en arrière, réinstallation, fichier abîmé', besoin: ['Nuagine', 'NuagineNuage'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), s = await e.serveur({ plugins: P }); s.tolere.push(/Grand Nuage arrêté|plugin is disabled|Command exception: .nuage|NoSuchMethodError|Caused by|JsonSyntax|MalformedJson|IOException|IllegalState|EOFException/); if (P.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 120000, 200);
    const r = await e.robot(s, 'Fidele'); await r.recevoir('wheat', 200); const i = await e.ile(s, r); await W(9000);
    // le nuage seul, avec la version publiée de Nuagine : arrêt propre ou marche, mais jamais un entre-deux
    s.installer({ NuagineNuage: e.plugins.NuagineNuage }); await s.redemarrer(); await W(6000); const seul = s.depuis(/Grand Nuage arrêté/); e.note(`avec Nuagine ${P.Nuagine.version} : ${seul ? 'le nuage s\'arrête et le dit' : 'le nuage marche'}`); t('sans la bonne version de Nuagine : aucun fichier ni bloc touché', !seul || !fs.existsSync(nuage(s)) && !s.depuis(/Nuage au moment/)); await r.entrer(); t('le jeu marche sans lui', await r.demander('/solde', 'Tu as '));
    // installation complète
    await s.arreter(); s.installer(e.plugins); await s.demarrer(); t('installé avec la bonne version : le nuage se pose', await pose(s)); await r.entrer(); t('le blé est toujours là', r.compte('wheat') === 200, r.compte('wheat')); await r.ouvrir('/nuage'); await clic(r, 'Blé'); await repos(s); await r.fermer(); await r.ouvrir('/nuage boutique'); await clic(r, 'Pétales roses', 0); await W(1500); await r.fermer(); await repos(s);
    const v = () => [r.compte('wheat'), r.compte('pink_petals'), donneur(s, 'Fidele').points, donneur(s, 'Fidele').gouttes, etat(s).avance[0]].join(), avant = v(); t('un don et un achat', avant.startsWith('100,8,100,14,'), avant);
    // retour en arrière de Nuagine seul
    await r.sortir(); await s.arreter(); const octets = fs.readFileSync(nuage(s), 'utf8'); s.installer({ Nuagine: P.Nuagine }); await s.demarrer(); await W(4000); await r.entrer(); t('retour de Nuagine à la version publiée : nuage.json intact', fs.readFileSync(nuage(s), 'utf8') === octets || !s.depuis(/Grand Nuage arrêté/)); t('/nuage ne casse rien', await r.dire('/nuage').then(() => W(800)).then(() => !r.sorti)); t('l\'île et le blé sont là', s.ile('Fidele').id === i.id && r.compte('wheat') === 100, r.compte('wheat')); await r.sortir(); await s.arreter();
    // sans le nuage du tout, puis réinstallé
    fs.renameSync(s.fichier('plugins', 'NuagineNuage.jar'), s.fichier('nuage-retire.jar')); await s.demarrer(); await r.entrer(); await r.ouvrir('/menu'); const bientot = r.menu && r.case('Grand Nuage') >= 0 && Robot.lignesDe(r.menu.cases[r.case('Grand Nuage')]).join(' ').includes('Bientôt'); if (!bientot && r.case('Activités') >= 0) await r.cliquer('Activités');      // « Activités » remplace ce bouton dès qu'un autre plugin y est branché
    t('nuage retiré : plus de bouton qui mène à rien', bientot || r.menu && r.boutons().length > 0 && !r.boutons().some(x => /Nuage/.test(x)), r.boutons()); await r.fermer(); await r.sortir(); await s.arreter();
    s.installer(e.plugins); await s.demarrer(); await W(7000); await r.entrer(); await W(1000); t('réinstallé : tout est retrouvé', v() === avant, [avant, v()]); await r.sortir(); await s.arreter();
    // fichier abîmé : ne jamais repartir de zéro par-dessus
    fs.writeFileSync(nuage(s), octets.slice(0, octets.length >> 1)); const casse = fs.readFileSync(nuage(s), 'utf8'); await s.demarrer(); await W(4000); t('fichier abîmé : le nuage s\'arrête, le dit, et ne l\'écrase pas', s.depuis(/Grand Nuage arrêté/) && fs.readFileSync(nuage(s), 'utf8') === casse); await s.arreter(); t('même après un arrêt', fs.readFileSync(nuage(s), 'utf8') === casse); fs.writeFileSync(nuage(s), octets); await s.demarrer(); await r.entrer(); await W(800); t('fichier remis : tout est retrouvé', v() === avant, [avant, v()]);
  }
};
