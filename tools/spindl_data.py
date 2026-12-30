"""Real Spindleruv Mlyn: reads OpenStreetMap features (Overture Maps extracts in geodata/), the Czech land survey 2 m terrain and surface models (tools: cuzk.py) and Copernicus GLO-30 for the far mountains,
writes assets/spindl.bin and a report of every run against the resort's published figures. Local frame: x east, z south, metres, origin O (UTM 33N)."""
import numpy as np,pyarrow.parquet as pq,shapely,shapely.wkb,shapely.ops,heapq,struct,sys,os,math,json
from shapely.geometry import LineString,Point,Polygon,box
from pyproj import Transformer
from scipy.ndimage import map_coordinates,gaussian_filter,gaussian_filter1d
HERE=os.path.dirname(os.path.dirname(os.path.abspath(__file__))); GEO=HERE+'/geodata/'
T=Transformer.from_crs(4326,32633,always_xy=True); O=(542300.0,5619200.0)
E0,E1,N0,N1=539500,545700,5616700,5624300   # detailed area
def loc(c): c=np.asarray(c,float); e,n=T.transform(c[:,0],c[:,1]); return np.c_[e,n]
def rows(n): return pq.read_table(GEO+n+'.parquet').to_pylist()
def rid(r): return (r['sources'][0].get('record_id') or '').split('@')[0]
# ---------------------------------------------------------------- masks
from PIL import Image,ImageDraw
MS=4.0; mw,mh=int((E1-E0)/MS),int((N1-N0)/MS); SS=2
def raster(geoms,width=0):
    im=Image.new('L',(mw*SS,mh*SS),0); d=ImageDraw.Draw(im); q=lambda c:[((x-E0)/MS*SS,(N1-y)/MS*SS) for x,y in c]
    for g in geoms:
        if g.geom_type in('Polygon','MultiPolygon'):
            for p in ([g] if g.geom_type=='Polygon' else g.geoms):
                d.polygon(q(p.exterior.coords),fill=255)
                for h in p.interiors: d.polygon(q(h.coords),fill=0)
        elif g.geom_type=='LineString': d.line(q(g.coords),fill=255,width=max(1,int(width/MS*SS)),joint='curve')
    return np.asarray(im.resize((mw,mh),Image.BOX)).astype(np.float32)/255
def G(r): return shapely.transform(shapely.wkb.loads(r['geometry']),lambda c:np.c_[T.transform(c[:,0],c[:,1])])
bb=box(E0-3000,N0-3000,E1+3000,N1+3000)
land=rows('land'); fpoly=[G(r).buffer(0) for r in land if r['subtype']=='forest' and shapely.wkb.loads(r['geometry']).geom_type!='Point']
forest_u=shapely.ops.unary_union(fpoly)
forest=raster([p for p in (forest_u.geoms if forest_u.geom_type=='MultiPolygon' else [forest_u])])
wat=rows('water'); water=raster([G(r) for r in wat if shapely.wkb.loads(r['geometry']).geom_type in('Polygon','MultiPolygon')])
seg=rows('segment'); roads=[G(r) for r in seg if r.get('class') in('secondary','tertiary','primary')]; small=[G(r) for r in seg if r.get('class') in('residential','unclassified')]
road=np.maximum(raster(roads,9),raster(small,6)*.7)
def msk(M,e,n): return map_coordinates(M,[(N1-np.asarray(n))/MS-.5,(np.asarray(e)-E0)/MS-.5],order=1,mode='nearest')
# ---------------------------------------------------------------- heights
import rasterio
from rasterio.warp import reproject,Resampling
SRC=GEO+'glo_wide.npz'
if not os.path.exists(SRC):
    with rasterio.open('/vsicurl/https://copernicus-dem-30m.s3.amazonaws.com/Copernicus_DSM_COG_10_N50_00_E015_00_DEM/Copernicus_DSM_COG_10_N50_00_E015_00_DEM.tif') as d:
        w=d.window(15.25,50.52,15.98,50.93); a=d.read(1,window=w); np.savez(SRC,a=a,T=np.array(d.window_transform(w))[:6])
