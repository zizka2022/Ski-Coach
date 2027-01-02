package ski;
import java.util.*;
/** The après-ski party on the terrace roof in Svaty Petr: a DJ, dancers in ski boots and the music's beat they all move to.
 *  Everyone has moves of their own, changes them with the music, throws the hands up where it builds and jumps where it drops. */
final class Party {
  final App a; final R r; Party(App a){ this.a=a; r=a.r; }
  // ---- where it is: the frame of Petr.terrace, see Places.svatyPetr
  static final float X0=945,Z0=252,CS=U.cos(13*U.DEG),SN=U.sin(13*U.DEG),FLOOR=5.12f,STAGE=.55f;
  static float wx(float x,float z){ return X0+CS*x+SN*z; } static float wz(float x,float z){ return Z0-SN*x+CS*z; }
  /** the middle of the dance floor */ static final float MX=wx(26,2),MZ=wz(26,2);
  static final int DJ=0,DANCE=1,SIP=2,YARD=3;
  /** x and z in the frame of the terrace, the way they face (0 = out over the yard, clockwise from above), what they are here for */
  static final float[][] AT={ {28.2f,-1.02f,0,DJ},
    {18.2f,4.35f,.15f,DANCE},{20.4f,4.45f,-.1f,DANCE},{24.1f,4.40f,.25f,DANCE},{25.3f,4.15f,-.5f,DANCE},{27.0f,4.45f,.05f,DANCE},{29.4f,4.40f,-.2f,DANCE},{30.7f,4.20f,.5f,DANCE},{32.2f,4.45f,-.15f,DANCE},
    {24.4f,2.60f,2.5f,DANCE},{25.9f,2.45f,3.3f,DANCE},{27.3f,2.75f,2.9f,DANCE},{30.1f,2.35f,3.3f,DANCE},{31.2f,2.95f,-2.7f,DANCE},{32.3f,2.05f,-2.2f,DANCE},{20.4f,2.75f,1.3f,DANCE},{26.4f,1.35f,2.7f,DANCE},{31.3f,1.10f,-2.6f,DANCE},
    {16.85f,4.05f,1.5f,SIP},{18.35f,3.25f,-.9f,SIP},{16.3f,-14.3f,3.0f,SIP},{17.5f,-14.2f,-2.8f,SIP},
    {15.0f,8.1f,.3f,YARD},{16.3f,8.7f,-.5f,YARD},{17.8f,7.9f,.1f,YARD},{19.4f,8.5f,-.3f,YARD} };
  static final int N=AT.length; static final int[] COAT={0xd63a30,0xf0b21e,0x2f73c8,0xe9ecef,0xc23b86,0x20c0b0,0x3aa655,0xe8541f,0x7046b0,0x23262c,0xf06aa0,0x8fd0f0};
  /** ski boots */ static final int[] BOOT={0x1b1f27,0xe4e6e8,0xb8302a,0x2a56a0,0x1b1f27,0xd9a22c,0x4a5058};
  final Skier[] who=new Skier[N]; final float[] y=new float[N]; World on; boolean open; /** those who dance down on the snow, as in Town.folk */ final ArrayList<float[]> yard=new ArrayList<float[]>();
  /** Snd.beat, smoothed so that nobody twitches when the sound card hands over its next piece */ float beat; double clock;

