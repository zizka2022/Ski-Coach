package ski;
import java.nio.*; import java.util.*;
/** Plays the game's sound from field recordings (assets/sound.bin, cut by tools/sounds.py). Nothing is ever sped up or slowed down with the skier:
    each kind of snow and wind has several real pieces, and only how loud each kind is changes. Pieces follow one another in random order with soft joins. */
public final class Snd {
  public static final int SR=44100; static final float D=1f/SR;
  /** set by the game: how strong each thing is (0..1), and which side the working ski is on (-1..1) */
  public volatile float wind,carve,skid,vol=1,speed,side,lift,crowd; public volatile boolean ready;
  /** how far the player's ski is bent, 0..1: the edge bites louder and closer */ public volatile float bend;
  /** how likely each bird of Birds is to call here and now */ public volatile float[] birds=Birds.NONE;
  static final int SLOW=0,FAST=1,CARVE=2,SKID=3,BREEZE=4,GALE=5,LIFT=6,TOWER=7,PEOPLE=8,HIT=9,STEP=10,BIRD=11,GROUPS=BIRD+Birds.N; short[][][] rec;
  static final int[] ST={7,8,9,10,11,12,13,14,16,17,19,21,23,25,28,31,34,37,41,45,50,55,60,66,73,80,88,97,107,118,130,143,157,173,190,209,230,253,279,307,337,371,408,449,494,544,598,658,724,796,876,963,1060,1166,1282,1411,1552,1707,1878,2066,2272,2499,2749,3024,3327,3660,4026,4428,4871,5358,5894,6484,7132,7845,8630,9493,10442,11487,12635,13899,15289,16818,18500,20350,22385,24623,27086,29794,32767}, IX={-1,-1,-1,-1,2,4,6,8};
  /** unpacks the recordings; takes a moment, so it runs beside the start of the game */
  public void load(){ ByteBuffer b=Res.buf("sound.bin"); b.order(ByteOrder.BIG_ENDIAN); int n=b.getInt(); ArrayList<ArrayList<short[]>> g=new ArrayList<ArrayList<short[]>>(); for(int i=0;i<GROUPS;i++) g.add(new ArrayList<short[]>()); for(int q=0;q<n;q++){ int k=b.getInt(),len=b.getInt(); if(len<0){ short[] w=new short[-len]; for(int i=0;i<w.length;i++) w[i]=b.getShort(); g.get(k).add(w); continue; } short[] o=new short[len]; int p=0,x=0,c=0; for(int i=0;i<len;i++){ if((i&1)==0) c=b.get()&255; int v=(i&1)==0?c&15:c>>4, s=ST[x], d=s>>3; if((v&4)!=0) d+=s; if((v&2)!=0) d+=s>>1; if((v&1)!=0) d+=s>>2; p+=(v&8)!=0?-d:d; if(p>32767)p=32767; if(p<-32768)p=-32768; x+=IX[v&7]; if(x<0)x=0; if(x>88)x=88; o[i]=(short)p; } g.get(k).add(o); }
    short[][][] r=new short[GROUPS][][]; for(int i=0;i<GROUPS;i++) r[i]=g.get(i).toArray(new short[0][]); rec=r; ready=true; }
  // ---- the DJ's music on the terrace in Svaty Petr (assets/party.bin, made by tools/party.py), unpacked as it plays
  public static final int BPM=138,BEATS=256; /** set by the game: how loud it is here, 0..1, how clear (0: only the bass gets through), and which side it comes from */ public volatile float party,partyOpen,partySide; byte[] tune; int tuneN,tuneHz,tp,tv,tx; float tf,t0,t1,gt,go,gq,f1,f2,f3,h1,h2; final float[] far=new float[9000]; int fp; volatile double tuneAt=-1; volatile boolean askTune;
  /** the beat that can be heard now, or -1 */ public double beat(){ return party>.0005f&&vol>0&&tune!=null&&tuneAt>=0?tuneAt*BPM/60/tuneHz:-1; }
  void loadTune(){ if(askTune) return; askTune=true; Thread t=new Thread(new Runnable(){public void run(){ try{ byte[] b=Res.bytes("party.bin"); ByteBuffer h=ByteBuffer.wrap(b); tuneHz=h.getInt(); tuneN=h.getInt(); tune=b; }catch(Throwable e){} }},"music"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start(); }
  float note(){ tf+=tuneHz*D; while(tf>=1){ tf-=1; t0=t1; if(tp>=tuneN){ tp=0;tv=0;tx=0; } int c=tune[12+(tp>>1)]&255, v=(tp&1)==0?c&15:c>>4, s=ST[tx], d=s>>3; if((v&4)!=0) d+=s; if((v&2)!=0) d+=s>>1; if((v&1)!=0) d+=s>>2; tv+=(v&8)!=0?-d:d; if(tv>32767)tv=32767; if(tv<-32768)tv=-32768; tx+=IX[v&7]; if(tx<0)tx=0; if(tx>88)tx=88; t1=tv/32768f; tp++; } return t0+(t1-t0)*tf; }
  final Random rnd=new Random();
  /** an endless sound made of one kind of recording */
  final class Bed{ final int g; final float tMin,tMax,fade; short[] a,b; int pa,pb,left; float x=1; int last=-1; Bed(int g,float tMin,float tMax,float fade){this.g=g;this.tMin=tMin;this.tMax=tMax;this.fade=fade;}
    void pick(){ short[][] q=rec[g]; int i=rnd.nextInt(q.length); if(i==last&&q.length>1) i=(i+1+rnd.nextInt(q.length-1))%q.length; last=i; int need=(int)((tMin+(tMax-tMin)*rnd.nextFloat())*SR), f=(int)(fade*SR); a=b;pa=pb; b=q[i]; need=Math.min(need,b.length-2*f-1); left=need+f; pb=rnd.nextInt(Math.max(1,b.length-need-2*f)); x=0; }
    float next(){ if(b==null){ pick(); a=null; x=1; } else if(--left<=0) pick(); float v=b[pb]; if(pb<b.length-1) pb++; if(x<1){ x+=D/fade; if(x>1)x=1; float s=(float)Math.sqrt(x), c=(float)Math.sqrt(1-x); v*=s; if(a!=null){ v+=a[pa]*c; if(pa<a.length-1) pa++; } } return v/32768f; } }
  final Bed slow=new Bed(SLOW,.8f,1.5f,.30f),fast=new Bed(FAST,.8f,1.5f,.30f),edge=new Bed(CARVE,.6f,1.4f,.25f),brake=new Bed(SKID,.5f,1.3f,.20f),brL=new Bed(BREEZE,2.5f,4.2f,.6f),brR=new Bed(BREEZE,2.5f,4.2f,.6f),gaL=new Bed(GALE,2.2f,4.2f,.5f),gaR=new Bed(GALE,2.2f,4.2f,.5f),mot=new Bed(LIFT,3,5,.9f),folk=new Bed(PEOPLE,3,5.5f,.9f);
  float el,kl; float bt=5; float gb,gw,gc,gs,gv,gp,gl,gm,towT=4,pc=1,pb=1,ps=1,pcT=1,pbT=1; int sl;
  static final int MV=12; final short[][] shot=new short[MV][]; final int[] pos=new int[MV],wait=new int[MV]; final float[] amp=new float[MV],pan=new float[MV],lp=new float[MV],cut=new float[MV];
  public static final int GATE=1,MISS=2,LAND=3,FALL=4,CLICK=5,BEEP=6,GO=7,GOOD=8,WIN=9,POLE=10,SPRING=11,DULL=12,CHATTER=13,RIPE=14;
  void one(int g,float a,float p,float delay,float c){ if(rec==null||rec[g].length==0) return; int b=0; for(int i=0;i<MV;i++){ if(shot[i]==null){b=i;break;} if(pos[i]>pos[b]) b=i; } shot[b]=rec[g][rnd.nextInt(rec[g].length)]; pos[b]=0; wait[b]=(int)(delay*SR); env[b]=0; last=b; amp[b]=a*(.88f+.24f*rnd.nextFloat()); pan[b]=p; lp[b]=0; cut[b]=c; }
  final int[] env=new int[MV],end=new int[MV];
  /** a throw of snow: a piece of a real skidding ski that starts at once and dies away */
  public synchronized void swish(float a,float p,float len){ if(rec==null||rec[SKID].length==0) return; one(SKID,a,p,0,1); for(int b=0;b<MV;b++) if(shot[b]!=null&&pos[b]==0&&env[b]==0&&amp[b]>0&&last==b){ int n=(int)(len*3*SR); pos[b]=rnd.nextInt(Math.max(1,shot[b].length-n-1)); env[b]=(int)(len*SR); end[b]=Math.min(shot[b].length,pos[b]+n); start[b]=pos[b]; } } final int[] start=new int[MV]; int last;
  /** short sounds: all are knocks and steps in snow, a duller one for a missed gate */
  public synchronized void play(int k,float a){ switch(k){
    case GATE: one(STEP,.34f*a,0,0,1); break; case MISS: one(HIT,.30f*a,0,0,.10f); break;
    case LAND: one(HIT,.80f*Math.min(1.2f,a),0,0,1); break;
    case FALL: one(HIT,1f*a,-.2f,0,1); one(HIT,.65f*a,.25f,.28f,.6f); one(HIT,.42f*a,-.1f,.70f,.45f); break;
    case CLICK: one(STEP,.12f*a,0,0,.5f); break; case BEEP: one(STEP,.42f*a,0,0,.6f); break; case GO: one(HIT,.40f*a,0,0,.6f); break;
    case GOOD: one(STEP,.40f*a,0,0,1); one(STEP,.40f*a,0,.13f,1); break;
    case WIN: one(STEP,.45f*a,-.3f,0,1); one(STEP,.45f*a,.3f,.14f,1); one(HIT,.45f*a,0,.34f,1); break;
    case SPRING: one(HIT,.50f*a,0,0,.32f); one(STEP,.30f*a,0,.01f,.8f); break; case DULL: one(STEP,.20f*a,0,0,.22f); break; case RIPE: one(STEP,.20f*a,0,0,1); break;
    case CHATTER: for(int i=0;i<5;i++) one(STEP,.42f*a*(1-.14f*i),(i&1)==0?-.3f:.3f,i*(.055f+.012f*rnd.nextFloat()),.7f); break;
    case POLE: one(STEP,.26f*a,rnd.nextBoolean()?.5f:-.5f,0,1); break; } }
  /** one bird calls from one side, near or far, a few times; then it is quiet again. No bird is heard over the noise of fast skiing */
  void bird(){ float[] f=birds; float sum=0; for(float v:f) sum+=v; bt=6+12*rnd.nextFloat()+8*rnd.nextFloat()/(.4f+sum); if(gv>7||sum<.03f||rnd.nextFloat()>.35f+sum) return; float q=rnd.nextFloat()*sum; int k=0; while(k<f.length-1&&(q-=f[k])>0) k++; if(f[k]<=0) return;
    boolean wide=k==Birds.RAVEN||k==Birds.OWL||k==Birds.DRUM; float far=rnd.nextFloat(), a=(wide?.15f:.17f)*(1-.65f*far)*(1-.6f*U.ss(2,7,gv)), side=rnd.nextFloat()*1.5f-.75f, t=0; int n=k==Birds.OWL||k==Birds.COAL_TIT?2+rnd.nextInt(3):k==Birds.DRUM?1+rnd.nextInt(2):1+rnd.nextInt(3); for(int i=0;i<n;i++){ one(BIRD+k,a,side,t,1-.45f*far); t+=k==Birds.DRUM?6+5*rnd.nextFloat():(k==Birds.RAVEN?2.2f:1.7f)+2*rnd.nextFloat(); } bt+=t; }
  void pace(){ float a=.0036f; gw+=(wind-gw)*a*1.5f;gc+=(Math.min(carve,1.25f)-gc)*a*6;gs+=(skid-gs)*a*7;gv+=(speed-gv)*a*3;gp+=(side-gp)*a*3;gl+=(lift-gl)*a;gb+=(bend-gb)*a*9;gm+=(crowd-gm)*a; if(tune!=null){ /* skiing is always heard over it */ gt+=(party*(1-.45f*U.c01(Math.max(gc,gs)))-gt)*a*1.6f; float q=U.cl(.022f+.98f*partyOpen*partyOpen,0,.92f); go+=(q-go)*a*2; gq+=(partySide-gq)*a*2; tuneAt=gt>.0004f?Math.max(0,tp-tuneHz*.06):-1; }if((bt-=64*D/2)<0) bird();
    float on=U.c01(gc*12); pc=on*(1-.75f*U.ss(5,13,gv))*U.ss(.2f,2.5f,gv)*.30f; pb=on*U.ss(3,12,gv)*(.30f+.028f*Math.min(gv,24))*(1-.45f*U.ss(.2f,.9f,Math.max(gc,gs))); }
  public synchronized void fill(short[] o,int n){ if(!ready){ Arrays.fill(o,0,n,(short)0); return; } for(int i=0;i<n;i+=2){ if((i&62)==0) pace(); float L=0,R=0;
      if(gw>.002f){ float k=gw*(1-.6f*gw)*.42f, h=gw*gw*1.05f; L+=brL.next()*k; R+=brR.next()*k; if(h>.004f){ L+=gaL.next()*h; R+=gaR.next()*h; } }
      float w=0; if(pc>.002f) w+=slow.next()*pc; if(pb>.002f) w+=fast.next()*pb; /* a cutting edge is a thin, fine hiss: its low part is taken out. A brushing ski is broad, deep and rough */ if(gc>.03f){ float e=edge.next(); el+=(e-el)*.22f; w+=(e-el)*Math.max(0,gc-.03f)*(.62f+.75f*gb); } if(gs>.004f){ float e=brake.next(); kl+=(e-kl)*.10f; w+=(e*.95f+kl*2.6f)*gs*1.05f; } if(w!=0){ float p=gp*.30f*Math.min(1,gc*2); L+=w*(1-Math.max(0,p)); R+=w*(1+Math.min(0,p)); }
      if(gl>.004f){ float m=mot.next()*gl*.42f; L+=m;R+=m; if((towT-=D)<0){ towT=9+9*rnd.nextFloat(); if(gl>.25f) one(TOWER,.75f*gl,rnd.nextFloat()-.5f,0,.8f); } }
      if(gm>.004f){ float m=folk.next()*gm*.36f; L+=m;R+=m*.9f; }
      if(gt>.0004f&&tune!=null){ float m=note(); f1+=(m-f1)*go; f2+=(f1-f2)*go; f3+=(f2-f3)*Math.min(1,go*1.6f); /* the walls and the wood answer */ /* small speakers leave the deepest notes out, so their overtones are added and the lowest part is held back */ float sq=f3*5/(1+Math.abs(f3*5)); h1+=(sq-h1)*.022f; h2+=(f3-h2)*.017f; float m3=(f3-h2*.45f)*(1+.5f*partyOpen)+(sq-h1)*(.30f-.20f*partyOpen); float e=far[fp]; far[fp]=m3+e*.28f; fp=fp+1==far.length?0:fp+1; float k=gt*.44f, dry=m3*k, wet=e*k*.24f; L+=dry*(1-.45f*Math.max(0,gq))+wet; R+=dry*(1+.45f*Math.min(0,gq))+wet*.8f; }
      for(int k=0;k<MV;k++) if(shot[k]!=null){ if(wait[k]>0){ wait[k]--; continue; } lp[k]+=(shot[k][pos[k]]/32768f-lp[k])*cut[k]; float v=lp[k]*amp[k]; if(env[k]>0){ float t=(pos[k]-start[k])/(float)env[k]; v*=Math.min(1,(pos[k]-start[k])/500f)*(float)Math.exp(-2.1f*t)*1.9f; if(pos[k]+1>=end[k]) pos[k]=shot[k].length-1; } L+=v*(1-Math.max(0,pan[k])); R+=v*(1+Math.min(0,pan[k])); if(++pos[k]>=shot[k].length) shot[k]=null; }
      L*=vol*1.5f;R*=vol*1.5f; L=L/(1+Math.abs(L)*.35f);R=R/(1+Math.abs(R)*.35f); o[i]=(short)(U.cl(L,-1,1)*32000);o[i+1]=(short)(U.cl(R,-1,1)*32000); } }
}
