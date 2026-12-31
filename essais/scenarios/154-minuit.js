// Changement de jour en direct (minuit, heure de Paris) puis pendant un arrêt : limite de vente, quêtes, compteurs. Demande gcc.
const { calme, creer, NEUFS, W, attendre, donnees, vendre, infos, demarrerA } = require('../aide-7c');
/** Secondes à ajouter à l'horloge pour être « avant » secondes avant minuit à Paris. */
const versMinuit = avant => { const [h, m, s] = new Date().toLocaleTimeString('fr-FR', { timeZone: 'Europe/Paris', hour12: false }).split(':').map(Number); return 86400 - (h * 3600 + m * 60 + s) - avant; };
module.exports = {
  titre: 'Passage de minuit : la limite et les quêtes repartent une seule fois', besoin: NEUFS, minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ demarrer: false }), dec = versMinuit(170), fin = Date.now() + 170000; await demarrerA(s, dec); await calme(s);
    const a = await e.robot(s, 'Noctambule'), b = await e.robot(s, 'Absent'); await creer(s, a); s.dire('metiers xp Noctambule mineur 400'); s.dire('metiers xp Absent mineur 400'); await W(500); let v = await vendre(a, 600), w = await vendre(b, 600); t('avant minuit : 21 200', v.recu === 21200 && w.recu === 21200, [v, w]); await b.sortir(); s.dire('metiers xp Noctambule mineur 500'); await W(300);
    const Q = () => Object.values(donnees(s, 'NuagineQuetes')).map(f => f.jour); await a.ouvrir('/quetes'); await a.fermer(); await a.sortir(); await W(500); const jour1 = Q()[0], q1 = donnees(s, 'NuagineQuetes'); await a.entrer(); s.dire('clear Noctambule'); await W(3500); s.dire('clear Noctambule'); await W(300); await a.recevoir('diamond', 100); await a.ouvrir('/vendre'); const avant = infos(a, 'Tout vendre'); e.note(`encore ${Math.round((fin - Date.now()) / 1000)} s avant minuit ; menu : ${avant}`);
    // le menu reste ouvert pendant que le jour change
    if (Date.now() > fin - 1000) throw Error('trop lent pour passer minuit en direct'); await W(fin - Date.now() + 1500); const n = s.lignes.length; await a.appuyer('Tout vendre'); await W(500); const l = s.depuis(/Vente : Noctambule/, n); t('menu ouvert avant minuit, clic après : prix du nouveau jour (4 000)', /\} \+4000,/.test(l || ''), l); await a.fermer();
    s.dire('metiers xp Noctambule mineur 400'); await W(500); v = await vendre(a, 450); t('le compteur du nouveau jour part bien de zéro puis continue (4 000 + 18 000 : 16 000 + 600)', v.recu === 16600, v); await a.ouvrir('/quetes'); await a.fermer(); await a.sortir(); await W(500); t('les quêtes changent de jour', Q().some(j => j > jour1), Q());
    // un joueur absent au passage de minuit, avec un redémarrage entre les deux
    await s.arreter(); await demarrerA(s, dec); await b.entrer(); w = await vendre(b, 100); t('absent à minuit et serveur redémarré : prix normal', w.recu === 4000, w); a.sorti = true; await a.entrer(); v = await vendre(a, 10); t('redémarrer après minuit ne redonne pas la première tranche', v.recu === 120, v);
    // l'horloge recule (serveur mal réglé) : ni erreur ni blocage
    await a.sortir(); await b.sortir(); await s.arreter(); await demarrerA(s, dec - 86400); await a.entrer(); v = await vendre(a, 10); e.note('horloge revenue la veille : 10 diamants donnent ' + v.recu); t('horloge qui recule : la vente marche encore', v.recu > 0, v);
  }
};
