package ski;
import java.nio.*; import java.util.Random;
/** Snow spray, powder clouds and falling flakes. */
public final class Puffs {
  static final int N=3400, REST=700; final float[] x=new float[N],y=new float[N],z=new float[N],vx=new float[N],vy=new float[N],vz=new float[N],life=new float[N],max=new float[N],sz=new float[N],al=new float[N],rot=new float[N],gr=new float[N]; final byte[] kind=new byte[N]; int head; int ib; final ByteBuffer b=U.buf((2*N+REST+5200)*32); final Random r=new Random(3); final float[] fl=new float[3600*3]; { for(int i=0;i<fl.length;i++)fl[i]=r.nextFloat(); }
  static final byte GRAIN=0,POWDER=1,LUMP=2,SHEET=3; // a sheet is a handful of grains drawn as one
  /** lumps that have come to rest beside the track: x,y,z,size,turn */ final float[] rest=new float[REST*5]; int restN; public Hill H; public float share=1;
  void init(){ ib=Gx.genBuffer(); } public void clear(){ java.util.Arrays.fill(life,0); restN=0; }
  float g(){return r.nextFloat()*2-1;}
  void add(byte k,float X,float Y,float Z,float VX,float VY,float VZ,float size,float grow,float lf,float a){ int i=head;head=(head+1)%N; kind[i]=k; x[i]=X;y[i]=Y;z[i]=Z;vx[i]=VX;vy[i]=VY;vz[i]=VZ;sz[i]=size;gr[i]=grow;life[i]=max[i]=lf;al[i]=a;rot[i]=r.nextFloat()*6.28f; }
  /** grains and lumps fall like stones, only the fine powder floats */
  public void step(float dt){ float kg=(float)Math.exp(-dt*.55f),kp=(float)Math.exp(-dt*3.4f); for(int i=0;i<N;i++) if(life[i]>0){ life[i]-=dt; boolean p=kind[i]==POWDER; float k=p?kp:kg; vx[i]*=k;vz[i]*=k; vy[i]=vy[i]*k-dt*(p?1.5f:9.81f); x[i]+=vx[i]*dt;y[i]+=vy[i]*dt;z[i]+=vz[i]*dt;sz[i]+=gr[i]*dt; if(p||vy[i]>0||H==null) continue;
      float gy=H.y(x[i],z[i]); if(y[i]>gy) continue; life[i]=0; if(kind[i]==LUMP) lay(x[i],gy,z[i],sz[i]); } }
  void lay(float X,float Y,float Z,float s){ int o=(restN++%REST)*5; rest[o]=X;rest[o+1]=Y+s*.35f;rest[o+2]=Z;rest[o+3]=s;rest[o+4]=r.nextFloat()*6.28f; }
  /** snow thrown out by the skis: a low fan of grains and lumps to the outside, and a little powder that hangs behind */
  public void spray(Skier s,float dt,float speed){ Ride q=s.r; if(!q.onSnow||q.air>.5f) return; V t=V.t(U.sin(q.travel),0,-U.cos(q.travel)).keep(), ac=V.t(-t.z,0,t.x).keep();
    for(int k=0;k<2;k++){ float edge=k==0?q.edgeL:q.edgeR, sl=U.wrap(q.yaw-(k==0?-1:1)*q.wedge-q.travel), side=Math.abs(U.sin(sl)), push=U.cl((k==0?1-q.wR:q.wR)*2*q.load,0,2.4f); float skid=U.ss(.07f,.30f,side);
      float e=(side*speed*.80f+Math.abs(edge)*speed*.10f*U.ss(.2f,.8f,Math.abs(edge)))*(.35f+.65f*push); if(e<.25f) continue; float way=skid>.4f||Math.abs(edge)<.04f?-Math.signum(sl):-Math.signum(edge);
      float out=U.cl(e*.42f,.25f,4.6f), up=U.cl(e*.26f,.2f,2.7f), L=U.mix(.35f,.80f,skid); V f=s.b.skiF[k],c=s.b.sole[k]; 
      for(int n=num(U.cl(e*190,0,1300)*dt*share);n>0;n--){ float h=r.nextFloat(), j=.35f+.9f*h, v=speed*(.35f+.35f*r.nextFloat())*U.mix(.75f,1,skid); V p=c.mad(f,g()*L-(1-skid)*.35f); add(GRAIN,p.x+ac.x*way*.05f,p.y+.015f,p.z+ac.z*way*.05f,t.x*v+ac.x*way*out*j+g()*.35f,up*(float)Math.pow(r.nextFloat(),1.5)*(.5f+h)+.15f,t.z*v+ac.z*way*out*j+g()*.35f,.0045f+.0095f*r.nextFloat()*r.nextFloat(),0,1.3f,.95f); }
      for(int n=num(U.cl(e*13-2,0,90)*dt*share);n>0;n--){ float v=speed*(.12f+.40f*r.nextFloat()), j=.2f+.8f*r.nextFloat(); V p=c.mad(f,g()*L-(1-skid)*.35f); add(LUMP,p.x+ac.x*way*.06f,p.y+.02f,p.z+ac.z*way*.06f,t.x*v+ac.x*way*out*j+g()*.25f,up*.75f*r.nextFloat()+.1f,t.z*v+ac.z*way*out*j+g()*.25f,.007f+.018f*r.nextFloat()*r.nextFloat(),0,1.6f,1); }
      for(int n=num(U.cl(e*70,0,420)*dt*share);n>0;n--){ float h=r.nextFloat(), j=.30f+.8f*h, v=speed*(.35f+.35f*r.nextFloat())*U.mix(.75f,1,skid); V p=c.mad(f,g()*L-(1-skid)*.35f); add(SHEET,p.x+ac.x*way*.05f,p.y+.03f,p.z+ac.z*way*.05f,t.x*v+ac.x*way*out*j+g()*.25f,up*(float)Math.pow(r.nextFloat(),1.3)*(.5f+.8f*h)+.12f,t.z*v+ac.z*way*out*j+g()*.25f,.030f+.045f*r.nextFloat(),U.cl(e*.10f,.10f,.38f)*(.5f+r.nextFloat()),.9f,U.cl(.30f+e*.07f,.30f,.65f)); }
      for(int n=num(U.cl((e-.9f)*17,0,70)*dt*share);n>0;n--){ float v=speed*(.30f+.25f*r.nextFloat()), j=.3f+.7f*r.nextFloat(); V p=c.mad(f,g()*L-.2f); add(POWDER,p.x,p.y+.04f,p.z,t.x*v+ac.x*way*out*j+g()*.3f,up*.6f*r.nextFloat()+.2f,t.z*v+ac.z*way*out*j+g()*.3f,.05f+.07f*r.nextFloat(),.35f+.55f*r.nextFloat(),.30f+.45f*r.nextFloat(),.15f+.16f*r.nextFloat()); } } }
  int num(float c){ int n=(int)c; return n+(r.nextFloat()<c-n?1:0); }
  /** a fall or a landing throws snow all round */
  public void burst(V p,V vel,int n,float pow){ for(int i=0;i<n;i++){ byte k=i%3==0?POWDER:i%3==1?GRAIN:LUMP; boolean w=k==POWDER; add(k,p.x+g()*.5f,p.y+.08f+r.nextFloat()*.25f,p.z+g()*.5f,vel.x*.45f+g()*pow,.4f+r.nextFloat()*pow*.9f,vel.z*.45f+g()*pow,w?.08f+.14f*r.nextFloat():k==GRAIN?.004f+.008f*r.nextFloat():.010f+.022f*r.nextFloat(),w?.6f+1.0f*r.nextFloat():0,w?.5f+.7f*r.nextFloat():1.6f,w?.38f:1); } }
  void put(float X,float Y,float Z,float s,float a,float soft,float ro){ b.putFloat(X).putFloat(Y).putFloat(Z).putFloat(s).putFloat(a).putFloat(soft).putFloat(0).putFloat(ro); }
  void draw(R R_,int quad){ b.clear(); int n=0; V e=R_.eye; float T=R_.time,dt=T-lt; int m=Math.min(restN,REST); for(int i=0;i<m;i++){ int o=i*5; float dx=rest[o]-e.x,dz=rest[o+2]-e.z,d2=dx*dx+dz*dz; if(d2>1600||dx*R_.cf.x+dz*R_.cf.z<0) continue; put(rest[o],rest[o+1],rest[o+2],rest[o+3],1-U.ss(500,1600,d2),2,rest[o+4]); n++; }
    // how the viewer moves: small things that fly past are drawn as short streaks
    if(dt>0){ if(dt<.2f){ float k=1-(float)Math.exp(-dt*9); cx+=((e.x-lx)/dt-cx)*k;cy+=((e.y-ly)/dt-cy)*k;cz+=((e.z-lz)/dt-cz)*k; if(cx*cx+cy*cy+cz*cz>1600) cx=cy=cz=0; } lx=e.x;ly=e.y;lz=e.z;lt=T; }
    // the shadow that the spray throws on the snow
    V sun=R_.L.sun; if(H!=null&&sun.y>.05f) for(int i=0;i<N;i++) if(life[i]>0&&kind[i]==SHEET){ float up=y[i]-H.y(x[i],z[i]), k=Math.min(up/sun.y,6), X=x[i]-sun.x*k,Z=z[i]-sun.z*k, w=sz[i]*1.1f; put(X,H.y(X,Z)+.015f+w*.25f,Z,w,al[i]*.10f*U.ss(.0f,.10f,up)*(1-U.ss(.35f,1.1f,up))*Math.min(1,life[i]/max[i]*2.2f),4,rot[i]); n++; }
    for(int i=0;i<N;i++) if(life[i]>0){ float k=life[i]/max[i]; if(kind[i]==POWDER) put(x[i],y[i],z[i],sz[i],al[i]*k*U.ss(1,.85f,k),1,rot[i]); else if(kind[i]==LUMP) put(x[i],y[i],z[i],sz[i],1,2,rot[i]); else if(kind[i]==SHEET) put(x[i],y[i]+sz[i]*.3f,z[i],sz[i],al[i]*Math.min(1,k*1.5f)*(1+1.3f*U.ss(.70f,1,k)),3,rot[i]); else streak(R_,x[i]-e.x,y[i]-e.y,z[i]-e.z,vx[i],vy[i],vz[i],sz[i],al[i],.009f,7,.10f); n++; }
    // falling snow and rain: a box of flakes that travels with the camera
    if(R_.L.rain>.02f) n+=fall(R_,(int)(500+1500*R_.L.rain),true); if(R_.L.snow>.02f) n+=fall(R_,(int)(F*Math.min(1,.18f+R_.L.snow*.85f)),false);
    if(n==0)return; b.flip(); Gx.bindVertexArray(quad); Gx.bindBuffer(G.ARRAY_BUFFER,ib);Gx.bufferData(G.ARRAY_BUFFER,b,G.STREAM_DRAW); for(int i=1;i<3;i++){Gx.enableVertexAttribArray(i);Gx.vertexAttribPointer(i,4,G.FLOAT,false,32,(i-1)*16);Gx.vertexAttribDivisor(i,1);} Gx.drawArraysInstanced(G.TRIANGLE_STRIP,0,4,n); }
  float lx,ly,lz,lt,cx,cy,cz; static final int F=3600;
  int fall(R R_,int m,boolean rain){ V e=R_.eye; float T=R_.time,wx=R_.L.wx*.75f,wz=R_.L.wz*.75f; if(R_.detail<1) m/=rain?3:2; int n=0; for(int i=0;i<m;i++){ float a=fl[i*3],c=fl[i*3+1],d=fl[i*3+2],S=rain?((i&3)==0?9:(i&3)==3?30:18):(i&3)==0?6:(i&3)==3?24:13; float vy=rain?-8-2*a:-1.1f-.6f*a, ux=wx+(rain?0:.6f*c); float px=wr(a*S+T*ux-e.x,S),py=wr(c*S+T*vy-e.y,S),pz=wr(d*S+T*wz+(rain?0:.6f*U.sin(T*.5f+i))-e.z,S); if(px*px+py*py+pz*pz<(rain?5f:.36f)||px*R_.cf.x+py*R_.cf.y+pz*R_.cf.z<.2f) continue;
      float size=rain?.0032f+.00042f*S:(.0042f+.00135f*S)*(.7f+.7f*d); streak(R_,px,py,pz,ux,vy,wz,size,rain?.30f:.95f,rain?.014f:.011f,rain?34:9,rain?0:.16f); n++; } return n; }
  /** one small thing at px,py,pz from the eye, drawn out along the way it moves across the picture */
  void streak(R R_,float px,float py,float pz,float ux,float uy,float uz,float size,float a,float open,float most,float thin){ float rx=ux-cx,ry=uy-cy,rz=uz-cz, zz=Math.max(.6f,px*R_.cf.x+py*R_.cf.y+pz*R_.cf.z), rf=(rx*R_.cf.x+ry*R_.cf.y+rz*R_.cf.z)/zz, sx=rx*R_.cr.x+ry*R_.cr.y+rz*R_.cr.z-(px*R_.cr.x+py*R_.cr.y+pz*R_.cr.z)*rf, sy=rx*R_.cu.x+ry*R_.cu.y+rz*R_.cu.z-(px*R_.cu.x+py*R_.cu.y+pz*R_.cu.z)*rf, len=Math.min((float)Math.sqrt(sx*sx+sy*sy)*open/size,most);
    V e=R_.eye; put(e.x+px,e.y+py,e.z+pz,size,a/(1+len*thin),0,(float)Math.atan2(-sx,sy)); b.putFloat(b.position()-8,len); }
  static float wr(float v,float S){ v=v%S; if(v<0)v+=S; return v-S/2; }
}
