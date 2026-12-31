package ski;
import java.util.ArrayList;
/** The coach on the flat parts of a run: carry speed in, push with both poles, skate, let the skis run, and get ready for the next steep part. */
final class Flats {
  static final float EASY=.075f; final App a; Hill h; final ArrayList<float[]> seg=new ArrayList<float[]>(); int told,next,rest; boolean poled,skated; float turned,saidTurn; static final String[][] CALM={{"Keep both skis flat","An edge in the snow brakes"},{"Press with your weight","Lean onto the poles from your ankles. Your arms alone get tired"},{"Stand tall while you glide","Straight legs get a rest here"},{"Look far ahead","You see the next split and the skiers sooner"},{"Hold the poles loosely","Squeeze only while you push"}};
  Flats(App a){ this.a=a; }
  /** finds every stretch of 90 m and more where a skier can't glide fast on their own */
  void start(Hill h){ this.h=h; seg.clear(); told=-1; next=0; poled=skated=false; turned=0; saidTurn=-99; V p=new V(); float from=-1,last=-99; for(float s=h.s0+30;s<h.len-30;s+=10){ if(drop(s,12)<EASY){ if(from<0) from=s; last=s; } else if(from>=0&&s-last>45){ if(last-from>=90) seg.add(new float[]{from,last}); from=-1; } } if(from>=0&&last-from>=90) seg.add(new float[]{from,h.len}); }
  final V p0=new V(),p1=new V();
  float high(float s){ h.at(s,0,p0); return h.y(p0.x,p0.z); }
  /** how much the run falls per metre round s */
  float drop(float s,float r){ return (high(s-r)-high(s+r))/(2*r); }
  boolean say(String t,String b){ a.lastTip=a.time; a.tip(t,b,0,3.4f); return true; }
  /** one more word if there is something to say now */
  boolean step(float dt){ if(h!=a.sim.H) start(a.sim.H); Sim m=a.sim; while(next<seg.size()&&seg.get(next)[1]<m.prog-5) next++; if(next>=seg.size()||m.state!=Sim.GROUND) return false; float[] q=seg.get(next); float in=q[0]-m.prog,out=q[1]-m.prog; boolean on=in<=0&&m.pushS>.05f; if(on&&Math.abs(m.inSteer)>.5f) turned+=dt; if(a.time-a.lastTip<7) return false;
    if(in>20&&in<110&&m.speed>8&&told!=next&&q[1]-q[0]>120){ told=next; return say("Flat part ahead","Let the skis run now. The speed carries you across"); }
    if(a.race) return false;
    if(out>25&&out<80&&q[1]<h.len&&q[1]-q[0]>150&&(rest&1)==0&&drop(q[1]+45,35)>.12f){ rest|=1; return say("Steeper in "+Math.round(out/10)*10+" m","Bend your knees before the hill tips over"); }
    if(!on){ return false; } if(out>90) rest&=~1;
    if(!poled&&m.r.pole>.7f){ poled=true; return say("Push with both poles","Lean onto them, let your hands swing back, then stand up again"); }
    if(!skated&&m.r.skate>.8f){ skated=true; return say("Now skate","Turn your toes out, push off one ski and glide on the other"); }
    if(turned>2.5f&&a.time-saidTurn>70){ turned=0; saidTurn=a.time; return say("Let go and glide","Every turn on the flat costs speed"); }
    if(a.time-a.lastTip>24&&out>60){ String[] c=CALM[(calm++)%CALM.length]; return say(c[0],c[1]); } return false; } int calm;
}
