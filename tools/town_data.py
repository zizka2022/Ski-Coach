"""Houses of Spindleruv Mlyn: splits every OpenStreetMap outline into rectangular wings and reads each wing's roof (flat, gable, hip, which way it runs, eaves and ridge height) from the 2 m surface model.
Writes assets/town.bin. Frame as in spindl_data.py: x east, z south, metres."""
import math,struct,sys,numpy as np,pyarrow.parquet as pq,shapely,shapely.wkb
from shapely.geometry import box,Polygon,Point
from pyproj import Transformer
from scipy.ndimage import map_coordinates
T=Transformer.from_crs(4326,32633,always_xy=True); E0,N1=539500,5624300; H=np.load('geodata/heights.npz'); G=H['dmr5g'].astype(np.float32); S=H['dmp'].astype(np.float32); D=S-G
ny,nx=G.shape
def at(A,x,z): e,n=542300.0+x,5619200.0-z; return map_coordinates(A,[(N1-n)/2-.5,(e-E0)/2-.5],order=1,mode='nearest')
def cluster(v,tol):
    v=np.sort(v); out=[[v[0]]]
    for q in v[1:]:
        if q-out[-1][-1]<tol: out[-1].append(q)
        else: out.append([q])
    return np.array([np.mean(q) for q in out])
def wings(g):
    """rectangles (u0,v0,u1,v1) covering the outline in the frame of its longest walls"""
    c=np.array(g.exterior.coords); e=np.diff(c,axis=0); L=np.hypot(*e.T); A=np.arctan2(e[:,1],e[:,0]); a=.25*math.atan2((L*np.sin(4*A)).sum(),(L*np.cos(4*A)).sum()); cs,sn=math.cos(-a),math.sin(-a); o=np.array([g.centroid.x,g.centroid.y]); q=(c-o)@np.array([[cs,sn],[-sn,cs]]); P=Polygon(q).buffer(0)
    best=None
    for tol in (.7,1.3,2.2,3.5):
        us,vs=cluster(q[:,0],tol),cluster(q[:,1],tol)
        if len(us)>16 or len(vs)>16: continue
        M=np.array([[P.intersection(box(us[i],vs[j],us[i+1],vs[j+1])).area>.5*(us[i+1]-us[i])*(vs[j+1]-vs[j]) for j in range(len(vs)-1)] for i in range(len(us)-1)]) if len(us)>1 and len(vs)>1 else np.zeros((0,0),bool)
        if not M.any(): continue
        R=[]; left=M.copy()
        while left.any() and len(R)<7: # biggest rectangle that lies in the outline and covers most of what is left
            b=(0,None)
            for i0 in range(M.shape[0]):
                for i1 in range(i0,M.shape[0]):
                    ok=M[i0:i1+1].all(0); j=0
                    while j<M.shape[1]:
                        if not ok[j]: j+=1; continue
                        k=j
                        while k+1<M.shape[1] and ok[k+1]: k+=1
                        w=us[i1+1]-us[i0]; h=vs[k+1]-vs[j]; new=sum((us[i+1]-us[i])*(vs[m+1]-vs[m]) for i in range(i0,i1+1) for m in range(j,k+1) if left[i,m]); s=new-.001*w*h
                        if min(w,h)>1.6 and s>b[0]: b=(s,(i0,j,i1+1,k+1))
                        j=k+1
            if b[1] is None or b[0]<max(9,.035*P.area): break
            i0,j0,i1,j1=b[1]; R.append((us[i0],vs[j0],us[i1],vs[j1])); left[i0:i1,j0:j1]=False
        if not R: continue
        Q=shapely.unary_union([box(*r) for r in R]); iou=Q.intersection(P).area/Q.union(P).area-.012*len(R)
        if best is None or iou>best[0]: best=(iou,R)
    if best is None or best[0]<.70: r=P.bounds; best=(0,[r]) if P.area>.55*(r[2]-r[0])*(r[3]-r[1]) else (0,[tuple(np.array(P.centroid.coords[0]*2)+np.sqrt(P.area)*np.array([-.5,-.5,.5,.5]))])
    return a,o,best[1],best[0]
