package ski;
import java.util.ArrayList;
/** A challenge: ten turns on a fitting part of a real run, each one right or wrong, for one skill. Eight right ones win a medal, and the next medal asks for more. What is right, and what it looks like while you ski, is up to each challenge. */
abstract class Quest {
  static final int TURNS=10,PASS=8,RULES=99; final App a; final int id;
  /** what it is called, what it asks, its run and its lesson */ String name,text,learn,tab; int home,lesson;
  /** what each turn has to reach for bronze, silver and gold */ int[] want;
  boolean on,over; int tier; /** 1 right, -1 wrong, 0 still to come */ final int[] mark=new int[TURNS]; /** what each turn reached */ final float[] at=new float[TURNS]; int n,held; float s0; /** what the last step brought: 1 right, -1 wrong, 0 nothing, more: each challenge's own */ int ev;
  Quest(App a,int id){ this.a=a; this.id=id; }
  /** where it starts, metres down the run */ abstract float place(Hill h);
  /** why there is none on this run, or null */ abstract String not(int k);
  /** sets the skier and the slope up */ abstract void ready(Sim m);
  /** after every step of the physics */ abstract void watch(Sim m,float dt);
  /** the goal in a few words, for the top of the screen, and as the end of "8 turns ..." */ /** what the ten are */ String unit(){ return "turns"; } abstract String goal(); abstract String aim(int t); /** a medal in two or three words, for the map */ abstract String brief(int t);
  /** the bars on the report: from, to, and what they show */ abstract float low(); abstract float high(); abstract String bars(); abstract String[][] notes();
  /** the thumbs, before the physics */ void thumbs(Sim m,boolean L,boolean R){} void input(Sim m,float dt){} /** what it draws while you ski */ void hud(float dt){}
  /** it brings its own people */ boolean crowds(){ return false; } void cast(java.util.List<Skier> l){}
  /** the camera: 0 from behind, or how far round to the side */ float aside(){ return 0; }
  /** the blue line and the coach belong to it */ boolean line(){ return false; } /** it draws on the snow */ boolean paints(){ return line(); } boolean crests(){ return false; }
  /** icy places it lays, in place of those of the run */ java.util.List<float[]> ice(){ return new ArrayList<float[]>(); } /** things it puts on the slope */ void draw(R r){}
  String[] hello(){ return new String[]{text,""}; }
  void start(Hill h,int t){ on=true; over=false; tier=t; n=held=ev=0; s0=place(h); java.util.Arrays.fill(mark,0); java.util.Arrays.fill(at,0); }
  void step(Sim m,float dt){ ev=0; if(!on||over) return; watch(m,dt); if(n>=TURNS||m.prog>=m.H.len) over=true; }
  void add(int k,float v){ if(n>=TURNS) return; mark[n]=k; at[n++]=v; if(k>0) held++; ev=k; }
  /** would this turn be right for that medal too? */ boolean meets(float v,int t){ return false; }
  /** at the end: whoever did enough for a better medal gets that one at once */ void settle(){ while(won()&&tier<2){ int c=0; for(int i=0;i<n;i++) if(mark[i]>0&&meets(at[i],tier+1)) c++; if(c<PASS) return; tier++; held=c; for(int i=0;i<n;i++) if(mark[i]>0&&!meets(at[i],tier)) mark[i]=-1; } }
  boolean won(){ return held>=PASS; } int goalNow(){ return want[tier]; }
  // ---- medals
  String key(int k){ return "q"+(id+1)+App.key(k); } int medal(int k){ return Integer.parseInt(a.host.get(key(k),"0")); }
  /** the best medal on any run */ int best(){ int b=0; for(int k=0;k<App.RB+App.ORDER.length;k++) if(k<3||k>=App.RB) b=Math.max(b,medal(k)); return b; }
  /** each challenge opens the next */ boolean open(){ return id==0||a.quests[id-1].best()>0; } Quest next(){ return id+1<a.quests.length?a.quests[id+1]:null; }
  // ---- the screen
  void top(){ Ui ui=a.ui; String g=goal(); float tw=ui.tw(g,23,1),w=tw+338,x=ui.W/2-w/2; ui.rect(x,26,w,64,18,0xcc101a2a); ui.text(g,x+22,67,23,1,Ui.YEL,0); for(int i=0;i<TURNS;i++) dot(x+tw+48+i*29,58,10,mark[i],i==n&&!over); }
  void dot(float x,float y,float r,int k,boolean now){ Ui ui=a.ui; if(k==0){ ui.ring(x,y,r-.5f,2.2f,now?Ui.YEL:0x66ffffff); return; } ui.disc(x,y,r,k>0?Ui.GOOD:Ui.BAD); ui.sym(k>0?Ui.CHECK:Ui.X,x,y,r*.5f,k>0?Ui.INK:Ui.WHITE); }
  String score(){ return held+" of "+TURNS; }
  void end(float al){ Ui ui=a.ui; String t=won()?App.MN[tier+1]:score(),s=won()?score()+" "+unit()+" "+aim(tier):App.MN[tier+1]+" needs "+PASS; float w=Math.max(ui.tw(t,92,1),ui.tw(s,30,1))+(won()?190:90); ui.rect(ui.W/2-w/2,166,w,172,30,Ui.alpha(0xd8f4f8fd,al*.9f)); float o=won()?46:0; if(won()) a.medalDot(ui.W/2-ui.tw(t,92,1)/2-20,220,tier+1,34); ui.text(t,ui.W/2+o,250,92,1,Ui.alpha(0xff13233b,al),1); ui.text(s,ui.W/2,308,30,1,Ui.alpha(0xff13233b,al),1); }
  /** on the report: every turn as a bar, with the line it had to reach */
  void card(float x,float w){ Ui ui=a.ui; ui.text(score(),x,160,58,1,Ui.WHITE,0); if(won()) a.medalDot(x+w-26,140,tier+1,26); { String t=won()?App.MN[tier+1]+": "+unit()+" "+aim(tier):App.MN[tier+1]+" needs "+PASS+" "+unit()+" "+aim(tier); float z=20.5f; while(ui.tw(t,z,0)>w) z-=.5f; ui.text(t,x,196,z,0,0xffb9c6da,0); } float y0=392,h=150,bw=w/TURNS,lo=low(),hi=high(),ly=y0-h*(goalNow()-lo)/(hi-lo); for(int i=0;i<TURNS;i++){ if(mark[i]==0) continue; float b=Math.max(8,h*U.c01((at[i]-lo)/(hi-lo))); ui.rect(x+i*bw+3,y0-b,bw-6,b,5,mark[i]>0?Ui.GOOD:Ui.BAD); ui.text(""+Math.round(at[i]),x+i*bw+bw/2,y0-b-7>ly-3&&y0-b-20<ly?ly-7:y0-b-7,16,1,Ui.WHITE,1); } ui.rect(x-6,ly-1.5f,w+12,3,1.5f,Ui.YEL); float bz=17.5f; while(ui.tw(bars(),bz,0)>w) bz-=.5f; ui.text(bars(),x,420,bz,0,0xffb9c6da,0); }
  String again(){ return won()&&tier<2?App.MN[tier+2]+": "+aim(tier+1):"Try it again"; }
  static final String[] MN2={"","bronze","silver","gold"};
  /** the card beside the runs: the challenges, and what this one asks */
  void intro(float x,float y,float w){ Ui ui=a.ui; ui.rect(x,y,w,520,22,0xf0111c2e); float px=x+44; for(Quest q:a.quests){ boolean me=q==this; ui.disc(px,y+42,20,me?Ui.YEL:0xff24375a); int b=q.best(); ui.text(""+(q.id+1),px,y+49,20,1,me?Ui.INK:q.open()?Ui.WHITE:0xff7f8ea6,1); if(b>0) a.medalDot(px+17,y+27,b,8); if(ui.tap(px-24,y+12,48,58)) a.pick=q.id; px+=54; }
    ui.para(name,x+24,y+78,w-44,31,1,Ui.WHITE,0,1.14f); float yy=ui.para(text,x+24,y+156,w-44,19.5f,0,0xffdbe4f0,0,1.34f)+22; for(int i=0;i<3;i++){ a.medalDot(x+38,yy+i*32,i+1,10); ui.text(PASS+" "+unit()+" "+aim(i),x+58,yy+7+i*32,19.5f,1,Ui.WHITE,0); }
    if(ui.button(learn,x+24,y+380,w-48,50,0))a.learn(lesson,App.RUNS); boolean o=open(),p=ui.held(x+24,y+442,w-48,58)&&o; ui.rect(x+24,y+442,w-48,58,14,o?p?0xffe0a920:Ui.YEL:0xff24375a); float z=24; String t=o?"Start on "+App.nm(home):"First: a medal in "+a.quests[id-1].tab; while(ui.tw(t,z,1)>w-70) z-=.5f; ui.text(t,x+w/2,y+479,z,1,o?Ui.INK:0xffb9c6da,1); if(o&&ui.tap(x+24,y+442,w-48,58)) a.take(this,home); }
}
