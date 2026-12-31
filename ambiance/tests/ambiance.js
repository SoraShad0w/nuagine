// Ambiances : débloquer, choix, visiteur, réglage, sortie de l'île, événement, suppression. « ambiance.js », relancer le serveur, puis « ambiance.js 2 NOM » (affiché) : tout est gardé. Mêmes outils et même banc que vie/tests, plus le petit plugin essai/ à compiler et à poser dans srv/plugins.
const {W,con,log,until,bot,lu,T,fin,ouvre,clic,fen,S,lire}=require('../../vie/tests/outils');
const CER=S(0,1),LUC=S(5,1),VOIR=S(8,2);
const espion=b=>{b.h=null;b.fx=[];b._client.on('update_time',d=>{b.h={age:Number(d.age),jour:Number(d.time),court:d.tickDayTime}});b._client.on('world_particles',d=>b.fx.push(d.particle?.type??d.particleId))};
const heure=b=>((b.h.jour%24000)+24000)%24000,vu=(b,t,ms=2500)=>until(()=>b.h&&!b.h.court&&Math.abs(heure(b)-t)<3,ms),normale=(b,ms=2500)=>until(()=>b.h&&b.h.court!==false,ms);
const n=async b=>{b.fx=[];await W(1200);return b.fx.length};

const maison=async b=>{b.chat('/ile');await until(()=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200,12000);await W(700)};
(async()=>{if(process.argv[2]==='2'){const A=await bot(process.argv[3]);espion(A);await W(1500);await maison(A);T('ambiance gardée après redémarrage',await vu(A,6000),JSON.stringify(A.h));con(`nuagine supprimer ${process.argv[3]} confirmer`);await W(1500);T('île effacée : heure rendue',await normale(A));T('journal',!/Could not|Exception/.test(log()));return fin()}
const x=Date.now()%1e5,NA='Ama'+x,NB='Amb'+x;const [A,B]=await Promise.all([bot(NA),bot(NB)]);espion(A);espion(B);con('gamerule minecraft:advance_time true');await W(1500);
A.chat('/ile creer cerisier');await until(()=>Math.abs(A.entity.position.x)+Math.abs(A.entity.position.z)>200,12000);await W(1500);T('heure normale au départ',await normale(A));
const deb=async(q,c)=>{const k=log().length;con(`essaideb ${q} ${c}`);await W(500);return (log().slice(k).match(/DEB (.*)/)||[])[1]?.trim()};
let w=await ouvre(A,'/ile ambiance');T('bloquée : dit comment l\'avoir',/Arbre-cœur l'offre à l'âge 2/.test(lire(w.slots[CER]))&&/l'âge 6/.test(lire(w.slots[S(5,4)])),lire(w.slots[CER]));
await A.clickWindow(CER,0,0);await W(500);T('clic sur une bloquée : rien',await normale(A));A.closeWindow(A.currentWindow);
T('débloquer',await deb(NA,'cerisier')==='true true');T('rappel sans effet',await deb(NA,'cerisier')==='false true');T('île inexistante refusée',await deb('0','aube')==='false false');T('nom inconnu refusé',/inconnue/.test(await deb(NA,'xx')));T('débloquée mais pas allumée',await normale(A));
w=await ouvre(A,'/ile ambiance');w=await clic(A,CER);T('choisie : plein jour',await vu(A,6000),JSON.stringify(A.h));T('menu : active',/Active/.test(lire(w.slots[CER])));T('pétales envoyés',await n(A)>3);
await deb(NA,'lucioles');w=await ouvre(A,'/ile ambiance');await clic(A,LUC);T('changer : la nuit',await vu(A,17500));T('lucioles envoyées',await n(A)>3);w=await ouvre(A,'/ile ambiance');await clic(A,CER);T('retour au cerisier',await vu(A,6000));
// visiteur
A.chat('/ile ouvrir');await W(500);B.dit=[];B.chat('/ile visiter '+NA);await until(()=>Math.abs(B.entity.position.x)+Math.abs(B.entity.position.z)>200,12000);T('visiteur : même ciel',await vu(B,6000),JSON.stringify(B.h));T('visiteur : effets',await n(B)>3);
w=await ouvre(B,'/reglages');await B.clickWindow(S(7,5),0,0);T('réglage : coupé pour le visiteur',await normale(B));await W(400);T('plus aucun effet',await n(B)<3,B.fx.length);T('le chef le voit toujours',A.h.court===false&&await n(A)>3);
w=await ouvre(B,'/reglages');await B.clickWindow(S(7,5),0,0);T('réglage : remis',await vu(B,6000));B.closeWindow(B.currentWindow);B.chat('/ile ambiance');await W(500);T('visiteur sans île : rien à choisir',!B.currentWindow||!B.currentWindow.slots.slice(0,54).some(i=>lire(i).includes('Débloquée')));if(B.currentWindow)B.closeWindow(B.currentWindow);
B.chat('/spawn');await until(()=>Math.abs(B.entity.position.x)+Math.abs(B.entity.position.z)<200,12000);T('spawn : heure rendue',await normale(B));
// événement : tout s'efface puis revient
con('evenement lancer bois 2');T('événement : heure rendue',await normale(A));await W(400);T('événement : effets coupés',await n(A)<3,A.fx.length);con('evenement arreter');T('après : ambiance revenue',await vu(A,6000));
// éteindre, rallumer
w=await ouvre(A,'/ile ambiance');w=await clic(A,CER);T('éteinte',await normale(A));w=await clic(A,CER);T('rallumée',await vu(A,6000));
A.end();await W(600);const A2=await bot(NA);espion(A2);await W(1500);await maison(A2);T('gardée après reconnexion',await vu(A2,6000));
T('journal',!/Could not pass|Exception/.test(log()));console.log('SUITE',NA);fin()})();
