package ski;
import java.util.ArrayList;
/** Turn shape is your brake: no brake and no skid. A turn is right when the skier has turned far enough across the hill to be slow again before the next. */
final class QShape extends Quest {
  float idle,press,said=-9;
  QShape(App a){ super(a,0); name="Turn shape is your brake"; tab="Turn shape"; text="Ten turns on a steep part, with no brake. Keep each turn going until you are slow again."; learn="How a turn slows you"; home=18; lesson=6; /* km/h to be down to */ want=new int[]{45,40,35}; }
  /** too flat to need slowing, or too narrow to turn round */ String not(int k){ return k==14||k==16?"Too gentle":k==1||k==2?"Too narrow":null; }
  /** the steepest part that is wide enough */
  float place(Hill h){ V v=new V(); float best=-9,at=h.s0; float end=h.len-360; for(float s=h.s0;s<=Math.max(h.s0,end);s+=10){ float g=0,w=99; int k=0; for(float d=0;d<300&&s+d<h.len-20;d+=10){ h.at(s+d,0,v); float y0=h.y(v.x,v.z); h.at(s+d+10,0,v); float q=(y0-h.y(v.x,v.z))/10; g+=q>.38f?.76f-q:q; w=Math.min(w,h.hw(s+d)); k++; } g/=Math.max(1,k); g-=.03f*Math.max(0,12-w)+.010f*Math.max(0,20-w); if(g>best){ best=g; at=s; } } return at; }
  float ms(){ return goalNow()/3.6f; } String goal(){ return "Down to "+goalNow(); } String aim(int t){ return "down to "+want[t]+" km/h"; } boolean meets(float v,int t){ return Math.round(v)<=want[t]; } String brief(int t){ return t==0?want[t]+" km/h bronze":want[t]+(t==1?" silver":" gold"); } float low(){ return 15; } float high(){ return Math.max(70,goalNow()+25); } String bars(){ return "Speed when you let go, turn by turn"; }
  String[] hello(){ return new String[]{"Ten turns, no brake","Hold each turn until you are down to "+goalNow()+" km/h, then let go"}; }
  void ready(Sim m){ idle=press=0; m.test=true; m.keep=ms(); }
  void watch(Sim m,float dt){ if(Math.abs(m.ry)>28*U.DEG||m.speed<ms()) idle=0; else if(m.state==Sim.GROUND) idle+=dt; /* time spent pointing straight down and too fast */ float v=m.rel>0?m.relV:m.speed*3.6f; if(m.justFell) add(-1,v); else if(m.rel==3) add(1,v); else if(m.rel==1) add(-1,v); else if(m.rel==2) ev=2; else if(idle>2.5f){ add(-1,v); ev=3; } if(ev!=0&&ev!=2) idle=0; }
  /** the brake and the pulled thumb do nothing here, and it says so */
  void input(Sim m,float dt){ if(over) return; press=m.press||m.inSkid>.6f?press+dt:0; if(press>.45f&&a.time-said>5){ said=a.time; a.tip(m.press?"No brake in this one":"No skid in this one","Turn across the hill and hold: that slows you",2,3); } }
  String[][] notes(){ ArrayList<String[]> l=new ArrayList<String[]>(); float fast=0; int f=0; for(int i=0;i<n;i++) if(mark[i]<0){ f++; fast+=at[i]; } String L=""+lesson;
    if(won()) l.add(new String[]{"Your turns are your brake","You came down to "+goalNow()+" km/h again and again without braking. That works on every steep run.",L});
    if(f>0) l.add(new String[]{f==1?"One turn ended too soon":f+" turns ended too soon",won()?"You let go at "+Math.round(fast/f)+" km/h there. Keep turning until the skis point across the hill.":"You let go at "+Math.round(fast/f)+" km/h on average. Hold on: once the skis point across the hill, they slow you down.",L});
    if(!won()) l.add(new String[]{"Why it works","Skis that point downhill speed up. Skis that point across slow down. A round turn has both.",L});
    else if(tier<2) l.add(new String[]{"Rounder still","For "+MN2[tier+2]+", finish each turn with the skis straight across the hill.",L}); return l.toArray(new String[0][]); }
}
