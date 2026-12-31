package ski;
/** Everything that describes one moment of a skier: where the skis are, how the body stands on them. Angles in radians, + is right. */
public final class Ride {
  public final V pos=new V(), n=new V(0,1,0), fa3=new V();
  public float yaw, travel, speed;           // ski heading, direction of travel (0 = downhill, -z)
  public float edgeL, edgeR, wedge, width=.14f, lead; // lead: + right ski ahead
  public float wR=.5f, fa;                   // share of weight on the right ski; -1 heels .. +1 balls of the feet
  public float h=.80f, lean, ang, pitch=.42f, twist; // hip height along the support line, lean of that line, sideways bend back at the hip, bend forward, upper-body turn
  public float liftL, liftR, tuck, plantL, plantR, arms, stiff, headYaw, fall, bend, air;
  public float load=1;                       // total push from the snow, 1 = body weight
  public float slip;                         // angle between ski heading and travel
  public float phase;                        // clip helper: turn phase
  /** pushing along on the flat: how much both poles push, how much the legs skate, and where in the cycle (0 = the poles go in) */
  public float pole, skate, cyc;
  public boolean onSnow=true;
  public void set(Ride o){ mix(o,o,0); }
  public void mix(Ride a,Ride b,float k){
    pos.set(a.pos.lerp(b.pos,k)); n.set(a.n.lerp(b.n,k).nrm()); yaw=a.yaw+U.wrap(b.yaw-a.yaw)*k; travel=a.travel+U.wrap(b.travel-a.travel)*k; speed=U.mix(a.speed,b.speed,k);
    edgeL=U.mix(a.edgeL,b.edgeL,k); edgeR=U.mix(a.edgeR,b.edgeR,k); wedge=U.mix(a.wedge,b.wedge,k); width=U.mix(a.width,b.width,k); lead=U.mix(a.lead,b.lead,k);
    wR=U.mix(a.wR,b.wR,k); fa=U.mix(a.fa,b.fa,k); h=U.mix(a.h,b.h,k); lean=U.mix(a.lean,b.lean,k); ang=U.mix(a.ang,b.ang,k); pitch=U.mix(a.pitch,b.pitch,k); twist=U.mix(a.twist,b.twist,k);
    liftL=U.mix(a.liftL,b.liftL,k); liftR=U.mix(a.liftR,b.liftR,k); tuck=U.mix(a.tuck,b.tuck,k); plantL=U.mix(a.plantL,b.plantL,k); plantR=U.mix(a.plantR,b.plantR,k);
    arms=U.mix(a.arms,b.arms,k); stiff=U.mix(a.stiff,b.stiff,k); headYaw=U.mix(a.headYaw,b.headYaw,k); fall=U.mix(a.fall,b.fall,k); bend=U.mix(a.bend,b.bend,k); air=U.mix(a.air,b.air,k);
    load=U.mix(a.load,b.load,k); slip=U.mix(a.slip,b.slip,k); pole=U.mix(a.pole,b.pole,k); skate=U.mix(a.skate,b.skate,k); cyc=k<.5f?a.cyc:b.cyc; phase=k<.5f?a.phase:b.phase; onSnow=k<.5f?a.onSnow:b.onSnow;
  }
}
