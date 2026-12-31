// 20 joueurs sur la même île avec l'ambiance la plus chargée : temps d'un tour de serveur (50 ms au plus) avec et sans.
const {W,con,log,until,bot,T,fin,ouvre,clic,S}=require('../../vie/tests/outils');
const mspt=async()=>{const k=log().length;con('mspt');await until(()=>/avg\/min\/max[\s\S]*\n[^\n]*\d/.test(log().slice(k)),3000);await W(300);const l=log().slice(k).replace(/\x1b\[[0-9;]*m/g,'');return l.split('\n').filter(x=>/\d+\.\d+\/\d/.test(x)).join(' ')};
(async()=>{const x=Date.now()%1e4,N=k=>'Fo'+k+'x'+x;const l=[];for(let k=0;k<20;k++){l.push(await bot(N(k)));l[k].paq=0;l[k]._client.on('world_particles',()=>l[k].paq++)}
const A=l[0],loin=b=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200;A.chat('/ile creer cerisier');await until(()=>loin(A),12000);await W(1500);A.chat('/ile ouvrir');await W(300);
for(const b of l.slice(1)){b.chat('/ile visiter '+N(0));await W(150)}await until(()=>l.every(loin),15000);T('20 joueurs sur l\'île',l.every(loin),l.filter(loin).length);
await W(12000);const sans=await mspt();con(`essaideb ${N(0)} aube`);await W(400);
let w=await ouvre(A,'/ile ambiance');w=await clic(A,S(5,4));await W(1500);for(const b of l)b.paq=0;await W(12000);
const avec=await mspt(),p=l.map(b=>b.paq/12);console.log('sans :',sans,'\navec :',avec,'\nenvois par joueur et par seconde :',Math.round(Math.min(...p)),'à',Math.round(Math.max(...p)));T('tous reçoivent les effets',Math.min(...p)>10);T('peu d\'envois',Math.max(...p)<=60);fin()})();
