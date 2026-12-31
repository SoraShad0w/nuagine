// Absences et coupures au mauvais moment. retour.js 1 : absents pendant la dernière scène, départs annulés ; finit par PRET <nom>. Couper alors le serveur (kill -9), le relancer, puis retour.js 2 <nom>.
const C=require('./commun.js'),{T,W,con,until,mk,said,etat}=C;
const coffres=b=>b.log.filter(m=>m.includes("Le coffre s'ouvre")).length,barres=b=>{b.barres=new Set();b.on('bossBarCreated',x=>b.barres.add(x.entityUUID));b.on('bossBarDeleted',x=>b.barres.delete(x.entityUUID));return b};
const jusquAuVeilleur=async l=>{con('aventure essai salle '+l[0].username+' 5');await W(1800);await C.veilleur(l)};
(async()=>{
if(process.argv[2]==='1'){
const I=Date.now()%1e5,A='Ra'+I,B='Rb'+I;let a=await mk(A),b=await mk(B);await W(1200);a.chat('/aventure inviter '+B);await said(b,"t'invite");b.chat('/aventure accepter');await said(a,'rejoint le groupe');
a.chat('/aventure partir');await until(()=>etat(a),5000);await W(5000);await jusquAuVeilleur([a,b]);T('dernière scène',(await etat(a)).salle==='fin');const t=Date.now();b.quit();await W(1500);a.quit();
b=await mk(B);T('invité à revenir',await said(b,"t'attend encore",0,6000));b.chat('/aventure reprendre');T('revenu avant le coffre : payé',await said(b,'Le coffre s',0,20000));await W(Math.max(0,22000-(Date.now()-t)));
a=await mk(A);await W(1000);a.chat('/aventure reprendre');T('revenu après le coffre : payé',await said(a,'Le coffre s',0,8000));b.chat('/aventure reprendre');await W(1500);T('une seule fois chacun',coffres(a)===1&&coffres(b)===1);
a.chat('/aventure quitter');b.chat('/aventure quitter');await W(3000);
// partir annulé pendant le chargement : seul, puis à deux
barres(a);barres(b);a.chat('/aventure quitter');await W(500);b.chat('/aventure quitter');await W(500);const na=a.log.length;a.chat('/aventure partir');a.chat('/aventure quitter');await W(3000);T('parti seul pendant le chargement : au spawn',await C.monde(a)==='nuagine_iles'&&!await etat(a)&&a.barres.size===0,await C.monde(a)+' '+a.barres.size);
a.chat('/aventure inviter '+B);await said(b,"t'invite",b.log.length-1);b.chat('/aventure accepter');await said(a,'rejoint le groupe',na);await W(300);a.chat('/aventure partir');await W(60);b.chat('/aventure quitter');await W(5000);
T('à deux : l’un part, l’autre joue',await C.monde(b)==='nuagine_iles'&&b.barres.size===0&&!!await etat(a),await C.monde(b)+' '+b.barres.size);a.chat('/aventure quitter');await W(1500);
const c=await mk('Rc'+I);await W(1000);c.chat('/aventure partir');await until(()=>etat(c),5000);await W(5000);con('aventure essai salle '+c.username+' 4');await W(1800);await C.souvenir(c,0);await until(async()=>(await etat(c)).salle==='veilleur',5000);await W(500);await C.veilleur(c);T('dernière scène, avant la coupure',(await etat(c)).salle==='fin'&&!coffres(c));console.log(C.ko?'ECHEC':'TOUT OK');console.log('PRET '+c.username);process.exit()}
const c=await mk(process.argv[3]);T('prévenu de la reprise',await said(c,'tu peux repartir de : Le Veilleur',0,6000),c.log.join('|'));c.chat('/aventure partir');c.chat('/aventure partir');c.chat('/aventure reprendre');T('deux départs de suite : patienter',await said(c,'se prépare',0,2000));await until(()=>etat(c),5000);await W(5000);T('repart du Veilleur',(await etat(c))?.salle==='veilleur');
await C.veilleur(c);T('payé après la coupure',await said(c,"Le coffre s'ouvre : 900",0,20000));C.fin()})();
