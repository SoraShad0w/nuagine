// Titres des métiers (NuagineMetiers 1.1 avec 200 niveaux) : /titre et l'affichage devant le nom.
const {W,con,log,until,bot,lu,T,fin}=require('./outils');
(async()=>{const NA='Tit'+Date.now()%1e5,A=await bot(NA);await W(1500);
A.chat('/titre');T('aucun titre au départ',await lu(A,'pas encore gagné de titre'));
con(`metiers xp ${NA} mineur 9000`);await W(700);A.dit.length=0;A.chat('/titre');T('Apprenti mineur gagné',await lu(A,'Apprenti mineur'));T('Maître pas encore',!A.dit.some(x=>x.includes('Maître')));
A.chat('/titre maitre-mineur');T('titre non gagné refusé',await lu(A,"Tu n'as pas ce titre"));
for(let k=0;k<13;k++)for(const m of ['bucheron','eleveur'])con(`metiers xp ${NA} ${m} 999999`);await W(1500);A.dit.length=0;A.chat('/titre');T('accents et légendes',await lu(A,'Apprenti bûcheron')&&await lu(A,'Maître éleveur')&&await lu(A,'Légende des forêts')&&await lu(A,'Légende des troupeaux'),A.dit.join('|'));
A.chat('/titre legende-eleveur');T('choisi',await lu(A,'Titre choisi : Légende des troupeaux'));await W(3500);A.dit.length=0;A.chat('bonjour les nuages');T('devant le nom',await until(()=>A.dit.some(x=>/Légende des troupeaux.*Tit\d+.*bonjour/.test(x)),3000),A.dit.join('|'));
A.chat('/titre aucun');T('retiré',await lu(A,'Aucun titre devant'));T('journal',!/Could not pass|Exception/.test(log()));fin()})();
