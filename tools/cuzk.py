import urllib.request,urllib.parse,sys,numpy as np,rasterio,io,concurrent.futures as cf,os
GEO=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),'geodata','')
B='https://ags.cuzk.gov.cz/arcgis2/rest/services/'
E0,E1,N0,N1=539500,545700,5616700,5624300
def tile(s,e,n,st,k,step):
    q=dict(bbox=f'{e},{n},{e+st},{n+st}',bboxSR=32633,imageSR=32633,size=f'{k},{k}',format='tiff',pixelType='F32',interpolation='RSP_BilinearInterpolation',f='image')
    for t in range(4):
        try:
            b=urllib.request.urlopen(B+s+'/ImageServer/exportImage?'+urllib.parse.urlencode(q),timeout=90).read()
            with rasterio.open(io.BytesIO(b)) as d: return d.read(1)
        except Exception as x: err=x; print('retry',s,e,n,str(x)[:100],b[:80] if 'b' in dir() else '')
    raise err
def get(s,step=2.0,k=500):
    st=k*step; w=int((E1-E0)/step);h=int((N1-N0)/step); out=np.full((h,w),np.nan,np.float32); jobs=[]
    with cf.ThreadPoolExecutor(3) as ex:
        for n in np.arange(N0,N1,st):
            for e in np.arange(E0,E1,st): jobs.append((e,n,ex.submit(tile,s,e,n,st,k,step)))
        for e,n,j in jobs:
            a=j.result(); y=int((N1-n-st)/step); x=int((e-E0)/step); y0=max(0,-y); ww=min(k,w-x); out[y+y0:y+k,x:x+ww]=a[y0:k,:ww]
    os.makedirs(GEO,exist_ok=True); np.save(GEO+s+'.npy',out); print(s,out.shape,np.nanmin(out),np.nanmax(out),np.isnan(out).sum())
if __name__=='__main__': get(sys.argv[1])
