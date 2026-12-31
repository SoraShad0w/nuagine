// Lancé par coupures.sh. « avant » fait l'action puis rend la main ; « apres » compte ce qui reste.
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/',[,,PART,N,CAS]=process.argv,cas=CAS.split(':')[0];
const con=c=>fs.appendFileSync(SRV+'in',c+'\n'),E='execute in minecraft:nuagine_iles run ';const until=async(f,t=8000)=>{const s=Date.now();while(Date.now()-s<t){try{if(await f())return true}catch(e){}await W(30)}return false};
const journal=async(cmd,re)=>{const d=fs.statSync(SRV+'srv.log').size;con(cmd);let m;await until(()=>{m=fs.readFileSync(SRV+'srv.log').subarray(d).toString().match(re);return m});return m};
const A=mf.createBot({host:'127.0.0.1',port:25570,username:N,version:'1.21.11'});A.log=[];A.on('messagestr',m=>A.log.push(m));A._client.on('add_resource_pack',p=>A._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));A.on('kicked',m=>console.log('KICK',JSON.stringify(m)));
const nb=n=>A.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);const S=(c,l)=>l*9+c,win=c=>new Promise(r=>{const t=setTimeout(()=>r(null),3000);A.once('windowOpen',w=>{clearTimeout(t);r(w)});c()}),open=(c='/objets')=>win(()=>A.chat(c)),clic=(c,l)=>A.clickWindow(S(c,l),0,0).catch(()=>{});
const txt=i=>JSON.stringify(i?.components||'');const est=async(p,b)=>(await journal(E+`execute if block ${p.x} ${p.y} ${p.z} ${b}`,/Test (passed|failed)/))?.[1]==='passed';
const F=SRV+'../'+N+'.json';
A.once('spawn',async()=>{await W(800);con('op '+N);await W(400);
if(PART==='avant'){
 A.chat('/ile creer cerisier');await until(()=>Math.abs(A.entity.position.x)>200||Math.abs(A.entity.position.z)>200,15000);await W(1500);await A.waitForChunksToLoad();con(`clear ${N}`);const h=A.entity.position.floored(),f=h.offset(2,0,2),co=h.offset(-2,0,0),k=p=>`${p.x} ${p.y} ${p.z}`;con(E+`fill ${k(h.offset(-3,-1,-3))} ${k(h.offset(4,-1,4))} dirt`);con(E+`fill ${k(h.offset(-3,0,-3))} ${k(h.offset(4,3,4))} air`);await W(400);fs.writeFileSync(F,JSON.stringify({f,co}));
 const poser=async()=>{await A.equip(A.inventory.items().find(i=>i.name==='blast_furnace'),'hand');await W(200);await A.lookAt(f.offset(.5,0,.5),true);await A.placeBlock(A.blockAt(f.offset(0,-1,0)),new Vec3(0,1,0)).catch(()=>{});await until(()=>est(f,'barrier'))};
 const coffre=async()=>{ // les matières passent par un coffre enregistré sur le disque, puis en sortent
  con(E+`setblock ${k(co)} chest`);await W(400);let c=await A.openContainer(A.blockAt(co));for(const n of ['amethyst_shard','nautilus_shell','iron_ingot','stick'])if(nb(n))await c.deposit(A.registry.itemsByName[n].id,null,nb(n));c.close();await W(300);await journal('save-all flush',/Saved the game/);c=await A.openContainer(A.blockAt(co));for(const i of c.containerItems())await c.withdraw(i.type,null,i.count);c.close();await W(300)};
 if(cas==='acheter'){con(`nuagine argent ${N} definir 1500`);con(`objets donner ${N} eclat 5`);await W(800);await coffre();await open();clic(5,3);await until(()=>nb('blast_furnace')===1);process.exit()}
 con(`objets donner ${N} forge`);await until(()=>nb('blast_furnace'));if(cas==='poser'){await poser();process.exit()}
 await poser();if(cas==='ranger'){await W(12000);await open();await win(()=>clic(0,4));clic(5,3);await until(()=>nb('blast_furnace')===1);process.exit()}
 con(`objets donner ${N} eclat 24`);con(`objets donner ${N} petale 4`);con(`give ${N} iron_ingot 3`);con(`give ${N} stick 2`);await until(()=>nb('stick')&&nb('amethyst_shard')===24&&nb('nautilus_shell')===4);await coffre();await W(cas==='lancer'?12000:0);
 await open();clic(5,3);await until(()=>nb('amethyst_shard')===0);if(cas==='retirer'){await until(()=>A.log.some(m=>m.includes("c'est prêt")),75000);await open();clic(5,3);clic(5,3);await until(()=>nb('diamond_pickaxe')===1)}process.exit()}
const {f,co}=JSON.parse(fs.readFileSync(F));const p=new Vec3(f.x,f.y,f.z);await W(3500);A.chat('/ile');await W(4500);await A.waitForChunksToLoad();
let ec=nb('amethyst_shard'),forge=nb('blast_furnace'),pi=nb('diamond_pickaxe');const ch=A.blockAt(new Vec3(co.x,co.y,co.z));if(ch?.name==='chest'){const c=await A.openContainer(ch);ec+=c.containerItems().filter(i=>i.name==='amethyst_shard').reduce((s,i)=>s+i.count,0);c.close();await W(300)}
const posee=await est(p,'barrier');if(posee)forge++;const w=await open();const page=['Récupérer','En fabrication'].some(t=>w.slots.slice(0,54).some(i=>txt(i).includes(t)));const fab=page?1:0;A.closeWindow(w);A.chat('/solde');await until(()=>A.log.some(m=>m.includes('Tu as')));const so=+A.log.filter(m=>m.includes('Tu as')).pop().replace(/[^0-9]/g,'');
const r=`éclats ${ec}, fabrication ${fab}, pioche ${pi}, Forge ${forge}${posee?' (posée)':''}, pétales ${so}`;
const max=cas==='acheter'?forge<=1&&ec+forge*5<=5&&(forge?so<1500:true):cas==='poser'||cas==='ranger'?forge<=1:fab+pi<=1&&ec+(fab+pi)*24<=24&&forge<=1;const perdu=cas==='acheter'?!forge&&so<1500&&!ec:cas==='poser'||cas==='ranger'?forge===0:ec+(fab+pi)*24<24;
console.log(max?perdu?'OK  (perte) ':'OK ':'KO ',CAS,r);process.exit(max?0:1)});
setTimeout(()=>{console.log('KO  TIMEOUT',CAS);process.exit(1)},140000);
