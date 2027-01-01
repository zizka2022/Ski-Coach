package ski;
import java.nio.*; import java.util.*;
/** A real run of Spindleruv Mlyn on the measured terrain (assets/spindl.bin, made by tools/spindl_data.py). x east, z south, metres. */
public final class World extends Hill {
  public static final class Run { public String no,name; public int col,grp; public boolean road; public float pubLen,pubDrop,len3; public float[] x,z,y,w; public float drop(){return y[0]-y[y.length-1];} }
  public static final class Lift { public String name; public int kind,seats; public float ax,az,bx,bz; }
  /** the whole resort, loaded once */
  public static final class Data { public float x0,z0,gs,ms; public int gw,gh,mw,mh; public float[] g; public byte[] tree,misc; public float wx,wz,ws; public int ww,wh; public float[] wide; public Run[] runs; public Lift[] lifts; public float[] houses; }
  static Data D;
  static String str(ByteBuffer b){ int n=b.getShort()&0xffff; byte[] q=new byte[n]; b.get(q); try{return new String(q,"UTF-8");}catch(Exception e){return "";} }
  static float[] grid(ByteBuffer b,int w,int h,float k){ int n=w*h; byte[] lo=new byte[n],hi=new byte[n]; b.get(lo);b.get(hi); float[] o=new float[n]; int first=0; for(int j=0;j<h;j++){ int c=j*w; int v=first+(short)((lo[c]&255)|(hi[c]<<8)); first=v; o[c]=v*k; for(int i=1;i<w;i++){ v+=(short)((lo[c+i]&255)|(hi[c+i]<<8)); o[c+i]=v*k; } } return o; }
  static float[] floats(ByteBuffer b,int n){ float[] f=new float[n]; for(int i=0;i<n;i++) f[i]=b.getFloat(); return f; }
  public static synchronized Data data(){ if(D!=null) return D; Data d=new Data(); ByteBuffer b=Res.buf("spindl.bin"); b.getInt(); d.x0=b.getFloat();d.z0=b.getFloat();d.gs=b.getFloat();d.ms=b.getFloat(); d.gw=b.getInt();d.gh=b.getInt();d.mw=b.getInt();d.mh=b.getInt(); d.g=grid(b,d.gw,d.gh,.05f); d.tree=new byte[d.mw*d.mh];b.get(d.tree);d.misc=new byte[d.mw*d.mh];b.get(d.misc);
    d.wx=b.getFloat();d.wz=b.getFloat();d.ws=b.getFloat();d.ww=b.getInt();d.wh=b.getInt(); d.wide=grid(b,d.ww,d.wh,.2f); int n=b.getInt(); d.runs=new Run[n]; for(int i=0;i<n;i++){ Run r=d.runs[i]=new Run(); r.no=str(b);r.name=str(b);r.col=b.get();r.grp=b.get();r.road=b.get()!=0;r.pubLen=b.getFloat();r.pubDrop=b.getFloat();r.len3=b.getFloat();int k=b.getInt(); r.x=floats(b,k);r.z=floats(b,k);r.y=floats(b,k);r.w=floats(b,k); }
    n=b.getInt(); d.lifts=new Lift[n]; for(int i=0;i<n;i++){ Lift l=d.lifts[i]=new Lift(); l.name=str(b);l.kind=b.get();l.seats=b.get();l.ax=b.getFloat();l.az=b.getFloat();l.bx=b.getFloat();l.bz=b.getFloat(); } n=b.getInt(); d.houses=floats(b,n*7); return D=d; }
  // ---- ground
  static float cr(float a,float b,float c,float d,float t){ return b+.5f*t*(c-a+t*(2*a-5*b+4*c-d+t*(3*(b-c)+d-a))); }
  static float sample(float[] g,int w,int h,float u,float v){ u=U.cl(u,0,w-1.001f);v=U.cl(v,0,h-1.001f); int i=(int)u,j=(int)v; u-=i;v-=j; int i0=Math.max(i-1,0),i2=Math.min(i+1,w-1),i3=Math.min(i+2,w-1),j0=Math.max(j-1,0)*w,j2=Math.min(j+1,h-1)*w,j3=Math.min(j+2,h-1)*w; j*=w; return cr(cr(g[j0+i0],g[j0+i],g[j0+i2],g[j0+i3],u),cr(g[j+i0],g[j+i],g[j+i2],g[j+i3],u),cr(g[j2+i0],g[j2+i],g[j2+i2],g[j2+i3],u),cr(g[j3+i0],g[j3+i],g[j3+i2],g[j3+i3],u),v); }
  static float ground(float x,float z){ Data d=D; float u=(x-d.x0)/d.gs-.5f,v=(z-d.z0)/d.gs-.5f; float e=Math.min(Math.min(u,d.gw-1-u),Math.min(v,d.gh-1-v))*d.gs; float in=U.ss(20,320,e); float a=in>0?sample(d.g,d.gw,d.gh,u,v):0; if(in>=1) return Lots.lay(x,z,a); float b=sample(d.wide,d.ww,d.wh,(x-d.wx)/d.ws,(z-d.wz)/d.ws)+U.fbm(x*.004f,z*.004f,3)*22; return U.mix(b,a,in); }
  static float canopy(float x,float z){ Data d=D; int i=(int)Math.floor((x-d.x0)/d.ms),j=(int)Math.floor((z-d.z0)/d.ms); return i<0||j<0||i>=d.mw||j>=d.mh?0:(d.tree[j*d.mw+i]&255)/255f*32; }
  /** a river or lake at this spot */
  static boolean water(float x,float z){ Data d=D; int i=(int)Math.floor((x-d.x0)/d.ms),j=(int)Math.floor((z-d.z0)/d.ms); return i>=0&&j>=0&&i<d.mw&&j<d.mh&&((d.misc[j*d.mw+i]>>4)&15)>7; }
  /** terraces and squares that are kept clear of trees */
  static final float[][] YARD={{1238,1686,21},{1252,1680,14},{505,-1236,20},{1025,276,17},{1002,262,13},{950,262,18},{92,-150,22},{65,-122,16},{-1190,-2025,18}};
  static boolean yard(float x,float z){ for(float[] y:YARD) if((x-y[0])*(x-y[0])+(z-y[1])*(z-y[1])<y[2]*y[2]) return true; return false; }
  /** where many people stand and walk: round the lift stations, the restaurants and the way to the ski shop */
  static final float[][] WALK={{922,218,20},{975,283,22},{1060,282,14}};
  static float trod(float x,float z){ float t=0; for(float[] y:YARD) t=Math.max(t,ring(x,z,y[0],y[1],y[2])); for(float[] y:WALK) t=Math.max(t,ring(x,z,y[0],y[1],y[2])); for(Lift l:D.lifts){ t=Math.max(t,ring(x,z,l.ax,l.az,14)); t=Math.max(t,.8f*ring(x,z,l.bx,l.bz,10)); } return t; }
  static float ring(float x,float z,float X,float Z,float r){ float dx=x-X,dz=z-Z,q=dx*dx+dz*dz; return q>r*r*3.3f?0:1-U.ss(r*.7f,r*1.8f,(float)Math.sqrt(q)); }
  static int misc(float x,float z){ Data d=D; int i=(int)Math.floor((x-d.x0)/d.ms),j=(int)Math.floor((z-d.z0)/d.ms); return i<0||j<0||i>=d.mw||j>=d.mh?0:d.misc[j*d.mw+i]&255; }
  // ---- this run
  public final Run run; int np; float[] px,pz,pw,ps,pd; int first; public Lift ride; int tx0,tz0,tnx,tnz; int[] tmap; public float bx0,bx1,bz0,bz1; float[] offT;
  /** roads and car parks round the end of this run */ Lots lots; /** where other pistes leave this one, and the signs there */ Ways ways;
  static final int PRE=5,POST=22; static final int TS=35;
  public World(int k,Lift ride){ this(data().runs[k],17+k*3,ride,null); }
  // ---- the practice slope: an even 11 degrees set into the hillside of Hromovka, where runs 3 and 4 start, with Spindleruv Mlyn below. Lessons and drills happen here and the menus look at it
  public static final int PX=370,PZ=850; public static final float PH=15*U.DEG, FX=U.sin(PH),FZ=-U.cos(PH); static final float PM=967,PW=34; final Hill bed;
  public static World practice(){ data(); Run r=new Run(); r.no="P"; r.name="Practice slope"; r.grp=9; int n=105; r.x=new float[n];r.z=new float[n];r.y=new float[n];r.w=new float[n]; for(int i=0;i<n;i++){ r.x[i]=PX+FX*i*5;r.z[i]=PZ+FZ*i*5;r.y[i]=ground(r.x[i],r.z[i]);r.w[i]=PW; } World w=new World(r,31,null,Hill.bed()); w.key="3"; return w; }
  float bedY(float d){ float k=(float)Math.tan(11*U.DEG); if(d<0) return PM-d*.0437f; if(d>=480) return PM-bed.base[480+TOP]-(d-480)*k; int i=(int)d; return PM-U.mix(bed.base[i+TOP],bed.base[i+TOP+1],d-i); }
  World(Run run,int seed,Lift ride,Hill bed){ real=true; this.run=run; this.bed=bed; this.ride=ride; no=run.no; name=run.name; key="S"+run.no; level=run.col; this.seed=seed; Run r=run; int n=r.x.length; np=n+PRE+POST; px=new float[np];pz=new float[np];pw=new float[np];ps=new float[np];pd=new float[np];
    float ax=r.x[0]-r.x[3],az=r.z[0]-r.z[3],l=(float)Math.hypot(ax,az); ax/=l;az/=l; float bx=r.x[n-1]-r.x[n-4],bz=r.z[n-1]-r.z[n-4]; l=(float)Math.hypot(bx,bz); bx/=l;bz/=l;
    for(int i=0;i<np;i++){ int q=i-PRE; if(q<0){ px[i]=r.x[0]-ax*q*5; pz[i]=r.z[0]-az*q*5; pw[i]=r.w[0]; } else if(q>=n){ float e=(q-n+1)*5; px[i]=r.x[n-1]+bx*e; pz[i]=r.z[n-1]+bz*e; pw[i]=Math.min(r.w[n-1]+e*.12f,Math.max(r.w[n-1],20)); } else { px[i]=r.x[q];pz[i]=r.z[q];pw[i]=r.w[q]; } }
    first=PRE; ps[first]=0; for(int i=first+1;i<np;i++) ps[i]=ps[i-1]+(float)Math.hypot(px[i]-px[i-1],pz[i]-pz[i-1]); for(int i=first-1;i>=0;i--) ps[i]=ps[i+1]-(float)Math.hypot(px[i]-px[i+1],pz[i]-pz[i+1]); len=(int)ps[first+n-1];
    float prev=0; for(int i=0;i<np;i++){ int a=Math.max(0,i-2),b=Math.min(np-1,i+3); float h=(float)Math.atan2(px[b]-px[a],-(pz[b]-pz[a])); if(i>0) h=prev+U.wrap(h-prev); pd[i]=h; prev=h; }
    float[] q=pd.clone(); for(int i=0;i<np;i++){ float t=0,w=0; for(int e=-3;e<=3;e++){ int o=i+e; if(o<0||o>=np) continue; t+=q[o];w++; } pd[i]=t/w; }
    // start and stop in the open, not under a station roof
    int cut=0; for(;cut<64;cut+=2){ boolean ok=true; for(int e=-4;e<=24&&ok;e+=4) if(Town.solid(cx(len-cut+e),cz(len-cut+e),2.5f)) ok=false; if(ok) break; } if(cut<64) len-=cut; if(run.no.equals("4")) len-=14; /* a row of ski racks stands beside the last metres */ for(s0=3;s0<60;s0+=2){ boolean ok=true; for(int e=-7;e<=10&&ok;e+=3) if(Town.solid(cx(s0+e),cz(s0+e),e<-2?1.2f:2.6f)) ok=false; if(ok) break; } if(s0>=60) s0=3;
    if(bed==null){ gateGap=run.road?44:level==0?36:level==1?33:34; lots=new Lots(px[first+n-1],pz[first+n-1]); } build(); if(gateGap>0) gatesAlong(); 
    ways=new Ways(this); final World me=this; final Throwable[] bad=new Throwable[1]; Thread a=new Thread(new Runnable(){public void run(){ try{ woods=Forest.far(me); }catch(Throwable e){bad[0]=e;} }}), b=new Thread(new Runnable(){public void run(){ try{ town=Town.build(me); }catch(Throwable e){bad[0]=e;} }}); a.start(); b.start(); forest(); try{ a.join(); b.join(); }catch(InterruptedException e){} if(bad[0]!=null) throw new RuntimeException(bad[0]); clearGates(); }
  /** no gate so close to a building that the turn round it ends in the wall */
  void clearGates(){ float[] o=new float[3]; for(float[] g:gates){ float r=g[2]+7; for(int i=0;i<40&&solid.out(g[0],g[1],r,o);i++){ float side=o[0]*U.cos(g[5])+o[1]*U.sin(g[5])>=0?1:-1,l=lat(g[0],g[1],g[4])+side*.5f; if(Math.abs(l)>hw(g[4])-g[2]-2) break; g[0]+=side*.5f*U.cos(g[5]); g[1]+=side*.5f*U.sin(g[5]); } } }
  public Town town; public Forest.Far woods;
  int idx(float s){ int i=(int)((s-ps[0])/((ps[np-1]-ps[0])/(np-1))); i=i<0?0:i>np-2?np-2:i; while(i<np-2&&ps[i+1]<=s) i++; while(i>0&&ps[i]>s) i--; return i; }
  float lerp(float[] a,float s){ int i=idx(s); return U.mix(a[i],a[i+1],U.c01((s-ps[i])/(ps[i+1]-ps[i]))); }
  public float hw(float s){ return lerp(pw,s); } public float cx(float s){ return lerp(px,s); } public float cz(float s){ return lerp(pz,s); } public float dir(float s){ return lerp(pd,s); }
  public V at(float s,float off,V o){ float h=dir(s); float x=cx(s)+off*U.cos(h),z=cz(s)+off*U.sin(h); return o.set(x,y(x,z),z); }
  public float lat(float x,float z,float s){ float h=dir(s); return (x-cx(s))*U.cos(h)+(z-cz(s))*U.sin(h); }
  public float s(float x,float z,float hint){ int a=0,b=np-1; if(hint>-900){ int c=idx(hint); a=Math.max(0,c-9); b=Math.min(np-1,c+9); } float best=1e18f,bs=0; for(int i=a;i<b;i++){ float ex=px[i+1]-px[i],ez=pz[i+1]-pz[i]; float t=U.c01(((x-px[i])*ex+(z-pz[i])*ez)/(ex*ex+ez*ez)); float dx=x-px[i]-ex*t,dz=z-pz[i]-ez*t,d=dx*dx+dz*dz; if(d<best){best=d;bs=U.mix(ps[i],ps[i+1],t);} } return bs; }
  /** start and end of this run's bridge over the main road or the Elbe, or null */
  public float[] bridge(){ boolean road=no.equals("15")||no.equals("A"); if(!road&&!no.equals("1")) return null; float a=-1,b=-1; for(float s=len-190;s<len;s+=2){ int m=misc(cx(s),cz(s)); if(road?(m&15)>4:(m>>4)>4){ if(a<0) a=s; b=s; } } return a<0?null:new float[]{a-9,b+9}; }
  /** a car stands here: near the end of the run, and clear of the piste */ boolean parks(float x,float z){ return tileOf(x,z)>=0&&lots.edge(x,z)<=50&&off(x,z)>=7; }
  @Override public boolean sign(float x,float z,float rad){ return ways!=null&&ways.hit(x,z,rad); }
  // ---- tiles
  static final float NEAR=150;
  void build(){ bx0=bz0=1e9f;bx1=bz1=-1e9f; for(int i=0;i<np;i++){bx0=Math.min(bx0,px[i]);bx1=Math.max(bx1,px[i]);bz0=Math.min(bz0,pz[i]);bz1=Math.max(bz1,pz[i]);} if(ride!=null){ bx0=Math.min(bx0,Math.min(ride.ax,ride.bx));bx1=Math.max(bx1,Math.max(ride.ax,ride.bx));bz0=Math.min(bz0,Math.min(ride.az,ride.bz));bz1=Math.max(bz1,Math.max(ride.az,ride.bz)); }
    if(bed!=null){ bx0=Math.min(bx0,VX); }
    tx0=(int)Math.floor((bx0-NEAR)/32);tz0=(int)Math.floor((bz0-NEAR)/32); tnx=(int)Math.floor((bx1+NEAR)/32)-tx0+1; tnz=(int)Math.floor((bz1+NEAR)/32)-tz0+1; tmap=new int[tnx*tnz]; Arrays.fill(tmap,-1); int n=0;
    for(int j=0;j<tnz;j++) for(int i=0;i<tnx;i++){ float d=pathD((tx0+i)*32+16,(tz0+j)*32+16); if(d<NEAR+4||lots!=null&&d<NEAR+90&&lots.in((tx0+i)*32,(tz0+j)*32)) tmap[j*tnx+i]=n++; }
    nTile=n; int per=1995/TS; texW=per*TS; texH=((n+per-1)/per)*TS; tex=new float[texW*texH*2]; offT=new float[texW*texH]; tileA=new int[n*2]; tileO=new float[n*2]; final int[] who=new int[n]; for(int k=0;k<tmap.length;k++) if(tmap[k]>=0) who[tmap[k]]=k; for(int t=0;t<n;t++){ tileA[t*2]=(t%per)*TS+1; tileA[t*2+1]=(t/per)*TS+1; int k=who[t]; tileO[t*2]=(tx0+k%tnx)*32; tileO[t*2+1]=(tz0+k/tnx)*32+32; }
    level(); features(); final int T=4; Thread[] th=new Thread[T]; final int nn=n; final Throwable[] bad=new Throwable[1]; for(int q=0;q<T;q++){ final int w=q; th[q]=new Thread(new Runnable(){public void run(){ try{ for(int t=w;t<nn;t+=T) tile(t); }catch(Throwable e){bad[0]=e;} }}); th[q].start(); } for(Thread t:th) try{t.join();}catch(InterruptedException e){} if(bad[0]!=null) throw new RuntimeException(bad[0]); }
  /** distance to this run, or to the lift that is ridden here */
  float pathD(float x,float z){ float b=1e18f; for(int i=0;i<np-1;i++){ float ex=px[i+1]-px[i],ez=pz[i+1]-pz[i],t=U.c01(((x-px[i])*ex+(z-pz[i])*ez)/(ex*ex+ez*ez)),dx=x-px[i]-ex*t,dz=z-pz[i]-ez*t; b=Math.min(b,dx*dx+dz*dz); } float d=(float)Math.sqrt(b); if(ride!=null) d=Math.min(d,liftD(ride,x,z)+60); if(bed!=null) d=Math.min(d,(float)Math.hypot(x-VX,z-VZ)+30); return d; }
  /** middle of the snow in front of the viewer on the start screen; fine ground is laid here as well */ static final float VX=180,VZ=600;
  static float liftD(Lift l,float x,float z){ float ex=l.bx-l.ax,ez=l.bz-l.az,t=U.c01(((x-l.ax)*ex+(z-l.az)*ez)/(ex*ex+ez*ez)); return (float)Math.hypot(x-l.ax-ex*t,z-l.az-ez*t); }
  /** how much of the hill's slope across the run is dug away, at every point of its line: groomers keep a piste nearly level from side to side */
  float[] tilt; static final float LEVEL=.17f;
  void level(){ float[] c=new float[np]; tilt=new float[np]; if(bed!=null) return; for(int i=0;i<np;i++){ int a=Math.max(0,i-1),b=Math.min(np-1,i+1); float ex=px[b]-px[a],ez=pz[b]-pz[a],l=(float)Math.hypot(ex,ez)+1e-6f,rx=-ez/l,rz=ex/l,w=Math.min(pw[i]*.85f,14); c[i]=(ground(px[i]+rx*w,pz[i]+rz*w)-ground(px[i]-rx*w,pz[i]-rz*w))/(2*w); }
    for(int i=0;i<np;i++){ float n=0,v=0,d=0; for(int e=-1;e<=1;e+=2){ d=0; for(int k=i;k>=0&&k<np&&d<26;k+=e){ float g=1-d/26; v+=c[k]*g; n+=g; int m=k+e; if(m>=0&&m<np) d+=(float)Math.hypot(px[m]-px[k],pz[m]-pz[k]); } } v/=n; tilt[i]=v-U.cl(v,-LEVEL,LEVEL); } }
  /** lays rolls where the piste is even and wide, and icy patches where it is steep. Real pistes have both, but not always in these places. There is always a way round */
  void features(){ if(bed!=null||run.road) return; Random r=new Random(seed*131L+9); float d=110+40*r.nextFloat(),next=170; int side=r.nextBoolean()?1:-1; while(d<len-95){ float w=hw(d),g=(high(d-12)-high(d+30))/42,turn=Math.abs(U.wrap(dir(d+32)-dir(d-14))); boolean free=true; for(float e=-14;e<=40&&free;e+=9) free=alone(d+e);
      if(free&&w>=8.5f&&g>.10f&&g<.38f&&turn<.34f&&d>next-60){ int n=w>11&&r.nextFloat()<.45f?2+r.nextInt(2):1; float hwR=Math.min(w*.62f,9.5f),off=side*Math.min((w-hwR)*.8f,6.5f),h=U.mix(.62f,.48f,U.ss(.16f,.34f,g))*(n>1?.86f:1); for(int i=0;i<n;i++) add(rolls,d+i*(ROLL+2.5f),off,hwR,h*(1-.06f*i)); d+=n*(ROLL+2.5f)+95+85*r.nextFloat(); side=-side; }
      else d+=12; }
    for(d=120;d<len-80;){ float w=hw(d),g=(high(d-10)-high(d+14))/24; boolean free=w>=7.5f&&g>(level==0?.29f:.215f); for(float[] q:rolls) if(Math.abs(q[5]-d)<26) free=false; for(float e=-14;e<=14&&free;e+=14) free=alone(d+e); if(!free){ d+=9; continue; } float L=6.5f+6*r.nextFloat(),W=Math.min(w*.42f,3.4f+2.8f*r.nextFloat()),off=(r.nextFloat()*2-1)*Math.min(w-W-1.5f,7); add(ice,d,off,L,W); d+=(75+80*r.nextFloat())*(level==2?.75f:1.15f); } }
  void add(ArrayList<float[]> l,float s,float off,float a,float b){ float h=dir(s); l.add(new float[]{cx(s)+off*U.cos(h),cz(s)+off*U.sin(h),h,a,b,s,off}); }
  float high(float s){ return ground(cx(s),cz(s)); }
  /** no other piste comes near here, and no lift tower line */
  boolean alone(float s){ float x=cx(s),z=cz(s),w=hw(s); for(Run q:D.runs){ if(q==run||q.grp==3) continue; for(int i=0;i<q.x.length;i++){ float dx=q.x[i]-x,dz=q.z[i]-z,m=w+q.w[i]+5; if(dx*dx+dz*dz<m*m){ /* the same piste under another number is no crossing */ float n=1e9f; for(int k=Math.max(0,i-12);k<Math.min(q.x.length,i+13);k++) n=Math.min(n,(q.x[k]-x)*(q.x[k]-x)+(q.z[k]-z)*(q.z[k]-z)); if(n>36) return false; break; } } } return true; }
  void tile(int t){ float ox=tileO[t*2],oz=tileO[t*2+1]; float mx=ox+16,mz=oz-16; float R=24+110; float[] seg=new float[600*9]; int n=0; // x0,z0,x1,z1,w0,w1,own
    for(int r=-1;r<D.runs.length;r++){ if(r>=0&&(D.runs[r]==run||D.runs[r].grp==3)) continue; float[] X=r<0?px:D.runs[r].x,Z=r<0?pz:D.runs[r].z,W=r<0?pw:D.runs[r].w; int m=X.length; for(int i=0;i<m-1&&n<595;i++){ float dx=(X[i]+X[i+1])*.5f-mx,dz=(Z[i]+Z[i+1])*.5f-mz; float RR=r<0?24+190:R-50; if(dx*dx+dz*dz>RR*RR) continue; int o=n++*9; seg[o]=X[i];seg[o+1]=Z[i];seg[o+2]=X[i+1];seg[o+3]=Z[i+1];seg[o+4]=W[i];seg[o+5]=W[i+1];seg[o+6]=r<0?1:0; if(r<0){ seg[o+7]=tilt[i]; seg[o+8]=tilt[i+1]; } } }
    int ax=tileA[t*2],ay=tileA[t*2+1]; for(int j=-1;j<TS-1;j++) for(int i=-1;i<TS-1;i++){ float x=ox+i,z=oz-j; float bo=1e9f,lat=0,own=1e9f; float eo=1e9f,el=0,cut=0; for(int k=0;k<n;k++){ int o=k*9; float ex=seg[o+2]-seg[o],ez=seg[o+3]-seg[o+1],l2=ex*ex+ez*ez,q=((x-seg[o])*ex+(z-seg[o+1])*ez)/l2; q=q<0?0:q>1?1:q; float dx=x-seg[o]-ex*q,dz=z-seg[o+1]-ez*q; float d=(float)Math.sqrt(dx*dx+dz*dz); float e=d-(seg[o+4]+(seg[o+5]-seg[o+4])*q); float side=dz*ex-dx*ez>0?1:-1; if(seg[o+6]>0){ if(e<eo){eo=e;el=d*side;cut=seg[o+7]+(seg[o+8]-seg[o+7])*q;own=Math.min(own,d);} } else if(e<bo){bo=e;lat=d*side;} }
      if(eo<0||eo<=bo){lat=el;} float e=Math.min(eo,bo); float y=ground(x,z); if(cut!=0&&eo<14) y-=(eo<=0?el:Math.signum(el)*(Math.abs(el)-eo))*cut*(1-U.ss(0,14,eo)); float in0=0; if(bed!=null){ float X=-(x-PX)*FZ+(z-PZ)*FX,d=(x-PX)*FX+(z-PZ)*FZ,q=Math.max(Math.abs(X)-PW,Math.max(-20-d,d-480)); if(q<60) y=U.mix(y,bedY(d),1-U.ss(0,60,q)); in0=(1-U.ss(-4,3,q)); if(in0>0) y+=in0*bed.rough(X,d); } float k=1-U.ss(100,NEAR-6,own); if(ride!=null&&own>100) k*=.3f; float le=lots==null?99:lots.edge(x,z), bank=0; if(le<12){ bank=U.ss(-.2f,.9f,le)*(1-U.ss(1.1f,3.2f,le))*(.10f+.75f*U.fbm(x*.23f,z*.23f+3,2))*U.ss(1.5f,7,e); k*=U.ss(.8f,10,le); }
      
      if(k>0){ float in=1-U.ss(-4,2,e),out=U.ss(0,9,e); y+=k*(in*(1-in0)*(U.fbm(x*.021f+seed,z*.017f,2)*.26f)+out*(U.fbm(x*.045f,z*.045f+9,3)*1.3f+.35f)+U.ss(-1.2f,1.0f,e)*(1-U.ss(1.2f,6,e))*.34f); }
      if(eo<1) for(float[] b:rolls) y+=bump(b,x,z); y+=bank; int a=(ay+j)*texW+ax+i; tex[a*2]=y; tex[a*2+1]=lat; offT[a]=e; } }
  int tileOf(float x,float z){ int i=(int)Math.floor(x/32)-tx0,j=(int)Math.floor(z/32)-tz0; if(i<0||j<0||i>=tnx||j>=tnz) return -1; return tmap[j*tnx+i]; }
  public float y(float x,float z){ int t=tileOf(x,z); if(t<0) return ground(x,z)-.5f; float gx=x-tileO[t*2],gz=tileO[t*2+1]-z; int i=(int)gx,j=(int)gz; float u=gx-i,v=gz-j; int o=((tileA[t*2+1]+j)*texW+tileA[t*2]+i)*2; float a=tex[o],b=tex[o+2],c=tex[o+texW*2],e=tex[o+texW*2+2]; return u+v<1?a+(b-a)*u+(c-a)*v:e+(c-e)*(1-u)+(b-e)*(1-v); }
  public float off(float x,float z){ int t=tileOf(x,z); if(t<0) return 30; int i=(int)(x-tileO[t*2]),j=(int)(tileO[t*2+1]-z); return offT[(tileA[t*2+1]+j)*texW+tileA[t*2]+i]; }
  public float groomAt(int i,int j){ return 1-U.ss(-1.2f,.3f,offT[j*texW+i]); }
  public float farY(float x,float z){ return ground(x,z); }
  // ---- gates and trees
  void gatesAlong(){ Random r=new Random(seed*77L); float d=run.road?80:70; int k=0; V q=new V(); while(d<len-30){ int dir=(k&1)==0?1:-1; float w=hw(d); float gent=1-U.ss(.09f,.19f,(y(cx(d-22),cz(d-22))-y(cx(d+22),cz(d+22)))/44), bend=U.c01(Math.abs(U.wrap(dir(d+22)-dir(d-22)))/.7f); float gw=level==0?5.2f:level==1?4.6f:4.3f; if(w<gw+3) gw=Math.max(3.6f,w-3); float off=U.cl(Math.min(w-gw-1.5f,(level==0?8.5f:9.5f)*(.85f+.3f*r.nextFloat())*(1-.40f*gent)*(1-(w<13?.85f:.45f)*bend)),0,12); float h=dir(d); float x=cx(d)+dir*off*U.cos(h),z=cz(d)+dir*off*U.sin(h); gates.add(new float[]{x,z,gw,dir,d,h}); d+=gateGap*(.92f+.2f*r.nextFloat())*(1+.35f*gent+.12f*bend); k++; } }
  void forest(){ int cap=60000; float[] t=new float[cap*8]; int n=0; Random r=new Random(seed*991L+5); float C=16; float R=430; int gx=(int)((bx1-bx0+2*R)/C)+1,gz=(int)((bz1-bz0+2*R)/C)+1; float[] near=new float[24*24];
    float st=4.4f; int k4=4; // 16 m cells, trees on a jittered raster inside
    for(int j=0;j<gz;j++) for(int i=0;i<gx;i++){ float X=bx0-R+i*C,Z=bz0-R+j*C; float dp=pathD(X+8,Z+8); if(dp>R) continue; boolean inner=dp<NEAR-12; int m=inner?4:dp<270?3:2; float s=C/m; for(int b=0;b<m;b++) for(int a=0;a<m;a++){ float x=X+(a+.5f+(r.nextFloat()-.5f)*.9f)*s,z=Z+(b+.5f+(r.nextFloat()-.5f)*.9f)*s; float c=canopy(x,z); float rv=r.nextFloat(),rt=r.nextFloat(); if(c<2.4f||n>=cap-1||(misc(x,z)&15)>5||yard(x,z)||lots!=null&&(lots.edge(x,z)<1.6f||Lots.bank(x,z))||ways.open(x,z)||rv>.14f&&Petr.onBank(x,z)) continue; if(rv>(c>17?.70f:c>8?.92f:.75f)) continue; float e=off(x,z); if(inner&&e<2.6f) continue; boolean lift=false; for(Lift l:D.lifts) if(liftD(l,x,z)<(l.kind==0?6:4)){lift=true;break;} if(lift) continue;
        float ht=c*(.82f+.30f*rt); float sc=(U.cl(.36f+.060f*ht,.42f,1.38f)+.022f*U.cl(ht-17,0,11))*(inner?1:dp<270?1.2f:1.5f); int o=n*8; t[o]=x;t[o+1]=y(x,z)-.2f-(inner?0:.6f);t[o+2]=z;t[o+3]=sc;t[o+4]=r.nextFloat()*6.283f;t[o+5]=r.nextFloat();t[o+6]=r.nextFloat()-.5f;t[o+7]=U.cl(ht/(9*sc),.75f,1.6f); n++; } }
    setTrees(t,n); }
  /** the runs in the order of the list on screen */
  public static int find(String no){ Data d=data(); for(int i=0;i<d.runs.length;i++) if(d.runs[i].no.equals(no)) return i; return -1; }
  public static Lift lift(String part){ for(Lift l:data().lifts) if(l.name.contains(part)) return l; return null; }
}
