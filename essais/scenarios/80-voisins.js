const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Un plugin voisin absent', besoin: ['Nuagine'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), { Nuagine, ...autres } = e.plugins;
    const essayer = async (nom, plugins) => {
      const s = await e.serveur({ plugins }), r = await e.robot(s, 'Seul' + e.serveurs.length); t(`${nom} : le joueur entre au spawn`, r.auSpawn()); await r.ouvrir('/menu'); t(`${nom} : le menu s'ouvre`, r.case('Boutique') >= 0, r.boutons()); await r.fermer(); t(`${nom} : l'île pousse`, await e.ile(s, r)); return { s, r };
    };
    const { s, r } = await essayer('Nuagine seul', { Nuagine });
    if (autres.NuagineEquilibre) {
      const villageois = async (s, r) => { s.dire(`execute as ${r.nom} at @s run summon villager ~ ~ ~-1 {NoAI:1b,VillagerData:{profession:"minecraft:farmer",level:2,type:"minecraft:plains"},Offers:{Recipes:[{buy:{id:"minecraft:dirt",count:1},sell:{id:"minecraft:emerald",count:1}}]}}`); const v = await attendre(() => Object.values(r.b.entities).find(x => x.name === 'villager'), 4000); if (!v) throw Error('pas de villageois'); const w = new Promise(ok => { r.b.once('windowOpen', () => ok(true)); setTimeout(() => ok(false), 2000); }); await r.b.lookAt(v.position.offset(0, 1.4, 0), true); r.b.activateEntity(v); const o = await w; await r.fermer(); return o; };
      t('témoin : sans NuagineEquilibre, un villageois ouvre ses échanges', await villageois(s, r)); await s.arreter(); const q = await essayer('sans NuagineSpawn', { Nuagine, NuagineEquilibre: autres.NuagineEquilibre }); t('avec NuagineEquilibre, il refuse', !await villageois(q.s, q.r) && q.r.barre.some(m => m.includes('désactivés'))); await q.s.arreter();
    } else await s.arreter();
    // les voisins sans Nuagine : Paper peut refuser de les charger, mais le serveur doit tenir
    if (Object.keys(autres).length) { const z = await e.serveur({ plugins: autres, demarrer: false }); z.tolere.push(/Could not load|Unknown.*dependency|UnknownDependencyException|missing.*depend/i); await z.demarrer(); t('les voisins sans Nuagine : le serveur démarre', z.proc); }
  }
};
