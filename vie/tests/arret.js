// « arret.js 1 », arrêter et relancer le serveur, puis « arret.js 2 NOM solde » (affichés au premier passage) : départ prévu au calendrier, et gains donnés si le serveur s'arrête en plein événement.
const {W,con,log,until,bot,lu,T,fin,solde,BANC}=require('./outils');const fs=require('fs'),C=BANC+'/srv/plugins/NuagineEvenements/config.yml';
(async()=>{if(process.argv[2]==='2'){const A=await bot(process.argv[3]);await W(1500);T('gains donnés malgré l\'arrêt',await solde(A)>+process.argv[4]+4);T('aucune erreur au journal',!/Could not|Exception/.test(log()));return fin()}
const NA='Arr'+Date.now()%1e6,A=await bot(NA);await W(1500);const v=fs.readFileSync(C,'utf8'),d=new Date(Date.now()+(new Date().getSeconds()>48?2:1)*60000);
fs.writeFileSync(C,v.replace(/calendrier:\n/,`calendrier:\n  - chaque-jour ${d.toLocaleTimeString('fr-FR',{timeZone:'Europe/Paris',hour:'2-digit',minute:'2-digit'})} pluie\n`));con('nuagine recharger');
T('départ à l\'heure prévue',await lu(A,'Pluie de pétales pendant',75000));fs.writeFileSync(C,v);const s=await solde(A);con(`execute in minecraft:nuagine_iles run kill @e[type=item,x=0,y=100,z=12,distance=..60]`);
await until(()=>{const f=Object.values(A.entities).find(e=>e.name==='item');if(f&&A.entity.position.distanceTo(f.position)>1){const p=f.position;con(`execute in minecraft:nuagine_iles run tp ${NA} ${p.x.toFixed(2)} ${p.y.toFixed(2)} ${p.z.toFixed(2)}`)}return false},9000);
console.log('SUITE',NA,s);con('stop');await W(500);fin()})();
