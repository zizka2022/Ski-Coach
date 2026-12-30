package ski;
/** All sound is made here, sample by sample: wind, skis on snow, lifts, people, birds, gates and landings. */
public final class Snd {
  public static final int SR=44100; static final float D=1f/SR;
  /** set by the game: how strong each thing is (0..1), and which side the working ski is on (-1..1) */
  public volatile float wind,carve,skid,vol=1,speed,side,lift,crowd,birds;
  float gw,gc,gs,gv,gp,gl,gm,gb; long rng=88172645463325252L; float t0;
  static final int MV=12; final int[] type=new int[MV]; final float[] t=new float[MV],amp=new float[MV],pit=new float[MV]; float th,tl;
  public static final int GATE=1,MISS=2,LAND=3,FALL=4,CLICK=5,BEEP=6,GO=7,GOOD=8,WIN=9,POLE=10;
  float ns(){ rng^=rng<<13;rng^=rng>>>7;rng^=rng<<17; return (rng&0xffffff)/8388608f-1; }
  public synchronized void play(int k,float a){ int b=0; for(int i=0;i<MV;i++){ if(type[i]==0){b=i;break;} if(t[i]>t[b])b=i; } type[b]=k;t[b]=0;amp[b]=a;pit[b]=1+ns()*.04f; }
  static float s(float x){return (float)Math.sin(x*6.2831853f);} static float e(float x){return (float)Math.exp(x);}
  float bell(float t,float f,float d){ return (s(f*t)+.45f*s(f*2.01f*t)*e(-t*6)+.2f*s(f*3.98f*t)*e(-t*12))*e(-t*d)*Math.min(1,t*220); }
  /** a band of sound around one pitch */
  static final class Band{ float lo,bp; float run(float x,float f,float q){ lo+=f*bp; float hi=x-lo-q*bp; bp+=f*hi; return bp; } }
  static float fr(float hz){ return 2*(float)Math.sin(Math.PI*Math.min(hz,7000)/SR); }
  final Band wL=new Band(),wR=new Band(),wH=new Band(),gH=new Band(),cL=new Band(),cT=new Band(),sB=new Band(),sH=new Band(),lB=new Band();
  float rumL,rumR,g1,g2,rib,chat=1,chatTo=1,ls; int chatN,slow; float fWL,fWR,fWH,fC,fT,fS,gustL=1,gustR=1,ribD; 
  // people talking somewhere near: a few voices whose words can't be made out
  static final int NV=5; final float[] vPh=new float[NV],vF=new float[NV],vE=new float[NV],vTo=new float[NV],vPan={-.7f,.5f,-.1f,.85f,-.35f}; final int[] vN=new int[NV]; final Band[] vA=new Band[NV],vB=new Band[NV]; final float[] f1=new float[NV],f2=new float[NV],vBase={112,196,128,224,98}; { for(int i=0;i<NV;i++){vA[i]=new Band();vB[i]=new Band();vF[i]=vBase[i];f1[i]=.06f;f2[i]=.16f;} }
  // birds: short whistles in little groups
  float bT=2,bW=9,bF=5200,bPan; int bK;
  // the clatter of a chair over the wheels of a tower
  float kT=9,kW=3,kPan; float hum;
  // a little echo off the trees and the hill
  final float[] echo=new float[1<<14]; int ei; float eLp;
  void pace(){ // every 32 samples: things that change slowly
    float a=.0009f*4; gw+=(wind-gw)*a*1.2f;gc+=(carve-gc)*a*5;gs+=(skid-gs)*a*6;gv+=(speed-gv)*a*2;gp+=(side-gp)*a*3;gl+=(lift-gl)*a;gm+=(crowd-gm)*a;gb+=(birds-gb)*a; float dt=32*D; t0+=dt; if(t0>4000) t0-=4000;
    gustL=.72f+.28f*U.sin(t0*.9f)+.20f*U.sin(t0*2.3f+1)+.10f*U.sin(t0*5.7f); gustR=.72f+.28f*U.sin(t0*.8f+.7f)+.20f*U.sin(t0*2.1f+2.4f)+.10f*U.sin(t0*6.1f+1);
    fWL=fr(190+620*gw*(.7f+.4f*gustL)); fWR=fr(205+600*gw*(.7f+.4f*gustR)); fWH=fr(1400+1800*gw); fC=fr(700+900*gc); fT=fr(1800+2000*Math.min(1,gv/22)); fS=fr(900+700*gs); ribD=Math.min(.45f,gv/.046f*D);
    if((slow++&31)==0&&gs>.02f){ chatTo=.55f+.75f*Math.abs(ns()); } chat+=(chatTo-chat)*.10f;
    if(gm>.004f) for(int i=0;i<NV;i++){ if(--vN[i]<=0){ boolean word=ns()>-.35f; vTo[i]=word?.45f+.55f*Math.abs(ns()):0; vN[i]=(int)((word?.09f+.12f*Math.abs(ns()):.05f+.5f*Math.abs(ns())*Math.abs(ns())*(ns()>.6f?5:1))/dt); vF[i]=vBase[i]*(1+.22f*ns()); f1[i]=fr(330+420*Math.abs(ns())); f2[i]=fr(950+1100*Math.abs(ns())); } vE[i]+=(vTo[i]-vE[i])*.045f; } }
  public synchronized void fill(short[] o,int n){ for(int i=0;i<n;i+=2){ if((i&62)==0) pace(); float q=ns(),q2=ns(),L=0,R=0,sent=0;
      // wind round the helmet: a deep push and a whistle-free rush that leans left and right with the gusts
      if(gw>.001f){ rumL+=(q-rumL)*.010f; rumR+=(q2-rumR)*.010f; float hi=wH.run(q+q2,fWH,1.3f)*gw*gw*.050f; L+=(wL.run(q,fWL,.95f)*.16f*(.35f+gw)+rumL*1.3f*gw)*gw*gustL+hi; R+=(wR.run(q2,fWR,.95f)*.16f*(.35f+gw)+rumR*1.3f*gw)*gw*gustR+hi; }
      // skis: a soft glide, the tearing sound of an edge, and the ribs of the groomed snow humming underneath
      float gg=Math.min(1,gv/16)*(gc>.001f?1:0); if(gg>.001f||gc>.001f||gs>.001f){ float h=ns(); g1+=(h-g1)*.35f; rib+=ribD; if(rib>1) rib-=1; float rb=rib<.5f?rib*4-1:3-rib*4; float gl_=gH.run(h,fT,1.1f)*.045f*gg; float cv=(cL.run(h,fC,.75f)*.12f+cT.run(h,fT*.8f>1?1:fT*.8f,.9f)*.060f)*gc*(1+.45f*rb)+rb*.016f*gc*gg; g2+=(h-g2)*.02f; float sk=(sB.run(h,fS,.8f)*.26f+(g1-g2)*.13f)*gs*chat; float w=gl_+cv+sk; float p=gp*.35f*Math.min(1,gc*2); w*=1.75f; L+=w*(1-Math.max(0,p));R+=w*(1+Math.min(0,p)); }
      // a chairlift: motor hum and wheels
      if(gl>.004f){ hum+=98*D; if(hum>1) hum-=1; float m=(s(hum)*.22f+s(hum*2)*.22f+s(hum*3)*.20f+s(hum*4)*.12f)*.042f+lB.run(q,.035f,.5f)*.022f; kT+=D; if(kT>kW){ kT=0;kW=3.2f+2.5f*Math.abs(ns()); kPan=ns()*.7f; } float c=0; if(kT<.75f){ float x=kT*9.5f; float fx=x-(int)x; c=ns()*e(-fx*16)*.075f*(1-kT)+s(410*kT)*e(-fx*22)*.05f; sent+=c*gl*.6f; } L+=(m+c*(1-Math.max(0,kPan)))*gl;R+=(m+c*(1+Math.min(0,kPan)))*gl; }
      if(gm>.004f){ float vl=0,vr=0; for(int k=0;k<NV;k++){ vPh[k]+=vF[k]*D; if(vPh[k]>1) vPh[k]-=1; float src=(1-2*vPh[k])*vE[k]+q*.05f*vE[k]; float v=vA[k].run(src,f1[k],.35f)*.6f+vB[k].run(src,f2[k],.30f)*.28f; vl+=v*(1-Math.max(0,vPan[k]));vr+=v*(1+Math.min(0,vPan[k])); } L+=vl*.085f*gm;R+=vr*.085f*gm;sent+=(vl+vr)*.022f*gm; }
      // birds
      if(gb>.01f){ bT+=D; if(bT>bW){ bT=0; bW=5+11*Math.abs(ns()); bF=3900+1500*Math.abs(ns()); bPan=ns()*.9f; bK=2+(int)(Math.abs(ns())*3.9f); } float st=.17f; int k=(int)(bT/st); if(k<bK*2){ float x=bT-k*st; float f=(k&1)==0?bF*1.18f:bF*.86f; float v=x<.13f?s((f-900*x)*x)*(float)Math.sin(x/.13f*3.1416f)*.030f*gb:0; L+=v*(1-Math.max(0,bPan));R+=v*(1+Math.min(0,bPan));sent+=v*.8f; } }
      for(int k=0;k<MV;k++) if(type[k]!=0){ float x=t[k],v=0,d=.5f; boolean out=false; switch(type[k]){
        case GATE: v=ns()*e(-x*90)*.16f+s(170*x)*e(-x*30)*.20f+bell(x,1046.5f,7)*.11f; d=.7f;break;
        case MISS: v=(s(196*x)+.5f*s(147*x))*e(-x*7)*.24f;d=.6f;break;
        case LAND: { th+=(ns()-th)*.10f; float g=Math.max(0,1-Math.abs(x-.045f)*9); v=s(58*x*(1-x*.6f))*e(-x*13)*.62f+th*e(-x*9)*1.5f+ns()*g*.10f; d=.6f; out=true; break; }
        case FALL: { th+=(ns()-th)*.13f; float v0=0; float[] at={0,.21f,.47f,.80f}; for(int j=0;j<4;j++) if(x>at[j]){ float y=x-at[j]; v0+=s((70-j*7)*y)*e(-y*15)*(.55f-.11f*j); } v=v0+th*e(-x*2.0f)*1.3f*(.65f+.35f*s(4.6f*x))+ns()*e(-x*3.2f)*.05f; d=1.9f; out=true; break; }
        case CLICK: v=s(620*x)*e(-x*70)*.22f;d=.1f;break; case BEEP: v=bell(x,587.3f,9)*.22f;d=.5f;out=true;break; case GO: v=(bell(x,880,4)+bell(x,1174.7f,4)*.6f)*.18f;d=1f;out=true;break;
        case GOOD: v=bell(x,784,6)*.16f+(x>.09f?bell(x-.09f,1174.7f,6)*.16f:0);d=.9f;break;
        case WIN: { float[] f={523.3f,659.3f,784f,1046.5f}; for(int j=0;j<4;j++) if(x>j*.13f) v+=bell(x-j*.13f,f[j],2.6f)*.15f; d=2.4f;break; }
        case POLE: v=(ns()*e(-x*75)*.13f+s(1900*x)*e(-x*120)*.05f)*(x<.001f?x*1000:1);d=.12f;break; } v*=amp[k]; if(out) sent+=v*.35f; L+=v;R+=v; t[k]+=D; if(t[k]>d)type[k]=0; }
      ei=(ei+1)&16383; float r1=echo[(ei-5290)&16383],r2=echo[(ei-8820)&16383],r3=echo[(ei-13230)&16383]; eLp+=((r1+r2*.8f+r3*.6f)*.33f-eLp)*.25f; echo[ei]=sent+eLp*.55f; L+=r1*.22f+r3*.14f;R+=r2*.22f+r3*.12f;
      L*=vol*1.35f;R*=vol*1.35f; L=L/(1+Math.abs(L)*.35f);R=R/(1+Math.abs(R)*.35f); o[i]=(short)(U.cl(L,-1,1)*30000);o[i+1]=(short)(U.cl(R,-1,1)*30000); } }
}
