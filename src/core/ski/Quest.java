package ski;
/** A challenge on a steep part of a run: ten turns with no brake. Each one counts when the skier has turned far enough across the hill to be slow again before the next. Works on every run. */
final class Quest {
  final App a; Quest(App a){ this.a=a; }
  static final int TURNS=10,PASS=8; /** the speed to be down to, km/h: bronze, silver, gold */ static final int[] KMH={45,40,35};
  boolean on,over; int tier; /** 1 held, -1 too fast, 0 still to come */ final int[] mark=new int[TURNS]; final float[] at=new float[TURNS]; int n,held; float s0,idle; /** what the last step brought: 1 held, -1 too fast, 2 not round yet, 3 nobody turned, 0 nothing */ int ev;
  /** why there is none on this run, or null: too flat to need slowing, or too narrow to turn round */ static String not(int k){ return k==14||k==16?"Too gentle":k==1||k==2?"Too narrow":null; }
  /** the steepest part that is wide enough: where the challenge starts, metres down the run */
  static float place(Hill h){ V v=new V(); float best=-9,at=h.s0; float end=h.len-360; for(float s=h.s0;s<=Math.max(h.s0,end);s+=10){ float g=0,w=99; int k=0; for(float d=0;d<300&&s+d<h.len-20;d+=10){ h.at(s+d,0,v); float y0=h.y(v.x,v.z); h.at(s+d+10,0,v); float q=(y0-h.y(v.x,v.z))/10; g+=q>.38f?.76f-q:q; w=Math.min(w,h.hw(s+d)); k++; } g/=Math.max(1,k); g-=.03f*Math.max(0,12-w)+.010f*Math.max(0,20-w); if(g>best){ best=g; at=s; } } return at; }
  void start(Hill h,int t){ on=true; over=false; tier=t; n=held=ev=0; idle=0; s0=place(h); java.util.Arrays.fill(mark,0); }
  float ms(){ return KMH[tier]/3.6f; }
  /** after every step of the physics */
  void step(Sim m,float dt){ ev=0; if(!on||over) return; if(Math.abs(m.ry)>28*U.DEG||m.speed<ms()) idle=0; else if(m.state==Sim.GROUND) idle+=dt; /* time spent pointing straight down and too fast */ if(m.justFell) add(m,-1); else if(m.rel==3) add(m,1); else if(m.rel==1) add(m,-1); else if(m.rel==2) ev=2; else if(idle>2.5f){ add(m,-1); ev=3; } if(n>=TURNS||m.prog>=m.H.len) over=true; }
  void add(Sim m,int k){ mark[n]=k; at[n++]=m.rel>0?m.relV:m.speed*3.6f; if(k>0) held++; ev=k; idle=0; }
  boolean won(){ return held>=PASS; }
  int kmh(){ return KMH[tier]; }
  float press,said=-9; /** the brake and the pulled thumb do nothing here, and it says so */
  void input(Sim m,float dt){ if(over||m.keep<=0) return; press=m.press||m.inSkid>.6f?press+dt:0; if(press>.45f&&a.time-said>5){ said=a.time; a.tip(m.press?"No brake in this one":"No skid in this one","Turn across the hill and hold: that slows you",2,3); } }
  /** the ten turns at the top */
  void top(){ Ui ui=a.ui; float w=486,x=ui.W/2-w/2; ui.rect(x,26,w,64,18,0xcc101a2a); ui.text("Down to "+kmh(),x+22,67,23,1,Ui.YEL,0); for(int i=0;i<TURNS;i++) dot(x+184+i*29,58,10,mark[i],i==n&&!over); }
  void dot(float x,float y,float r,int k,boolean now){ Ui ui=a.ui; if(k==0){ ui.ring(x,y,r-.5f,2.2f,now?Ui.YEL:0x66ffffff); return; } ui.disc(x,y,r,k>0?Ui.GOOD:Ui.BAD); ui.sym(k>0?Ui.CHECK:Ui.X,x,y,r*.5f,k>0?Ui.INK:Ui.WHITE); }
  String score(){ return held+" of "+TURNS; }
  void end(float al){ Ui ui=a.ui; String t=won()?App.MN[tier+1]:score(),s=won()?score()+" turns down to "+kmh()+" km/h": App.MN[tier+1]+" needs "+PASS; float w=Math.max(ui.tw(t,92,1),ui.tw(s,30,1))+(won()?190:90); ui.rect(ui.W/2-w/2,166,w,172,30,Ui.alpha(0xd8f4f8fd,al*.9f)); float o=won()?46:0; if(won()) a.medalDot(ui.W/2-ui.tw(t,92,1)/2-20,220,tier+1,34); ui.text(t,ui.W/2+o,250,92,1,Ui.alpha(0xff13233b,al),1); ui.text(s,ui.W/2,308,30,1,Ui.alpha(0xff13233b,al),1); }
  /** on the report: every turn as a bar, with the line it had to come down to */
  void card(float x,float w){ Ui ui=a.ui; ui.text(score(),x,160,58,1,Ui.WHITE,0); if(won()) a.medalDot(x+w-26,140,tier+1,26); ui.text(won()?App.MN[tier+1]+": turns down to "+kmh()+" km/h":App.MN[tier+1]+" needs "+PASS+" turns down to "+kmh(),x,196,22,0,0xffb9c6da,0); float y0=392,h=150,top=Math.max(70,kmh()+25),bw=w/TURNS; for(int i=0;i<TURNS;i++){ if(mark[i]==0) continue; float b=Math.max(8,h*U.c01((at[i]-LOW)/(top-LOW))); int c=mark[i]>0?Ui.GOOD:Ui.BAD; ui.rect(x+i*bw+3,y0-b,bw-6,b,5,c); ui.text(""+Math.round(at[i]),x+i*bw+bw/2,y0-b-7,16,1,Ui.WHITE,1); } float ly=y0-h*(kmh()-LOW)/(top-LOW); ui.rect(x-6,ly-1.5f,w+12,3,1.5f,Ui.YEL); ui.text("Speed when you let go, turn by turn",x,420,17.5f,0,0xffb9c6da,0); }
  /** the bars start at this speed, so a few km/h show */ static final float LOW=15;
  String again(){ return won()&&tier<2?App.MN[tier+2]+": down to "+KMH[tier+1]+" km/h":"Try it again"; }
  String[][] notes(){ java.util.ArrayList<String[]> l=new java.util.ArrayList<String[]>(); float fast=0; int f=0; for(int i=0;i<n;i++) if(mark[i]<0){ f++; fast+=at[i]; }
    if(won()) l.add(new String[]{"Your turns are your brake","You came down to "+kmh()+" km/h again and again without braking. That works on every steep run.","6"});
    if(f>0) l.add(new String[]{f==1?"One turn ended too soon":f+" turns ended too soon",won()?"You let go at "+Math.round(fast/f)+" km/h there. Keep turning until the skis point across the hill.":"You let go at "+Math.round(fast/f)+" km/h on average. Hold on: once the skis point across the hill, they slow you down.","6"});
    if(!won()) l.add(new String[]{"Why it works","Skis that point downhill speed up. Skis that point across slow down. A round turn has both.","6"});
    else if(tier<2) l.add(new String[]{"Rounder still","For "+MN2[tier+2]+", finish each turn with the skis straight across the hill.","6"}); return l.toArray(new String[0][]); }
  static final String[] MN2={"","bronze","silver","gold"};
  /** the card beside the runs */
  void intro(float x,float y,float w){ Ui ui=a.ui; ui.rect(x,y,w,520,22,0xf0111c2e); ui.para("Turn shape is your brake",x+24,y+26,w-44,33,1,Ui.WHITE,0,1.14f); float yy=ui.para("Ten turns on a steep part, with no brake. Keep each turn going until you are slow again.",x+24,y+116,w-44,20.5f,0,0xffdbe4f0,0,1.36f)+26; for(int i=0;i<3;i++){ a.medalDot(x+40,yy+i*36,i+1,11); ui.text(PASS+" turns down to "+KMH[i]+" km/h",x+62,yy+7+i*36,21,1,Ui.WHITE,0); }
    if(ui.button("How a turn slows you",x+24,y+372,w-48,54,0)){ a.lesson=6; a.step=0; a.go(App.LESSON); } boolean p=ui.held(x+24,y+440,w-48,58); ui.rect(x+24,y+440,w-48,58,14,p?0xffe0a920:Ui.YEL); float z=24; String t="Start on Hromovka I"; while(ui.tw(t,z,1)>w-70) z-=.5f; ui.text(t,x+w/2,y+477,z,1,Ui.INK,1); if(ui.tap(x+24,y+440,w-48,58)){ a.trip=false; a.run=18; a.go(App.PLAY); } }
}
