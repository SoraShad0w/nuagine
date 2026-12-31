const {W,con,log,until,bot,lu,T,fin,ouvre,clic,S,lire}=require('./outils');
(async()=>{const x=Date.now()%1e5,NA='Rega'+x,NB='Regb'+x;const [A0,B]=await Promise.all([bot(NA),bot(NB)]);let A=A0;await W(1500);
let w=await ouvre(A,'/reglages');T('5 réglages activés',w&&[0,1,2,3,4].every(k=>lire(w.slots[S(8,k)]).includes('Activé')));
for(let k=0;k<5;k++)w=await clic(A,S(8,k));T('5 réglages coupés',w&&[0,1,2,3,4].every(k=>lire(w.slots[S(8,k)]).includes('Désactivé')));
await W(2500);A.dit=[];B.chat(`/mp ${NA} coucou`);T('messages privés coupés',await lu(B,'ne reçoit pas'));B.end();await W(700);const C=await bot(NB);await W(700);T('arrivées et départs coupés',!A.dit.some(m=>m.includes(NB)),A.dit.join('|'));
con('evenement lancer peche 1');await W(1500);T('annonces coupées',!A.dit.some(m=>m.includes('Concours')));T('annonces pour les autres',await lu(C,'Concours de pêche'));con('evenement arreter');
A.end();await W(700);A=await bot(NA);await W(1200);w=await ouvre(A,'/reglages');T('gardés après reconnexion',[0,1,2,3,4].every(k=>lire(w.slots[S(8,k)]).includes('Désactivé')));
w=await clic(A,S(8,0));T('un seul remis',lire(w.slots[S(8,0)]).includes('Activé')&&lire(w.slots[S(8,1)]).includes('Désactivé'));w=await clic(A,S(0,5));T('retour au menu principal',!!w&&lire(w.slots[S(6,5)]).includes('Fermer'));
T('aucune erreur au journal',!/Could not pass|Exception/.test(log()));fin()})();
