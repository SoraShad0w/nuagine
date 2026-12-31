// Limite de vente liée à l'activité du jour : 4 000 au prix normal sans 400 points de métier, 20 000 avec ; message unique ; équipe ; reconnexion ; Métiers absent.
const { calme, creer, NEUFS, W, attendre, vendre, vider, infos, inviter, donnees } = require('../aide-7c');
module.exports = {
  titre: 'Limite de vente et activité du jour', besoin: NEUFS, minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await calme(s); const [a, b, c] = [await e.robot(s, 'Repos'), await e.robot(s, 'Actif'), await e.robot(s, 'Seuil')]; await creer(s, a); await creer(s, c);
    const V = async (r, n, attendu, nom) => { const v = await vendre(r, n); t(`${nom} : ${attendu}`, v.recu === attendu && v.dit === attendu, v); return v; }, BRAVO = r => r.dit.filter(m => /bien travaillé/.test(m)).length;
    await V(a, 99, 3960, 'sans jouer, sous 4 000'); await V(a, 2, 40 + 12, 'à cheval sur 4 000'); await a.recevoir('diamond', 1); await a.ouvrir('/vendre'); let m = infos(a, 'Tout vendre'); t('le menu explique quoi faire', /Gagne 400 points de métier/.test(m), m); await a.fermer(); await V(a, 49, 588, 'deuxième tranche'); await V(a, 10, 40, 'dernière tranche');
    s.dire('metiers xp Repos mineur 399'); await W(2500); t('à 399 points : pas de message', !BRAVO(a)); await V(a, 10, 40, 'à 399 points, encore réduit'); s.dire('metiers xp Repos mineur 1'); t('à 400 points : le message arrive', await attendre(() => BRAVO(a) === 1, 70000)); e.note(a.dit.find(x => /bien travaillé/.test(x)) || '');
    // déjà vendu : 3 960 + 80 + 1 960 + 400 + 400 = 6 800
    await V(a, 330, 13200, 'tranche rouverte jusqu\'à 20 000 en tout'); await V(a, 10, 120, 'puis 30 %'); await vider(a); await a.ouvrir('/vendre'); m = infos(a, 'Tout vendre'); t('le menu ne promet plus rien', !/Gagne \d+ point/.test(m) && /30 %/.test(m), m); await a.fermer();
    await a.sortir(); await a.entrer(); s.dire('metiers xp Repos mineur 5'); await W(5000); t('le message ne revient pas', BRAVO(a) === 1, BRAVO(a));
    // équipe : le coéquipier qui joue ne donne pas la tranche aux autres
    await inviter(c, b); s.dire('metiers xp Actif mineur 400'); await W(500); await V(c, 101, 4012, 'coéquipier actif : celui qui n\'a pas joué reste à 4 000'); await V(b, 100, 4000, 'le coéquipier actif vend encore au prix normal');
    // menu ouvert pendant que le seuil est franchi : jamais moins que ce qui est annoncé
    await vider(c); await c.recevoir('diamond', 10); await c.ouvrir('/vendre'); const dit = +(infos(c, 'Tout vendre').match(/Tu gagnes : ([\d ]+)/)?.[1].replace(/ /g, '')); s.dire('metiers xp Seuil mineur 400'); await W(400); const n = s.lignes.length; await c.appuyer('Tout vendre'); const l = await attendre(() => s.depuis(/Vente : Seuil /, n), 4000); await c.fermer(); t('seuil franchi menu ouvert : payé au moins le prix annoncé', +(l?.match(/\} \+(\d+)/)?.[1]) >= dit, [dit, l]);
    // redémarrage : l'activité et le compteur sont gardés
    await W(12000); await a.sortir(); await b.sortir(); await c.sortir(); await s.redemarrer(); await a.entrer(); await V(a, 10, 120, 'après redémarrage : même tranche'); await a.sortir(); await s.arreter();
    // sans NuagineMetiers : personne ne peut gagner de points, donc 20 000
    const { NuagineMetiers, ...reste } = e.plugins, z = await e.serveur({ plugins: reste }); await calme(z); const d = await e.robot(z, 'Sans'); await V(d, 501, 20012, 'sans NuagineMetiers : 20 000');
  }
};
