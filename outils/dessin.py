import random, math, json, os
from PIL import Image, ImageDraw, ImageFilter
from voxel import *
import textes
J=textes.Lettres
common=dict(metal='#8fe0ee',metal2='#3f9fc0',trunk='#6d4630',beam='#5b3a2a',door='#6a4128')
TH={
'lumile':dict(common,name='Lumîle',grass=['#3f8f86','#4a9d8e','#37827e'],dirt=['#6b4a5a','#5e4152'],stone=['#565a86','#4c5079','#626796'],ore=['#ffd45e','#7ce8ff'],oreglow=True,
  leaves=['#ffc94d','#ffb52e','#ffdd78'],leafglow=True,wall='#e6d2b8',roof='#4a4f9a',roof2='#5a60b0',light='#ffe07a',water=['#4fb8f0','#6accff'],foam='#d8f5ff',path='#b99a78',soil='#5a3a3a',crop=['#ffd45e','#9ade8a'],flower=['#ffe9a0','#b9a3ff','#4a9d8e'],
  accent='#f2b632',accent2='#b97a1c',pop='#7a6bf0',sky=['#0f1440','#2b2a72','#6a4a9a'],frame='#1a1c4a',edge='#f2b632',edge2='#8a5a1a',hi='#ffe9a0',card=['#2c3080','#46409c'],ink='#fff3cf',dark='#0c0e2c',slot='#12143a',slotb='#3a3c86',star=True,cloud='#4a4796',tint=(.96,.94,1.06)),
'nuagine':dict(common,name='Yunori',grass=['#8fcf7a','#9bd985','#83c571'],dirt=['#b07a5e','#a06c54'],stone=['#b9a0b4','#a88fa8','#c8b0c0'],ore=['#ff9db8','#ffffff'],
  leaves=['#ff9fc0','#ffb4cf','#f788ae'],wall='#fff3e4',roof='#e0685e',roof2='#ee7d6c',light='#fff0a0',water=['#6fd0e8','#8fe0f2'],foam='#ffffff',path='#e2c096',soil='#8a5a46',crop=['#ffce5a','#8fcf7a'],flower=['#ffffff','#ffd45e','#ff9fc0'],
  accent='#f0785a',accent2='#c2504a',pop='#ff7f9f',sky=['#7fb4ee','#ffc3cf','#ffe6bf'],frame='#fff4e6',edge='#e98a86',edge2='#b4565e',hi='#ffffff',card=['#fff8ee','#ffdfd4'],ink='#7a3246',dark='#5a2a3c',slot='#f3d6cc',slotb='#d9a49e',star=False,cloud='#ffffff',tint=(1,1,1)),
'hautevent':dict(common,name='Hautevent',grass=['#6cbf3f','#79cc48','#60b038'],dirt=['#8f5d38','#7e5030'],stone=['#8d98a0','#7f8a93','#9ca7ae'],ore=['#3fd6c0','#ff9040'],
  leaves=['#3f9f48','#4fb254','#368f40'],wall='#f2e4c4',roof='#1f8f94',roof2='#2aa6a8',light='#ffe88a',water=['#2fb6d8','#4acbe6'],foam='#f0ffff',path='#d8b47c',soil='#6a4228',crop=['#ffc93e','#a8d84a'],flower=['#ffffff','#ff6a4e','#ffd23e'],
  accent='#ef6a3a',accent2='#b0431e',pop='#ef6a3a',sky=['#1f9fd0','#6fd0e4','#d6f5ea'],frame='#7c4a28',edge='#c98a4a',edge2='#4e2b16',hi='#f0bf7c',card=['#f7e6bd','#e9cd94'],ink='#54301a',dark='#3a1f10',slot='#5a3319',slotb='#a56c3a',star=False,cloud='#ffffff',tint=(1,1,1)),
}
def grad(w,h,cols):
    im=Image.new('RGB',(1,h)); n=len(cols)-1
    for y in range(h):
        t=y//4*4/max(1,h-1)*n; i=min(n-1,int(t)); im.putpixel((0,y),mix(rgb(cols[i]),rgb(cols[i+1]),t-i))
    return im.resize((w,h)).convert('RGBA')
