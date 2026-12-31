const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Deux joueurs : visite, droits, équipe, départs', besoin: ['Nuagine'],
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), a = await e.robot(s, 'Chef'), b = await e.robot(s, 'Ami'), i = await e.ile(s, a), h = a.pos.floored(), sol = h.offset(1, -1, -1), coffre = a.trouver('chest').position;
    t('île fermée : visite refusée', await b.demander('/ile visiter Chef', 'fermée')); await a.demander('/ile ouvrir', 'ouverte');
    for (const [n, x] of [['oak_door[half=lower]', 0], ['lever[face=floor]', 1]]) s.dire(`execute in minecraft:nuagine_iles run setblock ${h.x - x} ${h.y} ${h.z - 2} ${n}`); s.dire(`execute in minecraft:nuagine_iles run setblock ${h.x} ${h.y + 1} ${h.z - 2} oak_door[half=upper]`);
    await b.ouvrir('/menu'); await b.cliquer('Visites'); await b.appuyer('Île de Chef'); t('île ouverte : visite depuis le menu', await attendre(() => b.surIle(i), 8000), b.pos); await attendre(() => b.trouver('chest'), 8000);
    const utiliser = async p => { const k = b.bloc(p), av = JSON.stringify(k.getProperties()); await b.b.lookAt(p.offset(.5, .5, .5), true); await b.b.activateBlock(k).catch(() => {}); await W(500); return JSON.stringify(b.bloc(p).getProperties()) !== av; }, porte = h.offset(0, 0, -2), levier = h.offset(-1, 0, -2);
    t('un visiteur ne casse rien', !await b.casser(sol, 3000)); t('n\'ouvre pas les coffres', !await b.coffre(coffre)); t('ouvre les portes (permis au départ)', await utiliser(porte)); t('utilise les leviers (permis au départ)', await utiliser(levier));
    await b.recevoir('dirt', 4); await b.tenir('dirt'); await b.b.placeBlock(b.bloc(sol), new (require('vec3').Vec3)(0, 1, 0)).catch(() => {}); await W(500); t('un visiteur ne pose rien', a.bloc(sol.offset(0, 1, 0)).name !== 'dirt' && b.compte('dirt') === 4, b.compte('dirt'));
    await a.ouvrir('/menu'); await a.cliquer('Mon île'); await a.cliquer('Droits'); await a.cliquer('Ouvrir les portes'); await a.cliquer('Ouvrir les coffres'); await a.fermer(); await W(300);
    t('droit retiré : portes', !await utiliser(porte)); let c = await b.coffre(coffre); t('droit donné : coffres', c); await c?.close();
    t('invitation refusée à un non-chef', await b.demander('/ile inviter Chef', 'Seul le chef')); await a.demander('/ile inviter Ami', 'Invitation'); await b.demander('/ile accepter Chef', 'rejoint'); await attendre(() => b.surIle(i), 6000); await W(3500);
    t('un membre casse', await b.casser(sol)); t('un membre ne ferme pas l\'île', await b.demander('/ile fermer', 'Seul le chef')); t('pas de deuxième île', await b.demander('/ile creer dune', 'déjà une île'));
    t('retiré de l\'équipe', await a.demander('/ile retirer Ami', 'ne fait plus partie') && await attendre(() => b.auSpawn(), 4000)); await a.demander('/ile ouvrir', 'ouverte'); await b.dire('/ile visiter Chef'); await attendre(() => b.surIle(i), 8000); await W(500); t('puis redevenu simple visiteur', !await b.casser(h.offset(0, -1, 1), 3000));
    t('banni : renvoyé au spawn', await a.demander('/ile bannir Ami', 'ne peut plus venir') && await attendre(() => b.auSpawn(), 4000)); t('banni : visite refusée', await b.demander('/ile visiter Chef', 'fermée')); t('débanni', await a.demander('/ile debannir Ami', 'peut revenir'));
    // un membre absent pendant la suppression
    await a.demander('/ile inviter Ami', 'Invitation'); await b.demander('/ile accepter Chef', 'rejoint'); await W(300); await b.recevoir('diamond', 3); await b.sortir(); await a.recevoir('diamond', 3);
    await a.ouvrir('/ile supprimer'); await a.appuyer('Confirmer'); t('le chef efface l\'île', await a.lu('effacée')); await W(500); t('son inventaire est vidé, il est au spawn', !a.objets().length && a.auSpawn(), a.objets().map(x => x.name)); t('recréer demande d\'attendre', await a.demander('/ile creer dune', 'Tu pourras créer'));
    await s.redemarrer(); await b.entrer(); await W(500); t('le membre absent est vidé à son retour, même après un redémarrage', !b.objets().length, b.objets().map(x => x.name)); t('et peut créer la sienne', await e.ile(s, b, 'givre'));
  }
};
