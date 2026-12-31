package ski;
import java.util.HashMap;
/** Shader program; sources live in assets/shaders.glsl, split by "//@name". */
public final class Sh {
  public final int id; final HashMap<String,Integer> u=new HashMap<String,Integer>();
  static HashMap<String,String> src;
  static String part(String n){ if(src==null){ src=new HashMap<String,String>(); String[] p=Res.text("shaders.glsl").split("//@"); for(int i=1;i<p.length;i++){int k=p[i].indexOf('\n'); src.put(p[i].substring(0,k).trim(),p[i].substring(k+1));} }
    String s=src.get(n); if(s==null) throw new RuntimeException("no shader "+n); return s; }
  static final String HEAD="#version 300 es\nprecision highp float;\nprecision highp int;\nprecision highp sampler2D;\nprecision highp sampler2DShadow;\n";
  static String full(String n){ StringBuilder b=new StringBuilder(HEAD); for(String l:part(n).split("\n")){ if(l.startsWith("#use ")) b.append(part(l.substring(5).trim())); else b.append(l).append('\n'); } return b.toString(); }
  static int comp(int t,String n,String def){ int s=Gx.createShader(t); String c=full(n); if(def!=null) c=c.replaceFirst("\n","\n#define "+def+"\n"); Gx.shaderSource(s,c); Gx.compileShader(s); if(Gx.getShaderi(s,G.COMPILE_STATUS)==0) throw new RuntimeException("shader "+n+": "+Gx.getShaderInfoLog(s)); return s; }
  public Sh(String vs,String fs){ this(vs,fs,null); }
  /** def: a part of the shader to switch on, marked there with #ifdef */
  public Sh(String vs,String fs,String def){ id=Gx.createProgram(); Gx.attachShader(id,comp(G.VERTEX_SHADER,vs,def)); Gx.attachShader(id,comp(G.FRAGMENT_SHADER,fs,def)); Gx.linkProgram(id); if(Gx.getProgrami(id,G.LINK_STATUS)==0) throw new RuntimeException("link "+vs+": "+Gx.getProgramInfoLog(id)); }
  public Sh use(){Gx.useProgram(id);return this;}
  public int loc(String n){Integer i=u.get(n); if(i==null){i=Integer.valueOf(Gx.getUniformLocation(id,n));u.put(n,i);} return i.intValue();}
  public Sh f(String n,float a){Gx.uniform1f(loc(n),a);return this;} public Sh i(String n,int a){Gx.uniform1i(loc(n),a);return this;}
  public Sh f2(String n,float a,float b){Gx.uniform2f(loc(n),a,b);return this;}
  public Sh f3(String n,float a,float b,float c){Gx.uniform3f(loc(n),a,b,c);return this;} public Sh v(String n,V a){return f3(n,a.x,a.y,a.z);}
  public Sh f4(String n,float a,float b,float c,float d){Gx.uniform4f(loc(n),a,b,c,d);return this;}
  public Sh m(String n,float[] m){Gx.uniformMatrix4fv(loc(n),1,m);return this;} public Sh ms(String n,float[] m,int c){Gx.uniformMatrix4fv(loc(n),c,m);return this;}
  public Sh vs4(String n,float[] m,int c){Gx.uniform4fv(loc(n),c,m);return this;}
}
