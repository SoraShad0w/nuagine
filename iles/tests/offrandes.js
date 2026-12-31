// Offrandes de NuagineArbre. « offrandes.js » finit par un don ; tuer le serveur AUSSITÔT (kill -9), relancer, puis « offrandes.js 2 NOM » : l'or est soit offert, soit dans l'inventaire, jamais les deux, jamais perdu.
const {W,con,log,until,bot,lu,T,fin,ouvre,clic,fen,S,lire,solde}=require(process.env.OUTILS||'../../vie/tests/outils');
const loin=b=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200,E='execute in minecraft:nuagine_iles run ';
// compté par le serveur : le robot voit mal son inventaire quand un menu est ouvert
const compte=async(b,o)=>{const n=log().length;con(`clear ${b.username} ${o} 0`);const m=await until(()=>/Found (\d+) matching|No items were found/.exec(log().slice(n)),3000);return m&&m[1]?+m[1]:0};
const MIN=S(0,0),BUC=S(3,0),PET=S(6,4),PRET=S(4,4);
const envies=async b=>{const w=await ouvre(b,'/ile arbre');return clic(b,w.slots.slice(0,45).findIndex(i=>/Ses envies/.test(lire(i))))};
const pour=async(b,s)=>{const w=await envies(b);const t=lire(w.slots.slice(0,45).filter(i=>i&&(s===PET?/pétales/:s===MIN?/charbons|fer/:/bûches/).test(lire(i)))[0]);b.closeWindow(w);await W(150);return t};
const rang=(w,re)=>w.slots.slice(0,45).findIndex(i=>re.test(lire(i)));
const offre=async(b,re,n=1)=>{const w=await envies(b),s=rang(w,re);for(let k=0;k<n;k++)b._client.write('window_click',{windowId:w.id,stateId:w.stateId??0,slot:s,mouseButton:0,mode:0,changedSlots:[],cursorItem:undefined});await W(700)};
const oui=async b=>{const w=b.currentWindow,s=w.slots.slice(0,54).findIndex(i=>/Oui|Confirmer/i.test(lire(i)));if(s<0)return false;await clic(b,s);await W(300);return true};
(async()=>{if(process.argv[2]==='2'){const A=await bot(process.argv[3]);await W(2500);const or=await compte(A,'gold_ingot'),t=await pour(A,MIN),d=+(/([\d ]+) sur 64 lingots d'or/.exec(t)||[0,'0'])[1].replace(/ /g,'');T('après la coupure : ni perdu ni doublé',or+d===70,`inventaire ${or}, offert ${d}`);T('âge gardé',/sur 128 lingots de fer/.test(t),t);T('journal',!/Could not|Exception/.test(log()));return fin()}
const x=Date.now()%1e5,NA='Ofa'+x,NB='Ofb'+x,[A,B]=await Promise.all([bot(NA),bot(NB)]);await W(1000);A.chat('/ile creer cerisier');await until(()=>loin(A),15000);await W(1300);con(`nuagine argent ${NA} definir 10000`);
const p=A.entity.position.floored();con(E+`fill ${p.x-3} ${p.y-1} ${p.z-3} ${p.x+8} ${p.y-1} ${p.z+3} grass_block`);con(E+`fill ${p.x-3} ${p.y} ${p.z-3} ${p.x+8} ${p.y+4} ${p.z+3} air`);con(E+`tp ${NA} ${p.x+.5} ${p.y} ${p.z+.5}`);await W(500);
let w=await ouvre(A,'/ile arbre');await A.clickWindow(rang(w,/Planter/),0,0);await lu(A,'Regarde');for(let k=0;k<12;k++){A._client.write('look',{yaw:-90,pitch:Math.atan2(1.62,5)*57.2958,flags:{onGround:true,hasHorizontalCollision:false}});await W(50)}A.swingArm('right');T('planté',await lu(A,'est planté'),A.dit.join('|'));
A.chat('/ile inviter '+NB);await W(500);B.chat('/ile accepter');await W(800);
// âge 1 : charbon, avec un objet renommé et des clics en rafale
con(`clear ${NA}`);await offre(A,/charbons/);T('rien sur soi : refusé',await lu(A,'Tu n\'as rien sur toi'));
con(`give ${NA} coal 40`);con(`give ${NA} coal[custom_name="Relique"] 5`);await W(400);await offre(A,/charbons/,6);T('32 charbons pris, pas un de plus',await compte(A,'coal')===13,await compte(A,'coal'));T('envie comblée annoncée à l\'équipe',await lu(B,'Envie comblée'),B.dit.join('|'));T('annoncée une fois',A.dit.filter(m=>m.includes('Envie comblée')).length===1);
con(`clear ${NA} coal`);con(`give ${NA} oak_log 10`);con(`give ${NB} cherry_log 30`);await W(400);await Promise.all([offre(A,/bûches/,3),offre(B,/bûches/,3)]);await W(300);const l=await compte(A,'oak_log')+await compte(B,'cherry_log');T('deux membres ensemble : 32 bûches en tout',l===8,l);
const s=await solde(A);await offre(A,/Des pétales/);T('pétales : confirmation',await oui(A));await W(300);T('100 pétales payés',s-await solde(A)===100);T('prêt annoncé après la sauvegarde',await lu(A,'est prêt à grandir',20000));
con(`give ${NA} wheat 40`);await W(300);w=await envies(A);T('quatrième envie : inutile',!/offrir ce que/.test(w.slots.slice(0,45).map(lire).join()));const g=rang(w,/Faire grandir/);A.clickWindow(g,0,0).catch(()=>{});T('âge 2 par les offrandes',await lu(A,'âge 2',12000),A.dit.join('|'));T('blé intact',await compte(A,'wheat')===40);
T('envies suivantes à zéro',/0 sur 64 lingots de fer/.test(await pour(A,MIN)),await pour(A,MIN));await W(2500);
// vers l'âge 3, puis l'or demande une confirmation
con(`give ${NA} iron_ingot 64`);con(`give ${NA} coal 64`);con(`give ${NA} birch_log 160`);await W(400);await offre(A,/lingots de fer/);await offre(A,/bûches/);await offre(A,/Des pétales/);await oui(A);A.dit=[];T('prêt pour l\'âge 3',await lu(A,'est prêt à grandir',20000));w=await envies(A);A.clickWindow(rang(w,/Faire grandir/),0,0).catch(()=>{});T('âge 3',await lu(A,'âge 3',12000));await W(2500);
con(`give ${NA} gold_ingot 70`);con('save-all flush');await W(4000);await offre(A,/lingots d'or/);T('or : pas pris sans confirmation',await compte(A,'gold_ingot')===70);T('or : confirmation',await oui(A));T('64 lingots pris',await compte(A,'gold_ingot')===6,await compte(A,'gold_ingot'));
T('journal',!/Could not|Exception/.test(log()),log().split('\n').find(l=>/Could not|Exception/.test(l)));console.log('SUITE',NA);fin()})();
