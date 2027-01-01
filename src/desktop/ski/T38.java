package ski;
import java.io.*; import java.util.*;
/** Records how the careful test skier races down every run, for the silver-time skier in the game: T38 writes assets/pace.bin. Needed again when a run or the skiing changes. */
public class T38 { public static void main(String[] v) throws Exception { Bench.gl(); App a=new App(T3.H); a.init(); ByteArrayOutputStream all=new ByteArrayOutputStream(); DataOutputStream o=new DataOutputStream(all); ArrayList<Integer> R=new ArrayList<Integer>(); for(int i=0;i<3;i++) R.add(i); for(int i=App.RB;i<App.RB+17;i++) R.add(i); o.writeInt(R.size());
    for(int k:R){ Hill h=a.hill(k); Sim m=new Sim(h); m.startAt(h.s0,0,3.4f); V c=h.at(h.s0,0,new V()).keep(); ArrayList<short[]> q=new ArrayList<short[]>(); float t=0; int falls=0; while(m.prog<h.len&&t<600){ if(t>=q.size()*Pace.STEP) q.add(new short[]{(short)Math.round((m.p.x-c.x)*10),(short)Math.round((m.p.z-c.z)*10)}); m.pilotGates(); m.step(1/120f); t+=1/120f; if(m.justFell) falls++; if(m.state==Sim.FALL&&m.fallT>2.3f) m.recover(); }
      o.writeInt(k); o.writeInt(q.size()); o.writeFloat(t); for(short[] s:q){ o.writeShort(s[0]); o.writeShort(s[1]); } System.out.printf("%d %s: %.1f s, par %.0f, falls %d%n",k,h.name,t,a.par(k),falls); }
    FileOutputStream f=new FileOutputStream("assets/pace.bin"); f.write(all.toByteArray()); f.close(); System.out.println(all.size()+" bytes"); } }
