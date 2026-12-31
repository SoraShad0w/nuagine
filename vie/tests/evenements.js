const {W,con,log,until,bot,lu,T,fin,ouvre,S,lire,solde,compte}=require('./outils');
(async()=>{const x=Date.now()%1e5,NA='Eva'+x,NB='Evb'+x;const [A,B]=await Promise.all([bot(NA),bot(NB)]);await W(1500);
A.chat('/evenement');T('prochains événements',await lu(A,'Prochains événements')&&await until(()=>A.dit.some(m=>/ (\d+h\d*)$/.test(m))),A.dit.join('|'));
A.chat('/evenement lancer pluie');await W(500);T('lancer refusé aux joueurs',!A.dit.some(m=>m.includes("C'est lancé")));
// pluie : A court d'une fleur à l'autre
con('execute in minecraft:nuagine_iles run kill @e[type=item,x=0,y=100,z=12,distance=..60]');await W(500);
const a=await solde(A);con('evenement lancer pluie 1');T('annonce',await lu(A,'Pluie de pétales pendant 1 min'));con('evenement lancer bois');T('un seul à la fois',await until(()=>/déjà en cours/.test(log())));
let total=0;for(const d=Date.now();Date.now()-d<22000;){const f=Object.values(A.entities).filter(e=>e.name==='item').sort((p,q)=>p.position.distanceTo(A.entity.position)-q.position.distanceTo(A.entity.position))[0];if(f){const p=f.position;con(`execute in minecraft:nuagine_iles run tp ${NA} ${p.x.toFixed(2)} ${p.y.toFixed(2)} ${p.z.toFixed(2)}`)}await W(250)}
T('fleurs pas dans l\'inventaire',compte(A,'pink_petals')===0);con('evenement arreter');T('fin de la pluie',await lu(A,'Tu as ramassé'),A.dit.slice(-4).join('|'));const g=await solde(A)-a;T('gain plafonné',g>0&&g<=100&&g%5===0,g);await W(300);T('fleurs effacées',!Object.values(A.entities).some(e=>e.name==='item'));
// concours : les deux joueurs coupent des bûches sur leur île
for(const b of [A,B])b.chat('/ile creer cerisier');await Promise.all([A,B].map(b=>until(()=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200,12000)));await W(1500);
con('scoreboard objectives remove bois');con('scoreboard objectives add bois minecraft.mined:minecraft.oak_log');con('evenement lancer bois 3');await lu(A,'Concours de bûcherons');
const casses=async b=>{const l=()=>b.dit.filter(m=>m.startsWith('CASSE ')),n=l().length;con(`tellraw ${b.username} ["CASSE ",{"score":{"name":"${b.username}","objective":"bois"}}]`);await until(()=>l().length>n,2000);return +(l().at(-1)?.slice(6)||0)};
const coupe=async(b,n)=>{const p=b.entity.position.floored(),q=p.offset(0,0,2);con(`item replace entity ${b.username} weapon.mainhand with golden_axe[unbreakable={}]`);con(`effect give ${b.username} haste 200 9 true`);await W(300);
 let k=0;for(;k<n+15&&(k<n||await casses(b)<n);k++){con(`execute in minecraft:nuagine_iles run setblock ${q.x} ${q.y} ${q.z} oak_log`);await until(()=>b.blockAt(q)?.name==='oak_log',1500);await b.dig(b.blockAt(q),true).catch(()=>{})}console.log('      ',b.username,k,'essais,',await casses(b),'cassées')};
await Promise.all([coupe(A,44),coupe(B,41)]);T('seuil atteint',await lu(A,'Participation validée')&&await lu(B,'Participation validée'));
await W(500);const na=await casses(A);const sa=await solde(A),sb=await solde(B);     // mesuré ici : couper du bois rapporte aussi par les quêtes et les métiers
A.dit=[];con('evenement arreter');T('résultat',await lu(A,`N° 1  ${NA}`),A.dit.join('|'));T('toutes les bûches comptées',A.dit.some(m=>m.includes(`${NA}, ${na} bûche`)),na+' '+A.dit.join('|'));T('premier payé',await lu(A,'Tu gagnes')&&await solde(A)===sa+300,await solde(A)-sa);T('dernier : participation seulement',await solde(B)===sb+75,await solde(B)-sb);
T('aucune erreur au journal',!/Could not pass|Exception/.test(log()));fin()})();
