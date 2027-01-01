package ski;
import java.nio.ByteBuffer; import java.util.*;
/** Somebody to chase in a race: your own best run, a skier at your usual pace, or before your first race one who makes the gold time. Drawn as a light figure that you can ski through. */
final class Pace {
  static final float STEP=.25f; final App a; final Skier sk; Puppet pup; Hill H; float[] x,z,pen,s; int n; float time,rate=1; String who; boolean on; int split; final ArrayList<float[]> rec=new ArrayList<float[]>();
  Pace(App a,Skier sk){ this.a=a; this.sk=sk; }
  static byte[] file;
  void start(Hill h,int run){ on=false; rec.clear(); split=0; if(run>=90) return; H=h; String b=a.host.get("line"+App.key(run),""); who="your best"; rate=1; if(b.length()<30||!unpack(b)){ if(!stock(run)) return; float l=level(run); who=l>0?"your usual pace":"gold"; warp(a.par(run)*(l>0?l:.97f)); }
    x=fair(x); z=fair(z); s=new float[n]; float q=h.s0; for(int i=0;i<n;i++){ q=Math.max(q,h.s(x[i],z[i],q)); s[i]=q; } pup=new Puppet(h,sk); on=true; }
  /** the recorded line, skied in so many seconds. Faster skiers gain on the steep, not while they push off, so most of the difference goes where the line is quick */
  void warp(float want){ float[] w=new float[n],t=new float[n]; float sum=0; for(int i=0;i<n-1;i++){ float v=(float)Math.hypot(x[i+1]-x[i],z[i+1]-z[i])/STEP; w[i]=.12f+.88f*U.ss(5,12,v); sum+=w[i]; } float k=(want-time)/sum; for(int i=0;i<n-1;i++) t[i+1]=t[i]+U.cl(STEP+k*w[i],STEP*.45f,STEP*2.5f); int m=(int)Math.ceil(t[n-1]/STEP)+1; float[] X=new float[m],Z=new float[m]; for(int j=0,i=0;j<m;j++){ float q=Math.min(j*STEP,t[n-1]); while(i<n-2&&t[i+1]<q) i++; float u=i+(q-t[i])/(t[i+1]-t[i]); X[j]=curve(x,u,0); Z[j]=curve(z,u,0); } x=Lead.smooth(X,1.6f); z=Lead.smooth(Z,1.6f); pen=new float[m]; n=m; time=t[w.length-1]; }
  /** how fast you usually race, as a part of the par time, from your best times on the other runs; 0 before the first race */
  float level(int run){ float t=0; int c=0; for(int k=0;k<App.RB+App.RP.length;k++) if(k!=run){ float b=0; try{ b=Float.parseFloat(a.host.get("best"+App.key(k),"0")); }catch(Throwable e){} if(b>0){ t+=b/a.par(k); c++; } } return c==0?0:U.cl(t/c,.75f,1.8f); }
  /** the test skier's line down a run, recorded on a PC by T38 */
  boolean stock(int run){ try{ if(file==null){ ByteBuffer b=Res.buf("pace.bin"); file=new byte[b.remaining()]; b.get(file); } ByteBuffer b=ByteBuffer.wrap(file); int c=b.getInt(); for(int i=0;i<c;i++){ int k=b.getInt(),m=b.getInt(); float t=b.getFloat(); if(k!=run){ b.position(b.position()+m*4); continue; } n=m; time=t; x=new float[n];z=new float[n];pen=new float[n]; V o=H.at(H.s0,0,new V()); for(int j=0;j<n;j++){ x[j]=o.x+b.getShort()*.1f; z[j]=o.z+b.getShort()*.1f; } return true; } }catch(Throwable e){} return false; }
  // three letters hold 18 bits: enough for a tenth of a metre over 26 km
  static final String ABC="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
  static void put(StringBuilder b,int v){ v+=131072; b.append(ABC.charAt(v>>12&63)).append(ABC.charAt(v>>6&63)).append(ABC.charAt(v&63)); }
  static int get(String b,int i){ return ((ABC.indexOf(b.charAt(i))<<12)|(ABC.indexOf(b.charAt(i+1))<<6)|ABC.indexOf(b.charAt(i+2)))-131072; }
  /** the run just skied, for the next time. Each point: across, along, seconds of penalty so far */
  String pack(float t){ StringBuilder b=new StringBuilder(); put(b,Math.round(t*100)); V o=H.at(H.s0,0,new V()); for(float[] p:rec){ put(b,Math.round((p[0]-o.x)*10)); put(b,Math.round((p[1]-o.z)*10)); put(b,(int)p[2]); } return b.toString(); }
  boolean unpack(String b){ try{ if((b.length()-3)%9!=0) return false; time=get(b,0)/100f; n=(b.length()-3)/9; if(n<8) return false; x=new float[n];z=new float[n];pen=new float[n]; V o=H.at(H.s0,0,new V()); for(int i=0;i<n;i++){ int k=3+i*9; x[i]=o.x+get(b,k)*.1f; z[i]=o.z+get(b,k+3)*.1f; pen[i]=get(b,k+6); } return true; }catch(Throwable e){ return false; } }
  /** a curve along evenly spaced points that bends without corners (cubic B-spline): the place, or how fast it changes, or how that changes */
  static float curve(float[] q,float s,int der){ int n=q.length; s=U.cl(s,0,n-1.001f); int i=(int)s; float t=s-i,a=i>0?q[i-1]:2*q[0]-q[1],b=q[i],c=q[i+1],d=i+2<n?q[i+2]:2*q[n-1]-q[n-2],u=1-t; return der==0?(u*u*u*a+(3*t*t*t-6*t*t+4)*b+(3*u*u*u-6*u*u+4)*c+t*t*t*d)/6:der==1?(-u*u*a+(3*t*t-4*t)*b+(1+2*t-3*t*t)*c+t*t*d)/2:u*a+(3*t-2)*b+(1-3*t)*c+t*d; }
  /** takes out the rounding of a stored line: each point moves onto the cubic that fits it and four neighbours on each side */
  static final int[] FAIR={59,54,39,14,-21}; static float[] fair(float[] q){ int n=q.length; float[] o=new float[n]; for(int i=0;i<n;i++){ float v=q[i]*59; for(int k=1;k<5;k++) v+=FAIR[k]*((i-k>=0?q[i-k]:2*q[0]-q[Math.min(n-1,k-i)])+(i+k<n?q[i+k]:2*q[n-1]-q[Math.max(0,2*(n-1)-i-k)])); o[i]=v/231; } return o; }
  void step(float raceT,float dt){ if(a.race&&!a.finished&&a.run<90&&rec.size()*STEP<=raceT) rec.add(new float[]{a.sim.p.x,a.sim.p.z,a.penalty}); if(!on) return; float u=raceT*rate/STEP; if(u>n-1){ sk.visible=false; return; } float k=rate/STEP,px=curve(x,u,0),pz=curve(z,u,0); int i=(int)Math.min(u,n-1.001f); pup.go(px,pz,curve(x,u,1)*k,curve(z,u,1)*k,curve(x,u,2)*k*k,curve(z,u,2)*k*k,U.mix(s[i],s[Math.min(n-1,i+1)],u-i),0,0,dt);
    float ex=px-a.camE.x,ez=pz-a.camE.z,dx=px-a.sim.p.x,dz=pz-a.sim.p.z,far=(float)Math.sqrt(Math.min(ex*ex+ez*ez-9,(dx*dx+dz*dz)*4)); sk.ghost=.94f*U.ss(1.5f,6,far); sk.visible=sk.ghost>.02f&&raceT>.05f; }
  final V p0=new V(),p1=new V(); /** the name over the one you chase */ void tag(){ if(!on||!sk.visible||a.finished||a.count>0) return; V h=sk.b.head; p0.set(h.x,h.y+.55f,h.z); if(a.pj(p0,p1)&&p1.z>7&&p1.z<160){ String t=who.equals("gold")?"Gold":who.equals("your best")?"Your best":"Your usual pace"; Ui ui=a.ui; float z=U.cl(330/p1.z,15,22),W=ui.tw(t,z,1)+z*1.1f; ui.rect(p1.x-W/2,p1.y-z*1.5f,W,z*1.5f,z*.4f,0xcc101a2a); ui.text(t,p1.x,p1.y-z*.42f,z,1,Ui.YEL,1); } }
  /** seconds you are behind (+) or ahead (-) at this point of the run */
  float gap(){ float q=a.sim.prog; int lo=0,hi=n-1; while(hi-lo>1){ int m=(lo+hi)/2; if(s[m]<=q) lo=m; else hi=m; } float f=s[hi]-s[lo]<.01f?0:U.c01((q-s[lo])/(s[hi]-s[lo])); return a.raceT+a.penalty-((lo+f)*STEP/rate+pen[lo]); }
  /** a word at each quarter of the run */
  void tell(){ if(!on||a.finished) return; float q=(a.sim.prog-a.sim.H.s0)/(a.sim.H.len-a.sim.H.s0); if(split<3&&q>=.25f*(split+1)){ split++; float g=gap(); a.tip(String.format(Locale.US,"%.2f s %s",Math.abs(g),g<=0?"ahead":"behind"),split==2?"Halfway, against "+of():"Against "+of(),g<=0?1:2,2.4f); a.lastTip=a.time; } }
  String of(){ return who.equals("gold")?"the gold time":who; }
}