g=np.load(SRC); tr=rasterio.Affine(*g['T'])
def grid(e0,n1,step,w,h,res=Resampling.cubic):
    out=np.zeros((h,w),np.float32); reproject(g['a'].astype(np.float32),out,src_transform=tr,src_crs='EPSG:4326',dst_transform=rasterio.Affine(step,0,e0-step/2,0,-step,n1+step/2),dst_crs='EPSG:32633',resampling=res); return out
GS=4.0; gw,gh=int((E1-E0)/GS),int((N1-N0)/GS)   # samples sit in cell centres
H_=lambda n:np.load(GEO+n+'.npy') if os.path.exists(GEO+n+'.npy') else np.load(GEO+'heights.npz')[n]   # fresh downloads from cuzk.py win over the packed copy
raw2=H_('dmr5g'); top2=H_('dmp')
glo2=grid(E0+1,N1-1,2.0,raw2.shape[1],raw2.shape[0]); bad=raw2<100; bad=gaussian_filter(bad.astype(np.float32),3)>.02; blend=np.clip(gaussian_filter(bad.astype(np.float32),25)*2,0,1); blend[bad]=1
raw2=np.where(raw2<100,glo2,raw2)*(1-blend)+glo2*blend; can2=np.where(bad|(top2<100),0,top2-raw2*(1)); can2=np.clip(can2,0,40)
bmask=np.zeros(raw2.shape,np.float32)
for r in rows('building'):
    p=G(r)
    if p.geom_type=='Polygon':
        x0,y0,x1,y1=p.buffer(3).bounds; i0,i1,j0,j1=int((x0-E0)/2),int((x1-E0)/2)+1,int((N1-y1)/2),int((N1-y0)/2)+1
        if i0>0 and j0>0 and i1<raw2.shape[1] and j1<raw2.shape[0]: bmask[j0:j1,i0:i1]=1
can2*=1-bmask
cell=lambda a:a.reshape(gh,2,gw,2)
ground=cell(raw2.astype(np.float64)).mean((1,3)); canopy=cell(can2).max((1,3))
def hgt(e,n,A=None): return map_coordinates(ground if A is None else A,[(N1-np.asarray(n,float))/GS-.5,(np.asarray(e,float)-E0)/GS-.5],order=3,mode='nearest')
def can(p): i=int((p[0]-E0)/2);j=int((N1-p[1])/2); return can2[j,i]
WS=100.0; ww=480; wh=440; WE,WN=O[0]-22000,O[1]+22000; wide=grid(WE,WN,WS,ww,wh,Resampling.average)
# ---------------------------------------------------------------- piste graph
nodes={}; adj={}
def nid(p): k=(round(p[0],1),round(p[1],1)); adj.setdefault(k,{}); return k
WAY={}
PREF={'4':['w38657726'],'5':['w47892495'],'18':['w672698731'],'16':['w48029631','w673433014'],'3':['w38657726','w29420234'],'20':['w48029633'],'2':['w48029619'],'6':['w108090332','w108090326','w673449161','w48029646'],'14':['w48029627'],'19':['w38657014','w1484399196'],'A':['w48029627','w1263237509'],'15':['w1263237509'],'B':['w47892496','w48029643','w47892495']}
skip={'w150474761','w1051444389','w48029628','w48029641','w109002846'}
for r in rows('land_use'):
    t=dict(r.get('source_tags') or []); w=shapely.wkb.loads(r['geometry'])
    if t.get('piste:type')!='downhill' or w.geom_type!='LineString' or rid(r) in skip: continue
    c=loc(w.coords)
    if c[:,0].min()<E0 or c[:,0].max()>E1 or c[:,1].min()<N0 or c[:,1].max()>N1: continue
    for a,b in zip(c[:-1],c[1:]): a,b=nid(a),nid(b); d=math.dist(a,b); adj[a][b]=d; adj[b][a]=d; WAY[a,b]=WAY[b,a]=rid(r)
def add(pts):
    for a,b in zip(pts[:-1],pts[1:]): a,b=nid(a),nid(b); d=math.dist(a,b); adj[a][b]=d; adj[b][a]=d
