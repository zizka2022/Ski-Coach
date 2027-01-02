package ski;
import org.lwjgl.opengles.GLES30;
import java.nio.ByteBuffer;
/** Thin OpenGL ES 3 wrapper so the game code is identical on phone and test bench. */
public final class Gx {
  public static void clearColor(float a,float b,float c,float d){ GLES30.glClearColor(a,b,c,d); }
  public static void clear(int m){ GLES30.glClear(m); }
  public static void enable(int c){ GLES30.glEnable(c); }
  public static void disable(int c){ GLES30.glDisable(c); }
  public static void depthMask(boolean b){ GLES30.glDepthMask(b); }
  public static void depthFunc(int f){ GLES30.glDepthFunc(f); }
  public static void blendFuncSeparate(int a,int b,int c,int d){ GLES30.glBlendFuncSeparate(a,b,c,d); }
  public static void cullFace(int m){ GLES30.glCullFace(m); }
  public static void colorMask(boolean a,boolean b,boolean c,boolean d){ GLES30.glColorMask(a,b,c,d); }
  public static void polygonOffset(float a,float b){ GLES30.glPolygonOffset(a,b); }
  public static void viewport(int x,int y,int w,int h){ GLES30.glViewport(x,y,w,h); }
  public static void scissor(int x,int y,int w,int h){ GLES30.glScissor(x,y,w,h); }
  public static int createShader(int t){ return GLES30.glCreateShader(t); }
  public static void shaderSource(int s,String c){ GLES30.glShaderSource(s,c); }
  public static void compileShader(int s){ GLES30.glCompileShader(s); }
  public static int createProgram(){ return GLES30.glCreateProgram(); }
  public static void attachShader(int p,int s){ GLES30.glAttachShader(p,s); }
  public static void linkProgram(int p){ GLES30.glLinkProgram(p); }
  public static void bindAttribLocation(int p,int i,String n){ GLES30.glBindAttribLocation(p,i,n); }
  public static void useProgram(int p){ GLES30.glUseProgram(p); }
  public static int getUniformLocation(int p,String n){ return GLES30.glGetUniformLocation(p,n); }
  public static void uniform1i(int l,int v){ GLES30.glUniform1i(l,v); }
  public static void uniform1f(int l,float v){ GLES30.glUniform1f(l,v); }
  public static void uniform2f(int l,float a,float b){ GLES30.glUniform2f(l,a,b); }
  public static void uniform3f(int l,float a,float b,float c){ GLES30.glUniform3f(l,a,b,c); }
  public static void uniform4f(int l,float a,float b,float c,float d){ GLES30.glUniform4f(l,a,b,c,d); }
  public static void bindBuffer(int t,int b){ GLES30.glBindBuffer(t,b); }
  public static void bindVertexArray(int v){ GLES30.glBindVertexArray(v); }
  public static void enableVertexAttribArray(int i){ GLES30.glEnableVertexAttribArray(i); }
  public static void vertexAttribDivisor(int i,int d){ GLES30.glVertexAttribDivisor(i,d); }
  public static void drawArrays(int m,int f,int c){ GLES30.glDrawArrays(m,f,c); }
  public static void drawArraysInstanced(int m,int f,int c,int n){ GLES30.glDrawArraysInstanced(m,f,c,n); }
  public static void bindTexture(int t,int x){ GLES30.glBindTexture(t,x); }
  public static void activeTexture(int u){ GLES30.glActiveTexture(u); }
  public static void texParameteri(int t,int p,int v){ GLES30.glTexParameteri(t,p,v); }
  public static void generateMipmap(int t){ GLES30.glGenerateMipmap(t); }
  public static void bindFramebuffer(int t,int f){ GLES30.glBindFramebuffer(t,f); }
  public static void framebufferTexture2D(int t,int a,int tt,int x,int l){ GLES30.glFramebufferTexture2D(t,a,tt,x,l); }
  public static void bindRenderbuffer(int t,int r){ GLES30.glBindRenderbuffer(t,r); }
  public static void renderbufferStorageMultisample(int t,int s,int f,int w,int h){ GLES30.glRenderbufferStorageMultisample(t,s,f,w,h); }
  public static void framebufferRenderbuffer(int t,int a,int rt,int r){ GLES30.glFramebufferRenderbuffer(t,a,rt,r); }
  public static int checkFramebufferStatus(int t){ return GLES30.glCheckFramebufferStatus(t); }
  public static void blitFramebuffer(int a,int b,int c,int d,int e,int f,int g,int h,int m,int l){ GLES30.glBlitFramebuffer(a,b,c,d,e,f,g,h,m,l); }
  public static int getError(){ return GLES30.glGetError(); }
  public static String getString(int n){ return GLES30.glGetString(n); }
  public static void pixelStorei(int p,int v){ GLES30.glPixelStorei(p,v); }

