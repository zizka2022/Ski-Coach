#!/usr/bin/env python3
"""The dance track that the DJ plays on the roof in Svaty Petr. Written for this game, note by note, and made here from plain sound waves and noise:
no sample, no preset and no melody of anyone else's. Uplifting trance: 138 beats a minute, F minor, 64 bars that join up with their own beginning.

  python3 tools/party.py out.wav            writes the track (stereo, 44.1 kHz)
  python3 tools/party.py out.wav assets     also writes assets/party.bin (one channel, 32 kHz, 4 bits a sample) for the game

Needs numpy and scipy."""
import sys, struct, wave
import numpy as np
from scipy.signal import butter, sosfilt, resample_poly
SR=44100; BPM=138; BARS=64; BEAT=60/BPM; S16=BEAT/4; N=int(round(BARS*4*BEAT*SR)); rng=np.random.default_rng(11)
def at(bar,s=0.): return int(round((bar*16+s)*S16*SR))
def hz(m): return 440*2**((m-69)/12)
def put(buf,i,x,g=1.):
    """adds x at i; what runs over the end goes on at the beginning, so the loop has no seam"""
    n=x.shape[-1]; i%=N
    while n>0:
        k=min(n,N-i); buf[...,i:i+k]+=g*x[...,:k]; x=x[...,k:]; n-=k; i=0
def flt(x,f,kind,order=2): return sosfilt(butter(order,np.clip(np.asarray(f)/(SR/2),1e-4,.98),kind,output='sos'),x)
def saw(f,n,ph=0.):
    """a saw without the harsh fold-over of a plain one"""
    d=f/SR; p=(ph+d*np.arange(n))%1.; y=2*p-1; a=p<d; t=p[a]/d; y[a]-=t+t-t*t-1; b=p>1-d; t=(p[b]-1)/d; y[b]-=t*t+t+t+1; return y
def env(n,a,d,s,r,hold):
    t=np.arange(n)/SR; e=np.minimum(1,t/max(a,1e-4))*(s+(1-s)*np.exp(-np.maximum(0,t-a)/d)); return e*np.where(t>hold,np.exp(-(t-hold)/r),1)
def sweep(x,f):
    """low-pass whose edge moves: f is given for every sample"""
    o=np.empty_like(x); B=256; st=np.zeros((1,)+x.shape[:-1]+(2,)); 
    for i in range(0,x.shape[-1],B):
        sos=butter(2,min(.95,float(f[min(i,len(f)-1)])/(SR/2)),output='sos'); o[...,i:i+B],st=sosfilt(sos,x[...,i:i+B],zi=st)
    return o
def supersaw(m,n,det=.011,voices=7):
    o=np.zeros((2,n)); k=np.linspace(-1,1,voices)
    for j,u in enumerate(k):
        y=saw(hz(m)*(1+det*u*abs(u)**.4),n,rng.random()); pan=.5+.42*u*(1 if j%2 else -1); g=.75 if abs(u)>.01 else 1.
        o[0]+=y*g*np.sqrt(1-pan); o[1]+=y*g*np.sqrt(pan)
    return o/np.sqrt(voices)
# ---- notes. Chords change every bar; eight bars make a round
F,G,Ab,Bb,C,Db,Eb,E=5,7,8,10,0,1,3,4
CH=[(41,[53,60,65,68]),(37,[53,56,61,68]),(44,[51,56,60,67]),(39,[51,55,58,67]),(41,[53,60,65,68]),(37,[53,56,61,68]),(46,[53,58,61,65]),(36,[52,55,60,67])]
MEL=[[(0,3,72),(3,3,77),(6,2,75),(8,3,77),(11,5,72)],[(0,3,73),(3,3,77),(6,2,80),(8,8,77)],[(0,3,75),(3,3,72),(6,2,75),(8,3,80),(11,5,79)],[(0,6,79),(6,2,77),(8,8,75)],
     [(0,3,72),(3,3,77),(6,2,79),(8,3,80),(11,5,77)],[(0,3,77),(3,3,80),(6,2,82),(8,8,80)],[(0,3,85),(3,3,82),(6,2,80),(8,3,77),(11,5,82)],[(0,6,79),(6,4,76),(10,6,72)]]
