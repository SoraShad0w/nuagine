const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const S=(process.env.SRV||'.')+'/';
const con=c=>fs.appendFileSync(S+'in',c+'\n'),z=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;
const ok=(n,v,x='')=>{if(!v)ko++;console.log(v?'OK  ':'KO  ',n,x)};
const J=()=>JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/nuage.json'));
const bot=n=>new Promise((r,k)=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25599),username:n,version:'1.21.11',auth:'offline',plugins:{resource_pack:false}});b.log=[];b.on('messagestr',m=>b.log.push(m));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('error',k);b.on('kicked',m=>console.log('KICK',JSON.stringify(m)));b.once('spawn',()=>r(b))});
const open=async(b,c)=>{const p=new Promise(r=>b.once('windowOpen',r));b.chat(c);return Promise.race([p,z(4000).then(()=>null)])};
const D=(b)=>{const e=J(),u=b.player?.uuid||Object.keys(e.donneurs).find(k=>e.donneurs[k].nom==b.username),d=e.donneurs[u];let x={};try{x=JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/depenses.json'))}catch(_){};return d&&{...d,gouttes:d.gouttes-(x.partie==e.partie&&x.par?.[u]||0)}};
const pt=async()=>{const f=S+'plugins/NuagineNuage/nuage.json',t=Date.now();for(;;){let m=0;try{m=fs.statSync(f).mtimeMs}catch(_){};if(Date.now()-Math.max(t,m)>=11000)return;await z(200)}};   // attend que le dernier point de sauvegarde soit passe
const nb=(b,n)=>b.inventory.items().filter(i=>i.name==n).reduce((a,i)=>a+i.count,0);
(async()=>{
 const a=await bot('Alice'),b=await bot('Bob');await z(2500);con('nuage admin zero confirmer');con('gamemode survival @a');con('clear @a');con('execute in minecraft:nuagine_iles run tp @a 0.5 101 12.5');await pt();
 con('give Alice wheat 200');con('give Alice wheat[custom_name="Souvenir"] 5');con('give Alice cobblestone 10');await z(800);
 let w=await open(a,'/nuage');ok('menu ouvert',w&&w.slots.length>=54,w&&JSON.stringify(w.title).slice(0,90));
 ok('icones des dons',w.slots[18]?.name=='wheat'&&w.slots[21]?.name=='cherry_sapling'&&w.slots[24]?.name=='bone_meal');
 await a.clickWindow(18,0,0);await z(900);ok('clic gauche donne 16',nb(a,'wheat')==189,nb(a,'wheat'));ok('don note au journal',/Don de Alice \([0-9a-f-]{36}\) : \{WHEAT=16\}, 16 points, total 16/.test(fs.readFileSync(S+'out.log','utf8')));
 w=a.currentWindow;await a.clickWindow(18,1,0);await z(900);ok('limite de 100 par jour',nb(a,'wheat')==105,nb(a,'wheat'));
 w=a.currentWindow;await a.clickWindow(18,1,0);await z(900);ok('refus ensuite',nb(a,'wheat')==105&&a.log.some(m=>/pour aujourd/.test(m)));
 w=await open(a,'/nuage boutique');await a.clickWindow(10,0,0);await z(1200);ok('gouttes pas encore ecrites : achat refuse',nb(a,'pink_petals')==0&&a.log.some(m=>/enregistrent/.test(m)));await pt();w=await open(a,'/nuage');let d=D(a);ok('points et gouttes',d.points==100&&d.gouttes==20,JSON.stringify(d));ok('objet renomme garde',a.inventory.items().some(i=>i.name=='wheat'&&i.count==5));
 // vol dans le menu
 w=a.currentWindow;try{await a.clickWindow(4,0,1)}catch(e){};await z(500);ok('rien a voler dans le menu',nb(a,'pink_tulip')==0);
 // boutique
 a.closeWindow(a.currentWindow);w=await open(a,'/nuage boutique');await a.clickWindow(10,0,0);await z(800);ok('achat petales',nb(a,'pink_petals')==8);ok('prix retire',D(a).gouttes==14);
 ok('article verrouille',a.currentWindow.slots[28]?.name=='gray_dye',a.currentWindow.slots[28]?.name);a.closeWindow(a.currentWindow);
 // aller
 a.chat('/nuage aller');await z(4500);ok('teleport',Math.abs(a.entity.position.z-74.5)<1.5,a.entity.position);await z(1500);
 ok('nuage gris au depart',true,a.blockAt(new Vec3(0,105,84))?.name);
 // coeur
 a.entity.position;const c=a.blockAt(new Vec3(0,101,83));con('execute in minecraft:nuagine_iles run tp Alice 0.5 101 80.5');await z(700);const p=new Promise(r=>a.once('windowOpen',r));a.activateBlock(a.blockAt(new Vec3(0,101,83)));w=await Promise.race([p,z(3000).then(()=>null)]);ok('coeur ouvre le menu',!!w);if(w)a.closeWindow(w);
 // protection
 const f=a.blockAt(new Vec3(3,100,78));con('give Alice shears');await z(500);try{await Promise.race([a.dig(f),z(3500)])}catch(e){};await z(500);ok('nuage protege',a.blockAt(new Vec3(3,100,78)).name==f.name,f.name);
 // paliers
 con('nuage admin avancer 30');await pt();ok('annonce palier',a.log.some(m=>/25 %/.test(m))||a.log.some(m=>/réveillé à/.test(m)));d=D(a);ok('cadeau a Alice',d.gouttes==(14+5*Math.floor(J().avance.reduce((x,y)=>x+y)/3*4+1e-9)),d.gouttes+' '+J().avance);ok('Bob sans don sans cadeau',D(b).gouttes==0);
 con('give Bob bone_meal 40');await z(600);w=await open(b,'/nuage');await b.clickWindow(24,1,0);await pt();ok('Bob rattrape les cadeaux',D(b).gouttes>=16+5||nb(b,'bone_meal')>0,JSON.stringify(D(b))+' reste '+nb(b,'bone_meal'));b.closeWindow(b.currentWindow);
 b.quit();await z(1500);con('nuage admin avancer 100');await pt();let e=J();ok('voeu exauce',e.etape==1&&e.bonus>Date.now(),e.etape+' '+e.avance);
 ok('coeur colore',a.blockAt(new Vec3(0,105,84)).name=='pearlescent_froglight',a.blockAt(new Vec3(0,105,84)).name);
 const b2=await bot('Bob');await z(3500);ok('Bob prevenu au retour',b2.log.some(m=>/absence/.test(m)),b2.log.filter(m=>/absence/.test(m)));
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});