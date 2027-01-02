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
(async()=>{const a=await bot('Alice');await z(2000);con('gamemode survival Alice');con('clear Alice');con('give Alice wheat 64');await z(500);
 const heure=()=>{const l=fs.readFileSync(S+'out.log','utf8').trim().split('\n').pop();return (l.match(/\[(\d\d:\d\d:\d\d)/)||[])[1]};
 const don=async()=>{const v=J().avance[0];const w=await open(a,'/nuage');const dbl=/comptent double/.test(JSON.stringify(w.slots[4]));await a.clickWindow(18,0,0);for(let k=0;k<60&&J().avance[0]==v;k++)await z(1000);a.closeWindow(a.currentWindow);con('list');await z(200);return{h:heure(),dbl,gain:+(J().avance[0]-v).toFixed(3),jour:D(a).jour,donJour:D(a).donJour}};
 const x=await don();console.log('avant minuit',JSON.stringify(x));while(!(heure()>='23:00:03'&&heure()<'23:30')){con('list');await z(1000)}
 const y=await don();console.log('apres minuit',JSON.stringify(y));const we=process.argv[2]=='ven';ok('avant',x.dbl==!we&&Math.abs(x.gain-(we?.08:.16))<.002&&x.h<'23:00');ok('apres',y.dbl==we&&Math.abs(y.gain-(we?.16:.08))<.002);ok('limite du jour remise a zero',y.donJour==16&&y.jour>x.jour);
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});