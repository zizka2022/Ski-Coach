package ski;
/** Turns a Ride into bone positions. The body is placed so its real centre of mass sits over the point the weight share asks for. */
public final class Body {
  public static final int NB=20;
  static final float SHIN=.415f, THIGH=.40f, REACH=.812f, UA=.285f, FA=.255f, HAND=.075f, BIND=.045f;
  /** share of a cycle in which the poles press */ static final float PUSH=.30f;
  static final float AX=(float)Math.sin(38*U.DEG), AY=(float)-Math.cos(38*U.DEG);
  public final float[] skin=new float[NB*16];
  public final V[] hip=vs(2),knee=vs(2),ankle=vs(2),sole=vs(2),sh=vs(2),elbow=vs(2),wrist=vs(2),hand=vs(2),tip=vs(2),tail=vs(2),skiF=vs(2),skiU=vs(2),skiR=vs(2),poleTip=vs(2);
  public final V pelvis=new V(),chest=new V(),neck=new V(),head=new V(),com=new V(),base=new V(),axis=new V(),fwd=new V(),right=new V(),nrm=new V(),torso=new V(),comGround=new V();
  public float shinAngle,torsoAngle;
  static V[] vs(int n){V[] a=new V[n];for(int i=0;i<n;i++)a[i]=new V();return a;}
  final V pX=new V(),pY=new V(),pZ=new V(),cX=new V(),cY=new V(),cZ=new V(),so=new V();
  final V[] skiO=vs(2),anklePole=vs(2);
  static V ortho(V v,V y){ return v.perp(y).nrm(); }
  void bone(int b,V x,V y,V z,V o,float bx,float by,float bz){ // axis-aligned bind frame at (bx,by,bz)
    V t=o.mad(x,-bx).mad(y,-by).mad(z,-bz); put(b,x,y,z,t); }
  void put(int b,V x,V y,V z,V o){ int i=b*16; float[] m=skin; m[i]=x.x;m[i+1]=x.y;m[i+2]=x.z;m[i+3]=0;m[i+4]=y.x;m[i+5]=y.y;m[i+6]=y.z;m[i+7]=0;m[i+8]=z.x;m[i+9]=z.y;m[i+10]=z.z;m[i+11]=0;m[i+12]=o.x;m[i+13]=o.y;m[i+14]=o.z;m[i+15]=1; }
  /** arm bones: bind frame has Y up the arm, X the elbow hinge */
  void armBone(int b,int s,V X,V Y,V Z,V o,float along){ float sg=s==0?-1:1; // bind axes
    float bYx=-AX*sg,bYy=-AY, bXx=-AY,bXy=AX*sg; float ox=.185f*sg+AX*sg*along, oy=1.455f+AY*along;
    // M = pose * bind^T : columns
    V c0=X.mul(bXx).mad(Y,bYx), c1=X.mul(bXy).mad(Y,bYy), c2=Z; put(b,c0,c1,c2,o.mad(c0,-ox).mad(c1,-oy)); }
  public void solve(Ride r){
    V n=r.n, f0=V.t(U.sin(r.yaw),0,-U.cos(r.yaw)); V f=ortho(f0,n), rt=f.cross(n);
    fwd.set(f); right.set(rt); nrm.set(n);
    V A=n.rot(f,r.lean); axis.set(A); // + lean = to the right
    float faLean=0; 
    for(int s=0;s<2;s++){ float sg=s==0?-1:1; float th=s==0?r.edgeL:r.edgeR, yw=r.yaw-sg*r.wedge, lift=s==0?r.liftL:r.liftR;
      V sf=ortho(V.t(U.sin(yw),0,-U.cos(yw)),n), sr=sf.cross(n);
      float out=0,fore=0; if(r.skate>.01f){ float[] g=stride(r.cyc+(s==0?.5f:0),step); out=g[0]*r.skate; fore=g[1]*r.skate; lift+=g[2]*r.skate; th+=-sg*g[3]*r.skate; }
      V P=r.pos.mad(rt,sg*(r.width*(1-r.skate)+out)+r.skate*.13f*U.sin((r.cyc+.05f)*2*U.PI)).mad(f,sg*r.lead*.5f+fore).mad(n,lift);
      V X=sr.mul(U.cos(th)).mad(n,-U.sin(th)), Y=n.mul(U.cos(th)).mad(sr,U.sin(th)), Z=sf.mul(-1);
      float e=.036f*U.cl(th*6,-1,1), sink=(.002f+.024f*Math.abs(U.sin(th)))*(lift>.01f||r.air>.5f?0:1);
      V O=P.mad(sr,e).mad(n,-sink).mad(X,-e);
      skiO[s].set(O); skiF[s].set(sf); skiU[s].set(Y); skiR[s].set(X);
      put(16+s,X,Y,Z,O); V fo=O.mad(Y,BIND); bone(s==0?12:15,X,Y,Z,fo,sg*.11f,0,0);
      sole[s].set(O); ankle[s].set(O.mad(Y,BIND+.13f)); tip[s].set(O.mad(sf,.90f)); tail[s].set(O.mad(sf,-.78f));
    }
    V bs=skiO[0].lerp(skiO[1],r.wR).mad(f,.015f+r.fa*.105f); base.set(bs);
    // orientation of pelvis and torso
    V tUp=A.rot(f,-r.ang); V tF=ortho(f.rot(n,-r.twist),tUp), tR=tF.cross(tUp); tUp=tUp.rot(tR,-r.pitch); tF=ortho(tF.rot(tR,-r.pitch),tUp); tR=tF.cross(tUp);
    cX.set(tR);cY.set(tUp);cZ.set(tF.mul(-1)); torso.set(tUp);
    V pU=A.rot(f,-r.ang*.45f); V pF=ortho(f.rot(n,-r.twist*.5f),pU),pR=pF.cross(pU); pU=pU.rot(pR,-r.pitch*.55f); pF=ortho(pF.rot(pR,-r.pitch*.55f),pU); pR=pF.cross(pU);
    pX.set(pR);pY.set(pU);pZ.set(pF.mul(-1));
    V aU=pU.add(tUp).nrm(), aR=ortho(pR.add(tR),aU), aB=aR.cross(aU);
    so.set(bs.mad(A,r.h).mad(f,-.10f-r.back));
    for(int it=0;it<7;it++){
      place(r,aU,aR,aB,f,rt);
      V d=com.sub(bs); V err=d.perp(A); if(r.fall<.99f) so.set(so.mad(err,-1.15f));
      // keep legs within reach
      float over=0; for(int s=0;s<2;s++) over=Math.max(over,hip[s].sub(ankle[s]).len()-REACH*(1-.0f));
      if(over>0) so.set(so.mad(A,-over*1.05f));
    }
    // going down, the weight leaves the skis bit by bit
    if(r.fall>.5f&&r.fall<.99f){ so.set(so.lerp(bs.mad(A,r.h).mad(f,-.10f-r.back),U.ss(.5f,.99f,r.fall))); place(r,aU,aR,aB,f,rt); float over=0; for(int s=0;s<2;s++) over=Math.max(over,hip[s].sub(ankle[s]).len()-REACH); if(over>0) so.set(so.mad(A,-over*1.05f)); }
    place(r,aU,aR,aB,f,rt);
    finish(r,aU,aR,aB,f,rt,n,A);
    comGround.set(bs); if(r.roll!=0||r.flip!=0||r.loose[5]>0||r.loose[11]>0) down(r,n,f,bs);
  }
  /** an arm from the shoulder S to the place t, with the elbow bent towards hint */
  void reach(int s,V S,V t,V hint){ V d=t.sub(S); float full=UA+FA+HAND, L=U.cl(d.len(),.2f,full-.012f); V dn=d.nrm(); float F2=FA+HAND, ca=U.cl((UA*UA+L*L-F2*F2)/(2*UA*L),-1,1), sa=(float)Math.sqrt(1-ca*ca); V E=S.mad(dn,UA*ca).mad(ortho(hint,dn),UA*sa), H=S.mad(dn,L);
    elbow[s].set(E); hand[s].set(H); V du=E.sub(S).nrm(), df=H.sub(E).nrm(); wrist[s].set(E.mad(df,FA)); V hg=du.cross(df).nrm(), Yu=du.mul(-1),Yf=df.mul(-1); armBone(s==0?4:7,s,hg,Yu,hg.cross(Yu),S,0); armBone(s==0?5:8,s,hg,Yf,hg.cross(Yf),E,UA); }
  /** the hand round its pole, which points along pd */
  void stick(int s,V pd){ V H=hand[s].mul(1), hz=pd, hy=ortho(elbow[s].sub(H).nrm(),hz), hx=hy.cross(hz); armBone(s==0?6:9,s,hx,hy,hz,H,UA+FA+HAND); put(18+s,hx,pd.mul(-1),hx.cross(pd.mul(-1)),H); poleTip[s].set(H.mad(pd,1.13f)); }
  /** the head of somebody who lies: it turns from where the chest points towards the way down, as far as a neck goes */
  void lookDown(Ride r,V n,V way){ float w=r.down[Ride.HW],g=r.down[Ride.GAZE]; V tU=V.t(skin[36],skin[37],skin[38]),tF=V.t(-skin[40],-skin[41],-skin[42]),tR=tF.cross(tU); V look=tF; float c=U.cl(tF.dot(way),-1,1),an=(float)Math.acos(c); if(an>.02f){ V ax=tF.cross(way); if(ax.len()<.05f) ax=n; look=tF.rot(ax.nrm(),Math.min(an*g,1.15f)); } look=look.rot(tR,r.down[Ride.NOD]); V u=tU.mul(1).mad(n,.55f*U.c01(g)); V l0=V.t(-skin[56],-skin[57],-skin[58]),u0=V.t(skin[52],skin[53],skin[54]); look=l0.lerp(look,w).nrm(); V hu=ortho(u0.lerp(u.nrm(),w),look),hx=look.cross(hu); bone(3,hx,hu,look.mul(-1),neck,0,1.54f,0); head.set(neck.mad(hu,.155f)); }
  /** arms of somebody who lies or sits: the hands brace, drag or wave where the fall wants them, never under the snow, and the poles trail behind */
  void brace(Ride r,V n,V f,V way){ float w=r.down[Ride.HW]; V R=f.cross(n); for(int s=0;s<2;s++){ int o=s*4; float sg=s==0?-1:1; V S=sh[s].mul(1); float sy=S.sub(r.pos).dot(n); V t=S.mad(n,r.down[o+2]-sy).mad(f,r.down[o]).mad(R,r.down[o+1]); t=hand[s].lerp(t,w); float hy=t.sub(r.pos).dot(n); if(hy<.03f) t=t.mad(n,(.03f-hy)*w); V e0=elbow[s].sub(S).nrm(), p0=poleTip[s].sub(hand[s]).nrm(); V hint=R.mul(sg*.55f).mad(f,-.40f).mad(n,.35f+1.2f*U.ss(.45f,.10f,sy)).nrm(); reach(s,S,t,e0.lerp(hint,w)); float hgt=hand[s].sub(r.pos).dot(n), dn=U.cl((.015f-hgt)/1.13f,-.86f,0); V back=way.mul(-1).rot(n,r.down[o+3]); V pd=back.perp(n).nrm().mul((float)Math.sqrt(1-dn*dn)).mad(n,dn); pd=p0.lerp(pd,w).nrm(); stick(s,pd); } }
  /** lies or rolls: the whole figure is tipped as one piece, then set on the snow with whatever is lowest, and skis that came off go to where they slid */
  void down(Ride r,V n,V f,V bs){ V side=V.t(U.sin(r.flipTo),0,-U.cos(r.flipTo)); side=ortho(side,n).cross(n); V P=bs.lerp(pelvis,r.hips); float fl=r.flip,ro=r.roll; V[] e={new V(1,0,0),new V(0,1,0),new V(0,0,1)}; for(int i=0;i<3;i++) e[i]=e[i].rot(n,r.spin).rot(f,ro).rot(side,-fl).keep(); V P2=P.keep();
    V[][] all={hip,knee,ankle,sole,sh,elbow,wrist,hand,tip,tail,poleTip,skiO,{pelvis,chest,neck,head,com}}; for(V[] a:all) for(V q:a) q.set(P2.add(turn(e,q.sub(P2)))); for(V[] a:new V[][]{skiF,skiU,skiR,{torso}}) for(V q:a) q.set(turn(e,q));
    boolean live=r.down[Ride.HW]>.001f; for(int b=0;b<NB;b++){ int i=b*16; for(int c=0;c<3;c++){ V q=turn(e,V.t(skin[i+c*4],skin[i+c*4+1],skin[i+c*4+2])); skin[i+c*4]=q.x; skin[i+c*4+1]=q.y; skin[i+c*4+2]=q.z; } V q=P2.add(turn(e,V.t(skin[i+12],skin[i+13],skin[i+14]).sub(P2))); skin[i+12]=q.x; skin[i+13]=q.y; skin[i+14]=q.z; }
    V way=ortho(V.t(U.sin(r.travel),0,-U.cos(r.travel)),n).keep(); if(live) lookDown(r,n,way);
    float low=9; low=lo(low,n,r.pos,pelvis,.13f); low=lo(low,n,r.pos,chest,.13f); low=lo(low,n,r.pos,head,.13f); for(int i=0;i<2;i++){ low=lo(low,n,r.pos,knee[i],.07f); low=lo(low,n,r.pos,ankle[i],.07f); low=lo(low,n,r.pos,sh[i],.09f); if(!live){ low=lo(low,n,r.pos,elbow[i],.05f); low=lo(low,n,r.pos,hand[i],.03f); } float k=r.loose[i*6+5]*4f+.05f*r.down[Ride.HW]; low=lo(low,n,r.pos,tip[i],-k); low=lo(low,n,r.pos,tail[i],-k); } V up=n.mul(-low-.015f*Math.min(1,Math.abs(ro)+Math.abs(U.sin(fl))));
    up=up.mad(n,r.down[Ride.HOP]).keep(); for(V[] a:all) for(V q:a) q.set(q.add(up)); for(int b=0;b<NB;b++){ int i=b*16; skin[i+12]+=up.x; skin[i+13]+=up.y; skin[i+14]+=up.z; } if(live) brace(r,n,f,way);
    for(int s=0;s<2;s++){ float k=r.loose[s*6+5]; if(k<=0) continue; int o=s*6; V sf=ortho(V.t(U.sin(r.loose[o+3]),0,-U.cos(r.loose[o+3])),n),sr=sf.cross(n),O=V.t(r.loose[o],r.loose[o+1],r.loose[o+2]); float th=r.loose[o+4]; V Y=n.mul(U.cos(th)).mad(sr,U.sin(th)); if(k<1){ int i=(16+s)*16; O=V.t(skin[i+12],skin[i+13],skin[i+14]).lerp(O,k); sf=ortho(V.t(-skin[i+8],-skin[i+9],-skin[i+10]).lerp(sf,k),n); Y=V.t(skin[i+4],skin[i+5],skin[i+6]).lerp(Y,k).nrm(); } sf=ortho(sf,Y); V X=sf.cross(Y); put(16+s,X,Y,sf.mul(-1),O); tip[s].set(O.mad(sf,.90f)); tail[s].set(O.mad(sf,-.78f)); } }
  static V turn(V[] e,V q){ return V.t(e[0].x*q.x+e[1].x*q.y+e[2].x*q.z,e[0].y*q.x+e[1].y*q.y+e[2].y*q.z,e[0].z*q.x+e[1].z*q.y+e[2].z*q.z); }
  static float lo(float l,V n,V p,V q,float r){ return Math.min(l,(q.x-p.x)*n.x+(q.y-p.y)*n.y+(q.z-p.z)*n.z-r); }
  final float[] step=new float[4];
  /** one leg of a skating stride. u: 0 the ski lands under the hip, glides flat, .40 it is pushed out over its inside edge, .60 it leaves the snow and comes back. gives metres out from the middle, metres ahead, height, edge */
  static float[] stride(float u,float[] o){ u-=(float)Math.floor(u); float push=U.ss(.34f,.60f,u),back=U.ss(.62f,.97f,u); o[0]=.05f+.11f*U.ss(0,.34f,u)+.38f*push-.49f*back; o[1]=.10f-.12f*U.ss(0,.34f,u)-.16f*push+.18f*back; o[2]=.085f*U.ss(.60f,.70f,u)*(1-U.ss(.88f,1f,u)); o[3]=.34f*U.ss(.30f,.50f,u)*(1-U.ss(.62f,.8f,u)); return o; }
  /** where the hands hold on, or null */ V[] grip;
  /** sitting on a chairlift: seat is the point under the hips, the skis hang below the knees and the hands rest on the bar. headless: for the view through the skier's own eyes */
  public void sit(Ride r,V seat,float yaw,V[] bar,boolean headless){ V n=V.t(0,1,0).keep(), f=V.t(U.sin(yaw),0,-U.cos(yaw)).keep(), rt=f.cross(n).keep(); r.pos.set(seat.mad(n,-.5f)); r.n.set(n); r.yaw=r.travel=yaw; r.roll=r.flip=r.spin=r.back=r.loose[5]=r.loose[11]=0; r.pole=r.skate=r.tuck=r.fall=r.stiff=r.plantL=r.plantR=r.air=r.bend=r.headYaw=r.twist=0; fwd.set(f); right.set(rt); nrm.set(n); axis.set(n);
    V pU=n.mad(f,-.10f).nrm(), pF=ortho(f,pU), pR=pF.cross(pU); pX.set(pR); pY.set(pU); pZ.set(pF.mul(-1)); V tU=n.mad(f,.04f).nrm(), tF=ortho(f,tU), tR=tF.cross(tU); cX.set(tR); cY.set(tU); cZ.set(tF.mul(-1)); torso.set(tU); V aU=pU.add(tU).nrm(), aR=ortho(pR.add(tR),aU), aB=aR.cross(aU); pelvis.set(seat.mad(n,.10f));
    for(int s=0;s<2;s++){ float sg=s==0?-1:1; hip[s].set(pelvis.mad(pX,sg*.095f)); knee[s].set(hip[s].mad(f.mad(n,-.10f).mad(rt,sg*.10f).nrm(),THIGH)); V sf=f.mad(n,.10f).mad(rt,sg*.05f).nrm(), sr=ortho(rt,sf), Y=sr.cross(sf); ankle[s].set(knee[s].mad(n.mad(f,-.16f).nrm(),-SHIN)); V O=ankle[s].mad(Y,-(BIND+.13f)); skiO[s].set(O); skiF[s].set(sf); skiU[s].set(Y); skiR[s].set(sr); V Z=sf.mul(-1); put(16+s,sr,Y,Z,O); bone(s==0?12:15,sr,Y,Z,O.mad(Y,BIND),sg*.11f,0,0); sole[s].set(O); tip[s].set(O.mad(sf,.90f)); tail[s].set(O.mad(sf,-.78f)); }
    V ab=pelvis.mad(pY,.095f), ch=ab.mad(aU,.21f); chest.set(ch); neck.set(ch.mad(cY,.285f)); for(int s=0;s<2;s++) sh[s].set(ch.mad(cX,(s==0?-1:1)*.185f).mad(cY,.205f)); grip=bar; finish(r,aU,aR,aB,f,rt,n,n); grip=null; if(headless){ V z=new V(); put(3,z,z,z,neck); } }
  void place(Ride r,V aU,V aR,V aB,V f,V rt){
    pelvis.set(so); for(int s=0;s<2;s++){ float sg=s==0?-1:1; hip[s].set(pelvis.mad(pX,sg*.095f)); knee(s,s==0?r.edgeL:r.edgeR); }
    V ab=pelvis.mad(pY,.095f); V ch=ab.mad(aU,.21f); chest.set(ch); neck.set(ch.mad(cY,.285f)); head.set(neck.mad(cY,.06f).mad(V.t(0,1,0),.07f));
    for(int s=0;s<2;s++) sh[s].set(ch.mad(cX,(s==0?-1:1)*.185f).mad(cY,.205f));
    V c=pelvis.mul(.16f).mad(ch.mad(cY,.05f),.345f).mad(head,.085f); 
    for(int s=0;s<2;s++){ c=c.mad(hip[s].lerp(knee[s],.43f),.10f).mad(knee[s].lerp(ankle[s],.5f),.05f).mad(sole[s].mad(skiU[s],.06f),.0f).mad(sh[s].mad(cY,-.22f).mad(cZ,-.20f),.05f); }
    com.set(c.mul(1/(.16f+.345f+.085f+.2f+.1f+.1f)));
  }
  void knee(int s,float th){ V a=ankle[s],h=hip[s]; V d=h.sub(a); float L=U.cl(d.len(),.25f,SHIN+THIGH-.002f); V dn=d.nrm();
    float ca=(SHIN*SHIN+L*L-THIGH*THIGH)/(2*SHIN*L); ca=U.cl(ca,-1,1); float sa=(float)Math.sqrt(1-ca*ca);
    float wg=skiF[s].dot(right); V dir=ortho(skiF[s].mad(right,-wg*.55f).mad(skiR[s],U.cl(th,-.9f,.9f)*(Math.abs(wg)>.08f?.12f:.30f)),dn); knee[s].set(a.mad(dn,SHIN*ca).mad(dir,SHIN*sa)); }
  void finish(Ride r,V aU,V aR,V aB,V f,V rt,V n,V A){
    bone(0,pX,pY,pZ,pelvis,0,.945f,0); V ab=pelvis.mad(pY,.095f); bone(1,aR,aU,aB,ab,0,1.04f,0); bone(2,cX,cY,cZ,chest,0,1.25f,0);
    for(int s=0;s<2;s++){ float sg=s==0?-1:1; V y=knee[s].sub(ankle[s]).nrm(), x=ortho(skiR[s],y); bone(s==0?11:14,x,y,x.cross(y),ankle[s],sg*.11f,.13f,0);
      V y2=hip[s].sub(knee[s]).nrm(), x2=ortho(skiR[s].lerp(pX,.6f),y2); bone(s==0?10:13,x2,y2,x2.cross(y2),knee[s],sg*.11f,.545f,0); }
    // head: level, looking where we go
    V look=ortho(f.rot(n,-r.headYaw-r.twist*.3f),n).mad(V.t(0,1,0),-.05f+.10f*r.tuck).nrm(); V hu=ortho(V.t(0,1,0).lerp(cY,.25f),look), hx=look.cross(hu);
    bone(3,hx,hu,look.mul(-1),neck,0,1.54f,0); head.set(neck.mad(hu,.155f));
    V fB=f, up=A.lerp(V.t(0,1,0),.4f).nrm(); V tf=ortho(cZ.mul(-1),up), tr=tf.cross(up);
    for(int s=0;s<2;s++){ float sg=s==0?-1:1; float pl=s==0?r.plantL:r.plantR; V S=sh[s];
      // ready position: hands ahead, a little wider than the hips
      V t=S.mad(tf,.33f+.03f*r.arms).mad(tr,sg*(.115f+.10f*r.arms)).mad(up,-.27f+.10f*r.arms);
      if(r.stiff>0) t=t.lerp(S.mad(tf,.02f).mad(tr,sg*.14f).mad(up,-.50f),r.stiff);
      if(pl>0) t=t.lerp(S.mad(tf,.44f).mad(tr,sg*.12f).mad(up,-.17f),pl);
      // both poles: the hands start high in front, press down past the hips and swing on behind, then come forward again
      V spot2=null; if(r.pole>.01f){ float u=r.cyc-(float)Math.floor(r.cyc), q=U.c01(u/PUSH), fwd1=u<PUSH?U.mix(.46f,-.40f,q*(1.25f-.25f*q)):u<PUSH+.12f?U.mix(-.40f,-.52f,U.ss(PUSH,PUSH+.12f,u)):U.mix(-.52f,.46f,U.ss(PUSH+.12f,.97f,u)), px=U.mix(.40f,-1.22f,q); V g=r.pos.mad(rt,sg*(.145f+.21f)).mad(f,px+.06f).mad(n,.005f); float up0; if(u<PUSH){ up0=(float)Math.sqrt(Math.max(.2f,1.27f-(fwd1-px)*(fwd1-px))); spot2=g; } else up0=U.mix((float)Math.sqrt(1.27f-.82f*.82f)+.06f,1.13f,U.ss(PUSH+.05f,.97f,u)); V h=r.pos.mad(rt,sg*(.145f+.19f-.05f*q)).mad(f,fwd1+.06f).mad(n,up0); t=t.lerp(h,r.pole); }
      if(r.tuck>0) t=t.lerp(S.mad(tf,.41f).mad(tr,-sg*.115f).mad(up,-.06f),r.tuck);
      if(r.fall>0) t=t.lerp(r.arms<.6f?S.mad(tf,.30f).mad(tr,-sg*.05f).mad(up,-.16f):sg==r.side?S.mad(tf,.24f).mad(tr,sg*.38f).mad(up,-.22f):S.mad(tf,.18f+.16f*(1.1f-r.arms)).mad(tr,sg*(.46f-.7f*(1.1f-r.arms))).mad(up,.20f-.5f*(1.1f-r.arms)),r.fall);
      if(grip!=null) t=grip[s];
      reach(s,S,t,up.mul(-1).mad(tr,sg*(.55f+.5f*r.arms-.35f*r.tuck)).mad(tf,-.45f)); V H=hand[s].mul(1);
      // pole points back and down, or to the plant spot
      V pd=up.mul(-.66f).mad(tf,-.72f).mad(tr,sg*.16f).nrm();
      if(pl>0){ V spot=r.pos.mad(f,.62f).mad(rt,sg*(r.width+.34f)); V q=spot.sub(H).nrm(); pd=pd.lerp(q,U.ss(0,.75f,pl)).nrm(); }
      if(spot2!=null) pd=pd.lerp(spot2.sub(H).nrm(),U.c01(r.pole*1.4f)).nrm(); else if(r.pole>.01f) pd=pd.lerp(up.mul(-.42f).mad(tf,-.9f).mad(tr,sg*.10f).nrm(),r.pole*U.c01((1-r.cyc+(float)Math.floor(r.cyc))*6)).nrm();
      if(r.tuck>0) pd=pd.lerp(tf.mul(-1).mad(up,.02f).mad(tr,sg*.20f).nrm(),r.tuck).nrm();
      if(r.fall>0) pd=pd.lerp(tr.mul(sg).mad(up,.2f).nrm(),r.fall*.7f).nrm();
      if(grip!=null) pd=up.mul(-1).mad(tf,.12f).mad(tr,sg*.06f).nrm();
      // keep the tip out of the snow
      float hgt=H.sub(r.pos).dot(n), dn2=pd.dot(n); if(grip==null && r.air<.5f && hgt+dn2*1.13f<.01f && dn2<0){ float want=-(hgt-.01f)/1.13f; if(want>-1&&want<0){ V flat=ortho(pd,n); pd=n.mul(want).mad(flat,(float)Math.sqrt(1-want*want)); } }
      stick(s,pd);
    }
    V sL=knee[0].sub(ankle[0]).nrm(), sR=knee[1].sub(ankle[1]).nrm(); V sm=sL.add(sR).nrm(); shinAngle=(float)Math.atan2(sm.dot(f),sm.dot(n)); torsoAngle=(float)Math.atan2(cY.dot(f),cY.dot(n));
  }
}
