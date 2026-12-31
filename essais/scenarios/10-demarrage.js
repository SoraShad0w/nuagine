const { attendre } = require('../banc/outils');
module.exports = {
  titre: 'Première installation, puis redémarrage', besoin: ['Nuagine'],
  async jouer(e) {
    const s = await e.serveur(), noms = Object.keys(e.plugins);
    const actifs = async () => { const n = s.lignes.length; s.dire('plugins'); await attendre(() => s.depuis(/Plugins \(\d+\)/, n), 5000); await new Promise(r => setTimeout(r, 400)); const t = s.lignes.slice(n).join(' '); return noms.filter(x => !new RegExp(`\\b${x}\\b`).test(t)); };
    let m = await actifs(); e.T('tous les plugins sont chargés', !m.length, m); e.note(`démarrage en ${Math.round(s.duree / 1000)} s`);
    if (e.plugins.NuagineSpawn) e.T('le grand spawn se pose', await attendre(() => s.depuis(/Grand spawn posé/), 90000));
    const r = await e.robot(s, 'Premier'); e.T('un joueur entre et arrive au spawn', r.auSpawn(), r.pos); await r.sortir();
    await s.redemarrer(); m = await actifs(); e.T('tous les plugins sont chargés après un redémarrage', !m.length, m);
    if (e.plugins.NuagineSpawn) { await new Promise(r => setTimeout(r, 4000)); e.T('le grand spawn n\'est pas reposé', !s.depuis(/Construction du grand spawn/)); }
    await r.entrer(); e.T('le joueur revient', r.auSpawn(), r.pos); e.T('sans message de bienvenue en double', !r.dit.slice(-6).some(m => m.includes('Bienvenue ! Tape')) || r.dit.filter(m => m.includes('Bienvenue ! Tape')).length === 1);
  }
};