near=lambda p:min(adj,key=lambda k:math.dist(k,p))
# new for winter 2026/27: the cleared strips are in the forest outline, the centre lines are ours, set in the middle of them
les0=near((541913,5620133)); add([les0,(541850,5620095),(541785,5620045),(541757,5619985),(541738,5619900),(541700,5619815),(541640,5619722),(541583,5619640),(541535,5619565),(541552,5619502),(541620,5619470),(541700,5619437),(541745,5619405),(541772,5619350),(541788,5619295),(541806,5619262),(541822,5619215)])
pre0=near((542160,5618730)); add([pre0,(542105,5618790),(542040,5618860),(541965,5618935),(541890,5619005),(541858,5619060),(541852,5619112),(541836,5619165),(541822,5619215)])
def route(ps,pref=()):
    out=[]
    for a,b in zip(ps[:-1],ps[1:]):
        a,b=near(a),near(b); D={a:0};P={};Q=[(0,a)]
        while Q:
            d,u=heapq.heappop(Q)
            if u==b: break
            if d>D[u]: continue
            for v,w in adj[u].items():
                if WAY.get((u,v)) in pref: w*=.1
                if d+w<D.get(v,1e18): D[v]=d+w;P[v]=u;heapq.heappush(Q,(d+w,v))
        if b not in D: raise SystemExit(('no way',a,b))
        k=[b]
        while k[-1]!=a: k.append(P[k[-1]])
        k=k[::-1]; out+=k if not out else k[1:]
    return np.array(out)
LL=lambda lo,la:tuple(loc([(lo,la)])[0])
MT=LL(15.58285,50.74137); PT=LL(15.61651,50.70698); HT=LL(15.60463,50.71202); P1=(541822,5619215); SPB=LL(15.61343,50.72021)
# number, name, colour 0 blue 1 red 2 black, group, published length, published drop, stops on the way, road-like
RUNS=[
('14','Červená',1,0,2300,488,[MT,LL(15.60545,50.73245),LL(15.60660,50.73392)],0),
('12','Černá',2,0,1000,280,[LL(15.59536,50.73838),LL(15.60666,50.73339)],0),
('13','Tréninková',0,0,1100,203,[LL(15.58301,50.74141),LL(15.59504,50.73765)],0),
('15','Lesní',1,0,1900,250,[LL(15.59699,50.73592),les0,P1],0),
('16','Mísečky Turistická',1,0,1350,240,[LL(15.58191,50.74110),LL(15.57884,50.73992),LL(15.57289,50.73476),LL(15.5689,50.73318)],0),
('18','Vrcholová',0,0,2100,255,[LL(15.58191,50.74110),LL(15.57333,50.73391)],0),
('19','Vodovodní cesta',0,0,2700,245,[LL(15.57333,50.73391),les0,LL(15.60672,50.73345)],1),
('6','FIS World Cup',2,1,1375,450,[LL(15.61618,50.70774),LL(15.61714,50.71055),LL(15.61603,50.71335),LL(15.6148,50.71757),LL(15.61458,50.72039)],0),
('5','Červená FIS',1,1,1950,450,[LL(15.61655,50.70688),LL(15.61312,50.72008)],0),
('4','Turistická',0,1,2700,450,[PT,LL(15.61236,50.72059)],0),
('6a','Hřiště',1,1,690,190,[LL(15.61866,50.7076),LL(15.61675,50.71376)],0),
('7','Stoh',2,1,1122,407,[LL(15.64226,50.71856),LL(15.63249,50.72503)],0),
('1','Přehradní',1,1,1750,355,[LL(15.60445,50.71204),pre0,P1],0),
('2','Hromovka I',1,1,1540,340,[HT,LL(15.60068,50.72404)],0),
('3','Hromovka II',1,1,1500,340,[LL(15.60531,50.71213),LL(15.60535,50.7198),LL(15.60071,50.72444)],0),
('20','Labská',1,2,1770,310,[LL(15.57128,50.72453),LL(15.58082,50.71478)],0),
('21','Davidovky',1,2,1500,200,[LL(15.60124,50.76774),LL(15.60059,50.7574)],0),
('A','Medvědín to P1',1,3,0,0,[MT,LL(15.59699,50.73592),les0,P1],0),
('B','Hromovka to Svatý Petr',1,3,0,0,[LL(15.60465,50.71214),LL(15.60467,50.71357),LL(15.60858,50.71473),SPB],0),
]
isF=lambda p: can(p)>3.5
def side(p,d,mx=70):
    for r in np.arange(0,mx,2.0):
        if isF(p+d*r) and isF(p+d*(r+3)): return r
    return mx
