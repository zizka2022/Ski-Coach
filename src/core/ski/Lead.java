package ski;
/** Skiing behind the coach: the coach skis round turns ahead, a blue line shows where, a yellow mark shows each place to change sides. Every turn is compared with the coach's. */
final class Lead {
  final App a; final Skier sk=new Skier(0); Puppet pup; Hill H; float[] phi,amp,mid; int N; boolean on; float cs,cv,br; final V p0=new V(),p1=new V();
  /** the turn the skier is in now: its number, where it began, how far off the line, where they changed sides */
  int k=-1; float begun,err,errN,sw,swing; boolean has,got; int hold; float into=-99; public int good,all,row; float lateSum,errSum; int lateN; final int[] last=new int[8]; int told; float said=-9;
  Lead(App a){ this.a=a; sk.kit(new int[]{0xffd426,0x16233c,0x16233c,0xffd426,0x1b1f27,0xffffff}); }
  void clear(){ good=all=row=told=0; lateSum=errSum=0; lateN=0; java.util.Arrays.fill(last,0); said=-9; }
  /** lays the line from the top to the end of the run */
  void start(Hill h,float from){ H=h; N=h.len+80; phi=new float[N+1]; amp=new float[N+1]; mid=new float[N+1]; float[] g=new float[N+1]; for(int s=0;s<=N;s++){ float q=Math.min(s,h.len); g[s]=(high(q-9)-high(q+15))/24; }
    float[] raw=new float[N+1],len=new float[N+1]; for(int s=0;s<=N;s++){ float st=U.ss(.10f,.34f,g[s]),L=U.mix(30,40,st),A=L*U.mix(.23f,.34f,st),room=H.hw(Math.min(s,h.len))*.58f; if(A>room){ A=room; L=Math.max(22,A/U.mix(.23f,.34f,st)); } boolean flat=g[s]<Flats.EASY||s<from+14||s>h.len-26; raw[s]=flat?0:A; len[s]=L; }
    for(int s=0;s<=N;s++){ float v=0,l=0; int c=0; for(int i=-14;i<=14;i+=2){ int q=Math.max(0,Math.min(N,s+i)); v+=raw[q]; l+=len[q]; c++; } amp[s]=v/c; len[s]=l/c; }
    for(int s=1;s<=N;s++) phi[s]=phi[s-1]+U.PI/len[s]*U.ss(.6f,2.5f,amp[s]);
    // keep clear of lift towers that stand on the piste
    float[] t=a.r.towers; for(int i=0;i+1<t.length;i+=2){ float s=H.s(t[i],t[i+1],nearest(t[i],t[i+1])); int c=Math.round(s); if(c<5||c>H.len-5) continue; float lat=H.lat(t[i],t[i+1],s); if(Math.abs(lat)>H.hw(s)+2) continue; float d=off(c)-lat; if(Math.abs(d)>4.5f) continue; float shift=(d>=0?4.5f-d:-4.5f-d); for(int q=Math.max(0,c-40);q<=Math.min(N,c+40);q++) mid[q]+=shift*(1-U.ss(10,40,Math.abs(q-c))); }
    pup=new Puppet(h,sk); cs=from+10; cv=0; br=0; k=-1; has=false; sk.visible=true; next(from); on=true; }
  float nearest(float x,float z){ float b=1e9f,s=0; for(float q=0;q<=H.len;q+=12){ H.at(q,0,p0); float d=(p0.x-x)*(p0.x-x)+(p0.z-z)*(p0.z-z); if(d<b){b=d;s=q;} } return s; }
  float high(float s){ H.at(s,0,p0); return H.y(p0.x,p0.z); }
  static float lerp(float[] q,float s){ s=U.cl(s,0,q.length-1.001f); int i=(int)s; return U.mix(q[i],q[i+1],s-i); }
  /** metres to the skier's right of the middle of the run */
  float off(float s){ return lerp(mid,s)-lerp(amp,s)*U.sin(lerp(phi,s)); }
  /** +1 where the line turns right, -1 left */
  int dir(float s){ return ((int)Math.floor(lerp(phi,s)/U.PI)&1)==0?1:-1; }
  /** the next place after s where the line changes sides, or -1 */
  float change(float s){ int i=Math.max(0,(int)Math.ceil(s)); int q=(int)Math.floor(lerp(phi,s)/U.PI); for(;i<N;i++){ int w=(int)Math.floor(phi[i]/U.PI); if(w>q&&amp[i]>1.5f) return i-(phi[i]-w*U.PI)/Math.max(1e-4f,phi[i]-phi[Math.max(0,i-1)]); if(w>q) q=w; } return -1; }
  void at(float s,V o){ H.at(s,off(s),o); }
  void next(float s){ err=errN=0; swing=0; begun=s; has=amp(s+4)>1.5f; k=(int)Math.floor(lerp(phi,s+.5f)/U.PI); got=hold!=0&&hold==dir(s+.5f); sw=into; } float amp(float s){ return lerp(amp,s); }
  void step(float dt){ if(!on) return; Sim m=a.sim; float s=m.prog, along=Math.max(0,m.v.x*U.sin(m.ref)-m.v.z*U.cos(m.ref)), want=8+.42f*m.speed, gap=cs-s;
    // the coach keeps a few metres ahead, and waits if you fall behind
    float v=U.cl(along+(want-gap)*.55f,gap>want+14?0:2.5f,17); if(a.finished) v=0; cv+=U.cl(v-cv,-4.5f*dt,3.5f*dt); if(cs>H.len+22) cv=Math.max(0,cv-6*dt); br=U.damp(br,cv<1.2f&&cs>20?1:0,3,dt); cs=Math.min(cs+cv*dt,N-3);
    float e=.7f; at(cs-e,p0); float x0=p0.x,z0=p0.z; at(cs+e,p0); float x1=p0.x,z1=p0.z; at(cs,p0); float vx=(x1-x0)/(2*e)*cv,vz=(z1-z0)/(2*e)*cv,ax=(x0+x1-2*p0.x)/(e*e)*cv*cv,az=(z0+z1-2*p0.z)/(e*e)*cv*cv; float flat=(1-U.ss(1,3,amp(cs)))*U.ss(.8f,2,cv)*(1-U.ss(7.5f,9,cv)); pup.go(p0.x,p0.z,vx,vz,ax,az,cs,flat,br,dt);
    if(a.camE!=null){ float ex=p0.x-a.camE.x,ez=p0.z-a.camE.z; sk.visible=ex*ex+ez*ez>6; } a.r.trails.lay(15,sk,H); a.r.puffs.spray(sk,dt,cv*.8f);
    if(a.finished||m.state==Sim.FALL){ if(m.state==Sim.FALL) has=false; return; }
    // your turn beside the coach's. hold: the side you steer to now, into: where you began to
    int h=m.steer>.2f?1:m.steer<-.2f?-1:hold; if(h!=hold){ hold=h; into=s; }
    int q=(int)Math.floor(lerp(phi,s)/U.PI); if(q!=k){ if(has&&s-begun>8) judge(s); next(s); } if(has){ int d=dir(s); float l=H.lat(m.p.x,m.p.z,s); err+=Math.abs(l-off(s))*dt; errN+=dt; swing=Math.max(swing,-d*(l-lerp(mid,s))); if(!got&&hold==d){ got=true; sw=into; } } }
  void judge(float s){ Sim m=a.sim; float e=err/Math.max(.01f,errN),T=Math.max(.3f,errN),v=(s-begun)/T, late=got?(sw-begun)/v:9, line=Math.max(1,amp((s+begun)/2)); boolean ok=e<3.1f&&late<.95f&&late>-1.3f; all++; if(ok){ good++; row++; } else row=0; for(int i=0;i<7;i++) last[i]=last[i+1]; last[7]=ok?2:e<4.5f?1:-1; errSum+=e; if(late<5){ lateSum+=late; lateN++; }
    if(!a.tips||a.time-said<5.5f||a.toastT>0) return; String t=null,b=""; int kind=0; int d=dir((s+begun)/2);
    if(ok){ if(row==2&&told<1){ told=1; t="That's it"; b="You change sides where the coach does"; kind=1; } else if(row==5||row==10||row==20||row==30||row==50){ t=row+" turns with the coach"; kind=1; } }
    else if(late>5){ t="Turn with the coach"; b="Hold the "+(d>0?"right":"left")+" side to turn "+(d>0?"right":"left"); }
    else if(late>.95f){ t="Change sides sooner"; b=String.format(java.util.Locale.US,"You were %.1f s behind the yellow mark",late); }
    else if(late<-1.3f){ t="Wait for the yellow mark"; b=String.format(java.util.Locale.US,"You changed sides %.1f s too soon",-late); }
    else if(swing>line+3){ t="Change sides at the mark"; b="You went past the line before you turned"; }
    else if(swing<line*.45f){ t="Hold the turn longer"; b="Let the skis take you out to the blue line"; }
    else { t="Look at the line, not your skis"; b="Your skis go where you look"; }
    if(t!=null){ a.tip(t,b,kind,3); said=a.time; } }
  // ---- what is drawn
  final V q9=new V(),q0=new V(),q1=new V(),a0=new V(),a1=new V(); float laid=-99; void lay(){ Sim m=a.sim; if(Math.abs(m.prog-laid)<.5f) return; laid=m.prog; Mark k=a.r.mark; k.begin(); float from=m.prog-7,to=Math.min(m.prog+78,H.len); boolean first=true; for(float s=(float)Math.floor(from/.5f)*.5f;s<=to;s+=s<m.prog+22?.5f:1){ at(s,q1); at(s+.4f,a1); float x=a1.x,z=a1.z; at(s-.4f,a1); float dx=x-a1.x,dz=z-a1.z,l=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f; a1.set(-dz/l,0,dx/l); float al=U.ss(from,from+4,s)*(1-U.ss(m.prog+45,m.prog+78,s)); if(!first) k.band(H,q0,a0,lay0,q1,a1,al,.12f,0,s-.5f,s); q0.set(q1); a0.set(a1); lay0=al; first=false; }
    // a yellow bar across the line at each change
    for(float s=change(m.prog-5);s>0&&s<m.prog+66;s=change(s+1)){ at(s-.6f,q0); at(s+.6f,q1); float dx=q1.x-q0.x,dz=q1.z-q0.z,l=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f; dx/=l;dz/=l; at(s,a0); float al=1-U.ss(m.prog+40,m.prog+66,s); V ac=V.t(dx,0,dz).keep(); V b0=V.t(a0.x+dz*2.1f,0,a0.z-dx*2.1f).keep(),b1=V.t(a0.x,0,a0.z).keep(),b2=V.t(a0.x-dz*2.1f,0,a0.z+dx*2.1f).keep(); k.band(H,b0,ac,al,b1,ac,al,.34f,1,0,2.1f); k.band(H,b1,ac,al,b2,ac,al,.34f,1,2.1f,4.2f); } k.end(); } float lay0;
  float tagX,tagY; void hud(float dt){ if(!on||a.finished) return; lay(); tagX=-999; Ui ui=a.ui; Sim m=a.sim; // the next place to change sides
    float s=change(m.prog+1.5f); if(s>0&&s-m.prog<48){ at(s,p0); p0.y=H.y(p0.x,p0.z)+.15f; if(a.pj(p0,p1)){ float d=s-m.prog,al=U.ss(3.5f,7,d)*(1-U.ss(38,48,d)); int w=dir(s+1); String t=w>0?"Right":"Left",u=w>0?"on the left ski":"on the right ski"; float z=U.cl(330/Math.max(6,p1.z),20,29),z2=z*.70f,tw=Math.max(ui.tw(t,z,1),ui.tw(u,z2,0)),W=tw+z*2.5f,h=z*2.35f,half=2.1f*ui.H*1.05f/Math.max(5,p1.z),x=U.cl(w>0?p1.x+half*.55f:p1.x-half*.55f-W,ui.insL+60,ui.W-ui.insR-60-W),y=p1.y-h*.5f-z*.3f; p0.set(m.r.pos.x,m.r.pos.y+1,m.r.pos.z); if(a.pj(p0,q9)){ float hw=ui.H*.6f/Math.max(3,q9.z)+12; if(x<q9.x+hw&&x+W>q9.x-hw&&y+h>q9.y-hw*2) x=w>0?q9.x+hw:q9.x-hw-W; } ui.rect(x,y,W,h,h*.28f,Ui.alpha(Ui.YEL,al*.95f)); float cx=w>0?x+W-z:x+z,tx=w>0?x+z*.6f:x+W-z*.6f-tw; ui.tri(cx+w*z*.6f,y+h/2,cx-w*z*.35f,y+h/2-z*.58f,cx-w*z*.35f,y+h/2+z*.58f,Ui.alpha(Ui.INK,al)); ui.text(t,tx,y+z*1.18f,z,1,Ui.alpha(Ui.INK,al),0); ui.text(u,tx,y+z*1.95f,z2,0,Ui.alpha(Ui.INK,al),0); tagX=x+W/2; tagY=y; } }
    V hd=sk.b.head; p0.set(hd.x,hd.y+.55f,hd.z); if(sk.visible&&a.pj(p0,p1)&&p1.z>7&&(Math.abs(p1.x-tagX)>130||p1.y<tagY-8)){ String t="Coach"; float z=U.cl(330/p1.z,15,22),W=ui.tw(t,z,1)+z*1.1f; ui.rect(p1.x-W/2,p1.y-z*1.5f,W,z*1.5f,z*.4f,0xcc101a2a); ui.text(t,p1.x,p1.y-z*.42f,z,1,Ui.YEL,1); } }
}
