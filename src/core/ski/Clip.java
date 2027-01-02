package ski;
/** A recorded demonstration on the practice slope, so it can be paused, slowed and scrubbed. */
public final class Clip {
  public static final int STANCE=0,ROCK=1,GLIDE=2,WEDGE=3,WSTOP=4,WTURN=5,SLIP=6,TRAVERSE=7,STEM=8,PARALLEL=9,SHORT=10,CARVE=11,HOCKEY=12,GRIP=13,SKID=14;
  public static final int OK=0,BACK=1,WAIST=2,STIFF=3,LATE=4,LEANIN=5,ROTATE=6,UPHILL=7,HANDS=8,TWIST=9,KICK=10;
  static final float FPS=60; public final int kind,err; public final Ride[] f; public final float len; public final boolean turns; public final int loopA; // first frame of the loop
  public float at(float t){ return t*FPS; }
  public void sample(float t,Ride o){ float g=U.cl(t*FPS,0,f.length-1.001f); int i=(int)g; o.mix(f[i],f[i+1],g-i); }
  static boolean isTurn(int k){return k==WTURN||k==STEM||k==PARALLEL||k==SHORT||k==CARVE||k==SKID;}
  static float smoothStep(float a,float b,float x){return U.ss(a,b,x);}
  /** a piece of a run that was really skied */
  Clip(Ride[] f,boolean turns){ this.f=f; this.turns=turns; kind=turns?PARALLEL:GLIDE; err=OK; len=f.length/FPS; loopA=0; }
  /** x0,z0: where it starts, hd: which way the slope falls there */
  public Clip(Hill H,int kind,int err,float x0,float z0,float hd){ this.kind=kind;this.err=err; turns=isTurn(kind);
    float T=kind==WTURN?8.4f:kind==STEM?8.0f:kind==PARALLEL?6.8f:kind==SHORT?3.0f:kind==CARVE||kind==SKID?6.4f:0; // one left + one right turn
    float v0=kind==WTURN?3.6f:kind==STEM?4.6f:kind==PARALLEL?6.4f:kind==SHORT?4.7f:kind==CARVE?11f:kind==SKID?6.6f:kind==GLIDE?4.5f:kind==WEDGE?3.6f:kind==WSTOP?5.0f:kind==TRAVERSE?3.4f:kind==HOCKEY?7f:0;
    float A=(kind==WTURN?58:kind==STEM?58:kind==PARALLEL?57:kind==SHORT?37:kind==CARVE?41:kind==SKID?54:0)*U.DEG;
    float dur=turns?T*(kind==SHORT?3.5f:kind==CARVE||kind==SKID?2f:2.5f):kind==STANCE?9:kind==ROCK?8:kind==GLIDE?6:kind==WEDGE?7:kind==WSTOP?6.5f:kind==SLIP||kind==GRIP?6.4f:kind==TRAVERSE?6:5.2f; len=dur; loopA=0;
    int N=(int)(dur*FPS)+1; f=new Ride[N]; float x=x0,d=-z0,dt=1/FPS; V vel=new V(),prev=new V(); float[] vx=new float[N],vz=new float[N]; float sp=v0; float yaw0=0;
    for(int i=0;i<N;i++){ float t=i*dt; Ride r=f[i]=new Ride(); r.width=.145f; r.h=.875f; r.pitch=.43f; float trav=0,yaw=0; r.speed=sp;
      if(turns){ float q=t/(T/2)+.5f; int k=(int)Math.floor(q); float u=q-k; float dir=(k&1)==0?1:-1; r.phase=k+u; float su=U.sin(U.PI*u), us=(float)Math.pow(u,kind==CARVE?1.0f:1.22f), se=U.sin(U.PI*us);
        yaw=-dir*A*U.cos(U.PI*(u-.035f*U.sin(2*U.PI*u))); float slipM=(kind==WTURN?.10f:kind==STEM?.26f:kind==PARALLEL?.27f:kind==SHORT?.42f:kind==SKID?.47f:0); if(err==TWIST) slipM=.62f; if(err==LATE) slipM*=1.75f; 
        float slip=err==KICK?.95f*U.ss(.16f,.30f,u)*(1-U.ss(.46f,.66f,u)):kind==SKID?slipM*U.ss(.02f,.24f,u)*(1-U.ss(.84f,1f,u)):err==TWIST?slipM*U.ss(0,.22f,u)*(1-U.ss(.75f,1f,u)):slipM*se; yaw+=dir*0; trav=yaw-dir*slip; sp=v0*(.86f+.20f*U.cos(yaw)); r.speed=sp;
        float wo=.5f+(kind==WTURN?.23f:kind==STEM?.30f:.35f)*U.ss(.0f,.26f,u)*(1-U.ss(.80f,1f,u)); if(err==LATE) wo=.5f-.16f*U.ss(0,.15f,u)*(1-U.ss(.42f,.58f,u))+.33f*U.ss(.5f,.68f,u)*(1-U.ss(.88f,1,u)); if(err==LEANIN) wo=.5f-.20f*U.ss(0,.25f,u)*(1-U.ss(.82f,1,u)); if(kind==CARVE&&err==OK) wo=.5f+.28f*U.ss(0,.28f,u)*(1-U.ss(.80f,1,u));
        r.wR=dir>0?1-wo:wo; float em=(kind==PARALLEL?24:kind==SHORT?30:kind==CARVE?52:err==TWIST?22:kind==SKID?9:0)*U.DEG; float e=dir*em*(float)Math.pow(Math.max(se,0),.85f);
        r.edgeL=r.edgeR=e; float wd=0; if(kind==WTURN) wd=15*U.DEG; if(kind==STEM) wd=13*U.DEG*((1-U.ss(.36f,.66f,u))+U.ss(.86f,1f,u)); if(wd>0||kind==STEM){ float k2=wd/(14*U.DEG); float base=9*U.DEG*k2; float out=(kind==STEM?U.mix(20,13,k2):13)*U.DEG*se, in=(kind==STEM?U.mix(18,-6,k2):-7.5f)*U.DEG*se; float eo=base+out, ei=-base+in; // outside ski tips in, inside ski flattens
          if(dir>0){ r.edgeL=eo; r.edgeR=ei; } else { r.edgeR=-eo; r.edgeL=-ei; } r.wedge=wd; r.width=Math.max(.15f,.055f+.90f*U.sin(wd)); }
        r.h=.875f-.035f*se+.018f*(1-se)*(kind==CARVE?-.5f:1); if(kind==SHORT) r.h=.835f+.045f*se; if(kind==SKID) r.h=.925f-.075f*U.ss(.05f,.85f,u)*(1-U.ss(.92f,1,u)); 
        r.twist=-yaw*(kind==WTURN?.22f:kind==SHORT?.80f:kind==SKID?.72f:kind==CARVE?.30f:.42f); r.headYaw=-yaw*.25f; if(err==ROTATE) r.twist=dir*.62f*U.ss(.0f,.35f,u)*(1-U.ss(.8f,1f,u))+(-dir)*0; r.lead=kind==WTURN?0:dir*.10f*su;
        r.fa=.18f*(1-u)-.05f; if(kind!=WTURN&&(kind!=STEM)){ float pp=(k&1)==0?-1:1; // plant for the coming turn at its start
          float a=plant(u,T/2); if(u>.5f){ if(dir>0) r.plantL=a; else r.plantR=a; } else { if(dir>0) r.plantR=a; else r.plantL=a; } if(kind==CARVE) {r.plantL*=.35f;r.plantR*=.35f;} }
        r.arms=.1f; if(err==HANDS){ r.stiff=.92f; r.plantL=r.plantR=0; r.fa-=.45f; }
        if(err==LEANIN) r.ang=-dir*.16f*se; else r.ang=dir*(kind==CARVE?.20f:kind==WTURN?.03f:.09f)*se; r.bend=-.05f*se*(kind==CARVE?1.9f:1); }
      else if(kind==STANCE){ float k=U.ss(1.8f,3.6f,t); float b=t>4.6f&&t<7.4f?U.sin((t-4.6f)/2.8f*4*U.PI)*.022f:0; r.h=U.mix(.95f,.875f,k)+b; r.pitch=U.mix(.10f,.43f,k)-b*2; r.stiff=1-U.ss(2.6f,4.0f,t); if(t>8.2f){ float z=U.ss(8.2f,9f,t); r.h=U.mix(r.h,.95f,z); r.pitch=U.mix(r.pitch,.10f,z); r.stiff=z; } sp=0; }
      else if(kind==ROCK){ float a=t<2.6f?-U.sin(U.PI*U.c01(t/2.6f)):t<5.2f?U.sin(U.PI*U.c01((t-2.6f)/2.6f)):0; r.fa=a<0?a*1.25f:a*.95f; r.h=.875f-.01f*Math.abs(a); r.pitch=.43f+.05f*a; sp=0; }
      else if(kind==GLIDE){ float b=.012f*U.sin(t*2.6f); r.h=.875f+b; r.pitch=.43f-b*1.5f; }
      else if(kind==WEDGE){ float w=U.ss(1.0f,2.4f,t)*(1-U.ss(5.6f,6.6f,t)); r.wedge=15*U.DEG*w; r.width=U.mix(.145f,.055f+.90f*U.sin(15*U.DEG),w); r.edgeL=9*U.DEG*w; r.edgeR=-r.edgeL; r.h=.875f-.01f*w; sp=U.mix(4.6f,3.1f,U.ss(1.2f,3.5f,t)); }
      else if(kind==WSTOP){ float w=U.ss(.3f,1.4f,t),w2=U.ss(2.0f,3.4f,t); float wd=(13*w+10*w2)*U.DEG; r.wedge=wd; r.width=U.mix(.145f,.05f+.80f*U.sin(wd),w); r.edgeL=(7*w+15*w2)*U.DEG; r.edgeR=-r.edgeL; r.h=.875f-.025f*w2; sp=v0*(1-U.ss(1.6f,4.6f,t)); if(sp<.02f)sp=0; }
      else if(kind==SLIP||kind==GRIP){ yaw=88*U.DEG; float ph=t%3.2f; float fl=U.ss(.35f,.8f,ph)*(1-U.ss(1.9f,2.35f,ph)); trav=2*U.DEG; r.edgeL=r.edgeR=U.mix(15,1.5f,fl)*U.DEG; sp=1.25f*U.ss(.5f,1.0f,ph)*(1-U.ss(1.95f,2.45f,ph)); r.wR=.36f; r.twist=-.60f; r.headYaw=-.45f; r.lead=.12f; r.ang=.12f; r.h=.875f+.012f*fl-.018f*(1-fl); r.phase=fl; }
      else if(kind==TRAVERSE){ yaw=72*U.DEG; trav=yaw; r.edgeL=r.edgeR=13*U.DEG; r.wR=.32f; r.twist=-.38f; r.headYaw=-.1f; r.lead=.13f; r.ang=.12f; }
      else if(kind==HOCKEY){ float w=U.ss(1.5f,2.05f,t); yaw=86*U.DEG*w; float g=U.ss(2.05f,2.7f,t); r.edgeL=r.edgeR=(5*w+25*g)*U.DEG; sp=t<1.7f?v0:v0*(1-U.ss(1.7f,3.35f,t)); if(sp<.02f)sp=0; r.wR=U.mix(.5f,.28f,U.ss(1.7f,2.4f,t)); r.twist=-yaw*.72f; r.headYaw=-yaw*.42f; r.h=.875f+.03f*U.ss(1.1f,1.5f,t)*(1-U.ss(1.7f,2.1f,t))-.085f*g*(1-.5f*U.ss(3.2f,4f,t)); r.lead=.12f*w; r.ang=.20f*g*(1-.5f*U.ss(3.2f,4f,t)); float pl=U.ss(1.0f,1.5f,t)*(1-U.ss(2.6f,3.0f,t)); r.plantL=0; r.phase=t; }
      if(err==UPHILL){ r.wR=.74f; r.ang=-.20f; r.twist=.12f; }
      if(err==BACK){ r.fa=-1.75f; r.h=turns?.76f:.74f; r.pitch=.58f; r.stiff=.45f; } if(err==WAIST){ r.h=.93f; r.pitch=1.10f; } if(err==STIFF){ r.h=.95f; r.pitch=.10f; r.stiff=1; }
      yaw+=hd; trav+=hd; r.yaw=yaw; r.travel=trav; r.slip=U.wrap(yaw-trav); r.speed=sp; vel.set(U.sin(trav)*sp,0,-U.cos(trav)*sp); r.pos.set(x,H.y(x,-d),-d); H.normal(x,-d,r.n); vel.set(vel.sub(r.n.mul(vel.dot(r.n)))); vx[i]=vel.x;vz[i]=vel.z; x+=vel.x*dt; d-=vel.z*dt; }
    // lean follows from the forces on this path
    float[] ln=new float[N],ld=new float[N]; for(int i=0;i<N;i++){ int a=Math.max(0,i-6),b=Math.min(N-1,i+6); V ac=V.t((vx[b]-vx[a])/((b-a)*dt),0,(vz[b]-vz[a])/((b-a)*dt)); Ride r=f[i]; V n=r.n; ac=ac.perp(n); V F=ac.add(V.t(0,9.81f,0)); V fw=Body.ortho(V.t(U.sin(r.yaw),0,-U.cos(r.yaw)),n), rt=fw.cross(n); ln[i]=(float)Math.atan2(F.dot(rt),F.dot(n)); ld[i]=F.len()/9.81f; }
    for(int i=0;i<N;i++){ float s=0,l=0; int c=0; for(int j=Math.max(0,i-7);j<=Math.min(N-1,i+7);j++){s+=ln[j];l+=ld[j];c++;} Ride r=f[i]; r.lean=s/c; r.load=l/c; if(turns&&kind!=WTURN&&kind!=STEM) { float e=r.lean+Math.signum(r.edgeL)*Math.min(Math.abs(r.edgeL)*.38f,.22f); if(kind==CARVE&&err==OK) e=r.lean*1.05f+r.edgeL*.22f; if(kind==SKID) e=r.lean*.72f+Math.signum(r.edgeL)*.05f; r.edgeL=r.edgeR=e; } r.ang+=(err==LEANIN||err==UPHILL?0:.40f)*r.lean*(kind==CARVE?.95f:1); r.h-=.05f*U.ss(.35f,.95f,Math.abs(r.lean)); } }
  static float plant(float u,float half){ float t=u>.5f?(u-1)*half:u*half; return t<0?U.ss(-.42f,-.02f,t):1-U.ss(.10f,.42f,t); }
}