ST=5.0; RR=[]
def resample(c,st):
    L=LineString(c); n=max(2,int(round(L.length/st))); return np.array([L.interpolate(L.length*i/n).coords[0] for i in range(n+1)]),L.length
for no,nm,col,grp,pl,pd,wp,rd in RUNS:
    c=route(wp,PREF.get(no,())); c,L0=resample(c,ST); 
    for it in range(3): # centre between the forest edges
        t=np.gradient(gaussian_filter1d(c,3,axis=0,mode='nearest'),axis=0); t/=np.linalg.norm(t,axis=1)[:,None]; r=np.c_[t[:,1],-t[:,0]]
        a=np.array([side(p,q) for p,q in zip(c,r)]); b=np.array([side(p,-q) for p,q in zip(c,r)])
        lim=32 if not rd else 14; both=(a<lim*1.6)&(b<lim*1.6)&(a+b>10); sh=np.where(both,(a-b)/2,0); sh=np.clip(sh,-12,12)*.7; env=np.minimum(1,np.minimum(np.arange(len(c)),np.arange(len(c))[::-1])/6); c=c+r*gaussian_filter1d(sh,4,mode='nearest')[:,None]*env[:,None]
    c=np.c_[gaussian_filter1d(c[:,0],2.5,mode='nearest'),gaussian_filter1d(c[:,1],2.5,mode='nearest')]; c,L=resample(c,ST)
    t=np.gradient(gaussian_filter1d(c,2,axis=0,mode='nearest'),axis=0); t/=np.linalg.norm(t,axis=1)[:,None]; r=np.c_[t[:,1],-t[:,0]]
    a=np.array([side(p,q) for p,q in zip(c,r)]); b=np.array([side(p,-q) for p,q in zip(c,r)])
    hw=np.minimum(np.minimum(a,b),30); hw=np.where(np.minimum(a,b)<6,np.maximum((a+b)/2,6),hw); lo=(7 if rd else 9.5); hw=np.clip(gaussian_filter1d(hw,4,mode='nearest')-1.0,lo,(13 if rd else 27))
    z=hgt(c[:,0],c[:,1]); 
    # one height line along the run: smoothed, never uphill by more than a little
    zs=gaussian_filter1d(z,(6 if no in('15','1','A','19') else 3.2),mode='nearest'); zs=zs+np.linspace(z[0]-zs[0],z[-1]-zs[-1],len(z)); zs=np.minimum.accumulate(zs+np.arange(len(z))*-.0)*.7+zs*.3
    s5=-(zs[10:]-zs[:-10])/(L/(len(c)-1)*10); L3=float(np.sum(np.hypot(np.hypot(*np.diff(c,axis=0).T),np.diff(zs))))
    RR.append(dict(no=no,nm=nm,col=col,grp=grp,pl=pl,pd=pd,c=c,hw=hw,z=zs,L=L,L3=L3,drop=zs[0]-zs[-1],rd=rd))
    print('%-3s %-24s len %5.0f (resort %4d)  drop %4.0f (resort %3d)  avg %4.1f%% max50 %4.1f%%  width %2.0f-%2.0f m, start %.0f end %.0f, raw drop %.0f'%(no,nm,L3,pl,zs[0]-zs[-1],pd,100*(zs[0]-zs[-1])/L,100*s5.max(),2*hw.min(),2*hw.max(),zs[0],zs[-1],z[0]-z[-1]))
