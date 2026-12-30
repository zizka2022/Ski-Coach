# Original skier model, generated from distance fields. Usage: skier.py out.bin scale
import numpy as np, struct, sys
from skimage.measure import marching_cubes
from scipy.ndimage import gaussian_filter, map_coordinates
OUT=sys.argv[1]; SC=float(sys.argv[2])
rng=np.random.default_rng(7)
NV=gaussian_filter(rng.standard_normal((48,48,48)),1.3,mode='wrap'); NV/=np.abs(NV).max()
def noise(x,y,z): return map_coordinates(NV,[np.mod(x,48),np.mod(y,48),np.mod(z,48)],order=1,mode='grid-wrap')
def smin(a,b,k):
    h=np.clip(.5+.5*(b-a)/k,0,1); return b*(1-h)+a*h-k*h*(1-h)
def smax(a,b,k): return -smin(-a,-b,k)
def rcone(P,a,b,r1,r2,sz=1.0):
    a=np.array(a,float);b=np.array(b,float);ba=b-a
    d=[P[i]-a[i] for i in range(3)]
    t=np.clip((d[0]*ba[0]+d[1]*ba[1]+d[2]*ba[2])/(ba@ba),0,1)
    q=[d[i]-ba[i]*t for i in range(3)]
    return np.sqrt(q[0]**2+q[1]**2+(q[2]/sz)**2)-(r1+(r2-r1)*t)
def ell(P,c,r):
    q=[(P[i]-c[i])/r[i] for i in range(3)]
    k0=np.sqrt(sum(v*v for v in q)); k1=np.sqrt(sum((q[i]/r[i])**2 for i in range(3)))+1e-9
    return k0*(k0-1)/k1
def rbox(P,c,h,r):
    q=[np.abs(P[i]-c[i])-h[i]+r for i in range(3)]
    o=np.sqrt(sum(np.maximum(v,0)**2 for v in q)); return o+np.minimum(np.maximum(q[0],np.maximum(q[1],q[2])),0)-r
def loft(P,ys,A,B,cz=None):
    a=np.interp(P[1],ys,A); b=np.interp(P[1],ys,B); z=P[2]-(np.interp(P[1],ys,cz) if cz is not None else 0)
    n=2.4
    k=(np.abs(P[0]/a)**n+np.abs(z/b)**n)**(1/n)
    return (k-1)*np.minimum(a,b)
# joints
FX=.11
S=np.array([.185,1.455,0]); UA=.285; FA=.255; ang=np.radians(38)
ad=np.array([np.sin(ang),-np.cos(ang),0]); E_=S+ad*UA; W_=E_+ad*FA; HND=W_+ad*.075
verts=[];norms=[];bones=[];wts=[];mats=[];aos=[];faces=[];base=0
OCC=[]
def add(v,n,bi,bw,m,f):
    global base
    verts.append(v);norms.append(n);bones.append(bi);wts.append(bw);mats.append(np.full(len(v),m) if np.isscalar(m) else m);faces.append(f+base);base+=len(v)
def mesh(fn,lo,hi,h,mat,wf):
    h=h*SC
    ax=[np.arange(lo[i]-2*h,hi[i]+2.01*h,h) for i in range(3)]
    P=np.meshgrid(*ax,indexing='ij')
    d=fn(P)
    v,f,n,_=marching_cubes(d,0,spacing=(h,h,h))
    v=v+np.array([a[0] for a in ax])
    # gradient normals
    e=h*.6
    g=np.stack([fn([v[:,0]+(i==0)*e,v[:,1]+(i==1)*e,v[:,2]+(i==2)*e])-fn([v[:,0]-(i==0)*e,v[:,1]-(i==1)*e,v[:,2]-(i==2)*e]) for i in range(3)],1)
    g/=np.linalg.norm(g,axis=1,keepdims=True)+1e-9
    c=np.cross(v[f[:,1]]-v[f[:,0]],v[f[:,2]]-v[f[:,0]])
    if (np.einsum('ij,ij->i',c,g[f[:,0]])<0).mean()>.5: f=f[:,::-1]
    bi,bw=wf(v); add(v,g,bi,bw,mat,f)
