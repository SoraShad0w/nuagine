const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const S=(process.env.SRV||'.')+'/';
const con=c=>fs.appendFileSync(S+'in',c+'\n'),z=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;
const ok=(n,v,x='')=>{if(!v)ko++;console.log(v?'OK  ':'KO  ',n,x)};
const J=()=>JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/nuage.json'));
const bot=n=>new Promise((r,k)=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25599),username:n,version:'1.21.11',auth:'offline',plugins:{resource_pack:false}});b.log=[];b.on('messagestr',m=>b.log.push(m));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('error',k);b.on('kicked',m=>console.log('KICK',JSON.stringify(m)));b.once('spawn',()=>r(b))});
const open=async(b,c)=>{const p=new Promise(r=>b.once('windowOpen',r));b.chat(c);return Promise.race([p,z(4000).then(()=>null)])};
const D=(b)=>{const e=J(),u=b.player?.uuid||Object.keys(e.donneurs).find(k=>e.donneurs[k].nom==b.username),d=e.donneurs[u];let x={};try{x=JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/depenses.json'))}catch(_){};return d&&{...d,gouttes:d.gouttes-(x.partie==e.partie&&x.par?.[u]||0)}};
const pt=async()=>{const f=S+'plugins/NuagineNuage/nuage.json',t=Date.now();for(;;){let m=0;try{m=fs.statSync(f).mtimeMs}catch(_){};if(Date.now()-Math.max(t,m)>=11000)return;await z(200)}};   // attend que le dernier point de sauvegarde soit passe
const nb=(b,n)=>b.inventory.items().filter(i=>i.name==n).reduce((a,i)=>a+i.count,0);
const E='execute in minecraft:nuagine_iles run ';const som=x=>x.avance.reduce((a,b)=>a+b)/3;
const sol=b=>Object.values(b.entities).filter(e=>e.name=='item').map(e=>e.getDroppedItem()).filter(Boolean);
(async()=>{const a=await bot('Alice'),b=await bot('Bob');await z(2500);
 const neuf=async()=>{con('nuage admin zero confirmer');con('gamemode survival @a');con('clear @a');con('kill @e[type=item]');con(E+'tp @a 0.5 101 74.5');await z(3200);a.log.length=b.log.length=0};
await neuf();con('give Alice wheat 150');await z(600);const dernier=()=>fs.readFileSync(S+'out.log','utf8').split('\n').filter(l=>/ACTION Alice DON/.test(l)).map(l=>l.replace(/.*DON /,''));
 let w=await open(a,'/menu');ok('nuage dans /menu',!!w.slots[49],w.slots[49]?.name);
 const clic=async n=>{const p=new Promise(r=>a.once('windowOpen',r));await a.clickWindow(n,0,0).catch(()=>{});return Promise.race([p,z(3000).then(()=>null)])};
 w=await clic(49);const i=w?w.slots.slice(0,54).findIndex(x=>x?.name=='pink_wool'):-1;console.log(i<0?'ouvert directement':'par la liste Activites');if(i>=0)w=await clic(i);ok('le nuage s ouvre',w?.slots[18]?.name=='wheat');
 await a.clickWindow(18,0,0);await z(1500);await a.clickWindow(18,1,0);await z(1500);await a.clickWindow(18,1,0);await z(1500);{const f=Date.now()+15000;while(dernier().length==0&&Date.now()<f)await z(20);const s=dernier().reduce((x,n)=>x+ +n,0);ok('signale seulement ce qui est ecrit',s>0&&D(a).points>=s,`signale ${s} ecrit ${D(a).points}`)}await pt();ok('dons signales une fois ecrits, refus non signale',dernier().reduce((x,n)=>x+ +n,0)==100,dernier().join());await pt();ok('pas signales deux fois',dernier().reduce((x,n)=>x+ +n,0)==100,dernier().join());ok('points',nb(a,'wheat')==50,nb(a,'wheat'));
 // parti avant l'ecriture : signale au retour
 con('nuage admin zero confirmer');con('give Alice wheat 16');await z(700);const deja=dernier().length;await open(a,'/nuage');await a.clickWindow(18,0,0);await z(500);a.quit();await pt();ok('absent : pas de signal',dernier().length==deja);
 await bot('Alice');await z(500);await pt();ok('signale au retour',dernier().slice(deja).join()=='16',dernier().slice(deja).join());
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});