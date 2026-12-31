// Mur des légendes 1.4.1 : le pseudo d'aujourd'hui d'après l'uuid, avec tous les cas tordus du fichier.
const fs = require('fs'), { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Spawn 1.4.1 : le mur suit les changements de pseudo', besoin: ['Nuagine', 'NuagineSpawn', 'NuagineMetiers'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ xmx: '1500M' }), F = s.fichier('plugins', 'NuagineMetiers', 'legendes.yml'); await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    const l = await e.robot(s, 'NouveauNom'), v = await e.robot(s, 'Visiteur'); const place = () => v.placer(.5, 101, 18.5); await place(); await W(2000);
    const lire = o => { const x = v.voit('text_display', [o * -4.44 + .5, 102.04, 18.5], .3)[0], r = []; const f = n => { if (typeof n === 'string') r.push(n); else if (n && typeof n === 'object') for (const k of Object.keys(n)) if (!['type', 'name'].includes(k)) f(n[k]); }; f(x?.metadata); return r.join(' ').replace(/\s+/g, ' '); }, mur = () => lire(1) + ' | ' + lire(-1), voir = (r, ms = 14000) => attendre(() => r.test(mur()), ms, 200);
    s.dire('metiers xp NouveauNom mineur 1240000'); t('légende écrite par Métiers', await voir(/NouveauNom/, 20000), mur()); await W(1500); const vrai = fs.readFileSync(F, 'utf8'), id = vrai.match(/uuid: ['"]?([0-9a-f-]{36})/)?.[1]; t('le fichier contient l\'uuid', id, vrai);
    const vieux = vrai.replace(/joueur: .*/, 'joueur: AncienNom');
    fs.writeFileSync(F, vieux); await W(12000); t('joueur connecté : nom actuel, pas celui du fichier', /NouveauNom/.test(mur()) && !/AncienNom/.test(mur()), mur());
    await l.sortir(); await v.sortir(); await s.arreter(); fs.writeFileSync(F, vieux); await s.demarrer(); await v.entrer(); await place(); t('joueur absent après redémarrage : dernier nom connu', await voir(/NouveauNom/) && !/AncienNom/.test(mur()), mur());
    const ligne = (n, u) => `- joueur: ${n}\n${u === null ? '' : `  uuid: ${u}\n`}  metier: MINEUR\n  titre: Légende\n  date: 1798700000000\n`;
    fs.writeFileSync(F, 'legendes:\n' + ligne('SansUuid', null) + ligne('UuidFaux', "'pas-un-uuid'") + ligne('UuidNombre', '12345') + ligne('Inconnu', "'00000000-0000-4000-8000-00000000abcd'") + ligne('UuidVide', "''") + ligne('AncienNom', `'${id}'`));
    t('uuid absent, faux, vide ou inconnu : nom du fichier', await voir(/SansUuid/) && ['UuidFaux', 'UuidNombre', 'Inconnu', 'UuidVide', 'NouveauNom'].every(n => mur().includes(n)), mur());
    t('le fichier de Métiers n\'est pas modifié', /AncienNom/.test(fs.readFileSync(F, 'utf8')));
  }
};
