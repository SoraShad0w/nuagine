// Mur des légendes : vrai NuagineMetiers, puis fichier absent, vide, abîmé, noms extrêmes, pages, changement de pseudo.
const fs = require('fs'), { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Spawn 1.4 : mur des légendes avec Métiers', besoin: ['Nuagine', 'NuagineSpawn', 'NuagineMetiers'], minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ xmx: '1500M' }), F = s.fichier('plugins', 'NuagineMetiers', 'legendes.yml'); await attendre(() => s.depuis(/Grand spawn posé/), 90000); const v = await e.robot(s, 'Visiteur'); await v.placer(.5, 101, 18.5); await W(2000);
    const lire = o => { const x = v.voit('text_display', [o * -4.44 + .5, 102.04, 18.5], .3)[0], r = []; const f = n => { if (typeof n === 'string') r.push(n); else if (n && typeof n === 'object') for (const k of Object.keys(n)) if (!['type', 'name'].includes(k)) f(n[k]); }; f(x?.metadata); return r.join(' ').replace(/\s+/g, ' '); }, mur = () => [lire(1), lire(-1)], voir = (r, ms = 13000) => attendre(() => mur().some(m => r.test(m)), ms, 200);
    let serie = 0; const ecrire = l => fs.writeFileSync(F, 'legendes:\n' + l.map((q, i) => `- joueur: '${q[0]}'\n  uuid: '${String(++serie).padStart(8, '0')}-0000-4000-8000-000000000000'\n  metier: ${q[1]}\n  titre: Légende\n  date: ${1798700000000 + i * 86400000}\n`).join(''));
    t('aucune légende : invitation à atteindre le niveau 200', await voir(/niveau 200/), mur());
    s.dire('metiers xp Visiteur mineur 1240000'); t('une vraie légende s\'affiche sans redémarrer', await voir(/Visiteur/, 20000) && mur().some(m => /Mineur\s+·\s+\d\d\/\d\d\/\d{4}/.test(m)), mur()); const vrai = fs.readFileSync(F);
    fs.writeFileSync(F, 'legendes: [ {joueur: "Cas'); await W(12000); t('fichier abîmé : les noms restent', mur().some(m => /Visiteur/.test(m)), mur());
    fs.writeFileSync(F, ''); t('fichier vide : invitation', await voir(/niveau 200/), mur()); fs.writeFileSync(F, 'legendes: bonjour\n'); await W(12000); t('contenu inattendu : pas d\'erreur', /niveau 200/.test(mur().join()), mur());
    ecrire([['12345', 'MINEUR'], ['Bon', 'INCONNU'], ['WWWWWWWWWWWWWWWW', 'AVENTURIER'], ['_x_', 'ELEVEUR'], ['a', 'PECHEUR'], ['b', 'BUCHERON'], ['c', 'FERMIER'], ['d', 'CHASSEUR']]); t('noms extrêmes et accents', await voir(/WWWWWWWWWWWWWWWW/) && /12345/.test(mur().join()) && /Éleveur/.test(mur().join()) && /Bûcheron/.test(mur().join()) && /Pêcheur/.test(mur().join()), mur());
    ecrire(Array.from({ length: 27 }, (_, i) => ['Nom' + String(i).padStart(2, '0'), 'MINEUR'])); await voir(/Nom\d\d/); const vus = new Set(); for (let i = 0; i < 180; i++) { for (const m of mur()) for (const q of m.match(/Nom\d\d/g) || []) vus.add(q); await W(200); } t('27 légendes : toutes passent sur les pages', vus.size === 27, [...vus].sort());
    fs.rmSync(F); t('fichier supprimé : invitation, pas d\'erreur', await voir(/niveau 200/), mur()); fs.writeFileSync(F, vrai); await voir(/Visiteur/); await v.sortir(); await s.tuer(); await s.demarrer(); await v.entrer(); await v.placer(.5, 101, 18.5); await W(1500); t('après une coupure brutale : légende toujours là, un seul texte par stèle', await voir(/Visiteur/) && [1, -1].every(o => v.voit('text_display', [o * -4.44 + .5, 102.04, 18.5], .3).length === 1), mur());
  }
};
