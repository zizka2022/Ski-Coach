package ski;
import java.io.*; import java.util.*;
/** Start-up time, app restart, picture size changes, sound check. */
public class T5 { public static void main(String[] v) throws Exception { Bench.W=Integer.parseInt(v[0]);Bench.H=Integer.parseInt(v[1]); Bench.gl(); long t0=System.nanoTime(); App a=new App(T3.H); a.init(); System.out.println("init ms "+(System.nanoTime()-t0)/1000000); a.frame(.016f,Bench.W,Bench.H);
  a=new App(T3.H); a.init(); T3.a=a; T3.mode(App.HOME); a.r.scale=.8f; T3.f(3); T3.shot("b_home"); for(int r=0;r<3;r++){ a.run=r; t0=System.nanoTime(); T3.mode(App.PLAY); System.out.println("run "+r+" ms "+(System.nanoTime()-t0)/1000000); }
  a.r.scale=.56f; T3.all=true; for(int i=0;i<700;i++){ a.sim.pilotGates(); T3.f(1); } T3.all=false; T3.shot("b_play56"); a.r.scale=.8f; T3.shot("b_play80");
  int err=org.lwjgl.opengles.GLES20.glGetError(); System.out.println("gl error "+err);
  Snd s=a.snd; int N=Snd.SR*12; short[] b=new short[N*2],c=new short[1024]; long tt=System.nanoTime(); for(int i=0;i*1024<N*2-1024;i++){ float t=i*512f/Snd.SR; s.wind=U.c01(t/6); s.carve=t>4?.6f*U.c01(U.sin(t*2)):0; s.skid=t>8?.8f:0; int k=(int)(t/1.0f); if((int)((t-512f/Snd.SR)/1.0f)!=k) s.play(k%8,1); s.fill(c,1024); System.arraycopy(c,0,b,i*1024,1024);} System.out.println("sound ms for 12 s: "+(System.nanoTime()-tt)/1000000); int clip=0; for(int q=0;q<12;q++){ double e=0,m=0; for(int i=q*Snd.SR*2;i<(q+1)*Snd.SR*2;i++){ double x=b[i]/32768.; e+=x*x; m=Math.max(m,Math.abs(x)); if(Math.abs(b[i])>32700)clip++; } System.out.printf("s%d rms %.3f peak %.2f%n",q,Math.sqrt(e/Snd.SR/2),m);} System.out.println("clipped "+clip);
  Runtime rt=Runtime.getRuntime(); System.gc(); System.out.println("heap MB "+(rt.totalMemory()-rt.freeMemory())/1048576); } }
