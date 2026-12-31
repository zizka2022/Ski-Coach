package ski;
/** The skier's view at given metres of a run, the same in every version: T28 name run metres side ... Pictures out/name_0.png on */
public class T28 { public static void main(String[] v) throws Exception { Bench.gl(); App a=new App(T3.H); a.init(); T3.a=a; T3.kv.put("hint","1"); a.r.waitShade=true; a.race=false; for(int i=1,k=0;i+2<v.length;i+=3){ a.run=Integer.parseInt(v[i]); a.hill(a.run); T3.mode(App.PLAY); a.sim.startAt(Float.parseFloat(v[i+1]),Float.parseFloat(v[i+2]),10); a.snap(); a.toastT=0; T3.f(34); a.toastT=0; T3.shot(v[0]+"_"+k++); } } }
