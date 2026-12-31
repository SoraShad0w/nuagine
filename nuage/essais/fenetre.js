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
const path=require('path');const suivi=[];const liste=(d,r)=>{for(const f of fs.readdirSync(d,{withFileTypes:true})){const p=path.join(d,f.name);if(f.isDirectory()){if(!/cache|libraries|logs|versions/.test(f.name))liste(p,r)}else if(/playerdata\/[^/]*\.dat$|region\/r\.0\.0\.mca$|\.db(-wal)?$|nuage\.json$/.test(p))r.push(p)}};
(async()=>{const a=await bot('Alice');await z(2500);con('gamemode survival Alice');con(E+'forceload add 500 0');await z(800);
for(let n=0;n<4;n++){con('nuage admin zero confirmer');await pt();con('clear Alice');con(E+'setblock 500 150 0 chest{Items:[{Slot:0b,id:"minecraft:wheat",count:'+(n+1)+'}]} replace');con('give Alice wheat 64');await z(400);
 let l=[];liste(S,l);const m={};l.forEach(f=>m[f]=fs.statSync(f).mtimeMs);const vu={};const t0=Date.now();await open(a,'/nuage');await a.clickWindow(18,1,0);await z(200);a.closeWindow(a.currentWindow);
 while(Date.now()-t0<11000){for(const f of l){try{const t=fs.statSync(f).mtimeMs;if(t!=m[f]){m[f]=t;(vu[path.relative(S,f)]??=[]).push(Math.round(t-t0))}}catch(_){}}await z(1)}
 console.log('don',n,JSON.stringify(vu))}process.exit()})().catch(e=>{console.log(e);process.exit(1)});
