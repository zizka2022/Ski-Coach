package ski;
import java.util.*;
/** The weather feed: rare questions, refusals, no connection, broken answers, old answers. No network is used. */
public class T9 { static int bad; static long clock=1798718400000L; static int code; static String body; static int asked; static HashMap<String,String> kv=new HashMap<String,String>();
  static App.Host H=new App.Host(){ public long now(){return clock;} public void fetch(String u,Wx.Got g){ asked++; g.got(code,body); } public String get(String k,String d){String v=kv.get(k);return v==null?d:v;} public void put(String k,String v){kv.put(k,v);} public void buzz(int k){} public boolean hasTilt(){return false;} public float tilt(){return 0;} public void exit(){} };
  static void ok(String n,boolean b){ if(!b)bad++; System.out.println((b?"ok   ":"FAIL ")+n); }
  static void run(Wx w,double hours){ for(double t=0;t<hours*60;t+=1){ w.poll(); clock+=60000; } w.poll(); }
  static String cur(float t,int c){ return "{\"current_units\":{\"time\":\"unixtime\"},\"current\":{\"time\":1,\"interval\":900,\"temperature_2m\":"+t+",\"weather_code\":"+c+",\"cloud_cover\":100,\"visibility\":900.00,\"snowfall\":0.21,\"precipitation\":0.30,\"wind_speed_10m\":21.6,\"wind_direction_10m\":270,\"wind_gusts_10m\":50.0,\"is_day\":1}}"; }
  public static void main(String[] v){ String good="["+cur(-7.4f,75)+","+cur(-3,71)+"]";
    code=200; body=good; Wx w=new Wx(H); run(w,3); ok("Three hours of play ask 6 or 7 times: "+asked,asked>=6&&asked<=7); ok("Top reads -7 °C and heavy snow",w.temp(1235).equals("-7 °C")&&Wx.words((int)w.p[0][1]).equals("heavy snow")); ok("Valley reads -3 °C",w.temp(715).equals("-3 °C")); ok("Snow falls",w.light(1200).snow>.9f&&w.light(715).snow<.5f); ok("West wind blows east",w.light(1235).wx>5&&Math.abs(w.light(1235).wz)<.1f);
    asked=0; Wx q=new Wx(H); q.poll(); ok("A restart keeps the weather and does not ask again",q.on()&&asked==0);
    code=429; body="{\"error\":true,\"reason\":\"Daily API request limit exceeded. Please try again tomorrow.\"}"; clock+=31*60000; asked=0; run(q,2); ok("Over the limit: asks once, keeps the last weather",asked==1&&q.on()); long d0=clock/86400000L; run(q,30); ok("Asks again only the next day: "+asked,asked<=3); ok("Weather older than 12 hours is dropped",!q.on());
    kv.clear(); code=0; body=null; asked=0; Wx o=new Wx(H); run(o,24); ok("No connection for a day: "+asked+" tries",asked<=9&&!o.on());
    for(String s:new String[]{"","<html>login</html>","{\"current\":{","[{\"current\":{\"temperature_2m\":null}},{\"current\":{}}]",cur(1,1),good.replace("-7.4","1e99").substring(0,200)}){ kv.clear(); code=200; body=s; o=new Wx(H); o.poll(); o.poll(); ok("Broken answer is refused: "+(s.length()>22?s.substring(0,22):s),!o.on()); }
    kv.clear(); body=good; o=new Wx(H); o.live=false; asked=0; run(o,5); ok("Switched off: never asks",asked==0);
    Calendar c=Calendar.getInstance(TimeZone.getTimeZone("UTC")); c.set(2026,11,31,11,0,0); V s=Wx.sun(c.getTimeInMillis()); double el=Math.asin(s.y)/U.DEG,az=(Math.toDegrees(Math.atan2(s.x,-s.z))+360)%360; System.out.printf("sun Dec 31 12:00 local: %.1f high, %.0f from north%n",el,az); ok("Midday sun is low in the south",el>15&&el<17.5&&az>172&&az<184); c.set(2026,5,21,11,0,0); s=Wx.sun(c.getTimeInMillis()); ok("Summer sun is high",Math.asin(s.y)/U.DEG>61);
    System.out.println(bad+" failed"); } }
