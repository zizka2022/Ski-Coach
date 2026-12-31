package ski;
import java.util.*;
/** Where the runs part: finds every place on a run where another piste leaves it, so that signs can stand there and the skier can be told in time. */
final class Ways {
  /** another piste leaves this run. at: metres down this run where the two edges part, side: -1 it leaves to the left, 1 to the right */
  static final class Fork { float at; int side; World.Run to; /** place on the other run */ float toAt; }
  /** one or more pistes leave at the same place. x, z, dir: where the board stands, in the snow between the two ways, and the way down there */
  static final class Split { float at,x,z,dir; /** small boards that tell of it in time: metres down the run, side, x, z, way down */ final ArrayList<float[]> small=new ArrayList<float[]>(); int side; final ArrayList<Fork> out=new ArrayList<Fork>(); /** the piste this run goes on along */ World.Run on; }
  final World w; final ArrayList<Fork> forks=new ArrayList<Fork>(); final ArrayList<Split> splits=new ArrayList<Split>();
  /** round signs on poles along the edges: x, z, way down, number of the run in the list */ final ArrayList<float[]> poles=new ArrayList<float[]>(); /** thin poles between them: x, z, way down, number of the run */ final ArrayList<float[]> sticks=new ArrayList<float[]>();
  static final float ST=4, WIDE=10.5f;
  Ways(World w){ this.w=w; if(w.bed!=null) return; for(World.Run q:World.data().runs) if(q!=w.run&&q.grp!=3) find(q); Collections.sort(forks,new Comparator<Fork>(){ public int compare(Fork a,Fork b){ return Float.compare(a.at,b.at); } });
    for(Fork f:forks){ Split p=splits.size()==0?null:splits.get(splits.size()-1); if(p==null||f.at-p.at>30||p.side!=f.side){ p=new Split(); p.at=f.at; p.side=f.side; place(p,f); p.on=own(f.at+20); splits.add(p); } p.out.add(f); }
    for(Split p:splits){ warn(p,new float[]{75,85,65,55,45,35}); if(clear(p.at,p.x,p.z,1.12f+rise(p.at,p.x,p.z,1.1f,1.5f))<70) warn(p,new float[]{32,38,26}); }
    int me=index(w.run); World.Run[] R=World.data().runs; for(float s=30;s<w.len;s+=48){ World.Run o=own(s); int k=o==null?me:index(o); for(int e=-1;e<=1;e+=2) pole(w.cx(s),w.cz(s),w.dir(s),e*(w.hw(s)+.6f),k); }
    for(float s=14;s<w.len;s+=16){ World.Run o=own(s); int k=o==null?me:index(o); for(int e=-1;e<=1;e+=2) stick(w.cx(s),w.cz(s),w.dir(s),e*(w.hw(s)+.6f),k); }
    for(Fork f:forks){ float[] l=lengths(f.to); for(float s=f.toAt+8;s<Math.min(f.toAt+230,l[l.length-1]-10);s+=16){ boolean disc=(int)((s-f.toAt-8)/16)%3==1; int i=0; while(i<l.length-2&&l[i+1]<s) i++; float t=(s-l[i])/(l[i+1]-l[i]),x=U.mix(f.to.x[i],f.to.x[i+1],t),z=U.mix(f.to.z[i],f.to.z[i+1],t),h=(float)Math.atan2(f.to.x[i+1]-f.to.x[i],-(f.to.z[i+1]-f.to.z[i])); for(int e=-1;e<=1;e+=2){ float q=e*(U.mix(f.to.w[i],f.to.w[i+1],t)+.6f); if(disc) pole(x,z,h,q,index(f.to)); else stick(x,z,h,q,index(f.to)); } } } }
  /** a small board at the first of these distances before the split where it has room and shows from far enough up the run. Where the hill rolls over right before the split, a second one stands on top of the roll */
  void warn(Split p,float[] before){ float[] best=null; float b=20; for(int pass=0;pass<2&&best==null;pass++) for(float d:before) for(int k=0;k<2;k++){ float s=p.at-d; if(s<12) continue; int e=k==0?-p.side:p.side; if(p.small.size()>0) e=-e; float h=w.dir(s),o=e*(w.hw(s)+1.6f),x=w.cx(s)+o*U.cos(h),z=w.cz(s)+o*U.sin(h); if(pass==0&&w.off(x,z)<.6f) continue; boolean room=true; for(Split q:splits){ if(Math.hypot(q.x-x,q.z-z)<14) room=false; if(q!=p&&q.at>s&&q.at<p.at-4&&q.side==p.side) room=false; for(float[] m:q.small) if(Math.hypot(m[2]-x,m[3]-z)<20) room=false; } if(!room) continue; float far=clear(s,x,z,1.35f)-Math.abs(d-before[0])*.2f-k*4; if(far>b){ b=far; best=new float[]{s,e,x,z,h}; } } if(best!=null) p.small.add(best); }
  /** where the snow in front rolls over, a board stands higher so that its lower edge shows from 30 to 70 m up the run */
  float rise(float at,float X,float Z,float low,float most){ float need=0,ty=w.y(X,Z)+low; for(int e=30;e<=70;e+=20){ float s=Math.max(2,at-e),x=w.cx(s),z=w.cz(s),y=w.y(x,z)+3f,m=0; for(int i=1;i<24;i++){ float t=i/24f,over=w.y(U.mix(x,X,t),U.mix(z,Z,t))+.15f-U.mix(y,ty,t); if(over>0) m=Math.max(m,over/t); } need=Math.max(need,m); } return Math.min(need,most); }
  /** from how far up the run a board at x,z shows without a break, its lower edge low metres over the snow; 100 at most */
  float clear(float at,float x,float z,float low){ float y=w.y(x,z)+low,far=0; for(int e=20;e<=100;e+=10){ float s=at-e; if(s<2) return far>0?100:0; float X=w.cx(s),Z=w.cz(s),Y=w.y(X,Z)+2.5f; for(int i=1;i<30;i++){ float t=i/30f; if(w.y(U.mix(X,x,t),U.mix(Z,z,t))+.05f>U.mix(Y,y,t)) return far; } far=e; } return far; }
  /** would a pole here stand in front of a board? */
  boolean covers(float x,float z){ for(Split p:splits){ float dx=x-p.x,dz=z-p.z,a=dx*U.sin(p.dir)-dz*U.cos(p.dir),b=Math.abs(dx*U.cos(p.dir)+dz*U.sin(p.dir)); if(a>-24&&a<2&&b<6.5f) return true; } return false; }
  void stick(float x,float z,float h,float o,int k){ x+=o*U.cos(h); z+=o*U.sin(h); if(w.tileOf(x,z)<0||w.off(x,z)<.2f||covers(x,z)) return; for(float[] q:poles) if(Math.hypot(q[0]-x,q[1]-z)<6) return; for(float[] q:sticks) if(Math.hypot(q[0]-x,q[1]-z)<9) return; sticks.add(new float[]{x,z,h,k}); }
  void pole(float x,float z,float h,float o,int k){ x+=o*U.cos(h); z+=o*U.sin(h); if(w.tileOf(x,z)<0||w.off(x,z)<.2f||covers(x,z)) return; for(float[] q:poles) if(Math.hypot(q[0]-x,q[1]-z)<14) return; poles.add(new float[]{x,z,h,k}); }
  /** does a skier here run into a board or a banner? */
  boolean hit(float x,float z,float r){ for(Split p:splits){ if(across(x-p.x,z-p.z,p.dir,5.4f,r)) return true; for(float[] m:p.small) if(across(x-m[2],z-m[3],m[4],1,r)) return true; } return false; }
  static boolean across(float dx,float dz,float h,float half,float r){ if(dx*dx+dz*dz>(half+1)*(half+1)) return false; float a=dx*U.cos(h)+dz*U.sin(h),b=dx*U.sin(h)-dz*U.cos(h); return Math.abs(a)<half+r&&b>-.35f-r&&b<.35f+r; }
  static int index(World.Run q){ World.Run[] r=World.data().runs; for(int i=0;i<r.length;i++) if(r[i]==q) return i; return 0; }
  /** the piste under this run at a place: the run itself, or for the parts of the trip the piste it follows (null where it has a way of its own) */
  World.Run own(float s){ if(w.run.grp!=3) return w.run; World.Run best=null; float b=9; for(World.Run q:World.data().runs){ if(q.grp==3) continue; float m=0; int n=0; for(float d=0;d<=80&&s+d<w.len;d+=10,n++) m+=dist(q,w.cx(s+d),w.cz(s+d)); if(n>0&&m/n<b){ b=m/n; best=q; } } return best; }
  /** the real run whose snow is under this place, other than the one being skied, or null */
  World.Run under(float x,float z){ World.Run best=null; float b=-1; for(World.Run q:World.data().runs){ if(q==w.run||q.grp==3) continue; float d=edge(q,x,z); if(d<b){ b=d; best=q; } } return best; }
  static float dist(World.Run q,float x,float z){ near(q,x,z,N3.get()); return N3.get()[0]; }
  static float edge(World.Run q,float x,float z){ float[] o=N3.get(); near(q,x,z,o); int i=(int)o[1]; return o[0]-U.mix(q.w[i],q.w[i+1],o[2]); }
  static final ThreadLocal<float[]> N3=new ThreadLocal<float[]>(){ protected float[] initialValue(){ return new float[3]; } };
  /** nearest place on a run: distance, piece, share of the piece */
  static void near(World.Run q,float x,float z,float[] o){ float b=1e18f; for(int k=0;k<q.x.length-1;k++){ float ex=q.x[k+1]-q.x[k],ez=q.z[k+1]-q.z[k],t=U.c01(((x-q.x[k])*ex+(z-q.z[k])*ez)/(ex*ex+ez*ez)),dx=x-q.x[k]-ex*t,dz=z-q.z[k]-ez*t,d=dx*dx+dz*dz; if(d<b){ b=d; o[1]=k; o[2]=t; } } o[0]=(float)Math.sqrt(b); }
  void find(World.Run q){ int n=(int)(w.len/ST)+1; float[] gap=new float[n],lat=new float[n],sp=new float[n],L=lengths(q),o=new float[3]; for(int i=0;i<n;i++){ float s=i*ST; near(q,w.cx(s),w.cz(s),o); int k=(int)o[1]; gap[i]=o[0]-w.hw(s)-U.mix(q.w[k],q.w[k+1],o[2]); lat[i]=w.lat(U.mix(q.x[k],q.x[k+1],o[2]),U.mix(q.z[k],q.z[k+1],o[2]),s); sp[i]=U.mix(L[k],L[k+1],o[2]); }
    float all=L[L.length-1]; int in=0; for(int i=0;i<n-3;i++){ if(gap[i]<2){ in++; continue; } if(in<3){ in=0; continue; } in=0; // the edges have just parted: is it for good, and does the other one go on downhill?
      int j=Math.min(n-1,i+15); boolean apart=true; for(int k=i;k<=j;k++) if(gap[k]<1) apart=false; if(!apart||gap[j]<9||all-sp[i]<90||sp[j]<sp[i]) continue; Fork f=new Fork(); f.at=i*ST; f.side=lat[Math.min(n-1,i+2)]<0?-1:1; f.to=q; f.toAt=sp[i]; forks.add(f); } }
  /** the board stands where the two ways are far enough apart for it and the banners beside it */
  void place(Split p,Fork f){ float[] o=new float[3]; for(float s=f.at;s<f.at+90&&s<w.len;s+=2){ near(f.to,w.cx(s),w.cz(s),o); int k=(int)o[1]; float g=o[0]-w.hw(s)-U.mix(f.to.w[k],f.to.w[k+1],o[2]); if(g<WIDE&&s<f.at+88) continue; float h=w.dir(s),q=f.side*(w.hw(s)+g*.5f); p.x=w.cx(s)+q*U.cos(h); p.z=w.cz(s)+q*U.sin(h); float h2=(float)Math.atan2(f.to.x[k+1]-f.to.x[k],-(f.to.z[k+1]-f.to.z[k])); p.dir=h+U.wrap(h2-h)*.5f; return; } p.x=w.cx(f.at)+f.side*(w.hw(f.at)+2)*U.cos(w.dir(f.at)); p.z=w.cz(f.at)+f.side*(w.hw(f.at)+2)*U.sin(w.dir(f.at)); p.dir=w.dir(f.at); }
  /** no trees where the boards stand, nor in the way of the view to them */
  /** is a board or a small board closer than this? */
  boolean beside(float x,float z,float r){ for(Split p:splits){ if(Math.hypot(x-p.x,z-p.z)<r) return true; for(float[] m:p.small) if(Math.hypot(x-m[2],z-m[3])<r*.7f) return true; } return false; }
  boolean open(float x,float z){ for(Split p:splits){ float dx=x-p.x,dz=z-p.z,a=dx*U.sin(p.dir)-dz*U.cos(p.dir),b=Math.abs(dx*U.cos(p.dir)+dz*U.sin(p.dir)); if(a>-45&&a<3.5f&&b<7.5f) return true; for(float[] m:p.small){ dx=x-m[2]; dz=z-m[3]; if(dx*dx+dz*dz<16) return true; } } return false; }
  static float[] lengths(World.Run q){ float[] l=new float[q.x.length]; for(int i=1;i<l.length;i++) l[i]=l[i-1]+(float)Math.hypot(q.x[i]-q.x[i-1],q.z[i]-q.z[i-1]); return l; }
}
