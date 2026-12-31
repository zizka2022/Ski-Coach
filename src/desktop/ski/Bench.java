package ski;
import org.lwjgl.PointerBuffer; import org.lwjgl.egl.*; import org.lwjgl.opengles.*; import org.lwjgl.system.*; import java.nio.*; import java.nio.file.*; import java.awt.image.BufferedImage;
/** Test bench: a windowless GL ES 3 context, and PNG capture. */
public final class Bench {
  public static void gl() throws Exception { App.now=true; Res.loader=new Res.Loader(){public byte[] read(String n) throws java.io.IOException{return Files.readAllBytes(Paths.get("assets/"+n));}};
    try(MemoryStack s=MemoryStack.stackPush()){ long d=EGL10.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY); IntBuffer a=s.mallocInt(1),b=s.mallocInt(1); if(!EGL10.eglInitialize(d,a,b)) throw new Exception("egl init"); EGL.createDisplayCapabilities(d,a.get(0),b.get(0)); EGL12.eglBindAPI(EGL12.EGL_OPENGL_ES_API);
      PointerBuffer c=s.mallocPointer(1); IntBuffer n=s.mallocInt(1); EGL10.eglChooseConfig(d,s.ints(EGL10.EGL_SURFACE_TYPE,EGL10.EGL_PBUFFER_BIT,EGL12.EGL_RENDERABLE_TYPE,0x40,EGL10.EGL_RED_SIZE,8,EGL10.EGL_GREEN_SIZE,8,EGL10.EGL_BLUE_SIZE,8,EGL10.EGL_ALPHA_SIZE,8,EGL10.EGL_NONE),c,n);
      long ctx=EGL10.eglCreateContext(d,c.get(0),EGL10.EGL_NO_CONTEXT,s.ints(EGL13.EGL_CONTEXT_CLIENT_VERSION,3,EGL10.EGL_NONE)); long pb=EGL10.eglCreatePbufferSurface(d,c.get(0),s.ints(EGL10.EGL_WIDTH,W,EGL10.EGL_HEIGHT,H,EGL10.EGL_NONE)); if(!EGL10.eglMakeCurrent(d,pb,pb,ctx)) throw new Exception("egl current"); } GLES.createCapabilities(); }
  /** picture size: SIZE=1920x1200 ./run.sh ... tries another screen */
  public static int W=1560,H=720,INS=48; static { String z=System.getenv("SIZE"); if(z!=null){ W=Integer.parseInt(z.split("x")[0]); H=Integer.parseInt(z.split("x")[1]); if(W<H*2) INS=0; } }
  public static void png(String f) throws Exception { ByteBuffer b=U.buf(W*H*4); Gx.readPixels(W,H,b); BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB); for(int y=0;y<H;y++)for(int x=0;x<W;x++){int o=((H-1-y)*W+x)*4; im.setRGB(x,y,((b.get(o)&255)<<16)|((b.get(o+1)&255)<<8)|(b.get(o+2)&255));} javax.imageio.ImageIO.write(im,"png",new java.io.File(f)); int e=Gx.getError(); if(e!=0) System.out.println("GL error 0x"+Integer.toHexString(e)+" at "+f); }
}
