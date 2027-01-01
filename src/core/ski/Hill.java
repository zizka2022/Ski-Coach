package ski;
import java.util.*;
/** One ski run: shape of the snow, where trees, gates and jumps are. d = metres down the hill = -z. */
public class Hill {
  public static final int TOP=70, OUT=230; static final int NX=449, MAXT=30000, OLDT=17000; public static final float X0=-224;
  public float s0=3; public String name,key,no=""; public int level, len; public int nz; public float[] h; public float[] line; public boolean real; // line: centre, half width per row
  float[] base; float[][] knots; float amp,wave,wide; int seed;
  public float[] jumps=new float[0]; public final ArrayList<float[]> gates=new ArrayList<float[]>(); // x,z,half width,dir,d,heading
  public float[] trees; public int nTrees; // x,y,z,scale,rot,tint,snow,variant
  public float liftX; public float endY; public float gateGap;
  public final HashMap<Integer,int[]> cell=new HashMap<Integer,int[]>();
  /** snow close to the run as 32 m tiles at 1 m: height and distance sideways from the nearest run, side by side in one picture */
  public float[] tex; public int texW,texH,nTile; public int[] tileA; public float[] tileO; // tileA: column,row in the picture; tileO: world x,z of its first corner
  protected Hill(){}
  // ---- position along the run. s = metres from the start, off = metres to the skier's right
  public float s(float x,float z,float hint){ return -z; }
  public V at(float s,float off,V o){ float x=cx(s)+off; return o.set(x,y(x,-s),-s); }
  public float dir(float s){ return 0; }
  public float lat(float x,float z,float s){ return x-cx(s); }
  /** metres outside the groomed snow, negative on it */
  public float off(float x,float z){ return Math.abs(x-cx(-z))-hw(-z); }
  public float farY(float x,float z){ return far(x,-z); }
  void tiles(){ int cx=(NX-1)/32,cz=(nz-1)/32+1; texW=NX;texH=nz; tex=new float[NX*nz*2]; for(int j=0;j<nz;j++) for(int i=0;i<NX;i++){ int o=(j*NX+i)*2; tex[o]=h[j*NX+i]; tex[o+1]=X0+i-line[j*4]; } nTile=cx*cz; tileA=new int[nTile*2]; tileO=new float[nTile*2]; for(int q=0;q<cz;q++) for(int p=0;p<cx;p++){ int k=(q*cx+p)*2; tileA[k]=p*32;tileA[k+1]=q*32;tileO[k]=X0+p*32;tileO[k+1]=TOP-q*32; } }
  /** how much of a picture cell is groomed, 0..1 */
  public float groomAt(int i,int j){ return maskGroom(X0+i,j); }
  /** knots: d,slope degrees pairs */
  public Hill(String name,int level,int len,float[][] knots,float amp,float wave,float wide,float[] jumps,int seed,float gateGap){
    this.name=name;this.level=level;this.len=len;this.knots=knots;this.amp=amp;this.wave=wave;this.wide=wide;this.jumps=jumps;this.seed=seed;this.gateGap=gateGap;
    nz=len+TOP+OUT+1; line=new float[nz*4]; h=new float[NX*nz];
    fall(); endY=-base[nz-1];
    for(int j=0;j<nz;j++){ float d=dOf(j); line[j*4]=cxf(d); line[j*4+1]=wf(d); }
    float maxX=0; for(int j=0;j<nz;j++) maxX=Math.max(maxX,line[j*4]+line[j*4+1]); liftX=Math.min(maxX+24,190);
    for(int j=0;j<nz;j++) for(int i=0;i<NX;i++) h[j*NX+i]=shape(X0+i,dOf(j),j);
    placeGates(); placeTrees(); tiles();
  }
  int row(float d){ return Math.round(d)+TOP; } float dOf(int j){ return j-TOP; }
  // rows run towards -z: row j has z=-(j-TOP). grid z axis = -d
  float slope(float d){ if(d>len+10) return Math.max(-3.5f,slopeK(len)*(1-U.ss(len+10,len+110,d))-3.5f*U.ss(len+80,len+200,d)); return slopeK(d); }
  float slopeK(float d){ float[] k=knots[0]; if(d<=k[0]) return k[1]; for(int i=1;i<knots.length;i++){ float[] q=knots[i]; if(d<q[0]) return U.mix(k[1],q[1],U.ss(k[0],q[0],d)); k=q; } return k[1]; }
  float cxf(float d){ float e=U.ss(20,160,d)*(1-U.ss(len-60,len+60,d)*.0f); return e*(amp*U.sin(d/wave)+amp*.45f*U.sin(d/wave*2.3f+1.3f+seed)); }
  float wf(float d){ float w=wide*(1+.22f*U.vn(d*.011f,seed*3.1f)); w=U.mix(w,wide*1.15f,1-U.ss(0,60,d)); return U.mix(w,46,U.ss(len-30,len+60,d)); }
  static float ridgeShape(float x,float d,float s){ return U.ridge(x/760f+s*1.7f,d/760f+s,5); }
  /** big mountain shape far from the run */
  public float far(float x,float d){
    int j=(int)U.cl(d+TOP,0,nz-1); float y; 
    if(d<-TOP+1){ float u=-TOP-d; y=-base[0]+430*U.ss(-300,900,u)-430*U.ss(-300,900,0)-500*U.ss(700,2600,u); }
    else if(d>len+OUT-2){ float u=d-(len+OUT); y=endY-150*U.ss(0,900,u); } else y=-base[j];
    float ax=Math.abs(x), side=U.ss(160,1100,ax); float up=U.c01(1-U.c01((d-len)/600f));
    y+=side*(ridgeShape(x,d,seed)*420+60)*(.35f+.65f*up)*(d>len?1-.75f*U.ss(len,len+900,d):1);
    y-=side*up*130*U.ss(400,1600,ax);
    float opp=U.ss(1500,4200,d-len+ax*.12f); if(opp>0){ float r=U.ridge(x/3100f+seed*.37f+5,d/3100f+2.1f,6); y+=opp*(r*r*1500+r*300-160); }
    float bk=U.ss(3000,6000,Math.max(ax,-d)); if(bk>0&&d<len+1500){ float r=U.ridge(x/3300f+9.2f,d/3300f+4.4f,6); y+=bk*(r*r*1500-200); }
    return y; }
  float rough(float x,float d){ return U.ss(-10,30,d)*(U.fbm(x*.021f+seed,d*.017f,2)*1.1f+U.vn(d*.045f,seed+4)*.55f*(level+.4f)*.6f); }
  /** only the fall of the practice slope, to be set into the real ground */
  static Hill bed(){ Hill b=new Hill(); b.len=520; b.seed=31; b.knots=PRACTICE; b.nz=b.len+TOP+OUT+1; b.fall(); return b; }
  static final float[][] PRACTICE={{0,4},{25,11},{470,11},{520,8}};
  void fall(){ base=new float[nz]; float y=0; int o=TOP; for(int i=o;i<nz;i++){ base[i]=y; y+=(float)Math.tan(slope(i-o+.5f)*U.DEG); } y=0; for(int i=o-1;i>=0;i--){ y-=(float)Math.tan((i>o-26?2.5f:24)*U.DEG); base[i]=y; } }
  float shape(float x,float d,int j){
    float cx=line[j*4],w=line[j*4+1],e=Math.abs(x-cx)-w; float y=-base[j];
    float in=1-U.ss(-4,3,e);
    y+=in*rough(x,d);
    float o=U.ss(-1,26,e); y+=o*(U.fbm(x*.03f+seed*2,d*.03f,4)*5.5f+1.2f)+U.ss(-1.5f,1.2f,e)*(1-U.ss(1.2f,7,e))*.42f;
    y+=U.ss(8,120,e)*(16+22*U.vn(x*.008f+3,d*.006f+seed));
    for(int q=0;q<jumps.length;q+=3){ float jd=jumps[q],jh=jumps[q+1],jw=jumps[q+2]; float jx=x-(cxf(jd)+w*.0f); float lat=1-U.ss(jw*.55f,jw,Math.abs(jx)); if(lat>0&&d>jd-16&&d<jd+30){ float up=U.ss(0,1,(d-(jd-14))/14f); float r=d<=jd? jh*(float)Math.pow(U.c01((d-(jd-14))/14f),1.7f) : jh*Math.max(0,1-(d-jd)/1.6f); y+=r*lat; } }
    float b=Math.max(U.ss(150,216,Math.abs(x)),Math.max(U.ss(-TOP+40,-TOP+4,d)*0+1-U.ss(-TOP,-TOP+30,d),U.ss(len+OUT-70,len+OUT-4,d))); if(b>0) y=U.mix(y,far(x,d)+o*0,b);
    return y; }
  float at(int i,int j){ i=i<0?0:i>=NX?NX-1:i; j=j<0?0:j>=nz?nz-1:j; return h[j*NX+i]; }
  /** height of the drawn surface (same triangles as the mesh) */
  public float y(float x,float z){ float gx=x-X0, gz=TOP-z; gx=U.cl(gx,0,NX-1.001f); gz=U.cl(gz,0,nz-1.001f); int i=(int)gx,j=(int)gz; float u=gx-i,v=gz-j; float a=at(i,j),b=at(i+1,j),c=at(i,j+1),e=at(i+1,j+1); return u+v<1?a+(b-a)*u+(c-a)*v:e+(c-e)*(1-u)+(b-e)*(1-v); }
  public V normal(float x,float z,V out){ float r=1.0f; float dx=y(x+r,z)-y(x-r,z), dz=y(x,z+r)-y(x,z-r); float l=(float)Math.sqrt(dx*dx+4*r*r+dz*dz); return out.set(-dx/l,2*r/l,-dz/l); }
  public float cx(float d){ return ln(d,0); } public float hw(float d){ return ln(d,1); }
  float ln(float d,int k){ float g=U.cl(d+TOP,0,nz-1.01f); int j=(int)g; return U.mix(line[j*4+k],line[j*4+4+k],g-j); }
  void placeGates(){ if(gateGap<=0) return; float d=70; int k=0; Random r=new Random(seed*77L); while(d<len-35){ int dir=(k&1)==0?1:-1; float w=hw(d); float off=Math.min(w-7,(level==0?9:level==1?8.8f:7.6f)*(.85f+.3f*r.nextFloat())); boolean nearJump=false; for(int q=0;q<jumps.length;q+=3) if(d>jumps[q]-22&&d<jumps[q]+36) nearJump=true;
      if(nearJump) off=0; gates.add(new float[]{cx(d)+dir*off,-d,level==0?5.5f:level==1?4.6f:4.2f,nearJump?0:dir,d,0}); d+=gateGap*(.92f+.2f*r.nextFloat())*(nearJump?1.35f:1); k++; } }
  public float maskGroom(float x,int j){ float e=Math.abs(x-line[j*4])-line[j*4+1]; return 1-U.ss(-1.2f,.3f,e); }
  void placeTrees(){ Random r=new Random(seed*991L+5); float[] t=new float[OLDT*8]; int n=0; float st=4.6f;
    for(float d=-TOP+6;d<len+OUT-8;d+=st) for(float gx=X0+5;gx<-X0-5;gx+=st){ if(n>=OLDT-5) break; float x=gx+(r.nextFloat()-.5f)*st*.95f, dd=d+(r.nextFloat()-.5f)*st*.95f; float e=Math.abs(x-cx(dd))-hw(dd); if(e<3.2f) continue; if(Math.abs(x-liftX)<8) continue; if(dd>len+40&&e<30&&Math.abs(x)<110) continue;
        float dens=.5f+.75f*U.fbm(x*.02f+seed,dd*.02f+9,3)+.22f*U.ss(3,18,e); if(level==2) dens-=.28f*(1-U.ss(0,len*.5f,dd)); if(dd<0) dens-=.35f; dens*=U.mix(1,.62f,U.ss(60,170,e)); if(r.nextFloat()>dens) continue;
        float z=-dd; float s=(.55f+.75f*r.nextFloat()*(.6f+.6f*dens)); if(r.nextFloat()<.12f) s*=.45f; int o=n*8; t[o]=x;t[o+1]=y(x,z)-.15f;t[o+2]=z;t[o+3]=s;t[o+4]=r.nextFloat()*6.283f;t[o+5]=r.nextFloat();t[o+6]=r.nextFloat()-.5f;t[o+7]=.88f+.3f*r.nextFloat(); n++; }
    setTrees(t,n); }
  void setTrees(float[] t,int n){ trees=Arrays.copyOf(t,n*8); nTrees=n; cell.clear();
    HashMap<Integer,ArrayList<Integer>> m=new HashMap<Integer,ArrayList<Integer>>(); for(int i=0;i<n;i++){ int k=key(trees[i*8],trees[i*8+2]); ArrayList<Integer> l=m.get(k); if(l==null){l=new ArrayList<Integer>();m.put(k,l);} l.add(i); }
    for(Map.Entry<Integer,ArrayList<Integer>> en:m.entrySet()){ int[] a=new int[en.getValue().size()]; for(int i=0;i<a.length;i++)a[i]=en.getValue().get(i).intValue(); cell.put(en.getKey(),a); } sort(); }
  static int key(float x,float z){ return (int)Math.floor(x/8)*100000+(int)Math.floor(z/8); }
  /** which drawn tree stands where, and how closely others crowd it (kept in whole numbers of the tint) */
  public byte[] kind; void sort(){ kind=new byte[nTrees]; for(int i=0;i<nTrees;i++){ int o=i*8; float x=trees[o],z=trees[o+2]; int c=0; for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){ int[] l=cell.get(key(x+a*8,z+b*8)); if(l!=null) c+=l.length; } float dn=U.c01((c-5)/20f); float q=trees[o+5]; trees[o+5]=Math.min(.98f,q)+(int)(dn*15); float v=(q*13.7f)%1f; kind[i]=(byte)(trees[o+3]<.62f&&dn<.75f?3:dn>.62f&&v<.55f?2:v<.45f?1:v<.88f?0:3); } }
  /** rolls across part of the piste: x, z, way down, half width, height, metres along, metres to the side. Icy patches: x, z, way down, half length, half width, metres along, metres to the side */
  public final ArrayList<float[]> rolls=new ArrayList<float[]>(),ice=new ArrayList<float[]>(); static final float ROLL=13;
  /** how icy the snow is here, 0..1 */
  public float icy(float x,float z,float s){ float b=0; for(float[] q:ice){ if(Math.abs(q[5]-s)>q[3]+12) continue; b=Math.max(b,1-U.ss(.72f,1.05f,round(q,x,z))); } return b; }
  /** 1 on the rim of an icy patch, 0 in its middle */
  static float round(float[] q,float x,float z){ float dx=x-q[0],dz=z-q[1],c=U.cos(q[2]),sn=U.sin(q[2]),u=(dx*sn-dz*c)/q[3],v=(dx*c+dz*sn)/q[4]; float a=(float)Math.atan2(v,u); return (float)Math.sqrt(u*u+v*v)*(1+.14f*U.sin(3*a+q[5])+.08f*U.sin(5*a+q[5]*2)); }
  /** height that a roll adds here: a smooth wave across the way down, running out to both sides */
  static float bump(float[] q,float x,float z){ float dx=x-q[0],dz=z-q[1]; if(dx*dx+dz*dz>900) return 0; float c=U.cos(q[2]),sn=U.sin(q[2]),u=dx*sn-dz*c,v=Math.abs(dx*c+dz*sn); if(Math.abs(u)>ROLL/2||v>q[3]) return 0; return q[4]*.5f*(1+U.cos(2*U.PI*u/ROLL))*(1-U.ss(q[3]-3.2f,q[3],v)); }
  /** a sign stands here */
  /** buildings, walls, cars and the like */ public Solid solid,gateSolid; boolean dressed;
  public boolean sign(float x,float z,float rad){ return false; }
  /** index of a tree touching a circle, or -1 */
  public int hit(float x,float z,float rad){ for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){ int[] c=cell.get(key(x+a*8,z+b*8)); if(c!=null) for(int i:c){ float dx=trees[i*8]-x,dz=trees[i*8+2]-z,rr=rad+.22f*trees[i*8+3]; if(dx*dx+dz*dz<rr*rr) return i; } } return -1; }
  // ---- the runs
  public static Hill make(int k){ Hill h=make0(k); h.key=""+k; return h; }
  static Hill make0(int k){
    if(k==0) return new Hill("Meadow",0,900,new float[][]{{0,5},{40,10},{250,12},{420,9},{560,14},{760,10},{900,8}},26,120,24,new float[]{},3,34);
    if(k==1) return new Hill("Forest",1,1250,new float[][]{{0,6},{40,15},{260,20},{420,14},{600,22},{800,17},{980,23},{1150,15},{1250,10}},34,105,19,new float[]{500,1.7f,6,880,2.0f,6},11,31);
    if(k==2) return new Hill("North Face",2,1400,new float[][]{{0,8},{45,24},{260,31},{430,22},{620,33},{820,24},{1000,30},{1240,20},{1400,12}},30,92,17,new float[]{430,1.9f,6,930,2.3f,6},23,33);
    return new Hill("Practice",0,520,PRACTICE,0,200,40,new float[]{},31,0);
  }
}