ARP=[0,2,1,3,2,0,3,1,2,3,0,2,3,1,2,3]
# which bars have what
kick=lambda b: b<16 or 32<=b<64
bassy=lambda b: 2<=b<16 or 32<=b<62
def ramp(b,pts): return np.interp(b,[p[0] for p in pts],[p[1] for p in pts])
def drums():
    o=np.zeros((2,N)); n=int(.34*SR); t=np.arange(n)/SR; f=47+150*np.exp(-t/.021)+38*np.exp(-t/.075); k=np.sin(2*np.pi*np.cumsum(f)/SR)*np.exp(-np.maximum(0,t-.11)/.065)*np.minimum(1,t/.0008); k=np.tanh(1.9*k)*.9+.20*flt(rng.standard_normal(n),[2500,9000],'band')*np.exp(-t/.004)
    def noise(d,lo,hi,a=.0005,L=None):
        m=int((L or d*6)*SR); u=np.arange(m)/SR; w=np.stack([flt(rng.standard_normal(m),[lo,hi],'band') for _ in range(2)]); return w*np.exp(-u/d)*np.minimum(1,u/a)
    hc=noise(.022,7500,15500); ho=noise(.085,6000,14500); ride=noise(.16,5200,13000)*.7
    m=int(.32*SR); u=np.arange(m)/SR; e=sum(np.where(u>=q,np.exp(-(u-q)/.007),0) for q in(0,.011,.021))+np.where(u>=.030,np.exp(-(u-.030)/.085),0); clap=np.stack([flt(rng.standard_normal(m),[900,7800],'band') for _ in range(2)])*e; snare=noise(.055,300,9000)*.8; snare[:,:]+=.5*np.sin(2*np.pi*190*np.arange(snare.shape[1])/SR)*np.exp(-np.arange(snare.shape[1])/SR/.045)
    for b in range(BARS):
        last=b%16==15
        if kick(b):
            for q in range(4): put(o,at(b,q*4),np.stack([k,k]),.98)
        if kick(b) and b>=4 or b in(28,29,30,31) and False:
            for q in range(4): put(o,at(b,q*4+2),ho,.20 if b>=8 else .13)
        if b>=8 and kick(b) or 24<=b<31:
            for q in range(16): put(o,at(b,q),hc,(.10,.055,.085,.06)[q%4]*(1 if kick(b) else ramp(b,[(24,.3),(31,1)])))
        if kick(b) and 8<=b and b<62:
            for q in(4,12): put(o,at(b,q),clap,.30)
        if 36<=b<56:
            for q in range(4): put(o,at(b,q*4),ride,.085)
        if 28<=b<32: # the roll: quarter, eighth, sixteenth, and a breath before it drops
            st={28:4,29:4,30:2,31:1}[b]
            for q in range(0,16 if b<31 else 14,st): put(o,at(b,q),snare,.10+.20*((b-28)*16+q)/64)
        if last and kick(b):
            for q in(13,14,15): put(o,at(b,q),snare,.17)
    for b in(0,16,32,48): cr=noise(.9,3500,15000,L=3.2); put(o,at(b),cr,.16 if b!=32 else .26)
    return o
def riser(b0,b1,up=True):
    n=at(b1)-at(b0); x=np.stack([rng.standard_normal(n) for _ in range(2)]); u=np.linspace(0,1,n); u=u if up else 1-u; x=sweep(x,300+9000*u**2)-sweep(x,120+2200*u**2); return x*(u**1.7)
