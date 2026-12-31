const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Pack de ressources : accepté, refusé, en échec, sans réponse', besoin: ['Nuagine'],
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), muet = e.robot(s, 'Muet', { pack: 'muet', attente: 110000 }).then(r => ({ r, d: Date.now() }), x => ({ x })), debut = Date.now();
    const o = await e.robot(s, 'Oui', { pack: 'accepte' }), n = await e.robot(s, 'Non'), k = await e.robot(s, 'Casse', { pack: 'echec' });
    t('le pack se télécharge et son empreinte est bonne', o.packLu?.bon, o.packLu); if (o.packLu?.bon) e.note(`pack de ${Math.round(o.packLu.taille / 1024)} Ko`); const illustre = r => /[\uE000-\uF8FF]/.test(r.menu?.titre || '');
    for (const [r, avec] of [[o, true], [n, false], [k, false]]) {
      await r.ouvrir('/menu'); t(`${r.nom} : menu ${avec ? 'illustré' : 'classique'}`, r.menu && illustre(r) === avec, r.menu?.titre); await r.cliquer('Boutique'); await r.cliquer('Blocs'); const q = await r.cliquer('cobblestone'); t(`${r.nom} : la boutique marche`, q && r.case('Acheter 1') >= 0, r.boutons()); await r.cliquer('Acheter 1'); await r.fermer(); t(`${r.nom} : achat réussi`, r.compte('cobblestone') === 1 && await r.solde() === 96);
    }
    t('prévenus que le pack manque', await n.lu('Pack non chargé', 500) && await k.lu('Pack non chargé', 500) && !o.dit.some(m => m.includes('Pack non chargé')));
    // reconnexion immédiate, l'ancienne connexion encore ouverte
    const { Robot } = require('../banc/robot'), o2 = new Robot(s, 'Oui', { pack: 'accepte' }); e.robots.push(o2); await o2.entrer(); await W(800); await o2.ouvrir('/menu'); t('reconnexion immédiate : garde les menus illustrés', illustre(o2), o2.menu?.titre);
    const m = await muet; t('sans réponse au pack : le joueur finit par entrer', m.r, m.x?.message); if (m.r) { e.note(`sans réponse, l'entrée prend ${Math.round((m.d - debut) / 1000)} s`); await m.r.ouvrir('/menu'); t('avec les menus classiques', m.r.menu && !illustre(m.r), m.r.menu?.titre || [m.r.motif, m.r.sorti, m.r.packs.length]); }
  }
};
