const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const S=(process.env.SRV||'.')+'/';
const con=c=>fs.appendFileSync(S+'in',c+'\n'),z=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;
const ok=(n,v,x='')=>{if(!v)ko++;console.log(v?'OK  ':'KO  ',n,x)};
const J=()=>JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/nuage.json'));
const bot=n=>new Promise((r,k)=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25599),username:n,version:'1.21.11',auth:'offline',plugins:{resource_pack:false}});b.log=[];b.on('messagestr',m=>b.log.push(m));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('error',k);b.on('kicked',m=>console.log('KICK',JSON.stringify(m)));b.once('spawn',()=>r(b))});
const open=async(b,c)=>{const p=new Promise(r=>b.once('windowOpen',r));b.chat(c);return Promise.race([p,z(4000).then(()=>null)])};
const D=(b)=>{const e=J(),u=b.player?.uuid||Object.keys(e.donneurs).find(k=>e.donneurs[k].nom==b.username),d=e.donneurs[u];let x={};try{x=JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/depenses.json'))}catch(_){};return d&&{...d,gouttes:d.gouttes-(x.partie==e.partie&&x.par?.[u]||0)}};
const pt=async()=>{const f=S+'plugins/NuagineNuage/nuage.json',t=Date.now();for(;;){let m=0;try{m=fs.statSync(f).mtimeMs}catch(_){};if(Date.now()-Math.max(t,m)>=11000)return;await z(200)}};   // attend que le dernier point de sauvegarde soit passe
const nb=(b,n)=>b.inventory.items().filter(i=>i.name==n).reduce((a,i)=>a+i.count,0);

const E='execute in minecraft:nuagine_iles run ';
// A lancer sur un serveur redemarre avec les deux voeux exauces (deux fois : nuage admin avancer 100, puis stop).
(async()=>{const a=await bot('Alice');await z(2500);con('gamemode survival Alice');con('clear Alice');con('effect clear Alice');
 con(E+'tp Alice 0.5 101 74.5');await z(6000);ok('build intact apres redemarrage',J().etape==2&&a.blockAt(new Vec3(14,123,92))?.name=='lightning_rod'&&a.blockAt(new Vec3(0,101,43))?.name=='air');
 for(const m of ['bread 1','wheat 2'])con('give Alice '+m);await z(500);const slot=n=>a.inventory.items().find(i=>i.name==n).slot;await a.clickWindow(slot('bread'),0,0);await a.clickWindow(1,0,0);await a.clickWindow(slot('wheat'),0,0);await a.clickWindow(2,1,0);await a.clickWindow(3,1,0);await z(500);
 ok('recettes apres redemarrage',a.inventory.slots[0]?.count==2);await a.clickWindow(0,0,1);await z(400);await a.equip(a.inventory.items().find(i=>i.name=='bread'),'hand');
 a.activateItem();await z(2500);ok('effet de la brioche',Object.keys(a.entity.effects).length>0,JSON.stringify(a.entity.effects));
 a.chat('/ile');await z(6000);const q=a.entity.position.floored();ok('sur son ile',Math.abs(q.x)>200||Math.abs(q.z)>200,q);
 con('clear Alice');con('give Alice wheat 3');await z(500);
 a.chat('/menu');await z(1500);ok('/menu ouvre toujours',!!a.currentWindow);if(a.currentWindow)a.closeWindow(a.currentWindow);
 a.chat('/nuage');await z(1200);ok('/nuage apres /menu',!!a.currentWindow); console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});