package ski;
/** Scalars, matrices (column-major), noise. */
public final class U {
  public static final float PI=(float)Math.PI, DEG=PI/180;
  public static float cl(float v,float a,float b){return v<a?a:v>b?b:v;} public static float c01(float v){return v<0?0:v>1?1:v;}
  public static float mix(float a,float b,float k){return a+(b-a)*k;}
  public static float ss(float a,float b,float x){float t=c01((x-a)/(b-a));return t*t*(3-2*t);}
  public static float damp(float cur,float tgt,float rate,float dt){return tgt+(cur-tgt)*(float)Math.exp(-rate*dt);}
  public static float sin(float a){return (float)Math.sin(a);} public static float cos(float a){return (float)Math.cos(a);}
  public static float wrap(float a){while(a>PI)a-=2*PI;while(a<-PI)a+=2*PI;return a;}
  public static float step(float cur,float tgt,float d){return cur<tgt?Math.min(tgt,cur+d):Math.max(tgt,cur-d);}
  static float h(int x,int y){int n=x*374761393+y*668265263;n=(n^(n>>>13))*1274126177;n^=n>>>16;return (n&0xffffff)/16777215f;}
  public static float vn(float x,float y){int i=(int)Math.floor(x),j=(int)Math.floor(y);float u=x-i,v=y-j;u=u*u*u*(u*(u*6-15)+10);v=v*v*v*(v*(v*6-15)+10);
    return mix(mix(h(i,j),h(i+1,j),u),mix(h(i,j+1),h(i+1,j+1),u),v)*2-1;}
  public static float fbm(float x,float y,int o){float s=0,a=.5f;for(int i=0;i<o;i++){s+=a*vn(x,y);float t=x*1.6f+y*1.2f;y=-x*1.2f+y*1.6f+7.3f;x=t;a*=.5f;}return s;}
  public static float ridge(float x,float y,int o){float s=0,a=.5f,w=1;for(int i=0;i<o;i++){float n=1-Math.abs(vn(x,y));n*=n*w;w=c01(n*1.8f);s+=a*n;float t=x*1.6f+y*1.2f;y=-x*1.2f+y*1.6f+3.1f;x=t;a*=.5f;}return s;}
  public static void ident(float[] m){java.util.Arrays.fill(m,0);m[0]=m[5]=m[10]=m[15]=1;}
  public static void mul(float[] r,float[] a,float[] b){ for(int c=0;c<4;c++)for(int i=0;i<4;i++){float s=0;for(int k=0;k<4;k++)s+=a[k*4+i]*b[c*4+k];r[c*4+i]=s;} }
  public static void persp(float[] m,float fovy,float asp,float n,float f){float t=1/(float)Math.tan(fovy/2);java.util.Arrays.fill(m,0);m[0]=t/asp;m[5]=t;m[10]=(f+n)/(n-f);m[11]=-1;m[14]=2*f*n/(n-f);}
  public static void ortho(float[] m,float w,float h,float n,float f){java.util.Arrays.fill(m,0);m[0]=1/w;m[5]=1/h;m[10]=-2/(f-n);m[14]=-(f+n)/(f-n);m[15]=1;}
  public static void look(float[] m,V e,V at,V up){V f=at.sub(e).nrm(),s=f.cross(up).nrm(),u=s.cross(f);
    m[0]=s.x;m[4]=s.y;m[8]=s.z;m[1]=u.x;m[5]=u.y;m[9]=u.z;m[2]=-f.x;m[6]=-f.y;m[10]=-f.z;m[3]=m[7]=m[11]=0;m[12]=-s.dot(e);m[13]=-u.dot(e);m[14]=f.dot(e);m[15]=1;}
  /** affine from axes and origin */
  public static void frame(float[] m,V x,V y,V z,V o){m[0]=x.x;m[1]=x.y;m[2]=x.z;m[3]=0;m[4]=y.x;m[5]=y.y;m[6]=y.z;m[7]=0;m[8]=z.x;m[9]=z.y;m[10]=z.z;m[11]=0;m[12]=o.x;m[13]=o.y;m[14]=o.z;m[15]=1;}
  public static V pt(float[] m,float x,float y,float z){return V.t(m[0]*x+m[4]*y+m[8]*z+m[12],m[1]*x+m[5]*y+m[9]*z+m[13],m[2]*x+m[6]*y+m[10]*z+m[14]);}
  public static java.nio.ByteBuffer buf(int n){return java.nio.ByteBuffer.allocateDirect(n).order(java.nio.ByteOrder.nativeOrder());}
}
