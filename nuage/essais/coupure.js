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
// Objets sortis d'un coffre et donnes, achat en meme temps, puis coupure brutale. Lancer « avant <ms> [stop] » (stop = arret normal), redemarrer, lancer « apres ».
// Il faut dons-par-jour a 1000 dans la config du serveur d'essai.
const X='500 150 0',log=()=>fs.readFileSync(S+'out.log','utf8').replace(/\x1b\[[0-9;]*m/g,'').split('\n');
(async()=>{const a=await bot('Alice');await z(2500);
 if(process.argv[2]=='avant'){
  con('nuage admin zero confirmer');con('gamemode survival Alice');con('clear Alice');con(E+'forceload add 500 0');await z(1500);con(E+`setblock ${X} chest{Items:[{Slot:0b,id:"minecraft:wheat",count:64}]} replace`);
  con('give Alice bone_meal 50');await z(600);await open(a,'/nuage');await a.clickWindow(24,1,0);await z(600);a.closeWindow(a.currentWindow);await pt();const d=D(a);ok('depart : 100 points, 20 gouttes',d?.points==100&&d.gouttes==20,JSON.stringify(d));
  con(E+`item replace block ${X} container.0 with air`);con('give Alice wheat 64');await z(300);await open(a,'/nuage');await a.clickWindow(18,1,0);await z(150);await open(a,'/nuage boutique');await a.clickWindow(10,0,0);
  await z(+process.argv[3]);const p=nb(a,'pink_petals'),w=nb(a,'wheat');if(process.argv[4]=='stop'){con('stop');await z(12000)}else require('child_process').execSync('kill -9 '+fs.readFileSync(S+'java.pid'));console.log('coupe apres',process.argv[3],'ms : ble',w,'petales',p);process.exit()}
 con(E+`data get block ${X} Items`);await z(800);const l=log().filter(x=>/has the following block data/.test(x)).pop()||'',coffre=+((l.match(/count: (\d+)/)||[0,0])[1]);
 const d=D(a),brut=J().donneurs[a.player.uuid]||Object.values(J().donneurs)[0],dons=d.points-100,ble=nb(a,'wheat'),pet=nb(a,'pink_petals'),dep=brut.gouttes-d.gouttes;
 console.log("   "+l.slice(-90));console.log(`   coffre ${coffre} (${l?'lu':'NON LU'}) + inventaire ${ble} + points ${dons} ; petales ${pet}, gouttes depensees ${dep}`);
 ok('coffre lu',!!l);ok('aucun ble copie',coffre+ble+dons<=64);ok('aucun ble perdu',coffre+ble+dons>=64);ok('aucun achat gratuit',dep>=pet/8*6);console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});
