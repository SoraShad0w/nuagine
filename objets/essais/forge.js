// Forge et Pioche, avec des robots. « forge.js 1 », couper le serveur d'un coup (kill -9), relancer, « forge.js 2 NOM ... » (ligne SUITE), relancer, « forge.js 3 NOM ... ».
// Serveur de outils/tests/installer.sh ; dans plugins/NuagineObjets/config.yml, mettre pioche : minutes 1.
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/',PART=process.argv[2]||'1',NA=process.argv[3]||'O'+Date.now()%1e6,NB=NA+'b';
const con=c=>fs.appendFileSync(SRV+'in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25570),username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',n,e.message));b.once('spawn',()=>r(b))});
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){try{if(await f())return true}catch(e){}await W(50)}return false};
const said=(b,s,d=0,t=6000)=>until(()=>b.log.slice(d).some(m=>m.includes(s)),t);
const win=(b,c)=>new Promise(r=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
const S=(c,l)=>l*9+c,open=(b,c='/objets')=>win(b,()=>b.chat(c)),fermer=async b=>{if(b.currentWindow)b.closeWindow(b.currentWindow);await W(150)};
const journal=async(cmd,re)=>{const d=fs.statSync(SRV+'srv.log').size;con(cmd);let m;await until(()=>{m=fs.readFileSync(SRV+'srv.log').subarray(d).toString().match(re);return m});return m};
const E='execute in minecraft:nuagine_iles run ',nb=(b,n)=>b.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);
const est=async(p,bl)=>(await journal(E+`execute if block ${p.x} ${p.y} ${p.z} ${bl}`,/Test (passed|failed)/))?.[1]==='passed';
const images=async p=>+((await journal(E+`execute positioned ${p.x} ${p.y} ${p.z} if entity @e[type=item_display,distance=..2]`,/Test passed\. Count: (\d+)|Test failed/))?.[1]||0);
const usure=async()=>+((await journal(`data get entity ${NA} SelectedItem.components."minecraft:damage"`,/following entity data: \D*?(?:\x1b\[\d+m)?(\d+)|Found no elements/))?.[1]||0);
const donner=async(b,n,o,k=1)=>{const d=b.log.length;con(`objets donner ${n} ${o} ${k}`);await W(600)};
const main=async(b,n)=>{const i=b.inventory.items().find(i=>i.name===n);if(i)await b.equip(i,'hand');await W(250);return!!i};
const chez=b=>until(()=>Math.abs(b.entity.position.x)>200||Math.abs(b.entity.position.z)>200,15000);
const fini=(...a)=>{console.log(ko?ko+' ECHEC(S)':'TOUT OK');if(a.length)console.log('SUITE',NA,...a);process.exit(ko?1:0)};
const poserSur=async(b,p,o)=>{await main(b,o);await b.lookAt(p.offset(.5,0,.5),true);await b.placeBlock(b.blockAt(p.offset(0,-1,0)),new Vec3(0,1,0)).catch(()=>{});await W(500)};
(async()=>{const A=await mk(NA);await W(1000);con('op '+NA);await W(400);
const mineur=async()=>{const m=await journal(`metiers xp ${NA} pecheur 1`,/pecheur|Pêcheur/i);const w=await open(A,'/metiers');const t=JSON.stringify(w.slots[S(0,0)].components.find(x=>x.type==='lore'));A.closeWindow(w);await W(100);return+(t.match(/Points : ([\d ]+)/)?.[1]||'0').replace(/ /g,'')};
if(PART==='1'){
 A.chat('/ile creer cerisier');await chez(A);await W(1500);await A.waitForChunksToLoad();con(`clear ${NA}`);
 const h=A.entity.position.floored(),at=(x,y,z)=>`${h.x+x} ${h.y+y} ${h.z+z}`;con(E+`fill ${at(-4,-1,-4)} ${at(6,-1,6)} dirt`);con(E+`fill ${at(-4,0,-4)} ${at(6,5,6)} air`);await W(500);
 const casser=async(p,max=9000)=>{await A.lookAt(p.offset(.5,.5,.5),true);const t=Date.now();await A.dig(A.blockAt(p),true).catch(()=>{});await until(()=>est(p,'air'),max);return Date.now()-t};
 // matières
 con(`give ${NA} golden_pickaxe`);con(`effect give ${NA} haste 600 4 true`);await W(500);await main(A,'golden_pickaxe');let d=A.log.length;
 for(let k=0;k<19;k++){con(E+`setblock ${at(2,0,0)} stone`);await until(()=>A.blockAt(h.offset(2,0,0)).name==='stone');await casser(h.offset(2,0,0))}
 T('19 pierres : pas encore d\'éclat',nb(A,'amethyst_shard')===0);con(`give ${NA} stone 4`);await W(300);await poserSur(A,h.offset(2,0,0),'stone');await main(A,'golden_pickaxe');await casser(h.offset(2,0,0));await W(300);T('pierre posée puis cassée : rien',nb(A,'amethyst_shard')===0);
 con(E+`setblock ${at(2,0,0)} stone`);await W(300);await casser(h.offset(2,0,0));T('20e pierre : premier éclat',await until(()=>nb(A,'amethyst_shard')===1)&&await said(A,'La Forge saura',d));
 d=A.log.length;con(`metiers xp ${NA} fermier 5000`);await W(1200);T('niveaux de métier : 1 pétale par annonce',nb(A,'nautilus_shell')===1,nb(A,'nautilus_shell'));con(`effect clear ${NA}`);
 // achat
 con(`clear ${NA}`);con(`nuagine argent ${NA} definir 1499`);await donner(A,NA,'eclat',5);d=A.log.length;let w=await open(A);await A.clickWindow(S(5,3),0,0);T('refus : il manque 1 pétale',await said(A,'Il te manque 1 ',d));
 con(`nuagine argent ${NA} definir 1500`);await W(300);await fermer(A);w=await open(A);await A.clickWindow(S(5,3),0,0);T('Forge achetée',await until(()=>nb(A,'blast_furnace')===1&&nb(A,'amethyst_shard')===0));const so=A.log.length;A.chat('/solde');T('1 500 pétales retirés',await said(A,'0 ✿',so));await fermer(A);
 // pose
 const f=h.offset(3,0,2);await poserSur(A,f,'blast_furnace');T('Forge posée',await est(f,'barrier')&&nb(A,'blast_furnace')===0);await W(1500);T('images : 2 ou 5',[2,5].includes(await images(f)),await images(f));
 await donner(A,NA,'forge');d=A.log.length;await poserSur(A,h.offset(3,0,-2),'blast_furnace');T('deuxième Forge refusée',await said(A,'déjà sa Forge',d)&&nb(A,'blast_furnace')===1&&await est(h.offset(3,0,-2),'air'));
 con(E+`setblock ${at(4,1,2)} stone`);con(`give ${NA} dirt 4`);await W(400);d=A.log.length;await main(A,'dirt');await A.lookAt(h.offset(4,1,2).offset(0,.5,.5),true);await A.placeBlock(A.blockAt(h.offset(4,1,2)),new Vec3(-1,0,0)).catch(()=>{});T('rien au-dessus de la Forge',await said(A,'ciel libre',d)&&await est(f.offset(0,1,0),'air'));con(E+`setblock ${at(4,1,2)} air`);
 con(E+`summon tnt ${at(3,1,2)} {fuse:1}`);await W(1500);T('explosion sans effet',await est(f,'barrier'));
 // clic sur la Forge
 await main(A,'blast_furnace');await A.lookAt(f.offset(.5,.5,.5),true);w=await win(A,()=>A.activateBlock(A.blockAt(f)).catch(()=>{}));T('clic sur la Forge : menu',!!w&&w.slots[S(4,1)]?.name==='amethyst_shard',w&&w.slots[S(4,1)]?.name);await fermer(A);
 // établi : 4 éclats ne font pas un bloc d'améthyste
 await donner(A,NA,'eclat',4);const e=A.inventory.items().find(i=>i.name==='amethyst_shard');await A.clickWindow(e.slot,0,0);for(const s of [1,2,3,4])await A.clickWindow(s,1,0);await W(500);T('établi refusé',!A.inventory.slots[0],A.inventory.slots[0]?.name);await A.clickWindow(e.slot,0,0).catch(()=>{});for(const s of [1,2,3,4])await A.clickWindow(s,0,1);await W(300);
 // fabrication
 con(`clear ${NA}`);await W(300);await donner(A,NA,'eclat',24);d=A.log.length;w=await open(A);await A.clickWindow(S(5,3),0,0);T('refus : matières manquantes',await said(A,'Il te manque des mati',d)&&nb(A,'amethyst_shard')===24);await fermer(A);
 await donner(A,NA,'petale',5);con(`give ${NA} iron_ingot 3`);con(`give ${NA} stick 3`);await W(400);d=A.log.length;w=await open(A);A.clickWindow(S(5,3),0,0).catch(()=>{});A.clickWindow(S(5,3),0,0).catch(()=>{});
 T('fabrication lancée',await said(A,'prête dans',d));await W(500);T('matières retirées une seule fois',nb(A,'amethyst_shard')===0&&nb(A,'nautilus_shell')===1&&nb(A,'iron_ingot')===0&&nb(A,'stick')===1,[nb(A,'amethyst_shard'),nb(A,'nautilus_shell'),nb(A,'iron_ingot'),nb(A,'stick')]);
 const at0=Date.now();while(Date.now()-at0<+(process.env.ATTENTE||13)*1000)await W(200);fini(h.x,h.y,h.z)}
const h=new Vec3(...process.argv.slice(4,7).map(Number)),f=h.offset(3,0,2),at=(x,y,z)=>`${h.x+x} ${h.y+y} ${h.z+z}`;
const aller=async()=>{A.chat('/ile');await W(4500);await A.waitForChunksToLoad();con(E+`tp ${NA} ${h.x+.5} ${h.y} ${h.z+.5}`);await W(600)};
const casser=async(p,max=9000)=>{await A.lookAt(p.offset(.5,.5,.5),true);const t=Date.now();await A.dig(A.blockAt(p),true).catch(()=>{});await until(()=>est(p,'air'),max);await W(250);return Date.now()-t};
if(PART==='2'){
 T('après coupure : matières toujours dépensées',nb(A,'amethyst_shard')===0&&nb(A,'nautilus_shell')===1);await aller();T('après coupure : Forge en place',await est(f,'barrier'));await W(1500);T('images recréées, sans double',[2,5].includes(await images(f)),await images(f));
 let d=A.log.length;T('objet prêt annoncé',A.log.some(m=>m.includes("c'est prêt"))||await said(A,"c'est prêt",d,70000));await W(1500);T('objet flottant en plus',[3,6].includes(await images(f)),await images(f));
 let w=await open(A);A.clickWindow(S(5,3),0,0).catch(()=>{});A.clickWindow(S(5,3),0,0).catch(()=>{});T('pioche reçue',await until(()=>nb(A,'diamond_pickaxe')===1));await W(1500);T('une seule pioche',nb(A,'diamond_pickaxe')===1);await fermer(A);await W(1500);T('objet flottant parti',[2,5].includes(await images(f)),await images(f));
 // pouvoir
 await main(A,'diamond_pickaxe');const mur=async b=>{con(E+`fill ${at(2,0,0)} ${at(2,2,0)} ${b}`);await W(500)};await mur('stone');const m0=await mineur();let t=await casser(h.offset(2,1,0));T('3 blocs cassés',await est(h.offset(2,0,0),'air')&&await est(h.offset(2,2,0),'air'),t+' ms');T('environ 1,5 s',t>1100&&t<2300,t);T('usure 3',await usure()===3,await usure());T('métier : +3',await mineur()===m0+3,await mineur()-m0);
 await mur('stone');A.setControlState('sneak',true);await W(400);t=await casser(h.offset(2,1,0));T('accroupi : 1 seul bloc, vite',t<1000&&await est(h.offset(2,0,0),'stone')&&await est(h.offset(2,2,0),'stone'),t+' ms');A.setControlState('sneak',false);await W(300);
 await mur('air');con(E+`setblock ${at(2,1,-3)} stone`);con(E+`setblock ${at(2,2,-3)} obsidian`);con(`give ${NA} cobblestone 2`);await W(400);await poserSur(A,h.offset(2,0,-3),'cobblestone');await main(A,'diamond_pickaxe');await casser(h.offset(2,1,-3));T('bloc posé et obsidienne épargnés',await est(h.offset(2,0,-3),'cobblestone')&&await est(h.offset(2,2,-3),'obsidian'));
 await mur('netherrack');con(E+`setblock ${at(2,2,0)} deepslate_diamond_ore`);await W(400);await casser(h.offset(2,1,0));T('voisin bien plus dur épargné',await est(h.offset(2,2,0),'deepslate_diamond_ore')&&await est(h.offset(2,0,0),'air'));await mur('air');
 con(E+`setblock ${at(2,-1,0)} stone`);con(E+`setblock ${at(3,-1,0)} stone`);con(E+`setblock ${at(1,-1,0)} stone`);con(E+`setblock ${at(2,-1,1)} stone`);con(E+`setblock ${at(2,-1,-1)} stone`);await W(400);await A.lookAt(h.offset(2.5,0,.5),true);await A.dig(A.blockAt(h.offset(2,-1,0)),'ignore').catch(()=>{});await W(2200);const c=[await est(h.offset(2,-1,1),'air'),await est(h.offset(2,-1,-1),'air'),await est(h.offset(1,-1,0),'air'),await est(h.offset(3,-1,0),'air')];T('au sol : gauche et droite',(c[0]&&c[1]&&!c[2]&&!c[3])||(!c[0]&&!c[1]&&c[2]&&c[3]),c+'');con(E+`fill ${at(1,-1,-1)} ${at(3,-1,1)} dirt`);
 // usure
 con(`item modify entity ${NA} weapon.mainhand {function:"minecraft:set_damage",damage:0.0005}`);await W(400);const u=await usure();await mur('stone');d=A.log.length;await casser(h.offset(2,1,0));T('pioche éteinte, pas cassée',await said(A,"s'est éteinte",d)&&nb(A,'diamond_pickaxe')===1,'usure '+u+' puis '+await usure());
 await mur('stone');t=await casser(h.offset(2,1,0));T('éteinte : 1 seul bloc, lente',t>1100&&await est(h.offset(2,0,0),'stone'),t+' ms');await mur('air');
 await donner(A,NA,'eclat',2);w=await open(A);await A.clickWindow(S(6,4),0,0);await W(700);await fermer(A);T('réparée d\'un quart pour 1 éclat',Math.abs(await usure()-4499)<4&&nb(A,'amethyst_shard')===1,await usure());await mur('stone');await casser(h.offset(2,1,0));T('pouvoir revenu',await est(h.offset(2,0,0),'air'));
 // chez un autre
 const B=await mk(NB);await W(800);B.chat('/ile creer cerisier');await chez(B);await W(2000);A.chat('/nuagine bypass');con('op '+NB);await W(400);B.chat('/nuagine bypass');await W(300);/* sans protection ni île fermée : seul notre plugin peut encore refuser */const q=B.entity.position.floored();con(E+`fill ${q.x+2} ${q.y} ${q.z} ${q.x+2} ${q.y+2} ${q.z} stone`);con(E+`tp ${NA} ${q.x+.5} ${q.y} ${q.z+.5}`);await W(2500);await A.waitForChunksToLoad();await main(A,'diamond_pickaxe');await casser(q.offset(2,1,0));T('île d\'un autre : 1 seul bloc, pas de pouvoir',await est(q.offset(2,1,0),'air')&&await est(q.offset(2,2,0),'stone')&&await est(q.offset(2,0,0),'stone'));A.chat('/nuagine bypass');await W(300);
 await donner(B,NB,'forge');con(E+`tp ${NB} ${h.x+.5} ${h.y} ${h.z+.5}`);await W(2500);await B.waitForChunksToLoad();await poserSur(B,h.offset(3,0,-2),'blast_furnace');T('Forge refusée chez un autre',nb(B,'blast_furnace')===1&&await est(h.offset(3,0,-2),'air'));B.end();
 // ranger
 await aller();w=await open(A);w=await win(A,()=>A.clickWindow(S(0,4),0,0).catch(()=>{}));A.clickWindow(S(5,3),0,0).catch(()=>{});await A.clickWindow(S(5,3),0,0).catch(()=>{});T('Forge rangée et rendue',await until(()=>nb(A,'blast_furnace')===1)&&await est(f,'air')&&await images(f)===0);await poserSur(A,f,'blast_furnace');T('Forge reposée',await est(f,'barrier'));d=A.log.length;w=await open(A);w=await win(A,()=>A.clickWindow(S(0,4),0,0).catch(()=>{}));await A.clickWindow(S(5,3),0,0);T('rangement refusé juste après la pose',await said(A,"vient d'être posée",d));await W(13000);fini(h.x,h.y,h.z)}
// 3 : tout est encore là, puis suppression de l'île
T('pioche gardée',nb(A,'diamond_pickaxe')===1);await aller();T('Forge gardée',await est(f,'barrier'));let d=A.log.length;const w=await open(A,'/ile supprimer');await A.clickWindow(w.slots.slice(0,54).findIndex(Boolean),0,0);T('île supprimée',await said(A,'effacée',d));await W(6000);con(E+`forceload add ${f.x} ${f.z}`);await W(2500);T('Forge partie avec elle',await est(f,'air')&&await images(f)===0);con(E+`forceload remove ${f.x} ${f.z}`);fini()
})().catch(e=>{console.log('KO ',e);process.exit(1)});
setTimeout(()=>{console.log('TIMEOUT');process.exit(1)},170000);