def bass():
    o=np.zeros(N); 
    for b in range(BARS):
        if not bassy(b): continue
        r=CH[b%8][0]
        for q in range(16):
            if q%4==0: continue
            n=int(S16*1.35*SR); y=.75*saw(hz(r),n,.1)+.5*saw(hz(r)*1.004,n,.6)+.55*np.sin(2*np.pi*hz(r)*np.arange(n)/SR); t=np.arange(n)/SR; fc=(260 if b<8 else 420)+(900 if b<8 else 1900)*np.exp(-t/.035); y=sweep(y,fc)*env(n,.002,.09,.55,.012,S16*.88); put(o,at(b,q),y,(.0,.82,1.,.90)[q%4])
    return np.tanh(o*.75)
def chords():
    """wide saws that hold the harmony: dull in the quiet part, open at the top"""
    o=np.zeros((2,N)); n=int(4*BEAT*SR*1.25)
    for b in range(BARS):
        g=ramp(b,[(0,0),(7,0),(8,.18),(15,.42),(16,.55),(31,.62),(32,.62),(55,.62),(56,.40),(61,.10),(63,0)])
        if g<=.01: continue
        y=sum(supersaw(m,n) for m in CH[b%8][1])
        if 32<=b<48: y=y+.6*sum(supersaw(m+12,n,.013) for m in CH[b%8][1][1:])
        f=np.interp(np.arange(n)/SR/(4*BEAT)+b,[0,8,15.5,16,24,31.5,32,48,49,56,63],[500,500,2600,900,1100,5200,7600,7600,4200,2400,700]); put(o,at(b),sweep(y,f)*env(n,.012,1.5,.8,.09,4*BEAT-.02),.16*g)
    return o
def arp():
    o=np.zeros((2,N)); n=int(.30*SR); t=np.arange(n)/SR
    for b in range(BARS):
        g=ramp(b,[(0,.55),(8,.75),(15,.9),(16,.55),(24,.75),(32,.7),(48,.95),(56,.95),(63,.55)]); c=CH[b%8][1]; br=ramp(b,[(0,700),(8,1400),(15,4200),(16,1000),(24,1500),(31,5000),(32,4200),(48,5200),(56,3600),(63,700)])
        for q in range(16):
            m=c[ARP[q]]+12; y=saw(hz(m),n,rng.random())+.8*saw(hz(m)*1.006,n,rng.random())+.35*saw(hz(m+12),n,rng.random()); y=sweep(y,350+br*np.exp(-t/.055))*env(n,.0015,.075,.0,.01,.28); p=.5+.28*np.sin(q*2.4+b); put(o,at(b,q),np.stack([y*np.sqrt(1-p),y*np.sqrt(p)]),.17*g*(1.1 if q%4==0 else .85+.15*(q%2)))
    return o
def lead():
    o=np.zeros((2,N))
    for b in range(BARS):
        full=32<=b<48; soft=20<=b<32
        if not(full or soft or b in(16,17,18,19) and False): continue
        for s,l,m in MEL[b%8]:
            hold=l*S16*(.97 if l>4 else .90); n=int((hold+.30)*SR); y=supersaw(m,n,.012)+.55*supersaw(m-12,n,.010)
            if full: y=y+.40*supersaw(m+12,n,.014)+.45*supersaw(max(x for x in [c+12 for c in CH[b%8][1]]+[c for c in CH[b%8][1]] if x<m-2),n,.011)
            f=np.full(n,8800. if full else float(ramp(b+s/16,[(20,900),(28,2200),(31.9,7500)]))); put(o,at(b,s),sweep(y,f)*env(n,.006,.35,.72,.07,hold),.30 if full else ramp(b,[(20,.17),(31,.26)]))
    return o
def wet(x,sec=2.4,lo=260,hi=7500):
    """a big hall, and round the corner of the loop too"""
    m=int(sec*2.2*SR); t=np.arange(m)/SR; ir=np.stack([flt(rng.standard_normal(m),[lo,hi],'band') for _ in range(2)])*np.exp(-t*3.2/sec)*np.minimum(1,t/.018); ir/=np.sqrt((ir**2).sum(1,keepdims=True)); z=np.zeros((2,N)); z[:,:m]=ir; return np.fft.irfft(np.fft.rfft(x)*np.fft.rfft(z),N)
