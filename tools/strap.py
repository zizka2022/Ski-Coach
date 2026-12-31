"""Puts a clean goggle strap on the lighter skiers (skier_lo.bin, skier_far.bin): thinning had let the strap and the helmet run into each other. Run once after skier.py and thin_skier.py."""
import numpy as np,struct,os
A=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),'assets/')
for n,K in (('skier_lo.bin',28),('skier_far.bin',12)):
    d=open(A+n,'rb').read(); nv,ni=struct.unpack('<ii',d[:8]); V=np.frombuffer(d,np.uint8,nv*28,8).reshape(nv,28); I=np.frombuffer(d,'<u4',ni,8+nv*28).reshape(-1,3); P=V[:,:12].copy().view('<f4').reshape(nv,3)
    old=(V[:,24]==10)&(P[:,2]>-.056); I=I[~old[I].any(1)]; tpl=V[np.where(old)[0][0]].copy(); a=np.linspace(-1,1,K+1)*np.radians(112); rows=[]  # 0 is the back of the head
    for y in (-.019,.019):
        for t in a:
            x,z=np.sin(t)*.1255,.004+np.cos(t)*.1515; v=tpl.copy(); v[:12]=np.array([x,1.672+z*.10+y,z],'<f4').view(np.uint8); m=np.array([x/.1255**2,.0,(z-.004)/.1515**2]); m/=np.linalg.norm(m); v[12:15]=(m*127).astype(np.int8).view(np.uint8); rows.append(v)
    T=[]
    for i in range(K):
        p,q=nv+i,nv+i+1; r,s=p+K+1,q+K+1; T+=[[p,q,r],[q,s,r]]
    V=np.vstack([V,rows]); I=np.vstack([I,np.array(T)]); open(A+n,'wb').write(struct.pack('<ii',len(V),I.size)+V.tobytes()+I.astype('<u4').tobytes()); print(n,len(V),len(I))
