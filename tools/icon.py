# App icon: two carved tracks down a snowy hill. Original drawing.
from PIL import Image, ImageDraw
import math
S=4; N=432*S; k=N/108
bg=Image.new('RGB',(N,N)); d=ImageDraw.Draw(bg)
for y in range(N):
    t=y/N; d.line([(0,y),(N,y)],fill=(int(38+60*t),int(110+75*t),int(200+35*t)))
fg=Image.new('RGBA',(N,N),(0,0,0,0)); d=ImageDraw.Draw(fg)
def P(pts): return [(x*k,y*k) for x,y in pts]
d.polygon(P([(0,64),(30,40),(40,47),(56,27),(72,46),(80,40),(108,62),(108,108),(0,108)]),fill=(214,228,244,255))
d.polygon(P([(56,27),(64,36.5),(59,40),(56,36),(52,41),(48,37)]),fill=(255,255,255,255))
hill=[(x,56-10*math.sin((x-20)/88*math.pi)*.55+max(0,(x-70))*.10) for x in range(0,109,2)]
d.polygon(P([(0,60)]+hill+[(108,108),(0,108)]),fill=(250,252,255,255))
def track(off,col,w0,w1):
    pr=None
    for i in range(400):
        t=i/399; y=51+t*57; s=.22+.95*t**1.3; x=54+math.sin(t*2.0*math.pi*1.25+.4)*17*s+off*s*1.0
        if pr: 
            w=(w0+(w1-w0)*t)*k; d.line(P([pr])+P([(x,y)]),fill=col,width=int(w)); d.ellipse([x*k-w/2,y*k-w/2,x*k+w/2,y*k+w/2],fill=col)
        pr=(x,y)
track(-5.2,(255,184,40,255),1.2,5.0); track(5.2,(255,184,40,255),1.2,5.0)
bg.resize((432,432),Image.LANCZOS).save('android/res/drawable-nodpi/icon_bg.png'); fg=fg.resize((432,432),Image.LANCZOS); fg.save('android/res/drawable-nodpi/icon_fg.png')
f=bg.resize((432,432),Image.LANCZOS).convert('RGBA'); f.alpha_composite(fg); f=f.crop((72,72,360,360)).resize((192,192),Image.LANCZOS)
m=Image.new('L',(768,768),0); ImageDraw.Draw(m).rounded_rectangle([0,0,767,767],170,fill=255); f.putalpha(m.resize((192,192),Image.LANCZOS)); f.save('android/res/mipmap-xxxhdpi/icon.png'); f.resize((384,384)).save('out/icon.png')
