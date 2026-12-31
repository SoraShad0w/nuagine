<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Maquettes menu Skyblock</title>
<meta name="claude:search" content="Trois maquettes interactives du menu principal d'un serveur Minecraft Skyblock : Lumîle (nuit dorée), Nuagine (aube rose) et Hautevent (plein jour, bois). On survole ou touche les boutons pour lire les infobulles et comparer noms, couleurs et dispositions. Style pixel et îles flottantes en voxel.">
<meta name="viewport" content="width=device-width,initial-scale=1">
<link href="https://fonts.googleapis.com/css2?family=Jersey+10&family=Rubik:wght@400;600&display=swap" rel="stylesheet">
<style>
*{box-sizing:border-box;min-width:0}
body{margin:0;background:#0f1440;color:#fff;font:17px/1.55 Rubik,system-ui,sans-serif;overflow-x:clip;color-scheme:dark}
header{padding:28px max(5vw,16px);background:#0c0e2c}
h1,h2,.tip b{font-family:"Jersey 10",monospace;font-weight:400;line-height:1.05;margin:0}
h1{font-size:44px}header p{margin:8px 0 0;max-width:66ch;color:#d5d3f2}
section{background-size:cover;background-position:center;image-rendering:pixelated;padding:44px max(5vw,16px)}
section>div{max-width:1040px;margin:auto;display:grid;grid-template-columns:416px minmax(0,1fr);gap:48px;align-items:center}
.menu{position:relative;width:100%;max-width:416px;aspect-ratio:416/480;margin:auto}
.menu img{width:100%;display:block;image-rendering:pixelated}
.menu button{position:absolute;border:0;padding:0;background:transparent;cursor:pointer}
.menu button:hover,.menu button:focus-visible,.menu button.on{background:#ffffff40;outline:2px solid #fff;outline-offset:-3px}
.tip{position:absolute;z-index:2;width:220px;padding:10px 12px;pointer-events:none;background:var(--tb);color:var(--ti);border:2px solid var(--te);box-shadow:0 0 0 2px var(--td);font-size:14px;line-height:1.4}
.tip b{display:block;font-size:24px;color:var(--th)}.tip i{display:block;font-style:normal;margin-top:6px;color:var(--th)}
.txt{background:var(--tb);color:var(--ti);border:2px solid var(--te);box-shadow:0 0 0 2px var(--td);padding:24px}
h2{font-size:52px;color:var(--th)}.txt p{margin:10px 0 0}
.sw{display:flex;margin-top:18px;border:2px solid var(--te)}.sw span{height:34px;flex:1}
@media(max-width:820px){section>div{grid-template-columns:minmax(0,1fr);gap:24px}}
</style></head><body>
<header><h1>Trois directions pour ton menu principal</h1><p>Passe la souris ou le doigt sur les boutons pour voir les infobulles. Les cases vides du bas sont l'inventaire du joueur. Textes et chiffres d'exemple.</p></header>
<main></main>
<script>{
const Z=__ZONES__;
const tips={ile:['Mon île','Niveau 12, 3 membres sur 4.','Clic : gérer mon île'],stall:['Boutique','Blocs, graines, nourriture et décorations.','Clic : ouvrir'],coins:['Marché','Achète et vends tes objets aux autres joueurs.','Clic : ouvrir'],scroll:['Quêtes','2 quêtes du jour sur 3 terminées.','Clic : voir mes quêtes'],pick:['Métiers','Mineur 8, fermier 5, bûcheron 3.','Clic : voir mes bonus'],balloon:['Visites','Découvre les îles ouvertes au public.','Clic : explorer'],team:['Équipe','Invite tes amis et règle leurs droits.','Clic : gérer'],gift:['Récompense du jour','Jour 4 : ta récompense est prête.','Clic : récupérer'],cup:['Classement des îles','Ton île est 27e.','Clic : voir le classement'],gear:['Réglages','Tableau de score, sons, messages.','Clic : modifier'],cross:['Fermer','Revenir au jeu.',''],go:['Rejoindre mon île','Téléportation en 3 secondes.','Clic : partir']};
const T=[
{k:'lumile',n:'Lumîle',v:['#12143a','#fff3cf','#f2b632','#0c0e2c','#ffd45e'],c:['#0f1440','#2b2a72','#6a4a9a','#3f8f86','#f2b632','#ffe9a0'],p:['Nuit étoilée, arbres dorés qui brillent, cadres en or. Le nom mélange « lumière » et « île ».','Disposition en mosaïque : ton île en grand, puis les destinations par ordre d’importance.','C’est la plus fidèle au style prévu dans le plan.']},
{k:'nuagine',n:'Nuagine',v:['#fff8ee','#5a2a3c','#e98a86','#b4565e','#a83c4c'],c:['#7fb4ee','#ffc3cf','#ffe6bf','#8fcf7a','#f0785a','#7a3246'],p:['Lever de soleil, cerisiers roses et nuages. Le nom mélange « nuage » et « imagine ».','Disposition symétrique : ton île au centre, trois boutons de chaque côté et un grand bouton pour la rejoindre.','C’est la plus douce et la plus détente.']},
{k:'hautevent',n:'Hautevent',v:['#f7e6bd','#54301a','#7c4a28','#3a1f10','#9c3813'],c:['#1f9fd0','#6fd0e4','#6cbf3f','#f7e6bd','#ef6a3a','#7c4a28'],p:['Plein jour, bois sculpté et parchemin, touches orange. Le nom évoque un village perché dans le vent.','Disposition en liste : les destinations à gauche, ton île en grand à droite.','C’est la plus rapide à lire et la plus aventure.']}];
document.querySelector('main').innerHTML=T.map(t=>`<section id="${t.k}" style="background-image:url(${t.k}-fond.png);--tb:${t.v[0]};--ti:${t.v[1]};--te:${t.v[2]};--td:${t.v[3]};--th:${t.v[4]}"><div><div class="menu"><img src="${t.k}.png" alt="Maquette du menu ${t.n}">${Z[t.k].map(z=>`<button aria-label="${tips[z.k][0]}" data-k="${z.k}" style="left:${z.b[0]}%;top:${z.b[1]}%;width:${z.b[2]}%;height:${z.b[3]}%"></button>`).join('')}<div class="tip" hidden></div></div><div class="txt"><h2>${t.n}</h2>${t.p.map(x=>`<p>${x}</p>`).join('')}<div class="sw">${t.c.map(c=>`<span style="background:${c}"></span>`).join('')}</div></div></div></section>`).join('');
document.querySelectorAll('.menu').forEach(m=>{const tip=m.querySelector('.tip');
 const show=b=>{const t=tips[b.dataset.k];tip.innerHTML=`<b>${t[0]}</b>${t[1]}${t[2]?`<i>${t[2]}</i>`:''}`;tip.hidden=false;
  m.querySelectorAll('.on').forEach(x=>x.classList.remove('on'));b.classList.add('on');
  tip.style.left=Math.max(0,Math.min(m.clientWidth-tip.offsetWidth,b.offsetLeft+b.offsetWidth/2-20))+'px';tip.style.top=b.offsetTop+b.offsetHeight+4+'px'};
 const hide=()=>{tip.hidden=true;m.querySelectorAll('.on').forEach(x=>x.classList.remove('on'))};
 m.querySelectorAll('button').forEach(b=>{b.onpointerenter=b.onfocus=b.onclick=()=>show(b)});m.onpointerleave=e=>{if(e.pointerType==='mouse')hide()};
});
show0:{const b=document.querySelector('#lumile [data-k=scroll]');b.onclick()}
}</script></body></html>
