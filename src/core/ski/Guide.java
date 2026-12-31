package ski;
/** Tells the skier in time which way the run goes where pistes split, and helps when they end up somewhere else:
    on another piste they may ski that one or go back, off the pistes an arrow points to the snow of the run. */
final class Guide {
  static final float EARLY=150, FAR=85; final App a; World w; World.Run other; float otherT,offT,lastOn,backT; boolean card,down; float cx,cy,cw,ch;
  Guide(App a){ this.a=a; }
  void start(Hill h,float at){ w=h.real&&((World)h).ways!=null&&((World)h).bed==null?(World)h:null; other=null; otherT=offT=0; lastOn=at; card=down=false; }
  /** is this touch on the card? then it does not steer */
  boolean holds(float x,float y){ return card&&x>cx-10&&x<cx+cw+10&&y+a.ui.M>cy-10&&y+a.ui.M<cy+ch+10; }
  static int col(World.Run r){ return 0xff000000|(r==null?0x2a78cf:r.col==2?0x3b3e43:Posts.HUE[r.col]); }
  static String name(World.Run r){ return r==null?"To Svatý Petr":r.name; }
  World.Run here(){ return w.ways.own(Math.min(lastOn,w.len-40)); }
  void step(float dt){ if(w==null) return; Sim s=a.sim; float own=Math.abs(w.lat(s.p.x,s.p.z,s.prog))-w.hw(s.prog); boolean up=down&&s.state!=Sim.FALL; down=s.state==Sim.FALL; if(up&&own>4&&w.off(s.p.x,s.p.z)>3){ back(); return; } if(own<2){ if(s.state==Sim.GROUND) lastOn=s.prog; other=null; otherT=offT=0; return; }
    if(own>6&&w.off(s.p.x,s.p.z)<0){ World.Run r=w.ways.under(s.p.x,s.p.z); if(r!=null){ if(r!=other){ other=r; otherT=0; } otherT+=dt; offT=0; } } else if(own>9){ offT+=dt; if(offT>2) otherT=0; }
    if(own>FAR||w.tileOf(s.p.x,s.p.z)<0){ if(other!=null&&otherT>0&&!a.race&&!a.trip) take(other); else back(); } }
  /** carry on along the piste the skier is on now */
  void take(World.Run r){ float[] o=new float[3]; Ways.near(r,a.sim.p.x,a.sim.p.z,o); float[] l=Ways.lengths(r); int i=(int)o[1]; a.joinAt=U.mix(l[i],l[i+1],o[2]); a.joinV=a.sim.speed; for(int k=0;k<App.ORDER.length;k++) if(App.ORDER[k].equals(r.no)) a.run=App.RB+k; a.trip=false; otherT=0; other=null; a.go(App.PLAY); }
  void back(){ World.Run r=here(); a.sim.startAt(Math.max(w.s0,lastOn-14),0,5); a.r.trails.lift(0); a.snap(); a.tip("Back on "+(r==null?"the way to Svatý Petr":r.no+" "+r.name),"",1,2.2f); start(w,Math.max(w.s0,lastOn-14)); }
  /** the split ahead that the skier has to know about now, or null */
  Ways.Split ahead(){ if(w==null) return null; for(Ways.Split p:w.ways.splits){ float d=p.at+22-a.sim.prog; if(d>0&&d<EARLY+22) return p; } return null; }
  /** draws what is to be known now; y: free space under the row on top. returns how much of it is used */
  float draw(float y){ card=false; if(w==null||a.finished) return 0; Ui ui=a.ui; if(other!=null&&otherT>.8f) return lost(y,other); if(offT>1.4f) return lost(y,null); Ways.Split p=ahead(); if(p==null) return 0;
    float d=p.at-a.sim.prog,in=U.c01((EARLY-d)/12)*U.c01((d+22)/8); World.Run o=p.out.get(0).to; String t0=label(p.on),t1=label(o); float h=62,s0=27,s1=21,w0=ui.tw(t0,s0,1)+(p.on==null?92:132),w1=ui.tw(t1,s1,0)+104,g=10,L=ui.W/2-(w0+g+w1)/2; boolean left=p.side>0; float x0=left?L:L+w1+g,x1=left?L+w0+g:L;
    chip(x0,y,w0,h,p.on,t0,s0,-p.side,in,true); chip(x1,y+5,w1,h-10,o,t1,s1,p.side,in*.86f,false); return h+8; }
  String label(World.Run r){ return name(r); }
  void chip(float x,float y,float wd,float h,World.Run r,String t,float ts,int side,float in,boolean mine){ Ui ui=a.ui; if(mine) ui.rect(x-4,y-4,wd+8,h+8,20,Ui.alpha(Ui.YEL,in)); ui.rect(x,y,wd,h,16,Ui.alpha(mine?col(r):0xdd101a2a,in)); float m=y+h/2,k=mine?17:12,ax=side<0?x+k+15:x+wd-k-15; int c=Ui.alpha(mine?Ui.WHITE:Ui.MUTE,in); ui.tri(ax+side*k,m,ax,m-k*.9f,ax,m+k*.9f,c); ui.rect(side<0?ax-1:ax-k*.9f,m-k*.34f,k*.9f+1,k*.68f,1,c); float q=side<0?ax+k*.9f+(mine?28:22):ax-k*.9f-(mine?28:22),rr=mine?19:15; float tx=q; if(r!=null){ if(!mine) ui.disc(q,m,rr+2,Ui.alpha(0xffdbe4f0,in*.8f)); ui.disc(q,m,rr,Ui.alpha(mine?Ui.WHITE:col(r),in)); ui.text(r.no,q,m+rr*.36f,rr*(r.no.length()>1?1.02f:1.15f),1,Ui.alpha(mine?col(r):Ui.WHITE,in),1); tx=q-side*(rr+10); } ui.text(t,tx,m+ts*.35f,ts,mine?1:0,c,side<0?0:2); }
  float lost(float y,World.Run r){ Ui ui=a.ui; World.Run me=here(); boolean can=r!=null&&!a.race&&!a.trip; float wd=can?640:560,h=132,x=ui.W/2-wd/2; card=true; cx=x; cy=y; cw=wd; ch=h; ui.rect(x,y,wd,h,20,0xee101a2a); String mine=me==null?"the way down":me.no+" "+me.name; float m=y+30;
    if(r!=null){ ui.disc(x+34,m,18,0xffdbe4f0); ui.disc(x+34,m,16,col(r)); ui.text(r.no,x+34,m+6,17,1,Ui.WHITE,1); ui.text("You're on "+r.name+" now",x+62,m+8,24,1,Ui.WHITE,0); } else { ui.text("You're off the piste",x+30,m+8,24,1,Ui.WHITE,0); float s=a.sim.prog,h0=(float)Math.atan2(w.cx(s+15)-a.sim.p.x,-(w.cz(s+15)-a.sim.p.z)),d=U.wrap(h0-a.camYaw); pointer(x+wd-48,m,d); }
    float by=y+58,bh=60; if(can){ float b=(wd-54)/2; String t="Ski "+r.name; if(ui.button(t,x+18,by,b,bh,0)) take(r); if(ui.button("Back to "+mine,x+36+b,by,b,bh,1)) back(); } else if(ui.button("Back to "+mine,x+18,by,wd-36,bh,1)) back(); return h+8; }
  /** arrow that turns: 0 is straight ahead */
  void pointer(float x,float y,float d){ float s=U.sin(d),c=U.cos(d); a.ui.tri(x+s*19,y-c*19,x-c*15,y-s*15,x+c*15,y+s*15,Ui.YEL); float bx=x-s*15,by=y+c*15; a.ui.tri(x-c*5.5f,y-s*5.5f,x+c*5.5f,y+s*5.5f,bx+c*5.5f,by+s*5.5f,Ui.YEL); a.ui.tri(x-c*5.5f,y-s*5.5f,bx+c*5.5f,by+s*5.5f,bx-c*5.5f,by-s*5.5f,Ui.YEL); }
}
