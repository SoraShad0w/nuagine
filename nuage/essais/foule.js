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
const phase=async(n,f)=>{con('say PHASE '+n);await z(300);await f();await z(300)};
(async()=>{const t=[];for(let i=0;i<20;i++){t.push(await bot('Foule'+(i+1)));await z(150)}
 await z(3000);con('nuage admin zero confirmer');con('gamemode survival @a');con('clear @a');con('execute in minecraft:nuagine_iles run tp @a 0.5 101 74.5');await pt();await z(6000);
 const tous=f=>Promise.all(t.map(f)),clic=s=>tous(b=>b.currentWindow&&b.clickWindow(s,1,0).catch(()=>{}));
 for(let k=0;k<2;k++){con('nuage admin zero confirmer');await z(12000);con('clear @a');for(const o of ['wheat 128','bone_meal 64','cherry_sapling 64'])con('give @a '+o);await z(1500);
  await phase('voeu1 '+k,async()=>{await tous(b=>open(b,'/nuage'));for(const s of [18,21,24]){await clic(s);await z(120)}await z(2500);console.log('etape',(await pt(),J().etape,J().avance))});
  await phase('achats '+k,async()=>{await tous(b=>open(b,'/nuage boutique'));for(let i=0;i<8;i++){await clic(10);await z(60)}await z(1500)});
  t.forEach(b=>b.currentWindow&&b.closeWindow(b.currentWindow));await z(1000);if(J().etape==0){con('nuage admin avancer 100');await z(12000)}
  con('nuage admin avancer 97');await z(12000);
  await phase('fin voeu2 '+k,async()=>{con('nuage admin avancer 100');await z(12000)});console.log(k,J().etape)}
 process.exit()})().catch(e=>{console.log(e);process.exit(1)});
