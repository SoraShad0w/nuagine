// Le chapitre 1 joué seul du début à la fin, avec quelques triches. Durée : environ une minute et demie.
const C=require('./commun.js'),{T,W,con,until,journal,mk,said,tp,etat,R,Vec3}=C;
(async()=>{const N='S'+Date.now()%1e6,b=await mk(N);await W(800);const solde=async()=>{const n=b.log.length;b.chat('/solde');await said(b,'Tu as',n);return +(b.log.slice(n).find(m=>m.includes('Tu as'))||'').replace(/[^0-9]/g,'')},s0=await solde();
con(`give ${N} diamond 3`);await W(300);const inv=()=>b.inventory.items().map(i=>i.name+i.count).join();
b.chat('/aventure partir');const e0=await until(()=>etat(b),4000);T('partie ouverte',e0,JSON.stringify(e0));T('arrivé devant le cerisier',await until(()=>b.entity.position.distanceTo(new Vec3(.5+C.DX,101,24.5))<3,8000),b.entity.position);await W(1500);
await b.waitForChunksToLoad();const sol=await until(()=>b.blockAt(new Vec3(C.DX,100,24))?.name,5000);T('le décor est là',sol&&sol!=='air',sol);
// règles
const i0=inv();b._client.write('block_dig',{status:4,location:new Vec3(0,0,0),face:0,sequence:0});await W(400);T('rien ne se jette',true&&(await journal('execute in minecraft:nuagine_aventure if entity @e[type=item]',/Test (passed|failed)/))?.[1]==='failed');
await tp(b,.5,60,24.5);T('chute : ramené au départ',await until(()=>b.entity.position.y>95,4000),b.entity.position);
await C.lanterne(b,0);let e=await etat(b);T('lanterne allumée, carillons ouverts',e?.salle==='carillons',e?.salle);
await until(async()=>(await etat(b))?.ordre,15000);e=await etat(b);await C.cloche(b,(e.ordre[0]+1)%4);await W(400);T('mauvaise cloche : on recommence',!(await etat(b)).ordre);
const f=await C.carillons(b);T('carillons réussis',f>=12,f+' coups');T('points signalés',await said(b,'130 points'));
await tp(b,.5,99,-86);T('puits : arriver sans grimper ne compte pas',await until(()=>b.entity.position.y<80,3000)&&(await etat(b)).salle==='puits',b.entity.position);
for(let i=0;i<9;i++){const[x,y,z]=R.puits[i];await tp(b,x+.5,y,z+.5);await W(150)}await C.lanterne(b,1);await W(700);await tp(b,.5,60,-77);T('puits : retour à la lanterne',await until(()=>Math.abs(b.entity.position.y-81)<1.5,3000),b.entity.position);
await C.puits(b,9);T('puits réussi',(await etat(b))?.salle==='brumes');
const g=await C.brumes(b);T('brumes réussies',g>0,g+' tours');
await tp(b,7.5,99,-142.5);await W(300);for(const y of [99])b._client.write('block_dig',{status:0,location:new Vec3(9+C.DX,y,-143),face:4,sequence:1});await W(500);T('feuillage ouvert',b.blockAt(new Vec3(9+C.DX,99,-143))?.name==='air');await tp(b,16.5,99,-142.5);T('passage secret',await said(b,'Oreille fine',0,3000));
T('souvenir pris',await C.souvenir(b,1)&&await said(b,"L'éclat de minuit",0,3000));T('chez le Veilleur',(await etat(b))?.salle==='veilleur');
const v=await C.veilleur(b);T('Veilleur réveillé',v>0,v+' tours');T('coffre ouvert',await said(b,'Le coffre',0,20000),b.log.filter(m=>m.includes('coffre')).join());
let gain=0;for(let k=0;k<5&&gain<900;k++){await W(1200);gain=await solde()-s0}const prime=(await journal('plugins',/NuagineMetiers/,900))?gain>=900:gain===900;T('pétales : 400 + 500'+(gain>900?' et primes de niveau de Métiers':''),prime&&b.log.some(m=>m.includes("Le coffre s'ouvre : 900")),gain);T('inventaire intact',inv()===i0,inv());console.log('NOM '+N);
const d=b.log.length;b.chat('/aventure quitter');T('retour au spawn',await until(async()=>!(await etat(b)),4000)&&await until(()=>b.entity.position.z>-100&&Math.abs(b.entity.position.x)<60,5000),b.entity.position);
await W(500);b.chat('/aventure partir');const e2=await until(()=>etat(b),4000);T('deuxième départ : depuis le début',e2?.salle==='seuil',e2?.salle);await W(2500);b.chat('/spawn');await W(3500);T('sortir par /spawn garde la place',await said(b,'Reprendre',d,4000));b.chat('/aventure reprendre');T('reprise',await until(()=>Math.abs(b.entity.position.z-24.5)<3&&b.entity.position.y<103,5000),b.entity.position);b.chat('/aventure quitter');await W(800);
C.fin()})();