def roof(a,o,r,base):
    u0,v0,u1,v1=r; w,h=u1-u0,v1-v0; nu,nv=max(5,int(w)),max(5,int(h)); U=(np.arange(nu)+.5)/nu*2-1; V=(np.arange(nv)+.5)/nv*2-1; uu,vv=np.meshgrid(U,V,indexing='ij'); pu,pv=(u0+u1)/2+uu*w/2,(v0+v1)/2+vv*h/2; cs,sn=math.cos(a),math.sin(a); X=o[0]+cs*pu-sn*pv-542300; Z=5619200-(o[1]+sn*pu+cs*pv); z=at(S,X,Z)-base
    med=np.median(z); hi=np.percentile(z,88)
    def prof(t,s): # middle and edge along the axis t
        m=np.median(z[(abs(t)<.28)&(abs(s)<.7)]); e=np.median(z[(abs(t)>.62)&(abs(t)<.92)&(abs(s)<.7)]); return m,e
    mu,eu=prof(uu,vv); mv,ev=prof(vv,uu) # fall along u, fall along v
    fu,fv=mu-eu,mv-ev; t=0; ridge=0
    lim=.9 if min(w,h)<12 else 1.3
    if max(fu,fv)>lim:
        if fv>=fu*1.0+ (0 if h<=w else .5): t=1; ridge=0; mid,ed,hal=mv,ev,h/2; other=fu
        else: t=1; ridge=1; mid,ed,hal=mu,eu,w/2; other=fv
        if other>.62*(mid-ed) and other>1.0: t=2
        k=(mid-ed)/(hal*.62); k=min(k,1.25); top=np.percentile(z[(abs(vv if ridge==0 else uu)<.25)],70)+.12*k*hal; eav=top-k*hal
    else: top=hi; eav=hi
    return t,ridge,float(eav),float(top),float(np.std(z))
KIND={'garage':1,'garages':1,'shed':1,'carport':1,'industrial':2,'service':2,'retail':3,'supermarket':3,'commercial':3,'civic':4,'church':6,'chapel':6,'hotel':5,'apartments':7,'residential':0,'house':0,'roof':8,'bunker':9}
out=[]; names=[]; st=np.zeros(4,int)
for r in pq.read_table('geodata/building.parquet').to_pylist():
    g=shapely.transform(shapely.wkb.loads(r['geometry']),lambda q:np.c_[T.transform(q[:,0],q[:,1])]).buffer(0)
    for g in (g.geoms if g.geom_type=='MultiPolygon' else [g]):
        if g.area<14: continue
        x,z=g.centroid.x-542300,5619200-g.centroid.y
        if not(E0+20<g.centroid.x<E0+2*nx-20 and N1-2*ny+20<g.centroid.y<N1-20): continue
        c=np.array(g.exterior.coords); gr=at(G,c[:,0]-542300,5619200-c[:,1]); base=float(np.median(gr)); low=float(gr.min())
        a,o,R,q=wings(g); fl=r.get('num_floors') or 0; kind=KIND.get(r.get('class'),0); n=(r.get('names') or {}).get('primary') or ''
        P=[]
        for w in sorted(R,key=lambda w:-(w[2]-w[0])*(w[3]-w[1])):
            t,rd,e,top,sd=roof(a,o,w,base); u,v=(w[0]+w[2])/2,(w[1]+w[3])/2; cs,sn=math.cos(a),math.sin(a); X=o[0]+cs*u-sn*v-542300; Z=5619200-(o[1]+sn*u+cs*v); hx,hz=(w[2]-w[0])/2,(w[3]-w[1])/2; ang=a
            if rd==1: hx,hz=hz,hx; ang+=math.pi/2
            P.append([X,Z,hx,hz,ang,t,e,top])
        # a new or missing house in the surface model: take the floors or a usual height
        if P[0][7]<2.2:
            hh=max(3.0 if kind==1 else 5.5,2.9*fl+ (2.5 if kind!=1 else 0)) if fl>1 else (2.8 if kind==1 or g.area<45 else 6.0)
            for p in P: p[5]=0 if kind in(1,2) else 1; p[7]=hh; p[6]=hh-(0 if p[5]==0 else min(p[3]*.8,hh*.45))
        for p in P:
            p[7]=min(max(p[7],2.4),32); p[6]=min(max(p[6],2.1 if p[7]<5 else 2.5),p[7])
            if p[5] and p[7]-p[6]<.7: p[5]=0; p[6]=p[7]
            st[p[5]]+=1
        out.append((x,z,base-0.0,low,kind,int(fl),n,P,q,g.area))
