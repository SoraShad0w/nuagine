const {W,con,log,until,bot,lu,T,fin,ouvre,S,lire,solde,compte}=require('./outils');
(async()=>{const x=Date.now()%1e5,NA='Eva'+x,NB='Evb'+x;const [A,B]=await Promise.all([bot(NA),bot(NB)]);await W(1500);
A.chat('/evenement');T('prochains événements',await lu(A,'Prochains événements')&&await until(()=>A.dit.some(m=>/ (\d+h\d*)$/.test(m))),A.dit.join('|'));
A.chat('/evenement lancer pluie');await W(500);T('lancer refusé aux joueurs',!A.dit.some(m=>m.includes("C'est lancé")));
// pluie : A court d'une fleur à l'autre
con('execute in minecraft:nuagine_iles run kill @e[type=item,x=0,y=100,z=12,distance=..60]');await W(500);
const a=await solde(A);con('evenement lancer pluie 1');T('annonce',await lu(A,'Pluie de pétales pendant 1 min'));con('evenement lancer bois');T('un seul à la fois',await until(()=>/déjà en cours/.test(log())));
let total=0;for(const d=Date.now();Date.now()-d<22000;){const f=Object.values(A.entities).filter(e=>e.name==='item').sort((p,q)=>p.position.distanceTo(A.entity.position)-q.position.distanceTo(A.entity.position))[0];if(f){const p=f.position;con(`execute in minecraft:nuagine_iles run tp ${NA} ${p.x.toFixed(2)} ${p.y.toFixed(2)} ${p.z.toFixed(2)}`)}await W(250)}
T('fleurs pas dans l\'inventaire',compte(A,'pink_petals')===0);con('evenement arreter');T('fin de la pluie',await lu(A,'Tu as ramassé'),A.dit.slice(-4).join('|'));const g=await solde(A)-a;T('gain plafonné',g>0&&g<=100&&g%5===0,g);await W(300);T('fleurs effacées',!Object.values(A.entities).some(e=>e.name==='item'));
T('aucune erreur au journal',!/Could not pass|Exception/.test(log()));fin()})();
