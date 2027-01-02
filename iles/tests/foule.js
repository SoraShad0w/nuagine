// DUREE=52000 : mesure plus longue, en millisecondes.
// « mesure calme » : pas d'offrandes.
// Charge : 20 robots, chacun sur son île. « foule.js iles » crée les îles ; ensuite, arbres plantés dans la base serveur arrêté (foule.py), puis « foule.js mesure ».
const {W,con,log,until,bot,ouvre,clic,lire}=require(process.env.OUTILS||'../../vie/tests/outils');const N=20,loin=b=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200;
(async()=>{const l=[];for(let k=0;k<N;k+=5)l.push(...await Promise.all([0,1,2,3,4].map(j=>bot('Foule'+(k+j)))));
if(process.argv[2]==='iles'){for(const b of l){b.chat('/ile creer cerisier');await W(450)}await until(()=>l.every(loin),25000);console.log('îles :',l.filter(loin).length);con('save-all flush');await W(4000);process.exit()}
l.forEach(b=>{b.chat('/ile')});await until(()=>l.every(loin),15000);await W(12000);const octets=()=>l.reduce((a,b)=>a+b._client.socket.bytesRead,0),n=t=>l.reduce((a,b)=>a+Object.values(b.entities).filter(e=>e.name===t).length,0);
const o=octets(),d=Date.now();l.forEach(b=>b.setControlState('jump',true));
if(!process.argv[3])await Promise.all(l.map(async(b,k)=>{await W(k*150);for(let t=0;t<3;t++){con(`give ${b.username} oak_log 5`);try{let w=await ouvre(b,'/ile arbre');w=await clic(b,w.slots.slice(0,45).findIndex(i=>/Ses envies/.test(lire(i))));await clic(b,w.slots.slice(0,45).findIndex(i=>/bûches/.test(lire(i))));await W(300);if(b.currentWindow)b.closeWindow(b.currentWindow)}catch(e){console.log(b.username,e.message)}await W(3500)}}));
await W(Math.max(0,(+process.env.DUREE||20000)-(Date.now()-d)));con('mspt');await W(800);
console.log(l.map(b=>b.username.slice(5)+':'+b.entity.position.floored()+'='+Object.values(b.entities).filter(e=>e.name==='item_display').length).join(' '));
console.log('sur leur île :',l.filter(loin).length,'; pièces reçues :',n('item_display'),'; Ko/s par joueur :',((octets()-o)/(Date.now()-d)/N*1000/1024).toFixed(2));console.log(log().replace(/\x1b\[[0-9;]*m/g,'').split('\n').filter(x=>/tick times|◴/.test(x)).slice(-2).join('\n'));console.log('offrandes :',(log().match(/Offrande :/g)||[]).length,'; erreurs :',(log().match(/Exception|Could not/g)||[]).length);process.exit()})();
