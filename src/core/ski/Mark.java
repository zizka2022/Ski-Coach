package ski;
import java.nio.*;
/** Lines drawn on the snow with dye, as race courses have them: bands that follow the ground. */
final class Mark {
  static final int VS=44; final int MAX; int vao,vb,n; final ByteBuffer b; Mark(int most){ MAX=most; b=U.buf(MAX*6*VS); }
  void init(){ vao=Gx.genVertexArray();vb=Gx.genBuffer();Gx.bindVertexArray(vao);Gx.bindBuffer(G.ARRAY_BUFFER,vb);Gx.bufferSize(G.ARRAY_BUFFER,MAX*6*VS,G.DYNAMIC_DRAW);for(int i=0;i<3;i++){ Gx.enableVertexAttribArray(i);Gx.vertexAttribPointer(i,i==0?3:4,G.FLOAT,false,VS,i==0?0:i==1?12:28); } Gx.bindVertexArray(0); }
  void begin(){ b.clear(); n=0; }
  void v(float x,float y,float z,float u,float half,float a,float kind,float along){ b.putFloat(x).putFloat(y).putFloat(z).putFloat(u).putFloat(half).putFloat(a).putFloat(kind).putFloat(0).putFloat(0).putFloat(0).putFloat(along); }
  /** a piece of band from p to q, each with the way across it; kind 0 blue, 1 yellow */
  void band(Hill H,V p,V pa,float a0,V q,V qa,float a1,float half,float kind,float s0,float s1){ if(n>=MAX) return; n++; float e=half+.05f; float[] X={p.x-pa.x*e,p.x+pa.x*e,q.x+qa.x*e,q.x-qa.x*e},Z={p.z-pa.z*e,p.z+pa.z*e,q.z+qa.z*e,q.z-qa.z*e}; int[] o={0,1,2,0,2,3}; float[] Y=new float[4]; for(int i=0;i<4;i++) Y[i]=H.y(X[i],Z[i])+.012f; for(int i:o) v(X[i],Y[i],Z[i],i==0||i==3?-e:e,half,i<2?a0:a1,kind,i<2?s0:s1); }
  /** a small square of an icy patch. How far out it lies goes along, so the shader can draw the rim */
  void patch(Hill H,float[] q,float x,float z,float ax,float az,float bx,float bz){ if(n>=MAX) return; float[] X={x,x+ax,x+ax+bx,x+bx},Z={z,z+az,z+az+bz,z+bz},E=new float[4]; float in=9; for(int i=0;i<4;i++){ E[i]=Hill.round(q,X[i],Z[i]); in=Math.min(in,E[i]); } if(in>1.15f) return; n++; int[] o={0,1,2,0,2,3}; for(int i:o) v(X[i],H.y(X[i],Z[i])+.010f,Z[i],E[i],1,1,2,0); }
  void end(){ b.flip(); Gx.bindBuffer(G.ARRAY_BUFFER,vb); if(n>0) Gx.bufferSubData(G.ARRAY_BUFFER,0,b); }
  void draw(){ Gx.bindVertexArray(vao); Gx.drawArrays(G.TRIANGLES,0,n*6); }
}
