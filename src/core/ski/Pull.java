package ski;
/** How far the thumb that holds a side has been pulled down towards the player since it was put there, 0..1. Measured in millimetres, so it feels the same on a phone and on a tablet. A thumb wanders a few millimetres while it holds, and that does nothing. */
final class Pull {
  static final float SLACK=5,FULL=14; final float[] top=new float[10]; final boolean[] held=new boolean[10];
  float read(Ui ui,float ppi,boolean any){ float mm=ppi/25.4f/ui.s,best=0; for(int i=0;i<10;i++){ if(!ui.down[i]){ held[i]=false; continue; } if(!held[i]){ held[i]=true; top[i]=ui.sy[i]; } /* pushed back up: measure from there */ top[i]=Math.min(top[i],ui.ty[i]); top[i]=Math.max(top[i],ui.ty[i]-(FULL+4)*mm); best=Math.max(best,U.c01(((ui.ty[i]-top[i])/mm-SLACK)/(FULL-SLACK))); } return any?best:0; }
}
