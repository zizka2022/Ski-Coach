package ski;
import java.util.*;
/** Short brushes on the piste, one at the inside of each turn, as ski schools and race clubs set them for practice. Ski round them: that gives you something to aim at and a beat to keep. */
final class Brush {
  final App a; Lead own; /** x, z, way down, side it is passed on (+1: it stands to your right), metres along, place in its set, size of the set */ float[][] q=new float[0][]; final float[] bent; static final int MOST=90;
  int next,in; /** this run, and the most ever here */ public int got,all,sets,best; 
  Brush(App a){ this.a=a; bent=new float[MOST]; }
  void clear(){ got=all=sets=0; }
  /** sets them along this line: where the piste is even and has room, and clear of bumps, ice and splits */
  void lay(Hill h,Lead line,float from){ if(line==null){ if(own==null) own=new Lead(a); own.line(h,h.s0,QUICK); line=own; } ArrayList<float[]> out=new ArrayList<float[]>(),set=new ArrayList<float[]>(); V p=new V(); float end=-99;
    for(int i=0;i<=line.turns.size();i++){ float[] b=i<line.turns.size()?put(h,line,line.turns.get(i),p):null; boolean joined=b!=null&&!set.isEmpty()&&b[4]-set.get(set.size()-1)[4]<52&&b[3]!=set.get(set.size()-1)[3]; if(b!=null&&(set.isEmpty()||joined)&&set.size()<8){ set.add(b); continue; }
      if(set.size()>=3&&out.size()+set.size()<=MOST){ int k=0; for(float[] e:set){ e[5]=++k; e[6]=set.size(); out.add(e); } } set.clear(); if(b!=null) set.add(b); }
    q=out.toArray(new float[0][]); Arrays.fill(bent,0); Arrays.fill(done,false); next=in=0; best=a.feel.kv("br"+App.key(a.run)); while(next<q.length&&q[next][4]<from+14) next++; all+=q.length-next; mesh(); }
  static final float QUICK=.80f,ASIDE=1.5f;
  float[] put(Hill h,Lead l,float[] t,V p){ float s=(t[0]+t[1])/2; if(t[1]-t[0]<15||s<h.s0+45||s>h.len-50) return null; l.at(s,p); float x=p.x,z=p.z; l.at(s+1,p); float dx=p.x-x,dz=p.z-z,n=(float)Math.sqrt(dx*dx+dz*dz)+1e-5f; float e=Math.max(ASIDE,l.amp(s)*.62f)*t[2]; x-=dz/n*e; z+=dx/n*e; float la=h.lat(x,z,s); if(Math.abs(la)>h.hw(s)-3.2f) return null;
    for(float[] r:h.rolls) if(s>r[5]-13&&s<r[5]+22) return null; for(float[] r:h.ice) if(Math.abs(s-r[5])<r[3]+3) return null; if(h instanceof World){ World w=(World)h; if(h.sign(x,z,2)) return null; for(Ways.Split k:w.ways.splits) if(s>k.at-22&&s<k.at+14) return null; } float[] tw=a.r.towers; for(int i=0;i+1<tw.length;i+=2) if(Math.hypot(tw[i]-x,tw[i+1]-z)<5) return null; return new float[]{x,z,h.dir(s),t[2],s,0,0}; }
  /** after every step of the physics: which brushes were passed, and on the right side */
  void step(Sim m,float ox,float oz,float os){ while(next<q.length&&m.prog>=q[next][4]){ float[] b=q[next]; float k=U.c01((b[4]-os)/Math.max(1e-4f,m.prog-os)),x=U.mix(ox,m.p.x,k)-b[0],z=U.mix(oz,m.p.z,k)-b[1],o=-(x*U.cos(b[2])+z*U.sin(b[2]))*b[3]; if(b[5]==1) in=0; boolean ok=m.state!=Sim.FALL&&o>-.35f&&o<7.5f; if(Math.abs(o)<.45f&&m.state==Sim.GROUND){ bent[next]=1; a.snd.play(Snd.DULL,.5f); }
      if(ok){ done[next]=true; got++; in++; boolean full=in==(int)b[6]; if(full) sets++; m.flow=Math.min(1,m.flow+(full?.12f:.03f)); a.feel.brush(full,in,b[3]); if(got>best){ best=got; a.host.put("br"+App.key(a.run),""+best); } } next++; } }
  /** on the screen: one dot for each brush of the set you are in */
  void hud(float dt){ if(next>=q.length||a.finished) return; float[] b=q[next]; int k=(int)b[5]-1,n=(int)b[6]; float d=b[4]-a.sim.prog,al=k>0?1:1-U.ss(34,50,d); if(al<.03f) return; Ui ui=a.ui; p.set(b[0],a.sim.H.y(b[0],b[1])+1.45f,b[1]); if(d>4&&a.pj(p,s)){ float z=U.cl(190/s.z,6,18),e=U.ss(4,9,d)*al; ui.tri(s.x-z,s.y-z,s.x+z,s.y-z,s.x,s.y+z*.5f,Ui.alpha(Ui.YEL,e)); } V hp=a.me.b.base; p.set(hp.x,hp.y,hp.z); if(!a.pj(p,s)) return; float y=Math.min(s.y+ui.H*.62f/Math.max(2.5f,s.z)*.42f+26,ui.H-70),w=26,x=s.x-(n-1)*w/2; ui.rect(x-18,y-15,(n-1)*w+36,30,15,Ui.alpha(0xff101a2a,.50f*al)); for(int i=0;i<n;i++){ float X=x+i*w; if(i<k&&done[next-k+i]) ui.disc(X,y,7.5f,Ui.alpha(Ui.YEL,al)); else ui.ring(X,y,6.5f,2,Ui.alpha(i==k?Ui.WHITE:0xffaeb9c8,al*(i<k?.45f:i==k?1:.7f))); } } final V p=new V(),s=new V(); final boolean[] done=new boolean[MOST];
  // ---- what is drawn
  Geo[] g; boolean fresh; void mesh(){ fresh=true; if(g==null){ g=new Geo[2]; for(int i=0;i<2;i++) g[i]=new Geo().c(0x1c1f24).box(0,.02f,0,.11f,.03f,.11f).c(i==0?0xe02a2a:0x1f63d8).rod(Geo.p(0,0,0),Geo.p(0,.35f,0),.05f,.065f,7).rod(Geo.p(0,.35f,0),Geo.p(0,1.02f,0),.065f,.10f,7).done(); } }
  void draw(R r,float dt){ if(r.gates||g==null) return; boolean moves=fresh||r.brush[0]==null&&r.brush[1]==null; for(float e:bent) moves|=e>.004f; if(!moves) return; fresh=false; for(int c=0;c<2;c++){ R.L8 l=new R.L8(); for(int i=0;i<q.length;i++){ float[] b=q[i]; if((b[3]>0?0:1)!=c) continue; bent[i]=bent[i]<.005f?0:U.damp(bent[i],0,1.6f,dt); l.put(b[0],a.sim.H.y(b[0],b[1]),b[1],1,-b[2],1-.72f*bent[i]); } r.brush[c]=l.n>0?new R.Prop(g[c],l.get()):null; } }
}
