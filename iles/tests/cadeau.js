// Partir pendant l'animation de croissance : le cadeau et l'annonce doivent arriver quand même. Trois joueurs : un reste, un va au spawn, un se déconnecte.
const {W,con,log,until,bot,lu,T,fin,ouvre,clic,lire,S}=require(process.env.OUTILS||'../../vie/tests/outils');
const E='execute in minecraft:nuagine_iles run ',loin=b=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200,x=Date.now()%1e5,rang=(w,re)=>w.slots.slice(0,54).findIndex(i=>re.test(lire(i)));
const ambiance=async b=>{const w=await ouvre(b,'/ile ambiance');const t=w?lire(w.slots[S(1,0)])+lire(w.slots[S(0,1)]):'';if(w)b.closeWindow(w);return /Débloquée/.test(t)&&!/Pas encore/.test(t)};
const grandir=async b=>{b.dit=[];let w=await ouvre(b,'/ile arbre');w=await clic(b,rang(w,/Branche Zone/));await b.clickWindow(rang(w,/Oui|Confirmer/i),0,0).catch(()=>{});return until(()=>new RegExp(`${b.username} : Zone`).test(log()),4000)};
const fois=b=>b.dit.filter(m=>m.includes('Ton arbre a grandi')).length;
(async()=>{const N=['Cr','Cs','Cd'].map(n=>n+x),l=[];for(const n of N)l.push(await bot(n));await W(1000);
for(const b of l){b.chat('/ile creer cerisier');await until(()=>loin(b),15000);await W(1300);con(`nuagine argent ${b.username} definir 10000`);const p=b.entity.position.floored();con(E+`fill ${p.x-3} ${p.y-1} ${p.z-3} ${p.x+8} ${p.y-1} ${p.z+3} grass_block`);con(E+`fill ${p.x-3} ${p.y} ${p.z-3} ${p.x+8} ${p.y+4} ${p.z+3} air`);con(E+`tp ${b.username} ${p.x+.5} ${p.y} ${p.z+.5}`);await W(500);
const w=await ouvre(b,'/ile arbre');await b.clickWindow(rang(w,/Planter/),0,0);await lu(b,'Regarde');for(let i=0;i<12;i++){b._client.write('look',{yaw:-90,pitch:Math.atan2(1.62,5)*57.2958,flags:{onGround:true,hasHorizontalCollision:false}});await W(50)}b.swingArm('right');T('planté',await lu(b,'est planté'))}
await W(4000);const [R,Sp,D]=l;for(const b of l)T('achat fait',await grandir(b));await W(300);
// 1,5 s environ après la croissance : l'animation en dure 6
Sp.chat('/spawn');D.quit();T('parti au spawn',await until(()=>!loin(Sp),5000));T('pas encore annoncé',!fois(Sp));await W(8000);
T('resté : annonce une fois',fois(R)===1,R.dit.join('|'));T('au spawn : annonce une fois',fois(Sp)===1,Sp.dit.join('|'));T('resté : cadeau',await ambiance(R));T('au spawn : cadeau',await ambiance(Sp));
const D2=await bot(N[2]);await W(2500);T('déconnecté : cadeau à son retour',await ambiance(D2));D2.chat('/ile');await W(4000);T('arbre à sa taille au retour',Object.values(D2.entities).some(e=>e.name==='item_display'));T('journal',!/Could not|Exception/.test(log()));fin()})();
