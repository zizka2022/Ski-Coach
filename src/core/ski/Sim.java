package ski;
/** Skiing physics for the game: one mass on two skis that grip sideways as they tip onto the edge. */
public final class Sim {
  public static final int GROUND=0,AIR=1,FALL=2,STOP=3; static final float GR=9.81f; /** as fast as poles and skating steps push a skier on the flat: 26 km/h */ static final float FLAT=7.2f;
  public final Hill H; public final Ride r=new Ride(); public final V p=new V(),v=new V(),n=new V(0,1,0),acc=new V(),pv=new V();
  public float yaw,edge,steer,brakeS,wR=.5f,fa,load=1,lean,tuckS,airT,fallT,plantSide,plantT=9,time,impact,comp,compV; public int state=GROUND; public boolean brake,feet,autoTuck=true; public float inSteer,inL,inR,inFa; public float speed,slip,travel; float side=1; float straight; public float push,pushS; public float prog,ref,ry; /* prog: metres along the run, ref: which way the run goes here, ry: heading against that */ public boolean justLanded,justFell; public String fellWhy=""; public float lastAir; public float skill=1; /** how long a full turn has been held */ float held; public float wedgeMode,wedgeB; // 1 = snowplough skier
  /** other skiers on the run keep below about this speed, 0 for no limit */ public float calm;
  /** sidecut radius of the skis in metres, as printed on an all-round ski */ static final float SIDECUT=16; /** the push that groomed snow holds under an edge, as a share of the weight: a lean of 60 degrees */ static final float HOLD=1.73f; /** gliding friction of today's snow */ public float snow=.044f; final boolean wild; /* on a run, not on the practice slope */ public Sim(Hill h){H=h;wild=h.real&&!"3".equals(h.key);}
  public void start(float x,float d,float sp,float yw){ p.set(x,H.y(x,-d),-d); prog=d; ref=0; H.normal(p.x,p.z,n); yaw=yw; V f=Body.ortho(V.t(U.sin(yw),0,-U.cos(yw)),n); v.set(f.mul(sp)); state=GROUND; edge=steer=brakeS=lean=tuckS=0; wR=.5f; fa=0; load=1; comp=compV=0; acc.set(0,0,0); fallT=0; travel=yw; straight=0; plantT=9; r.fall=0; speed=sp; r.h=.87f; r.pitch=.42f; pose(1f/60); }
  /** start at a point of the run, metres sideways from its middle */
  public void startAt(float s,float off,float sp){ if(!H.real){ start(H.cx(s)+off,s,sp,0); return; } V q=H.at(s,off,new V()); start(q.x,-q.z,sp,H.dir(s)); prog=s; ref=H.dir(s); ry=0; pose(1f/60); }
  void where(){ prog=H.s(p.x,p.z,prog); ref=H.dir(prog); ry=U.wrap(yaw-ref); }
  public void step(float dt){ where(); time+=dt; justLanded=justFell=false; pv.set(v);
    ground(); if(feet) feetInput(dt); else { wR=U.damp(wR,.5f-.37f*U.cl(edge/.45f,-1,1),9,dt); fa=U.damp(fa,.10f+.12f*Math.abs(steer),6,dt); }
    float want=state==FALL?0:inSteer; held=Math.abs(want)>.8f&&want*steer>0?held+dt:0; if(want*steer<0||Math.abs(want)>.3f&&Math.abs(steer)<.12f){ if(Math.signum(want)!=plantSide&&Math.abs(want)>.25f){plantSide=Math.signum(want);plantT=0;} } plantT+=dt;
    steer=U.damp(steer,want,Math.abs(want)>Math.abs(steer)||want*steer<0?6.0f:4.2f,dt); brakeS=U.damp(brakeS,brake&&state==GROUND?1:0,7,dt);
    speed=v.len(); V f=Body.ortho(V.t(U.sin(yaw),0,-U.cos(yaw)),n), rt=f.cross(n);
    if(state==AIR){ v.set(v.mad(V.t(0,1,0),-GR*dt)); yaw+=steer*.4f*dt+U.wrap((float)Math.atan2(v.x,-v.z)-yaw)*1.8f*dt; p.set(p.mad(v,dt)); airT+=dt; float h=H.y(p.x,p.z); if(p.y<=h){ H.normal(p.x,p.z,n); impact=-v.dot(n); p.y=h; v.set(v.perp(n)); lastAir=airT; justLanded=true; state=GROUND; compV=-Math.min(impact,8)*.55f; float sl=Math.abs(U.wrap(yaw-(float)Math.atan2(v.x,-v.z))); if(impact>9.5f||sl>1.3f&&speed>6) fall("Hard landing"); } collide(); load=U.damp(load,0,14,dt); pose(dt); return; }
    if(state==FALL){ fallT+=dt; float a=Math.max(0,1-dt*(1.1f+.15f*speed)-dt*2.2f/Math.max(speed,.5f)); V gt=V.t(0,-GR,0).mad(n,GR*n.y); v.set(v.mul(a).mad(gt,dt*.35f)); p.set(p.mad(v,dt)); p.y=H.y(p.x,p.z); v.set(v.perp(n)); pose(dt); return; }
    // ---- on snow. Figures and sources: SOURCES.md, "How the skiing works"
    float vf=v.dot(f), vl=v.dot(rt), N=GR*n.y*U.cl(load,.4f,2.2f), st=Math.abs(steer), off=H.off(p.x,p.z), deep=U.ss(-.5f,2.5f,off); V gt=V.t(0,-GR,0).mad(n,GR*n.y); float al=gt.dot(rt), af=gt.dot(f);
    // which way the skier travels over the snow, and what the hill pulls across that way
    float tr=speed>.4f?(float)Math.atan2(v.x,-v.z):yaw, sl=U.wrap(yaw-tr); V tv=Body.ortho(V.t(U.sin(tr),0,-U.cos(tr)),n), tn=tv.cross(n); float ga=gt.dot(tn), go=Math.max(speed,1.6f), w, Fs, need=0;
    if(brakeS<.5f){
      // how far the skier can lean and stay in balance: a little at walking pace, about 55 degrees when it is fast
      float most=(float)Math.tan((U.mix(16,55,U.ss(1.5f,14,speed))-14*wedgeMode)*U.DEG*(.55f+.45f*skill)), tight=1/(wedgeMode>0?6.5f:5.2f);
      float k=Math.min(tight,most*GR*n.y/(go*go)), turn=Math.signum(steer)*st*(.35f+.65f*st)*k*skill; float rt0=U.wrap(tr-ref); if(rt0*turn>0) turn*=1-U.ss(68*U.DEG,84*U.DEG,Math.abs(rt0));
      // hands off: flat skis swing down the hill, along the run
      float free=1-U.c01(st*4); if(free>0){ float back=(.22f+GR*(float)Math.sqrt(Math.max(0,1-n.y*n.y))*.85f/Math.max(go,3.2f)); turn-=free*Math.signum(ry)*Math.min(Math.abs(U.sin(ry))*back*1.3f,Math.min(back,Math.abs(ry)*2.2f))/go; }
      // the push across the travel that this path needs, and the lean and edge that go with it
      need=(go*go*turn-ga)/N; float hold=Math.abs(need), cap=HOLD*(1-.35f*deep); boolean over=hold>cap; if(over) need=Math.signum(need)*cap; Fs=need*N;
      float Q=(float)Math.atan(need), th=Q+Math.signum(need)*U.ss(.03f,.35f,Math.abs(need))*12*U.DEG; if(speed<2.5f) th=U.mix(steer*14*U.DEG,th,speed/2.5f); edge=U.damp(edge,th,10,dt);
      // an edged ski turns by its own shape: radius = sidecut times cos(edge). Anything tighter has to be pivoted, and that skids. So does a push the snow can't hold
      // keep pressing past the middle of the turn and the skis are pushed round further: they skid and brake, as at the end of a real turn
      float brakeTurn=feet?0:U.ss(.45f,1.2f,held)*U.ss(12*U.DEG,50*U.DEG,ry*Math.signum(steer))*U.ss(4,9,speed);
      float own=1/(SIDECUT*Math.max(U.cos(edge),.3f)), path=(Fs+ga)/(go*go), more=Math.abs(turn)/own; float s0=wedgeMode>0?0:Math.signum(turn)*(1-free)*(Math.max(U.ss(1.05f,2.9f,more)*27*U.DEG,Math.max(brakeTurn*19,U.ss(12.5f,19,speed)*st*st*st*17)*U.DEG)+0+(over?Math.min((hold-cap)*22,16)*U.DEG:0));
      w=path*go+U.cl((s0-sl)*6.5f,-3.2f,3.2f); if(speed<=.4f) w=turn*go; }
    else { Fs=0; if(brakeS<.6f&&speed>1) side=Math.abs(ry)>.08f?Math.signum(ry):(side==0?1:side); /* across the way they travel; once slow, across the run */ float ty=side*85*U.DEG+U.cl(U.wrap(tr-ref),-.6f,.6f)*U.ss(1.5f,4,speed); w=U.cl((ty-ry)*8,-5.2f,5.2f); edge=U.damp(edge,side*48*U.DEG*brakeS,8,dt); }
    if(brakeS<.05f) side=Math.abs(ry)>.03f?Math.signum(ry):side;
    yaw=U.wrap(yaw+w*dt);
    wedgeB=U.damp(wedgeB,wedgeMode>0&&feet?U.ss(.35f,.95f,Math.min(inL,inR)):0,6,dt);
    // gliding: high when the skis start to move, lowest at 3 to 10 m/s, rising again when it is fast; more in new, wet or very cold snow
    float mu=snow+.055f*(float)Math.exp(-speed/1.5f)+Math.min(.00018f*Math.max(0,speed-10)*Math.max(0,speed-10),.03f)+wedgeMode*(.09f+.012f*speed+.25f*wedgeB)+.095f*deep+.010f*Math.min(Math.abs(edge),1)+(calm>0?.30f*U.ss(calm,calm+4,speed):0);
    float cda=U.mix(U.mix(.64f,.54f,U.ss(.15f,.8f,Math.abs(edge))),.30f,tuckS)+.5f*deep, drag=.5f*1.17f*cda/82f;
    push=0; if(wild&&!brake&&!feet&&speed<FLAT&&time>.6f){ float most=U.mix(FLAT,4.6f,U.ss(.12f,.20f,(float)Math.sqrt(Math.max(0,1-n.y*n.y)))); /* on the flat they skate and pole along, on a slope they only get going */ push=U.c01((most-speed)*.6f); af+=push*(2.1f+Math.max(0,-af)); } pushS=U.damp(pushS,push,5,dt);
    // the snow only ever holds a ski back: it can turn the skier or slow them down, never push them along
    float nvl, cross=Math.abs(U.sin(sl))>.62f||U.cos(sl)<0?1:0; if(brakeS<.5f&&speed>.4f&&cross==0){ float push2=Fs/U.cos(sl); if(push2*vl>0&&Math.abs(sl)>.03f) push2*=1-U.ss(.03f,.12f,Math.abs(sl)); nvl=vl+(al+push2)*dt; } else nvl=vl+al*dt;
    float nvf=vf+af*dt, dec=(mu*N+drag*speed*speed)*dt; nvf-=U.cl(nvf,-dec,dec);
    // skis across the way they travel scrape and slow the skier down, whatever way they slide. They turn flat on the snow first, then the edges bite
    if(brakeS>=.5f||speed<=.4f||cross==1){ float grip=(brakeS<.5f?.9f:1.12f*brakeS*(.12f+.88f*U.ss(.45f,1.15f,Math.abs(U.wrap(yaw-(speed>1?tr:ref))))))*N*dt, all=(float)Math.sqrt(nvf*nvf+nvl*nvl), left=all<1e-4f?0:Math.max(0,all-grip)/all; if(speed<1&&brakeS<.5f) nvl-=U.cl(nvl,-grip,grip); else { nvf*=left; nvl*=left; } }
    v.set(f.mul(nvf).mad(rt,nvl)); float ox=p.x,oz=p.z,oy=p.y; p.x+=v.x*dt;p.z+=v.z*dt; float yy=H.y(p.x,p.z), ff=oy+v.y*dt-.5f*GR*dt*dt;
    float vy=v.y; ground();
    if(yy<ff-.012f&&speed>5){ state=AIR; airT=0; p.y=ff; v.y-=GR*dt; } else { p.y=yy; float nvy=(yy-oy)/dt; if(nvy>vy) compV-=(nvy-vy)*.10f; float sp=v.len(); v.y=nvy; float s2=v.len(); if(s2>.01f) v.set(v.mul(U.mix(1,U.cl(sp/s2,.9f,1.1f),.9f))); }
    speed=v.len(); if(speed>.4f) travel=(float)Math.atan2(v.x,-v.z); else travel=yaw;
    V a=v.sub(pv).mul(1/dt); float k=1-(float)Math.exp(-dt*11); acc.set(acc.lerp(a,k)); V F=acc.add(V.t(0,GR,0)); load=U.damp(load,F.len()/GR,16,dt); f=Body.ortho(V.t(U.sin(yaw),0,-U.cos(yaw)),n);rt=f.cross(n); float ln=(float)Math.atan2(F.dot(rt),Math.max(F.dot(n),2)); lean=U.damp(lean,U.cl(ln,-1.02f,1.02f),12,dt);
    straight=Math.abs(steer)<.10f&&!brake?straight+dt:0; tuckS=U.damp(tuckS,autoTuck&&straight>.7f&&speed>10&&!feet?1:0,4.5f,dt);
    collide(); pose(dt); }
  /** slope under the skis, taken just behind the boots so a take-off keeps its angle */
  void ground(){ float k=U.ss(4,9,speed)*.95f; H.normal(p.x-U.sin(travel)*k,p.z+U.cos(travel)*k,n); }
  void feetInput(float dt){ float tot=inL+inR; float tw=tot<.05f?.5f:.5f+.46f*(inR-inL)/Math.max(tot,.6f); wR=U.damp(wR,tw,7.5f,dt); fa=U.damp(fa,inFa,7,dt); float eff=1-.72f*U.ss(-.25f,-1.05f,fa); inSteer=-U.cl((wR-.5f)*2.25f,-1,1)*eff*(1-.8f*wedgeB); }
  void collide(){ if(state==FALL) return; if(H.sign(p.x,p.z,.28f)){ if(speed>2.5f) fall("You hit a sign"); else v.set(v.mul(-.3f)); return; } int t=H.hit(p.x,p.z,.28f); if(t>=0){ if(speed>2.5f) fall("You hit a tree"); V c=V.t(p.x-H.trees[t*8],0,p.z-H.trees[t*8+2]).nrm(); v.set(v.mad(c,-v.dot(c)*1.35f)); p.set(p.mad(c,.08f)); } }
  public void fall(String why){ if(state==FALL)return; state=FALL; fallT=0; justFell=true; fellWhy=why; v.set(v.mul(.72f)); }
  public void recover(){ if(H.real){ float s=Math.max(prog-3,2),h=Math.max(H.hw(s)-4,2); startAt(s,U.cl(H.lat(p.x,p.z,s),-h,h),1.5f); return; } float d=-p.z-4; float x=H.cx(d); x=U.cl(p.x,x-H.hw(d)+4,x+H.hw(d)-4); start(x,Math.max(d,2),1.5f,0); }
  void pose(float dt){ ry=U.wrap(yaw-ref); boolean g=state==GROUND; 
    compV+=(-comp*95-compV*13)*dt; comp=U.cl(comp+compV*dt,-.24f,.10f);
    r.pos.set(p); r.n.set(state==AIR?r.n.lerp(H.normal(p.x,p.z,new V()),1-(float)Math.exp(-dt*3)).nrm():n); r.yaw=yaw; r.travel=travel; r.speed=speed; r.slip=U.wrap(yaw-travel); r.onSnow=state==GROUND; r.air=U.damp(r.air,state==AIR?1:0,state==AIR?20:14,dt); r.load=load; r.wR=wR; r.fa=fa;
    float la=lean, an=Math.abs(la); r.lean=g?la:U.damp(r.lean,0,5,dt); float ev=la*1.12f+Math.signum(edge)*Math.min(Math.abs(edge)*.45f,.22f); if(speed<4) ev=U.mix(edge,ev,U.c01(speed/4)); if(brakeS>.1f) ev=U.mix(ev,side*(.30f+.35f*U.c01(speed/9)),brakeS); ev=U.cl(ev,-1.15f,1.15f); r.edgeL=r.edgeR=g?ev:U.damp(r.edgeL,0,6,dt);
    r.ang=la*.42f; r.bend=U.cl(-load*.045f*U.ss(.2f,.9f,an),-.13f,0);
    float h=.872f+comp*.8f-.055f*U.c01(load-1)-.05f*U.ss(.3f,1,an)-.05f*brakeS; h=U.mix(h,.58f,tuckS); if(state==AIR) h=U.mix(h,.74f,.8f); r.h=U.damp(r.h,h,14,dt); r.pitch=U.damp(r.pitch,U.mix(.42f+.10f*an+.30f*Math.max(0,-comp)*3,1.10f,tuckS),10,dt)+(feet?0:0);
    if(feet){ float back=U.ss(-.3f,-1.1f,fa); r.pitch-=back*.02f; r.fa=fa*(fa<0?1.7f:1f); }
    r.twist=U.damp(r.twist,U.cl(-ry*.42f,-.55f,.55f)*(1-tuckS)*(g?1:.5f),7,dt); r.headYaw=U.damp(r.headYaw,U.cl(-ry*.28f,-.4f,.4f),6,dt); r.lead=U.damp(r.lead,U.cl(la*.24f,-.17f,.17f),8,dt); r.width=.145f+.03f*an; r.wedge=0; r.tuck=tuckS;
    if(wedgeMode>0&&g){ float wd=(14+13*wedgeB)*U.DEG*wedgeMode; float o=U.cl(edge*.42f,-.26f,.26f), bs=(8+15*wedgeB)*U.DEG; r.wedge=wd; r.width=.05f+.88f*U.sin(wd); r.edgeL=bs+(o>0?o:o*.5f); r.edgeR=-bs+(o<0?o:o*.5f); r.lead=0; }
    r.arms=U.damp(r.arms,state==AIR?1.3f:.15f*an,8,dt);
    float pl=plantT<.17f?U.ss(0,.17f,plantT):1-U.ss(.24f,.55f,plantT); if(!g||speed<3||tuckS>.3f) pl=0; r.plantR=plantSide>0?pl:0; r.plantL=plantSide<0?pl:0;
    flat(g,dt);
    r.fall=U.damp(r.fall,state==FALL?1:0,7,dt); if(r.fall>.02f){ float q=r.fall, sg=side==0?1:side; r.lean=U.mix(r.lean,sg*1.22f,q); r.h=U.mix(r.h,.66f,q); r.edgeL=U.mix(r.edgeL,sg*.55f,q); r.edgeR=U.mix(r.edgeR,sg*.75f,q); r.twist=U.mix(r.twist,sg*.5f,q); r.pitch=U.mix(r.pitch,.62f,q); r.ang=U.mix(r.ang,.05f*sg,q); r.liftL=q*.10f; r.liftR=q*.05f; r.wedge=-.18f*q; } else r.liftL=r.liftR=0; }
  /** poling and skating where the hill is flat. The poles stand still in the snow while the skier moves past them, so the faster it goes the shorter the push. One cycle takes a little over a second, as measured on good skiers at these speeds */
  void flat(boolean g,float dt){ float on=g&&brakeS<.2f?U.ss(.03f,.22f,pushS)*(1-U.ss(.25f,.6f,Math.abs(steer))):0; r.pole=U.damp(r.pole,on,on>r.pole?5:7,dt); r.skate=U.damp(r.skate,on*U.ss(3.2f,4.6f,speed),2.5f,dt); if(r.pole<.02f){ r.pole=r.skate=0; r.cyc=.72f; return; }
    r.cyc+=dt/U.mix(1.45f,1.15f,U.ss(2,6.5f,speed)); if(r.cyc>1000) r.cyc-=1000; float u=r.cyc-(float)Math.floor(r.cyc), press=U.ss(0,Body.PUSH,u)*(1-U.ss(Body.PUSH+.10f,.88f,u)), k=r.pole; r.pitch+=(U.mix(.34f,1.02f,press)-r.pitch)*k; r.h+=(U.mix(.868f,.775f,press)-r.h)*k; r.fa+=(U.mix(.75f,-.1f,press)-r.fa)*k; r.twist*=1-k; r.plantL*=1-k; r.plantR*=1-k; r.arms*=1-k;
    if(r.skate>.01f){ float q=r.skate; r.wR+=(.5f+.46f*U.cl(1.7f*U.sin((u+.07f)*2*U.PI),-1,1)-r.wR)*q; r.wedge=-.24f*q; r.h-=.03f*q; r.headYaw*=1-q; } }
  // ---- simple pilots
  int gi=0; final V tq=new V(); /** skis the gates the way a careful skier does: slows down before a turn that is too tight for the speed */ public void pilotGates(){ while(gi<H.gates.size()&&H.gates.get(gi)[4]<prog+1.0f) gi++; float tx,tz; if(gi<H.gates.size()){ float[] g=H.gates.get(gi); float in=g[3]*(g[2]*.30f); tx=g[0]-in*U.cos(g[5]); tz=g[1]-in*U.sin(g[5]); if(gi+1<H.gates.size()&&g[4]-prog<7){ float[] q=H.gates.get(gi+1); float k=1-(g[4]-prog)/7; tx=U.mix(tx,q[0],k*.40f); tz=U.mix(tz,q[1],k*.40f);} } else { H.at(prog+30,0,tq); tx=tq.x; tz=tq.z; }
    aim(tx,tz,1); float dx=tx-p.x,dz=-(tz-p.z),x=dx*U.sin(travel)+dz*U.cos(travel),y=dx*U.cos(travel)-dz*U.sin(travel), k=2*Math.abs(y)/Math.max(x*x+y*y,60); float a=k*speed*speed; if(gi>0&&gi<H.gates.size()){ float[] g=H.gates.get(gi),o=H.gates.get(gi-1); float ex=g[0]-o[0],ez=g[1]-o[1],h=(g[5]+o[5])*.5f, d=Math.abs(ex*U.cos(h)+ez*U.sin(h)), L=Math.abs(ex*U.sin(h)-ez*U.cos(h)); a=Math.max(a,Math.max(d-g[2]*.5f,0)*4/(L*L+d*d)*speed*speed); } brake=speed>7&&(brake?a>6||speed>13:(a>10||speed>17)&&Math.abs(ry)<.7f); }
  /** steer towards a point on the snow */
  public void aim(float tx,float tz,float gain){ float dx=tx-p.x,dz=-(tz-p.z); float f=Math.max(dx*U.sin(ref)+dz*U.cos(ref),2), r=dx*U.cos(ref)-dz*U.sin(ref); float want=(float)Math.atan2(r,f); float cur=speed>2?U.wrap(travel-ref)*.7f+ry*.3f:ry; inSteer=U.cl((want-cur)*2.6f*gain,-1,1); if(Math.abs(inSteer)<.12f) inSteer=0; }
}