def echo(x,step,fb=.48,n=6):
    o=np.zeros_like(x); d=int(round(step*S16*SR)); y=x
    for i in range(1,n+1): y=flt(y[::-1],[350,5200],'band',1); o+=fb**i*np.roll(y,d*i,-1)
    return o
def duck(depth=.78,rel=.19):
    """everything steps back when the big drum hits: that is the pumping of this music"""
    g=np.ones(N); n=int(BEAT*SR); t=np.arange(n)/SR; d=1-depth*np.exp(-np.maximum(0,t-.045)/rel*1.6)*np.minimum(1,t/.004+.2)
    for b in range(BARS):
        if kick(b):
            for q in range(4): i=at(b,q*4); k=min(n,N-i); g[i:i+k]=np.minimum(g[i:i+k],d[:k])
    return g
def track():
    D=drums(); B=bass(); Cc=chords(); A=arp(); L=lead(); g=duck(); gb=duck(.55,.10)
    A=A+.55*echo(A,3); L=L+.50*echo(L,3,.42,5); mus=flt(Cc,140,'high')+flt(A,190,'high')*.9+flt(L,210,'high')
    sfx=np.zeros((2,N)); put(sfx,at(24),riser(24,32),.055); put(sfx,at(14),riser(14,16),.030); put(sfx,at(32),riser(32,35,False),.040); put(sfx,at(60),riser(60,64),.028)
    sub=np.stack([B,B]); W=wet(flt(Cc*.5+A*.6+L*.75,200,'high')); W2=wet(D-0*D,1.0,600,9000)
    x=D*.60+.30*sub*gb+(mus+.36*W)*g*1.62+sfx*g*1.3+.03*W2*g; x=flt(np.concatenate([x,x],1),28,'high')[:,N:]
    x/=np.abs(x).max()*.80; x=np.tanh(x*.95)/np.tanh(1.19); return x/np.abs(x).max()*.97
ST=[7,8,9,10,11,12,13,14,16,17,19,21,23,25,28,31,34,37,41,45,50,55,60,66,73,80,88,97,107,118,130,143,157,173,190,209,230,253,279,307,337,371,408,449,494,544,598,658,724,796,876,963,1060,1166,1282,1411,1552,1707,1878,2066,2272,2499,2749,3024,3327,3660,4026,4428,4871,5358,5894,6484,7132,7845,8630,9493,10442,11487,12635,13899,15289,16818,18500,20350,22385,24623,27086,29794,32767]; IX=[-1,-1,-1,-1,2,4,6,8]
def adpcm(s):
    p=x=0; o=bytearray((len(s)+1)//2)
    for i,v in enumerate(s):
        st=ST[x]; d=int(v)-p; c=8 if d<0 else 0; d=abs(d); q=st>>3
        if d>=st: c|=4; d-=st; q+=st
        if d>=st>>1: c|=2; d-=st>>1; q+=st>>1
        if d>=st>>2: c|=1; q+=st>>2
        p=max(-32768,min(32767,p-q if c&8 else p+q)); x=max(0,min(88,x+IX[c&7])); o[i>>1]|=c<<(4 if i&1 else 0)
    return bytes(o)
if __name__=='__main__':
    x=track(); w=wave.open(sys.argv[1],'wb'); w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes((x.T*32767).astype('<i2').tobytes()); w.close()
    if len(sys.argv)>2:
        m=x.mean(0); m=resample_poly(np.concatenate([m[-4410:],m,m[:4410]]),320,441)[3200:-3200]; m=m/np.abs(m).max()*.95; d=adpcm((m*32767).astype(int)); open(sys.argv[2]+'/party.bin','wb').write(struct.pack('>iii',32000,len(m),BPM)+d); print(len(m)/32000,'s',len(d),'bytes')
