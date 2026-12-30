package ski;
import java.nio.*; import java.util.Random;
/** Snow spray, powder clouds and falling flakes. */
public final class Puffs {
  static final int N=2200; final float[] x=new float[N],y=new float[N],z=new float[N],vx=new float[N],vy=new float[N],vz=new float[N],life=new float[N],max=new float[N],sz=new float[N],al=new float[N],rot=new float[N],gr=new float[N]; int head; int ib; final ByteBuffer b=U.buf((N+5200)*32); final Random r=new Random(3); final float[] fl=new float[3600*3]; { for(int i=0;i<fl.length;i++)fl[i]=r.nextFloat(); }
  void init(){ ib=Gx.genBuffer(); } public void clear(){ java.util.Arrays.fill(life,0); }
  float g(){return r.nextFloat()*2-1;}
  public void add(float X,float Y,float Z,float VX,float VY,float VZ,float size,float grow,float lf,float a){ int i=head;head=(head+1)%N; x[i]=X;y[i]=Y;z[i]=Z;vx[i]=VX;vy[i]=VY;vz[i]=VZ;sz[i]=size;gr[i]=grow;life[i]=max[i]=lf;al[i]=a;rot[i]=r.nextFloat()*6.28f; }
  public void step(float dt){ for(int i=0;i<N;i++) if(life[i]>0){ life[i]-=dt; float k=(float)Math.exp(-dt*(1.4f+gr[i])); vx[i]*=k;vz[i]*=k; vy[i]=vy[i]*k-dt*(gr[i]>.7f?1.6f:5.5f); x[i]+=vx[i]*dt;y[i]+=vy[i]*dt;z[i]+=vz[i]*dt;sz[i]+=gr[i]*dt; } }
  /** spray thrown sideways by the working ski */
  public void spray(Skier s,float dt,float speed){ Ride q=s.r; if(!q.onSnow||q.air>.5f) return; float e=Math.abs(U.sin(q.slip))*speed*.9f+Math.max(Math.abs(q.edgeL),Math.abs(q.edgeR))*speed*.13f; if(q.wedge>.05f) e+=q.wedge*speed*.8f; float cnt=U.cl(e*22,0,240)*dt; int n=(int)cnt+(r.nextFloat()<cnt-(int)cnt?1:0); if(e<.35f) return;
    for(int i=0;i<n;i++){ int k=r.nextFloat()<q.wR?1:0; V t=V.t(U.sin(q.travel),0,-U.cos(q.travel)); float side=q.wedge>.05f?(k==0?-1:1):(Math.abs(q.edgeR)>.02f?-Math.signum(q.edgeR):-Math.signum(U.sin(q.slip))); V o=V.t(-t.z,0,t.x).mul(side); V p=s.b.sole[k].mad(s.b.skiF[k],g()*.75f-.1f); float v=speed*(.30f+.25f*r.nextFloat()); float thr=U.cl(e*.55f,.2f,5.5f)*(.5f+r.nextFloat());
      add(p.x,p.y+.03f,p.z,t.x*v+o.x*thr+g()*.3f,.35f+U.cl(e*.24f,0,2.6f)*r.nextFloat(),t.z*v+o.z*thr+g()*.3f,.035f+.05f*r.nextFloat(),.35f+.9f*r.nextFloat()*U.c01(e*.25f),.35f+.75f*r.nextFloat(),.42f+.3f*r.nextFloat());
      if(e>1) for(int j=0;j<2;j++){ float h=.7f+.8f*r.nextFloat(); add(p.x+g()*.05f,p.y+.02f,p.z+g()*.05f,t.x*v*1.15f+o.x*thr*h+g()*.5f,.6f+U.cl(e*.34f,0,3.2f)*r.nextFloat(),t.z*v*1.15f+o.z*thr*h+g()*.5f,.006f+.011f*r.nextFloat(),0,.3f+.55f*r.nextFloat(),.9f); } } }
  public void burst(V p,V vel,int n,float pow){ for(int i=0;i<n;i++) add(p.x+g()*.5f,p.y+.1f+r.nextFloat()*.3f,p.z+g()*.5f,vel.x*.45f+g()*pow,r.nextFloat()*pow*.9f,vel.z*.45f+g()*pow,.08f+.14f*r.nextFloat(),.6f+1.1f*r.nextFloat(),.6f+.9f*r.nextFloat(),.5f); }
  void put(float X,float Y,float Z,float s,float a,float soft,float ro){ b.putFloat(X).putFloat(Y).putFloat(Z).putFloat(s).putFloat(a).putFloat(soft).putFloat(0).putFloat(ro); }
  void draw(R R_,int quad){ b.clear(); int n=0; for(int i=0;i<N;i++) if(life[i]>0){ float k=life[i]/max[i]; put(x[i],y[i],z[i],sz[i],al[i]*(gr[i]==0?Math.min(1,k*3):k)*U.ss(1,.9f,k),gr[i]==0?.4f:1,rot[i]); n++; }
    // falling snow and rain: a box of flakes that travels with the camera, stretched by how fast they pass it
    V e=R_.eye; float T=R_.time,dt=T-lt; if(dt>0){ if(dt<.2f){ float k=1-(float)Math.exp(-dt*9); cx+=((e.x-lx)/dt-cx)*k;cy+=((e.y-ly)/dt-cy)*k;cz+=((e.z-lz)/dt-cz)*k; if(cx*cx+cy*cy+cz*cz>1600) cx=cy=cz=0; } lx=e.x;ly=e.y;lz=e.z;lt=T; }
    if(R_.L.rain>.02f) n+=fall(R_,(int)(1500*R_.L.rain),true); if(R_.L.snow>.02f) n+=fall(R_,(int)(F*Math.min(1,.18f+R_.L.snow*.85f)),false);
    if(n==0)return; b.flip(); Gx.bindVertexArray(quad); Gx.bindBuffer(G.ARRAY_BUFFER,ib);Gx.bufferData(G.ARRAY_BUFFER,b,G.STREAM_DRAW); for(int i=1;i<3;i++){Gx.enableVertexAttribArray(i);Gx.vertexAttribPointer(i,4,G.FLOAT,false,32,(i-1)*16);Gx.vertexAttribDivisor(i,1);} Gx.drawArraysInstanced(G.TRIANGLE_STRIP,0,4,n); }
  float lx,ly,lz,lt,cx,cy,cz; static final int F=3600;
  int fall(R R_,int m,boolean rain){ V e=R_.eye; float T=R_.time,wx=R_.L.wx*.75f,wz=R_.L.wz*.75f; if(R_.detail<1) m/=2; int n=0; for(int i=0;i<m;i++){ float a=fl[i*3],c=fl[i*3+1],d=fl[i*3+2],S=(i&3)==0?6:(i&3)==3?24:13; float vy=rain?-8-2*a:-1.1f-.6f*a, ux=wx+(rain?0:.6f*c); float px=wr(a*S+T*ux-e.x,S),py=wr(c*S+T*vy-e.y,S),pz=wr(d*S+T*wz+(rain?0:.6f*U.sin(T*.5f+i))-e.z,S); if(px*px+py*py+pz*pz<.36f||px*R_.cf.x+py*R_.cf.y+pz*R_.cf.z<.2f) continue;
      float rx=ux-cx,ry=vy-cy,rz=wz-cz, zz=Math.max(.6f,px*R_.cf.x+py*R_.cf.y+pz*R_.cf.z), rf=(rx*R_.cf.x+ry*R_.cf.y+rz*R_.cf.z)/zz, sx=rx*R_.cr.x+ry*R_.cr.y+rz*R_.cr.z-(px*R_.cr.x+py*R_.cr.y+pz*R_.cr.z)*rf, sy=rx*R_.cu.x+ry*R_.cu.y+rz*R_.cu.z-(px*R_.cu.x+py*R_.cu.y+pz*R_.cu.z)*rf, v=(float)Math.sqrt(sx*sx+sy*sy), size=rain?.0045f+.0016f*S*.3f:(.0042f+.00135f*S)*(.7f+.7f*d), len=Math.min(v*(rain?.030f:.011f)/size,rain?60:9);
      put(e.x+px,e.y+py,e.z+pz,size,(rain?.34f:.95f)/(1+len*(rain?0:.16f)),0,(float)Math.atan2(-sx,sy)); b.putFloat(b.position()-8,len); n++; } return n; }
  static float wr(float v,float S){ v=v%S; if(v<0)v+=S; return v-S/2; }
}
