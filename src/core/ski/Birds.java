package ski;
import java.util.*;
/** Which birds may call where the skier is now. Only species with a source for being here in the ski season (SOURCES.md, "Birds"),
 *  each at its own height, kind of place, part of the winter, time of day and weather. Snd plays single calls of them, now and then. */
final class Birds {
  static final int CROSSBILL=0,CRESTED_TIT=1,GOLDCREST=2,COAL_TIT=3,BULLFINCH=4,WOODPECKER=5,DRUM=6,WREN=7,RAVEN=8,OWL=9,N=10;
  static final String[] NAME={"crossbill","crested tit","goldcrest","coal tit, song","bullfinch","woodpecker, call","woodpecker, drum","wren","raven","boreal owl"};
  final App a; float at=-9; Birds(App a){ this.a=a; }
  /** days since December 1. Outside the ski season the snow is still there in the game, so it counts as the middle of January */
  static int day(long ms){ Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Europe/Prague"),Locale.US); c.setTimeInMillis(ms); int m=c.get(Calendar.MONTH),d=c.get(Calendar.DAY_OF_MONTH); if(m==11) return d-1; if(m>3) return 45; return new int[]{31,62,90,121}[m]+d-1; }
  /** how likely each bird is to call, 0 to 1. alt: metres above the sea; wood: how much of the 110 m around is forest; water: a river is near; wind as in R.Light */
  static float[] fit(int day,float alt,float wood,boolean water,float night,float falling,float cloud,float wind){ float[] f=new float[N];
    float dry=1-U.ss(0,.2f,falling), calm=dry*(1-U.ss(1.1f,2,wind)), light=1-U.ss(.05f,.3f,night), forest=U.ss(.2f,.5f,wood), spruce=calm*light*forest*(1-U.ss(1250,1350,alt));
    f[CROSSBILL]=spruce*U.ss(700,850,alt); f[CRESTED_TIT]=.7f*spruce; f[GOLDCREST]=.6f*spruce; f[COAL_TIT]=day>=62?.9f*spruce:0; // sings from February
    f[BULLFINCH]=.5f*calm*light*U.ss(.08f,.3f,wood)*(1-U.ss(1250,1350,alt)); f[WOODPECKER]=.4f*spruce*(1-U.ss(1150,1250,alt)); f[DRUM]=day>=84&&cloud<.5f?.5f*f[WOODPECKER]/.4f:0; // drums from the end of February in fine weather
    f[WREN]=water&&alt<820?.8f*calm*light*(1-U.ss(.4f,.75f,cloud)):0; f[RAVEN]=.15f*dry*(1-U.ss(1.8f,2.8f,wind))*light*U.ss(850,1000,alt);
    f[OWL]=.7f*calm*forest*U.ss(.7f,.95f,night)*U.ss(720,800,alt)*(1-U.ss(1250,1350,alt)); return f; }
  static final float[] NONE=new float[N];
  float[] now(){ R.Light l=a.r.L; if(l==null||a.mode==App.LESSON) return NONE; V e=a.r.eye; float alt=1000,wood=.6f; boolean water=false;
    if(a.r.real!=null){ alt=World.ground(e.x,e.z); int n=0; for(int i=0;i<24;i++){ float d=20+90*(i%4)/3f,q=i*U.PI/12; if(World.canopy(e.x+d*U.cos(q),e.z+d*U.sin(q))>8) n++; } wood=n/24f; if(alt<820) for(int i=-5;i<=5&&!water;i++) for(int j=-5;j<=5;j++) if(World.water(e.x+i*20,e.z+j*20)){ water=true; break; } }
    return fit(day(a.host.now()),alt,wood,water,l.night,l.snow+l.rain,l.cloud,l.wind); }
  /** looked at once a second */
  void hear(){ if(a.time-at<1&&a.time>=at) return; at=a.time; a.snd.birds=now(); }
}
