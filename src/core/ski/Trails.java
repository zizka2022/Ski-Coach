package ski;
import java.nio.*;
/** Tracks the skis leave: thin lines when carving, wide brushed marks when skidding. */
public final class Trails {
  static final int MAX=9000,VS=44; int vao,vb,head,total; final ByteBuffer one=U.buf(6*VS); public int limit=-1; public int count(){return total;}
  static final class Pen{ boolean on,live; final V l=new V(),r=new V(),ac=new V(); float str,skid,x0,x1; V last=new V(); }
  final Pen[] pens=new Pen[32]; { for(int i=0;i<32;i++)pens[i]=new Pen(); }
  void init(){ vao=Gx.genVertexArray();vb=Gx.genBuffer();Gx.bindVertexArray(vao);Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSize(G.ARRAY_BUFFER,(MAX+32)*6*VS,G.DYNAMIC_DRAW);Gx.enableVertexAttribArray(0);Gx.vertexAttribPointer(0,3,G.FLOAT,false,VS,0);Gx.enableVertexAttribArray(1);Gx.vertexAttribPointer(1,4,G.FLOAT,false,VS,12);Gx.enableVertexAttribArray(2);Gx.vertexAttribPointer(2,4,G.FLOAT,false,VS,28);Gx.bindVertexArray(0); }
  public void clear(){ head=total=0; limit=-1; for(Pen p:pens)p.on=p.live=false; } public void lift(int slot){ for(int k=0;k<2;k++) pens[slot*2+k].on=pens[slot*2+k].live=false; }
  void vert(V p,float x,float s,float sk,V ac){ one.putFloat(p.x).putFloat(p.y).putFloat(p.z).putFloat(x).putFloat(s).putFloat(sk).putFloat(0).putFloat(ac.x).putFloat(ac.y).putFloat(ac.z).putFloat(0); }
  /** lay track under one skier (slot 0..15) */
  public void lay(int slot,Skier s,Hill H){ Ride r=s.r; for(int k=0;k<2;k++){ Pen p=pens[slot*2+k]; float lift=k==0?r.liftL:r.liftR; if(!r.onSnow||lift>.03f||r.air>.5f){p.on=p.live=false;continue;}
      V c=s.b.sole[k]; float yaw=r.yaw-(k==0?-1:1)*r.wedge; float sl=U.wrap(yaw-r.travel); float sk=U.c01(Math.abs(U.sin(sl))*2.2f); float hw=.052f+.80f*Math.abs(U.sin(sl)); float w=k==0?1-r.wR:r.wR; float str=U.cl(.45f+.6f*w*r.load,.35f,1)*(1-.25f*sk);
      V t=V.t(U.sin(r.travel),0,-U.cos(r.travel)), ac=V.t(-t.z,0,t.x); V ctr=V.t(c.x,0,c.z).mad(t,-(.06f+.77f*Math.abs(U.cos(sl)))); 
      boolean far=!p.on||ctr.sub(p.last).len()>=(sk>.3f?.16f:.28f);
      float gap=Math.abs(s.b.sole[1].sub(s.b.sole[0]).dot(ac))*.5f, W=hw*1.25f, in=Math.min(W,gap), q0=k==1?in/W:1, q1=k==0?in/W:1; V a=ctr.mad(ac,-W*q0),b=ctr.mad(ac,W*q1); a.y=H.y(a.x,a.z)+.003f;b.y=H.y(b.x,b.z)+.003f;
      p.live=p.on&&ctr.sub(p.last).len()<3f; if(p.live){ one.clear(); V q=p.ac; vert(p.l,-p.x0,p.str,p.skid,q);vert(p.r,p.x1,p.str,p.skid,q);vert(b,q1,str,sk,ac);vert(p.l,-p.x0,p.str,p.skid,q);vert(b,q1,str,sk,ac);vert(a,-q0,str,sk,ac);one.flip(); Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSubData(G.ARRAY_BUFFER,(far?head:MAX+slot*2+k)*6*VS,one); if(far){ head=(head+1)%MAX;total++;p.live=false; } } if(!far) continue; p.x0=q0;p.x1=q1;
      p.on=true;p.l.set(a);p.r.set(b);p.ac.set(ac);p.str=str;p.skid=sk;p.last.set(ctr); } }
  void draw(){ int n=Math.min(total,MAX); if(limit>=0)n=Math.min(n,limit); Gx.bindVertexArray(vao); Gx.drawArrays(G.TRIANGLES,0,n*6); if(limit<0) for(int i=0;i<32;i++) if(pens[i].live) Gx.drawArrays(G.TRIANGLES,(MAX+i)*6,6); }
}
