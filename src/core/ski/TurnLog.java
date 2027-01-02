package ski;
import java.util.*;
/** Watches the skiing and measures each turn. */
public final class TurnLog {
  public static final class Turn{ public int dir; public float finish,dur,v0,v1,skid,out,shift,fa,peak,prevFinish; public boolean late; /** how much of it was cut and not brushed, 0..1, and where it was: how steep, half the width of the run, ice */ public float cut,steep,hw,ice; /** how much the player asked for a skid, 0..1 */ public float pull; /** first and last picture of it in the replay */ int a=-1,b=-1; }
  public final ArrayList<Turn> turns=new ArrayList<Turn>(); Turn cur; float n,cutN,shiftY; boolean shifted; float quiet; public float straightT,totalT; public Turn last; float prevFinish;
  public void clear(){turns.clear();cur=null;last=null;quiet=0;straightT=totalT=0;prevFinish=0;}
  /** returns a finished turn, or null */
  public Turn step(Sim s,float dt){ if(s.state!=Sim.GROUND||s.brakeS>.4f){cur=null;return null;} totalT+=dt; Turn done=null; int d=s.steer>.22f?1:s.steer<-.22f?-1:0; if(d==0){quiet+=dt;straightT+=dt;}else quiet=0;
    if(cur!=null&&(d==-cur.dir||quiet>.9f)){ if(cur.dur>.5f&&(cur.finish>13*U.DEG||cur.dur>.8f)){ cur.v1=s.speed; cur.skid/=n; cur.out/=n; cur.fa/=n; cur.cut=cutN>0?cur.cut/cutN:cur.cut/n; cur.pull/=n; cur.steep/=n; cur.hw=s.H.hw(s.prog); cur.late=shiftY*cur.dir>-.10f&&cur.prevFinish>.3f; turns.add(cur); last=cur; done=cur; prevFinish=cur.finish; } else prevFinish=Math.max(prevFinish*.5f,cur.finish); cur=null; }
    if(cur==null&&d!=0){ cur=new Turn(); cur.dir=d; cur.v0=s.speed; n=cutN=0; shifted=false; shiftY=s.ry; cur.shift=s.ry; cur.prevFinish=prevFinish; }
    if(cur!=null){ cur.dur+=dt; n++; cur.finish=Math.max(cur.finish,s.ry*cur.dir); float o=cur.dir>0?1-s.wR:s.wR; cur.out+=o; cur.peak=Math.max(cur.peak,o); cur.fa+=s.fa; cur.skid+=Math.abs(s.r.slip); { /* the change from side to side says nothing about the kind of turn */ float c=1-U.ss(5*U.DEG,19*U.DEG,Math.abs(s.r.slip)); boolean in=cur.dur>.35f&&Math.abs(s.steer)>.5f; if(in&&cutN==0) cur.cut=0; if(in||cutN==0){ cur.cut+=c; if(in) cutN++; } } cur.steep+=s.steep(); cur.pull+=s.skid; cur.ice=Math.max(cur.ice,s.ice); if(!shifted&&o>.60f){shifted=true;shiftY=s.ry;cur.shift=s.ry;} }
    return done; }
}