# ---------------------------------------------------------------- lifts
LF=[]; kinds={'chair_lift':0,'t-bar':1,'platter':1,'j-bar':1,'drag_lift':1}
for r in rows('infrastructure'):
    t=dict(r.get('source_tags') or []); w=shapely.wkb.loads(r['geometry'])
    if w.geom_type!='LineString' or t.get('aerialway') not in kinds or 'abandoned' in t or 'disused' in t: continue
    c=loc(w.coords)
    if c[:,0].min()<E0 or c[:,0].max()>E1 or c[:,1].min()<N0 or c[:,1].max()>N1: continue
    a,b=c[0],c[-1]; za,zb=hgt([a[0],b[0]],[a[1],b[1]])
    if za>zb: a,b=b,a
    if LineString([a,b]).length<150: continue
    LF.append((kinds[t['aerialway']],(r.get('names') or {}).get('primary') or '',int(t.get('aerialway:occupancy') or 1),a,b)); print('lift',LF[-1][:3],round(math.dist(a,b)),'%.0f-%.0f'%(min(za,zb),max(za,zb)))
# ---------------------------------------------------------------- buildings
BL=[]
hi2=np.where(bad|(top2<100),0,top2-raw2)
for r in rows('building'):
    p=G(r)
    if p.geom_type!='Polygon' or p.area<30: continue
    q=p.minimum_rotated_rectangle; c=np.array(q.exterior.coords)[:4]; m=c.mean(0)
    if not(E0<m[0]<E1 and N0<m[1]<N1): continue
    u=c[1]-c[0]; v=c[2]-c[1]; a,b=np.hypot(*u),np.hypot(*v)
    if a<b: u,a,b=v,b,a
    # height from the measured surface over the outline: top of the roof, and how much lower its edge is
    x0,y0,x1,y1=p.bounds; hs=[hi2[j,i] for j in range(int((N1-y1)/2),int((N1-y0)/2)+1) for i in range(int((x0-E0)/2),int((x1-E0)/2)+1) if 0<=i<hi2.shape[1] and 0<=j<hi2.shape[0] and p.contains(Point(E0+i*2+1,N1-j*2-1))]
    guess=r.get('height') or (r.get('num_floors') or 0)*3.0 or min(14,4.5+p.area**.5*.25)
    if len(hs)>=3 and np.percentile(hs,85)>2.4: top,mid,low=np.percentile(hs,90),np.percentile(hs,50),np.percentile(hs,20)
    else: top,mid,low=guess,guess*.85,guess*.7
    cl=r.get('class') or ''; flat=(top-low)<max(1.3,b*.10) or b>17
    kind=2 if flat and top>13 else 1 if flat else 3 if cl=='hotel' or a*b>350 else 0
    fill=p.area/(a*b); BL.append((m[0]-O[0],-(m[1]-O[1]),a*math.sqrt(fill),b*math.sqrt(fill),math.atan2(u[1],u[0]),min(38,max(2.6,top)),kind))
