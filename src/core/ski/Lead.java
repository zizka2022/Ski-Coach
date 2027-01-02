package ski;
/** Skiing behind the coach: the coach skis round turns ahead, a blue line shows where, a yellow mark shows each place to change sides. Every turn is compared with the coach's. */
final class Lead {
  final App a; final Skier sk=new Skier(0); Puppet pup; Hill H; float[] amp,mid; int N; boolean on; float cs,cv,br; final V p0=new V(),p1=new V();
  /** the turn the skier is in now: its number, where it began, how far off the line, where they changed sides */
  int k=-1; float begun,err,errN,sw,swing; boolean has,got; int hold; float into=-99; public int good,all,row; float lateSum,errSum; int lateN; final int[] last=new int[8]; int told,kindSaid; float said=-9;
  Lead(App a){ this.a=a; sk.kit(new int[]{0xffd426,0x16233c,0x16233c,0xffd426,0x1b1f27,0xffffff}); }
  void clear(){ good=all=row=told=kindSaid=0; lateSum=errSum=0; lateN=0; java.util.Arrays.fill(last,0); said=-9; }
  /** lays the line from the top to the end of the run: turns round a smoothed middle line, then rounded until no turn is tighter than an instructor would ski */
  static final float TIGHT=10; float[] X,Z;
  void start(Hill h,float from){ line(h,from,1); pup=new Puppet(h,sk); cs=from+10; cv=0; br=0; k=-1; has=false; laid=-99; sk.visible=true; next(from); on=true; }
  /** quick: 1 for the coach's round turns, less for shorter ones */
  void line(Hill h,float from,float quick){ H=h; N=h.len+80; float[] phi=new float[N+1]; amp=new float[N+1]; mid=new float[N+1]; X=new float[N+1]; Z=new float[N+1]; float[] g=new float[N+1]; for(int s=0;s<=N;s++){ float q=Math.min(s,h.len); g[s]=(high(q-9)-high(q+15))/24; } g=smooth(g,12);
    // the middle of the run without its corners. Past the finish it goes straight on
    int E=h.len-3; float[] cx=new float[N+1],cz=new float[N+1]; for(int s=0;s<=E;s++){ H.at(s,0,p0); cx[s]=p0.x; cz[s]=p0.z; } float ex=(cx[E]-cx[E-12])/12,ez=(cz[E]-cz[E-12])/12; for(int s=E+1;s<=N;s++){ cx[s]=cx[E]+ex*(s-E); cz[s]=cz[E]+ez*(s-E); } cx=smooth(cx,9); cz=smooth(cz,9);
    float[] raw=new float[N+1],len=new float[N+1]; for(int s=0;s<=N;s++){ float st=U.ss(.10f,.34f,g[s]),L=U.mix(32,42,st)*quick,slim=U.mix(.22f,.31f,st),A=L*slim,room=H.hw(Math.min(s,h.len))*.58f; if(A>room){ A=room; L=Math.max(29*quick,A/slim); } if(s>h.len-26) A=0; raw[s]=A*U.ss(from+8,from+46,s)*U.ss(20,48,bow(cx,cz,s))*U.ss(Flats.EASY,Flats.EASY+.045f,g[s]); len[s]=L; } amp=smooth(raw,9); len=smooth(len,9);
    for(int s=1;s<=N;s++) phi[s]=phi[s-1]+U.PI/len[s]*U.ss(.6f,2.5f,amp[s]);
    for(int s=0;s<=N;s++){ int a=Math.max(0,s-2),b=Math.min(N,s+2); float dx=cx[b]-cx[a],dz=cz[b]-cz[a],l=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f,o=-amp[s]*U.sin(phi[s]); X[s]=cx[s]-dz/l*o; Z[s]=cz[s]+dx/l*o; } X=smooth(X,2.2f); Z=smooth(Z,2.2f); round(from); count(); kinds();
    for(int s=0;s<=N;s++){ float q=Math.min(s,h.len); mid[s]=H.lat(cx[s],cz[s],q); } }
  /** a running average with a bell curve of this width in metres. The ends stay where they are */
  static float[] smooth(float[] q,float w){ int n=q.length,r=Math.round(w*3); float[] k=new float[r+1],o=new float[n]; for(int i=0;i<=r;i++) k[i]=(float)Math.exp(-i*i/(2*w*w)); for(int s=0;s<n;s++){ float v=q[s]*k[0],c=k[0]; for(int i=1;i<=r;i++){ float a=s-i>=0?q[s-i]:2*q[0]-q[Math.min(n-1,i-s)],b=s+i<n?q[s+i]:2*q[n-1]-q[Math.max(0,2*(n-1)-s-i)]; v+=(a+b)*k[i]; c+=2*k[i]; } o[s]=v/c; } return o; }
  /** the radius of the middle line near metre s. Where the run itself bends hard, that bend is the turn */
  static float bow(float[] x,float[] z,int s){ int a=Math.max(0,s-10),b=Math.min(x.length-1,s+10),m=(a+b)/2; float x0=x[m]-x[a],z0=z[m]-z[a],x1=x[b]-x[m],z1=z[b]-z[m]; return ((float)(Math.sqrt(x0*x0+z0*z0)+Math.sqrt(x1*x1+z1*z1))/2)/(Math.abs((float)Math.atan2(x0*z1-z0*x1,x0*x1+z0*z1))+1e-4f); }
  /** opens turns that are tighter than TIGHT and keeps clear of lift towers on the piste */
  void round(float from){ float[] t=a.r.towers,w=new float[N+1]; for(int go=0;go<300;go++){ boolean any=false; int wd=7+go/12; java.util.Arrays.fill(w,0); for(int i=3;i<N-2;i++) if(bend(i)>1/TIGHT){ any=true; for(int j=Math.max(1,i-wd);j<=Math.min(N-1,i+wd);j++) w[j]=Math.max(w[j],1-Math.abs(j-i)/(wd+1f)); }
      for(int rep=0;rep<6&&any;rep++){ float px=X[0],pz=Z[0]; for(int i=1;i<N;i++){ float mx=(px+X[i+1])/2-X[i],mz=(pz+Z[i+1])/2-Z[i]; px=X[i]; pz=Z[i]; X[i]+=mx*w[i]*.8f; Z[i]+=mz*w[i]*.8f; } }
      for(int q=0;q+1<t.length;q+=2){ int at=-1; float b=4.6f*4.6f; for(int i=0;i<=N;i++){ float dx=X[i]-t[q],dz=Z[i]-t[q+1],d=dx*dx+dz*dz; if(d<b){ b=d; at=i; } } if(at<2||at>N-3) continue; any=true; float d=(float)Math.sqrt(b),nx=-(Z[at+2]-Z[at-2]),nz=X[at+2]-X[at-2],l=(float)Math.sqrt(nx*nx+nz*nz)+1e-5f; float sd=(X[at]-t[q])*nx+(Z[at]-t[q+1])*nz>=0?1:-1,m=(4.9f-d)*sd/l; for(int i=Math.max(0,at-60);i<=Math.min(N,at+60);i++){ float e=m*(float)Math.exp(-(i-at)*(i-at)/(2f*20*20)); X[i]+=nx*e; Z[i]+=nz*e; } }
      if(!any) break; } }
  /** how sharply the line bends at metre i: one over the radius */
  float bend(int i){ float x0=X[i]-X[i-3],z0=Z[i]-Z[i-3],x1=X[i+3]-X[i],z1=Z[i+3]-Z[i]; float d=(float)(Math.sqrt(x0*x0+z0*z0)+Math.sqrt(x1*x1+z1*z1))/2+1e-4f; return Math.abs((float)Math.atan2(x0*z1-z0*x1,x0*x1+z0*z1))/d; }
  /** height of the hill itself, without the rolls on it */ float high(float s){ H.at(s,0,p0); float y=H.y(p0.x,p0.z); for(float[] r:H.rolls) y-=Hill.bump(r,p0.x,p0.z); return y; }
  static float lerp(float[] q,float s){ s=U.cl(s,0,q.length-1.001f); int i=(int)s; return U.mix(q[i],q[i+1],s-i); }
  /** how far this point is from the line near s */
  float away(float x,float z,float s){ float b=1e9f; for(int i=Math.max(0,(int)s-9);i<Math.min(N,(int)s+10);i++){ float ex=X[i+1]-X[i],ez=Z[i+1]-Z[i],t=U.c01(((x-X[i])*ex+(z-Z[i])*ez)/(ex*ex+ez*ez+1e-6f)),dx=x-X[i]-ex*t,dz=z-Z[i]-ez*t; b=Math.min(b,dx*dx+dz*dz); } return (float)Math.sqrt(b); }
  /** the turns in the finished line: where each begins and ends, and which way it goes (+1 right, -1 left) */
  final java.util.ArrayList<float[]> turns=new java.util.ArrayList<float[]>();
  void count(){ turns.clear(); float a=0,from=0; int g=0; for(int i=3;i<=N-3;i++){ float x0=X[i]-X[i-3],z0=Z[i]-Z[i-3],x1=X[i+3]-X[i],z1=Z[i+3]-Z[i],c=(float)Math.atan2(x0*z1-z0*x1,x0*x1+z0*z1)/3; int w=c>.006f?1:c<-.006f?-1:0; if(w!=g||i==N-3){ if(g!=0&&Math.abs(a)>13*U.DEG&&i-from>8&&from<H.len) add(from,i,g); g=w; from=i; a=0; } a+=c; } }
  void add(float from,float to,int w){ float[] q=turns.isEmpty()?null:turns.get(turns.size()-1); if(q!=null&&q[2]==w&&from-q[1]<14){ q[1]=to; return; } if(q!=null&&from-q[1]<14){ float m=(from+q[1])/2; q[1]=m; from=m; } turns.add(new float[]{from,to,w,0}); }
  /** which turns the coach skids: where it is steep, narrow or icy. All others are carved */
  void kinds(){ for(float[] q:turns){ float a=q[0],b=Math.min(q[1],H.len),m=(a+b)/2,fall=(high(a)-high(b))/Math.max(1,b-a); float ice=0; for(float[] r:H.ice) if(r[5]+r[3]>a&&r[5]-r[3]<b){ at(r[5],p0); if(Math.abs(H.lat(p0.x,p0.z,r[5])-r[6])<r[4]+1) ice=1; } float st=fall/(float)Math.sqrt(1+fall*fall); q[3]=Sim.place(st,H.hw(m),ice,13)>=0?0:ice>.3f?3:st>.32f?1:2; } }
  /** does the coach skid at s? */ boolean skids(float s){ int i=turn(s); return i>=0&&turns.get(i)[3]>.5f&&s<=turns.get(i)[1]+1; }
  /** the number of the turn at s, or of the last one before it; -1 above the first */
  int turn(float s){ int i=-1; while(i+1<turns.size()&&turns.get(i+1)[0]<=s) i++; return i; }
  /** the way the line turns at s: +1 right, -1 left, 0 straight on */
  int dir(float s){ int i=turn(s); return i<0||s>turns.get(i)[1]?0:(int)turns.get(i)[2]; }
  /** the next place after s where the line begins a turn, or -1 */
  float change(float s){ int i=turn(s)+1; return i<turns.size()?turns.get(i)[0]:-1; }
  /** how far across the hill the line points where the turn to side d near s ends, so that the skis are ready to let go where the coach changes. 0 where there is no such turn */
  float across(float s,int d){ if(d==0) return 0; int i=turn(s); if(i>0&&turns.get(i)[2]!=d&&s-turns.get(i)[0]<12) i--; if(i<0||turns.get(i)[2]!=d) return 0; float e=turns.get(i)[1]; at(e-2,p0); float x=p0.x,z=p0.z; at(e+2,p0); return U.cl(U.wrap((float)Math.atan2(p0.x-x,z-p0.z)-H.dir(e))*d*EASE,11*U.DEG,42*U.DEG); } static final float EASE=.85f;
  void at(float s,V o){ float x=Pace.curve(X,s,0),z=Pace.curve(Z,s,0); o.set(x,H.y(x,z),z); }
  void next(float s){ err=errN=0; swing=0; begun=s; k=turn(s); has=k>=0&&s<turns.get(k)[1]; got=has&&hold!=0&&hold==dir(s); sw=into; } float amp(float s){ return lerp(amp,s); }
  void step(float dt){ if(!on) return; Sim m=a.sim; float s=m.prog, along=Math.max(0,m.v.x*U.sin(m.ref)-m.v.z*U.cos(m.ref)), want=8+.42f*m.speed, gap=cs-s;
    // once you have left the coach well behind, the coach is waiting further down
    if(gap<-22&&!a.finished&&s+70<H.len){ cs=s+55+along; cv=Math.min(along,12); pup.on=false; if(a.tips&&!a.quest.on&&a.toastT<=0){ a.tip("You passed the coach","Slow down and follow the blue line",0,3); said=a.time; } }
    // the coach keeps a few metres ahead, and waits if you fall behind
    float v=U.cl(along+(want-gap)*.55f,gap>want+14?0:2.5f,17); if(a.finished) v=0; cv+=U.cl(v-cv,-4.5f*dt,3.5f*dt); if(cs>H.len+22) cv=Math.max(0,cv-6*dt); br=U.damp(br,cv<1.2f&&cs>20?1:0,3,dt); float e=.7f; at(cs-e,p0); float x0=p0.x,z0=p0.z; at(cs+e,p0); float x1=p0.x,z1=p0.z,c=cv/U.cl((float)Math.hypot(x1-x0,z1-z0)/(2*e),.3f,1); cs=Math.min(cs+c*dt,N-3); at(cs-e,p0); x0=p0.x; z0=p0.z; at(cs+e,p0); x1=p0.x; z1=p0.z; at(cs,p0); float vx=(x1-x0)/(2*e)*c,vz=(z1-z0)/(2*e)*c,ax=(x0+x1-2*p0.x)/(e*e)*c*c,az=(z0+z1-2*p0.z)/(e*e)*c*c; float flat=(1-U.ss(1,3,amp(cs)))*U.ss(.8f,2,cv)*(1-U.ss(7.5f,9,cv)); pup.brush=skids(cs+.15f*cv)?1:0; pup.go(p0.x,p0.z,vx,vz,ax,az,cs,flat,br,dt);
    if(a.camE!=null){ float ex=p0.x-a.camE.x,ez=p0.z-a.camE.z; sk.visible=ex*ex+ez*ez>6; } a.r.trails.lay(15,sk,H); a.r.puffs.spray(sk,dt,cv*.8f);
    if(a.finished||m.state==Sim.FALL){ if(m.state==Sim.FALL) has=false; return; }
    m.with=across(s,hold);
    // your turn beside the coach's. hold: the side you steer to now, into: where you began to
    int h=m.steer>.2f?1:m.steer<-.2f?-1:hold; if(h!=hold){ hold=h; into=s; }
    if(turn(s)!=k){ if(has&&s-begun>8) judge(s); next(s); } else if(has&&s>turns.get(k)[1]){ if(s-begun>8) judge(s); has=false; } if(has){ int d=dir(s); float l=H.lat(m.p.x,m.p.z,s); err+=away(m.p.x,m.p.z,s)*dt; errN+=dt; swing=Math.max(swing,-d*(l-lerp(mid,s))); if(!got&&hold==d){ got=true; sw=into; } } }
  void judge(float s){ Sim m=a.sim; float e=err/Math.max(.01f,errN),T=Math.max(.3f,errN),v=(s-begun)/T, late=got?(sw-begun)/v:9, line=Math.max(1,amp((s+begun)/2)); boolean ok=e<3.1f&&late<.95f&&late>-1.3f; all++; if(ok){ good++; row++; } else row=0; for(int i=0;i<7;i++) last[i]=last[i+1]; last[7]=ok?2:e<4.5f?1:-1; errSum+=e; if(late<5){ lateSum+=late; lateN++; }
    if(a.quest.on||!a.tips||a.time-said<5.5f||a.toastT>0) return; String t=null,b=""; int kind=0; int d=(int)turns.get(k)[2];
    if(ok&&turns.get(k)[3]>.5f&&a.feel.cut>.75f&&m.carved>.8f&&kindSaid<3){ kindSaid++; t="The coach skidded that one"; b=new String[]{"","It was steep","It was narrow","It was icy"}[(int)turns.get(k)[3]]+": pull your thumb down while you hold"; }
    else if(ok){ if(row==2&&told<1){ told=1; t="That's it"; b="You change sides where the coach does"; kind=1; } else if(row==5||row==10||row==20||row==30||row==50){ t=row+" turns with the coach"; kind=1; } }
    else if(late>5){ t="Turn with the coach"; b="Hold the "+(d>0?"right":"left")+" side to turn "+(d>0?"right":"left"); }
    else if(late>.95f){ t="Change sides sooner"; b=String.format(java.util.Locale.US,"You were %.1f s behind the yellow mark",late); }
    else if(late<-1.3f){ t="Wait for the yellow mark"; b=String.format(java.util.Locale.US,"You changed sides %.1f s too soon",-late); }
    else if(line>3&&swing>line+3){ t="Change sides at the mark"; b="You went past the line before you turned"; }
    else if(line>3&&swing<line*.45f){ t="Hold the turn longer"; b="Let the skis take you out to the blue line"; }
    else { t="Look at the line, not your skis"; b="Your skis go where you look"; }
    if(t!=null){ a.tip(t,b,kind,3); said=a.time; } }
  // ---- what is drawn
  final V q9=new V(),q0=new V(),q1=new V(),a0=new V(),a1=new V(); float laid=-99; void lay(){ Sim m=a.sim; if(Math.abs(m.prog-laid)<.5f) return; laid=m.prog; Mark k=a.r.mark; k.begin(); float from=m.prog-7,to=Math.min(m.prog+78,H.len); boolean first=true; float wide=skids(from)?1:0; for(float s=(float)Math.floor(from/.5f)*.5f;s<=to;s+=s<m.prog+22?.5f:1){ at(s,q1); at(s+.4f,a1); float x=a1.x,z=a1.z; at(s-.4f,a1); float dx=x-a1.x,dz=z-a1.z,l=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f; a1.set(-dz/l,0,dx/l); float al=U.ss(from,from+4,s)*(1-U.ss(m.prog+45,m.prog+78,s)); if(!first) { /* a thin line where the coach carves, a wide band where the coach skids */ wide+=U.cl((skids(s)?1:0)-wide,-.25f,.25f); k.band(H,q0,a0,lay0*(1-.35f*wide),q1,a1,al*(1-.35f*wide),.12f+.28f*wide,0,s-.5f,s); } q0.set(q1); a0.set(a1); lay0=al; first=false; }
    // a yellow bar across the line at each change
    for(float s=change(m.prog-5);s>0&&s<m.prog+66;s=change(s+1)){ at(s-.6f,q0); at(s+.6f,q1); float dx=q1.x-q0.x,dz=q1.z-q0.z,l=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f; dx/=l;dz/=l; at(s,a0); float al=1-U.ss(m.prog+40,m.prog+66,s); V ac=V.t(dx,0,dz).keep(); V b0=V.t(a0.x+dz*2.1f,0,a0.z-dx*2.1f).keep(),b1=V.t(a0.x,0,a0.z).keep(),b2=V.t(a0.x-dz*2.1f,0,a0.z+dx*2.1f).keep(); k.band(H,b0,ac,al,b1,ac,al,.34f,1,0,2.1f); k.band(H,b1,ac,al,b2,ac,al,.34f,1,2.1f,4.2f); } k.end(); } float lay0;
  float tagX,tagY; void hud(float dt){ if(!on||a.finished) return; lay(); tagX=-999; Ui ui=a.ui; Sim m=a.sim; // the next place to change sides
    float s=change(m.prog+1.5f); boolean feet=a.quest.on&&a.quest.line(); /* where the thumbs are feet, the sign names the foot, says that it comes next, and comes late: until then only the foot of this turn counts */ if(s>0&&s-m.prog<(feet?1.5f*m.speed+2:48)){ at(s,p0); p0.y=H.y(p0.x,p0.z)+.15f; if(a.pj(p0,p1)){ float d=s-m.prog,al=U.ss(3.5f,7,d)*(feet?1-U.ss(1.2f*m.speed+1,1.5f*m.speed+2,d):1-U.ss(38,48,d)); int w=dir(s+.5f); String t=feet?w>0?"Left foot":"Right foot":w>0?"Right":"Left",u=feet?"Next":skids(s+.5f)?a.steerMode==1?"and skid":"pull down to skid":w>0?"on the left ski":"on the right ski"; if(feet) w=-w; float z=U.cl(330/Math.max(6,p1.z),20,29),z2=z*.70f,tw=Math.max(ui.tw(t,z,1),ui.tw(u,z2,0)),W=tw+z*2.5f,h=z*2.35f,half=2.1f*ui.H*1.05f/Math.max(5,p1.z),x=U.cl(w>0?p1.x+half*.55f:p1.x-half*.55f-W,ui.insL+60,ui.W-ui.insR-60-W),y=p1.y-h*.5f-z*.3f; p0.set(m.r.pos.x,m.r.pos.y+1,m.r.pos.z); if(a.pj(p0,q9)){ float hw=ui.H*.6f/Math.max(3,q9.z)+12; if(x<q9.x+hw&&x+W>q9.x-hw&&y+h>q9.y-hw*2) x=w>0?q9.x+hw:q9.x-hw-W; } // nor on the coach
      V cp=sk.b.pelvis; p0.set(cp.x,cp.y,cp.z); if(sk.visible&&a.pj(p0,q9)){ float hw=ui.H*.55f/Math.max(3,q9.z)+10,hh=ui.H*1.1f/Math.max(3,q9.z)+12; if(x<q9.x+hw&&x+W>q9.x-hw&&y<q9.y+hh&&y+h>q9.y-hh) x=w>0?q9.x+hw:q9.x-hw-W; }
      x=U.cl(x,ui.insL+20,ui.W-ui.insR-20-W); if(feet){ ui.rect(x,y,W,h,h*.28f,Ui.alpha(0xff101a2a,al*.85f)); ui.text(u,x+W/2,y+z*.95f,z2,0,Ui.alpha(0xffc6d2e2,al),1); ui.text(t,x+W/2,y+z*1.95f,z,1,Ui.alpha(Ui.WHITE,al),1); tagX=x+W/2; tagY=y; return; } ui.rect(x,y,W,h,h*.28f,Ui.alpha(Ui.YEL,al*.95f)); float cx=w>0?x+W-z:x+z,tx=w>0?x+z*.6f:x+W-z*.6f-tw; ui.tri(cx+w*z*.6f,y+h/2,cx-w*z*.35f,y+h/2-z*.58f,cx-w*z*.35f,y+h/2+z*.58f,Ui.alpha(Ui.INK,al)); ui.text(t,tx,y+z*1.18f,z,1,Ui.alpha(Ui.INK,al),0); ui.text(u,tx,y+z*1.95f,z2,0,Ui.alpha(Ui.INK,al),0); tagX=x+W/2; tagY=y; } }
    V hd=sk.b.head; p0.set(hd.x,hd.y+.55f,hd.z); if(!a.quest.on&&sk.visible&&a.pj(p0,p1)&&p1.z>7&&(Math.abs(p1.x-tagX)>130||p1.y<tagY-8)){ float c=change(cs-3); boolean go=c>0&&c-cs<2.5f&&c-cs>-3,arcs=dir(cs)!=0&&cv>3&&p1.z<45; boolean br=pup.brush>.5f; String t=!arcs&&!go?"Coach":go?"Let go":br?"Skid":"Carve"; float z=U.cl(330/p1.z,15,22),W=ui.tw(t,z,1)+z*1.1f; ui.rect(p1.x-W/2,p1.y-z*1.5f,W,z*1.5f,z*.4f,go&&t.startsWith("L")?0xf2ffc83d:0xcc101a2a); ui.text(t,p1.x,p1.y-z*.42f,z,1,go&&t.startsWith("L")?Ui.INK:t.equals("Coach")?Ui.YEL:t.equals("Skid")?Feel.SKID:Ui.WHITE,1); } }
}
