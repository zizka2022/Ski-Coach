"""For modelling a building by hand: its real outline (OpenStreetMap) in the building's own frame, and roof heights over the ground every 2 m from the surface model.
python3 tools/footprints.py x z degrees reach   (game metres; +z of the frame is the front, +x is to the right seen from the front)"""
import sys,math,numpy as np,pyarrow.parquet as pq,shapely,shapely.wkb
from pyproj import Transformer
from scipy.ndimage import map_coordinates
T=Transformer.from_crs(4326,32633,always_xy=True); E0,N1=539500,5624300; H=np.load('geodata/heights.npz'); G=H['dmr5g']; S=H['dmp']
def at(A,x,z): e,n=542300.0+x,5619200.0-z; return map_coordinates(A,[(N1-n)/2-.5,(e-E0)/2-.5],order=1,mode='nearest')
x0,z0,deg,R=[float(v) for v in sys.argv[1:5]]; a=math.radians(deg); c,s=math.cos(a),math.sin(a)
W=lambda u,v:(x0+c*u+s*v,z0-s*u+c*v)
for r in pq.read_table('geodata/building.parquet').to_pylist():
    g=shapely.transform(shapely.wkb.loads(r['geometry']),lambda q:np.c_[T.transform(q[:,0],q[:,1])]); x,z=g.centroid.x-542300,5619200-g.centroid.y
    if g.geom_type=='Polygon' and math.hypot(x-x0,z-z0)<R and g.area>25:
        q=np.array(g.exterior.coords); X,Z=q[:,0]-542300-x0,5619200-q[:,1]-z0; print((r.get('names') or {}).get('primary'),round(g.area),' '.join(f'({u:.1f},{v:.1f})' for u,v in zip(c*X-s*Z,s*X+c*Z)))
u=np.arange(-R,R+.1,2.5); base=float(at(G,np.array([x0]),np.array([z0]))[0]); print('ground here',round(base,1)); print('roof over the ground at the middle; rows front (+z) to back, columns x '+' '.join(f'{k:.0f}' for k in u))
for v in np.arange(R*.8,-R*.8-.1,-2.5):
    X,Z=W(u,np.full_like(u,v)); h=at(S,X,Z)-base; gg=at(G,X,Z)-base; print(f'{v:6.1f} '+' '.join(f'{k:4.0f}{"*" if k-l>2.2 else " "}' for k,l in zip(h,gg)))
