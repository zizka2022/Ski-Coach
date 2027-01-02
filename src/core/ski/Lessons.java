package ski;
import java.util.*;
/** What the coach teaches. Wording is original; the technique follows the instructor material listed in SOURCES.md. */
public final class Lessons {
  // things drawn on the skier
  public static final int LINES=1,COM=2,WEIGHT=4,EDGE=8,FACE=16,HANDS=32,JOINTS=64,TRACK=128,FEET=256,POLE=512,SLIDE=1024,ACROSS=2048;
  public static final class Step { String title,text; int clip,bad=-1,vs=-1; /** another kind of turn beside it, both right */ Step vs(int k){ vs=k; return this; } boolean two(){ return bad>=0||vs>=0; } float yaw,pit,dist,speed=1; int show; float u0=-1,u1=-1; String note; int noteAt; boolean both; float a0=-1,a1=-1;
    Step(String t,String x,int clip,float yaw,float pit,float dist,int show){title=t;text=x;this.clip=clip;this.yaw=yaw;this.pit=pit;this.dist=dist;this.show=show;}
    Step bad(int e){bad=e;return this;} Step slow(float s){speed=s;return this;}
    /** slow down between turn phases u0..u1 (or seconds) and show a note at a body part */
    Step note(float a,float b,String s,int at){u0=a;u1=b;note=s;noteAt=at;return this;} }
  public static final int A_OUT=0,A_IN=1,A_HIPS=2,A_CHEST=3,A_KNEE=4,A_HAND=5,A_SHIN=6,A_TIPS=7,A_TAILS=8;
  public static final class Lesson { String name,sum; Step[] steps; int drill; Lesson(String n,String s,int drill,Step... st){name=n;sum=s;this.drill=drill;steps=st;} }
  public static final int D_NONE=0,D_STOP=1,D_WEDGE=2,D_TIMING=3,D_PARALLEL=4,D_BOTH=5;
  public static final String[] GROUP={"Start here","Parallel turns","Faster"};
  static final float SIDE=90,BEHIND=180,FRONT=0; // camera direction round the skier
  public static final Lesson[] L={
   new Lesson("Stand ready","The stance every turn starts from",D_NONE,
    new Step("Bend a little everywhere","Ankles, knees and hips all bend. No single joint does the work. From here you can move up or down at any time.",Clip.STANCE,SIDE-12,8,3.7f,JOINTS),
    new Step("Match your back to your shins","Your back leans forward as much as your shins do. Look at the two lines: they run side by side.",Clip.GLIDE,SIDE,6,3.6f,LINES),
    new Step("Stand on the whole foot","Rock back, then forward, then settle in the middle. You want heel and ball of the foot down together. Your shins touch the boots without pushing hard.",Clip.ROCK,SIDE,5,3.6f,COM|FEET),
    new Step("Keep your hands where you see them","Hands in front, a little wider than your hips. If you can see both gloves, your weight stays forward.",Clip.GLIDE,FRONT+28,8,3.5f,HANDS),
    new Step("Mistake: sitting back","Hips behind the heels take the weight off the ski tips. The skis stop steering and your thighs tire fast.",Clip.GLIDE,SIDE,6,4.5f,COM|FEET).bad(Clip.BACK),
    new Step("Mistake: bending only at the waist","With straight legs you can't soak up a bump. Bend the ankles first and the rest follows.",Clip.GLIDE,SIDE,6,4.5f,LINES).bad(Clip.WAIST)),
   new Lesson("Glide and stop","The wedge, also called the snowplough",D_STOP,
    new Step("Glide on flat skis","Feet under your hips, the same weight on both. Look ahead, not at your skis.",Clip.GLIDE,BEHIND-32,14,4.0f,WEIGHT),
    new Step("Turn your feet to make a wedge","Turn both legs in so the tips come close and the tails slide apart. The turning happens under your feet. Your shoulders do nothing.",Clip.WEDGE,FRONT+16,24,4.2f,WEIGHT),
    new Step("Go wider to stop","A wider wedge tips both skis onto their inside edges. The edges scrape the snow and you slow down.",Clip.WSTOP,FRONT,12,4.9f,EDGE|WEIGHT),
    new Step("Mistake: leaning back to brake","It feels safer, but the tips go light and the wedge stops working. Stay over your feet.",Clip.WSTOP,SIDE-25,8,4.7f,COM|FEET).bad(Clip.BACK)),
   new Lesson("First turns","One ski takes your weight",D_WEDGE,
    new Step("Stand on the right ski to turn left","The ski you stand on steers. It is the one on the outside of the turn. More weight on the right turns you left. More on the left turns you right.",Clip.WTURN,BEHIND,16,4.6f,WEIGHT).note(.08f,.34f,"Weight goes to this ski",A_OUT),
    new Step("Long leg, short leg","The outside leg gets longer. The inside leg goes soft and its ski lies flatter. Think of two bike pedals.",Clip.WTURN,FRONT,10,3.9f,WEIGHT|JOINTS).slow(.7f).note(.30f,.62f,"This leg relaxes",A_IN),
    new Step("Hold it until you cross the hill","Stay on the outside ski until the skis point across the slope. Turning across the hill is what slows you, so you don't have to brake.",Clip.WTURN,BEHIND-18,36,7.5f,TRACK|WEIGHT).note(.70f,.97f,"Still on the outside ski",A_OUT),
    new Step("Mistake: leaning into the turn","Leaning your body into the turn puts the weight on the inside ski. The outside ski lets go and washes out.",Clip.WTURN,FRONT,10,5.2f,WEIGHT|COM).bad(Clip.LEANIN)),
   new Lesson("Slip and grip","How edges hold you on a slope",D_NONE,
    new Step("Flat skis slide","Stand across the hill. Roll your ankles and knees a little downhill. The skis go flat and you slip sideways.",Clip.SLIP,FRONT-88,8,4.6f,EDGE|WEIGHT).note(1.0f,1.8f,"Flat: it slides",A_OUT),
    new Step("Tipped skis grip","Roll your knees back uphill. The uphill edges bite and you stop. Small knee moves are enough.",Clip.GRIP,BEHIND-92,8,4.6f,EDGE|WEIGHT).note(2.45f,3.1f,"Edge bites: it holds",A_KNEE),
    new Step("Cross the hill on your lower ski","Most of your weight sits on the downhill ski. The uphill ski runs slightly ahead. Your chest looks a little down the hill.",Clip.TRAVERSE,FRONT+38,10,3.7f,WEIGHT|FACE),
    new Step("Mistake: hugging the hill","Leaning toward the slope feels safe. It moves your weight to the uphill ski and the lower ski slides away.",Clip.TRAVERSE,FRONT-72,8,4.9f,WEIGHT|COM).bad(Clip.UPHILL)),
   new Lesson("When to shift weight","Timing makes the turn",D_TIMING,
    new Step("Shift between turns","As one turn ends, the skis go flat for a moment. That is when your weight moves to the other ski. Watch the arrows swap.",Clip.PARALLEL,BEHIND,14,4.6f,WEIGHT).note(-.14f,.14f,"Now: step onto the new outside ski",A_OUT),
    new Step("Be there early","When the skis point straight down the hill, you already stand on the new outside ski. The turn then holds from start to end.",Clip.PARALLEL,FRONT,12,4.4f,WEIGHT|EDGE).slow(.8f).note(.38f,.60f,"Already on this ski",A_OUT),
    new Step("Mistake: shifting too late","Here the weight arrives after the skis have passed straight downhill. The tails skid out and the end of the turn is a rush.",Clip.PARALLEL,FRONT,13,5.8f,WEIGHT).slow(.7f).bad(Clip.LATE)),
   new Lesson("From wedge to parallel","Let the inside ski catch up",D_NONE,
    new Step("Start with a small wedge","Open a small wedge and stand on the new outside ski, just like your first turns.",Clip.STEM,BEHIND,18,4.8f,WEIGHT).note(-.08f,.22f,"Small wedge",A_TAILS),
    new Step("Let the light ski turn in","Once you balance on the outside ski, the inside ski carries almost nothing. Turn that foot until both skis match.",Clip.STEM,FRONT+8,14,4.3f,WEIGHT).slow(.8f).note(.36f,.68f,"This ski turns to match",A_IN),
    new Step("Match a little sooner each time","First the skis match near the end of the turn. Then in the middle. Then at the start, and the wedge is gone.",Clip.STEM,BEHIND-15,40,8.0f,TRACK|WEIGHT)),
   new Lesson("A parallel turn, step by step","Finish, change, steer, build",D_PARALLEL,
    new Step("1. Finish the last turn","Skis point across the hill. You stand on the lower ski and your speed is under control. Now you can start the next one.",Clip.PARALLEL,FRONT+20,12,4.3f,WEIGHT|FACE).slow(.8f).note(.68f,.84f,"Across the hill, in balance",A_HIPS),
    new Step("2. Change edges","Ease off the lower ski and let your hips move across your feet, down the hill. Both skis go flat together, then tip the other way.",Clip.PARALLEL,FRONT,10,4.8f,WEIGHT|EDGE|COM).slow(.7f).note(-.16f,.16f,"Hips cross over the feet",A_HIPS),
    new Step("3. Steer with your legs","Stretch the new outside leg and turn both feet smoothly down the hill. Don't rush them round.",Clip.PARALLEL,BEHIND,14,5.2f,WEIGHT|EDGE).slow(.8f).note(.16f,.46f,"Long outside leg",A_OUT),
    new Step("4. Build pressure and ride it","Past straight downhill the push from the snow grows. Stay balanced on the outside ski and let it bring you round.",Clip.PARALLEL,FRONT-14,11,4.2f,WEIGHT|COM).slow(.8f).note(.50f,.80f,"The push is biggest here",A_OUT)),
   new Lesson("Legs turn, body stays calm","Upper and lower body work apart",D_NONE,
    new Step("Your chest looks down the hill","The legs turn under a quiet upper body. The yellow arrow is your chest. The white arrow is your skis.",Clip.PARALLEL,FRONT+6,30,4.8f,FACE),
    new Step("Shorter turns, bigger difference","In short turns your chest hardly moves at all. Your legs swing left and right below it.",Clip.SHORT,FRONT,18,4.4f,FACE).slow(.7f),
    new Step("Mistake: swinging the shoulders","If you throw your shoulders round to start, the whole body follows. The tails skid, and the next turn starts from a twisted position.",Clip.PARALLEL,FRONT,20,5.8f,FACE).slow(.8f).bad(Clip.ROTATE)),
   new Lesson("Pole touch","Your poles set the beat",D_NONE,
    new Step("Swing from the wrist","The arm stays in front. A small flick of the wrist swings the tip forward. You touch the snow, you don't stab it.",Clip.PARALLEL,FRONT+42,8,3.7f,HANDS|POLE).slow(.7f).note(-.20f,.06f,"Wrist swings the pole",A_HAND),
    new Step("Touch as you change edges","Right pole starts a right turn, left pole starts a left turn. The touch, the weight shift and the edge change happen together.",Clip.PARALLEL,FRONT,12,4.4f,WEIGHT|POLE).slow(.7f).note(-.10f,.08f,"Touch and shift together",A_HAND),
    new Step("Mistake: letting the hands drop","Hands by your hips pull your shoulders back, and your weight goes with them.",Clip.PARALLEL,FRONT+30,8,5.4f,HANDS|FEET).slow(.8f).bad(Clip.HANDS)),
   new Lesson("Carve and skid","Two turns, two jobs",D_BOTH,
    new Step("Two ways to turn","The carver tips the skis and they cut two thin lines. The skidder turns both legs and the skis brush a wide band. Look at the snow behind them.",Clip.CARVE,BEHIND,36,10.5f,TRACK).vs(Clip.SKID).slow(.6f),
    new Step("Carve: tip the skis and wait","Roll both ankles and knees to the side. A ski is narrow in the middle, so on its edge it turns by itself. Be patient and let it.",Clip.CARVE,BEHIND,13,5.4f,EDGE).slow(.7f),
    new Step("Carve: hips in, chest out","The faster you go, the more you lean in. Your upper body bends back over the outside ski. That keeps the edge pressed into the snow.",Clip.CARVE,FRONT,9,4.6f,WEIGHT|EDGE).slow(.6f).note(.40f,.72f,"Chest stays over this ski",A_CHEST),
    new Step("Skid: turn your legs","Keep the skis flatter and turn both legs together. The skis point further round than you travel, and that brakes. Your chest keeps looking down the hill.",Clip.SKID,FRONT+12,24,5.0f,SLIDE|FACE).slow(.6f).note(.42f,.72f,"The same slide all the way",A_TAILS),
    new Step("Mistake: kicking the tails out","One hard kick throws the skis across. They jerk, then they run straight and fast. Start gently and turn your legs all the way round.",Clip.SKID,BEHIND+12,30,8.0f,TRACK).slow(.7f).bad(Clip.KICK),
    new Step("When to use which","Carve where it is wide and even. Skid where it is steep, narrow, icy or busy, or when you are too fast. Most turns are a bit of both.",Clip.CARVE,FRONT,16,6.2f,EDGE).vs(Clip.SKID).slow(.7f)),
   new Lesson("Short turns","Rhythm for steeper slopes",D_NONE,
    new Step("Keep a steady beat","Every turn takes the same time. Count left, right, left, right. The rhythm controls your speed.",Clip.SHORT,FRONT,14,5.0f,WEIGHT|POLE),
    new Step("Stay in a narrow lane","Pick a strip a few metres wide and stay in it. Your body goes straight down the lane and your legs do the work.",Clip.SHORT,BEHIND,34,7.5f,TRACK|FACE),
    new Step("Soften, then stretch","Bend to let the skis pass under you. Stretch as you steer them to the side. Your head stays level.",Clip.SHORT,FRONT+20,8,4.0f,JOINTS|COM).slow(.55f)),
   new Lesson("Hockey stop","The quick stop",D_NONE,
    new Step("Rise and turn both legs","Stand a little taller so the skis go light. Turn both feet across the hill at the same time.",Clip.HOCKEY,FRONT+22,14,4.6f,FACE).slow(.6f).note(1.2f,2.0f,"Taller, then turn",A_HIPS),
    new Step("Then set the edges","Sink down and roll the knees uphill. Press on the lower ski. The harder the edges bite, the shorter the stop.",Clip.HOCKEY,FRONT-40,9,4.2f,EDGE|WEIGHT).slow(.6f).note(2.45f,3.2f,"Edges bite",A_OUT),
    new Step("Keep looking down the hill","Your chest and eyes stay pointed where you were going. If they turn with the skis, you spin past the stop.",Clip.HOCKEY,FRONT,22,4.8f,FACE|HANDS).slow(.6f)),
  };
  public static final int[] FIRST={0,4,9,12};
  public static final String[][] RULES={{"Respect others","Never put anyone else in danger."},{"Control your speed","Ski to your ability, the snow and the crowd."},{"The skier below has priority","Choose a line that keeps them safe."},{"Overtake with room","Leave space for any move they make."},{"Look up and down first","Before you start, enter a run or climb."},{"Stop at the side","Never in a narrow or blind spot."},{"Walk at the edge","Going up or down on foot, keep to the side."},{"Obey signs","Markers and closures are there for a reason."},{"Help after an accident","Everyone must stop and help."},{"Give your name","Everyone involved or watching swaps details."}};
}
