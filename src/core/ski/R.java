package ski;
import java.nio.*; import java.util.*;
/** Draws the world. */
public final class R {
  public static final class Light { public V sun=V.t(.45f,.62f,-.30f).nrm().keep(), col=new V(1.65f,1.52f,1.34f), top=new V(.085f,.25f,.66f), low=new V(.42f,.63f,.95f), haze=new V(.70f,.81f,.96f); public float fog=.00016f,cloud=.12f,snow=0,rain=0,wx=.8f,wz=0,wind=1,night=0; /* wx,wz: wind in m/s */
    /** clear winter day; the run decides which way the sun stands so the slope is lit */
    static Light real(int k){ Light l=new Light(); l.sun=V.t(-.52f,.60f,.50f).nrm().keep(); l.fog=.000085f; l.cloud=.13f; return l; }
    static Light day(int k){ Light l=new Light(); if(k==0){ l.sun=V.t(.62f,.60f,.12f).nrm().keep(); }
      if(k==1){ l.sun=V.t(-.80f,.36f,-.12f).nrm().keep(); l.col.set(2.15f,1.42f,.84f); l.top.set(.10f,.22f,.54f); l.low.set(.46f,.58f,.86f); l.haze.set(.92f,.76f,.66f); l.fog=.00013f; l.cloud=.2f; }
      if(k==2){ l.sun=V.t(.55f,.66f,.25f).nrm().keep(); l.col.set(.62f,.63f,.66f); l.top.set(.42f,.49f,.60f); l.low.set(.62f,.69f,.78f); l.haze.set(.70f,.76f,.83f); l.fog=.00125f; l.cloud=.88f; l.snow=1; }
      if(k==3){ l.sun=V.t(.70f,.52f,.30f).nrm().keep(); l.cloud=.10f; }
      return l; } }
  public int w,h,sw,sh; public float scale=1; int samples=4; public int screen=0;
  final float[] P=new float[16],VM=new float[16],VP=new float[16],INV=new float[16],S0=new float[16],S1=new float[16],T1=new float[16],T2=new float[16]; final float[] pl=new float[24];
  public final V eye=new V(),at=new V(0,0,-1),up=new V(0,1,0),cr=new V(),cu=new V(),cf=new V(); public float fov=48*U.DEG, near=.12f, fovK=1; /* fovK: how much taller the picture is than on a phone; the width shown stays the same */
  public Light L=Light.day(0); public float time; public float blur,vig=.10f,dim=1,soft; public float shift,shiftY; // shift: move the picture sideways (-1..1) so UI can sit beside it
  Sh sky,terr,far,obj,objD,skin,skinD,track,part,post; int quad,noise; int fbo,cb,db,rfbo,rtex; int[] sf=new int[2],st=new int[2]; static final int SM=2048;
  int[] gridVao=new int[4],gridN=new int[4]; int skVao,skN,slVao,slN; int farVao,farN; Hill H; int tH,tN;
  Geo[] tree=new Geo[3],treeLo=new Geo[3]; public Geo gateR,gateB,marker,arch,pylon,chair,hut,net,cannon,flagR,flagB,sign,rail,cable; int inst; ByteBuffer ib=U.buf(Hill.MAXT*32);
  final ArrayList<Prop> props=new ArrayList<Prop>(); static final class Prop{Geo g;float[] d;int n;Prop(Geo g,float[] d){this.g=g;this.d=d;n=d.length/8;}}
  public final ArrayList<Skier> skiers=new ArrayList<Skier>(); public final Trails trails=new Trails(); public final Puffs puffs=new Puffs(); public boolean showTrees=true; public final V focus=new V();
  float[] cmin,cmax; public float[] chairs; public int drawn;
  public void init(){
    sky=new Sh("quad.v","sky.f");terr=new Sh("terrain.v","terrain.f");far=new Sh("far.v","far.f");obj=new Sh("obj.v","obj.f");objD=new Sh("obj.v","objd.f");skin=new Sh("skin.v","skin.f");skinD=new Sh("skin.v","objd.f");track=new Sh("track.v","track.f");part=new Sh("part.v","part.f");post=new Sh("quad.v","post.f");
    ByteBuffer q=U.buf(32); q.asFloatBuffer().put(new float[]{-1,-1,1,-1,-1,1,1,1}); quad=Gx.genVertexArray(); Gx.bindVertexArray(quad); buf(q); Gx.enableVertexAttribArray(0); Gx.vertexAttribPointer(0,2,G.FLOAT,false,8,0);
    for(int k=0;k<4;k++) grid(k,32>>k);
    int[] a=skinMesh("skier.bin"); skVao=a[0];skN=a[1]; a=skinMesh("skier_lo.bin"); slVao=a[0];slN=a[1];
    noiseTex(); for(int i=0;i<3;i++){tree[i]=Geo.spruce(40+i,true);treeLo[i]=Geo.spruce(40+i,false);} treeFar=Geo.spruceFar();
    gateR=Geo.gate(0xd5262b,true);gateB=Geo.gate(0x1f55c4,true);arch=Geo.arch(0xe8442a,"");pylon=Geo.pylon();chair=Geo.chair();hut=Geo.hut();net=Geo.net();cannon=Geo.cannon();flagR=Geo.flag(0xe8442a);flagB=Geo.flag(0x1f55c4);sign=Geo.sign(0x1f55c4);rail=Geo.rail();
    stopG=new Geo().c(0xe8332a); for(int i=-8;i<8;i++) stopG.box(i*.4f+.2f,.0f,0,.2f,.035f,.09f); for(int i=-1;i<=1;i+=2){ stopG.rod(Geo.p(i*3.3f,-.3f,0),Geo.p(i*3.3f,1.5f,0),.03f,.03f,8); stopG.box(i*3.3f+.32f,1.3f,0,.30f,.18f,.008f);} stopG.done(); inst=Gx.genBuffer(); trails.init(); puffs.init();
    for(int i=0;i<2;i++){ st[i]=Gx.genTexture(); Gx.bindTexture(G.TEXTURE_2D,st[i]); Gx.texImage2D(G.TEXTURE_2D,0,G.DEPTH_COMPONENT24,SM,SM,G.DEPTH_COMPONENT,G.UNSIGNED_INT,null); par(G.LINEAR,G.LINEAR,G.CLAMP_TO_EDGE); Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_COMPARE_MODE,G.COMPARE_REF_TO_TEXTURE); Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_COMPARE_FUNC,G.LEQUAL);
      sf[i]=Gx.genFramebuffer(); Gx.bindFramebuffer(G.FRAMEBUFFER,sf[i]); Gx.framebufferTexture2D(G.FRAMEBUFFER,G.DEPTH_ATTACHMENT,G.TEXTURE_2D,st[i],0); Gx.noDrawBuffer(); chk("shadow"); }
    Gx.bindVertexArray(0); }
  static void chk(String n){ int s=Gx.checkFramebufferStatus(G.FRAMEBUFFER); if(s!=G.FRAMEBUFFER_COMPLETE) throw new RuntimeException("framebuffer "+n+" 0x"+Integer.toHexString(s)); }
  static void par(int mi,int ma,int wr){ Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_MIN_FILTER,mi);Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_MAG_FILTER,ma);Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_WRAP_S,wr);Gx.texParameteri(G.TEXTURE_2D,G.TEXTURE_WRAP_T,wr); }
  static int buf(ByteBuffer b){ int v=Gx.genBuffer(); Gx.bindBuffer(G.ARRAY_BUFFER,v); Gx.bufferData(G.ARRAY_BUFFER,b,G.STATIC_DRAW); return v; }
  void grid(int k,int N){ ByteBuffer b=U.buf((N+1)*(N+1)*12+4*(N+1)*12); int nv=0; for(int j=0;j<=N;j++)for(int i=0;i<=N;i++){b.putFloat(i).putFloat(j).putFloat(0);nv++;} int[] ed=new int[4]; ByteBuffer ix=U.buf((N*N*6+4*N*6)*2);
    for(int j=0;j<N;j++)for(int i=0;i<N;i++){int a=j*(N+1)+i,c=a+1,d=a+N+1,e=d+1; s(ix,a,c,d);s(ix,c,e,d);} 
    for(int s=0;s<4;s++){ int st0=nv; for(int i=0;i<=N;i++){ int x=s==0?i:s==1?i:s==2?0:N,y=s==0?0:s==1?N:i; b.putFloat(x).putFloat(y).putFloat(1); nv++; } for(int i=0;i<N;i++){ int a=s==0?i:s==1?N*(N+1)+i:s==2?i*(N+1):i*(N+1)+N; int c=s<2?a+1:a+N+1; s(ix,a,c,st0+i);s(ix,c,st0+i+1,st0+i);} }
    b.flip(); int cnt=ix.position()/2; ix.flip(); gridVao[k]=Gx.genVertexArray(); Gx.bindVertexArray(gridVao[k]); buf(b); Gx.enableVertexAttribArray(0);Gx.vertexAttribPointer(0,3,G.FLOAT,false,12,0); int e=Gx.genBuffer(); Gx.bindBuffer(G.ELEMENT_ARRAY_BUFFER,e); Gx.bufferData(G.ELEMENT_ARRAY_BUFFER,ix,G.STATIC_DRAW); gridN[k]=cnt; }
  static void s(ByteBuffer b,int a,int c,int d){b.putShort((short)a).putShort((short)c).putShort((short)d);}
  int[] skinMesh(String n){ byte[] raw=Res.bytes(n); ByteBuffer b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN); int nv=b.getInt(),ni=b.getInt(); ByteBuffer v=U.buf(nv*28),x=U.buf(ni*4); v.put(raw,8,nv*28).flip(); x.put(raw,8+nv*28,ni*4).flip(); int vao=Gx.genVertexArray(); Gx.bindVertexArray(vao); buf(v);
    for(int i=0;i<5;i++) Gx.enableVertexAttribArray(i); Gx.vertexAttribPointer(0,3,G.FLOAT,false,28,0);Gx.vertexAttribPointer(1,4,G.BYTE,true,28,12);Gx.vertexAttribPointer(2,4,G.UNSIGNED_BYTE,false,28,16);Gx.vertexAttribPointer(3,4,G.UNSIGNED_BYTE,true,28,20);Gx.vertexAttribPointer(4,4,G.UNSIGNED_BYTE,false,28,24);
    int e=Gx.genBuffer(); Gx.bindBuffer(G.ELEMENT_ARRAY_BUFFER,e); Gx.bufferData(G.ELEMENT_ARRAY_BUFFER,x,G.STATIC_DRAW); return new int[]{vao,ni}; }
  void noiseTex(){ int N=256; float[][] c=new float[4][N*N]; Random r=new Random(5); 
    for(int o=0;o<6;o++){ int f=4<<o; float[] g=new float[f*f]; for(int i=0;i<g.length;i++)g[i]=r.nextFloat(); float a=(float)Math.pow(.56,o); for(int y=0;y<N;y++)for(int x=0;x<N;x++){ float u=x*(float)f/N,v=y*(float)f/N; int i=(int)u,j=(int)v; u-=i;v-=j;u=u*u*(3-2*u);v=v*v*(3-2*v); int i1=(i+1)%f,j1=(j+1)%f; c[0][y*N+x]+=a*U.mix(U.mix(g[j*f+i],g[j*f+i1],u),U.mix(g[j1*f+i],g[j1*f+i1],u),v); } }
    float mn=9,mx=-9; for(float v:c[0]){mn=Math.min(mn,v);mx=Math.max(mx,v);} for(int i=0;i<N*N;i++)c[0][i]=(c[0][i]-mn)/(mx-mn);
    ByteBuffer b=U.buf(N*N*4); for(int y=0;y<N;y++)for(int x=0;x<N;x++){ float dx=c[0][y*N+(x+1)%N]-c[0][y*N+(x+N-1)%N],dy=c[0][((y+1)%N)*N+x]-c[0][((y+N-1)%N)*N+x]; b.put(u8(c[0][y*N+x])).put(u8(.5f-dx*3.2f)).put(u8(.5f-dy*3.2f)).put((byte)r.nextInt(256)); } b.flip();
    noise=Gx.genTexture(); Gx.bindTexture(G.TEXTURE_2D,noise); Gx.texImage2D(G.TEXTURE_2D,0,G.RGBA8,N,N,G.RGBA,G.UNSIGNED_BYTE,b); Gx.generateMipmap(G.TEXTURE_2D); par(G.LINEAR_MIPMAP_LINEAR,G.LINEAR,G.REPEAT); }
  static byte u8(float v){return (byte)(int)(U.c01(v)*255+.5f);}
  int tex(int old){ if(old!=0) Gx.deleteTexture(old); int t=Gx.genTexture(); Gx.bindTexture(G.TEXTURE_2D,t); return t; }
  int[] ta; float[] to; public World real; int tMap;
  public void hill(Hill hl,Light li){ if(H==hl){L=li;return;} H=hl;L=li; real=hl.real?(World)hl:null; int W=hl.texW,N=hl.texH; Gx.pixelStorei(G.UNPACK_ALIGNMENT,1); final float[] q=hl.tex;
    ByteBuffer b=U.buf(W*N*8); b.asFloatBuffer().put(q); tH=tex(tH); Gx.texImage2D(G.TEXTURE_2D,0,G.RG32F,W,N,G.RG,G.FLOAT,b); par(G.NEAREST,G.NEAREST,G.CLAMP_TO_EDGE);
    ByteBuffer c=U.buf(W*N*4); boolean at=hl.real; for(int j=0;j<N;j++) for(int i=0;i<W;i++){ int m=i,k=j,o=j*W; if(at){ // tiles carry a one-cell border: stay inside it
          int x=i%World.TS,y=j%World.TS; m=x==0?i+1:x==World.TS-1?i-1:i; k=y==0?j+1:y==World.TS-1?j-1:j; } int l=Math.max(m-1,0),r=Math.min(m+1,W-1),u=Math.max(k-1,0),d=Math.min(k+1,N-1); if(k>=N)k=N-1; if(m>=W)m=W-1; float dx=q[(k*W+r)*2]-q[(k*W+l)*2],dz=q[(u*W+m)*2]-q[(d*W+m)*2]; float n=(float)Math.sqrt(dx*dx+dz*dz+4); float lap=(q[(k*W+r)*2]+q[(k*W+l)*2]+q[(u*W+m)*2]+q[(d*W+m)*2])*.25f-q[(k*W+m)*2]; c.put(u8(-dx/n*.5f+.5f)).put(u8(-dz/n*.5f+.5f)).put(u8(hl.groomAt(i,j))).put(u8(1-U.cl(lap*(at?2.2f:3.2f),0,.45f))); } c.flip();
    tN=tex(tN); Gx.texImage2D(G.TEXTURE_2D,0,G.RGBA8,W,N,G.RGBA,G.UNSIGNED_BYTE,c); par(G.LINEAR,G.LINEAR,G.CLAMP_TO_EDGE);
    ta=hl.tileA;to=hl.tileO; int nt=hl.nTile; cmin=new float[nt];cmax=new float[nt]; for(int t=0;t<nt;t++){ float mn=1e9f,mx=-1e9f; for(int j=0;j<=32;j+=2)for(int i=0;i<=32;i+=2){ int y=Math.min(ta[t*2+1]+j,N-1); float h=q[(y*W+ta[t*2]+i)*2]; mn=Math.min(mn,h);mx=Math.max(mx,h);} cmin[t]=mn-3;cmax[t]=mx+3; }
    if(real!=null&&tMap==0) resortMap();
    if(real!=null) farReal(real); else farMesh(hl); dress(hl); trails.clear(); puffs.clear(); }
  /** forest, water and roads of the resort as one picture for the distant ground */
  void resortMap(){ World.Data d=World.data(); int k=2,w=d.mw/k,h=d.mh/k; ByteBuffer b=U.buf(w*h*4); for(int j=0;j<h;j++) for(int i=0;i<w;i++){ int f=0,wa=0,ro=0; for(int y=0;y<k;y++)for(int x=0;x<k;x++){ int o=(j*k+y)*d.mw+i*k+x; f+=Math.min(255,(d.tree[o]&255)*4); wa+=(d.misc[o]>>4)&15; ro+=d.misc[o]&15; } b.put((byte)(f/4)).put((byte)Math.min(255,wa*255/40)).put((byte)Math.min(255,ro*255/28)).put((byte)255); } b.flip();
    tMap=Gx.genTexture(); Gx.bindTexture(G.TEXTURE_2D,tMap); Gx.texImage2D(G.TEXTURE_2D,0,G.RGBA8,w,h,G.RGBA,G.UNSIGNED_BYTE,b); Gx.generateMipmap(G.TEXTURE_2D); par(G.LINEAR_MIPMAP_LINEAR,G.LINEAR,G.CLAMP_TO_EDGE); }
  static float[] axis(float a,float b){ ArrayList<Float> l=new ArrayList<Float>(); int n=(int)Math.ceil((b-a)/24); float st=(b-a)/n; float e=st,p=a; ArrayList<Float> pre=new ArrayList<Float>(); while(p>a-21000){ e*=1.115f; p-=e; pre.add(p);} for(int i=pre.size()-1;i>=0;i--) l.add(pre.get(i)); for(int i=0;i<=n;i++) l.add(a+i*st); e=st;p=b; while(p<b+21000){ e*=1.115f;p+=e;l.add(p);} float[] o=new float[l.size()]; for(int i=0;i<o.length;i++)o[i]=l.get(i).floatValue(); return o; }
  void farReal(World w){ float[] X=axis(w.bx0-420,w.bx1+420),Z=axis(w.bz0-420,w.bz1+420); int nx=X.length,nz=Z.length; float[] y=new float[nx*nz]; for(int j=0;j<nz;j++)for(int i=0;i<nx;i++) y[j*nx+i]=w.farY(X[i],Z[j]);
    ByteBuffer b=U.buf(nx*nz*28),x=U.buf((nx-1)*(nz-1)*24); for(int j=0;j<nz;j++)for(int i=0;i<nx;i++){ int i0=Math.max(0,i-1),i1=Math.min(nx-1,i+1),j0=Math.max(0,j-1),j1=Math.min(nz-1,j+1); float dx=(y[j*nx+i1]-y[j*nx+i0])/(X[i1]-X[i0]),dz=(y[j1*nx+i]-y[j0*nx+i])/(Z[j1]-Z[j0]); V n=V.t(-dx,1,-dz).nrm(); float in=0; if(X[i]>w.bx0-200&&X[i]<w.bx1+200&&Z[j]>w.bz0-200&&Z[j]<w.bz1+200) in=1-U.ss(94,118,w.pathD(X[i],Z[j]));
      b.putFloat(X[i]).putFloat(y[j*nx+i]-in*30-1.0f).putFloat(Z[j]).putFloat(n.x).putFloat(n.y).putFloat(n.z).putFloat(1); } b.flip();
    for(int j=0;j<nz-1;j++)for(int i=0;i<nx-1;i++){int a=j*nx+i,c=a+1,d=a+nx,e=d+1;x.putInt(a).putInt(d).putInt(c).putInt(c).putInt(d).putInt(e);} x.flip(); farUp(b,x,(nx-1)*(nz-1)*6); }
  int farVb,farEb;
  void farMesh(Hill hl){ int N=210; float[] X=new float[N+1],D=new float[N+1]; for(int i=0;i<=N;i++){ float u=i*2f/N-1; X[i]=Math.signum(u)*(float)(Math.pow(Math.abs(u),2.6)*9500+Math.abs(u)*420); D[i]=hl.len*.5f+Math.signum(u)*(float)(Math.pow(Math.abs(u),2.4)*9000+Math.abs(u)*900); }
    float[] y=new float[(N+1)*(N+1)]; for(int j=0;j<=N;j++)for(int i=0;i<=N;i++) y[j*(N+1)+i]=hl.far(X[i],D[j]);
    ByteBuffer b=U.buf((N+1)*(N+1)*28),x=U.buf(N*N*24); for(int j=0;j<=N;j++)for(int i=0;i<=N;i++){ int i0=Math.max(0,i-1),i1=Math.min(N,i+1),j0=Math.max(0,j-1),j1=Math.min(N,j+1); float dx=(y[j*(N+1)+i1]-y[j*(N+1)+i0])/(X[i1]-X[i0]),dz=-(y[j1*(N+1)+i]-y[j0*(N+1)+i])/(D[j1]-D[j0]); V n=V.t(-dx,1,-dz).nrm(); float in=(1-U.ss(140,186,Math.abs(X[i])))*U.ss(-Hill.TOP+20,-Hill.TOP+60,D[j])*(1-U.ss(hl.len+Hill.OUT-160,hl.len+Hill.OUT-70,D[j]));
      b.putFloat(X[i]).putFloat(y[j*(N+1)+i]-in*34-2.2f).putFloat(-D[j]).putFloat(n.x).putFloat(n.y).putFloat(n.z).putFloat(1); } b.flip();
    for(int j=0;j<N;j++)for(int i=0;i<N;i++){int a=j*(N+1)+i,c=a+1,d=a+N+1,e=d+1;x.putInt(a).putInt(c).putInt(d).putInt(c).putInt(e).putInt(d);} x.flip();
    farUp(b,x,N*N*6); }
  void farUp(ByteBuffer b,ByteBuffer x,int cnt){
    if(farVao==0){farVao=Gx.genVertexArray();farVb=Gx.genBuffer();farEb=Gx.genBuffer();} Gx.bindVertexArray(farVao); Gx.bindBuffer(G.ARRAY_BUFFER,farVb); Gx.bufferData(G.ARRAY_BUFFER,b,G.STATIC_DRAW); Gx.enableVertexAttribArray(0);Gx.vertexAttribPointer(0,3,G.FLOAT,false,28,0);Gx.enableVertexAttribArray(1);Gx.vertexAttribPointer(1,4,G.FLOAT,false,28,12); Gx.bindBuffer(G.ELEMENT_ARRAY_BUFFER,farEb); Gx.bufferData(G.ELEMENT_ARRAY_BUFFER,x,G.STATIC_DRAW); farN=cnt; Gx.bindVertexArray(0); }
  static final class L8{ float[] a=new float[800]; int n; void put(float x,float y,float z,float s,float r,float ys){ if(n+8>a.length)a=Arrays.copyOf(a,a.length*2); a[n]=x;a[n+1]=y;a[n+2]=z;a[n+3]=s;a[n+4]=r;a[n+5]=.5f;a[n+6]=0;a[n+7]=ys;n+=8; } float[] get(){return Arrays.copyOf(a,n);} }
  public float[] gateR8,gateB8; public Prop gR,gB;
  static final class Rope{ String name=""; float[] x,y,z; float len,sp; int kind; } final ArrayList<Rope> ropes=new ArrayList<Rope>(); Geo tower6,houses,bridge; public float[] cam; final V dv=new V();
  void on(L8 l,Hill h,float s,float off,float dy,float sc,float rot){ V q=h.at(s,off,dv); l.put(q.x,q.y+dy,q.z,sc,rot-h.dir(s),1); }
  void rope(Hill hl,L8 py,L8 pt,Geo cb,float ax,float az,float bx,float bz,int kind,float from){ float L=(float)Math.hypot(bx-ax,bz-az); int n=Math.max(2,Math.round(L/(kind==0?66:52))); Rope r=new Rope(); r.kind=kind;r.len=L;r.sp=kind==0?20:14; r.x=new float[n+1];r.y=new float[n+1];r.z=new float[n+1]; float sc=kind==0?1:.62f, rot=(float)Math.atan2(-(bx-ax),-(bz-az)); float ux=(bx-ax)/L,uz=(bz-az)/L,rx=-uz,rz=ux;
    for(int i=0;i<=n;i++){ float u=i/(float)n; if(i>0&&i<n&&hl.real){ float best=u; for(int t=0;t<9;t++){ float v=u+((t&1)==0?1:-1)*((t+1)/2)*4.5f/L; if(hl.off(ax+(bx-ax)*v,az+(bz-az)*v)>1.5f){best=v;break;} } u=best; } /* towers stand beside the runs, not on them */ float x=ax+(bx-ax)*u,z=az+(bz-az)*u; r.x[i]=x;r.z[i]=z;r.y[i]=hl.y(x,z)+9.15f*sc; (kind==0?py:pt).put(x,r.y[i]-9.15f*sc,z,sc,rot,1); }
    // raise a tower where the rope would come too low
    cb.c(0x1a1c20); float sg=3.2f*sc; for(int i=0;i<n;i++) for(int s=-1;s<=1;s+=2){ int K=5; float ox=rx*2.45f*sc*s,oz=rz*2.45f*sc*s; for(int k=0;k<K;k++){ float u=k/(float)K,v=(k+1)/(float)K; cb.rod(V.t(U.mix(r.x[i],r.x[i+1],u)+ox,U.mix(r.y[i],r.y[i+1],u)-sg*u*(1-u),U.mix(r.z[i],r.z[i+1],u)+oz).keep(),V.t(U.mix(r.x[i],r.x[i+1],v)+ox,U.mix(r.y[i],r.y[i+1],v)-sg*v*(1-v),U.mix(r.z[i],r.z[i+1],v)+oz).keep(),.028f,.028f,3); } }
    ropes.add(r); }
  void dress(Hill hl){ props.clear(); ropes.clear(); chairR=null; L8 m=new L8(),py=new L8(),pt=new L8(),nt=new L8(),fr=new L8(),fb=new L8(),ar=new L8(),hu=new L8(),cn=new L8(),rl=new L8(),sg=new L8(),bl=new L8(); int[] mc={0x1f55c4,0xc9242a,0x15181d,0x1f55c4}; marker=Geo.marker(mc[hl.level]); boolean rw=hl.real;
    for(float d=30;d<hl.len;d+=48) for(int s=-1;s<=1;s+=2) on(m,hl,d,s*(hl.hw(d)+.6f),0,1,0);
    Geo cb=new Geo(); if(!rw) rope(hl,py,pt,cb,hl.liftX,-(hl.len+70),hl.liftX,30,0,0); else for(World.Lift l:World.data().lifts){ if(World.liftD(l,(real.bx0+real.bx1)/2,(real.bz0+real.bz1)/2)>2600) continue; rope(hl,py,pt,cb,l.ax,l.az,l.bx,l.bz,l.kind,0); ropes.get(ropes.size()-1).name=l.name; }
    cable=cb.done(); float d1=hl.len; V q; if(hl.gateGap>0){ on(ar,hl,d1,0,-.2f,1,0); for(int i=0;i<3;i++) for(int s=-1;s<=1;s+=2) on(nt,hl,d1+6+i*8.2f,s*13,0,1,1.5708f); for(int i=0;i<6;i++) on(i%2==0?fr:fb,hl,d1+(rw?34:46)+Math.abs(i-2.5f)*-2,(i-2.5f)*(rw?5:7),0,1,0);
      for(int s=-1;s<=1;s+=2){ on(rl,hl,2,s*2.2f,0,1,1.5708f); on(fr,hl,3,s*4,0,1,0); } }
    if(!rw){ float cx=hl.cx(d1); float hx=cx-30,hd=d1+78; hu.put(hx,hl.y(hx,-hd)-.4f,-hd,1.15f,.5f,1); hx=cx+27; hd=d1+92; hu.put(hx,hl.y(hx,-hd)-.4f,-hd,.95f,-.6f,1); hx=hl.liftX-14; hu.put(hx,hl.y(hx,16)-.5f,16,.7f,.2f,1); }
    for(float d=110;d<hl.len;d+=210){ int s=((int)(d/210)&1)==0?1:-1; on(cn,hl,d,s*(hl.hw(d)+3.0f),0,1.1f,-s*1.2f); }
    on(sg,hl,20,-hl.hw(20)-1,0,1,0); float[] one={0,0,0,1,0,.5f,0,1};
    props.add(new Prop(marker,m.get()));props.add(new Prop(pylon,py.get()));props.add(new Prop(pylon,pt.get()));props.add(new Prop(cable,one));props.add(new Prop(net,nt.get()));props.add(new Prop(flagR,fr.get()));props.add(new Prop(flagB,fb.get()));props.add(new Prop(arch,ar.get()));props.add(new Prop(hut,hu.get()));props.add(new Prop(cannon,cn.get()));props.add(new Prop(rail,rl.get()));props.add(new Prop(sign,sg.get()));
    houses=null; bridge=null; if(rw){ houses=Geo.town(real); props.add(new Prop(houses,one)); float[] br=real.bridge(); if(br!=null){ bridge=Geo.bridge(real,br); props.add(new Prop(bridge,one)); } }
    L8 a=new L8(),b=new L8(); int k=0; for(float[] g:hl.gates){ L8 o=(k++&1)==0?a:b; for(int s=-1;s<=1;s+=2){ float x=g[0]+s*g[2]*U.cos(g[5]),z=g[1]+s*g[2]*U.sin(g[5]); o.put(x,hl.y(x,z),z,1,-g[5],1); } } gR=new Prop(gateR,a.get()); gB=new Prop(gateB,b.get()); int nc=0; for(Rope r:ropes) if(r.kind==0) nc+=(int)(r.len/r.sp)*2; chairs=new float[nc*8]; }
  public boolean gates; public float[] stop; Geo stopG;
  /** a point on a lift rope: u 0 bottom to 1 top, side -1 going up */
  void ropeAt(Rope r,float u,int side,float[] o,int at){ int n=r.x.length-1; float X=u*r.len; int k=0; float d0=0,d1=0; for(;k<n;k++){ d1=(float)Math.hypot(r.x[k+1]-r.x[0],r.z[k+1]-r.z[0]); if(X<=d1||k==n-1) break; d0=d1; } float f=U.c01((X-d0)/Math.max(.1f,d1-d0)); float dx=(r.x[n]-r.x[0])/r.len,dz=(r.z[n]-r.z[0])/r.len; float ox=-dz*2.45f,oz=dx*2.45f; if(side<0){ox=-ox;oz=-oz;} o[at]=U.mix(r.x[k],r.x[k+1],f)-ox; o[at+1]=U.mix(r.y[k],r.y[k+1],f)-3.2f*f*(1-f); o[at+2]=U.mix(r.z[k],r.z[k+1],f)-oz; }
  public float chairV=4.6f, chair0; Rope rope(String n){ for(Rope r:ropes) if(r.name.equals(n)) return r; return null; }
  /** put the viewer half way between two chairs of this lift */
  void chairPhase(Rope r,float u){ int n=(int)(r.len/r.sp); chairR=r; chairU=u+.5f/n; } Rope chairR; float chairU;
  void moveChairs(){ int c=0; for(Rope r:ropes){ if(r.kind!=0) continue; int n=(int)(r.len/r.sp); int e=r.x.length-1; float up=(float)Math.atan2(-(r.x[e]-r.x[0]),-(r.z[e]-r.z[0])); for(int i=0;i<n*2;i++){ boolean g=i<n; float q=r==chairR?((i%n)/(float)n+chairU)%1f:((i%n)/(float)n+time*(H.real?4.6f:2.4f)/r.len)%1f; int o=c*8; ropeAt(r,g?q:1-q,g?-1:1,chairs,o); chairs[o+3]=1; chairs[o+4]=g?up:up+U.PI; chairs[o+5]=.5f; chairs[o+6]=0; chairs[o+7]=1; c++; } } }
  public void size(int W,int Hh){ w=W;h=Hh; int nw=Math.max(64,Math.round(W*scale)),nh=Math.max(64,Math.round(Hh*scale)); if(nw==sw&&nh==sh) return; sw=nw;sh=nh; if(fbo!=0){Gx.deleteFramebuffer(fbo);Gx.deleteFramebuffer(rfbo);Gx.deleteRenderbuffer(cb);Gx.deleteRenderbuffer(db);Gx.deleteTexture(rtex);}
    int s=Math.min(samples,Gx.getInteger(G.MAX_SAMPLES)); cb=Gx.genRenderbuffer();Gx.bindRenderbuffer(G.RENDERBUFFER,cb);Gx.renderbufferStorageMultisample(G.RENDERBUFFER,s,G.RGBA8,sw,sh);db=Gx.genRenderbuffer();Gx.bindRenderbuffer(G.RENDERBUFFER,db);Gx.renderbufferStorageMultisample(G.RENDERBUFFER,s,G.DEPTH_COMPONENT24,sw,sh);
    fbo=Gx.genFramebuffer();Gx.bindFramebuffer(G.FRAMEBUFFER,fbo);Gx.framebufferRenderbuffer(G.FRAMEBUFFER,G.COLOR_ATTACHMENT0,G.RENDERBUFFER,cb);Gx.framebufferRenderbuffer(G.FRAMEBUFFER,G.DEPTH_ATTACHMENT,G.RENDERBUFFER,db);chk("scene");
    rtex=Gx.genTexture();Gx.bindTexture(G.TEXTURE_2D,rtex);Gx.texImage2D(G.TEXTURE_2D,0,G.RGBA8,sw,sh,G.RGBA,G.UNSIGNED_BYTE,null);par(G.LINEAR,G.LINEAR,G.CLAMP_TO_EDGE);rfbo=Gx.genFramebuffer();Gx.bindFramebuffer(G.FRAMEBUFFER,rfbo);Gx.framebufferTexture2D(G.FRAMEBUFFER,G.COLOR_ATTACHMENT0,G.TEXTURE_2D,rtex,0);chk("resolve"); }
  void bindT(int u,int t){ Gx.activeTexture(G.TEXTURE0+u); Gx.bindTexture(G.TEXTURE_2D,t); }
  Sh common(Sh s,boolean shadow){ s.use(); s.v("uEye",eye).v("uSun",L.sun).v("uSunCol",L.col).v("uSkyTop",L.top).v("uSkyLow",L.low).v("uHaze",L.haze).f("uFog",L.fog).f("uTime",time).f("uCloud",L.cloud).i("uSh0",3).i("uSh1",4).i("uNoise",0).m("uShM0",S0).m("uShM1",S1).f("uShOn",shadow?1:0).m("uVP",VP); return s; }
  Sh mapU(Sh s){ if(real==null) return s.f("uReal",0).i("uMap",0).f4("uMapR",0,0,1,1); World.Data d=World.data(); return s.f("uReal",1).i("uMap",6).f4("uMapR",d.x0,d.z0,1/(d.mw*d.ms),1/(d.mh*d.ms)); }
  boolean vis(float x,float y,float z,float r){ for(int i=0;i<24;i+=4) if(pl[i]*x+pl[i+1]*y+pl[i+2]*z+pl[i+3]<-r) return false; return true; }
  void planes(float[] m){ for(int i=0;i<6;i++){ int a=i/2; float s=(i&1)==0?1:-1; float A=m[3]+s*m[a],B=m[7]+s*m[4+a],C=m[11]+s*m[8+a],D=m[15]+s*m[12+a],l=(float)Math.sqrt(A*A+B*B+C*C); pl[i*4]=A/l;pl[i*4+1]=B/l;pl[i*4+2]=C/l;pl[i*4+3]=D/l; } }
  void instances(Geo g,ByteBuffer b,int n){ if(n==0) return; b.flip(); Gx.bindVertexArray(g.vao); Gx.bindBuffer(G.ARRAY_BUFFER,inst); Gx.bufferData(G.ARRAY_BUFFER,b,G.STREAM_DRAW); for(int i=3;i<5;i++){ Gx.enableVertexAttribArray(i); Gx.vertexAttribPointer(i,4,G.FLOAT,false,32,(i-3)*16); Gx.vertexAttribDivisor(i,1);} Gx.drawArraysInstanced(G.TRIANGLES,0,g.count,n); b.clear(); }
  final ByteBuffer[] tb=new ByteBuffer[7]; { for(int i=0;i<7;i++) tb[i]=U.buf(Hill.MAXT*32); }
  final int[] tc=new int[7]; Geo treeFar;
  /** 2 full, 1 and 0 draw fewer and simpler trees for weaker tablets */
  public int detail=2;
  float hiK=1; void trees(boolean shadow,float maxD,float hiD){ if(!shadow) hiD*=hiK; if(detail<2){ hiD*=detail==1?.65f:.4f; if(shadow) maxD*=detail==1?.7f:.5f; else maxD*=detail==1?.85f:.65f; } float[] t=H.trees; for(int i=0;i<7;i++){tb[i].clear();tc[i]=0;} int[] n=tc; for(int i=0;i<H.nTrees;i++){ int o=i*8; float dx=t[o]-eye.x,dz=t[o+2]-eye.z,d2=dx*dx+dz*dz; if(d2>maxD*maxD) continue; float s=t[o+3]; if(!shadow&&!vis(t[o],t[o+1]+4.5f*s,t[o+2],5.5f*s)) continue; int k=d2>(real!=null?200*200:240*240)?6:(i%3)+(d2<hiD*hiD?0:3); if(n[k]>=Hill.MAXT) continue; tb[k].putFloat(t[o]).putFloat(t[o+1]).putFloat(t[o+2]).putFloat(s).putFloat(t[o+4]).putFloat(t[o+5]).putFloat(t[o+6]).putFloat(t[o+7]); n[k]++; }
    for(int k=0;k<7;k++) instances(k<3?tree[k]:k<6?treeLo[k-3]:treeFar,tb[k],n[k]); if(!shadow){ int h=n[0]+n[1]+n[2]; if(h>(detail==2?230:detail==1?130:70)) hiK=Math.max(.45f,hiK*.95f); else if(h<170) hiK=Math.min(1,hiK*1.02f); } /* fewer finely drawn trees where the forest stands close */ drawn=n[0]+n[1]+n[2]+n[3]+n[4]+n[5]+n[6]; }
  void prop(Prop p,float maxD){ if(p.n*32>ib.capacity()) return; ib.clear(); int n=0; for(int i=0;i<p.n;i++){ int o=i*8; float dx=p.d[o]-eye.x,dz=p.d[o+2]-eye.z; if(p.g!=cable&&p.g!=houses&&p.g!=bridge&&dx*dx+dz*dz>maxD*maxD) continue; for(int k=0;k<8;k++) ib.putFloat(p.d[o+k]); n++; } instances(p.g,ib,n); }
  void things(float maxD){ for(int i=0;i<props.size();i++) prop(props.get(i),maxD); if(gates){prop(gR,maxD);prop(gB,maxD);} if(stop!=null) prop(new Prop(stopG,stop),maxD); prop(new Prop(chair,chairs),maxD); }
  void lightCam(float[] M,V c,float ext){ V f=L.sun.mul(-1),rr=f.cross(V.t(0,1,0)).nrm(),uu=rr.cross(f); float q=2*ext/SM; float a=c.dot(rr),b=c.dot(uu); a=(float)Math.floor(a/q)*q;b=(float)Math.floor(b/q)*q; V cc=rr.mul(a).mad(uu,b).mad(f,c.dot(f)); U.look(T1,cc.mad(f,-260),cc,V.t(0,1,0)); U.ortho(T2,ext,ext,10,520); U.mul(M,T2,T1); }
  void drawSk(Skier s,Sh sh){ sh.ms("uB",s.b.skin,Body.NB); sh.f2("uBend",s.r.bend,s.r.bend); Gx.bindVertexArray(s.lo?slVao:skVao); Gx.drawElements(G.TRIANGLES,s.lo?slN:skN,G.UNSIGNED_INT,0); }
  public void camera(){ if(cam!=null){ eye.set(cam[0],cam[1],cam[2]); at.set(cam[3],cam[4],cam[5]); up.set(0,1,0); } cf.set(at.sub(eye).nrm()); cr.set(cf.cross(up).nrm()); cu.set(cr.cross(cf)); U.persp(P,2*(float)Math.atan(Math.tan(fov/2)*fovK),w/(float)h,near,16000); P[8]=-shift;P[9]=-shiftY/fovK; U.look(VM,eye,at,up); U.mul(VP,P,VM); planes(VP); inv(INV,VP); }
  /** world point to UI pixels; returns z<0 when behind */
  public V project(V p){ float x=VP[0]*p.x+VP[4]*p.y+VP[8]*p.z+VP[12],y=VP[1]*p.x+VP[5]*p.y+VP[9]*p.z+VP[13],ww=VP[3]*p.x+VP[7]*p.y+VP[11]*p.z+VP[15]; return V.t((x/ww*.5f+.5f)*w,(.5f-y/ww*.5f)*h,ww); }
  public boolean hidden; public void draw(){ if(hidden){camera();return;}
    camera(); moveChairs();
    // shadows
    lightCam(S0,focus,7.5f); V c1=V.t(eye.x,focus.y,eye.z).lerp(focus,.5f).mad(V.t(cf.x,0,cf.z).nrm(),42); c1.y=focus.y-6; lightCam(S1,c1,78);
    Gx.enable(G.DEPTH_TEST);Gx.depthFunc(G.LEQUAL);Gx.depthMask(true);Gx.disable(G.BLEND);Gx.disable(G.CULL_FACE);Gx.colorMask(true,true,true,true);
    boolean sunny=L.cloud<.6f;
    for(int i=0;i<2;i++){ Gx.bindFramebuffer(G.FRAMEBUFFER,sf[i]);Gx.viewport(0,0,SM,SM);Gx.clear(G.DEPTH_BUFFER_BIT);Gx.enable(G.POLYGON_OFFSET_FILL);Gx.polygonOffset(1.6f,2.5f); float[] M=i==0?S0:S1;
      skinD.use().m("uVP",M); for(int k=0;k<skiers.size();k++){Skier s=skiers.get(k); if(s.visible&&s.ghost<=0) drawSk(s,skinD);} 
      objD.use().m("uVP",M).f("uTime",time).f("uWind",L.wind); if(i==1&&showTrees) trees(true,135,30); objD.f("uWind",0); things(i==0?25:130); }
    Gx.disable(G.POLYGON_OFFSET_FILL);
    Gx.bindFramebuffer(G.FRAMEBUFFER,fbo);Gx.viewport(0,0,sw,sh);Gx.clearColor(.8f,.85f,.9f,1);Gx.clear(G.COLOR_BUFFER_BIT|G.DEPTH_BUFFER_BIT);
    bindT(3,st[0]);bindT(4,st[1]);bindT(0,noise);
    // skiers first: they cover most of the close view
    common(skin,true); for(int k=0;k<skiers.size();k++){Skier s=skiers.get(k); if(s.visible&&s.ghost<=0){ if(!vis(s.b.pelvis.x,s.b.pelvis.y,s.b.pelvis.z,2.2f)) continue; skin.vs4("uC",s.col,6).f("uGhost",0); drawSk(s,skin);} }
    common(obj,true).f("uSnowy",0).f("uWind",0); things(900); if(showTrees){ obj.f("uSnowy",1).f("uWind",L.wind); trees(false,700,46); }
    // snow
    bindT(1,tN);bindT(5,tH);if(real!=null) bindT(6,tMap); mapU(common(terr,true)).i("uHgt",5).i("uNrm",1).f2("uSize",H.texW,H.texH);
    for(int t=0;t<ta.length/2;t++){ float mn=cmin[t],mx=cmax[t],X=to[t*2]+16,Z=to[t*2+1]-16; float Y=(mn+mx)*.5f,ra=23+(mx-mn)*.5f; if(!vis(X,Y,Z,ra)) continue; float d=(float)Math.sqrt((X-eye.x)*(X-eye.x)+(Z-eye.z)*(Z-eye.z)); int lod=d<75?0:d<170?1:d<380?2:3; Gx.bindVertexArray(gridVao[lod]); terr.f4("uChunk",ta[t*2],ta[t*2+1],1<<lod,1.2f+lod*1.5f).f2("uOrg",to[t*2],to[t*2+1]); Gx.drawElements(G.TRIANGLES,gridN[lod],G.UNSIGNED_SHORT,0); }
    mapU(common(far,false)).f("uTreeY",real!=null?1330:40); Gx.bindVertexArray(farVao); Gx.drawElements(G.TRIANGLES,farN,G.UNSIGNED_INT,0);
    sky.use(); common(sky,false).m("uInv",INV).f("uNight",L.night); Gx.depthMask(false); Gx.bindVertexArray(quad); Gx.drawArrays(G.TRIANGLE_STRIP,0,4);
    Gx.enable(G.BLEND);Gx.blendFuncSeparate(G.SRC_ALPHA,G.ONE_MINUS_SRC_ALPHA,G.ONE,G.ONE_MINUS_SRC_ALPHA);
    Gx.enable(G.POLYGON_OFFSET_FILL);Gx.polygonOffset(-1,-2); common(track,true); trails.draw(); Gx.disable(G.POLYGON_OFFSET_FILL);
    boolean gh=false; for(int k=0;k<skiers.size();k++){Skier s=skiers.get(k); if(s.visible&&s.ghost>0){ common(skin,false).f("uGhost",0); Gx.colorMask(false,false,false,false);Gx.depthMask(true);drawSk(s,skin);Gx.colorMask(true,true,true,true);Gx.depthMask(false); skin.f("uGhost",s.ghost).v("uGhostC",s.ghostC); drawSk(s,skin);} }
    common(part,false).v("uCR",cr).v("uCU",cu); puffs.draw(this,quad);
    Gx.depthMask(true);
    Gx.bindFramebuffer(G.READ_FRAMEBUFFER,fbo);Gx.bindFramebuffer(G.DRAW_FRAMEBUFFER,rfbo);Gx.blitFramebuffer(0,0,sw,sh,0,0,sw,sh,G.COLOR_BUFFER_BIT,G.NEAREST);Gx.invalidateDepth(G.READ_FRAMEBUFFER);
    Gx.bindFramebuffer(G.FRAMEBUFFER,screen);Gx.viewport(0,0,w,h);Gx.disable(G.DEPTH_TEST);Gx.disable(G.BLEND); bindT(0,rtex); V fp=project(focus); post.use().i("uTex",0).f2("uPx",1f/sw,1f/sh).f("uBlur",blur).f("uVig",vig).f("uDim",dim).f("uSoft",soft).f2("uC",.5f+shift*.5f,.60f); Gx.bindVertexArray(quad); Gx.drawArrays(G.TRIANGLE_STRIP,0,4); Gx.bindVertexArray(0); }
  static void inv(float[] o,float[] m){ double[][] a=new double[4][8]; for(int r=0;r<4;r++){for(int c=0;c<4;c++)a[r][c]=m[c*4+r];a[r][4+r]=1;} for(int i=0;i<4;i++){int p=i;for(int r=i+1;r<4;r++)if(Math.abs(a[r][i])>Math.abs(a[p][i]))p=r;double[] t=a[i];a[i]=a[p];a[p]=t;double d=a[i][i];for(int c=0;c<8;c++)a[i][c]/=d;for(int r=0;r<4;r++)if(r!=i){double f=a[r][i];for(int c=0;c<8;c++)a[r][c]-=f*a[i][c];}} for(int r=0;r<4;r++)for(int c=0;c<4;c++)o[c*4+r]=(float)a[r][4+c]; }
}
