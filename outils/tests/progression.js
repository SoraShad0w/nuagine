// Niveaux, améliorations, métiers et quêtes ensemble. « progression.js 1 », redémarrer le serveur, puis « progression.js 2 NOM solde points x y z » (affichés à la fin du premier passage).
const NA=process.argv[3]||'P'+Date.now()%1e6,DEUX=process.argv[2]==='2';
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/';
const con=c=>fs.appendFileSync(SRV+'in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',n,e.message));b.once('spawn',()=>r(b))});
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){try{if(f())return true}catch(e){}await W(50)}return false};
const said=(b,s,d=0,t=6000)=>until(()=>b.log.slice(d).some(m=>m.includes(s)),t);
const win=(b,c)=>new Promise(r=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
const S=(c,l)=>l*9+c,open=(b,c)=>win(b,()=>b.chat(c)),cl=(b,s)=>win(b,()=>b.clickWindow(s,0,0).catch(()=>{}));
const txt=o=>typeof o==='string'?o:Array.isArray(o)?o.map(txt).join(''):o&&typeof o==='object'?(o.type&&'value'in o&&Object.keys(o).length===2?txt(o.value):['text','extra','data'].filter(k=>k in o).map(k=>txt(o[k])).join('')||''):'';
const lore=i=>{if(!i)return'';const c=(i.components||[]).find(x=>x.type==='lore');return c?(Array.isArray(c.data)?c.data:[c.data]).map(txt).join(' | '):''};
const num=s=>+s.replace(/[^0-9]/g,'');
const journal=async(cmd,re)=>{const d=fs.statSync(SRV+'srv.log').size;con(cmd);let m;await until(()=>{const b=fs.readFileSync(SRV+'srv.log');m=b.subarray(d).toString().match(re);return m});return m};
(async()=>{const A=await mk(NA);await W(800);con('op '+NA);await W(400);
const sol=async()=>{const n=A.log.length;A.chat('/solde');await said(A,'Tu as',n);return num(A.log.slice(n).find(m=>m.includes('Tu as')))};
const metier=async k=>{const w=await open(A,'/metiers'),l=lore(w.slots[S(k%3*3,k/3>=1?2:0)]);A.closeWindow(w);await W(100);return{l,niv:num(l.match(/Niveau (\d+)/)[1]),pts:num(l.match(/Points : ([\d ]+)/)?.[1]||'0')}};
const E='execute in minecraft:nuagine_iles run ';
if(DEUX){
 T('solde gardé',await sol()===+process.argv[4],await sol()+' / '+process.argv[4]);const m=await metier(0);T('points de métier gardés',m.pts===+process.argv[5],m.l);
 let w=await open(A,'/ile ameliorer');T('améliorations gardées',lore(w.slots[S(0,0)]).includes('140 × 140')&&lore(w.slots[S(0,2)]).includes('Niveau 1'),lore(w.slots[S(0,0)]));
 w=await open(A,'/ile niveau');T('niveau gardé',!lore(w.slots[S(4,4)]).includes('actuel : 0'),lore(w.slots[S(4,4)]));A.closeWindow(w);
 A.chat('/ile');await W(4500);await A.waitForChunksToLoad();const q=new Vec3(...process.argv.slice(6,9).map(Number)),k=A.blockAt(q);T('bloc posé retrouvé',k?.name==='cobblestone',k?.name+' en '+q);
 con(`item replace entity ${NA} weapon.mainhand with diamond_pickaxe`);await W(400);await A.dig(A.blockAt(q));await W(300);T('posé avant redémarrage : rien',(await metier(0)).pts===m.pts,(await metier(0)).pts);
 w=await open(A,'/quetes');T('aventure gardée',lore(w.slots[S(0,3)]).includes('Terminée'),lore(w.slots[S(0,3)]));A.closeWindow(w);
 const d=A.log.length;w=await open(A,'/ile supprimer');await cl(A,w.slots.slice(0,54).findIndex(Boolean));T('île supprimée',await said(A,'effacée',d));w=await open(A,'/classement');T('plus au classement',!w.slots.slice(0,54).some(x=>x&&txt(x.components).includes(NA)&&lore(x).includes('points')));
 for(const t of ['dune','givre']){await W(300);const d=A.log.length;const n=fs.statSync(SRV+'srv.log').size;A.chat('/ile creer '+t);await until(()=>fs.readFileSync(SRV+'srv.log').subarray(n).includes(NA+') construite'),20000);await W(800);w=await open(A,'/ile niveau');w=await cl(A,S(4,4));T('île neuve « '+t+' » au niveau 0',lore(w.slots[S(4,4)]).includes('actuel : 0'),lore(w.slots[S(4,4)]));A.closeWindow(w);con(`nuagine supprimer ${NA} confirmer`);await W(800)}
 console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()}
A.chat('/ile creer cerisier');await until(()=>Math.abs(A.entity.position.x)>200||Math.abs(A.entity.position.z)>200,15000);await W(1500);await A.waitForChunksToLoad();
con(`execute as ${NA} at @s run tp @s ~ ~ ~ 180 0`);const h=A.entity.position.floored(),at=(x,y,z)=>`${h.x+x} ${h.y+y} ${h.z+z}`,main=o=>con(`item replace entity ${NA} weapon.mainhand with ${o}`);
con(E+`fill ${at(2,0,-2)} ${at(5,3,2)} air`);con(E+`fill ${at(-2,-1,-3)} ${at(6,-1,3)} dirt`);await W(500);
const casser=async p=>{await A.lookAt(p.offset(.5,.5,.5),true);await A.dig(A.blockAt(p),true)};
// le robot croit parfois avoir fini avant le serveur : c'est le serveur qui dit si le bloc est parti
const vide=async p=>{for(let i=0;i<20;i++){const m=await journal(E+`execute if block ${p.x} ${p.y} ${p.z} air`,/Test (passed|failed)/);if(m?.[1]==='passed')return true;await W(500)}return false};
const poser=async(p,o)=>{main(o);await W(250);await A.lookAt(p.offset(.5,0,.5),true);await A.placeBlock(A.blockAt(p.offset(0,-1,0)),new Vec3(0,1,0)).catch(()=>{});await until(()=>A.blockAt(p).name===o,3000);await W(100)};
// ---------- générateur ----------
// chaque réponse est attendue : arrivée en retard, elle serait lue comme un nombre de minerais
const gen=async()=>{const r={};let t=0;for(let k=0;k<3;k++){await journal(E+`fill ${at(-30,20,-30)} ${at(-1,20,-1)} glass`,/Successfully filled (\d+)|No blocks were filled/);await journal(E+`fill ${at(-30,22,-30)} ${at(-1,22,-1)} water`,/Successfully filled (\d+)|No blocks were filled/);await journal(E+`fill ${at(-30,21,-30)} ${at(-1,21,-1)} lava[level=2]`,/Successfully filled (\d+)|No blocks were filled/);await W(400);
 for(const b of ['coal_ore','copper_ore','iron_ore','diamond_ore','cobblestone','stone']){const m=await journal(E+`fill ${at(-30,21,-30)} ${at(-1,21,-1)} air replace ${b}`,/Successfully filled (\d+)|No blocks were filled/);const n=+(m?.[1]||0);r[b]=(r[b]||0)+n;t+=n}}
 con(E+`fill ${at(-31,19,-31)} ${at(0,23,0)} air`);for(const [a,b] of [[-36,-17],[-16,3],[4,23]])for(const f of ['water','lava'])con(E+`fill ${at(a,-10,-36)} ${at(b,19,2)} air replace ${f}`);if(t>2700)throw Error('mesure du générateur faussée : '+t+' blocs comptés sur 2700');const o={};for(const b in r)o[b]=+(r[b]*100/t).toFixed(1);o.total=t;return o};
let g=await gen();T('générateur de départ : 4 % charbon, 2 % cuivre',g.total>1500&&Math.abs(g.coal_ore-4)<1.5&&Math.abs(g.copper_ore-2)<1.1&&!g.iron_ore,JSON.stringify(g));
// ---------- blocs posés ----------
con(E+`setblock ${at(3,0,0)} cobblestone`);main('diamond_pickaxe');await W(400);let m0=await metier(0);await casser(h.offset(3,0,0));await W(300);let m1=await metier(0);T('pierre naturelle : +1',m1.pts===m0.pts+1,m1.l);
con(E+`setblock ${at(3,0,0)} iron_ore`);await W(300);await casser(h.offset(3,0,0));await W(300);let m2=await metier(0);T('minerai de fer : +5',m2.pts===m1.pts+5,m2.pts);
con(`item replace entity ${NA} weapon.mainhand with air`);con(E+`setblock ${at(3,0,0)} cobblestone`);await W(300);await casser(h.offset(3,0,0));T('cassé à la main',await vide(h.offset(3,0,0)));T('à la main : rien',(await metier(0)).pts===m2.pts);
await poser(h.offset(3,0,0),'cobblestone');T('bloc posé',A.blockAt(h.offset(3,0,0)).name==='cobblestone');main('diamond_pickaxe');await W(250);await casser(h.offset(3,0,0));await W(300);T('posé puis cassé : rien',(await metier(0)).pts===m2.pts,(await metier(0)).pts);
const pistonner=async(on)=>{con(E+`setblock ${at(2,1,1)} ${on?'redstone_block':'air'}`);await W(600)};
await poser(h.offset(3,0,1),'cobblestone');con(E+`setblock ${at(2,0,1)} sticky_piston[facing=east]`);await W(300);await pistonner(true);T('piston pousse',A.blockAt(h.offset(4,0,1)).name==='cobblestone',A.blockAt(h.offset(4,0,1)).name);
await pistonner(false);T('piston tire',A.blockAt(h.offset(3,0,1)).name==='cobblestone',A.blockAt(h.offset(3,0,1)).name);await pistonner(true);main('diamond_pickaxe');await W(300);await casser(h.offset(4,0,1));await W(300);T('posé, poussé, tiré, poussé : rien',(await metier(0)).pts===m2.pts,(await metier(0)).pts);con(E+`fill ${at(2,0,1)} ${at(4,1,1)} air`);
// ---------- butin doublé ----------
let d=A.log.length,s0=await sol();con(`metiers xp ${NA} mineur 2000000`);await W(400);const mx=await metier(0);T('niveau maximum',mx.niv===200&&mx.l.includes('maximum'),mx.l);const prime=48850;T('primes de niveau',await sol()>=s0+prime,await sol()-s0+' attendu '+prime+' + quêtes');
con(`clear ${NA}`);main('golden_pickaxe[unbreakable={}]');con(`effect give ${NA} haste 600 4 true`);await W(500);const N=64;let casses=0;
for(let k=0;k<N/32;k++){con(E+`fill ${at(2,0,-1)} ${at(5,1,0)} coal_ore`);con(E+`fill ${at(2,2,-1)} ${at(5,3,0)} coal_ore`);await W(300);for(let y=3;y>=0;y--)for(let x=2;x<6;x++)for(let z=0;z>=-1;z--){const p=h.offset(x,y,z);if(A.blockAt(p)?.name!=='coal_ore')continue;await casser(p).catch(()=>{});casses++;if(casses%4===0)con(`execute at ${NA} run tp @e[type=item,distance=..40] ${NA}`)}}      // ramassés au fur et à mesure : sinon une partie tombe de l'île
await W(500);con(`execute at ${NA} run tp @e[type=item,distance=..40] ${NA}`);const charbon=()=>A.inventory.items().filter(i=>i.name==='coal').reduce((s,i)=>s+i.count,0);await until(()=>charbon()>casses,5000);await W(500);const ch=charbon();T('butin doublé vers 10 %',ch>casses&&ch<casses*1.3,ch+' charbons pour '+casses+' minerais');
con(`clear ${NA}`);main('diamond_axe');con(E+`setblock ${at(3,0,0)} chest{Items:[{Slot:0b,id:"minecraft:diamond",count:5}]}`);await W(300);await casser(h.offset(3,0,0));await W(300);con(`execute at ${NA} run tp @e[type=item,distance=..40] ${NA}`);await W(1200);T('coffre jamais doublé',A.inventory.items().filter(i=>i.name==='diamond').reduce((s,i)=>s+i.count,0)===5);
// ---------- autres métiers ----------
con(E+`setblock ${at(3,0,0)} oak_log`);await W(300);await casser(h.offset(3,0,0));con(E+`setblock ${at(3,-1,0)} farmland`);con(E+`setblock ${at(3,0,0)} wheat[age=7]`);await W(300);await casser(h.offset(3,0,0));con(E+`setblock ${at(3,0,0)} wheat[age=3]`);await W(300);await casser(h.offset(3,0,0));con(E+`setblock ${at(3,-1,0)} dirt`);await W(300);
T('bûcheron +4',(await metier(1)).pts===4,(await metier(1)).l);T('fermier +3, blé vert ignoré',(await metier(2)).pts===3,(await metier(2)).l);
// un zombie momifié : les autres brûlent au soleil avant le coup
main('diamond_sword');con(E+`summon husk ${at(2,0,0)} {NoAI:1b,Health:1f}`);await W(600);let z=A.nearestEntity(e=>e.name==='husk');console.log('   zombie',z&&z.position.distanceTo(A.entity.position).toFixed(1),A.heldItem?.name);if(z){await A.lookAt(z.position.offset(0,1,0),true);A.attack(z)}await W(1200);T('chasseur +15',(await metier(4)).pts===15,(await metier(4)).l);
main('wheat 2');con(E+`summon cow ${at(2,0,-1)} {NoAI:1b}`);con(E+`summon cow ${at(2,0,1)} {NoAI:0b}`);await W(700);for(const e of Object.values(A.entities).filter(e=>e.name==='cow')){await A.lookAt(e.position.offset(0,1,0),true);await A.activateEntity(e);await W(300)}
T('éleveur +36 (24 pour le niveau 2, reste 12)',await until(()=>Object.values(A.entities).filter(e=>e.name==='cow').length>2,8000)&&(m=>m.niv===2&&m.pts===12)(await metier(3)),(await metier(3)).l);con(E+'kill @e[type=cow]');
// ---------- quêtes ----------
let w=await open(A,'/quetes');const q=[0,3,6].map(c=>lore(w.slots[S(c,0)])+lore(w.slots[S(c+1,0)]));T('trois quêtes du jour',q.filter(x=>x.includes('Récompense')).length===3,q.join(' // '));T('étape 1 en cours',lore(w.slots[S(0,3)]).includes('1 / 5'),lore(w.slots[S(0,3)]));A.closeWindow(w);
s0=await sol();main('diamond_axe');for(let k=0;k<4;k++){con(E+`setblock ${at(3,0,0)} oak_log`);await W(250);await casser(h.offset(3,0,0));await W(100)}await W(300);T('étape 1 finie, +50',await sol()===s0+50&&A.log.some(m=>m.includes('Étape suivante : Mine 30')),await sol()-s0);
main('stone 64');await W(300);const s1=await sol();A.chat('/vendre');w=await win(A,()=>{});await cl(A,S(4,4));await W(400);T('vente',await sol()>s1,await sol()-s1);
// ---------- niveau ----------
w=await open(A,'/ile ameliorer');await A.clickWindow(S(8,0),0,0);T('refus : niveau trop bas',await said(A,'Ton île doit être au niveau 3'));if(A.currentWindow)A.closeWindow(A.currentWindow);
w=await open(A,'/ile niveau');w=await cl(A,S(4,4));const n1=num(lore(w.slots[S(4,4)]).match(/actuel : (\d+)/)[1]);T('île neuve au niveau 0',n1===0,lore(w.slots[S(4,4)]));A.closeWindow(w);
con(E+`fill ${at(2,8,2)} ${at(6,8,3)} diamond_block`);con(E+`setblock ${at(70,0,0)} netherite_block`);await W(300);A.chat('/ile niveau');w=await win(A,()=>{});await A.clickWindow(S(4,4),0,0);T('attente entre deux calculs',await said(A,'Attends encore'));A.closeWindow(w);console.log('   (attente de 30 s)');await W(29500);
w=await open(A,'/ile niveau');w=await cl(A,S(4,4));const l=lore(w.slots[S(4,4)]),pts=num(l.match(/Points : ([\d ]+)/)[1]);T('10 blocs de diamant = 4 000 points, bloc hors zone ignoré',pts>=4000&&pts<4400,l);const niv=num(l.match(/actuel : (\d+)/)[1]);T('formule du niveau',40*niv**1.6<=pts&&40*(niv+1)**1.6>pts,niv);T('diamant en tête',w.slots[0]?.name==='diamond_block',lore(w.slots[0]));A.closeWindow(w);
// ---------- améliorations ----------
con(`nuagine argent ${NA} definir 5000`);await W(300);w=await open(A,'/ile ameliorer');T('taille de départ',lore(w.slots[S(0,0)]).includes('100 × 100'));w=await cl(A,S(8,0));w=await cl(A,S(1,3));await W(300);T('zone achetée 2 500',await sol()===2500&&lore((await open(A,'/ile ameliorer')).slots[S(0,0)]).includes('140 × 140'),await sol());
w=await open(A,'/ile ameliorer');w=await cl(A,S(8,2));w=await cl(A,S(1,3));await W(300);T('générateur acheté 1 500',await sol()===1000,await sol());w=await open(A,'/ile ameliorer');await A.clickWindow(S(8,1),0,0);T('refus : pas assez',await said(A,'Il te manque 2 000')&&await sol()===1000);if(A.currentWindow)A.closeWindow(A.currentWindow);
g=await gen();T('générateur 1 : 7 / 4 / 3 %',Math.abs(g.coal_ore-7)<2&&Math.abs(g.copper_ore-4)<1.5&&Math.abs(g.iron_ore-3)<1.4,JSON.stringify(g));
w=await open(A,'/classement');T('au classement',w.slots.slice(0,54).some(x=>x&&lore(x).includes("C'est ton île")));A.closeWindow(w);
await poser(h.offset(3,0,0),'cobblestone');T('bloc posé pour la suite',A.blockAt(h.offset(3,0,0)).name==='cobblestone',h.offset(3,0,0)+'');
con(`metiers xp ${NA} pecheur 30`);await W(400);const fin=await metier(0),so=await sol();A.end();console.log(ko?ko+' ECHEC(S)':'TOUT OK');console.log('SUITE',NA,so,fin.pts,h.x+3,h.y,h.z);process.exit()})().catch(e=>{console.log('KO ',e);process.exit(1)});
setTimeout(()=>{console.log('TIMEOUT');process.exit(1)},180000);
