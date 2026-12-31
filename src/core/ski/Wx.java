package ski;
import java.util.*;
/** Weather in Spindleruv Mlyn from Open-Meteo.com (CC BY 4.0): asks rarely, keeps the last answer, and turns it into light, fog, snow and wind.
 *  Only the two fixed places below are sent, nothing about the player or the device. It is a forecast model, not a slope or avalanche report. */
public final class Wx {
  public static final float LAT=50.7300f,LON=15.6000f,TOP=1235,LOW=715;
  static final String URL="https://api.open-meteo.com/v1/forecast?latitude=50.7414,50.7265&longitude=15.5829,15.6094&elevation=1235,715&current=temperature_2m,weather_code,cloud_cover,visibility,snowfall,precipitation,wind_speed_10m,wind_direction_10m,wind_gusts_10m,is_day&timeformat=unixtime&timezone=UTC";
  static final long MIN=60000L,H=60*MIN;
  /** one place: 0 temperature, 1 weather code, 2 cloud %, 3 visibility m, 4 snowfall cm, 5 precipitation mm, 6 wind km/h, 7 wind from degrees, 8 gusts km/h, 9 day */
  static final String[] KEY={"temperature_2m","weather_code","cloud_cover","visibility","snowfall","precipitation","wind_speed_10m","wind_direction_10m","wind_gusts_10m","is_day"};
  static final float[] DEF={-3,0,10,30000,0,0,8,270,12,1};
  final float[][] p={DEF.clone(),DEF.clone()}; public long at,next; int fails; boolean busy; final App.Host host; volatile Object[] in; public boolean live=true;
  Wx(App.Host h){ host=h; live=!h.get("wx","1").equals("0"); at=num("wxAt"); next=num("wxNext"); String s=h.get("wxData",""); if(s.length()>0&&!read(s)) at=0; if(next>now()+26*H) next=0; }
  long num(String k){ try{ return Long.parseLong(host.get(k,"0")); }catch(Exception e){ return 0; } }
  long now(){ return host.now(); }
  /** asks at most every 30 minutes; after a refusal it waits, up to the next day */
  void poll(){ Object[] r=in; if(r!=null){ in=null; busy=false; int code=(Integer)r[0]; String b=(String)r[1]; if(code==200&&read(b)){ at=now(); next=at+30*MIN; fails=0; host.put("wxAt",""+at); host.put("wxData",b); } else { fails++; boolean limit=code==429||b!=null&&b.contains("limit exceeded"); long day=24*H; next=limit?(now()/day+1)*day+(now()%45+5)*MIN:now()+Math.min(6*H,(10L<<Math.min(fails,6))*MIN); } host.put("wxNext",""+next); }
    if(!live||busy||now()<next) return; busy=true; host.fetch(URL,new Got(){public void got(int code,String body){ in=new Object[]{code,body==null?"":body}; }}); }
  public interface Got { void got(int code,String body); }
  /** the answer holds one "current" block for each place; anything unexpected is refused */
  boolean read(String s){ float[][] o=new float[2][]; int i=0; for(int k=0;k<2;k++){ i=s.indexOf("\"current\":{",i); if(i<0) return false; int e=s.indexOf('}',i); if(e<0) return false; String c=s.substring(i+10,e+1); i=e; o[k]=DEF.clone(); int n=0; for(int j=0;j<KEY.length;j++){ int a=c.indexOf("\""+KEY[j]+"\":"); if(a<0) continue; a+=KEY[j].length()+3; int z=a; while(z<c.length()&&"+-.0123456789eE".indexOf(c.charAt(z))>=0) z++; try{ float v=Float.parseFloat(c.substring(a,z)); if(v==v&&Math.abs(v)<1e6f){ o[k][j]=v; n++; } }catch(Exception x){} } if(n<4) return false; }
    p[0]=o[0];p[1]=o[1]; return true; }
  /** recent enough to show */
  public boolean have(){ return at>0&&now()-at<12*H&&now()>=at-H; }
  public boolean on(){ return live&&have(); }
  float v(int k,float alt){ return U.mix(p[1][k],p[0][k],U.c01((alt-LOW)/(TOP-LOW))); }
  int code(float alt){ return (int)p[alt>(TOP+LOW)/2?0:1][1]; }
  /** plain words for the weather code */
  public static String words(int c){ return c==0?"clear sky":c<=2?"some clouds":c==3?"cloudy":c==45||c==48?"fog":c>=51&&c<=57?"drizzle":c==61||c==80?"light rain":c==63||c==81?"rain":c==65||c==82?"heavy rain":c==66||c==67?"freezing rain":c==71||c==85||c==77?"light snow":c==73?"snow":c==75||c==86?"heavy snow":c>=95?"thunderstorm":"cloudy"; }
  public String temp(float alt){ return Math.round(v(0,alt))+" °C"; }
  /** gliding friction of the snow by temperature, new snow and rain, from GPS runs on groomed snow at Davos (SOURCES.md) */
  static final float[] GT={-18,.059f,-14,.052f,-9,.045f,-7,.042f,-4,.052f,0,.050f,3,.054f,8,.072f};
  public float glide(float alt){ float t=v(0,alt), g=GT[1]; for(int i=2;i<GT.length;i+=2) if(t>GT[i-2]) g=U.mix(GT[i-1],GT[i+1],U.c01((t-GT[i-2])/(GT[i]-GT[i-2]))); int c=code(alt); float fresh=Math.max(snowOf(c),U.c01(v(4,alt)/2)); return U.mix(g,t>-1?.095f:.078f,fresh)+rainOf(c)*.015f; }
  static float snowOf(int c){ return c==71||c==77?.35f:c==85?.45f:c==73?.7f:c==75||c==86?1:0; }
  static float rainOf(int c){ return c>=51&&c<=57?.3f:c==61||c==80||c==66?.5f:c==63||c==81||c==67?.8f:c==65||c==82||c>=95?1:0; }
  /** direction to the sun: x east, y up, z south */
  static V sun(long ms){ double d=ms/86400000.0+2440587.5-2451545.0, g=Math.toRadians((357.529+.98560028*d)%360), q=280.459+.98564736*d, l=Math.toRadians((q+1.915*Math.sin(g)+.020*Math.sin(2*g))%360), e=Math.toRadians(23.439-.00000036*d); double ra=Math.atan2(Math.cos(e)*Math.sin(l),Math.cos(l)), dec=Math.asin(Math.sin(e)*Math.sin(l)); double gm=(18.697374558+24.06570982441908*d)%24; double ha=Math.toRadians(gm*15+LON)-ra, la=Math.toRadians(LAT); double sy=Math.sin(la)*Math.sin(dec)+Math.cos(la)*Math.cos(dec)*Math.cos(ha); double x=-Math.cos(dec)*Math.sin(ha), n=Math.cos(la)*Math.sin(dec)-Math.sin(la)*Math.cos(dec)*Math.cos(ha); return new V((float)x,(float)sy,(float)-n); }
  static void mix(V a,float r,float g,float b,float k){ a.set(U.mix(a.x,r,k),U.mix(a.y,g,k),U.mix(a.z,b,k)); }
  /** the light on the slopes now; alt is the height of the skier */
  /** how far you see at the top (0) or in the valley (1) */
  float fogAt(int i){ int c=(int)p[i][1]; return Math.max(170,c==45||c==48?Math.min(p[i][3],260):Math.min(p[i][3],30000)); }
  /** where the clearer of the two places ends: a cloud lies on the tops, or fog fills the valley. Returns how far you see at this height, before snow and rain */
  float seeing(float alt,R.Light l){ float a=fogAt(0),b=fogAt(1),far=Math.max(a,b),near=Math.min(a,b); if(near>far*.6f) return U.mix(b,a,U.c01((alt-LOW)/(TOP-LOW))); boolean up=a<b; l.mistS=up?1:-1; l.mistY=up?LOW+(rainOf((int)p[1][1])+snowOf((int)p[1][1])>0?110:190):LOW+230; l.mistT=up?140:90; l.mistK=2.7f/near-2.7f/far; return 2.7f/(2.7f/far+l.mistK*U.c01((alt-l.mistY)*l.mistS/l.mistT)); }
  /** snow on the boughs: gone after mild days and rain, thick after snowfall and where fog freezes on the trees */
  float boughs(int i,float usual){ int c=(int)p[i][1]; float t=p[i][0]; return U.cl(usual*(1-U.ss(-2,1.2f,t))+.5f*snowOf(c)*(1-U.ss(.5f,3,t))+((c==45||c==48)&&t<0?.15f:0)-.3f*rainOf(c),0,.85f); }
  public R.Light light(float alt){ R.Light l=new R.Light(); V s=sun(now()); float el=(float)Math.asin(U.cl(s.y,-1,1))/U.DEG; float low=1-U.ss(3,20,el), night=1-U.ss(-7,1,el); int c=code(alt); float cl=U.c01(v(2,alt)/100), fogv=v(3,alt);
    // a very low sun is lifted a little, or the whole slope would be black shade
    float up=U.sin(Math.max(el,8)*U.DEG), ho=(float)Math.hypot(s.x,s.z); float k=(float)Math.sqrt(1-up*up)/Math.max(.001f,ho); l.sun=new V(s.x*k,up,s.z*k).nrm().keep();
    l.col.set(U.mix(1.68f,2.10f,low),U.mix(1.52f,1.30f,low),U.mix(1.32f,.72f,low)); l.top.set(.085f,.24f,.62f); l.low.set(U.mix(.42f,.50f,low),U.mix(.63f,.58f,low),U.mix(.95f,.82f,low)); l.haze.set(U.mix(.70f,.95f,low),U.mix(.81f,.76f,low),U.mix(.96f,.64f,low));
    float g=U.ss(.25f,1,cl); l.cloud=.08f+.82f*U.ss(.05f,1,cl); mix(l.col,.40f,.41f,.44f,g*.96f); mix(l.top,.57f,.62f,.70f,g); mix(l.low,.73f,.78f,.845f,g); mix(l.haze,.72f,.77f,.825f,g);
    if(night>0){ // moonlit snow: dim and blue, but bright enough to ski
      V m=new V(-.45f,.62f,.55f).nrm(); l.sun=(night>.5f?m:l.sun).keep(); float d=night>.5f?U.c01((night-.5f)*2):0, dk=night<=.5f?1-night*2*.75f:0; if(night<=.5f) l.col.set(l.col.x*dk,l.col.y*dk,l.col.z*dk); else l.col.set(.34f*(.3f+.7f*d),.44f*(.3f+.7f*d),.68f*(.3f+.7f*d)); mix(l.top,.018f,.035f,.095f,night); mix(l.low,.075f,.12f,.24f,night); mix(l.haze,.085f,.135f,.255f,night); }
    float q=U.c01((alt-LOW)/(TOP-LOW)); l.snow=U.mix(snowOf((int)p[1][1]),snowOf((int)p[0][1]),q); l.rain=U.mix(rainOf((int)p[1][1]),rainOf((int)p[0][1]),q); float see=seeing(alt,l), base=l.mistK>0?Math.max(fogAt(0),fogAt(1)):see; fogv=Math.min(see,l.mistK>0?see:fogv); if(l.snow>0) fogv=Math.min(fogv,l.snow<.5f?3000:l.snow<.9f?1200:520); if(l.rain>0) fogv=Math.min(fogv,l.rain<.6f?5000:2500); if(l.snow>0||l.rain>0) base=Math.min(base,l.snow>=.9f?520:l.snow>=.5f?1200:l.snow>0?3000:l.rain<.6f?5000:2500); if(l.rain<.6f&&l.snow<.1f) base*=2; /* thin drizzle: the forest close by stays dark */ float t=v(0,alt); l.wet=U.c01(U.ss(-3,1.5f,t)+.4f*l.rain)*(1-.8f*l.snow); l.boughLo=boughs(1,.40f); l.boughHi=boughs(0,.66f);
    l.fog=Math.max(.000085f,2.7f/Math.max(170,base)); // never less than 170 m, so the run can still be read
    if(fogv<1500) l.cloud=Math.max(l.cloud,.85f); if(fogv<1500&&night<.5f){ float f=1-U.ss(300,1500,fogv); mix(l.col,.33f,.34f,.37f,f); mix(l.top,.72f,.77f,.84f,f); mix(l.low,.80f,.85f,.91f,f); mix(l.haze,.76f,.80f,.85f,f); }
    float w=v(6,alt)/3.6f, a=v(7,alt)*U.DEG; l.wx=-U.sin(a)*w; l.wz=U.cos(a)*w; l.wind=U.cl(w/4.5f,.25f,3); l.night=night; return l; }
}
