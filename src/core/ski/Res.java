package ski;
import java.nio.*;
/** Reads bundled files. The platform sets the loader. */
public final class Res {
  public interface Loader { byte[] read(String name) throws java.io.IOException; }
  public static Loader loader;
  public static byte[] bytes(String n){ try{ return loader.read(n); }catch(java.io.IOException e){ throw new RuntimeException("missing "+n,e); } }
  public static ByteBuffer buf(String n){ ByteBuffer b=ByteBuffer.wrap(bytes(n)); b.order(ByteOrder.LITTLE_ENDIAN); return b; }
  public static String text(String n){ try{ return new String(bytes(n),"UTF-8"); }catch(java.io.UnsupportedEncodingException e){ throw new RuntimeException(e); } }
}
