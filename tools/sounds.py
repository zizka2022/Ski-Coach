"""Cuts assets/sound.bin out of field recordings (all CC0, listed in SOURCES.md). sounds.py folder-with-<id>.wav
Every piece is a stretch of a real recording at its real speed: high-passed, evened out a little, brought to one loudness."""
import numpy as np,wave,struct,sys,os
D=sys.argv[1]; SR=44100; OUT=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),'assets/sound.bin')
def rd(i): return np.frombuffer(wave.open(f'{D}/{i}.wav').readframes(10**9),'<i2').astype(float)/32768
def filt(x,lo,hi): # zero-phase band limit with soft edges
    F=np.fft.rfft(x); f=np.fft.rfftfreq(len(x),1/SR); g=1/(1+(lo/np.maximum(f,1))**6)/(1+(f/hi)**6); return np.fft.irfft(F*np.sqrt(g),len(x))
def even(x,k,win=.25): # lean on the slow swells so that pieces join quietly
    w=int(win*SR); e=np.sqrt(np.convolve(np.pad(x*x,w,mode='reflect'),np.hanning(w)/np.hanning(w).sum(),'same')[w:-w]+1e-10); return x/(e/e.mean())**k
def norm(x,db=-23): return x*(10**(db/20)/x.std())
def tone(x): # strongest line above its surroundings, 200 Hz to 6 kHz
    N=4096; F=np.array([np.abs(np.fft.rfft(x[i:i+N]*np.hanning(N)))**2 for i in range(0,len(x)-N,N//2)]).mean(0); l=10*np.log10(F+1e-13); f=np.fft.rfftfreq(N,1/SR); m=np.array([np.median(l[max(0,i-14):i+15]) for i in range(len(l))]); q=(f>200)&(f<6000); return (l-m)[q].max()
P=[] # (group, samples)
def bands(x,c): # loudness in half-octave steps, of the loud half only
    N=4096; F=np.array([np.abs(np.fft.rfft(x[i:i+N]*np.hanning(N)))**2 for i in range(0,len(x)-N,N)]); F=F[F.sum(1)>=np.median(F.sum(1))].mean(0); f=np.fft.rfftfreq(N,1/SR); return np.array([10*np.log10(F[(f>=q/1.19)&(f<q*1.19)].mean()+1e-14) for q in c])
def calm(x): # takes motor hum out: narrow peaks go down to the level of the sound around them
    F=np.fft.rfft(x); w=SR/len(x); m=np.abs(F)**2; k=lambda a,h:np.convolve(np.pad(a,h,'edge'),np.ones(2*h+1)/(2*h+1),'valid')
    a=k(m,max(1,int(1.2/w))); b=k(np.log(a+1e-12),max(2,int(22/w))); return np.fft.irfft(F*np.minimum(1,np.sqrt(np.exp(b)*1.1/(a+1e-12))),len(x))
def skis(x): # the long recording is a snowboard close up: tint it towards skis heard passing, in broad strokes
    c=125*2**(np.arange(15)*.5); t=np.mean([bands(rd(i),c)-bands(rd(i),c)[4:10].mean() for i in ('592379','379331','680075')],0); h=bands(x,c); d=np.clip((t-(h-h[4:10].mean()))*.8,-11,8); print('tint',np.round(d,1)); F=np.fft.rfft(x); f=np.fft.rfftfreq(len(x),1/SR); return np.fft.irfft(F*10**(np.interp(np.log2(np.maximum(f,20)),np.log2(c),d)/20),len(x))
snow=skis(filt(rd('667729'),110,15000)); L=int(2.2*SR); st=int(.1*SR); C=[]
for a in range(0,len(snow)-L,st):
    y=snow[a:a+L]; e=np.array([y[i:i+2205].std() for i in range(0,L-2205,2205)]); C.append((a,20*np.log10(y.std()+1e-9),20*np.log10(e.max()/np.median(e)),20*np.log10(np.median(e)/e.min()),np.abs(y).max()/y.std()))
C=np.array(C)
for g,(lo,hi) in enumerate([(-40,-33),(-32,-28),(-26.5,-21.5),(-19,-8)]):
    ok=[c for c in C if lo<=c[1]<=hi]; ok.sort(key=lambda c:c[2]+.7*c[3]+.8*c[4]); used=[]
    for c in ok:
        if len(used)==(7 if g<3 else 5): break
        if any(abs(c[0]-u)<L*.8 for u in used): continue
        y=snow[int(c[0]):int(c[0])+L]; t=tone(y)
        if t>11: continue
        used.append(c[0]); P.append((g,norm(even(y,.55)))); print('snow',g,f'{c[0]/SR:6.1f}s level {c[1]:.0f} swell {c[2]:.1f} crest {c[4]:.1f} line {t:.1f}')
w=filt(rd('473815'),70,9000); W=int(5.5*SR); lv=[(20*np.log10(w[a:a+W].std()),a) for a in range(SR*2,len(w)-W-SR*2,W)]; lv.sort()
for g,s in ((4,lv[4:8]),(5,lv[-5:-1])):
    for l,a in s: P.append((g,norm(even(w[a:a+W],.35,1.)))); print('wind',g,a/SR,round(l,1))
l=filt(calm(rd('585385')),130,7000)
for a in (18,70,128,190): P.append((6,norm(even(l[a*SR:a*SR+int(7*SR)],.3,1.)))); print('lift',a,round(tone(l[a*SR:(a+7)*SR]),1))
t=filt(rd('519459'),150,12000); y=t[int(8.05*SR):int(11*SR)].copy(); f=int(.12*SR); y[:f]*=np.linspace(0,1,f); y[-2*f:]*=np.linspace(1,0,2*f); P.append((7,norm(y)))
c=filt(rd('405308'),160,2600); n=int(8*SR)
for a,b in ((2,19),(11,25)): P.append((8,norm(even(c[a*SR:a*SR+n],.3,1.)+even(c[b*SR:b*SR+n],.3,1.)*.8)))
b=filt(rd('673266'),900,12000); n=int(6*SR)
for a in (7,31,47): P.append((9,norm(b[a*SR:a*SR+n],-30)))
h=filt(rd('683789'),60,14000); e=np.array([h[i:i+441].std() for i in range(0,len(h)-441,441)]); pk=[]
for i in np.argsort(-e):
    if all(abs(i-q)>90 for q in pk): pk.append(i)
    if len(pk)==10: break
for i in sorted(pk)[:8]:
    k=i
    while k>0 and e[k]>e[i]*.06 and i-k<25: k-=1
    y=h[k*441:k*441+int(.75*SR)].copy(); y[-8000:]*=np.linspace(1,0,8000); y[:60]*=np.linspace(0,1,60); P.append((10,y/np.abs(y).max()*.8)); print('hit',round(i*.01,2))
s=filt(rd('842972')[:60*SR],150,14000); e=np.array([s[i:i+441].std() for i in range(0,len(s)-441,441)]); pk=[]
for i in np.argsort(-e):
    if e[i]<np.percentile(e,97) and all(abs(i-q)>60 for q in pk) and i>8 and e[max(0,i-9):i-4].max()<e[i]*.35: pk.append(i)
    if len(pk)==6: break
for i in pk: y=s[(i-3)*441:(i-3)*441+int(.16*SR)].copy(); y[-3500:]*=np.linspace(1,0,3500); y[:80]*=np.linspace(0,1,80); P.append((11,y/np.abs(y).max()*.6))
# 4 bits a sample (IMA ADPCM)
ST=[7,8,9,10,11,12,13,14,16,17,19,21,23,25,28,31,34,37,41,45,50,55,60,66,73,80,88,97,107,118,130,143,157,173,190,209,230,253,279,307,337,371,408,449,494,544,598,658,724,796,876,963,1060,1166,1282,1411,1552,1707,1878,2066,2272,2499,2749,3024,3327,3660,4026,4428,4871,5358,5894,6484,7132,7845,8630,9493,10442,11487,12635,13899,15289,16818,18500,20350,22385,24623,27086,29794,32767]; IX=[-1,-1,-1,-1,2,4,6,8]
def enc(x):
    x=np.clip(np.round(x*32767),-32768,32767).astype(int).tolist(); p=0;i=0;o=bytearray((len(x)+1)//2)
    for k,v in enumerate(x):
        s=ST[i]; d=v-p; c=0
        if d<0: c=8; d=-d
        q=s>>3
        if d>=s: c|=4; d-=s; q+=s
        if d>=s>>1: c|=2; d-=s>>1; q+=s>>1
        if d>=s>>2: c|=1; q+=s>>2
        p=max(-32768,min(32767,p-q if c&8 else p+q)); i=max(0,min(88,i+IX[c&7])); o[k>>1]|=c<<(4*(k&1))
    return bytes(o)
with open(OUT,'wb') as f:
    f.write(struct.pack('>i',len(P)))
    for g,x in P: f.write(struct.pack('>ii',g,len(x))+enc(x))
print(len(P),'pieces',round(sum(len(x) for g,x in P)/SR),'s',os.path.getsize(OUT))