print('buildings',len(BL),'by kind',np.bincount([int(q[6]) for q in BL]))
# ---------------------------------------------------------------- the snow surface: groomed runs are smoother than the summer ground, new runs are graded
yy,xx=np.mgrid[0:gh,0:gw]; CE=E0+(xx+.5)*GS; CN=N1-(yy+.5)*GS
smooth=gaussian_filter(ground,6/GS); snow=gaussian_filter(ground,2.2/GS); groom=np.zeros_like(ground); near=np.full(ground.shape,1e9)
from scipy.spatial import cKDTree
SA=np.zeros_like(ground); SW=np.zeros_like(ground); SM=np.zeros_like(ground)
LATE=('15','1','A'); late=False
for r in sorted(RR,key=lambda r:0 if r['no']=='19' else 2 if r['no'] in LATE else 1): # the road first, so the runs it crosses keep their own slope
    if r['no'] in LATE and not late: # where runs share snow their profiles are averaged by nearness
        late=True; snow=snow*(1-SM)+(smooth+SA/np.maximum(SW,1e-6))*SM
    c=r['c']; f,L=resample(c,2.0); BR={'15':(-508.0,-77.9),'A':(-508.0,-77.9),'1':(-455.7,62.2)}.get(r['no'])
    if BR: # the run narrows to 9 m each side on its bridge (our width)
        cs_=np.r_[0,np.cumsum(np.hypot(*np.diff(c,axis=0).T))]; q=LineString(c).project(Point(O[0]+BR[0],O[1]-BR[1])); r['hw']=np.minimum(r['hw'],9+np.maximum(0,np.abs(cs_-q)-20)*.55)
    u=np.linspace(0,1,len(f)); u0=np.linspace(0,1,len(c)); hw=np.interp(u,u0,r['hw']); z=gaussian_filter1d(np.interp(u,u0,r['z']),4,mode='nearest'); tr_=np.gradient(f,axis=0); tr_/=np.linalg.norm(tr_,axis=1)[:,None]
    for _ in range(400): # soften the lips of roads the run crosses: no tighter than about 45 m radius
        kk=np.zeros(len(z)); kk[1:-1]=(z[:-2]-2*z[1:-1]+z[2:])/4; m_=gaussian_filter1d((np.abs(kk)>.020).astype(float),1.5); z[1:-1]+=np.minimum(1,m_[1:-1]*2)*.24*kk[1:-1]*4
    x0,x1,y0,y1=f[:,0].min()-460,f[:,0].max()+460,f[:,1].min()-460,f[:,1].max()+460; sl=np.s_[max(0,int((N1-y1)/GS)):min(gh,int((N1-y0)/GS)),max(0,int((x0-E0)/GS)):min(gw,int((x1-E0)/GS))]
    d,k=cKDTree(f).query(np.c_[CE[sl].ravel(),CN[sl].ravel()],workers=-1); d=d.reshape(CE[sl].shape); k=k.reshape(d.shape); near[sl]=np.minimum(near[sl],d)
    w=np.clip((hw[k]+5-d)/8,0,1); w=w*w*(3-2*w); ti=np.arange(len(f)); al=(CE[sl]-f[k][...,0])*tr_[k][...,0]+(CN[sl]-f[k][...,1])*tr_[k][...,1]; kf=k+np.clip(al/(L/(len(f)-1)),-1,1); Z=lambda q:np.interp(kf,ti,q)

    if r['no'] in('15','1','A','19'):   # built or widened after the survey flight: grade across the run
        p=CE[sl]-f[k][...,0],CN[sl]-f[k][...,1]; lat=p[0]*tr_[k][...,1]-p[1]*tr_[k][...,0]; g0=hgt(f[:,0]+tr_[:,1]*8,f[:,1]-tr_[:,0]*8,smooth)-hgt(f[:,0]-tr_[:,1]*8,f[:,1]+tr_[:,0]*8,smooth); cs=gaussian_filter1d(np.clip(g0/16,-.10,.10)*(.5 if r['no']=='19' else .8),8)
        graded=Z(z)+Z(cs)*lat; new=np.arange(len(f))*2.0
        ed=np.full(len(f),9.0)
        if BR:
            ed=9-6*np.clip(1-(np.abs(np.arange(len(f))*2.0-q)-18)/14,0,1)
            bz=np.clip(1-(np.abs(np.arange(len(f))*2.0-q)-18)/14,0,1); graded=Z(z)+Z(cs*(1-bz))*lat; hw=hw+3*bz
        w2=np.clip((hw[k]+ed[k]-d)/ed[k],0,1); w2=w2*w2*(3-2*w2)
        if r['no'] in('15','A','1'): # only below the part that was already a run at survey time, the rest stays as measured
            st={'15':0,'A':None,'1':0}[r['no']]
            if st is None: st=float(LineString(f).project(Point(LL(15.59699,50.73592))))
            w2=w2*np.clip((new[k]-st)/60,0,1)
        snow[sl]=snow[sl]*(1-w2)+graded*w2
    else:
        dz=z-hgt(f[:,0],f[:,1],smooth); q_w=np.clip((hw[k]+5-d)/(hw[k]+5),0,1)**2; SA[sl]+=q_w*Z(dz); SW[sl]+=q_w; SM[sl]=np.maximum(SM[sl],w)
    if r['no']!='19': groom[sl]=np.maximum(groom[sl],w)
    else: g19=(sl,w)
