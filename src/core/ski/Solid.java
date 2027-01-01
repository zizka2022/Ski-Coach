package ski;
import java.nio.ByteBuffer; import java.util.*;
/** What a skier cannot go through: a map of 25 cm squares, made from the very shapes that are drawn. A square is solid when something stands in it between knee and head. */
public final class Solid {
  static final float C=.25f,LOW=.34f,HEAD=1.75f,OVER=2.5f; /** squares in 16 m blocks */ final HashMap<Long,long[]> low=new HashMap<Long,long[]>(), /** things a camera must not look through */ tall=new HashMap<Long,long[]>();
  interface Ground{ /** height of the snow, or NaN where no skier gets to */ float at(float x,float z); }
  static long key(int i,int j){ return ((long)(i>>6)<<32)^((j>>6)&0xffffffffL); }
  static void set(HashMap<Long,long[]> m,float x,float z){ int i=(int)Math.floor(x/C),j=(int)Math.floor(z/C); long k=key(i,j); long[] b=m.get(k); if(b==null) m.put(k,b=new long[64]); b[j&63]|=1L<<(i&63); }
  static boolean get(HashMap<Long,long[]> m,float x,float z){ int i=(int)Math.floor(x/C),j=(int)Math.floor(z/C); long[] b=m.get(key(i,j)); return b!=null&&(b[j&63]>>>(i&63)&1)!=0; }
  boolean at(float x,float z){ return get(low,x,z); } boolean tall(float x,float z){ return get(tall,x,z); }
  void dot(float x,float y,float z,Ground g){ float h=g.at(x,z); if(h!=h) return; h=y-h; if(h>LOW&&h<HEAD) set(low,x,z); if(h>1.15f&&h<OVER) set(tall,x,z); }
  void line(float x0,float y0,float z0,float x1,float y1,float z1,Ground g){ float dx=x1-x0,dz=z1-z0; int n=(int)Math.ceil(Math.sqrt(dx*dx+dz*dz)/.12f); for(int i=0;i<=n;i++){ float t=n==0?.5f:i/(float)n; dot(x0+dx*t,y0+(y1-y0)*t,z0+dz*t,g); } }
  /** a triangle, cut into level lines; lying ones are filled */
  void tri(float[] a,Ground g){ float lo=Math.min(a[1],Math.min(a[4],a[7])),hi=Math.max(a[1],Math.max(a[4],a[7])),mx=(a[0]+a[3]+a[6])/3,mz=(a[2]+a[5]+a[8])/3, x0=Math.min(a[0],Math.min(a[3],a[6])),x1=Math.max(a[0],Math.max(a[3],a[6])),z0=Math.min(a[2],Math.min(a[5],a[8])),z1=Math.max(a[2],Math.max(a[5],a[8]));
    float gl=1e9f,gh=-1e9f; for(int i=0;i<=4;i++) for(int j=0;j<=4;j++){ float h=g.at(x0+(x1-x0)*i/4,z0+(z1-z0)*j/4); if(h!=h) continue; gl=Math.min(gl,h); gh=Math.max(gh,h); } if(gl>1e8f){ float h=g.at(mx,mz); if(h!=h) return; gl=gh=h; } gl-=.6f; gh+=.6f; if(hi<gl+LOW||lo>gh+OVER) return;
    float ux=a[3]-a[0],uy=a[4]-a[1],uz=a[5]-a[2],vx=a[6]-a[0],vy=a[7]-a[1],vz=a[8]-a[2], ny=uz*vx-ux*vz, nx=uy*vz-uz*vy,nz=ux*vy-uy*vx, flat=Math.abs(ny)/((float)Math.sqrt(nx*nx+ny*ny+nz*nz)+1e-9f);
    if(flat>.6f){ float L=Math.max((float)Math.sqrt(ux*ux+uz*uz),(float)Math.sqrt(vx*vx+vz*vz)); int n=(int)Math.ceil(L/.18f); for(int i=0;i<=n;i++){ float s=i/(float)Math.max(1,n),W=1-s; float px=a[0]+ux*s,py=a[1]+uy*s,pz=a[2]+uz*s; line(px,py,pz,px+vx*W,py+vy*W,pz+vz*W,g); } return; }
    float from=Math.max(lo,gl+LOW),to=Math.min(hi,gh+OVER); int n=(int)Math.ceil((to-from)/.28f); for(int i=0;i<=n;i++){ float y=n==0?(from+to)/2:from+(to-from)*(i+.02f)/(n+.04f); float[] q=new float[6]; int k=0; for(int e=0;e<3&&k<2;e++){ int A=e*3,B=(e+1)%3*3; if((a[A+1]-y)*(a[B+1]-y)>0||a[A+1]==a[B+1]) continue; float t=(y-a[A+1])/(a[B+1]-a[A+1]); q[k*3]=a[A]+(a[B]-a[A])*t; q[k*3+2]=a[A+2]+(a[B+2]-a[A+2])*t; k++; } if(k==2) line(q[0],y,q[2],q[3],y,q[5],g); } }
  /** everything in a buffer of the town, but for loose snow */
  void mesh(ByteBuffer b,int from,int to,Ground g){ float[] a=new float[9]; for(int i=from;i+2<to;i+=3){ int o=i*Town.VS; if(b.get(o+15)>120&&(b.get(o+16)&255)>235) continue; for(int k=0;k<3;k++) for(int q=0;q<3;q++) a[k*3+q]=b.getFloat(o+k*Town.VS+q*4); if(near(a,g)) tri(a,g); } }
  static boolean near(float[] a,Ground g){ for(int k=0;k<9;k+=3){ float h=g.at(a[k],a[k+2]); if(h==h) return true; } float h=g.at((a[0]+a[3]+a[6])/3,(a[2]+a[5]+a[8])/3); return h==h; }
  /** an upright block: half sizes across and along, turned */
  void box(float x,float z,float turn,float hx,float hz,boolean high){ float c=U.cos(turn),s=U.sin(turn); for(float u=-hx;u<=hx+.01f;u+=Math.min(.2f,Math.max(.01f,hx))) for(float v=-hz;v<=hz+.01f;v+=Math.min(.2f,Math.max(.01f,hz))){ float X=x+c*u+s*v,Z=z-s*u+c*v; set(low,X,Z); if(high) set(tall,X,Z); } }
  /** which way out for something round of this size, and how deep it is in; false when it touches nothing */
  boolean out(float x,float z,float r,float[] o){ int i0=(int)Math.floor((x-r)/C),i1=(int)Math.floor((x+r)/C),j0=(int)Math.floor((z-r)/C),j1=(int)Math.floor((z+r)/C); float nx=0,nz=0,deep=0; boolean hit=false; for(int j=j0;j<=j1;j++) for(int i=i0;i<=i1;i++){ long[] b=low.get(key(i,j)); if(b==null||(b[j&63]>>>(i&63)&1)==0) continue; float qx=U.cl(x,i*C,(i+1)*C),qz=U.cl(z,j*C,(j+1)*C),dx=x-qx,dz=z-qz,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>=r) continue; hit=true; if(d<1e-4f){ dx=x-(i+.5f)*C; dz=z-(j+.5f)*C; d=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; deep=r; nx+=dx/d*.3f; nz+=dz/d*.3f; continue; } float w=r-d; nx+=dx/d*w; nz+=dz/d*w; deep=Math.max(deep,w); } if(!hit) return false; float l=(float)Math.sqrt(nx*nx+nz*nz); if(l<1e-5f){ o[0]=o[1]=0; } else { o[0]=nx/l; o[1]=nz/l; } o[2]=deep; return true; }
  /** the nearest free place */
  boolean free(float x,float z,float r,float[] o){ float[] q=new float[3]; for(float d=0;d<14;d+=.25f){ int n=d==0?1:(int)(d*12)+6; for(int i=0;i<n;i++){ float a=6.2832f*i/n,X=x+d*U.sin(a),Z=z+d*U.cos(a); if(!out(X,Z,r,q)){ o[0]=X; o[1]=Z; return true; } } } return false; }
}
