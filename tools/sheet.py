import sys
from PIL import Image
fs=sys.argv[2:]; ims=[Image.open(f'out/{f}.png') for f in fs]
W=1000; c=2; h=int(W*ims[0].height/ims[0].width); r=(len(ims)+1)//2
S=Image.new('RGB',(W*c,h*r))
for i,m in enumerate(ims): S.paste(m.resize((W,h),Image.LANCZOS),((i%c)*W,(i//c)*h))
S.save(f'out/{sys.argv[1]}.jpg',quality=88)
