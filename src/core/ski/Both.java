package ski;
/** Practice for the two turns: the coach calls a carve or a skid, the player does it with the thumbs as on a run, and hears what it really was. */
final class Both {
  /** the calls: 1 carve, 0 skid. First one at a time, then mixed */ static final int[] ASK={1,1,0,0,1,0,1,0};
  final App a; int at,tries,wrongs; boolean won; float slow=1,msgT,cutSum; String m1="",m2=""; int mc; Both(App a){ this.a=a; }
  void start(){ Hill h=a.hill(App.HK); a.r.hill(h,R.Light.day(3)); at=tries=wrongs=0; won=false; msgT=0; slow=1; a.r.skiers.add(a.me); a.sim=new Sim(h); a.sim.game=a.sim.steady=true; a.finished=false; a.feel.start(true); place(); }
  void place(){ Sim m=a.sim; m.startAt(45,0,9f); a.log.clear(); a.acc=0; a.r.trails.clear(); a.r.puffs.clear(); a.copy(); a.camYaw=0; a.snap(); }
  void say(String s,String t,int c){ m1=s; m2=t; mc=c; msgT=3.4f; }
  void frame(){ Sim m=a.sim; Ui ui=a.ui; float dt=a.dt; boolean ready=a.mt>.8f||at>0||tries>0;
    if(!won&&ready){ a.input(); boolean steer=Math.abs(m.steer)>.3f; slow=U.damp(slow,at<4&&steer&&m.speed>4?.55f:1,6,dt); /* the first ones in slow motion */ a.acc+=dt*slow; float h=1/120f; while(a.acc>=h){ a.acc-=h; m.step(h); a.feel.step(m); TurnLog.Turn t=a.log.step(m,h); if(t!=null&&!won) judge(t); a.events(); } a.feel.frame(m,dt); a.copy(); a.r.trails.lay(0,a.me,m.H); a.r.puffs.spray(a.me,dt*slow,m.speed); }
    a.r.puffs.step(dt*slow); a.chase(dt,false); a.sounds(m); if(!won&&(m.prog>m.H.len-35||m.state==Sim.FALL&&m.fallT>2.4f)) place();
    ui.oy=-ui.M; if(ui.icon(Ui.X,ui.insL+58,58,28,0xee1b2940,Ui.WHITE)) a.go(App.LESSON); if(a.homeIcon()) a.go(App.HOME);
    if(!won){ boolean c=ASK[at]==1; int col=c?Ui.YEL:Feel.SKID; String t=c?"Carve":"Skid",u=a.steerMode==1&&a.host.hasTilt()?c?"Tilt, keep your thumbs off the glass, change sides at gold":"Tilt and hold one thumb on the glass":c?"Hold a side, thumb still, let go at gold":"Hold a side and pull that thumb down"; float w=Math.max(ui.tw(u,23,0),260)+60; ui.rect(ui.W/2-w/2,22,w,96,20,0xee101a2a); ui.text(t,ui.W/2,64,40,1,col,1); ui.text(u,ui.W/2,100,23,0,Ui.WHITE,1);
      for(int i=0;i<ASK.length;i++){ float x=ui.W/2+(i-(ASK.length-1)/2f)*34; int q=ASK[i]==1?Ui.YEL:Feel.SKID; ui.disc(x,140,10,i<at?q:0xcc101a2a); ui.ring(x,140,10,i==at?3.5f:2,i<=at?q:0x88ffffff); }
      if(msgT>0){ msgT-=dt; float al=U.c01(msgT*3),W=Math.max(ui.tw(m1,29,1),ui.tw(m2,22,0))+66; ui.rect(ui.W/2-W/2,162,W,88,18,Ui.alpha(0xee101a2a,al)); ui.text(m1,ui.W/2,200,29,1,Ui.alpha(mc,al),1); ui.text(m2,ui.W/2,232,22,0,Ui.alpha(Ui.WHITE,al),1); }
      ui.oy=0; a.feel.hud(m); ui.oy=ui.M; a.feel.blend(ui.W/2-130,628,260); if(tries==0) a.pads(.95f); ui.oy=0; }
    else { ui.oy=0; a.r.dim=U.damp(a.r.dim,.55f,4,dt); a.r.soft=3; float w=640,x=ui.W/2-w/2; ui.rect(x,176,w,330,26,0xf5111c2e); ui.disc(ui.W/2,232,30,Ui.GOOD); ui.sym(Ui.CHECK,ui.W/2,232,15,Ui.INK); ui.text("You can do both",ui.W/2,308,38,1,Ui.WHITE,1); ui.text(wrongs==0?"Every turn as called.":ASK.length+" turns as called, in "+tries+" tries.",ui.W/2,348,22.5f,0,Ui.MUTE,1); if(ui.button("Again",x+36,398,170,70,0)) a.go(App.DRILL); if(ui.button("Next lesson",x+222,398,w-258,70,1)){ a.lesson++; a.step=0; a.mode=App.LEARN; a.go(App.LESSON); } } }
  /** did the thumb stay still? */ boolean m0(TurnLog.Turn t){ return a.sim.carved>.8f; }
  void judge(TurnLog.Turn t){ if(t.v0<3.5f) return; tries++; int pc=Math.round(t.cut*100); boolean want=ASK[at]==1,ok; int off=Math.round((t.v0-t.v1)*3.6f);
    if(want){ ok=t.cut>.70f; if(ok) say("A carve, "+pc+"% cut","Two thin lines, and you kept your speed",Ui.YEL); else if(t.v0<7.5f&&m0(t)) say("Too slow to carve","Let the skis run first, then tip them",Ui.WHITE); else say("That one slid","Only "+pc+"% cut. Keep your thumb still and wait for the edge",Ui.WHITE); }
    else { ok=t.cut<.40f&&t.dur>.7f; if(ok) say("A skid"+(off>1?", "+off+" km/h slower":""),"A wide brushed band, and you stay in control",Feel.SKID); else if(t.cut>=.40f) say("That one cut, "+pc+"%","Pull your thumb further down while you hold",Ui.WHITE); else say("Keep it going","Hold the skid until you cross the hill",Ui.WHITE); }
    if(ok){ at++; a.snd.play(Snd.GOOD,.8f); if(at>=ASK.length){ won=true; a.snd.play(Snd.WIN,1); a.host.buzz(1); } } else wrongs++; }
}
