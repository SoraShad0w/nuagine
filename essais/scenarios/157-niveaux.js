// Niveau de l'île : comparé à un calcul fait à part à partir des blocs posés.
const { calme, creer, NEUFS, ILES, W, attendre, donnees, recompter, inviter, infos } = require('../aide-7c');
const seuil = n => Math.round(40 * Math.pow(n, 1.6)), niveau = p => { let n = 0; while (seuil(n + 1) <= p) n++; return n; };
module.exports = {
  titre: 'Niveau de l\'île : points exacts, bords, plafond, classement', besoin: NEUFS, minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), _ = await calme(s), a = await e.robot(s, 'Batisseur'), b = await e.robot(s, 'Voisine'), i = await creer(s, a), j = await creer(s, b); let n = await recompter(s, a); const depart = n.points; e.note(`île neuve : ${depart} points, ${n.message}`); t('île neuve au niveau 0', s.ile('Batisseur').niveau === 0);
    n = await recompter(s, a); t('30 secondes entre deux calculs', /Attends encore/.test(n.message || ''), n.message); let quand = Date.now(); const encore = async () => { await W(Math.max(0, quand + 30500 - Date.now())); quand = Date.now(); return recompter(s, a); }, F = c => s.dire(`${ILES}${c}`);
    for (const [x, z] of [[i.x - 50, i.z], [i.x + 48, i.z], [i.x, i.z - 50], [i.x, i.z + 48]]) F(`forceload add ${x} ${z} ${x + 3} ${z + 3}`); await W(1000);
    // bords : x de -50 à +49 compris
    F(`setblock ${i.x - 50} 90 ${i.z} diamond_block`); F(`setblock ${i.x + 49} 90 ${i.z} diamond_block`); F(`setblock ${i.x} 90 ${i.z - 50} diamond_block`); F(`setblock ${i.x} 90 ${i.z + 49} diamond_block`); F(`setblock ${i.x - 51} 90 ${i.z} beacon`); F(`setblock ${i.x + 50} 90 ${i.z} beacon`); F(`setblock ${i.x} 90 ${i.z + 50} beacon`); F(`setblock ${i.x} 90 ${i.z - 51} beacon`);
    F(`fill ${i.x - 10} 80 ${i.z - 10} ${i.x + 10} 84 ${i.z + 9} hay_block`); F(`fill ${i.x - 10} -64 ${i.z} ${i.x - 1} -64 ${i.z} gold_block`); F(`fill ${i.x - 10} 319 ${i.z} ${i.x - 1} 319 ${i.z} iron_block`); F(`fill ${i.x} 70 ${i.z} ${i.x + 9} 70 ${i.z} diamond_ore`); F(`fill ${i.x} 71 ${i.z} ${i.x + 9} 71 ${i.z} glass`); await W(1000);
    n = await encore(); const prevu = depart + 4 * 400 + 2000 * 6 + 600 + 400; t('points exacts : bords, plafond de 2 000, haut et bas du monde, minerais et verre à 0', n.points === prevu, [n.points, prevu, n.blocs]); t('niveau juste, enregistré sur l\'île', s.ile('Batisseur').niveau === niveau(prevu), [s.ile('Batisseur').niveau, niveau(prevu)]); await a.ouvrir('/ile niveau'); t('le menu dit que le foin est plafonné', /ne comptent plus/.test(infos(a, 'hay_block')), infos(a, 'hay_block')); await a.fermer();
    await b.ouvrir('/classement'); t('le classement montre l\'île', b.boutons().some(x => /N° 1 : île de Batisseur/.test(x)), b.boutons()); await b.fermer();
    // blocs retirés : le niveau redescend, sans quoi on les prêterait d'île en île
    F(`fill ${i.x - 10} 80 ${i.z - 10} ${i.x + 10} 84 ${i.z + 9} air`); await W(500); n = await encore(); t('blocs retirés : points et niveau redescendent', n.points === prevu - 12000 && s.ile('Batisseur').niveau === niveau(prevu - 12000), [n.points, s.ile('Batisseur').niveau]);
    // calcul lancé puis île supprimée
    F(`forceload remove all`); await b.ouvrir('/ile niveau'); b.clicBrut(b.case('Calculer le niveau')); await W(60); s.dire('nuagine supprimer Voisine confirmer'); await W(3000); t('île supprimée pendant le calcul : aucune trace', !donnees(s, 'NuagineNiveaux')[j.id]); await a.sortir(); await s.redemarrer(); await a.entrer(); await a.ouvrir('/classement'); t('classement gardé après redémarrage, sans l\'île supprimée', a.boutons().some(x => /île de Batisseur/.test(x)) && !a.boutons().some(x => /Voisine/.test(x)), a.boutons());
  }
};
