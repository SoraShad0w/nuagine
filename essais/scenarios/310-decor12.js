// NuagineDecor : mise à jour depuis la version publiée. Réglages gardés, nouveau pack proposé à celui qui avait l'ancien, refus et changement d'avis.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), illustre = r => /[\uE000-\uF8FF]/.test(r.menu?.titre || '');
module.exports = {
  titre: 'Décor 1.2 : mise à jour, réglages, nouveau pack, refus, retour arrière', besoin: ['Nuagine', 'NuagineDecor'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), s = await e.serveur({ plugins: P, xmx: '1500M' }), cfg = s.fichier('plugins', 'NuagineDecor', 'config.yml'), menu = async r => { await r.ouvrir('/menu'); const i = r.menu && illustre(r), b = r.case('Boutique') >= 0; await r.fermer(); return [i, b]; };
    const a = await e.robot(s, 'Avec', { pack: 'accepte' }), n = await e.robot(s, 'Sans'); t('version publiée : pack reçu', a.packLu?.bon, a.packLu); const h1 = a.packs.at(-1)?.hash, ko1 = a.packLu?.taille; const reglage = '# Mon réglage à moi\naube: false\n'; await a.sortir(); await n.sortir(); await s.arreter(); fs.writeFileSync(cfg, reglage);
    s.installer({ NuagineDecor: e.plugins.NuagineDecor }); await s.demarrer(); await a.entrer(); await n.entrer(); t('nouvelle version : nouveau pack proposé et bon', a.packLu?.bon && a.packs.at(-1).hash !== h1, a.packLu); e.note(`pack réuni : ${Math.round(ko1 / 1024)} Ko avant, ${Math.round(a.packLu.taille / 1024)} Ko après`); t('pack de 5 Mo au plus', a.packLu.taille <= 5 * 1024 * 1024);
    t('config.yml de la personne gardé', fs.readFileSync(cfg, 'utf8') === reglage, fs.readFileSync(cfg, 'utf8')); t('aube: false respecté', !s.depuis(/Aube rose (active|en place|installée)/i)); e.note('journal du décor : ' + s.lignes.slice(s.debutLignes).filter(l => /\[NuagineDecor\]|[Aa]ube/.test(l)).join(' | '));
    t('aucun fichier en double entre plugins', !s.depuis(/déjà fournis par un autre plugin/)); const x = await menu(a), y = await menu(n); t('avec le pack : menu illustré ; sans : menu classique, boutons présents', x[0] && x[1] && !y[0] && y[1], [x, y]);
    // changer d'avis : refuser puis accepter, accepter puis refuser
    await a.sortir(); await n.sortir(); a.pack = 'refuse'; n.pack = 'accepte'; await a.entrer(); await n.entrer(); const u = await menu(a), v = await menu(n); t('changer d\'avis dans les deux sens : chacun a les bons menus', !u[0] && u[1] && v[0] && v[1], [u, v]);
    // aube remise, puis retour à la version publiée
    await a.sortir(); await n.sortir(); await s.arreter(); fs.writeFileSync(cfg, 'aube: true\n'); await s.demarrer(); const z = s.lignes.slice(s.debutLignes).filter(l => /[Aa]ube/.test(l)); t('aube: true : aube active, démarrage sans erreur', z.length, z); s.installer({ NuagineDecor: P.NuagineDecor }); await s.redemarrer(); a.pack = 'accepte'; await a.entrer(); t('retour arrière : l\'ancien pack revient', a.packLu?.bon && a.packs.at(-1).hash === h1, a.packLu);
  }
};
