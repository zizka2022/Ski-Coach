package ski;
/** Small vector. V.t(...) hands out short-lived temporaries from a ring, so frames make no garbage. */
public final class V {
  public float x,y,z;
  public V(){} public V(float x,float y,float z){this.x=x;this.y=y;this.z=z;}
  static final class Ring { final V[] R=new V[8192]; int i; Ring(){ for(int k=0;k<R.length;k++) R[k]=new V(); } }
  // every thread has a ring of its own, so a run shaped in the background can't disturb the picture
  static final ThreadLocal<Ring> RINGS=new ThreadLocal<Ring>(){ protected Ring initialValue(){ return new Ring(); } }; static Ring one; static Thread owner;
  /** the drawing thread calls this once and gets the quick way */ public static void own(){ owner=Thread.currentThread(); one=RINGS.get(); }
  public static V t(float x,float y,float z){ Ring q=Thread.currentThread()==owner?one:RINGS.get(); V v=q.R[q.i=(q.i+1)&8191]; v.x=x;v.y=y;v.z=z; return v; }
  public V set(V o){x=o.x;y=o.y;z=o.z;return this;} public V set(float a,float b,float c){x=a;y=b;z=c;return this;}
  public V add(V o){return t(x+o.x,y+o.y,z+o.z);} public V sub(V o){return t(x-o.x,y-o.y,z-o.z);}
  public V mul(float s){return t(x*s,y*s,z*s);} public V mad(V o,float s){return t(x+o.x*s,y+o.y*s,z+o.z*s);}
  public float dot(V o){return x*o.x+y*o.y+z*o.z;} public V cross(V o){return t(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x);}
  public float len(){return (float)Math.sqrt(x*x+y*y+z*z);} public V nrm(){float l=len(); return l<1e-9f?t(0,1,0):mul(1/l);}
  public V lerp(V o,float k){return t(x+(o.x-x)*k,y+(o.y-y)*k,z+(o.z-z)*k);}
  public V rot(V ax,float a){ float c=(float)Math.cos(a),s=(float)Math.sin(a),d=dot(ax)*(1-c); V k=ax.cross(this); return t(x*c+k.x*s+ax.x*d,y*c+k.y*s+ax.y*d,z*c+k.z*s+ax.z*d); }
  public V perp(V n){ return mad(n,-dot(n)); }
  public V keep(){return new V(x,y,z);}
}
