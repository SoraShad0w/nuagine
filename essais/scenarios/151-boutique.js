// Remplacement de boutique.yml : fichier d'origine, fichier modifié à la main, fin de ligne Windows, fichier absent, fichier de la nouvelle version.
const fs = require('fs'), { ancien } = require('../banc/plugins'), { calme, NEUFS, W, attendre, jarre, vendre, infos } = require('../aide-7c');
module.exports = {
  titre: 'boutique.yml remplacé seulement s\'il est d\'origine', besoin: NEUFS, minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ demarrer: false }), f = s.fichier('plugins', 'Nuagine', 'boutique.yml'), g = s.fichier('plugins', 'Nuagine', 'boutique-ancien.yml'), vieux = jarre(ancien('Nuagine', '0.5.0').jar, 'boutique.yml'), neuf = jarre(e.plugins.Nuagine.jar, 'boutique.yml'), lire = x => fs.existsSync(x) ? fs.readFileSync(x, 'utf8') : null;
    const cas = async (nom, avant, juger) => { fs.rmSync(g, { force: true }); if (avant === null) fs.rmSync(f, { force: true }); else fs.writeFileSync(f, avant); await s.demarrer(); await attendre(() => s.depuis(/Tout est à jour|Done/), 5000); t(nom, juger(), [lire(f)?.length, lire(g)?.length]); t(nom + ' : aucune ligne ignorée, aucune vente retirée', !s.depuis(/boutique\.yml(, ligne ignorée| : \w+ se fabrique)/), s.lignes.slice(s.debutLignes).filter(l => /ligne ignorée|se fabrique/.test(l)).slice(0, 5)); };
    await cas('fichier d\'origine : remplacé, copie gardée', vieux, () => lire(f) === neuf && lire(g) === vieux); await calme(s); await s.arreter();
    const main = vieux.replace('DIAMOND ', 'DIAMOND ').replace(/DIRT 8 1/, 'DIRT 9 2'); if (main === vieux) throw Error('modification sans effet');
    fs.rmSync(g, { force: true }); fs.writeFileSync(f, main); await s.demarrer(); t('fichier modifié à la main : gardé tel quel, sans copie', lire(f) === main && lire(g) === null);
    t('l\'œuf de villageois n\'est plus en vente', !/VILLAGER_SPAWN_EGG/.test(neuf)); const a = await e.robot(s, 'Marchand'); const v = await vendre(a, 10, 'dirt'); t('ses prix servent vraiment (terre à 2)', v.recu === 20 && v.dit === 20, v);
    // les prix changent pendant que le menu est ouvert
    await a.recevoir('dirt', 10); await a.ouvrir('/vendre'); fs.writeFileSync(f, main.replace('DIRT 9 2', 'DIRT 9 0')); await s.demander('nuagine recharger', /rechargée/); const n = s.lignes.length; await a.appuyer('Tout vendre'); await W(400); t('prix retiré menu ouvert : rien n\'est vendu ni perdu', a.compte('dirt') === 10 && !s.depuis(/Vente : /, n), a.compte('dirt')); await a.sortir(); await s.arreter();
    await cas('fichier absent : le nouveau est posé', null, () => lire(f) === neuf && lire(g) === null); await s.arreter();
    fs.writeFileSync(f, vieux.replace(/\n/g, '\r\n')); await s.demarrer(); e.note('fichier d\'origine avec des fins de ligne Windows : ' + (lire(f) === neuf ? 'remplacé' : 'traité comme modifié à la main, donc gardé'));
  }
};
