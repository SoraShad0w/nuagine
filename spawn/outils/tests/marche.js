// Peut-on faire le tour à pied sans sauter, et peut-on tomber dans le vide en marchant ou en sautant ? Calculé sur spawn.json, avec les vraies formes des blocs.
// Usage : BANC=<dossier avec node_modules/mineflayer> node marche.js      (lancer spawn.py avant)
// Pour trouver l'origine d'une chute : DEDANS=/chemin/dedans.json python3 spawn.py, puis VOIR=1 DEHORS=/chemin/dedans.json node marche.js
const path=require('path'),q=n=>require(require.resolve(n,{paths:[process.env.BANC||process.cwd()]})),Block=q('prismarine-block')('1.21.11'),reg=q('prismarine-registry')('1.21.11');
const dir=path.join(__dirname,'..','..'),J=require(path.join(dir,'spawn.json')),TOUR=require(path.join(dir,'promenade.json')),P=.25,R=.3,forme=new Map();
const boites=t=>{if(!forme.has(t)){const [n,e]=t.split('['),pr={};for(const x of (e||'').replace(']','').split(',').filter(Boolean)){const [k,v]=x.split('=');pr[k]=v==='true'?true:v==='false'?false:isNaN(v)?v:+v}let s;try{const b=reg.blocksByName[n],def=Block.fromStateId(b.defaultState,0).getProperties();s=Block.fromProperties(b.id,{...def,...pr},0).shapes}catch(x){console.log('forme inconnue',t,x.message);s=[[0,0,0,1,1,1]]}forme.set(t,n==='water'?[]:s)}return forme.get(t)};
const col=new Map();for(const [x,y,z,b] of J.blocks){const l=boites(b);if(!l.length)continue;const k=x+','+z;if(!col.has(k))col.set(k,[]);for(const s of l)col.get(k).push([x+s[0],y+s[1],z+s[2],x+s[3],y+s[4],z+s[5],/^(cherry|spruce)_leaves/.test(b)])}
const memo=new Map(),sous=(i,j)=>{const k=i*4096+j;if(memo.has(k))return memo.get(k);const x=i*P,z=j*P,l=[];for(let a=Math.floor(x-R);a<=Math.floor(x+R);a++)for(let b=Math.floor(z-R);b<=Math.floor(z+R);b++)for(const s of col.get(a+','+b)||[])if(s[0]<x+R-1e-4&&s[3]>x-R+1e-4&&s[2]<z+R-1e-4&&s[5]>z-R+1e-4)l.push([s[1],s[4],s[6]]);l.sort((a,b)=>a[0]-b[0]);memo.set(k,l);return l};
const libre=(l,a,b)=>!l.some(s=>s[0]<b-1e-4&&s[1]>a+1e-4),sol=(l,h)=>{let m=-1;for(const s of l)if(s[1]<=h+1e-4&&s[1]>m)m=s[1];return m};
const DEHORS=new Map(process.env.DEHORS?require(process.env.DEHORS).map(c=>[c[0]+','+c[1],c[2]]):[]);
const D=[[1,0],[-1,0],[0,1],[0,-1]];
/** saut : hauteur montée d'un coup ; arret(i,j,h) coupe la recherche. Rend les places atteintes et les chutes. */
function parcours(i0,j0,h0,saut,dedans){const vu=new Map(),F=[[i0,j0,h0]],chutes=[];vu.set(i0+','+j0+','+h0,null);
 for(let f=0;f<F.length;f++){const [i,j,h]=F[f],L=sous(i,j);for(const [a,b] of D){const I=i+a,Jz=j+b;if(dedans&&!dedans(I*P,Jz*P))continue;const l=sous(I,Jz);let c=null;
  if(libre(l,h,h+1.8))c=sol(l,h);else for(const s of l.map(s=>s[1]).filter(t=>t>h&&t<=h+saut+1e-4).sort((x,y)=>x-y))if(libre(l,s,s+1.8)&&libre(L,h,s+1.8)){c=s;break}
  if(c===null)continue;if(c<h-12||c<0){chutes.push([I*P,h,Jz*P]);continue}if(c>=(DEHORS.get(Math.floor(I*P)+','+Math.floor(Jz*P))??(DEHORS.size?0:1e9))){if(process.env.VOIR){let t=[],g=f,n=0;while(g!=null&&t.length<9){const [a,b,e]=F[g],p=vu.get(a+","+b+","+e);if(p==null)break;if(F[p][2]!==e)t.push(F[p].map((v,k)=>k<2?v*P:v).join("/")+">"+e);g=p}console.log("fuite",i*P,h,j*P,"->",I*P,c,Jz*P,t.join("  "))}chutes.push([i*P,h,j*P]);continue}if(l.filter(s=>s[1]===c).every(s=>s[2]))continue;/* cime d'un arbre : pas un chemin */const k=I+','+Jz+','+c;if(!vu.has(k)){vu.set(k,f);F.push([I,Jz,c])}}}
 return {vu,chutes}}
let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
// 1. le tour, sans sauter (.6 : la marche naturelle du joueur), en restant à 2,5 blocs du tracé
const pres=(x,z)=>TOUR.some(t=>Math.hypot(t[0]+.5-x,t[1]+.5-z)<2.5);
for(const [sens,l] of [['aller',TOUR],['retour',[...TOUR].reverse()]]){const perdus=[];for(let k=0;k<l.length;k++){const a=l[k],b=l[(k+1)%l.length],r=(x,z)=>Math.hypot(a[0]+.5-x,a[1]+.5-z)<3.2,h=t=>sol(sous((t[0]+.5)/P,(t[1]+.5)/P),t[2]+1.3),v=parcours((a[0]+.5)/P,(a[1]+.5)/P,h(a),.6,r).vu;if(!v.has((b[0]+.5)/P+','+(b[1]+.5)/P+','+h(b)))perdus.push(a+' vers '+b)}T(`tour complet à pied, ${sens}, sans sauter (${l.length} pas)`,!perdus.length,perdus.slice(0,8).join(' | '))}
// 2. partout où l'on va en marchant et en sautant depuis l'arrivée : jamais dans le vide
const {vu,chutes}=parcours(.5/P,12.5/P,101,1.25);const uniq=[...new Set(chutes.map(c=>c.map(Math.floor).join(' ')))];console.log(vu.size,'places atteintes');T('aucune chute dans le vide',!uniq.length,uniq.length+' endroits : '+uniq.slice(0,40).join(' | '));
if(process.env.CARTE)require('fs').writeFileSync(process.env.CARTE,JSON.stringify(uniq));
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0);
