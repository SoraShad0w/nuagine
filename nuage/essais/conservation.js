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
 // 1. inventaire modifié pendant le clic
 for(const cas of ['clear console','jeter','fermer']){await neuf();con('give Alice wheat 64');await z(500);await open(a,'/nuage');
  const cl=a.clickWindow(18,1,0).catch(()=>{});if(cas=='clear console')con('clear Alice wheat 40');if(cas=='jeter')a._client.write('block_dig',{status:3,location:{x:0,y:0,z:0},face:0,sequence:0});if(cas=='fermer')a._client.write('close_window',{windowId:a.currentWindow.id});
  await cl;await pt();con('clear Alice wheat 0');await z(400);const L=fs.readFileSync(S+'out.log','utf8').split('\n').filter(l=>/matching item|No items were found/.test(l)).pop(),reste=+(L.match(/Found (\d+)/)||[0,0])[1],pts=D(a)?.points||0,jete=sol(a).reduce((x,i)=>x+i.count,0);
  const total=reste+pts+jete;ok('conservation, '+cas,cas=='clear console'?(total==64-40||total==64&&pts==64||total==24):total==64,`inventaire ${reste} + points ${pts} + sol ${jete}`);if(a.currentWindow)a.closeWindow(a.currentWindow)}
 // 2. double clic rapide
 await neuf();con('give Alice wheat 64');await z(500);await open(a,'/nuage');const id=a.currentWindow.id;for(let i=0;i<4;i++)a._client.write('window_click',{windowId:id,stateId:0,slot:18,mouseButton:0,mode:0,changedSlots:[],cursorItem:undefined});await pt();con('clear Alice wheat 0');await z(400);
 {const L=fs.readFileSync(S+'out.log','utf8').split('\n').filter(l=>/matching item|No items were found/.test(l)).pop(),r=+(L.match(/Found (\d+)/)||[0,0])[1];ok('4 clics colles',r+D(a).points==64,`inventaire ${r} + points ${D(a).points}`)}
 // 3. deux derniers dons simultanés + menu périmé
 await neuf();con('nuage admin avancer 95');await z(1500);con('give Alice cherry_sapling 20');con('give Alice bone_meal 20');con('give @a wheat 50');con('give @a cobblestone 60');await z(700);
 await open(a,'/nuage');await a.clickWindow(21,1,0);await z(700);await a.clickWindow(24,1,0);await z(700);await open(b,'/nuage');const av=[nb(a,'wheat'),nb(b,'wheat')];
 await Promise.all([a.clickWindow(18,1,0).catch(()=>{}),b.clickWindow(18,1,0).catch(()=>{})]);await pt();
 const j=J(),pris=100-nb(a,'wheat')-nb(b,'wheat');ok('un seul voeu exauce',j.etape==1&&som(j)==0,j.etape+' '+j.avance);ok('ble pris juste ce qu il faut',pris==10,'pris '+pris);ok('pierre intacte',nb(a,'cobblestone')==60&&nb(b,'cobblestone')==60,nb(a,'cobblestone')+' '+nb(b,'cobblestone'));
 const an=a.log.filter(m=>/Vœu exaucé/.test(m)).length;ok('une seule annonce',an==1,an);console.log('messages Bob',b.log.filter(m=>/Grand Nuage ›/.test(m)));
 console.log('gouttes',D(a).gouttes,D(a).cadeaux,D(b)?.gouttes,D(b)?.points);
 // 4. plantes rares
 con('nuage admin avancer 40');let w=await open(a,'/nuage boutique');console.log('rayon jardin',[28,29,30,31,32,33,34].map(i=>w.slots[i]?.name));
 await pt();fs.writeFileSync('avant.json',JSON.stringify(J()));console.log('avant arret',J().etape,J().avance);console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});