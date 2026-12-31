// Le serveur s'appelle Yunori : plus aucun texte montré à un joueur ne doit dire « Nuagine » (nom technique).
const { W, attendre, plat } = require('../banc/outils'), { Robot } = require('../banc/robot');
module.exports = {
  titre: 'Le nom affiché est Yunori partout : chat, menus, titres, textes du monde', besoin: ['Nuagine'], minutes: 7,
  async jouer(e) {
    const s = await e.serveur(), vus = new Map(), voir = (t, ou) => { if (/nuagine/i.test(t)) vus.set(t.trim().slice(0, 90), ou); }; if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    const espionner = (r, nom) => { r.b._client.on('packet', (d, m) => { if (['set_title_text', 'set_title_subtitle', 'action_bar', 'boss_bar', 'playerlist_header', 'kick_disconnect'].includes(m.name)) voir(plat(d.text) + plat(d.title) + plat(d.header) + plat(d.footer) + plat(d.reason), `${nom}, ${m.name}`); }); };
    const a = new Robot(s, 'Lecteur'), b = new Robot(s, 'Lectrice', { pack: 'accepte' }); e.robots.push(a, b); for (const r of [a, b]) { const p = r.entrer(); espionner(r, r.nom); await p; }
    for (const r of [a, b]) for (const p of r.packs) voir(plat(p.promptMessage), 'question du pack');
    const lire = (r, ou) => { if (!r.menu) return 0; voir(r.menu.titre, ou + ', titre'); for (const i of r.menu.cases.filter(Boolean)) { voir(Robot.nomDe(i), ou); for (const l of Robot.lignesDe(i)) voir(l, ou); } return 1; };
    await W(2500); for (const x of Object.values(a.b.entities)) if (x.name === 'text_display') for (const m of Object.values(x.metadata || {})) if (m && typeof m === 'object') voir(plat(m), 'texte flottant du spawn');
    await e.ile(s, a); let menus = 0; await b.ouvrir('/menu'); menus += lire(b, 'menu illustré'); await b.fermer();
    const racines = ['/menu', '/boutique', '/vendre', '/marche', ...['quetes', 'metiers', 'niveau', 'classement', 'ameliorations', 'reglages', 'cadeau', 'nuage'].map(x => '/' + x)];
    for (const c of racines) {
      await a.ouvrir(c); if (!a.menu) continue; menus += lire(a, c); const boutons = a.boutons().filter(x => !/^(Fermer|Retour|Confirmer|Page)/.test(x)).slice(0, 14); await a.fermer(); if (c !== '/menu' && c !== '/boutique' && c !== '/marche') continue;
      for (const x of boutons) { await a.ouvrir(c); if (a.case(x) < 0) continue; if (await a.cliquer(x, { ms: 700 })) menus += lire(a, `${c} › ${x}`); await a.fermer(); }
    }
    for (const c of ['/ile aide', '/ile inviter', '/ile inviter Personne', '/ile visiter Personne', '/payer', '/payer Personne 5', '/solde', '/ile arrivee', '/ile ouvrir', '/ile bannir', '/spawn']) { await a.dire(c); await W(250); } await W(4500);
    for (const r of [a, b]) { r.dit.forEach(m => voir(m, `chat de ${r.nom}`)); r.barre.forEach(m => voir(m, `barre de ${r.nom}`)); }
    e.note(`${menus} menus et ${a.dit.length + b.dit.length} messages lus ; les images du pack ne sont pas lues`); e.T('aucun « Nuagine » visible', !vus.size, [...vus].slice(0, 12).map(([t, o]) => `${o} : ${t}`));
  }
};
