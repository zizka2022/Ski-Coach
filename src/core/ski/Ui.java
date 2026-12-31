package ski;
import java.nio.*; import java.util.*;
/** 2D layer: panels, text, buttons, lines. Coordinates are design units: screens are laid out on a block 720 high that sits in the middle. On squarer screens (tablets) M units are free above and below it. */
public final class Ui {
  public static final int INK=0xff0f1826,PANEL=0xd9101a2a,PANEL2=0xff1b2940,WHITE=0xffffffff,MUTE=0xffb4c2d6,YEL=0xffffc83d,GOOD=0xff3dd68c,BAD=0xffff5a52,CLEAR=0,LINE=0x33ffffff;
  static final int VS=36; final ByteBuffer b=U.buf(VS*6*9000); int n; int vao,vb; Sh sh; int font; float spread,px; final float[][][] gl=new float[2][400][]; int aw,ah;
  public float W,H=720,s=1,M=0,oy=0; /* oy moves what is drawn next: -M to the top edge, M to the bottom edge */ public float insL=0,insR=0; // design-space width and safe margins
  // touch
  public final boolean[] down=new boolean[10]; public final float[] tx=new float[10],ty=new float[10],sx=new float[10],sy=new float[10],lx=new float[10],ly=new float[10]; public final int[] own=new int[10]; public final long[] t0=new long[10]; boolean tapped; float tapX,tapY; public boolean tapUsed,blocked; /* blocked: a window is open on top, so nothing drawn now reacts to touch */ public String pressed; public Runnable click; public float time;
  public void init(){ sh=new Sh("ui.v","ui.f"); ByteBuffer f=Res.buf("font.bin"); aw=f.getInt();ah=f.getInt();int c=f.getInt();spread=f.getFloat();px=f.getFloat(); for(int i=0;i<c;i++){int w=f.getInt(),ch=f.getInt(); float[] g=new float[7]; for(int k=0;k<4;k++)g[k]=f.getInt(); for(int k=4;k<7;k++)g[k]=f.getFloat(); int ix=slot(ch); if(ix>=0)gl[w][ix]=g; } ByteBuffer t=U.buf(aw*ah); byte[] raw=f.array(); t.put(raw,f.position(),aw*ah).flip();
    font=Gx.genTexture();Gx.bindTexture(G.TEXTURE_2D,font);Gx.pixelStorei(G.UNPACK_ALIGNMENT,1);Gx.texImage2D(G.TEXTURE_2D,0,G.R8,aw,ah,G.RED,G.UNSIGNED_BYTE,t);R.par(G.LINEAR,G.LINEAR,G.CLAMP_TO_EDGE);
    vao=Gx.genVertexArray();vb=Gx.genBuffer();Gx.bindVertexArray(vao);Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSize(G.ARRAY_BUFFER,b.capacity(),G.STREAM_DRAW);Gx.enableVertexAttribArray(0);Gx.vertexAttribPointer(0,4,G.FLOAT,false,VS,0);Gx.enableVertexAttribArray(1);Gx.vertexAttribPointer(1,4,G.UNSIGNED_BYTE,true,VS,16);Gx.enableVertexAttribArray(2);Gx.vertexAttribPointer(2,4,G.FLOAT,false,VS,20);Gx.bindVertexArray(0); }
  static int slot(int c){ if(c<256)return c; if(c==0x2013)return 256;if(c==0x2019)return 257;if(c==0x2018)return 258;if(c==0x201c)return 259;if(c==0x201d)return 260;if(c==0x2026)return 261; if(c>=0x100&&c<0x180) return 262+c-0x100; return -1; }
  /** at least 1480 units fit across, so the same screens fit phones and tablets */
  public void size(int w,int h){ s=Math.min(h/720f,w/1480f); W=w/s; H=h/s; M=(H-720)/2; }
  public void full(int c){ rect(-9,-M-oy-9,W+18,H+18,0,c); }
  public void begin(int w,int h){ size(w,h); oy=0; b.clear(); n=0; }
  void v(float x,float y,float u,float v,int c,float a,float q,float r,float d){ if(n>=53990)return; b.putFloat(x*s).putFloat((y+M+oy)*s).putFloat(u).putFloat(v).put((byte)(c>>16)).put((byte)(c>>8)).put((byte)c).put((byte)(c>>>24)).putFloat(a).putFloat(q).putFloat(r).putFloat(d); n++; }
  public static int alpha(int c,float a){ return (c&0xffffff)|((int)(((c>>>24))*U.c01(a))<<24); }
  void rr(float x,float y,float w,float h,float rad,int c,float mode){ float hw=w*.5f*s,hh=h*.5f*s,p=1.5f; float x0=x-p/s,y0=y-p/s,x1=x+w+p/s,y1=y+h+p/s,ux=hw+p,uy=hh+p,r=Math.min(rad*s,Math.min(hw,hh)); v(x0,y0,-ux,-uy,c,mode,hw,hh,r);v(x1,y0,ux,-uy,c,mode,hw,hh,r);v(x1,y1,ux,uy,c,mode,hw,hh,r);v(x0,y0,-ux,-uy,c,mode,hw,hh,r);v(x1,y1,ux,uy,c,mode,hw,hh,r);v(x0,y1,-ux,uy,c,mode,hw,hh,r); }
  /** full height, one colour at the left running into another at the right */
  public void shade(float x0,float x1,int c0,int c1){ int K=24; for(int i=0;i<K;i++){ float a=i/(float)K,b=(i+1)/(float)K,y0=-M-oy-9,y1=H-M-oy+9,xa=U.mix(x0,x1,a),xb=U.mix(x0,x1,b); int ca=blend(c0,c1,a),cb=blend(c0,c1,b); v(xa,y0,0,0,ca,1,999,999,0);v(xb,y0,0,0,cb,1,999,999,0);v(xb,y1,0,0,cb,1,999,999,0);v(xa,y0,0,0,ca,1,999,999,0);v(xb,y1,0,0,cb,1,999,999,0);v(xa,y1,0,0,ca,1,999,999,0); } }
  static int blend(int a,int b,float k){ k=k*k*(3-2*k); int o=0; for(int q=0;q<32;q+=8) o|=Math.round(U.mix((a>>>q)&255,(b>>>q)&255,k))<<q; return o; }
  public void rect(float x,float y,float w,float h,float rad,int c){ if((c>>>24)!=0) rr(x,y,w,h,rad,c,1); }
  public void stroke(float x,float y,float w,float h,float rad,float th,int c){ rr(x,y,w,h,rad,c,2+Math.min(th*s,19)/40f); }
  public void disc(float x,float y,float r,int c){ rr(x-r,y-r,2*r,2*r,r,c,1); } public void ring(float x,float y,float r,float th,int c){ rr(x-r,y-r,2*r,2*r,r,c,2+Math.min(th*s,19)/40f); }
  public void line(float x0,float y0,float x1,float y1,float w,int c){ float dx=x1-x0,dy=y1-y0,l=(float)Math.sqrt(dx*dx+dy*dy); if(l<.01f)return; float hw=w*.5f+.7f/s,nx=-dy/l*hw,ny=dx/l*hw; float q=hw*s; v(x0+nx,y0+ny,1,0,c,3,q,0,0);v(x1+nx,y1+ny,1,0,c,3,q,0,0);v(x1-nx,y1-ny,-1,0,c,3,q,0,0);v(x0+nx,y0+ny,1,0,c,3,q,0,0);v(x1-nx,y1-ny,-1,0,c,3,q,0,0);v(x0-nx,y0-ny,-1,0,c,3,q,0,0); }
  public void tri(float ax,float ay,float bx,float by,float cx,float cy,int c){ v(ax,ay,0,0,c,3,9,0,0);v(bx,by,0,0,c,3,9,0,0);v(cx,cy,0,0,c,3,9,0,0); }
  public void arrow(float x0,float y0,float x1,float y1,float w,int c){ float dx=x1-x0,dy=y1-y0,l=(float)Math.sqrt(dx*dx+dy*dy); if(l<1)return; dx/=l;dy/=l; float hd=Math.min(w*3.0f,l*.7f); line(x0,y0,x1-dx*hd*.8f,y1-dy*hd*.8f,w,c); tri(x1,y1,x1-dx*hd-dy*hd*.62f,y1-dy*hd+dx*hd*.62f,x1-dx*hd+dy*hd*.62f,y1-dy*hd-dx*hd*.62f,c); }
  public void arc(float x,float y,float r,float a0,float a1,float w,int c){ int k=Math.max(2,(int)(Math.abs(a1-a0)*8)); for(int i=0;i<k;i++){ float p=U.mix(a0,a1,i/(float)k),q=U.mix(a0,a1,(i+1f)/k); line(x+r*U.cos(p),y+r*U.sin(p),x+r*U.cos(q),y+r*U.sin(q),w,c);} }
  float[] g(int w,char c){ int i=slot(c); float[] q=i<0?null:gl[w][i]; return q==null?gl[w]['?']:q; }
  public float tw(String t,float size,int w){ float x=0; for(int i=0;i<t.length();i++)x+=g(w,t.charAt(i))[6]; return x*size; }
  /** align 0 left, 1 centre, 2 right; y is the baseline */
  public float text(String t,float x,float y,float size,int w,int c,int align){ if(align>0) x-=tw(t,size,w)*(align==1?.5f:1); float k=size/px,sc=spread*size/px*s; for(int i=0;i<t.length();i++){ float[] q=g(w,t.charAt(i)); if(q[2]>0){ float x0=x+q[4]*size,y0=y+q[5]*size,x1=x0+q[2]*k,y1=y0+q[3]*k,u0=q[0]/aw,v0=q[1]/ah,u1=(q[0]+q[2])/aw,v1=(q[1]+q[3])/ah; v(x0,y0,u0,v0,c,0,sc,0,0);v(x1,y0,u1,v0,c,0,sc,0,0);v(x1,y1,u1,v1,c,0,sc,0,0);v(x0,y0,u0,v0,c,0,sc,0,0);v(x1,y1,u1,v1,c,0,sc,0,0);v(x0,y1,u0,v1,c,0,sc,0,0);} x+=q[6]*size; } return x; }
  final ArrayList<String> tmp=new ArrayList<String>();
  ArrayList<String> wrap(String t,float w,float size,int wt){ tmp.clear(); for(String par:t.split("\n")){ String cur=""; for(String word:par.split(" ")){ String q=cur.length()==0?word:cur+" "+word; if(tw(q,size,wt)>w&&cur.length()>0){tmp.add(cur);cur=word;}else cur=q; } tmp.add(cur);} return tmp; }
  /** wrapped text; y is the top; returns the y below it */
  public float para(String t,float x,float y,float w,float size,int wt,int c,int align,float lead){ for(String l:wrap(t,w,size,wt)){ text(l,align==1?x+w/2:x,y+size*.80f,size,wt,c,align); y+=size*lead; } return y; }
  public float paraH(String t,float w,float size,int wt,float lead){ return wrap(t,w,size,wt).size()*size*lead; }
  public boolean hot(float x,float y,float w,float h){ return tapped&&!tapUsed&&!blocked&&tapX>=x&&tapX<=x+w&&tapY-oy>=y&&tapY-oy<=y+h; }
  public boolean held(float x,float y,float w,float h){ if(blocked) return false; for(int i=0;i<10;i++) if(down[i]&&sx[i]>=x&&sx[i]<=x+w&&sy[i]-oy>=y&&sy[i]-oy<=y+h) return true; return false; }
  public boolean tap(float x,float y,float w,float h){ if(hot(x,y,w,h)){tapUsed=true; if(click!=null)click.run(); return true;} return false; }
  /** style 0 dark, 1 yellow, 2 outline */
  public boolean button(String t,float x,float y,float w,float h,int style){ boolean p=held(x,y,w,h); int bg=style==1?(p?0xffe0a920:YEL):style==0?(p?0xff2c3e5c:0xee1b2940):(p?0x44ffffff:0x1fffffff); rect(x,y,w,h,14,bg); float sz=Math.min(h*.40f,26); while(tw(t,sz,1)>w-24&&sz>12)sz-=1; text(t,x+w/2,y+h/2+sz*.355f,sz,1,style==1?INK:WHITE,1); return tap(x,y,w,h); }
  public boolean icon(int k,float cx,float cy,float r,int bg,int c){ boolean p=held(cx-r,cy-r,2*r,2*r); disc(cx,cy,r,p?0xff2c3e5c:bg); sym(k,cx,cy,r*.42f,c); return tap(cx-r-6,cy-r-6,2*r+12,2*r+12); }
  /** small pill with a sign and words; returns its width, negative when tapped */
  public float pillButton(int k,String t,float x,float cy){ float w=tw(t,23,1)+70; boolean p=held(x,cy-28,w,56); rect(x,cy-28,w,56,28,p?0xff2c3e5c:0xee1b2940); sym(k,x+30,cy,11,WHITE); text(t,x+50,cy+8,23,1,WHITE,0); return tap(x-4,cy-34,w+8,68)?-w:w; }
  public static final int X=0,PAUSE=1,PLAY=2,PREV=3,NEXT=4,CHECK=5,GEAR=6,REDO=7,HOUSE=8;
  public void sym(int k,float x,float y,float r,int c){ float w=Math.max(2.4f,r*.30f); switch(k){ case X: line(x-r*.8f,y-r*.8f,x+r*.8f,y+r*.8f,w,c);line(x+r*.8f,y-r*.8f,x-r*.8f,y+r*.8f,w,c);break; case PAUSE: rect(x-r*.75f,y-r*.9f,r*.5f,r*1.8f,2,c);rect(x+r*.25f,y-r*.9f,r*.5f,r*1.8f,2,c);break; case PLAY: tri(x-r*.6f,y-r,x-r*.6f,y+r,x+r,y,c);break; case PREV: line(x+r*.4f,y-r*.85f,x-r*.45f,y,w,c);line(x-r*.45f,y,x+r*.4f,y+r*.85f,w,c);disc(x-r*.45f,y,w*.5f,c);break; case NEXT: line(x-r*.4f,y-r*.85f,x+r*.45f,y,w,c);line(x+r*.45f,y,x-r*.4f,y+r*.85f,w,c);disc(x+r*.45f,y,w*.5f,c);break;
      case HOUSE: line(x-r*1.05f,y-r*.02f,x,y-r*.95f,w,c);line(x,y-r*.95f,x+r*1.05f,y-r*.02f,w,c);disc(x,y-r*.95f,w*.5f,c); rect(x-r*.70f,y-r*.05f,r*1.4f,r*.98f,2,c); tri(x-r*.62f,y+r*.02f,x+r*.62f,y+r*.02f,x,y-r*.6f,c); break;
      case CHECK: line(x-r*.85f,y+r*.05f,x-r*.2f,y+r*.65f,w,c);line(x-r*.2f,y+r*.65f,x+r*.9f,y-r*.65f,w,c);disc(x-r*.2f,y+r*.65f,w*.5f,c);break; case GEAR: ring(x,y,r*.62f,w,c); for(int i=0;i<8;i++){float a=i*.7854f;line(x+U.cos(a)*r*.62f,y+U.sin(a)*r*.62f,x+U.cos(a)*r*1.05f,y+U.sin(a)*r*1.05f,w*1.1f,c);}break; case REDO: arc(x,y,r*.8f,-.3f,4.4f,w,c); tri(x+r*1.15f,y-r*.45f,x+r*.35f,y-r*.45f,x+r*.8f,y+r*.25f,c);break; } }
  /** flush; call once per frame at the end */
  public boolean hidden; public void end(){ tapped=false;tapUsed=false; if(n==0||hidden)return; b.flip(); Gx.enable(G.BLEND);Gx.disable(G.DEPTH_TEST);Gx.blendFuncSeparate(G.SRC_ALPHA,G.ONE_MINUS_SRC_ALPHA,G.ONE,G.ONE_MINUS_SRC_ALPHA); sh.use().f2("uScr",W*s,H*s).i("uFont",0); Gx.activeTexture(G.TEXTURE0);Gx.bindTexture(G.TEXTURE_2D,font);Gx.bindVertexArray(vao);Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferData(G.ARRAY_BUFFER,b,G.STREAM_DRAW);Gx.drawArrays(G.TRIANGLES,0,n);Gx.bindVertexArray(0);Gx.disable(G.BLEND); }
  // touch events, in pixels, on the drawing thread
  public void touch(int kind,int id,float x,float y,long t){ if(id<0||id>9)return; x/=s;y=y/s-M; if(kind==0){down[id]=true;sx[id]=lx[id]=x;sy[id]=ly[id]=y;t0[id]=t;own[id]=0;} tx[id]=x;ty[id]=y; if(kind==2||kind==3){ if(down[id]&&kind==2&&Math.abs(x-sx[id])<26&&Math.abs(y-sy[id])<26){tapped=true;tapX=x;tapY=y;} down[id]=false; } }
}
