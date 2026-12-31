"""Textes nets des fonds, avec interface/textes.py (branche « interface » tant qu'il n'est pas sur main).
Le dossier interface/ est cherché à la racine du dépôt, ou à l'endroit donné par la variable INTERFACE."""
import os, sys; ICI=os.path.dirname(os.path.abspath(__file__))
def activer(fonds):
    d=os.environ.get('INTERFACE') or os.path.join(ICI,'../../interface')
    if not os.path.exists(d+'/textes.py'): sys.exit('interface/textes.py introuvable : donne son dossier dans INTERFACE')
    sys.path.insert(0,d); import textes, dessin
    for m in (dessin,fonds): m.J=textes.Lettres; m.fini=lambda im,n: textes.fini(dessin.TEXTES,im,n)
