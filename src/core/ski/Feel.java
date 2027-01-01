package ski;
import java.util.Locale;
/** What a move feels like: the arc that shows how far the ski is bent, the words, the kick in the picture, the sound and the shake in the hand. Sim decides what happened, this makes it felt. */
final class Feel {
  final App a; final V p=new V(),q=new V();
  /** the picture: pushed forward by a good move, pressed down by a bent ski, rolled into the turn, shaken by a bad one */ /** speed when the ski sprang back, and the most since: the words count what it really brought */ float v0=-1,vt; float kick,sink,roll,rough; /** how fast time runs while a first move is being taught */ float slow=1;
  String word="",small=""; int wc; float wT=9,glow;
  /** this run */ int just,good,early,late,clean,lands,best; int kept; boolean record; int[] lastRel=new int[6]; int relN;
  /** moves done right so far, ever: turns, jumps. The first few are taught in slow motion */ int know,knowJ,knowI,knowS,knowB; float buzzT,tickT; boolean wasRipe; float side=1,show,told=-20; float[] near; boolean nearSaid,endSaid; float fl=-9;
  Feel(App a){ this.a=a; }
  int kv(String k){ return Integer.parseInt(a.host.get(k,"0")); }
  void start(boolean on){ know=kv("know");knowJ=kv("knowJ");knowI=kv("knowI");knowS=kv("knowS");knowB=kv("knowB"); kick=sink=roll=rough=glow=show=0; slow=1; wT=9; wasRipe=false; told=a.time-20; fl=-9; near=null; endSaid=false; if(on) return; just=good=early=late=clean=lands=best=relN=0; record=false; java.util.Arrays.fill(lastRel,0); kept=kv("row"+App.key(a.run)); }
  void learn(String k,int v){ a.host.put(k,""+v); }
  void say(String w,String s,int c){ word=w; small=s; v0=-1; wc=c; wT=0; }
  static String plus(float v){ int k=Math.round(v*3.6f); return k>0?"+"+k+" km/h":""; }
  /** after every step of the physics */
  void step(Sim m){ Snd s=a.snd;
    if(m.rel>0){ lastRel[relN++%6]=m.rel; float pan=-m.popDir*.5f, k=U.c01(m.relPow);
      if(m.rel==3){ just++; kick=Math.max(kick,.55f+.45f*k); glow=1; say("",row(m),Ui.YEL); v0=vt=m.speed; s.swish(.85f+.75f*k,pan,.42f); s.play(Snd.SPRING,.5f+.5f*k); a.pulse(App.JUST,.7f+.3f*k); a.r.puffs.fan(a.me,m,m.popDir,.6f+.4f*k); if(know<9) learn("know",++know); }
      else if(m.rel==2){ good++; kick=Math.max(kick,.35f*k+.12f); glow=.5f; say("",row(m),Ui.WHITE); v0=vt=m.speed; s.swish(.40f+.45f*k,pan,.32f); a.pulse(App.GOOD,.45f); a.r.puffs.fan(a.me,m,m.popDir,.35f*k); if(know<9) learn("know",++know); }
      else if(m.rel==1){ early++; say("Too early","",0xffdbe4f0); s.play(Snd.DULL,.6f); a.pulse(App.WEAK,.2f); }
      else if(m.speed>18.5f&&m.ice<.1f) say("Slowed down","",0xffdbe4f0); else { late++; rough=Math.max(rough,.5f); say("Too late","",0xffff9a8a); a.r.puffs.fan(a.me,m,-m.popDir,.85f); s.play(Snd.CHATTER,.8f); a.pulse(App.WEAK,.6f); } }
    if(m.state==Sim.AIR&&m.airT>.2f&&a.toast.startsWith("A bump")) a.toastT=Math.min(a.toastT,.2f); if(m.hop){ s.swish(.35f,0,.25f); s.play(Snd.SPRING,.6f); a.pulse(App.GOOD,.6f); kick=Math.max(kick,.3f); }
    if(m.tap>0){ s.swish(m.tap==3?.55f:.35f,m.tapD*.6f,.38f); a.pulse(App.GOOD,m.tap==3?.55f:.3f); kick=Math.max(kick,m.tap==3?.28f:.12f); if(m.tap==3){ glow=.5f; if(knowS<6) learn("knowS",++knowS); } }
    if(m.land>0){ float k=U.cl(m.lastAir,0,1.5f); if(m.land<4) lands++; if(m.land==3){ clean++; kick=Math.max(kick,.5f+.3f*k); glow=1; say("Perfect landing",String.format(Locale.US,"%.1f s in the air",m.lastAir),Ui.YEL); s.swish(.8f,0,.5f); a.pulse(App.JUST,.9f); if(knowJ<6) learn("knowJ",++knowJ); } else if(m.land==2){ say("Good landing",String.format(Locale.US,"%.1f s in the air",m.lastAir),Ui.WHITE); a.pulse(App.THUD,.6f); } else if(m.land==1){ rough=1; say("Rough landing","",0xffff9a8a); s.play(Snd.CHATTER,1); a.pulse(App.THUD,1); } else { kick=Math.max(kick,.4f); glow=.7f; say("Soaked up",row(m),Ui.YEL); s.swish(.5f,0,.4f); a.pulse(App.GOOD,.6f); } }
    if(m.row>best){ best=m.row; if(best>kept&&best>=3){ kept=best; record=true; a.host.put("row"+App.key(a.run),""+best); } } }
  /** a brush passed on the right side; full: every one of its set */
  void brush(boolean full,int n,float w){ a.snd.swish(full?.7f:.28f,w*.6f,full?.4f:.2f); a.pulse(full?App.JUST:App.GOOD,full?.8f:.35f); kick=Math.max(kick,full?.5f:.10f); if(full){ glow=1; say("All "+n+" brushes","",Ui.YEL); a.snd.play(Snd.SPRING,.7f); if(knowB<4) learn("knowB",++knowB); } }
  String row(Sim m){ return m.row>1?m.row+" in a row":""; }
  /** once per picture */
  void frame(Sim m,float dt){ kick=U.damp(kick,0,4.2f,dt); rough=U.damp(rough,0,5,dt); glow=U.damp(glow,0,2.2f,dt); wT+=dt; if(v0>=0){ vt=Math.max(vt,m.speed); word=plus(vt-v0); } boolean g=m.state==Sim.GROUND; float b=m.charge; sink=U.damp(sink,g?.9f*b+.8f*m.legs+.5f*U.c01(m.load-1.2f):0,9,dt); roll=U.damp(roll,m.lean*U.ss(4,16,m.speed),6,dt); boolean ripe=m.ripe>.85f; if(Math.abs(m.steer)>.3f) side=Math.signum(m.steer); show=U.damp(show,g&&b>.12f&&m.brakeS<.2f&&!a.finished?1:0,show<.5f?12:7,dt);
    float bad=g?Math.max(Math.max(m.over,m.ice*.7f*U.ss(3,9,m.speed)),Math.max(U.ss(.35f,1,m.wob),.8f*m.brakeS*U.ss(2,8,m.speed))):0; rough=Math.max(rough,bad*.45f);
    // in the hand: small ticks that grow as the ski bends, one clear click when it is time, a rattle when the skis slip
    if(ripe&&!wasRipe&&b>.35f){ a.pulse(App.CLICK,.6f); a.snd.play(Snd.RIPE,1); buzzT=.09f; } wasRipe=ripe; buzzT-=dt; if(buzzT<=0){ if(bad>.25f){ a.pulse(App.TICK,.25f+.6f*bad); buzzT=.055f; } else if(b>.15f&&g&&!ripe&&Math.abs(m.steer)>.4f){ a.pulse(App.TICK,.05f+.28f*b); buzzT=U.mix(.15f,.075f,b); } }
    tickT-=dt; if(tickT<=0&&m.wob>.35f){ tickT=U.mix(.16f,.08f,m.wob); a.snd.play(Snd.DULL,.4f+.9f*m.wob); }
    // the first moves are taught with time almost standing still
    float to=1; if(!a.finished&&g&&know<3&&m.charge>.35f&&m.ripe>.55f) to=.22f; if(!a.finished&&m.state==Sim.AIR&&knowJ<2&&m.airT>.15f&&m.down<.34f&&!m.press) to=.30f; slow=U.damp(slow,to,to<slow?22:9,dt);
    ahead(m); }
  /** what lies ahead: a roll or ice */
  void ahead(Sim m){ if(m.wob>.28f&&!a.finished&&a.time-fl>6){ fl=a.time; a.tip("Your skis flutter","Press a side: an edge holds them steady",2,2); } if(!a.tips||a.finished||m.state!=Sim.GROUND||a.toastT>0||a.guide.card||a.time-told<4||m.speed<5) return; float lat=m.H.lat(m.p.x,m.p.z,m.prog); if(knowJ<3) for(float[] r:m.H.rolls){ float d=r[5]-m.prog; if(d>8&&d<14+2.6f*m.speed&&Math.abs(lat-r[6])<r[3]+2){ a.tip("A bump ahead","Press both sides, let go on the blue line",0,2.4f); told=a.time; return; } }
    if(knowI<3) for(float[] r:m.H.ice){ float d=r[5]-r[3]-m.prog; if(d>4&&d<10+2.4f*m.speed&&Math.abs(lat-r[6])<r[4]+5){ a.tip("Ice ahead","Finish your turn before it and glide across",0,2.6f); told=a.time; learn("knowI",++knowI); return; } }
    if(!endSaid&&!a.race&&!(a.trip&&a.run==90)&&m.H.len-m.prog<115&&m.speed>12){ endSaid=true; if(a.toastT<=0){ a.tip("The run ends soon","Finish your turns across the hill to slow down",0,2.8f); told=a.time; return; } }
    if(knowB<3&&m.state==Sim.GROUND&&wT>1.05f&&!a.race&&!a.coach&&a.brush.next<a.brush.q.length){ float[] b=a.brush.q[a.brush.next]; float d=b[4]-m.prog; boolean roll=false; for(float[] q:m.H.rolls) if(q[5]-m.prog>-6&&q[5]-m.prog<50) roll=true; /* one thing at a time: first the bump, then the brushes */ if(!roll&&b[5]==1&&d>10&&d<16+2.4f*m.speed){ a.tip("Brushes ahead","Ski round each one: the first stands on your "+(b[3]>0?"right":"left"),0,2.8f); told=a.time; return; } }
    if(knowS<4&&m.steep()<.07f&&m.speed<8.5f&&m.time>4){ a.tip("Flat part","Press left, right, left, right to skate",0,2.8f); told=a.time+9; return; }
    int e=0,l=0; for(int v:lastRel){ if(v==1)e++; if(v==4)l++; } if(relN>=6&&a.time-told>14){ if(e>=4){ a.tip("You let go too soon","Hold until the arc turns gold",0,2.8f); told=a.time; java.util.Arrays.fill(lastRel,0); relN=0; } else if(l>=4){ a.tip("You hold on too long","Let go at gold. Hold on only to slow down",0,2.8f); told=a.time; java.util.Arrays.fill(lastRel,0); relN=0; } } }
  /** the arc beside the skier, and the words over them */
  void hud(Sim m){ Ui ui=a.ui; V hp=a.me.b.pelvis; p.set(hp.x,hp.y,hp.z); if(!a.pj(p,q)) return; float u=ui.H*.62f/Math.max(2.5f,q.z), x=q.x,y=q.y; /* one metre on the screen at the skier */ float R=u*1.28f;
    if(show>.02f){ float b=m.best()/U.DEG,w=Math.max(b/32,.62f),phi=m.ry*side/U.DEG, more=m.slack(), full=2*b+26*w+more, at=U.c01((phi+b)/full), g0=(2*b-7*w)/full,g1=(2*b+9*w+more)/full; float A0=.95f,A1=-.95f; boolean gold=m.ripe>.85f,red=m.over>.12f; int c=red?Ui.BAD:gold?Ui.YEL:Ui.WHITE; float wd=U.cl(u*.085f,7,15)*(gold?1.35f:1);
      arc(x,y,R,A0,A1,wd+6,Ui.alpha(0xff101a2a,.42f*show)); arc(x,y,R,U.mix(A0,A1,g0),U.mix(A0,A1,g1),wd,Ui.alpha(Ui.YEL,(gold?.55f:.38f)*show)); arc(x,y,R,A0,U.mix(A0,A1,at),wd*(.45f+.55f*m.charge),Ui.alpha(c,.95f*show));
      if(know<3&&!a.finished){ String t=red?"Let go":gold||m.ripe>.55f?"Let go now":"Hold"; float z=gold?44:34,tw=ui.tw(t,z,1)+40,tx=x+side*(R+30)+(side<0?-tw:0); tx=U.cl(tx,ui.insL+20,ui.W-ui.insR-20-tw); ui.rect(tx,y-z*.75f,tw,z*1.5f,16,Ui.alpha(gold?Ui.YEL:0xff101a2a,.92f*show)); ui.text(t,tx+tw/2,y+z*.34f,z,1,Ui.alpha(gold?Ui.INK:Ui.WHITE,show),1); } }
    if(m.state==Sim.AIR&&m.airT>.12f&&m.down<.9f){ /* a ring that closes as the snow comes up: bend the legs when it reaches the skis */ float k=U.c01(m.down/.9f); p.set(m.p.x,m.p.y,m.p.z); if(a.pj(p,q)){ float r=u*(.55f+1.6f*k); boolean now=m.down<.36f; ui.ring(q.x,q.y,r,now?7:4,Ui.alpha(m.press?Ui.GOOD:now?Ui.YEL:Ui.WHITE,.9f*(1-k*.6f))); if(knowJ<3&&now&&!m.press){ String t="Press both"; float tw=ui.tw(t,40,1)+40; ui.rect(x-tw/2,y-u*2.0f-34,tw,62,16,0xeeffc83d); ui.text(t,x,y-u*2.0f+12,40,1,Ui.INK,1); } } }
    if(wT<1.05f&&word.length()>0){ float in=U.c01(wT*11),out=1-U.ss(.62f,1.05f,wT),z=(wc==Ui.YEL?46:wc==Ui.WHITE?36:32)*(1.25f-.25f*in),yy=y-u*1.55f-34*U.ss(0,1,wT); yy=Math.max(yy,235-ui.M); float free=a.toastT>.1f?a.toastB+z*.95f+10:0; /* under a tip, and beside the skier when there is no room over the head */ if(yy<free){ yy=free; if(yy>y-u*1.2f) x+=ui.tw(word,z,1)*.5f+u*.75f; } { float bw=Math.max(ui.tw(word,z,1),small.length()>0?ui.tw(small,z*.55f,1):0)+34,bh=small.length()>0?z*1.72f:z*1.25f; ui.rect(x-bw/2,yy-z*.95f,bw,bh,14,Ui.alpha(0xff101a2a,.58f*in*out)); } glow(word,x,yy,z,wc,in*out); if(small.length()>0) glow(small,x,yy+z*.72f,z*.55f,Ui.WHITE,in*out); } }
  void glow(String t,float x,float y,float z,int c,float al){ a.ui.text(t,x+1.5f,y+2.5f,z,1,Ui.alpha(0xff081428,.75f*al),1); a.ui.text(t,x-1,y-1,z,1,Ui.alpha(0xff081428,.35f*al),1); a.ui.text(t,x,y,z,1,Ui.alpha(c,al),1); }
  void arc(float x,float y,float R,float f,float t,float w,int c){ int n=Math.max(1,(int)Math.ceil(Math.abs(t-f)*9)); for(int i=0;i<n;i++){ float s=U.mix(f,t,i/(float)n),e=U.mix(f,t,(i+1)/(float)n); a.ui.line(x+side*R*U.cos(s),y+R*U.sin(s),x+side*R*U.cos(e),y+R*U.sin(e),w,c); } }
  /** under the speed: how well it flows */
  void flow(float x,float y,float w,Sim m){ Ui ui=a.ui; ui.rect(x,y,w,12,6,0xcc101a2a); if(m.flow>.02f) ui.rect(x+2,y+2,Math.max(8,(w-4)*m.flow),8,4,m.flow>.75f?Ui.YEL:Ui.WHITE); }
  // ---- lines across the rolls and the icy patches, laid once for a run
  void ground(Hill H,Mark k){ k.begin(); V u=new V(),v=new V(),w=new V(),z=new V(); for(float[] r:H.rolls){ float c=U.cos(r[2]),s=U.sin(r[2]),e=r[3]-1.9f; u.set(s,0,-c); for(float t=-e;t<e-.5f;t+=1){ v.set(r[0]+c*t,0,r[1]+s*t); w.set(r[0]+c*Math.min(t+1,e),0,r[1]+s*Math.min(t+1,e)); k.band(H,v,u,1,w,u,1,.13f,0,t,t+1); } }
    for(float[] r:H.ice){ float c=U.cos(r[2]),s=U.sin(r[2]),L=r[3]*1.25f,B=r[4]*1.25f,st=1.3f; for(float i=-L;i<L;i+=st) for(float j=-B;j<B;j+=st) k.patch(H,r,r[0]+s*i+c*j,r[1]-c*i+s*j,s*st,-c*st,c*st,s*st); } k.end(); }
}
