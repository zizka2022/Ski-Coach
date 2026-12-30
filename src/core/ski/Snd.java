package ski;
/** All sound is made here: wind, snow under the skis, gates and landings. */
public final class Snd {
  public static final int SR=44100; public volatile float wind,carve,skid,vol=1; final float[] ev=new float[16]; int nEv; float w1,w2,w3,c1,c2,c3,k1,k2,gw,gc,gs; long rng=88172645463325252L; double gust; 
  static final int MV=12; final int[] type=new int[MV]; final float[] t=new float[MV],amp=new float[MV],pit=new float[MV]; float th,tl;
  public static final int GATE=1,MISS=2,LAND=3,FALL=4,CLICK=5,BEEP=6,GO=7,GOOD=8,WIN=9,POLE=10;
  float ns(){ rng^=rng<<13;rng^=rng>>>7;rng^=rng<<17; return (rng&0xffffff)/8388608f-1; }
  public synchronized void play(int k,float a){ int b=0; for(int i=0;i<MV;i++){ if(type[i]==0){b=i;break;} if(t[i]>t[b])b=i; } type[b]=k;t[b]=0;amp[b]=a;pit[b]=1+ns()*.04f; }
  static float s(float x){return (float)Math.sin(x*6.2831853f);} static float e(float x){return (float)Math.exp(x);}
  float bell(float t,float f,float d){ return (s(f*t)+.45f*s(f*2.01f*t)*e(-t*6)+.2f*s(f*3.98f*t)*e(-t*12))*e(-t*d)*Math.min(1,t*220); }
  public synchronized void fill(short[] o,int n){ for(int i=0;i<n;i+=2){ float a=.00012f; gw+=(wind-gw)*a*1.2f;gc+=(carve-gc)*a*4;gs+=(skid-gs)*a*5; gust+=.17/SR; float q=ns(),q2=ns();
      float cut=.015f+.10f*gw+.012f*(float)Math.sin(gust*6.28)*gw; w1+=(q-w1)*cut;w2+=(w1-w2)*cut;w3+=(q2-w3)*cut*.9f; float wl=w2*(1.6f+1.6f*gw)*gw*1.5f; float wr=(w2*.6f+w3*.35f)*(1.7f+1.6f*gw)*gw*1.5f;
      float h=ns(); c1+=(h-c1)*.42f; c2+=(c1-c2)*.10f; float bp=c1-c2; c3+=(bp-c3)*.5f; float cv=c3*gc*.34f; k1+=(h-k1)*.22f;k2+=(k1-k2)*.045f; float grain=.65f+.35f*Math.abs(w3*6); float sk=(k1-k2)*gs*.85f*grain; float L=wl+cv+sk,R=wr+cv+sk*.92f;
      for(int k=0;k<MV;k++) if(type[k]!=0){ float x=t[k],v=0,d=.5f; switch(type[k]){ case GATE: v=bell(x,1046.5f,7)*.20f+ (x<.09f?ns()*(1-x/.09f)*.05f:0); d=.7f;break; case MISS: v=(s(196*x)+.5f*s(147*x))*e(-x*7)*.24f;d=.6f;break; case LAND: th+=(ns()-th)*.06f; v=th*e(-x*11)*2.6f+s(62*x*(1-x*.5f))*e(-x*14)*.55f;d=.5f;break; case FALL: th+=(ns()-th)*(.16f-.08f*Math.min(1,x)); v=th*e(-x*2.4f)*1.5f*(.7f+.3f*s(5*x));d=1.8f;break; case CLICK: v=s(620*x)*e(-x*70)*.22f;d=.1f;break; case BEEP: v=bell(x,587.3f,9)*.22f;d=.5f;break; case GO: v=(bell(x,880,4)+bell(x,1174.7f,4)*.6f)*.18f;d=1f;break; case GOOD: v=bell(x,784,6)*.16f+(x>.09f?bell(x-.09f,1174.7f,6)*.16f:0);d=.9f;break; case WIN: { float[] f={523.3f,659.3f,784f,1046.5f}; for(int j=0;j<4;j++) if(x>j*.13f) v+=bell(x-j*.13f,f[j],2.6f)*.15f; d=2.4f;break;} case POLE: v=ns()*e(-x*60)*.14f;d=.12f;break; } v*=amp[k]; L+=v;R+=v; t[k]+=1f/SR; if(t[k]>d)type[k]=0; }
      L*=vol;R*=vol; L=L/(1+Math.abs(L)*.35f);R=R/(1+Math.abs(R)*.35f); o[i]=(short)(U.cl(L,-1,1)*30000);o[i+1]=(short)(U.cl(R,-1,1)*30000); } }
}