def cloud(im,x,y,w,c,a=255,seed=0,u=4):
    r=random.Random(seed); o=Image.new('RGBA',im.size,(0,0,0,0)); d=ImageDraw.Draw(o); base=rgb(c); n=max(3,w//(u*6))
    for i in range(n):
        q=(i+.5)/n; cw=int(w/n*1.7)//u*u; ch=int((u*3+math.sin(q*math.pi)*w*.16)*r.uniform(.7,1.1))//u*u; cx=x+int(q*w)//u*u-cw//2
        d.rectangle([cx,y-ch,cx+cw,y+u],fill=base+(a,)); d.rectangle([cx+u,y-ch-u,cx+cw-u,y-ch],fill=base+(a,))
    d.rectangle([x-u*2,y,x+w+u*2,y+u*2-1],fill=mul(base,.93)+(a,)); im.alpha_composite(o)
def scene(w,h,p,seed=1,scale=1.0,clouds=True):
    im=grad(w,h,p['sky']); d=ImageDraw.Draw(im); r=random.Random(seed)
    if p['star']:
        for _ in range(w*h//1500):
            x,y=r.randrange(w)//2*2,r.randrange(int(h*.8))//2*2; k=r.random(); d.rectangle([x,y,x+1,y+1],fill=mix(rgb(p['sky'][1]),(255,245,210),k))
    if clouds:
        for i in range(max(2,int(w/90))):
            cw=int(r.uniform(50,130)*scale); cloud(im,r.randrange(-20,w),int(h*r.uniform(.45,1)),cw,p['cloud'],r.choice([90,130,180]),i+seed)
    return im
def cut(size,c=4):
    m=Image.new('L',size,255); d=ImageDraw.Draw(m); w,h=size
    for i in range(0,c,2):
        k=c-i
        for x0,x1 in ((0,k-1),(w-k,w-1)): d.rectangle([x0,i,x1,i+1],fill=0); d.rectangle([x0,h-i-2,x1,h-i-1],fill=0)
    return m
def panel(im,box,fill,p,border=None,c=4,hi=None):
    """Panneau pixel : fill = image ou couleur ; bord 2 px, liseré clair."""
    x,y,w,h=box; b=Image.new('RGBA',(w,h),(border or rgb(p['edge']))+(255,)); im.paste(b,(x,y),cut((w,h),c))
    f=fill.resize((w-4,h-4)) if isinstance(fill,Image.Image) and fill.size!=(w-4,h-4) else fill if isinstance(fill,Image.Image) else Image.new('RGBA',(w-4,h-4),rgb(fill)+(255,))
    im.paste(f,(x+2,y+2),cut((w-4,h-4),max(2,c-2)))
    if hi:
        d=ImageDraw.Draw(im); d.rectangle([x+c+2,y+2,x+w-c-3,y+3],fill=hi+(255,))
TEXTES=[]                              # le texte est posé à la fin, en haute résolution (voir fini)
def text(im,xy,s,f,c,sh=None,anchor='mm',off=2):
    x,y=xy
    if anchor[0]=='m': x=x-f.getlength(s)/2
    TEXTES.append((x,y,s,f.size,c,sh,off))
def fini(im,n):
    """Agrandit le dessin (2 points par pixel d'interface) à n points, puis écrit les textes à cette finesse."""
    k=n/2; o=im.resize((int(im.width*k),int(im.height*k)),Image.NEAREST)
    for x,y,s,t,c,sh,off in TEXTES:
        if sh: textes.ecrire(o,x+off/2,y+off/2,s,t,sh,k)
        textes.ecrire(o,x,y,s,t,c,k)
    return o
def case(im,p,x,y,c,B=36):
    """Case d'objet : plus foncée en bas, là où le jeu écrit la quantité en blanc."""
    f=Image.new('RGBA',(B-4,B-4),rgb(c)+(255,)); d=ImageDraw.Draw(f); n=(B-4)//2
    for k in range(n//2,n): d.rectangle([0,k*2,B-5,k*2+1],fill=mix(rgb(c),rgb('#d29a95'),(k-n//2+1)/(n-n//2))+(255,))
    panel(im,(x,y,B,B),f,p,rgb(p['slotb']),2)
def paste(im,art,cx,cy,clip=None):
    o=Image.new('RGBA',im.size,(0,0,0,0)); o.paste(art,(int(cx-art.width/2),int(cy-art.height/2)))
    if clip:
        x,y,w,h=clip; m=Image.new('L',im.size,0); m.paste(cut((w,h),2),(x,y)); o=Image.composite(o,Image.new('RGBA',im.size,(0,0,0,0)),m)
    im.alpha_composite(o)
def fit(v,p,w,h,mx=6):
    if isinstance(v,Image.Image): return v           # icône à plat, déjà à sa taille
    a=render(v,4,p['tint']); s=min(mx,4*w/a.width,4*h/a.height); return render(v,s,p['tint'])

LAB=dict(ile='Mon île',stall='Boutique',coins='Marché',scroll='Quêtes',pick='Métiers',balloon='Visites',team='Équipe',gift='Cadeau',cup='Top îles',gear='',cross='',go='Rejoindre mon île')
def slot(c,r,w,h): return ((23+18*c)*2,(35+18*r)*2,w*36,h*36)
def card(im,k,c,r,w,h,p,style):
    x,y,W,H=slot(c,r,w,h); x+=1+1;y+=2;W-=4;H-=4; small=w==1 or h==1
    if k=='ile':
        bg=scene(W-4,H-4,p,7,.8); panel(im,(x,y,W,H),bg,p,rgb(p['edge']),6)
        a=fit(island(p),p,W*(1.02 if style!='lumile' else 1.2),H*(.92 if style!='lumile' else 1.22)); paste(im,a,x+W/2+2,y+H/2-(4 if style!='lumile' else -8),(x+2,y+2,W-4,H-4))
        s=LAB[k]; tw=int(J(20).getlength(s))+22; panel(im,(x+6,y+H-30,tw//2*2,26),p['dark'],p,rgb(p['edge']),4); text(im,(x+6+tw/2,y+H-12),s,J(20),rgb(p['hi'])); return
    if k=='go':
        panel(im,(x,y,W,H),grad(W-4,H-4,[p['accent'],p['accent2']]),p,rgb(p['edge2']),4,mix(rgb(p['accent']),(255,255,255),.55)); text(im,(x+W/2,y+H/2+7),LAB[k],J(20),(255,255,255),rgb(p['edge2'])); return
    g=grad(W-4,H-4,p['card']); lit=Image.new('RGBA',g.size,(rgb(p['hi']) if p['star'] else (255,255,255))+(0,)); ld=ImageDraw.Draw(lit)
    rr=min(W,H)*.42; cx=(W-4)/2 if not(h==1 and w>1) else 16; cy=(H-4)*(.42 if not small else .5); ld.ellipse([cx-rr,cy-rr,cx+rr,cy+rr],fill=(rgb(p['hi']) if p['star'] else (255,255,255))+(70 if p['star'] else 150,))
    g.alpha_composite(lit.filter(ImageFilter.GaussianBlur(6))); panel(im,(x,y,W,H),g,p,rgb(p['edge']) if style!='hautevent' else rgb(p['edge2']),4 if small else 6,mix(rgb(p['card'][0]),(255,255,255),.45))
    v=ICONS[k](p); lab=LAB[k]
    if h==1 and w>1:
        paste(im,fit(v,p,28,26),x+18,y+H/2); text(im,(x+36,y+H/2+7),lab,J(20),rgb(p['ink']),None,'ls')
    elif w==1 and h==1: paste(im,fit(v,p,26,26),x+W/2,y+H/2)
    else:
        paste(im,fit(v,p,W-14,H-30),x+W/2,y+(H-22)/2+1)
        im.paste(Image.new('RGBA',(W-4,22),rgb(p['ink'])+(255,)),(x+2,y+H-24),cut((W-4,44),4).crop((0,22,W-4,44)))
        n=17
        while J(n).getlength(lab)>W-8: n-=1
        text(im,(x+W/2,y+H-7),lab,J(n),(255,255,255))
LAY={
'lumile':[('ile',0,0,5,3),('stall',5,0,2,3),('coins',7,0,2,3),('scroll',0,3,3,2),('pick',3,3,3,2),('balloon',6,3,3,2),('team',0,5,1,1),('cup',1,5,1,1),('gift',4,5,1,1),('gear',7,5,1,1),('cross',8,5,1,1)],
'nuagine':[('ile',2,0,5,4),('stall',0,0,2,2),('coins',0,2,2,2),('scroll',0,4,2,2),('pick',7,0,2,2),('balloon',7,2,2,2),('team',7,4,2,2),('go',2,4,5,1),('gift',2,5,1,1),('cup',3,5,1,1),('gear',5,5,1,1),('cross',6,5,1,1)],
'hautevent':[('stall',0,0,3,1),('coins',0,1,3,1),('scroll',0,2,3,1),('pick',0,3,3,1),('balloon',0,4,3,1),('team',0,5,3,1),('ile',3,0,6,4),('gift',3,4,3,2),('cup',6,4,2,2),('gear',8,4,1,1),('cross',8,5,1,1)]}
def menu(key,titre=None,cartes=None):
    TEXTES.clear(); p=TH[key]; im=Image.new('RGBA',(416,480),(0,0,0,0)); wx,wy,ww,wh=32,36,352,444
    f=scene(ww-12,wh-12,p,11) if key=='lumile' else grad(ww-12,wh-12,[p['frame'],mul(rgb(p['frame']),.94)and p['card'][1]] if key=='nuagine' else ['#8a5530','#6e4022'])
    if key=='hautevent':
        d=ImageDraw.Draw(f); r=random.Random(4)
        for y in range(0,f.height,36):
            d.rectangle([0,y,f.width,y+1],fill=rgb('#4e2b16')+(255,)); d.rectangle([0,y+2,f.width,y+3],fill=rgb('#9a6338')+(255,))
            for _ in range(7): a=r.randrange(f.width); yy=y+r.randrange(6,34)//2*2; d.rectangle([a,yy,a+r.randrange(12,50),yy+1],fill=rgb('#744524')+(255,))
    d=ImageDraw.Draw(im)
    im.paste(Image.new('RGBA',(ww,wh),rgb(p['edge2'])+(255,)),(wx,wy),cut((ww,wh),8)); im.paste(Image.new('RGBA',(ww-4,wh-4),rgb(p['edge'])+(255,)),(wx+2,wy+2),cut((ww-4,wh-4),6))
    im.paste(Image.new('RGBA',(ww-8,wh-8),rgb(p['edge2'])+(255,)),(wx+4,wy+4),cut((ww-8,wh-8),4)); im.paste(f,(wx+6,wy+6),cut((ww-12,wh-12),4))
    d.rectangle([wx+10,wy+2,wx+ww-11,wy+3],fill=rgb(p['hi'])+(255,))
    for cx in (wx,wx+ww-14):          # coins ouvragés
        for cy in (wy,wy+wh-14): panel(im,(cx,cy,14,14),p['accent'],p,rgb(p['edge2']),2); d.rectangle([cx+4,cy+4,cx+7,cy+5],fill=rgb(p['hi'])+(255,))
    # plaque titre : rien au-dessus de y=18, sinon l'écran le coupe en 1280×720 et en 2560×1440
    n=titre or p['name']; tw=int(J(40).getlength(n))+56; x0=(416-tw)//2//2*2
    for sx in (x0-22,x0+tw-10): panel(im,(sx,30,32,26),p['accent2'],p,rgb(p['edge2']),4)
    panel(im,(x0,18,tw//2*2,44),grad(tw//2*2-4,40,[p['accent'],p['accent2']]) if key!='lumile' else grad(tw//2*2-4,40,['#3a3aa0','#1c1c58']),p,rgb(p['edge2'] if key!='lumile' else p['edge']),8,rgb(p['hi']))
    text(im,(208,50),n,J(40),rgb(p['hi']) if key=='lumile' else (255,255,255),rgb(p['dark']) if key=='lumile' else rgb(p['edge2']),off=4)
    if x0>90:                            # titre long : pas de place pour les îles
     for k,sx in ((9,x0-24),(12,x0+tw+24)): paste(im,render(island(p,k,4,False),1.6,p['tint']),sx,36)
    for c in (LAY[key] if cartes is None else cartes):
        if callable(c): c(im,p)
        else: card(im,*c,p,key)
    # inventaire joueur
    for r,y in ((0,138),(1,156),(2,174),(3,196)):
        for c in range(9):
            x=(16+7+18*c)*2; yy=(18+y)*2; case(im,p,x,yy,p['slot'])
    return im
