/** The coach and the gold arc teach the same moment: a player who changes sides at the coach's yellow mark must hear that it was right. T44 [runs] */
package ski;
public class T44 {
  public static void main(String[] v) throws Exception {
    Bench.gl(); App a=new App(T3.H); a.init(); T3.a=a; T3.kv.put("hint","1"); for(String k:new String[]{"know","knowJ","knowI","knowS","knowB"}) T3.kv.put(k,"9"); a.ui.insL=a.ui.insR=Bench.INS;
    String[] runs=v.length>0?v:"0 1 2 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 90 91".split(" "); int good=0,all=0;
    for(String n:runs){ a.run=Integer.parseInt(n); a.trip=a.run>=90; a.coach=true; a.race=false; T3.mode(App.PLAY); a.count=0; a.r.hidden=a.ui.hidden=true; Lead l=a.lead; Sim m=a.sim; V to=new V(); float vb=0,wb=0; int was=0,g=0,e=0,o=0,falls=0,st=0;
      for(float t=0;!a.finished&&t<500;t+=1/60f){ int d=l.on?l.dir(m.prog+.1f*m.speed):0; l.at(Math.min(m.prog+4+.62f*m.speed,m.H.len),to); m.aim(to.x,to.z,1); float w=m.inSteer; int now=d==0?(Math.abs(w)>.35f?(int)Math.signum(w):0):w*d<-.45f?0:d;
        if(now!=was){ if(was!=0) T3.upp(was<0?0:1,was<0?300:a.ui.W-260,500); if(now!=0) T3.dn(now<0?0:1,now<0?300:a.ui.W-260,500); was=now; }
        int j=a.feel.just,k=a.feel.good,x=a.feel.early,y=a.feel.late; float left=l.change(m.prog)-m.prog; a.frame(1/60f,Bench.W,Bench.H); if(m.state!=st){ st=m.state; if(st==Sim.FALL){ falls++; System.out.printf("  fell at %.0f m, %.0f km/h before, with %.2f place %d: %s%n",m.prog,vb*3.6f,wb,Sim.place(m.steep(),m.H.hw(m.prog),m.ice,vb),m.fellWhy); } } if(m.tipK==0){ vb=m.speed; wb=m.with; }
        if(left>=0&&left<14&&l.away(m.p.x,m.p.z,m.prog)<5){ g+=a.feel.just-j+a.feel.good-k; e+=a.feel.early-x; o+=a.feel.late-y; } }
      if(was!=0) T3.upp(was<0?0:1,was<0?300:a.ui.W-260,500); good+=g; all+=g+e+o; boolean ok=g>=.8f*(g+e+o)-1; System.out.printf("%s run %d: let go at the mark %d times, right %d, too early %d, too late %d, falls %d%n",ok?"ok  ":"FAIL",a.run,g+e+o,g,e,o,falls); }
    System.out.printf("%d of %d right%n",good,all); } }
