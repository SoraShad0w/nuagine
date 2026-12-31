#!/usr/bin/env python3
"""Coupe du chapitre 1, dessinée ici : écrit ../plan.svg"""
import math, os
o = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 560" role="img" aria-label="Coupe du chapitre 1 : du seuil sous le cerisier jusqu\'à la salle du Veilleur" font-family="Fredoka, Nunito, sans-serif">']
a = o.append; r = lambda x, y, w, h, f, rx=0, e='': a(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{f}" rx="{rx}" {e}/>'); c = lambda x, y, q, f: a(f'<circle cx="{x}" cy="{y}" r="{q}" fill="{f}"/>'); p = lambda d, f, e='': a(f'<path d="{d}" fill="{f}" {e}/>')
def cloche(x, y, k, f='#ffcf57'): p(f'M{x-6*k} {y}h{12*k}l{4*k} {16*k}h{4*k}v{5*k}h{-28*k}v{-5*k}h{4*k}z', f); r(x - 2 * k, y + 21 * k, 4 * k, 5 * k, '#5b2b45')
r(0, 0, 1200, 560, '#ffd3c4'); r(0, 0, 1200, 90, '#f3b6d2'); r(0, 90, 1200, 40, '#f9c5cb')
p('M0 170h1200v390H0z', '#6b4a63'); r(0, 165, 1200, 12, '#8fbf66')
for x, w in ((60, 120), (320, 90), (980, 130)): r(x, 60, w, 18, '#fff', 9); r(x + 22, 46, w * .5, 24, '#fff', 12)
p('M118 168q6-50 2-86h34q-4 36 6 86z', '#4b2a3a')
for x, y, w, h in ((60, 40, 150, 46), (90, 14, 100, 40), (30, 66, 70, 30), (170, 62, 74, 32)): r(x, y, w, h, '#f7a8c4', 14)
S = [(40, 190, 170, 110, 'Le seuil', '1 min'), (250, 250, 190, 120, 'Les carillons', '2 min'), (480, 200, 130, 300, 'Le puits', '3 min'), (650, 200, 170, 110, 'Les brumes', '2 min'), (690, 390, 130, 90, 'Souvenirs', '1 min'), (870, 220, 290, 270, 'Le Veilleur', '3 min, puis l\'éveil')]
for x0, y0, x1, y1 in ((200, 270, 262, 330), (430, 340, 490, 440), (600, 260, 660, 290), (750, 300, 750, 400), (810, 440, 880, 440)): a(f'<path d="M{x0} {y0}L{x1} {y1}" stroke="#3d2436" stroke-width="34" stroke-linecap="round"/>')
for x, y, w, h, n, t in S: r(x, y, w, h, '#3d2436', 18); r(x + 8, y + h - 18, w - 16, 8, '#7fae5c', 4)
c(125, 236, 24, '#ffcf57'); c(125, 236, 17, '#5b2b45')
for i in range(4): cloche(285 + i * 40, 288 - (i % 2) * 10, 1, '#ffcf57' if i != 2 else '#ff9fc0')
for i, (x, y) in enumerate(((500, 450), (545, 410), (505, 365), (550, 320), (505, 280), (545, 245))): r(x, y, 46, 9, '#a8705a', 4)
for x, y, q in ((690, 262, 13), (735, 250, 16), (780, 264, 13)): c(x, y, q, '#fff'); c(x + q * .7, y + 4, q * .7, '#fbd9e0'); r(x - 5, y - 3, 3, 5, '#5b2b45'); r(x + 3, y - 3, 3, 5, '#5b2b45')
for i in range(3): p(f'M{722+i*34} 452l8-26 8 26z', ('#b58be0', '#ff9fc0', '#ffcf57')[i])
cloche(1015, 236, 3.2); r(975, 360, 80, 100, '#8d93a0', 16); r(945, 385, 30, 70, '#8d93a0', 12); r(1055, 385, 30, 70, '#8d93a0', 12); r(985, 324, 60, 46, '#fff4ea', 12); r(960, 362, 110, 14, '#7fae5c', 7)
for x in (997, 1021): a(f'<path d="M{x} 346q6 6 12 0" stroke="#3d2436" stroke-width="3" fill="none"/>')
for x in (905, 1125): cloche(x, 425, 1.1, '#ff9fc0' if x > 1000 else '#ffcf57')
for x, y in ((195, 262), (425, 332), (495, 482), (596, 238), (808, 272), (884, 440)): r(x - 5, y - 8, 10, 14, '#fff3b8', 3); r(x - 7, y - 11, 14, 4, '#5b2b45', 2)
for x, y, w, h, n, t in S:
    Y = y + h + 24 if n != 'Le puits' else y + h + 24
    a(f'<text x="{x+w/2}" y="{Y}" text-anchor="middle" fill="#fff4ea" font-size="21" font-weight="600">{n}</text><text x="{x+w/2}" y="{Y+20}" text-anchor="middle" fill="#ffd3c4" font-size="16">{t}</text>')
a('</svg>'); open(os.path.dirname(os.path.abspath(__file__)) + '/../plan.svg', 'w').write(''.join(o))
