package ski;
/** Puts names on the mountains and places that are really in view, one at a time and only when nothing else needs reading. Positions: OpenStreetMap. A name shows only when nothing stands between the skier and the place. */
final class Sights {
  /** name, metres above sea level (0: not a summit), east, south, metres above the ground to point at */
  static final Object[][] ALL={ {"Sněžka",1603,9898,-1529,0},{"Kotel",1435,-4950,-3237,0},{"Vysoké kolo",1509,-2268,-5971,0},{"Luční hora",1555,5969,-612,0},{"Studniční hora",1554,7657,-439,0},{"Krakonoš",1422,4661,-1258,0},{"Kozí hřbety",1387,3825,-1293,0},{"Železný vrch",1321,1976,-1687,0},{"Medvědín",1235,-1241,-2059,8},{"Stoh",1315,3559,532,0},{"Zadní Planina",1423,4855,1196,0},{"Přední Planina",1198,1545,1861,6},{"Harrachovy kameny",1421,-4327,-3460,0},{"Vrbatovo návrší",1416,-3672,-3246,0},{"Malý Šišák",1440,3449,-4046,0},{"Lysá hora",1344,-6342,-3380,0},{"Šeřín",1033,-2487,2967,0},{"Černá skála",1042,-2352,1604,0},{"Mechovinec",1081,-2061,-486,0},{"Violík",1472,-3980,-6330,0},{"Mužské kameny",1417,-624,-5980,0},{"Dívčí kameny",1414,127,-5978,0},{"Špindlerův Mlýn",0,590,-330,14},{"Svatý Petr",0,990,262,10},{"Horní Mísečky",0,-2110,-1370,10},{"Bedřichov",0,-250,-350,12},{"Hromovka",1036,377,1213,4},{"Labská reservoir",0,-849,642,1} };
  final App a; final boolean[] told=new boolean[ALL.length]; int at=-1; float age,wait,quiet,check; final V p=new V(),q=new V();
  Sights(App a){ this.a=a; }
  void start(){ java.util.Arrays.fill(told,false); java.util.Arrays.fill(skip,-1); at=-1; wait=6; quiet=0; }
  /** place i as a point in the world */
  void spot(int i,V o){ Object[] s=ALL[i]; float x=(Integer)s[2],z=(Integer)s[3]; o.set(x,World.ground(x,z)+(Integer)s[4],z); }
  /** nothing in the way: the ground and the forest are looked at every few metres */
  boolean open(V e,V t){ float dx=t.x-e.x,dz=t.z-e.z,L=(float)Math.sqrt(dx*dx+dz*dz),end=L-Math.min(L*.08f,260); if(L<350) return false; for(float s=14;s<end;s+=s<420?14:s<2500?35:90){ float k=s/L,x=e.x+dx*k,z=e.z+dz*k; if(World.ground(x,z)+World.canopy(x,z)*.9f>e.y+(t.y-e.y)*k) return false; } return true; }
  /** where it is on the screen; false when it is outside the free middle part */
  boolean seen(int i,float top){ Ui ui=a.ui; spot(i,p); if(!a.pj(p,q)) return false; return q.x>ui.insL+150&&q.x<ui.W-ui.insR-190&&q.y>top+72&&q.y<430; }
  void draw(float dt,boolean free,float top){ Ui ui=a.ui; quiet=free?quiet+dt:0; wait-=dt;
    if(at<0){ if(quiet<2.2f||wait>0||a.r.L==null||a.r.L.night>.6f) return; float best=0; int b=-1; for(int n=0;n<ALL.length;n++) if(!told[n]&&a.time>skip[n]&&seen(n,top)){ if(a.r.L.fog*q.z>.9f) continue; float w=1.2f-Math.abs(q.x-ui.W/2)/ui.W+(Integer)ALL[n][1]*.0004f; if(w>best){ best=w; b=n; } }
      if(b<0){ wait=.4f; return; } spot(b,p); if(!open(a.r.eye,p)){ skip[b]=a.time+4; wait=.1f; return; } at=b; age=0; told[b]=true; }
    age+=dt; boolean in=seen(at,top-40); if(in&&(check-=dt)<0){ check=.25f; if(!open(a.r.eye,p)) in=false; } if(!in||!free&&age>.5f) age=Math.max(age,LONG-.35f); float al=U.c01(age/.35f)*U.c01((LONG-age)/.35f); if(age>=LONG){ at=-1; wait=GAP; return; } if(q.z<.1f) return; Object[] s=ALL[at]; int h=(Integer)s[1]; String nm=(String)s[0],m=h>0?App.U1(h)+" m":""; float w1=ui.tw(nm,22,1),w2=h>0?ui.tw(m,18,0)+10:0,w=w1+w2+32,x=q.x-w/2,y=Math.max(top+4,q.y-74); ui.line(q.x,y+38,q.x,q.y-5,2.2f,Ui.alpha(0xffffffff,al*.9f)); ui.disc(q.x,q.y-3,4,Ui.alpha(0xffffffff,al)); ui.rect(x,y,w,38,12,Ui.alpha(0xcc101a2a,al)); ui.text(nm,x+16,y+27,22,1,Ui.alpha(Ui.WHITE,al),0); if(h>0) ui.text(m,x+16+w1+10,y+26,18,0,Ui.alpha(Ui.MUTE,al),0); }
  static final float LONG=5,GAP=9; /** a place that was hidden is looked at again a little later */ final float[] skip=new float[ALL.length];
}
