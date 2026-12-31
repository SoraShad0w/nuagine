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
await neuf();   // Nuagine et ses 4 plugins (niveaux, améliorations, métiers, quêtes) avec le nuage
 for(const c of ['/metiers','/quetes','/nuage','/menu']){const w=await open(a,c);ok('ouvre '+c,!!w);if(w)a.closeWindow(w);await z(300)}
 con('give Alice wheat 40');await z(600);await open(a,'/nuage');await a.clickWindow(18,0,0);await z(1200);a.closeWindow(a.currentWindow);ok('don',nb(a,'wheat')==24,nb(a,'wheat'));
 const effet=()=>Object.values(a.entity.effects||{}).map(e=>e.id+':'+e.duration).join();
 con('clear Alice');await z(600);con('nuage admin avancer 100');await z(2500);con('nuage admin avancer 100');await pt();ok('deux voeux',J().etape==2,J().etape);
 con('effect clear Alice');
 con('give Alice wheat 1');con('give Alice wheat_seeds 3');await z(700);
 const cl=async(s,b)=>{await a.clickWindow(s,b,0);await z(150)},place=n=>a.inventory.items().find(i=>i.name==n).slot;
 let q=place('wheat');await cl(q,0);await cl(1,0);q=place('wheat_seeds');await cl(q,0);await cl(2,1);await cl(3,1);await cl(4,1);await z(500);
 const g=a.inventory.slots[0];ok('galette dans la grille',g?.name=='cookie'&&g.count==2,g?.name+' x'+g?.count);await a.clickWindow(0,0,1);await z(700);
 await a.equip(a.inventory.items().find(i=>i.name=='cookie'),'hand');a.activateItem();await z(2500);await z(700);
 const k=a.registry.effectsByName.Haste?.id,h=Object.values(a.entity.effects||{}).find(e=>e.id==k||e.id==k-1);ok('galette mangee',nb(a,'cookie')==1,nb(a,'cookie'));ok('celerite 3 minutes',h&&h.duration>3500&&h.duration<=3600,effet());
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});
