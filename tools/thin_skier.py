"""Makes skier_far.bin from skier_lo.bin: the same skier with far fewer triangles, for other skiers further away and for shadows."""
import numpy as np,struct,os
A=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),'assets/')
d=open(A+'skier_lo.bin','rb').read(); nv,ni=struct.unpack('<ii',d[:8]); V=np.frombuffer(d,np.uint8,nv*28,8).reshape(nv,28); I=np.frombuffer(d,'<u4',ni,8+nv*28).reshape(-1,3)
P=V[:,:12].copy().view('<f4').reshape(nv,3); mat=V[:,24]; n=V[:,12:15].copy().view(np.int8).astype(float)
S=np.where(np.isin(mat,(13,14,15,16)),.030,.042)   # skis and bindings are thin and keep more detail
q=np.floor(P/S[:,None]+.5).astype(int); side=(n[:,1]>0).astype(int)
key=np.c_[q,mat,V[:,16]]; u,inv=np.unique(key,axis=0,return_inverse=True); inv=inv.ravel(); m=len(u); rep=np.full(m,-1); c=np.zeros((m,3)); w=np.zeros(m); N=np.zeros((m,3)); np.add.at(c,inv,P); np.add.at(w,inv,1); np.add.at(N,inv,n); c/=w[:,None]
dist=((P-c[inv])**2).sum(1); o=np.lexsort((dist,inv)); first=np.r_[True,inv[o][1:]!=inv[o][:-1]]; rep[inv[o][first]]=o[first]
out=V[rep].copy(); out[:,:12]=c.astype('<f4').view(np.uint8).reshape(m,12); N/=np.linalg.norm(N,axis=1)[:,None]+1e-9; out[:,12:15]=np.clip(N*127,-127,127).astype(np.int8).view(np.uint8)
T=inv[I]; T=T[(T[:,0]!=T[:,1])&(T[:,1]!=T[:,2])&(T[:,0]!=T[:,2])]; T=np.unique(np.sort(T,1),axis=0,return_index=True)[1]; T=inv[I][(inv[I][:,0]!=inv[I][:,1])&(inv[I][:,1]!=inv[I][:,2])&(inv[I][:,0]!=inv[I][:,2])][T]
open(A+'skier_far.bin','wb').write(struct.pack('<ii',m,T.size)+out.tobytes()+T.astype('<u4').tobytes()); print(nv,ni//3,'->',m,len(T))
