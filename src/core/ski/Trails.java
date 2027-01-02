package ski;
import java.nio.*;
/** What the skis leave in the snow. Each piece of track carries its own cross-section: a carved groove, a scraped band or a light print, with the snow that was pushed out beside it. */
public final class Trails {
  static final int MAX=9000,VS=44; int vao,vb,head,total; final ByteBuffer one=U.buf(6*VS); public int limit=-1; public int count(){return total;}
  static final class Pen { boolean on,live; final V l=new V(),r=new V(),ac=new V(),last=new V(); float ul,ur,half,deep,skid,ridge,along,fresh; }
  final Pen[] pens=new Pen[32]; { for(int i=0;i<32;i++)pens[i]=new Pen(); }
  void init(){ vao=Gx.genVertexArray();vb=Gx.genBuffer();Gx.bindVertexArray(vao);Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSize(G.ARRAY_BUFFER,(MAX+32)*6*VS,G.DYNAMIC_DRAW);Gx.enableVertexAttribArray(0);Gx.vertexAttribPointer(0,3,G.FLOAT,false,VS,0);Gx.enableVertexAttribArray(1);Gx.vertexAttribPointer(1,4,G.FLOAT,false,VS,12);Gx.enableVertexAttribArray(2);Gx.vertexAttribPointer(2,4,G.FLOAT,false,VS,28);Gx.bindVertexArray(0); }
  public void clear(){ head=total=0; limit=-1; for(Pen p:pens){p.on=p.live=false;p.along=0;} } public void lift(int slot){ for(int k=0;k<2;k++) pens[slot*2+k].on=pens[slot*2+k].live=false; }
  /** u: metres across from the middle of the track, half: half its width, deep: metres into the snow, ridge: height of the snow beside it, negative when it lies on the left */
  final float[] st4=new float[4];
  void vert(V p,float u,float half,float deep,float skid,V ac,float ridge,float along){ one.putFloat(p.x).putFloat(p.y).putFloat(p.z).putFloat(u).putFloat(half).putFloat(deep).putFloat(skid).putFloat(ac.x).putFloat(ac.z).putFloat(ridge).putFloat(along); }
  /** lay track under one skier (slot 0..15) */
  public void lay(int slot,Skier s,Hill H){ Ride r=s.r; for(int k=0;k<2;k++){ Pen p=pens[slot*2+k]; float lift=(k==0?r.liftL:r.liftR)+(r.skate>.01f?Body.stride(r.cyc+(k==0?.5f:0),st4)[2]*r.skate:0); if(!r.onSnow||lift>.03f||r.air>.5f){p.on=p.live=false;continue;}
      V c=s.b.sole[k]; float yaw=r.yaw-(k==0?-1:1)*r.wedge, sl=U.wrap(yaw-r.travel)*(1-.85f*r.skate), side=Math.abs(U.sin(sl)); float edge=k==0?r.edgeL:r.edgeR, e=Math.abs(edge), push=U.cl((k==0?1-r.wR:r.wR)*2*r.load,.15f,2.4f);
      // how much of it is a clean cut, how much is brushed sideways
      float skid=U.ss(.07f,.30f,side), cut=U.ss(.05f,.35f,e)*(1-skid);
      float deep=.005f*Math.min(push,1.4f)+cut*(.010f+.018f*push*U.ss(.1f,.9f,e))+skid*.011f*push;
      if(r.skate>.01f) deep*=(1-.5f*r.skate)*U.c01(1-lift/.03f)*(p.on&&p.fresh<1?p.fresh:p.on?1:0);
      float half=U.mix(.040f,.5f*deep/(float)Math.tan(Math.max(e,.45f))+.017f,cut)+.80f*side;
      float ridge=.0015f+cut*deep*.42f+skid*(.006f+.012f*U.c01(side*r.speed/5)*Math.min(push,1.6f)); float way=skid>.4f||e<.04f?-Math.signum(sl):-Math.signum(edge); if(way==0) way=1;
      // a straight ski leaves its print at the tail, a turned one scrapes along its whole length: there the track starts right behind the ski
      float turned=U.ss(.12f,.34f,side), cot=side<.05f?0:U.cos(sl)/U.sin(sl)*turned;
      V t=V.t(U.sin(r.travel),0,-U.cos(r.travel)), ac=V.t(-t.z,0,t.x); V ctr=V.t(c.x,0,c.z).mad(t,-(1-turned)*(.02f+.77f*Math.abs(U.cos(sl)))-turned*.05f);
      // the two tracks never lie over each other: each keeps to its side of the line between the skis
      float gap=Math.abs(s.b.sole[1].sub(s.b.sole[0]).dot(ac))*.5f, loose=.045f+ridge*3.4f, ul=half+loose, ur=half+loose; if(k==1) ul=Math.min(ul,gap); else ur=Math.min(ur,gap);
      piece(p,slot*2+k,ctr,t,ac,ul,ur,cot,half,deep,skid,ridge*way,skid>.3f?.16f:.24f,H); } }
  /** what a sliding body leaves: a broad, shallow, smooth hollow with snow pushed out on both sides */
  void drag(int slot,V c,float travel,float half,float deep,Hill H){ V t=V.t(U.sin(travel),0,-U.cos(travel)),ac=V.t(-t.z,0,t.x); piece(pens[slot*2],slot*2,V.t(c.x,0,c.z),t,ac,half+.10f,half+.10f,0,half,deep,.8f,.012f,.16f,H); pens[slot*2+1].on=pens[slot*2+1].live=false; }
  private void piece(Pen p,int id,V ctr,V t,V ac,float ul,float ur,float cot,float half,float deep,float skid,float ridge,float every,Hill H){ float step=ctr.sub(p.last).len(); boolean far=!p.on||step>=every;
      V a=ctr.mad(ac,-ul).mad(t,U.cl(-ul*cot,-.85f,.85f)),b=ctr.mad(ac,ur).mad(t,U.cl(ur*cot,-.85f,.85f)); a.y=H.y(a.x,a.z)+.003f;b.y=H.y(b.x,b.z)+.003f; float al=p.along+(p.on?step:0);
      p.live=p.on&&step<3f; if(p.live){ one.clear(); V q=p.ac; vert(p.l,-p.ul,p.half,p.deep,p.skid,q,p.ridge,p.along);vert(p.r,p.ur,p.half,p.deep,p.skid,q,p.ridge,p.along);vert(b,ur,half,deep,skid,ac,ridge,al);vert(p.l,-p.ul,p.half,p.deep,p.skid,q,p.ridge,p.along);vert(b,ur,half,deep,skid,ac,ridge,al);vert(a,-ul,half,deep,skid,ac,ridge,al);one.flip(); Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSubData(G.ARRAY_BUFFER,(far?head:MAX+id)*6*VS,one); if(far){ head=(head+1)%MAX;total++;p.live=false; } } if(!far) return;
      p.fresh=p.on?Math.min(1,p.fresh+.34f):.05f; p.on=true;p.l.set(a);p.r.set(b);p.ac.set(ac);p.ul=ul;p.ur=ur;p.half=half;p.deep=deep;p.skid=skid;p.ridge=ridge;p.along=al;p.last.set(ctr); }
  void draw(){ int n=Math.min(total,MAX); if(limit>=0)n=Math.min(n,limit); Gx.bindVertexArray(vao); Gx.drawArrays(G.TRIANGLES,0,n*6); if(limit<0) for(int i=0;i<32;i++) if(pens[i].live) Gx.drawArrays(G.TRIANGLES,(MAX+i)*6,6); }
}
