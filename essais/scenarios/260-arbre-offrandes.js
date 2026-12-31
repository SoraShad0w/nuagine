// Arbre-cœur : ce qui est offert compte une fois, ou revient au sac. Compté par le serveur, le menu ouvert fausse le compte du robot.
const { W, attendre } = require('../banc/outils'), { chezSoi, I } = require('../aide/objets'), { Robot } = require('../banc/robot');
module.exports = {
  titre: 'Arbre-cœur : offrandes, croissance, coupures, visiteurs', besoin: ['Nuagine', 'NuagineArbre'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), [a, o] = await chezSoi(e, s, 'Jardin'), b = await e.robot(s, 'Voisin'), id = () => s.ile('Jardin').id;
    const sac = async (r, q) => { const l = await s.demander(`clear ${r.nom} ${q} 0`, /Found (\d+) matching|No items were found/); return +(l?.match(/Found (\d+)/)?.[1] || 0); }, base = k => JSON.parse(s.sql("SELECT json FROM donnees WHERE espace='NuagineArbre' AND cle=?", k)[0]?.json || 'null');
    const don = q => { const d = base('don/' + id()), ar = base('' + id()); return d && d.tour === (ar?.tour || 0) ? d.n[q] || 0 : 0; }, age = () => base('' + id())?.age, ligne = re => (a.menu?.cases || []).findIndex(i => i && re.test(Robot.nomDe(i) + ' ' + Robot.lignesDe(i).join(' ')));
    const envies = async (r = a) => { await r.fermer(); await r.ouvrir('/ile arbre'); await r.cliquer('Ses envies'); }, viser = (r, re) => r.menu.cases.findIndex(i => i && re.test(Robot.lignesDe(i).join(' '))), offrir = async (re, n = 1, r = a) => { await envies(r); const k = viser(r, re); if (k < 0) return false; for (let x = 0; x < n; x++) r.clicBrut(k); await W(700); return true; };
    const revenir = async () => { await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(4500); await o.ici(); };
    // planter
    await a.ouvrir('/ile arbre'); await a.appuyer('Planter la graine'); await a.b.look(-Math.PI / 2, -.35, true); await W(900); a.b.swingArm('right'); t('arbre planté, âge 1', await a.lu('est planté', 6000) && await attendre(() => age() === 1, 3000), a.barre.slice(-1));
    const blocs = async () => Object.values(a.b.entities).filter(x => x.name === 'item_display' && x.position.distanceTo(a.pos) < 60).length; await W(1500); const n1 = await blocs(); e.note(`${n1} pièces affichées`);
    await a.demander('/ile inviter Voisin', 'Invitation'); await b.demander('/ile accepter Jardin', 'rejoint'); await W(4500);
    // dons : rafale, deux membres ensemble, objet à part
    await o.vider(); s.dire('give Jardin coal 40'); s.dire('give Jardin coal[custom_name="Relique"] 5'); await W(500); await offrir(/charbons/, 8); t('rafale : 32 charbons pris, la relique gardée', await sac(a, 'coal') === 13, await sac(a, 'coal'));
    s.dire('clear Voisin'); s.dire('give Jardin oak_log 30'); s.dire('give Voisin oak_log 30'); await W(500); await envies(a); await envies(b); const [ka, kb] = [viser(a, /bûches/), viser(b, /bûches/)]; for (let k = 0; k < 4; k++) { a.clicBrut(ka); b.clicBrut(kb); } await W(1200); const l = await sac(a, 'oak_log') + await sac(b, 'oak_log'); t('deux membres ensemble : 32 bûches en tout', l === 28, l);
    // coupure juste après un don, puis bien après
    s.dire('clear Jardin'); s.dire('give Jardin wheat 32'); s.dire('save-all flush'); await W(14000); await offrir(/blés/); await s.tuer(); a.sorti = true; await revenir(); let x = [await sac(a, 'wheat'), don('WHEAT')]; t('coupure juste après un don : offert ou rendu, jamais les deux ni perdu', x[0] + x[1] === 32, x);
    if (!x[1]) await offrir(/blés/); await W(14000); await s.tuer(); a.sorti = true; await revenir(); x = [await sac(a, 'wheat'), don('WHEAT'), don('COAL'), don('LOGS')]; t('coupure dix secondes après : tous les dons gardés', x.join() === '0,32,32,32', x);
    // grandir : une fois, même en rafale ; coupure pendant l'animation
    await b.entrer(); await envies(); const g = a.case('Faire grandir'); t('trois envies : le bouton attend', g >= 0, a.boutons()); for (let k = 0; k < 6; k++) a.clicBrut(g); await W(1200); await s.tuer(); a.sorti = true; await revenir(); t('coupure pendant l\'animation : âge 2, pas 1 ni 3', age() === 2, age()); await envies(); t('les anciens dons ne comptent plus', don('COAL') === 0 && ligne(/ 0 sur 64/) >= 0, don('COAL')); await a.fermer();
    // menu resté ouvert par un membre qu'on retire
    await b.entrer(); await b.dire('/ile'); await W(4500); s.dire('clear Voisin'); s.dire('give Voisin coal 64'); await W(300); await envies(b); const kc = viser(b, /charbons/); await a.demander('/ile retirer Voisin', 'ne fait plus partie'); b.clicBrut(kc); await W(1000); t('membre retiré, menu encore ouvert : son don est refusé', await sac(b, 'coal') + don('COAL') === 64 && don('COAL') === 0, [await sac(b, 'coal'), don('COAL')]);
    // arrêt normal au moment du don
    s.dire('clear Jardin'); s.dire('give Jardin iron_ingot 64'); await W(400); await envies(); const kf = viser(a, /fer/); a.clicBrut(kf); await W(60); s.dire('stop'); await s.fin; a.sorti = true; await revenir(); x = [await sac(a, 'iron_ingot'), don('IRON_INGOT')]; t('arrêt normal pendant un don : compte exact', x[0] + x[1] === 64, x);
    // rien en double à l'écran, puis île effacée
    await W(3000); const n2 = await blocs(); t('après trois coupures : pas d\'arbre en double', n1 > 0 && n2 > 0 && n2 === n1 + 1, [n1, n2]); await a.ouvrir('/ile supprimer'); await a.appuyer('Confirmer'); await a.lu('effacée'); await W(12000); t('île effacée : plus aucune ligne de l\'arbre', !s.sql("SELECT cle FROM donnees WHERE espace='NuagineArbre'").length, s.sql("SELECT cle FROM donnees WHERE espace='NuagineArbre'"));
  }
};
