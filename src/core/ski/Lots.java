package ski;
import java.nio.*; import java.util.*;
/** Roads, car parks and parked cars around the lower end of a run (assets/lots.bin, made by tools/lots.py), as a picture of 1 m a cell for the ground shader. */
final class Lots {
  // ---- the data, loaded once
  /** each road: kind (0 main road, 1 street, 2 drive, 3 lane in a car park), width, then x and z of its points */ static float[][] roads; static float[][] parks; /** x, z, way it faces */ static float[] cars;
  static synchronized void load(){ if(roads!=null) return; ByteBuffer b=Res.buf("lots.bin"); float[][] r=new float[b.getInt()][]; for(int i=0;i<r.length;i++){ int k=b.get(); float w=b.getFloat(); int n=b.getShort(); r[i]=new float[2+n*2]; r[i][0]=k; r[i][1]=w; for(int j=2;j<r[i].length;j++) r[i][j]=b.getFloat(); }
    parks=new float[b.getInt()][]; for(int i=0;i<parks.length;i++) parks[i]=World.floats(b,b.getShort()*2); cars=World.floats(b,b.getInt()*3); roads=r; }
  // ---- level ground by the ski shop in Svaty Petr, newer than the survey: the place in front of the shop, and the lower yard below its wall
  static final float[] SHOP={913.5f,190.5f, 920.5f,192.2f, 928,202, 936.5f,211.5f, 944,216, 957,219, 961,226.5f, 948,230, 926.9f,232, 922.6f,212.2f, 917.2f,201}, LOW={911.5f,213, 921.5f,212.4f, 925.8f,232, 926,243, 914,245.5f, 911.5f,228};
  static float shopY(float z){ return U.mix(750.65f,749.95f,U.ss(192,213,z)); }
  static float lay(float x,float z,float y){ if(x<880||x>985||z<178||z>262) return y; float a=side(SHOP,x,z), b=side(LOW,x,z), low=U.mix(y,747.25f,U.ss(211,225,z)), up=shopY(z);
    if(a>0&&b>0&&a<1.5f&&b<1.5f&&z>211) return U.mix(low,up,b/(a+b)); // the wall stands here
    y=U.mix(y,low,1-U.ss(0,5,b)); y=U.mix(y,up,1-U.ss(0,x>926?5.5f:b<0?.01f:3,a)); float dx=x-954.6f,dz=z-212.6f,t=dx*.5f+dz*.866f,l=Math.abs(dx*.866f-dz*.5f); return t<-1||t>7.5f||l>2.6f?y:U.mix(y,U.mix(753.8f,749.9f,U.c01(t/6.7f)),(1-U.ss(1.3f,2.6f,l))*U.ss(-1,0,t)*(1-U.ss(6.7f,7.5f,t))); }
  /** the bank between the street and this place has no spruces */
  static boolean bank(float x,float z){ return x>880&&x<985&&z>178&&z<262&&side(SHOP,x,z)<7.5f; }
  /** distance to the outline of an area, below 0 inside */
  static float side(float[] q,float x,float z){ int n=q.length/2; float best=1e18f; boolean in=false; for(int i=0,j=n-1;i<n;j=i++){ float ax=q[j*2],az=q[j*2+1],ex=q[i*2]-ax,ez=q[i*2+1]-az,t=U.c01(((x-ax)*ex+(z-az)*ez)/(ex*ex+ez*ez)),dx=x-ax-ex*t,dz=z-az-ez*t; best=Math.min(best,dx*dx+dz*dz); if((q[i*2+1]>z)!=(az>z)&&x<ex*(z-az)/ez+ax) in=!in; } float d=(float)Math.sqrt(best); return in?-d:d; }
  // ---- the picture for one run
  static final int N=512; static final float REACH=14; final float x0,z0; final float[] road=new float[N*N],park=new float[N*N]; final byte[] across=new byte[N*N],kind=new byte[N*N];
  Lots(float cx,float cz){ load(); x0=(float)Math.floor(cx)-N/2; z0=(float)Math.floor(cz)-N/2; Arrays.fill(road,99); Arrays.fill(park,99);
    for(float[] r:roads){ if(r[0]>2) continue; float hw=r[1]*.5f,R=hw+REACH; for(int i=2;i+3<r.length;i+=2){ float ax=r[i]-x0,az=r[i+1]-z0,ex=r[i+2]-r[i],ez=r[i+3]-r[i+1],l2=Math.max(.01f,ex*ex+ez*ez),l=(float)Math.sqrt(l2); int i0=Math.max(0,(int)(Math.min(ax,ax+ex)-R)),i1=Math.min(N-1,(int)(Math.max(ax,ax+ex)+R)),j0=Math.max(0,(int)(Math.min(az,az+ez)-R)),j1=Math.min(N-1,(int)(Math.max(az,az+ez)+R));
      for(int j=j0;j<=j1;j++) for(int k=i0;k<=i1;k++){ float px=k+.5f-ax,pz=j+.5f-az,t=U.c01((px*ex+pz*ez)/l2),dx=px-ex*t,dz=pz-ez*t,d=(float)Math.sqrt(dx*dx+dz*dz)-hw; int o=j*N+k; if(d<road[o]){ road[o]=d; across[o]=(byte)Math.round(U.cl((px*ez-pz*ex)/l*16,-127,127)); kind[o]=(byte)r[0]; } } } }
    for(float[] q:parks){ float a=1e9f,b=1e9f,c=-1e9f,d=-1e9f; for(int i=0;i<q.length;i+=2){ a=Math.min(a,q[i]);c=Math.max(c,q[i]);b=Math.min(b,q[i+1]);d=Math.max(d,q[i+1]); } for(int j=Math.max(0,(int)(b-z0-REACH));j<=Math.min(N-1,(int)(d-z0+REACH));j++) for(int i=Math.max(0,(int)(a-x0-REACH));i<=Math.min(N-1,(int)(c-x0+REACH));i++){ int o=j*N+i; park[o]=Math.min(park[o],side(q,x0+i+.5f,z0+j+.5f)); } } }
  /** metres to the nearest cleared ground, below 0 on it */
  float edge(float x,float z){ int i=(int)Math.floor(x-x0),j=(int)Math.floor(z-z0); if(i<0||j<0||i>=N||j>=N) return 99; return Math.min(road[j*N+i],park[j*N+i]); }
  /** is there cleared ground in this square of 32 m? */
  boolean in(float x,float z){ for(int j=0;j<=4;j++) for(int i=0;i<=4;i++) if(edge(x+i*8,z+j*8)<4) return true; return false; }
  /** the same with the soft edges round it */
  boolean near(float x,float z){ for(int j=0;j<=8;j++) for(int i=0;i<=8;i++) if(edge(x+i*4,z+j*4)<5) return true; return false; }
  /** road, car park, metres across the road, how clean the road is swept */
  ByteBuffer picture(){ ByteBuffer b=U.buf(N*N*4); for(int o=0;o<N*N;o++) b.put(R.u8(.5f-road[o]*.25f)).put(R.u8(.5f-park[o]*.25f)).put((byte)(128+across[o])).put(R.u8(kind[o]==0?1:kind[o]==1?.6f:.3f)); b.flip(); return b; }
}
