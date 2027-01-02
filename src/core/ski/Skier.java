package ski;
/** A visible skier: pose, colours, how the skis bend. */
public final class Skier {
  public final Ride r=new Ride(); public final Body b=new Body(); public final float[] col=new float[24]; public boolean lo,party; public int id=-1; public float ghost; public V ghostC=new V(1,1,1); public boolean visible=true;
  public static final int[][] KIT={ {0xe8442a,0x1c2740,0x20283a,0xffffff,0x1b1f27,0xf2f4f6},{0x1f9d8b,0x0f3d4a,0x2b2f38,0xf4d03f,0xe9ecef,0x14323b},{0xf0a51e,0x3a3f4a,0x3b4250,0xffffff,0x22262d,0x22262d},{0x3565c9,0xe8edf4,0x1d2433,0xff6a3d,0x1b1f27,0xe8edf4},{0xb23a6e,0x2b2340,0xe4e0d8,0xffffff,0x2b2340,0xb23a6e},{0x4e8c3a,0x20301f,0x5a4a3a,0xf0e6c8,0x1b1f27,0x20301f},{0x9aa3ad,0xc3372c,0x20242c,0xffffff,0x1b1f27,0xc3372c} };
  public Skier(int kit){ kit(KIT[kit%KIT.length]); }
  public void kit(int[] k){ for(int i=0;i<6;i++){ for(int j=0;j<3;j++){ float v=((k[i]>>(16-8*j))&255)/255f; col[i*4+j]=v*v; } col[i*4+3]=1; } }
  public void solve(){ b.solve(r); }
}
