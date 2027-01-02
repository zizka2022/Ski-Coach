package ski;
/** Moves a skier along a given path, with the lean, edges, weight and poles that go with it. */
final class Puppet {
  final Sim s; final Skier k; float turn,yaw,stand=1; /** how much the coach skids this turn, 0..1 */ float brush; boolean on;
  Puppet(Hill H,Skier k){ s=new Sim(H); this.k=k; }
  /** where: x z, how fast: vx vz, how it changes: ax az, prog: metres along the run, push: how much they pole and skate, brake: how much they stand across the hill */
  void go(float x,float z,float vx,float vz,float ax,float az,float prog,float push,float brake,float dt){ Hill H=s.H; float h=H.y(x,z); H.normal(x,z,s.n); s.p.set(x,h,z); V v=V.t(vx,0,vz); v=V.t(vx,-(s.n.x*vx+s.n.z*vz)/Math.max(s.n.y,.3f),vz); s.v.set(v); s.speed=v.len(); s.state=Sim.GROUND; s.prog=prog; s.ref=H.dir(prog);
    if(!on) s.travel=s.ref; if(s.speed>.5f) s.travel=(float)Math.atan2(vx,-vz); V f=Body.ortho(V.t(U.sin(s.travel),0,-U.cos(s.travel)),s.n),rt=f.cross(s.n),F=V.t(ax,Sim.GR,az); float k0=on?1-(float)Math.exp(-dt*9):1, ln=s.speed<1?0:U.cl((float)Math.atan2(F.dot(rt),Math.max(F.dot(s.n),2)),-.98f,.98f);
    s.lean+=(ln-s.lean)*k0; s.skid=U.damp(s.skid,brush*U.ss(.10f,.30f,Math.abs(ln)),5,dt); s.edge=s.lean+Math.signum(s.lean)*U.ss(.03f,.35f,Math.abs(s.lean))*10*U.DEG; s.load=U.mix(s.load,F.len()/Sim.GR,k0); s.wR=U.mix(s.wR,.5f-.37f*U.cl(s.edge/.45f,-1,1),k0); s.fa=.12f; s.steer=U.cl(s.lean*2,-1,1); s.pushS=push; s.brakeS=brake;
    float w=Math.abs(s.lean)<.05f?turn:Math.signum(s.lean); if(w!=turn){ turn=w; s.plantSide=w; s.plantT=0; } s.plantT+=dt; s.side=turn==0?1:turn; float to=s.travel+s.lean*.06f*(1-s.skid)+Math.signum(s.lean)*s.skid*Sim.SLIDE*.9f*U.DEG; if(brake<.02f) stand=s.side; else to+=U.wrap(s.ref+stand*80*U.DEG-to)*brake; yaw=on?yaw+U.cl(U.wrap(to-yaw),-3.5f*dt,3.5f*dt):to; s.yaw=yaw; s.tuckS=0; on=true; s.pose(dt); k.r.set(s.r); k.solve(); }
}