  /** the real terrace has its parties by day: with live weather from 11 to 6 and never in a storm, heavy snow or rain */
  boolean time(){ Wx w=a.wx; if(r.L.night>.9f||r.L.snow>.8f||r.L.rain>.6f) return false; if(!w.on()) return true; Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Europe/Prague")); c.setTimeInMillis(w.now()); int h=c.get(Calendar.HOUR_OF_DAY); return h>=11&&h<18&&w.v(8,740)<65; }
  void start(Hill h){ on=null; open=false; yard.clear(); if(!(h instanceof World)||r.town==null) return; World w=(World)h; if(w.pathD(MX,MZ)>420) return; on=w; open=time(); float g=w.y(X0,Z0); for(int i=0;i<N;i++){ int k=(int)AT[i][3]; float z=AT[i][1]; y[i]=k==YARD?w.y(wx(AT[i][0],z),wz(AT[i][0],z)):g+FLOOR+(k==DJ?STAGE:z<-9?.06f:0); if(open&&k==YARD) yard.add(new float[]{wx(AT[i][0],z),wz(AT[i][0],z),AT[i][2],0,0,0,y[i]}); } }

  // ---- the music as the dancers know it, in bars of four beats: see tools/party.py
  /** how much everybody gives: the breakdown is calm, then it builds up, and from bar 32 they go wild */
  static float heat(float bar){ float at=8*(float)Math.floor(bar/8), k=U.ss(0,.6f,bar-at); return k<1?U.mix(raw(at<.5f?63.9f:at-.1f),raw(bar),k):raw(bar); }
  static float raw(float bar){ return bar<8?.62f:bar<16?.75f:bar<24?.25f:bar<32?U.mix(.3f,.95f,(bar-24)/8):bar<48?1:U.mix(.8f,.6f,(bar-48)/16); }
  static int hash(int i,int k){ int n=i*374761393+k*668265263+91; n=(n^(n>>>13))*1274126177; return (n^(n>>>16))&0x7fffffff; }
  static final int GROOVE=0,SWAY=1,PUMP=2,STEP=3,CLAP=4,JUMP=5,TWIST=6,WAVE=7,GLASS=8,MIX=9,CALL=10;
  static final int[][] CALM={{SWAY,WAVE,GROOVE,WAVE},{SWAY,GROOVE,WAVE,SWAY}},BUILD={{CLAP,PUMP,CLAP,SWAY}},WILD={{JUMP,PUMP,JUMP,SWAY,CLAP},{JUMP,STEP,PUMP,TWIST,JUMP}},USUAL={{GROOVE,STEP,TWIST,PUMP,GROOVE,CLAP},{STEP,GROOVE,SWAY,TWIST,GROOVE,PUMP}};
  int move(int i,int phrase){ int k=(int)AT[i][3], h=hash(i,phrase); float bar=((phrase%16)+16)%16*4; if(k==SIP) return h%5==0&&bar>=32&&bar<48?PUMP:GLASS; if(k==DJ) return bar>=24&&bar<32?(h&1)==0?CALL:CLAP:bar>=32&&bar<40?CALL:h%5==0?PUMP:MIX; int[][] s=bar>=16&&bar<24?CALM:bar>=24&&bar<32?BUILD:bar>=32&&bar<48?WILD:USUAL; int[] q=s[i%s.length]; return q[h%q.length]; }

  // ---- one body: 0 knees bent, m; 1 weight to the right -1..1; 2 chest turned; 3 bent sideways; 4 leaning forward; 5,6 feet lifted; 7 off the ground; 8 hips turned; 9 head turned; 10 nod; then each hand: ahead, out, up from its shoulder
  static final int L=11,RH=14,D=17; final float[] m0=new float[D],m1=new float[D];
  static void hand(float[] d,int o,float ahead,float out,float up){ d[o]=ahead; d[o+1]=out; d[o+2]=up; }
  /** the move at beat b, done with the strength e; lf: a left-handed one */
  static void pose(int mv,float b,float e,boolean lf,float[] d){ Arrays.fill(d,0); float w=U.sin(U.PI*b), hit=.5f+.5f*U.cos(2*U.PI*b); hit*=hit; float w2=U.sin(U.PI*b*.5f), s=lf?-1:1; int A=lf?L:RH,B=lf?RH:L; d[10]=.24f*hit*e;
    switch(mv){
      case GROOVE: d[0]=.02f+.095f*hit*e; d[1]=.95f*w; d[2]=.42f*w*e*s; d[3]=-.13f*w*e; d[4]=.05f+.05f*hit; d[9]=.25f*w2; hand(d,L,.30f+.14f*w*e,.08f,-.16f+.17f*w*e); hand(d,RH,.30f-.14f*w*e,.08f,-.16f-.17f*w*e); break;
      case SWAY: d[0]=.015f+.055f*hit; d[1]=1.15f*w2; d[3]=-.22f*w2; d[2]=.16f*w2; hand(d,L,.10f,.16f-.28f*w2,.46f-.06f*w2); hand(d,RH,.10f,.16f+.28f*w2,.46f+.06f*w2); d[9]=-.15f*w2; break;
      case PUMP: d[0]=.015f+.085f*hit*e; d[1]=.45f*s+.35f*w; d[2]=-.20f*s+.14f*w; d[3]=.05f*s-.06f*w; hand(d,A,.20f+.08f*hit,.06f,.52f-.38f*hit*e); hand(d,B,.24f+.06f*w,.10f,-.28f+.10f*hit); d[10]+=.06f*hit; break;
      case STEP: { d[1]=1.35f*w; d[0]=.02f+.065f*hit; d[5]=.11f*Math.max(0,w*1.3f-.3f); d[6]=.11f*Math.max(0,-w*1.3f-.3f); d[2]=-.42f*w; d[3]=-.10f*w; hand(d,L,.24f-.26f*w,.10f,-.20f+.10f*hit); hand(d,RH,.24f+.26f*w,.10f,-.20f+.10f*hit); d[9]=.2f*w; break; }
      case CLAP: { float c=Math.abs(U.sin(U.PI*b*.5f)); c=1-c*c; /* together on every second beat */ c=(float)Math.pow(1-c,2.2); float o=U.mix(.30f,-.155f,c); d[0]=.02f+.08f*hit*e; d[1]=.55f*w; d[3]=-.06f*w; hand(d,L,.20f,o,.34f+.10f*c); hand(d,RH,.20f,o,.34f+.10f*c); break; }
      case JUMP: { float q=b-(float)Math.floor(b), up=4*q*(1-q); d[7]=.20f*e*Math.max(0,up-.25f)/.75f; d[0]=.015f+.12f*(float)Math.pow(1-up,2.2); d[1]=.1f*w2; d[2]=.16f*w2; hand(d,L,.14f,.12f,.48f-.30f*(1-up)); hand(d,RH,.14f,.12f,.50f-.30f*(1-up)); break; }
      case TWIST: d[0]=.085f+.05f*hit; d[8]=.55f*w*e; d[2]=-.66f*w*e; d[4]=.07f; d[1]=.45f*w2; hand(d,L,.28f+.08f*w,.12f+.08f*w,-.12f+.08f*hit); hand(d,RH,.28f-.08f*w,.12f-.08f*w,-.12f+.08f*hit); break;
      case WAVE: { float g=U.sin(U.PI*b*.25f); d[0]=.01f+.03f*hit; d[1]=1.0f*g; d[3]=-.18f*g; hand(d,A,.12f,.10f+.34f*g*s,.50f-.09f*g*g); hand(d,B,.20f,-.02f,-.34f); d[9]=.3f*g; d[10]=-.10f; break; }
      case GLASS: { float g=U.ss(.55f,.95f,U.sin(b*.19f)); d[0]=.01f+.035f*hit; d[1]=.45f*s+.4f*w2; d[2]=.13f*w2; d[3]=-.05f*w2; hand(d,A,U.mix(.30f,.20f,g),U.mix(-.02f,-.10f,g),U.mix(-.22f,.06f,g)); hand(d,B,.10f,.10f,-.46f); d[9]=.35f*U.sin(b*.11f); d[10]-=.16f*g; break; }
      case MIX: { float t=U.sin(b*.37f); d[0]=.02f+.060f*hit; d[1]=.3f*U.sin(b*.21f); d[4]=.16f; d[2]=.14f*t; hand(d,L,.40f,.10f+.05f*U.sin(b*.9f),-.33f+.02f*hit); hand(d,RH,.42f,U.mix(-.12f,.10f,.5f+.5f*t),-.33f); d[10]=.20f*hit+.14f; d[9]=.3f*t; break; }
      case CALL: { float g=.5f+.5f*U.sin(U.PI*b*.125f); d[0]=.02f+.05f*hit*e; d[1]=.2f*w; hand(d,L,.18f,.22f,.34f+.12f*hit); hand(d,RH,.18f,.22f,.34f+.12f*hit); float k=U.ss(.55f,.20f,g); d[B]=U.mix(d[B],.40f,k); d[B+1]=U.mix(d[B+1],.10f,k); d[B+2]=U.mix(d[B+2],-.33f,k); d[4]=.08f*k; break; } } }

  // ---- heads without helmets
  static final int HEADS=8; static final Geo[] headG=new Geo[HEADS]; final R.L8[] headL=new R.L8[HEADS]; static Geo cupG,barG; final R.L8 cupL=new R.L8(); final R.L8[] barL=new R.L8[4]; static final int[] LED={0xff2f6e,0xffb21e,0x29d3ff,0x8a5bff}; static final Geo[] ledG=new Geo[4]; { for(int i=0;i<HEADS;i++) headL[i]=new R.L8(); for(int i=0;i<4;i++) barL[i]=new R.L8(); }
  static V p(float x,float y,float z){ return new V(x,y,z); }
  /** part of a ball with the radii rx,ry,rz about c, from the height f0 to f1 (-1 bottom, 1 top) */
  static void ball(Geo g,float cx,float cy,float cz,float rx,float ry,float rz,float f0,float f1,int nu,int nv){ float a0=(float)Math.asin(f0),a1=(float)Math.asin(f1); for(int j=0;j<nv;j++) for(int i=0;i<nu;i++){ V[] q=new V[4],m=new V[4]; for(int k=0;k<4;k++){ float u=6.2832f*(i+(k==1||k==2?1:0))/nu,t=U.mix(a0,a1,(j+(k>1?1:0))/(float)nv); float x=U.sin(u)*U.cos(t),yy=U.sin(t),z=U.cos(u)*U.cos(t); q[k]=p(cx+x*rx,cy+yy*ry,cz+z*rz); m[k]=V.t(x/rx,yy/ry,z/rz).nrm().keep(); } int[] o={0,1,2,0,2,3}; for(int k:o) g.tv(q[k],m[k],g.col); } }
  /** a head looking along +z with its middle at the origin */
  static Geo head(int i){ Geo g=new Geo(); int[] skin={0xe0ae90,0xd9a688,0xe6b898,0xcf9a7a},hair={0x2c2019,0x6a4a2c,0xc49a58,0x3a2a1e,0x8a5a34,0x1e1a18}; g.c(skin[i%4]); ball(g,0,0,0,.078f,.108f,.095f,-1,1,14,9); ball(g,0,-.055f,.02f,.060f,.060f,.068f,-1,.6f,12,6); g.rod(p(0,-.19f,-.012f),p(0,-.05f,-.005f),.058f,.052f,10); ball(g,0,-.018f,.094f,.013f,.021f,.017f,-1,1,6,4); for(int s=-1;s<=1;s+=2) ball(g,s*.079f,-.008f,-.005f,.012f,.026f,.018f,-1,1,6,4); g.c(0xa8564e); g.box(0,-.062f,.0865f,.019f,.0045f,.006f);
    int hc=hair[(i*5+1)%6], kind=i%4; boolean lng=i==1||i==2||i==5||i==7; g.c(hc); ball(g,0,.014f,-.014f,.087f,.108f,.096f,kind==3?-.15f:.05f,1,14,6); if(lng){ ball(g,0,-.06f,-.045f,.088f,.15f,.062f,-1,.8f,14,8); } else ball(g,0,-.02f,-.035f,.083f,.075f,.072f,-1,.7f,12,5);
    if(kind==0||i==7){ /* knitted hat with a bobble */ int c=new int[]{0xd63a30,0x2f73c8,0xf0b21e,0xe9ecef}[i/2%4]; g.c(c); ball(g,0,.028f,-.010f,.096f,.118f,.106f,.08f,1,16,7); g.c(0xf2f2ee); g.rod(p(0,.028f,-.010f),p(0,.066f,-.012f),.108f,.104f,16); ball(g,0,.165f,-.012f,.036f,.034f,.036f,-1,1,10,6); } else if(kind==1){ /* fur headband */ g.c(i==1?0xf0ebe2:0xd9c6a8); g.rod(p(0,.012f,-.008f),p(0,.068f,-.016f),.107f,.101f,16); } else if(kind==2){ /* headphones-free, hair up in a knot */ ball(g,0,.115f,-.065f,.042f,.040f,.042f,-1,1,10,6); } else { /* cap */ g.c(0x22262d); ball(g,0,.030f,-.008f,.092f,.100f,.103f,.05f,1,14,6); g.box(0,.040f,.118f,.060f,.006f,.045f); }
    if(i!=3&&i!=6){ g.c(0x14171b); ball(g,-.034f,.018f,.078f,.031f,.025f,.022f,-1,1,10,6); ball(g,.034f,.018f,.078f,.031f,.025f,.022f,-1,1,10,6); g.box(0,.026f,.094f,.012f,.004f,.004f); for(int s=-1;s<=1;s+=2) g.rod(p(s*.062f,.024f,.072f),p(s*.082f,.012f,-.01f),.004f,.004f,5); } else { g.c(0x2a2522); for(int s=-1;s<=1;s+=2) ball(g,s*.031f,.014f,.082f,.010f,.007f,.008f,-1,1,8,4); g.c(hc); for(int s=-1;s<=1;s+=2) g.box(s*.032f,.034f,.088f,.016f,.0035f,.006f); } return g.done(); }
  /** the dark spot under a boot that stands on the floor */ static Geo spot; final R.L8 spotL=new R.L8(); static Geo spot(){ Geo g=new Geo(); int N=18; V up=new V(0,1,0); for(int ring=0;ring<2;ring++) for(int i=0;i<N;i++){ float a=6.2832f*i/N,b=6.2832f*(i+1)/N; float r0=ring==0?0:.5f,r1=ring==0?.5f:1; int c0=ring==0?0xff000000:0xd8000000,c1=ring==0?0xd8000000:0; V A=p(U.sin(a)*.19f*r0,0,U.cos(a)*.30f*r0),B=p(U.sin(a)*.19f*r1,0,U.cos(a)*.30f*r1),C=p(U.sin(b)*.19f*r1,0,U.cos(b)*.30f*r1),D=p(U.sin(b)*.19f*r0,0,U.cos(b)*.30f*r0); g.tv(A,up,c0); g.tv(B,up,c1); g.tv(C,up,c1); g.tv(A,up,c0); g.tv(C,up,c1); g.tv(D,up,c0); } return g.done(); }
  /** big headphones for the DJ */ static Geo phones; static Geo phones(){ Geo g=new Geo().c(0x15181c); V q=null; for(int i=0;i<=10;i++){ float u=U.PI*i/10; V e=p(U.cos(u)*.112f,.005f+U.sin(u)*.152f,-.012f); if(q!=null) g.rod(q,e,.011f,.011f,6); q=e; } for(int s=-1;s<=1;s+=2){ g.c(0x15181c); g.rod(p(s*.086f,-.006f,-.008f),p(s*.122f,-.006f,-.008f),.044f,.040f,12); g.c(0xe0a52c); g.rod(p(s*.122f,-.006f,-.008f),p(s*.126f,-.006f,-.008f),.026f,.026f,12); } return g.done(); } final R.L8 phL=new R.L8();
  static Geo cup(){ Geo g=new Geo().c(0xe9a63a); g.rod(p(0,-.03f,0),p(0,.055f,0),.027f,.034f,10); g.c(0xfbf6ea); g.rod(p(0,.055f,0),p(0,.075f,0),.035f,.034f,10); g.c(0xdfe6ea); g.rod(p(0,-.045f,0),p(0,-.03f,0),.030f,.030f,10); return g.done(); }
  static Geo led(int c){ return new Geo().c(c).box(0,.5f,0,.050f,.5f,.012f).done(); }

  /** moves the beat on; the sound says where the music is */
  void tick(float dt){ if(!open) return; clock+=dt*Snd.BPM/60.; double s=a.snd.beat(); if(s>=0){ double len=Snd.BEATS,e=s-clock%len; if(e>len/2)e-=len; if(e<-len/2)e+=len; if(Math.abs(e)>1) clock+=e; else clock+=e*Math.min(1,dt*2); } beat=(float)(clock%(Snd.BEATS*8.)); }
  final V q0=new V();
  /** the party people come out: near ones as whole figures. Called by R.moveFolk */
  void cast(ArrayList<Skier> c){ for(R.L8 l:headL) l.n=0; for(R.L8 l:barL) l.n=0; cupL.n=phL.n=0; if(a.mode!=App.BAR) spotL.n=0; if(!open) return; V e=r.eye; float fx=MX-e.x,fz=MZ-e.z,d=(float)Math.hypot(fx,fz), far=r.detail==2?300:r.detail==1?190:110; if(d>far) return; bars(); int max=d<far*.35f?r.detail==2?N:r.detail==1?16:10:r.detail==2?18:r.detail==1?12:8, n=0;
    for(int i=0;i<N&&n<max;i++){ float x=wx(AT[i][0],AT[i][1]),z=wz(AT[i][0],AT[i][1]); if(!r.vis(x,y[i]+1,z,1.3f)) continue; if(a.mode==App.BAR&&(x-e.x)*(x-e.x)+(z-e.z)*(z-e.z)<1.1f) continue; /* nobody right in front of the eyes */ n++; c.add(body(i,x,z)); } }
  Skier body(int i,float x,float z){ Skier s=who[i]; int h=hash(i,7); boolean dj=AT[i][3]==DJ; if(s==null){ s=who[i]=new Skier(0); s.lo=true; s.party=true; int c=COAT[(i*5+2)%COAT.length]; if(dj) s.kit(new int[]{0x1d2026,0x1d2026,0x23272f,0xe0a52c,0x1b1f27,0x1b1f27}); else s.kit(new int[]{c,(h&1)==0?c:COAT[(h>>3)%COAT.length],(h&6)==0?COAT[(h>>5)%COAT.length]:(h&2)==0?0x20242c:0x2b3a55,0xe9ecef,BOOT[(h>>9)%BOOT.length],(h&16)==0?0x1b1f27:c}); }
    // everybody is a little early or late, and dances harder or softer
    float b=beat+((h>>4)%100/100f-.5f)*.16f, ph=b/16; int k=(int)Math.floor(ph); float in=b-k*16, e=heat(b/4%64)*(.72f+.5f*((h>>11)%100)/100f); boolean lf=(h>>2&1)==0; int per=(int)(Snd.BEATS*8/16); int mv=move(i,k%per),pv=move(i,(k+per-1)%per); pose(mv,b,e,lf,m1); if(in<2){ pose(pv,b,e,lf,m0); float w=U.ss(0,2,in); for(int j=0;j<D;j++) m1[j]=U.mix(m0[j],m1[j],w); }
    float[] d=m1; Ride q=s.r; float t=a.time, face=AT[i][2]+(dj?0:.30f*U.sin(t*.13f+i*1.7f)+.18f*U.sin(t*.31f+i)), wx=dj?0:.10f*U.sin(t*.17f+i*2.1f), wz=dj?0:.07f*U.sin(t*.21f+i*1.3f); // they drift a little on their spot
    place(s,x+wx,y[i],z+wz,face,d,.155f+.02f*(h%3)); boolean helmet=!dj&&hash(i,3)%5==0; V c=bare(s,d,helmet,y[i]); if(!helmet){ float turn=(float)Math.atan2(look.x,look.z); headL[dj?3:hash(i,5)%HEADS].put(c.x,c.y,c.z,1,turn,1); if(dj) phL.put(c.x,c.y,c.z,1,turn,1); }
    if(AT[i][3]==SIP){ V g=s.b.hand[(h>>2&1)==0?0:1].mad(s.b.fwd,.03f).mad(V.t(0,1,0),.03f); cupL.put(g.x,g.y,g.z,1,0,1); } return s; }
  /** puts a body into a move */
  void place(Skier s,float x,float y,float z,float face,float[] d,float width){ Ride q=s.r; float yaw=U.PI-13*U.DEG-face+d[8]; q.pos.set(x,y+d[7]-Body.BIND,z); /* they stand on their boots, not on a binding */ q.n.set(0,1,0); q.yaw=q.travel=yaw; q.h=.905f-d[0]; q.wR=.5f+.42f*d[1]; q.twist=d[2]+d[8]*.5f; q.ang=d[3]; q.pitch=.05f+d[4]; q.liftL=d[5]; q.liftR=d[6]; q.width=width; q.wedge=-.16f; q.lead=q.fa=q.lean=q.edgeL=q.edgeR=q.tuck=q.plantL=q.plantR=q.pole=q.skate=q.fall=q.bend=q.roll=q.flip=q.spin=q.back=0; q.loose[5]=q.loose[11]=0; q.stiff=q.arms=0; q.headYaw=0; q.air=1; q.onSnow=false; s.solve(); arms(s,d); }
  /** hands go where the move wants them, measured from the shoulders */
  void arms(Skier s,float[] d){ Body b=s.b; V f=b.cZ.mul(-1).keep(),rt=b.cX.keep(),up=b.cY.lerp(V.t(0,1,0),.5f).nrm().keep(); for(int k=0;k<2;k++){ float sg=k==0?-1:1; int o=k==0?L:RH; V S=b.sh[k].mul(1); V t=S.mad(f,d[o]).mad(rt,sg*d[o+1]).mad(up,d[o+2]); float hi=U.ss(-.1f,.3f,d[o+2]); V hint=rt.mul(sg*U.mix(.75f,1f,hi)).mad(up,U.mix(-1f,-.35f,hi)).mad(f,U.mix(-.35f,.25f,hi)).nrm(); b.reach(k,S,t,hint); b.stick(k,up.mul(-1)); } }
  final V look=new V();
  /** no skis and poles here; the head nods, and without a helmet it is left out for one of our own. Gives the middle of the head */
  V bare(Skier s,float[] d,boolean helmet,float floor){ Body b=s.b; for(int k=0;k<2;k++){ V q=b.ankle[k].mad(b.skiF[k],.075f); float up=Math.max(0,b.ankle[k].y-.13f-floor); spotL.put(q.x,floor+.012f,q.z,1+1.2f*up,(float)Math.atan2(b.skiF[k].x,b.skiF[k].z),1); spotL.a[spotL.n-2]=U.ss(0,.16f,up); } float[] m=b.skin; for(int k=16;k<20;k++){ int o=k*16; Arrays.fill(m,o,o+12,0); m[o+12]=b.pelvis.x; m[o+13]=b.pelvis.y; m[o+14]=b.pelvis.z; } small(m,6,b.wrist[0]); small(m,9,b.wrist[1]);
    V up=V.t(0,1,0).keep(),l=b.fwd.rot(up,-d[9]-d[2]*.6f).mad(up,-d[10]).nrm().keep(), hu=Body.ortho(up.lerp(b.cY,.4f),l).keep(), hx=l.cross(hu).keep(); look.set(l); b.bone(3,hx,hu,l.mul(-1),b.neck,0,1.54f,0); b.head.set(b.neck.mad(hu,.155f)); if(!helmet){ int o=48; Arrays.fill(m,o,o+12,0); m[o+12]=b.neck.x; m[o+13]=b.neck.y; m[o+14]=b.neck.z; } return b.neck.mad(hu,.145f).mad(l,.02f); }
  /** thinner gloves than for skiing */
  static void small(float[] m,int b,V c){ int o=b*16; for(int k=0;k<3;k++) m[o+12+k]=(k==0?c.x:k==1?c.y:c.z)+(m[o+12+k]-(k==0?c.x:k==1?c.y:c.z))*.72f; for(int k=0;k<12;k++) m[o+k]*=.72f; }
  // ---- you at the party: your skier dances in the middle, each tap is a new move
  static final int[] MINE={PUMP,JUMP,CLAP,TWIST,SWAY,STEP}; int mine,was; float since; static final float UX=28.7f,UZ=1.35f;
  void join(){ mine=0; was=GROOVE; since=9; }
  void tap(){ was=MINE[mine]; mine=(mine+1)%MINE.length; since=0; }
  void me(Skier s,float dt){ spotL.n=0; since+=dt*Snd.BPM/60f; pose(MINE[mine],beat,1,false,m1); if(since<1){ pose(was,beat,1,false,m0); float w=U.ss(0,1,since); for(int j=0;j<D;j++) m1[j]=U.mix(m0[j],m1[j],w); } place(s,wx(UX,UZ),y[1],wz(UX,UZ),U.PI-.2f,m1,.14f); bare(s,m1,true,y[1]); }
  /** the lamps on the front of the desk dance with the music */
  void bars(){ float h=heat(beat/4%64), f=beat-(float)Math.floor(beat), kick=(float)Math.exp(-5*f); int n=24; for(int i=0;i<n;i++){ float u=(i+.5f)/n, v=.16f+h*(.55f*kick*(1-.6f*Math.abs(2*u-1))+.35f*Math.abs(U.sin(beat*1.7f+i*2.3f)*U.sin(beat*2.9f+i*1.1f))); float x=28.2f-1.42f+2.84f*u, z=.045f; barL[i*4/n].put(wx(x,z),y[0]+.06f,wz(x,z),1,13*U.DEG,U.c01(v)*.84f); } }
  /** heads, cups and lamps, drawn with the other small things */
  void draw(float max){ if(!open) return; for(int i=0;i<HEADS;i++) if(headL[i].n>0){ if(headG[i]==null) headG[i]=head(i); r.chairs(headG[i],headL[i],max); } if(phL.n>0){ if(phones==null) phones=phones(); r.chairs(phones,phL,max); } if(cupL.n>0){ if(cupG==null) cupG=cup(); r.chairs(cupG,cupL,Math.min(max,60)); } for(int i=0;i<4;i++) if(barL[i].n>0){ if(ledG[i]==null) ledG[i]=led(LED[i]); r.chairs(ledG[i],barL[i],max); } }
  /** the spots under the boots: seen only, they throw no shadow themselves */
  void spots(Sh sh){ if(!open||spotL.n==0) return; if(spot==null) spot=spot(); Gx.enable(G.BLEND); Gx.blendFuncSeparate(G.SRC_ALPHA,G.ONE_MINUS_SRC_ALPHA,G.ZERO,G.ONE); Gx.depthMask(false); sh.f("uBlob",1); r.chairs(spot,spotL,45); sh.f("uBlob",0); Gx.depthMask(true); Gx.disable(G.BLEND); }
  /** how loud and how clear the music is here. From up the slope only the bass comes through */
  void hear(boolean out){ Snd s=a.snd; if(!open||!out||!a.music){ s.party=0; return; } V e=r.eye; float dx=MX-e.x,dy=y[0]+1-e.y,dz=MZ-e.z,d=(float)Math.sqrt(dx*dx+dy*dy+dz*dz); s.party=d>700?0:(float)(1/(1+Math.pow(d/42,1.55)))*U.ss(700,350,d); s.partyOpen=(float)Math.exp(-Math.max(0,d-18)/62); float side=(dx*r.cr.x+dz*r.cr.z)/Math.max(1,(float)Math.hypot(dx,dz)); s.partySide=side*U.ss(4,20,d); }
}
