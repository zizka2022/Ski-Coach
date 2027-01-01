/** Nobody gets into a building: skiers rush at everything solid at the top and the bottom of every run, straight and at an angle, slow and fast, and every run stays open. T45 [runs] */
package ski;
import java.util.*;
public class T45 {
  public static void main(String[] v) throws Exception {
    Bench.gl(); App a=new App(T3.H); a.init(); String[] runs=v.length>0?v:"0 1 2 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 90 91".split(" "); int bad=0;
    for(String n:runs){ a.run=Integer.parseInt(n); Hill h=a.hill(a.run); a.r.hill(h,a.light(a.run)); Solid q=h.solid; float[] o=new float[3]; int shut=0,in=0,stuck=0,fell=0,slid=0,tries=0; String why="";
      for(float s=h.s0;s<h.len;s+=.5f) for(float w=-Math.min(3,h.hw(s)-1.5f);w<=3&&w<h.hw(s)-1.4f;w+=.5f){ V p=h.at(s,w,new V()); if(q.out(p.x,p.z,.3f,o)){ shut++; if(why.length()<60) why+=" blocked at "+Math.round(s)+" m, "+Math.round(w)+" m beside the middle;"; } }
      // from free places near both ends, aim at what is solid
      Random r=new Random(a.run); for(int end=0;end<2;end++) for(int i=0;i<160;i++){ float s=end==0?h.s0+r.nextFloat()*25:h.len-25+r.nextFloat()*35,w=(r.nextFloat()*2-1)*(h.hw(s)+6); V p=h.at(s,w,new V()); if(q.out(p.x,p.z,.5f,o)) continue; float an=0,best=99; for(int k=0;k<48;k++){ float A=k*.1309f; for(float d=1;d<Math.min(best,28);d+=.2f) if(q.at(p.x+U.sin(A)*d,p.z-U.cos(A)*d)){ best=d; an=A; break; } } if(best>28) continue; tries++; an+=(r.nextFloat()-.5f)*1.2f;
        Sim m=new Sim(h); m.game=true; m.start(p.x,-p.z,1,an); m.where(); float sp=i%3==0?3:i%3==1?9:20; m.v.set(Body.ortho(V.t(U.sin(an),0,-U.cos(an)),m.n).nrm().mul(sp)); m.yaw=an; float t=0,still=0; boolean f=false,got=false; float ox=m.p.x,oz=m.p.z;
        for(;t<16;t+=1/120f){ m.press=false; m.inSteer=t>5?0:(i&4)==0?0:(i&8)==0?.9f:-.9f; m.step(1/120f); if(m.justFell) f=true; if(m.touch) got=true; if(m.state==Sim.FALL&&m.fallT>2.3f) m.recover(); boolean gone=Math.hypot(m.p.x-ox,m.p.z-oz)<.02; still=m.speed<.15f&&m.state==Sim.GROUND?still+1/120f:0; if(still>4.5f) break; if(q.out(m.p.x,m.p.z,.1f,o)&&t>.1f){ in++; if(why.length()<160) why+=String.format(" inside at %.0f %.0f;",m.p.x,m.p.z); break; } ox=m.p.x; oz=m.p.z; }
        if(still>4.5f){ stuck++; if(why.length()<160) why+=String.format(" stuck at %.0f %.0f;",m.p.x,m.p.z); } if(f) fell++; else if(got) slid++; }
      // after the finish the game stops you, whatever your speed
      int hit=0,ends=0; float far=0; for(float w=-.7f;w<=.71f;w+=.35f) for(float sp=8;sp<=26;sp+=6) for(float an=-.5f;an<=.51f;an+=.5f){ Sim m=new Sim(h); m.game=true; m.startAt(h.len-1,w*h.hw(h.len),sp); m.yaw+=an; m.v.set(Body.ortho(V.t(U.sin(m.yaw),0,-U.cos(m.yaw)),m.n).nrm().mul(sp)); m.halt=true; ends++; float x=m.p.x,z=m.p.z; boolean b=false; for(float t=0;t<4;t+=1/120f){ m.step(1/120f); if(m.bump>2.5f) b=true; if(q.out(m.p.x,m.p.z,.1f,o)) in++; } if(b) hit++; far=Math.max(far,(float)Math.hypot(m.p.x-x,m.p.z-z)); }
      boolean ok=shut==0&&in==0&&stuck==0; if(!ok) bad++; System.out.printf("%s run %d %s: %d tries, %d falls, %d slid along, %d got in, %d stuck, blocked places %d; finish: stops within %.0f m, %d of %d bump into something%s%n",ok?"ok  ":"FAIL",a.run,h.real?((World)h).run.no:"",tries,fell,slid,in,stuck,shut,far,hit,ends,why); }
    System.out.println(bad+" failed"); } }
