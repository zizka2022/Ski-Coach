package ski;
import java.util.*;
/** Signs on the pistes, after the ones in the resort: a round sign in the run's colour with its number on every pole (CSN 01 8027), a small board before each split,
    and at the split a board with one stripe for each way between two cloth banners with chevrons. No company names. */
final class Posts extends Petr {
  static final int[] HUE={0x1f56b0,0xc01f2b,0x232528}; static final int SKY=0x3d8fd6,ORANGE=0xe2661c,PAD=0xd9481f,POST=0xa9b0b6;
  static final Locale CZ=new Locale("cs","CZ");
  /** gaps between the layers of a sign. They must be wide: seen from 150 m the depth buffer cannot tell layers closer than a few centimetres apart */
  static final float BACK=-.10f,FACE=0,MARK=.045f,INK=.065f;
  @Override void places(){ super.places(); if(W.ways==null) return; World.Run[] R=World.data().runs; for(float[] q:W.ways.poles){ World.Run r=R[(int)q[3]]; if(r.grp==3) continue; stand(q[0],q[1],q[2]); text(r.no,0,1.42f-.082f,.088f,.235f,0xffffff); }
    for(Ways.Split p:W.ways.splits){ stand(p.x,p.z,p.dir); up=rise(p.at,p.x,p.z,1.1f,1.5f); oy+=up; split(p); up=0; if(p.early>=0){ float s=p.early,h=W.dir(s),o=p.earlySide*(W.hw(s)+1.6f); stand(W.cx(s)+o*U.cos(h),W.cz(s)+o*U.sin(h),h+p.earlySide*.34f); early(p); } } }
  /** how much higher this board stands than a plain one */
  float up;
  /** where the snow in front rolls over, a board stands higher so that its lower edge shows from 30 to 70 m up the run */
  float rise(float at,float X,float Z,float low,float most){ float need=0,ty=W.y(X,Z)+low; for(int e=30;e<=70;e+=20){ float s=Math.max(2,at-e),x=W.cx(s),z=W.cz(s),y=W.y(x,z)+3f,m=0; for(int i=1;i<24;i++){ float t=i/24f,over=W.y(U.mix(x,X,t),U.mix(z,Z,t))+.15f-U.mix(y,ty,t); if(over>0) m=Math.max(m,over/t); } need=Math.max(need,m); } return Math.min(need,most); }
  /** frame of a sign that faces up the hill: +x is to the right for the skier who comes down */
  void stand(float x,float z,float dir){ at(x,W.y(x,z),z,-dir); snow=0; }
  float wide(String t,float size){ font(); float w=0; for(int i=0;i<t.length();i++) w+=gl[Ui.slot(t.charAt(i))][6]*size; return w; }
  void plate(float x0,float x1,float y0,float y1,float z,int rgb){ c(rgb); face(PLAIN,p(x0,y0,z),p(x1,y0,z),p(x1,y1,z),p(x0,y1,z)); }
  /** arrow to the left (-1), right (1) or straight on (0) */
  void arrow(float x,float y,float z,float s,int way,int rgb){ c(rgb); float[] q={-1,0, 0,.85f, 0,.34f, 1,.34f, 1,-.34f, 0,-.34f, 0,-.85f}; V[] v=new V[7]; for(int i=0;i<7;i++){ float a=q[i*2],b=q[i*2+1]; float u=way==0?b:way<0?a:-a,w=way==0?-a:b; v[i]=p(x+u*s,y+w*s,z); } int[][] t={{0,6,1},{2,5,4},{2,4,3}}; for(int[] i:t){ V A=v[i[0]],B=v[i[1]],C=v[i[2]]; V n=B.sub(A).cross(C.sub(A)); if(n.z*0+turned(n)<0) face(PLAIN,A,C,B); else face(PLAIN,A,B,C); } }
  /** above 0 when a face made in this frame looks to the front */
  float turned(V n){ return n.z; }
  /** the run's number in a white ring */
  void number(String no,float x,float y,float z,float r,int rgb){ int K=20; for(int e=0;e<2;e++){ c(e==0?0xffffff:rgb); float q=e==0?r:r*.84f; V[] v=new V[K]; for(int i=0;i<K;i++){ float a=i*6.2832f/K; v[i]=p(x+U.cos(a)*q,y+U.sin(a)*q,z+e*.035f); } face(PLAIN,v); } text(no,x,y-r*.41f,z+.065f,r*(no.length()>1?1.06f:1.2f),0xffffff); }
  /** one stripe of a board */
  void stripe(float x0,float x1,float y,float h,float z,int rgb,String no,String name,int way){ plate(x0,x1,y,y+h,z,rgb); float m=y+h*.5f,s=h*.30f,a=way>0?x1-h*.62f:x0+h*.62f,n=way>0?a-h*.95f:a+h*.95f; arrow(a,m,z+MARK,s,way,0xffffff); if(no!=null) number(no,n,m,z+MARK,h*.36f,rgb); float ts=h*.50f,room=x1-x0-h*2.3f-.06f,w=wide(name,ts); if(w>room){ ts*=room/w; w=room; } float t=way>0?n-h*.55f-w*.5f:n+h*.55f+w*.5f; text(name,t,m-ts*.35f,z+INK,ts,0xffffff); }
  static String name(World.Run r){ return r==null?"SVATÝ PETR":r.name.replace("Mísečky ","").toUpperCase(CZ); }
  static int hue(World.Run r){ return HUE[r==null?0:r.col]; }
  static String goal(World.Run r,World w){ float x=r==null?w.px[w.np-1]:r.x[r.x.length-1],z=r==null?w.pz[w.np-1]:r.z[r.z.length-1]; String[] n={"LANOVKA MEDVĚDÍN","LANOVKA HROMOVKA","LANOVKA SVATÝ PETR","PARKOVIŠTĚ BEDŘICHOV","HORNÍ MÍSEČKY"}; float[][] q={{511,-1190},{98,-130},{980,300},{-478,-15},{-1990,-1150}}; int b=0; float d=1e18f; for(int i=0;i<5;i++){ float e=(q[i][0]-x)*(q[i][0]-x)+(q[i][1]-z)*(q[i][1]-z); if(e<d){ d=e; b=i; } } return d<520*520?n[b]:null; }
  static String area(World w){ int g=w.run.grp; float x=w.run.x[0]; return g==0||w.run.no.equals("A")?"MEDVĚDÍN":g==2?"ŠPINDLERŮV MLÝN":x>900?"SVATÝ PETR":"HROMOVKA"; }
  void legs(float x,float top){ for(int s=-1;s<=1;s+=2){ c(POST); beam(p(s*x,-1.2f-up,-.17f),p(s*x,top,-.17f),.075f); c(PAD); limb(p(s*x,-.8f-up,-.17f),p(s*x,.92f,-.17f),.19f,.19f); snow=1; c(0xf3f7fb); limb(p(s*x,.90f,-.17f),p(s*x,1.0f,-.17f),.18f,.08f); snow=0; } }
  void split(Ways.Split p){ int own=-p.side; ArrayList<Object[]> row=new ArrayList<Object[]>(); row.add(new Object[]{hue(p.on),p.on==null?null:p.on.no,name(p.on),own}); for(Ways.Fork f:p.out) row.add(new Object[]{hue(f.to),f.to.no,name(f.to),p.side}); String a=goal(p.on,W),b=goal(p.out.get(0).to,W); if(a!=null) row.add(new Object[]{SKY,null,a,own}); if(b!=null&&!b.equals(a)) row.add(new Object[]{SKY,null,b,p.side});
    float hw=1.38f,h=.36f,lo=1.12f,y=lo+.20f+h*row.size(); legs(hw*.62f,y+.2f); c(0xd7dbde); box(0,(lo+y+.24f)*.5f,BACK,hw+.03f,(y+.24f-lo)*.5f+.03f,.025f,PLAIN); plate(-hw,hw,y,y+.24f,FACE,0x17324f); text(area(W),0,y+.065f,INK,.155f,0xffffff); for(int i=0;i<row.size();i++){ Object[] q=row.get(i); stripe(-hw,hw,y-h*(i+1)+.012f,h-.012f,FACE,(Integer)q[0],(String)q[1],(String)q[2],(Integer)q[3]); } plate(-hw,hw,lo,lo+.19f,FACE,ORANGE); text("HORSKÁ SLUŽBA 1210",0,lo+.052f,INK,.125f,0xffffff);
    snowCap(0,y+.27f,-.06f,hw,.09f,.10f);
    banner(p,own,p.on==null?null:p.on.no,name(p.on),p.on==null?0:p.on.col); World.Run o=p.out.get(0).to; banner(p,p.side,o.no,name(o),o.col); }
  /** cloth between two red poles, with chevrons that point the way */
  void banner(Ways.Split s0,int side,String no,String name,int col){ float x0=side*1.85f,x1=side*5.35f,z0=.1f,z1=.75f,bx=ox+cs*side*3.6f+sn*.4f,bz=oz-sn*side*3.6f+cs*.4f,lift=Math.max(Math.min(up,.6f),rise(s0.at,bx,bz,.5f,2.1f)),y0=.42f+lift,y1=1.62f+lift; int rgb=col==2?0x3b3e43:col==1?0xc4252f:0x2a78cf; push(x0,0,z0,(float)Math.atan2(-(z1-z0),(x1-x0))*1f+(side<0?U.PI:0)); float L=(float)Math.hypot(x1-x0,z1-z0),a=side>0?0:-L,b=side>0?L:0;
    float g0=W.y(ox,oz)-oy,ex=ox+cs*side*L,ez=oz-sn*side*L,g1=W.y(ex,ez)-oy,ga=side>0?g0:g1,gb=side>0?g1:g0; int K=6; for(int i=0;i<K;i++){ float t0=i/(float)K,t1=(i+1f)/K,u0=U.mix(a,b,t0),u1=U.mix(a,b,t1),d0=U.mix(ga,gb,t0)-.10f*4*t0*(1-t0),d1=U.mix(ga,gb,t1)-.10f*4*t1*(1-t1); c(rgb); face(PLAIN,p(u0,d0+y0,0),p(u1,d1+y0,0),p(u1,d1+y1,0),p(u0,d0+y1,0)); face(PLAIN,p(u1,d1+y0,-.01f),p(u0,d0+y0,-.01f),p(u0,d0+y1,-.01f),p(u1,d1+y1,-.01f)); }
    float mid=(a+b)*.5f,gm=(ga+gb)*.5f-.10f,tl=(gb-ga)/L; c(0xb3202a); for(int e=0;e<2;e++){ float x=e==0?a:b,g=e==0?ga:gb; beam(p(x,g-.5f,-.02f),p(x,g+1.95f+lift,-.02f),.045f); }
    String t=no==null?name:no+"  "+name; float ts=.40f,w=wide(t,ts); if(w>L-.4f) ts*=(L-.4f)/w; tilt=tl; text(t,mid,gm+y1-.13f-ts*.74f,.06f,ts,0xffffff); tilt=0; c(0xffffff); int n=7; float s=.17f; for(int i=0;i<n;i++){ float x=mid+(i-(n-1)*.5f)*.44f,y=gm+tl*(x-mid)+y0+.33f; for(int e=-1;e<=1;e+=2){ float X=x-side*s*.7f,Y=y+e*s*1.25f; V A=p(X,Y,.055f),B=p(X+side*.17f,Y,.055f),C=p(x+side*(s*.7f+.17f),y,.055f),D=p(x+side*s*.7f,y,.055f); if((e>0)==(side>0)) face(PLAIN,A,D,C,B); else face(PLAIN,A,B,C,D); } } pop(); }
  /** small board 75 m before a split */
  void early(Ways.Split p){ float hw=.95f,h=.34f,lo=1.25f; int n=1+Math.min(2,p.out.size()); legs(hw*.55f,lo+h*n); c(0xd7dbde); box(0,lo+h*n*.5f,BACK,hw+.025f,h*n*.5f+.025f,.02f,PLAIN); stripe(-hw,hw,lo+h*(n-1),h-.01f,FACE,hue(p.on),p.on==null?null:p.on.no,name(p.on),-p.side); for(int i=1;i<n;i++){ World.Run r=p.out.get(i-1).to; stripe(-hw,hw,lo+h*(n-1-i),h-.01f,FACE,hue(r),r.no,name(r),p.side); } snowCap(0,lo+h*n+.02f,-.06f,hw,.09f,.09f); }
}
