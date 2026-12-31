const {W,con,log,until,bot,lu,T,fin,ouvre,clic,S,lire,solde,compte,BANC}=require('./outils');const fs=require('fs'),C=BANC+'/srv/plugins/NuagineCadeau/config.yml';
const regle=async(z,m)=>{fs.writeFileSync(C,fs.readFileSync(C,'utf8').replace(/fuseau: \S+/,'fuseau: '+z).replace(/minutes-de-jeu: \d+/,'minutes-de-jeu: '+m));con('nuagine recharger');await W(600)};
(async()=>{const NA='Cad'+Date.now()%1e6;await regle('Pacific/Midway',10);let A=await bot(NA);await W(1500);
let w=await ouvre(A,'/cadeau');T('flèche sur le jour 1',/Aujourd'hui : jour 1/.test(lire(w.slots[S(1,0)]))&&w.slots.slice(0,9).filter(Boolean).length===1,lire(w.slots[S(1,0)]));T('7 jours montrés',w&&w.slots.slice(S(1,1),S(8,1)).filter(Boolean).length===7);T('attente du premier cadeau',lire(w.slots[S(1,1)]).includes('Joue encore'),lire(w.slots[S(1,1)]));
let a=await solde(A);w=await ouvre(A,'/cadeau');await clic(A,S(1,1));T('bouton en attente',lire(w.slots[S(4,3)]).includes('Reviens plus tard'),lire(w.slots[S(4,3)]));T('refusé trop tôt',await lu(A,'avant ton premier')&&await solde(A)===a);
await regle('Pacific/Midway',0);T('prévenu',await lu(A,"t'attend"));
// double clic et clics en rafale sur la même fenêtre
w=await ouvre(A,'/cadeau');for(let k=0;k<6;k++)A._client.write('window_click',{windowId:w.id,stateId:w.stateId??0,slot:S(1,1),mouseButton:0,mode:0,changedSlots:[],cursorItem:undefined});
await W(1500);T('rafale : un seul cadeau',await solde(A)===a+50,await solde(A)+' '+a);T('un seul lot de pain',compte(A,'bread')===4,compte(A,'bread'));
for(let k=0;k<3;k++){w=await ouvre(A,'/cadeau');await clic(A,S(1,1))}T('déjà pris',await solde(A)===a+50);
w=await ouvre(A,'/cadeau');T('demain affiché',lire(w.slots[S(2,1)]).includes('Demain'),lire(w.slots[S(2,1)]));T('compte à rebours',/Prochain cadeau dans \d+ (h|min)/.test(lire(w.slots[S(4,3)])),lire(w.slots[S(4,3)]));
A.end();await W(700);A=await bot(NA);await W(1500);w=await ouvre(A,'/cadeau');await clic(A,S(1,1));await clic(A,S(4,3));T('reconnexion : rien de plus',await solde(A)===a+50);
// le jour change (fuseau 25 h plus loin), l'inventaire est plein, puis l'horloge revient en arrière
con(`give ${NA} stone ${64*36}`);await W(700);await regle('Pacific/Kiritimati',0);w=await ouvre(A,'/cadeau');await clic(A,S(2,1));T('la flèche avance, et reste une fois pris',/jour 2/.test(lire((await ouvre(A,'/cadeau')).slots[S(2,0)])));T('jour suivant',await solde(A)===a+110,await solde(A));
T('inventaire plein : posé aux pieds',await until(()=>Object.values(A.entities).some(e=>e.name==='item')));A.closeWindow(A.currentWindow);await W(300);con(`clear ${NA} stone`);await until(()=>compte(A,'bone_meal')===16,4000);T('récupéré ensuite',compte(A,'bone_meal')===16,compte(A,'bone_meal'));
await regle('Pacific/Midway',0);w=await ouvre(A,'/cadeau');await clic(A,S(3,1));await clic(A,S(4,3));T('horloge qui recule : rien',await solde(A)===a+110);
w=await ouvre(A,'/menu');T('bouton du menu principal',w&&w.slots.slice(0,54).some(i=>lire(i).includes('Cadeau du jour')||lire(i).includes('Prochain cadeau')));
await regle('Europe/Paris',10);con('save-all');T('aucune erreur au journal',!/Could not pass|Exception/.test(log()));fin()})();
