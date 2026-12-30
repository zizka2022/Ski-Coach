# Signed-distance font atlas from Inter (SIL OFL 1.1)
import numpy as np, struct, sys
from PIL import Image, ImageDraw, ImageFont
from scipy.ndimage import distance_transform_edt as edt
D='/usr/share/fonts/opentype/inter/'
W=[('Inter-Medium.otf',0),('InterDisplay-Bold.otf',1)]
chars=[chr(c) for c in range(32,127)]+list('°©–’‘“”…×·•ÁČĎÉĚÍŇÓŘŠŤÚŮÝŽáčďéěíňóřšťúůýž')
PX=44; SS=4; PAD=7; AW=1024; AH=1024
atlas=np.zeros((AH,AW),np.uint8); x=y=1; rowh=0; recs=[]
for fn,wi in W:
    f=ImageFont.truetype(D+fn,PX*SS)
    asc,desc=f.getmetrics()
    for c in chars:
        adv=f.getlength(c)/SS/PX
        b=f.getbbox(c,anchor='ls')
        w=b[2]-b[0]; h=b[3]-b[1]
        if w<=0 or h<=0 or c==' ':
            recs.append((wi,ord(c),0,0,0,0,0,0,adv)); continue
        P=PAD*SS
        gw=(w+2*P+SS-1)//SS; gh=(h+2*P+SS-1)//SS
        im=Image.new('L',(gw*SS,gh*SS),0)
        ImageDraw.Draw(im).text((P-b[0],P-b[1]),c,font=f,fill=255,anchor='ls')
        a=np.asarray(im)>127
        d=edt(a)-edt(~a)
        d=d.reshape(gh,SS,gw,SS).mean((1,3))/SS
        v=np.clip(128+d*(127/ (PAD-1)),0,255).astype(np.uint8)
        if x+gw+1>AW: x=1; y+=rowh+1; rowh=0
        atlas[y:y+gh,x:x+gw]=v
        recs.append((wi,ord(c),x,y,gw,gh,(b[0]-P)/SS/PX,(b[1]-P)/SS/PX,adv))
        x+=gw+1; rowh=max(rowh,gh)
H=y+rowh+1; print('atlas rows',H,'glyphs',len(recs))
H2=512 if H<=512 else 1024
with open(sys.argv[1],'wb') as o:
    o.write(struct.pack('<iiiff',AW,H2,len(recs),PAD-1,PX))
    for r in recs: o.write(struct.pack('<iiiiiifff',*r))
    o.write(atlas[:H2].tobytes())
Image.fromarray(atlas[:H2]).save('out/font.png')