# every tree that stands free among the houses: tops in the 2 m surface model, not on a building and not in closed wood
from scipy.ndimage import maximum_filter,uniform_filter,gaussian_filter
from rasterio.features import rasterize
from affine import Affine
polys=[shapely.transform(shapely.wkb.loads(r['geometry']),lambda q:np.c_[T.transform(q[:,0],q[:,1])]).buffer(2.2) for r in pq.read_table('geodata/building.parquet').to_pylist()]
house=rasterize([(g,1) for g in polys],out_shape=(ny,nx),transform=Affine(2,0,E0,0,-2,N1)).astype(bool); town=uniform_filter(house.astype(np.float32),75)>.004 # within about 75 m of houses
C=np.where(house,0,np.clip(D,0,40)); C=gaussian_filter(C,.45); wood=uniform_filter((C>4).astype(np.float32),13)
top=(C==maximum_filter(C,size=3))&(C>3.2)&town&(wood<.62); jj,ii=np.nonzero(top); hh=C[jj,ii]; ring4=np.mean([C[np.clip(jj+a,0,ny-1),np.clip(ii+b,0,nx-1)] for a,b in((2,0),(-2,0),(0,2),(0,-2),(1,2),(-1,-2),(2,-1),(-2,1))],0)
bare=ring4>.50*hh; TR=[(E0+2*i+1-542300.0,5619200.0-(N1-2*j-1),min(h,28),int(b)) for j,i,h,b in zip(jj,ii,hh,bare) if not(b and h<6)]
print('trees',len(TR),'broad crowns',int(bare.sum()))
print('houses',len(out),'wings',sum(len(o[7]) for o in out),'flat, gable, hip',st[:3],'poor outline fit',sum(o[8]<.75 for o in out))
with open('assets/town.bin','wb') as f:
    f.write(struct.pack('<i',len(out)))
    for x,z,b,lo,k,fl,n,P,q,ar in out:
        nb=n.encode(); f.write(struct.pack('<ffffbbb',x,z,b,lo,k,fl,len(P))+struct.pack('<b',len(nb[:60]))+nb[:60])
        for p in P: f.write(struct.pack('<fffffbff',*p))
    f.write(struct.pack('<i',len(TR)))
    for x,z,h,b in TR: f.write(struct.pack('<hhBB',int(round(x*5)),int(round(z*5)),int(h*9),b))
if len(sys.argv)>1:
    for o in out:
        if sys.argv[1] in o[6]: print(o[6],[round(v,1) for v in o[:4]],o[4:6],round(o[8],2),[[round(v,1) for v in p] for p in o[7]])
if len(sys.argv)==4: # town_data.py - x z: nearest houses to a point
    X,Z=float(sys.argv[2]),float(sys.argv[3])
    for o in sorted(out,key=lambda o:math.hypot(o[0]-X,o[1]-Z))[:6]: print('%.0f %.0f d%.0f'%(o[0],o[1],math.hypot(o[0]-X,o[1]-Z)),o[6],'kind',o[4],'fl',o[5],'area %.0f'%o[9],'h %.0f/%.0f t%d'%(o[7][0][6],o[7][0][7],o[7][0][5]))