def ss(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def pack(W):  # W dict bone->weight
    ks=list(W); M=np.stack([W[k] for k in ks],1); idx=np.argsort(-M,1)[:,:4]
    if M.shape[1]<4: 
        M=np.pad(M,((0,0),(0,4-M.shape[1]))); ks=ks+[0]*(4-len(ks)); idx=np.argsort(-M,1)[:,:4]
    w=np.take_along_axis(M,idx,1); w/=w.sum(1,keepdims=True)+1e-9
    return np.array(ks)[idx],w
def rigid(b): return lambda v:(np.tile([b,0,0,0],(len(v),1)),np.tile([1.,0,0,0],(len(v),1)))
AX=lambda P:[np.abs(P[0]),P[1],P[2]]
# ---- jacket
def jacket(P):
    Q=AX(P)
    t=loft(P,[.78,.84,.95,1.08,1.22,1.36,1.45,1.50,1.54,1.60],[.216,.222,.222,.205,.203,.203,.172,.118,.085,.082],[.168,.172,.170,.148,.146,.144,.122,.094,.085,.082],[.014,.013,.012,.004,.0,.0,.008,.004,-.006,-.012])
    arm=smin(rcone(Q,S,E_,.078,.069),rcone(Q,E_,W_,.070,.058),.02)
    d=smin(t,arm,.05)
    # folds: more at elbows, waist
    el=np.exp(-((Q[0]-E_[0])**2+(Q[1]-E_[1])**2)/.012)
    wa=np.exp(-((P[1]-1.05)/.09)**2)*(Q[0]<.22)
    al=(Q[0]-S[0])*ad[0]+(P[1]-S[1])*ad[1]; onarm=ss(.03,.10,al)*(Q[0]>.2)*((Q[0]-.185)*.788+(P[1]-1.455)*.616>-.14)
    # cloth hangs in rolls: rings round the sleeve, tight at the inside of the elbow and at the cuff, and loose rolls above the hem
    wob=noise(P[0]*14+3,P[1]*14,P[2]*16)
    cuffy=np.exp(-((al-(UA+FA-.07))/.06)**2)
    roll=np.abs(noise(al*46+wob*2.2,P[2]*13+wob,Q[0]*5+7))
    d=d+onarm*(.004-roll*(.010+.016*el+.016*cuffy))
    f=noise(P[0]*18+3,P[1]*40+wob*2,P[2]*18)*(.007+.013*wa)*(1-onarm)
    d=d+f
    # drawn-in hem with a band
    d=d+(1-onarm)*(.010*ss(.875,.845,P[1])+.004*np.exp(-((P[1]-.872)/.006)**2))
    # quilting channels on torso
    q=np.abs(((P[1]-.9)/.085)%1-.5)*2
    d=d+.0030*np.exp(-((1-q)/.10)**2)*(Q[0]<.17)*(P[1]>.96)*(P[1]<1.36)
    d=smax(d,.825-P[1],.010); d=smax(d,P[1]-1.585,.012)
    d=smax(d,(Q[0]*ad[0]+(P[1]-S[1])*ad[1])-(S[0]*ad[0]+UA+FA+.0),.01)
    # open collar
    d=smax(d,-(np.sqrt(P[0]**2+(P[2]+.008)**2)-.068+np.maximum(0,1.545-P[1])*3),.008)
    return d
def wj(v):
    x=np.abs(v[:,0]);y=v[:,1]; t=(x-S[0])*ad[0]+(y-S[1])*ad[1]
    off=np.abs((x-S[0])*(-ad[1])+(y-S[1])*ad[0])
    a=ss(-.045,.075,t)*ss(.17,.10,off)
    fo=ss(UA-.055,UA+.055,t)
    pel=ss(1.10,.93,y);ch=ss(1.10,1.30,y);ab=np.clip(1-pel-ch,0,1)
    hd=ss(1.52,1.62,y)*.35
    L=v[:,0]<0; W={}
    W[0]=pel*(1-a);W[1]=ab*(1-a);W[2]=ch*(1-a)*(1-hd);W[3]=ch*(1-a)*hd
    W[4]=a*(1-fo)*L;W[5]=a*fo*L;W[7]=a*(1-fo)*~L;W[8]=a*fo*~L
    # the skirt of the jacket gives way to the thighs
    sk=.55*ss(.98,.83,y)*W[0]; lf=ss(.07,-.07,v[:,0]); W[0]=W[0]-sk; W[10]=sk*lf; W[13]=sk*(1-lf)
    return pack(W)
mesh(jacket,(-.63,.80,-.20),(.63,1.60,.20),.0085,0,wj)
# ---- trousers
def pants(P):
    Q=AX(P)
    pel=loft(P,[.80,.88,.98,1.06],[.160,.170,.158,.140],[.112,.122,.112,.10],[.02,.018,.008,0])
    pel=smax(pel,.86-P[1],.05)
    leg=smin(rcone(Q,(.100,.94,.004),(FX,.545,-.004),.102,.086),rcone(Q,(FX,.545,-.004),(FX,.17,.010),.086,.094),.03)
    d=smin(pel,leg,.045)
    kn=np.exp(-((P[1]-.52)/.10)**2);cu=np.exp(-((P[1]-.27)/.08)**2)
    kb=kn*ss(-.03,.05,P[2]); wob=noise(P[0]*14+9,P[1]*14,P[2]*14)
    roll=np.abs(noise(P[0]*9+2,P[1]*42+wob*2.4,P[2]*11))
    d=d+.003-roll*(.008+.018*kb+.020*cu)
    d=d+.004*np.exp(-((P[1]-.185)/.005)**2)
    d=smax(d,.140-P[1],.010); d=smax(d,P[1]-1.05,.01)
    return d
def wp(v):
    y=v[:,1];L=v[:,0]<0
    th=ss(1.0,.86,y); 
    kn=ss(.60,.48,y)
    W={0:1-th,10:th*(1-kn)*L,11:th*kn*L,13:th*(1-kn)*~L,14:th*kn*~L}
    return pack(W)
mesh(pants,(-.23,.13,-.18),(.23,1.06,.20),.0085,2,wp)
# ---- boots (built for one side then mirrored through sign)
for sgn,ft,sh in((-1,12,11),(1,15,14)):
    cx=sgn*FX
    def shell(P):
        X=[P[0]-cx,P[1],P[2]]
        d=rbox(X,(0,.052,-.030),(.049,.052,.158),.030)
        toe=ell(X,(0,.040,-.120),(.050,.052,.072)); d=smin(d,toe,.02)
        d=smax(d,(X[1]-.105)+(-X[2]-.02)*.36*(X[2]<0),.02)
        heel=ell(X,(0,.085,.045),(.050,.095,.066)); d=smin(d,heel,.03)
        ins=ell(X,(0,.10,-.03),(.046,.066,.08)); d=smin(d,ins,.025)
        return smax(d,-X[1],.004)
    mesh(shell,(cx-.06,0,-.20),(cx+.06,.20,.14),.007,3,rigid(ft))
    def cuff(P):
        X=[P[0]-cx,P[1],P[2]]
        d=rcone(X,(0,.13,.004),(0,.315,.0),.066,.071,1.12)
        d=smax(d,.105-X[1],.01)
        return smax(d,X[1]-.335,.008)
    mesh(cuff,(cx-.09,.10,-.10),(cx+.09,.34,.10),.008,4,rigid(sh))
    def buck(P):
        X=[(P[0]-cx)*sgn,P[1],P[2]]
        d=rbox(X,(.050,.055,-.085),(.010,.008,.030),.003)
        return np.minimum(d,rbox(X,(.050,.075,-.035),(.010,.008,.030),.003))
    mesh(buck,(cx-.075,.03,-.13),(cx+.075,.10,.01),.0045,5,rigid(ft))
    def buck2(P):
        X=[(P[0]-cx)*sgn,P[1],P[2]]
        d=rbox(X,(.064,.165,-.020),(.012,.009,.034),.003)
        return np.minimum(d,rbox(X,(.068,.215,-.020),(.012,.009,.034),.003))
    mesh(buck2,(cx-.09,.14,-.07),(cx+.09,.24,.03),.0045,5,rigid(sh))
    def sole(P):
        X=[P[0]-cx,P[1],P[2]]
        return rbox(X,(0,.009,-.030),(.036,.011,.170),.006)
    mesh(sole,(cx-.05,-.01,-.21),(cx+.05,.03,.15),.006,6,rigid(ft))
# ---- gloves
for sgn,hb,fb in((-1,6,5),(1,9,8)):
    c=HND*np.array([sgn,1,1]); a=ad*np.array([sgn,1,1])
    lat=np.array([a[1],-a[0],0])
    def glove(P):
        d3=[P[i]-c[i] for i in range(3)]
        u=sum(d3[i]*a[i] for i in range(3)); w=sum(d3[i]*lat[i] for i in range(3)); z=d3[2]
        L=[u,w,z]
        d=rbox(L,(.0,0,0),(.050,.040,.046),.030)
        for k in range(4):
            fz=-.036+.024*k
            d=smin(d,rcone(L,(.030,-.034*1,fz),(.046,.028,fz),.0165,.0155),.007)
        d=smin(d,rcone(L,(-.02,.030,-.040),(.030,.036,-.046),.019,.016),.010)
        d=smin(d,rcone(L,(-.095,0,0),(-.040,0,0),.060,.047),.02)
        d=smax(d,-(u+.120),.006)
        return d
    r=.15
    mesh(glove,c-r,c+r,.0065,7,rigid(hb))
# ---- head
HC=(0,1.695,.004)
def hel(P):
    d=ell(P,HC,(.116,.128,.142))
    fr=rbox(P,(0,1.600,-.145),(.20,.062,.115),.03)  # face opening
    d=smax(d,-fr,.012)
    d=smax(d,1.590-P[1],.012)
    d=smax(d,-ell(P,(0,1.66,-.01),(.094,.115,.112)),.008)
    brim=ell(P,(0,1.722,-.088),(.092,.014,.062)); d=smin(d,brim,.012)
    vent=np.minimum(rbox([np.abs(P[0])-.040,P[1],P[2]],(0,1.80,-.02),(.007,.05,.045),.006),rbox([np.abs(P[0])-.062,P[1],P[2]],(0,1.79,.05),(.007,.05,.03),.006))
    return smax(d,-(vent+.0),.006)
mesh(hel,(-.13,1.58,-.17),(.13,1.84,.16),.0065,8,rigid(3))
def lens(P):
    d=ell(P,(0,1.665,-.012),(.098,.10,.118))
    d=smax(d,-(ell(P,(0,1.665,-.012),(.088,.09,.106))),.004)
    b=rbox(P,(0,1.668,-.10),(.086,.040,.085),.026)
    nose=rcone(P,(0,1.60,-.13),(0,1.636,-.12),.030,.012)
    return smax(smax(d,b,.006),-nose,.006)
mesh(lens,(-.11,1.60,-.15),(.11,1.73,-.02),.0055,9,rigid(3))
def frame(P):
    d=ell(P,(0,1.665,-.010),(.101,.103,.119))
    d=smax(d,-(ell(P,(0,1.665,-.010),(.085,.088,.102))),.004)
    o=rbox(P,(0,1.668,-.10),(.094,.048,.088),.030); i=rbox(P,(0,1.668,-.12),(.080,.034,.12),.022)
    nose=rcone(P,(0,1.595,-.13),(0,1.632,-.12),.026,.010)
    return smax(smax(smax(d,o,.004),-i,.004),-nose,.004)
mesh(frame,(-.115,1.60,-.15),(.115,1.735,-.01),.005,10,rigid(3))
def strap(P):
    d=ell(P,HC,(.121,.133,.147)); d=smax(d,-ell(P,HC,(.114,.126,.140)),.002)
    return smax(smax(d,np.abs(P[1]-(1.672+P[2]*.10))-.019,.003),-.055-P[2],.004)
mesh(strap,(-.13,1.63,-.07),(.13,1.72,.16),.006,10,rigid(3))
def face(P):
    d=ell(P,(0,1.640,-.022),(.080,.105,.092))
    d=smin(d,ell(P,(0,1.622,-.112),(.013,.022,.016)),.012)
    return smax(d,1.575-P[1],.01)
mesh(face,(-.10,1.56,-.14),(.10,1.76,.09),.007,11,rigid(3))
def gait(P):
    d=ell(P,(0,1.585,-.030),(.079,.052,.084))
    d=smin(d,rcone(P,(0,1.50,.0),(0,1.58,-.01),.072,.070),.03)
    d=smin(d,ell(P,(0,1.592,-.100),(.030,.030,.022)),.02)
    d=d+noise(P[0]*40,P[1]*90,P[2]*40)*.006
    return smax(d,P[1]-1.618+np.maximum(0,P[2]+.03)*.3,.008)
def wg(v):
    h=ss(1.51,1.575,v[:,1]); return pack({2:1-h,3:h})
mesh(gait,(-.10,1.46,-.15),(.10,1.63,.10),.007,12,wg)
# ---- rigid hard parts
def quadmesh(rings,m,b,cap=True):
    n=len(rings[0]); v=np.concatenate(rings); f=[]
    for i in range(len(rings)-1):
        for j in range(n):
            a=i*n+j;c=i*n+(j+1)%n;d_=a+n;e=c+n; f+=[(a,c,d_),(c,e,d_)]
    f=np.array(f)
    V=v[f].reshape(-1,3); N=np.cross(V[1::3]-V[0::3],V[2::3]-V[0::3]); 
    ln=np.linalg.norm(N,axis=1,keepdims=True); ok=ln[:,0]>1e-12; 
    N=N/np.maximum(ln,1e-12)
    return V.reshape(-1,3,3)[ok],N[ok]
def addflat(T,N,m,b,smoothing=None):
    n=len(T); v=T.reshape(-1,3); nn=np.repeat(N,3,0)
    if smoothing:
        key=np.round(v*20000).astype(int); d={}
        for i,k in enumerate(map(tuple,key)): d.setdefault(k,[]).append(i)
        out=nn.copy()
        for ids in d.values():
            A=nn[ids]; G=A@A.T>smoothing
            for r,i in enumerate(ids): s=A[G[r]].sum(0); out[i]=s/np.linalg.norm(s)
        nn=out
    add(v,nn,np.tile([b,0,0,0],(3*n,1)),np.tile([1.,0,0,0],(3*n,1)),m,np.arange(3*n).reshape(-1,3))
def box(c,h,m,b,bev=.003):
    c=np.array(c);h=np.array(h)
    rings=[]
    for y,s in((-h[1],0),(h[1]-bev,0),(h[1],bev)):
        rings.append(np.array([[-h[0]+s,y,-h[2]+s],[-h[0]+s,y,h[2]-s],[h[0]-s,y,h[2]-s],[h[0]-s,y,-h[2]+s]])+c)
    top=rings[-1]; T,N=quadmesh(rings,m,b)
    cap=np.array([[top[0],top[1],top[2]],[top[0],top[2],top[3]]]); cn=np.array([[0,1,0]]*2)
    # orient outward
    ce=T.mean(1)-c; fl=np.einsum('ij,ij->i',ce,N)<0; T[fl]=T[fl][:,::-1]; N[fl]*=-1
    if np.cross(cap[0][1]-cap[0][0],cap[0][2]-cap[0][0])[1]<0: cap=cap[:,::-1]
    addflat(np.concatenate([T,cap]),np.concatenate([N,cn]),m,b)
def ski(b):
    L0,L1=-.93,.80 # tip, tail (forward is -z)
    zs=np.concatenate([np.linspace(L0,L0+.24,16)[:-1],np.linspace(L0+.24,L1-.08,26)[:-1],np.linspace(L1-.08,L1,6)])
    def w(z):
        u=(z-L0)/(L1-L0); a=np.interp(u,[0,.02,.05,.10,.16],[0.004,.034,.050,.0595,.0625])
        if u>.16: a=.0365+(.0625-.0365)*((.54-u)/.38)**2 if u<.54 else .0365+(.0535-.0365)*((u-.54)/.43)**2
        if u>.97: a*=np.sqrt(max(0.02,1-((u-.97)/.031)**2*.75))
        return a
    def rock(z):
        t=max(0,(L0+.24-z)/.24); s=max(0,(z-(L1-.09))/.09); return .085*t**2.1+.014*s**2
    def th(z): return .006+.011*np.exp(-((z+.02)/.42)**2)
    base=[];edg=[];side=[];top=[]
    for z in zs:
        a=w(z);y=rock(z);t=th(z)
        base.append([(-a+.002,y,z),(0,y,z),(a-.002,y,z)])
        side.append([(-a,y+.0025,z),(-a+.004,y+t-.002,z)]); top.append([(-a+.004,y+t-.002,z),(-a*.55,y+t,z),(0,y+t,z),(a*.55,y+t,z),(a-.004,y+t-.002,z)])
        edg.append([(-a+.002,y,z),(-a,y,z),(-a,y+.0025,z)])
    def strip(S_,m,flip,mir=False):
        S_=np.array(S_,float)
        if mir: S_=S_*np.array([-1,1,1]); flip=not flip
        T=[]
        for i in range(len(S_)-1):
            for j in range(S_.shape[1]-1):
                p,q,r,s=S_[i,j],S_[i,j+1],S_[i+1,j],S_[i+1,j+1]
                T+=[(p,q,r),(q,s,r)] if not flip else [(p,r,q),(q,r,s)]
        T=np.array(T); N=np.cross(T[:,1]-T[:,0],T[:,2]-T[:,0]); ln=np.linalg.norm(N,axis=1); ok=ln>1e-10; T=T[ok];N=N[ok]/ln[ok][:,None]
        addflat(T,N,m,b,.7)
    strip(top,13,True); strip(base,14,False)
    for mir in(False,True): strip(edg,15,True,mir); strip(side,16,True,mir)
    box((0,.030,-.215),(.030,.014,.045),17,b); box((0,.052,-.205),(.024,.012,.022),17,b)
    box((0,.030,.150),(.032,.014,.060),17,b); box((0,.062,.158),(.022,.024,.030),17,b); box((0,.022,-.03),(.030,.006,.16),16,b)
def pole(b):
    def cyl(y0,y1,r0,r1,m,n=10):
        a=np.linspace(0,2*np.pi,n,endpoint=False); c=np.stack([np.cos(a),0*a,np.sin(a)],1)
        R=[c*max(r0,1e-4)*.0+np.array([0,y0,0]),c*r0+np.array([0,y0,0]),c*r1+np.array([0,y1,0]),c*0+np.array([0,y1,0])]
        T,N=quadmesh(R,m,b); ce=T.mean(1)-np.array([0,(y0+y1)/2,0]); fl=np.einsum('ij,ij->i',ce,N)<0; T[fl]=T[fl][:,::-1]; N[fl]*=-1
        addflat(T,N,m,b,.6)
    cyl(-1.10,-.05,.0045,.0075,18); cyl(-.06,.055,.0125,.0165,19); cyl(.055,.068,.021,.018,19)
    cyl(-1.065,-1.050,.030,.012,19,12); cyl(-1.135,-1.10,.0015,.0045,15)
ski(16);ski(17);pole(18);pole(19)
V=np.concatenate(verts);N=np.concatenate(norms);B=np.concatenate(bones);W=np.concatenate(wts);M=np.concatenate(mats);F=np.concatenate(faces)
# ambient occlusion from blurred occupancy of body parts
h=.02; lo=np.array([-.7,-.05,-.3]); dims=(70,100,32); G=np.meshgrid(*[lo[i]+h*np.arange(dims[i]) for i in range(3)],indexing='ij')
occ=np.minimum(jacket(G),pants(G)); occ=np.minimum(occ,ell(G,HC,(.116,.128,.142))); O=gaussian_filter((occ<0).astype(float),2.0)
p=(V+N*.045-lo)/h; ao=1-np.clip(map_coordinates(O,p.T,order=1,mode='constant')*1.25,0,.8)
ao[np.isin(B[:,0],[16,17,18,19])]=1; ao[np.isin(M,[9,15])]=1
wi=np.round(W*255).astype(int); wi[:,0]+=255-wi.sum(1)
print('verts',len(V),'tris',len(F))
vb=np.zeros(len(V),dtype=[('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4),('m','u1',4)])
vb['p']=V; vb['n'][:,:3]=np.round(N*127); vb['b']=B; vb['w']=wi; vb['m'][:,0]=M; vb['m'][:,1]=np.round(ao*255)
with open(OUT,'wb') as o:
    o.write(struct.pack('<ii',len(V),F.size)); o.write(vb.tobytes()); o.write(F.astype('<u4').tobytes())