  public static int getShaderi(int s,int p){ return GLES30.glGetShaderi(s,p); }
  public static int getProgrami(int s,int p){ return GLES30.glGetProgrami(s,p); }
  public static int getInteger(int p){ return GLES30.glGetInteger(p); }
  public static String getShaderInfoLog(int s){ return GLES30.glGetShaderInfoLog(s); }
  public static String getProgramInfoLog(int s){ return GLES30.glGetProgramInfoLog(s); }
  static final java.nio.FloatBuffer FB=ByteBuffer.allocateDirect(65536).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer();
  static java.nio.FloatBuffer fb(float[] m,int n){ FB.clear(); FB.put(m,0,n); FB.flip(); return FB; }
  public static void uniformMatrix4fv(int l,int n,float[] m){ if(l>=0) GLES30.glUniformMatrix4fv(l,false,fb(m,n*16)); }
  public static void uniform4fv(int l,int n,float[] m){ if(l>=0) GLES30.glUniform4fv(l,fb(m,n*4)); }
  public static int genBuffer(){ return GLES30.glGenBuffers(); }
  public static int genVertexArray(){ return GLES30.glGenVertexArrays(); }
  public static int genTexture(){ return GLES30.glGenTextures(); }
  public static int genFramebuffer(){ return GLES30.glGenFramebuffers(); }
  public static int genRenderbuffer(){ return GLES30.glGenRenderbuffers(); }
  public static void deleteTexture(int x){ GLES30.glDeleteTextures(x); }
  public static void deleteBuffer(int x){ GLES30.glDeleteBuffers(x); }
  public static void deleteFramebuffer(int x){ GLES30.glDeleteFramebuffers(x); }
  public static void deleteRenderbuffer(int x){ GLES30.glDeleteRenderbuffers(x); }
  public static void bufferData(int tg,ByteBuffer b,int u){ GLES30.glBufferData(tg,b,u); }
  public static void bufferSize(int tg,int n,int u){ GLES30.glBufferData(tg,(long)n,u); }
  public static void bufferSubData(int tg,int off,ByteBuffer b){ GLES30.glBufferSubData(tg,(long)off,b); }
  public static void vertexAttribPointer(int i,int n,int ty,boolean nm,int st,int off){ GLES30.glVertexAttribPointer(i,n,ty,nm,st,(long)off); }
  public static void drawElements(int m,int c,int ty,int off){ GLES30.glDrawElements(m,c,ty,(long)off); }
  public static void drawElementsInstanced(int m,int c,int ty,int off,int n){ GLES30.glDrawElementsInstanced(m,c,ty,(long)off,n); }
  public static void texSubImage2D(int tg,int l,int x,int y,int w,int h,int fm,int ty,ByteBuffer b){ GLES30.glTexSubImage2D(tg,l,x,y,w,h,fm,ty,b); }
  public static void texImage2D(int tg,int l,int f,int w,int h,int fm,int ty,ByteBuffer b){ GLES30.glTexImage2D(tg,l,f,w,h,0,fm,ty,b); }
  public static void invalidateDepth(int target){ }
  public static void noDrawBuffer(){ GLES30.glDrawBuffers(GLES30.GL_NONE); GLES30.glReadBuffer(GLES30.GL_NONE); }
  public static void readPixels(int w,int h,ByteBuffer b){ GLES30.glReadPixels(0,0,w,h,GLES30.GL_RGBA,GLES30.GL_UNSIGNED_BYTE,b); }
}