groom[g19[0]]=np.maximum(groom[g19[0]],g19[1])
for it in range(10): # last pass: roll out any step a skier would hit on a centre line
    mk=np.zeros_like(ground); bad=0
    for r in RR:
        f,L=resample(r['c'],2.0); h=hgt(f[:,0],f[:,1],snow); h=gaussian_filter1d(h,1); kk=np.abs(h[:-4]-2*h[2:-2]+h[4:])/16; lim=.030 if r['no']=='19' else .024
        for q in np.nonzero(kk>lim)[0]+2: mk[int(np.clip((N1-f[q,1])/GS,0,gh-1)),int(np.clip((f[q,0]-E0)/GS,0,gw-1))]=1; bad+=1
    print('steps left',bad)
    if not bad: break
    mk=np.clip(gaussian_filter(mk,3.2)*2*math.pi*3.2**2*.6,0,1); snow=snow*(1-mk)+gaussian_filter(snow,2.6)*mk
print('changed by grading, metres:',np.percentile((snow-ground)[groom>.9],[1,50,99]).round(1))
canopy=np.where(groom>.35,0,canopy)
fa=np.clip((near-300)/120,0,1); ground=snow*(1-fa)+np.where(near>420,gaussian_filter(ground,12/GS),gaussian_filter(ground,6/GS))*fa; q_=np.where(near>420,.5,.05); ground=np.round(ground/q_)*q_
canopy=np.where(near>420,np.round(gaussian_filter(canopy,8/GS)/3)*3,np.round(canopy)); forest=canopy/32
# ---------------------------------------------------------------- write
def S(s): b=s.encode(); return struct.pack('<H',len(b))+b
with open(HERE+'/assets/spindl.bin','wb') as f:
    f.write(struct.pack('<4sffff',b'SPM2',E0-O[0],-(N1-O[1]),GS,MS)); f.write(struct.pack('<IIII',gw,gh,mw,mh))
    q=np.round(ground*20).astype(np.int32); d=q.copy(); d[:,1:]-=q[:,:-1]; d[1:,0]-=q[:-1,0]; d=d.astype('<i2'); f.write((d.view('u1')[:,0::2]).tobytes()); f.write((d.view('u1')[:,1::2]).tobytes())
    f.write((forest*255).astype(np.uint8).tobytes()); f.write(((np.round(water*15).astype(int)<<4)|np.round(road*15).astype(int)).astype(np.uint8).tobytes())
    f.write(struct.pack('<fffII',WE-O[0],-(WN-O[1]),WS,ww,wh)); q=np.round(wide*5).astype(np.int32); d=q.copy(); d[:,1:]-=q[:,:-1]; d[1:,0]-=q[:-1,0]; d=d.astype('<i2'); f.write(d.view('u1')[:,0::2].tobytes()); f.write(d.view('u1')[:,1::2].tobytes())
    f.write(struct.pack('<I',len(RR)))
    for r in RR:
        f.write(S(r['no'])+S(r['nm'])+struct.pack('<BBBfffI',r['col'],r['grp'],r['rd'],r['pl'],r['pd'],r['L3'],len(r['c'])))
        for k in(r['c'][:,0]-O[0],-(r['c'][:,1]-O[1]),r['z'],r['hw']): f.write(np.asarray(k,'<f4').tobytes())
    f.write(struct.pack('<I',len(LF)))
    for k,n,o,a,b in LF: f.write(S(n)+struct.pack('<BBffff',k,o,a[0]-O[0],-(a[1]-O[1]),b[0]-O[0],-(b[1]-O[1])))
    f.write(struct.pack('<I',len(BL))); f.write(np.array(BL,'<f4').tobytes())
import zlib; b=open(HERE+'/assets/spindl.bin','rb').read(); print('bin',len(b),'packed',len(zlib.compress(b,9)))
np.savez(GEO+'dbg.npz',ground=ground,canopy=canopy,groom=groom,**{'r'+r['no']:np.c_[r['c'],r['hw'],r['z']] for r in RR})
