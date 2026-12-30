//@common
uniform vec3 uEye; uniform vec3 uSun; uniform vec3 uSunCol; uniform vec3 uSkyTop; uniform vec3 uSkyLow; uniform vec3 uHaze; uniform float uFog; uniform float uTime; uniform float uCloud;
uniform sampler2DShadow uSh0; uniform sampler2DShadow uSh1; uniform mat4 uShM0; uniform mat4 uShM1; uniform float uShOn;
vec3 skyBase(vec3 d){ float h=clamp(d.y,-.12,1.); vec3 c=mix(uSkyLow,uSkyTop,pow(smoothstep(-.02,.75,h),.62)); c=mix(uHaze,c,smoothstep(-.03,.17,h)); return c; }
vec3 fogCol(vec3 d){ float s=max(dot(d,uSun),0.); return mix(uHaze,uSkyLow,.25)+uSunCol*(.10*pow(s,6.)+.03*s)*(1.-uCloud); }
vec3 fog(vec3 c,vec3 p){ vec3 v=p-uEye; float d=length(v); vec3 r=v/d; float k=1.-exp(-pow(d*uFog,1.25)); return mix(c,fogCol(r),clamp(k,0.,.985)); }
vec3 tone(vec3 x){ x*=.98; vec3 y=(x*(2.35*x+.05))/(x*(2.2*x+.62)+.14); return pow(clamp(y,0.,1.),vec3(1./2.2)); }
float sh1(sampler2DShadow s,vec3 q,float r){ vec2 t=vec2(r/2048.); float a=texture(s,q)*2.; a+=texture(s,q+vec3(t.x,t.y,0.))+texture(s,q+vec3(-t.x,t.y,0.))+texture(s,q+vec3(t.x,-t.y,0.))+texture(s,q+vec3(-t.x,-t.y,0.)); a+=texture(s,q+vec3(1.6*t.x,0.,0.))+texture(s,q-vec3(1.6*t.x,0.,0.))+texture(s,q+vec3(0.,1.6*t.y,0.))+texture(s,q-vec3(0.,1.6*t.y,0.)); return a*.1; }
float shadow(vec3 p,vec3 n){ if(uShOn<.5) return 1.; float nl=max(dot(n,uSun),.05); vec3 pn=p+n*.02/nl*.4;
 vec3 a=(uShM0*vec4(pn,1.)).xyz*.5+.5; vec3 b=(uShM1*vec4(p+n*.12,1.)).xyz*.5+.5; float s=1.;
 vec2 e=abs(b.xy-.5)*2.; float m=max(e.x,e.y); if(m<1.&&b.z<1.) s=mix(sh1(uSh1,b-vec3(0.,0.,.0006),1.),1.,smoothstep(.85,1.,m));
 e=abs(a.xy-.5)*2.; m=max(e.x,e.y); if(m<1.&&a.z<1.) s=min(s,mix(sh1(uSh0,a-vec3(0.,0.,.0006),1.3),1.,smoothstep(.9,1.,m)));
 return mix(s,1.,smoothstep(.45,.9,uCloud)*.78); }
vec3 ambient(vec3 n){ return mix(uSkyLow*.55+uHaze*.30,uSkyTop*.62+uHaze*.34,n.y*.5+.5); }
//@snow
uniform sampler2D uNoise;
vec3 snowLit(vec3 n,vec3 g,vec3 p,float sh,float ao,float tint,float sparkle){
 vec3 v=normalize(uEye-p); float nl=dot(n,uSun); float w=clamp((nl+.12)/1.12,0.,1.); 
 vec3 alb=mix(vec3(.90,.925,.955),vec3(.70,.78,.88),tint);
 vec3 c=alb*(uSunCol*w*sh*1.02+ambient(n)*ao*.66);
 c+=vec3(.05,.10,.16)*(1.-ao)*.25;
 float hv=max(dot(n,normalize(uSun+v)),0.); float dry=(1.-uCloud)*(1.-uCloud); c+=uSunCol*sh*dry*(.05*pow(hv,24.)); sparkle*=dry;
 if(sparkle>0.){ float d=length(uEye-p); vec2 q=p.xz*9.; vec4 a=texture(uNoise,q*.31); vec4 b=texture(uNoise,q*.173+.37); vec3 sn=normalize(vec3(a.z-.5,.55,b.z-.5)); float s=pow(max(dot(sn,normalize(uSun+v)),0.),220.); c+=uSunCol*s*sh*2.6*sparkle*smoothstep(26.,2.,d); }
 return c; }
//@quad.v
layout(location=0) in vec2 aP; out vec2 vP; void main(){ vP=aP; gl_Position=vec4(aP,1.,1.); }
//@sky.f
#use common
in vec2 vP; out vec4 o; uniform mat4 uInv; uniform sampler2D uNoise; uniform float uNight;
void main(){ vec4 q=uInv*vec4(vP,1.,1.); vec3 d=normalize(q.xyz/q.w-uEye); vec3 c=skyBase(d); float s=max(dot(d,uSun),0.);
 float clear=1.-uCloud; c+=uSunCol*clear*(.05*pow(s,5.)+.16*pow(s,60.)+.6*pow(s,900.)+9.*smoothstep(.99985,.99995,s));
 if(d.y>.0){ vec2 u=d.xz/(d.y+.16)*.16+uTime*.0007; float n=texture(uNoise,u*.55).r*.55+texture(uNoise,u*1.4+.3).r*.28+texture(uNoise,u*3.7+.6).r*.17; float n2=texture(uNoise,u*.55+uSun.xz*.02).r*.55+texture(uNoise,u*1.4+.3+uSun.xz*.02).r*.28+.085;
  float cov=mix(.60,.18,uCloud); float a=smoothstep(cov,cov+.26,n)*smoothstep(.0,.20,d.y); vec3 lit=mix(uSkyLow*1.05+uHaze*.2,uSunCol*.62+uHaze*.45,clamp(.55+(n-n2)*3.5,0.,1.)); lit=mix(lit,uHaze*.92,uCloud*.8); c=mix(c,lit,a*mix(.75,.9,uCloud)); }
 if(uNight>.4&&d.y>.02){ vec2 q=vec2(atan(d.x,d.z)*70.,d.y*110.); vec2 i=floor(q); vec3 r=fract(sin(vec3(dot(i,vec2(127.1,311.7)),dot(i,vec2(269.5,183.3)),dot(i,vec2(419.2,371.9))))*43758.5); vec2 f=fract(q)-.5-(r.yz-.5)*.8; float st=smoothstep(.80,1.,r.x); c+=vec3(.75,.85,1.)*st*exp(-dot(f,f)*90.)*(uNight-.4)*1.5*clear*clear*smoothstep(.02,.25,d.y); }
 o=vec4(tone(c),1.); }
//@terrain.v
layout(location=0) in vec3 aP; uniform mat4 uVP; uniform sampler2D uHgt; uniform vec4 uChunk; uniform vec2 uOrg; out vec3 vW; out vec2 vT; out float vE;
void main(){ ivec2 q=ivec2(aP.xy*uChunk.z+.5); ivec2 g=ivec2(uChunk.xy+.5)+q; ivec2 mx=textureSize(uHgt,0)-1; ivec2 c=min(g,mx); q-=g-c; vec2 h=texelFetch(uHgt,c,0).rg; vec3 p=vec3(uOrg.x+float(q.x),h.x-aP.z*uChunk.w,uOrg.y-float(q.y)); vW=p; vT=vec2(c); vE=h.y; gl_Position=uVP*vec4(p,1.); }
//@terrain.f
#use common
#use snow
#use map
in vec3 vW; in vec2 vT; in float vE; out vec4 o; uniform sampler2D uNrm; uniform vec2 uSize;
void main(){ vec4 t=texture(uNrm,(vT+.5)/uSize); vec3 n; n.xz=t.xy*2.-1.; n.y=sqrt(max(.05,1.-dot(n.xz,n.xz))); float groom=t.z, ao=t.w;
 float d=length(vW-uEye); vec3 g=n; float e=vE; float tint=0.;
 vec3 v=(uEye-vW)/d;
 // loose snow
 vec4 a=texture(uNoise,vW.xz*.035), b=texture(uNoise,vW.xz*.21), c4=texture(uNoise,vW.xz*1.3);
 float loose=1.-groom; vec2 dn=(a.yz-.5)*.34*loose+(b.yz-.5)*.26*loose*smoothstep(90.,20.,d)+(c4.yz-.5)*(.05+.16*loose)*smoothstep(28.,4.,d);
 // machine-groomed ribs and lane seams
 float lane=e/5.2; float seam=abs(fract(lane)-.5)*2.; float sm=smoothstep(.95,1.,seam)*groom; dn.x+=(fract(lane)-.5>0.?-1.:1.)*sm*.16*smoothstep(160.,30.,d);
 float ribF=e*19.; float fw=fwidth(ribF); float rib=sin(ribF*6.2832); float ribA=groom*smoothstep(.55,.08,fw)*(.65+.7*(b.x-.3)); dn.x+=rib*.30*ribA; 
 float wear=smoothstep(.42,.62,a.x*.6+b.x*.4)*groom; dn+=(c4.yz-.5)*.22*wear*smoothstep(40.,6.,d);
 n=normalize(n+vec3(dn.x,0.,dn.y)); tint=.10*sm+groom*.05*(1.-wear)+(a.x-.5)*.18*loose+.06*(fract(floor(lane)*.37)-.4)*groom;
 float s=shadow(vW,g); vec3 c=snowLit(n,g,vW,s,ao,clamp(tint,0.,1.),1.-.5*uCloud);
 c*=1.-.10*ribA*(.5-.5*rib);
 if(uReal>.5){ vec4 mp=mapAt(vW.xz); c=mapTint(c,mp,(1.-groom),n); }
 o=vec4(tone(fog(c,vW)),1.); }
//@map
uniform float uReal; uniform sampler2D uMap; uniform vec4 uMapR;
vec4 mapAt(vec2 p){ vec2 u=(p-uMapR.xy)*uMapR.zw; vec2 e=min(u,1.-u); float in_=smoothstep(0.,.02,min(e.x,e.y)); return texture(uMap,u)*vec4(1.,1.,1.,in_); }
// frozen water and cleared roads under the snow colours
vec3 mapTint(vec3 c,vec4 m,float k,vec3 n){ float w=smoothstep(.35,.75,m.g)*m.a*k; c=mix(c,(uSkyLow*.30+uSunCol*.05)*vec3(.62,.80,.95)+c*.22,w*.75); float r=smoothstep(.25,.6,m.b)*m.a*k; return mix(c,vec3(.085,.088,.095)*(uSunCol*.5*max(dot(n,uSun),0.)+ambient(n)*.8),r*.9); }
//@far.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aN; uniform mat4 uVP; out vec3 vW; out vec4 vN; void main(){ vW=aP; vN=aN; gl_Position=uVP*vec4(aP,1.); }
//@far.f
#use common
#use map
in vec3 vW; in vec4 vN; out vec4 o; uniform sampler2D uNoise; uniform float uTreeY;
void main(){ vec3 n=normalize(vN.xyz); vec2 q=vW.xz; vec4 a=texture(uNoise,q*.0011), b=texture(uNoise,q*.0047), c4=texture(uNoise,q*.021), e4=texture(uNoise,q*.09); float d=length(vW-uEye);
 float nearK=smoothstep(4500.,500.,d);
 n=normalize(n+vec3((b.y-.5)*.55+(c4.y-.5)*.45*nearK,0.,(b.z-.5)*.55+(c4.z-.5)*.45*nearK));
 float nl=clamp(dot(n,uSun)*1.05+.05,0.,1.); 
 vec3 snow=vec3(.88,.92,.97)*(uSunCol*nl*1.0+ambient(n)*.66);
 float steep=1.-n.y; float rock=smoothstep(.40,.56,steep+(c4.x-.5)*.30+(b.x-.5)*.2); vec3 rk=mix(vec3(.17,.17,.19),vec3(.30,.28,.27),c4.x)*(uSunCol*nl*.8+ambient(n)*.8); 
 vec3 c=mix(snow,rk,rock*.86);
 float tl=uTreeY+(a.x-.5)*260.+(b.x-.5)*150.; float f=smoothstep(40.,-60.,vW.y-tl)*smoothstep(.30,.48,b.x*.5+a.x*.5+.06)*(1.-rock*.7); float cr=e4.x*.6+c4.x*.4;
 vec3 tr=mix(vec3(.030,.055,.045),vec3(.10,.14,.13),smoothstep(.45,.75,cr))*(uSunCol*(nl*.7+.1)+ambient(n)*.8); tr=mix(tr,snow*.75,smoothstep(.60,.80,cr)*.65); if(uReal>.5){ vec4 mp=mapAt(q); float fm=smoothstep(.16,.42,mp.r+(cr-.5)*.22); f=mix(f,fm*(1.-rock*.5),mp.a); c=mix(c,snow,step(.001,mp.a)*rock*.0); c=mapTint(c,mp,1.,n); }
 if(uReal>.5) tr=mix(vec3(.018,.044,.030),vec3(.060,.092,.076),smoothstep(.40,.85,cr))*(uSunCol*(nl*.7+.1)+ambient(n)*.75)+snow*.10*smoothstep(.62,.85,cr);
 c=mix(c,tr,f*.94);
 c=mix(c,c*.72+uHaze*.05,(1.-vN.w));
 o=vec4(tone(fog(c,vW)),1.); }
//@obj.v
layout(location=0) in vec3 aP; layout(location=1) in vec3 aN; layout(location=2) in vec4 aC; layout(location=3) in vec4 aI; layout(location=4) in vec4 aJ; uniform mat4 uVP; uniform float uTime; uniform float uWind; out vec3 vW; out vec3 vN; out vec4 vC; flat out vec4 vJ;
void main(){ float c=cos(aJ.x),s=sin(aJ.x); vec3 p=aP*aI.w; p.y*=aJ.w; float k=uWind*aP.y*aP.y*.0009; p.x+=k*sin(uTime*1.3+aI.x*.7+aP.y*.3); p.z+=k*cos(uTime*1.1+aI.z*.5)*.7; 
 vW=vec3(c*p.x+s*p.z,p.y,-s*p.x+c*p.z)+aI.xyz; vN=vec3(c*aN.x+s*aN.z,aN.y,-s*aN.x+c*aN.z); vC=aC; vJ=aJ; gl_Position=uVP*vec4(vW,1.); }
//@obj.f
#use common
#use snow
in vec3 vW; in vec3 vN; in vec4 vC; flat in vec4 vJ; out vec4 o; uniform float uSnowy;
void main(){ vec3 n=normalize(vN); vec3 v=normalize(uEye-vW); if(uSnowy<.5&&dot(n,v)<0.) n=-n; float s=shadow(vW,n); float nl=max(dot(n,uSun),0.); vec3 alb=vC.rgb*vC.rgb; if(uSnowy>.5) alb*=.8+.45*vJ.y;
 vec3 c; float sn=uSnowy>.5?vC.a:0.;
 float back=max(dot(-n,uSun),0.)*.25*uSnowy; c=alb*(uSunCol*(nl+back)*s+ambient(n)*.95*(uSnowy>.5?(.45+.55*sn):1.)); 
 float gl=pow(max(dot(n,normalize(uSun+v)),0.),40.)*(1.-uSnowy)*.25; c+=uSunCol*gl*s;
 if(uSnowy>.5){ float q=texture(uNoise,vW.xz*.23+vW.y*.11).x; float a=smoothstep(.40,.75,sn*.9+(q-.5)*.55+vJ.z*.22)*smoothstep(-.05,.35,n.y+.25); vec3 w=snowLit(normalize(n+vec3(0.,.5,0.)),n,vW,s,.72+.28*sn,.0,0.); c=mix(c,w,a); }
 o=vec4(tone(fog(c,vW)),1.); }
//@objd.f
out vec4 o; void main(){ o=vec4(1.); }
//@skin.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aN; layout(location=2) in vec4 aB; layout(location=3) in vec4 aW; layout(location=4) in vec4 aM; uniform mat4 uVP; uniform mat4 uB[20]; uniform vec2 uBend; out vec3 vW; out vec3 vN; out vec3 vL; flat out float vM; out float vA;
void main(){ vec3 p=aP; int b0=int(aB.x+.5); if(b0==16||b0==17){ float z=p.z+.02; float k=b0==16?uBend.x:uBend.y; p.y+=k*(z*z-.18)*smoothstep(1.3,.0,abs(z)); }
 mat4 m=uB[b0]*aW.x; if(aW.x<.999) m+=uB[int(aB.y+.5)]*aW.y+uB[int(aB.z+.5)]*aW.z+uB[int(aB.w+.5)]*aW.w; vec4 w=m*vec4(p,1.); vW=w.xyz; vN=mat3(m)*aN.xyz; vL=aP; vM=aM.x; vA=aM.y/255.; gl_Position=uVP*w; }
//@skin.f
#use common
in vec3 vW; in vec3 vN; in vec3 vL; flat in float vM; in float vA; out vec4 o; uniform vec4 uC[6]; uniform float uGhost; uniform vec3 uGhostC; uniform sampler2D uNoise;
void main(){ vec3 n=normalize(vN), v=normalize(uEye-vW); int m=int(vM+.5); vec3 a=vec3(.5); float gl=.10,ex=24.,fr=.04; vec3 c0=uC[0].rgb,c1=uC[1].rgb,c2=uC[2].rgb,c3=uC[3].rgb; vec4 nz=texture(uNoise,vL.xy*3.+vL.z*2.);
 if(m==0){ float ax=abs(vL.x); float yk=1.365+.03*ax; float arm=smoothstep(.19,.20,ax); float w=fwidth(vL.y)+.001; float t=smoothstep(yk-w,yk+w,vL.y); float al=(ax-.185)*.616+(1.455-vL.y)*.788; a=mix(c0,c1,t*max(1.-arm,1.-smoothstep(.10,.105,al))); float st=smoothstep(w,-w,abs(vL.y-yk)-.007); a=mix(a,c3,st*(1.-arm));
   float cu=smoothstep(.445,.45,al); a=mix(a,c1,arm*cu);  
   float zf=step(vL.z,-.02); float zp=smoothstep(.0052,.0042,ax)*zf; a=mix(a,vec3(.03),zp); float pk=smoothstep(.003,.0015,abs(abs(vL.x+ (1.02-vL.y)*.45*sign(vL.x))-.125+.0))*step(vL.y,1.05)*step(.955,vL.y)*zf; a=mix(a,vec3(.03),pk); gl=.07; ex=14.; }
 else if(m==2){ a=c2; float ax=abs(vL.x); float sd=smoothstep(.155,.165,ax+max(0.,.6-vL.y)*.03)*step(vL.y,.9); a=mix(a,c2*.55,sd); float kn=smoothstep(.006,.002,abs(abs(vL.y-.545)-.085)); a=mix(a,a*.6,kn*step(vL.z,.02)); gl=.05; ex=12.; }
 else if(m==3||m==4){ a=mix(vec3(.045,.05,.06),uC[4].rgb,m==4?.0:smoothstep(.055,.052,vL.y)*.0+.0); a=m==4?uC[4].rgb:mix(uC[4].rgb,vec3(.03),smoothstep(.06,.075,vL.y)*0.); gl=.5; ex=70.; }
 else if(m==5){ a=vec3(.62,.64,.68); gl=.9; ex=60.; } else if(m==6){ a=vec3(.03); } else if(m==7){ a=vec3(.035,.037,.045); gl=.10; ex=18.; }
 else if(m==8){ a=uC[5].rgb; float s=smoothstep(.003,.0,abs(vL.x)-.0-.016)*step(vL.z,.09)*step(1.72,vL.y); a=mix(a,c3,s); gl=.55; ex=80.; }
 else if(m==9){ vec3 r=reflect(-v,n); float t=smoothstep(-.2,.6,r.y); a=vec3(0.); vec3 k=mix(vec3(.10,.03,.05),vec3(.9,.42,.12),pow(1.-max(dot(n,v),0.),1.5)); vec3 c=skyBase(r)*(.35+.45*k)+k*.12; c=mix(c*.55,c,t); c+=uSunCol*pow(max(dot(r,uSun),0.),260.)*3.; o=vec4(tone(fog(c,vW)),1.); return; }
 else if(m==10){ a=vec3(.025); gl=.3; } else if(m==11){ a=vec3(.62,.40,.30); gl=.12; } else if(m==12){ a=c1*.8; gl=.03; }
 else if(m==13){ float z=vL.z; a=c0; float s1=step(.35,sin((z+vL.x*1.6)*13.+.4)); a=mix(a,c1,step(z,-.60)); a=mix(a,c3,s1*step(-.60,z)*step(z,-.40)); a=mix(a,vec3(.04),step(-.36,z)*step(z,.34)); a=mix(a,c3,step(.36,z)*step(z,.40)); gl=.7; ex=110.; }
 else if(m==14){ a=vec3(.05,.055,.07); a=mix(a,c0,step(-.55,vL.z)*step(vL.z,-.15)); gl=.6; ex=60.; } else if(m==15){ a=vec3(.7,.72,.75); gl=1.; ex=50.; } else if(m==16){ a=vec3(.05); gl=.3; } else if(m==17){ a=vec3(.06,.065,.075); gl=.4; ex=40.; }
 else if(m==18){ a=mix(vec3(.65,.67,.70),c0,step(-.55,vL.y)*step(vL.y,-.25)); gl=.8; ex=60.; } else if(m==19){ a=vec3(.04); gl=.2; }
 a*=a*.0+1.; float fab=(m==0||m==2||m==12)?.86+.28*nz.x:1.; a*=fab;
 float s=shadow(vW,n); float nl=max(dot(n,uSun),0.); float wrap=clamp((dot(n,uSun)+.3)/1.3,0.,1.); vec3 amb=ambient(n)+vec3(.80,.86,.95)*(uSunCol*.20+uHaze*.10)*max(.0,.55-n.y*.6);
 vec3 c=a*(uSunCol*mix(nl,wrap,.25)*s+amb*vA); vec3 h=normalize(uSun+v); float F=fr+(1.-fr)*pow(1.-max(dot(n,v),0.),5.); c+=uSunCol*s*gl*pow(max(dot(n,h),0.),ex)*1.4*nl; c+=skyBase(reflect(-v,n))*F*gl*1.2*vA; c+=ambient(n)*pow(1.-max(dot(n,v),0.),3.)*.14*vA;
 if(uGhost>0.){ float rim=pow(1.-max(dot(n,v),0.),1.6); o=vec4(uGhostC*(.55+.6*rim),uGhost*(.25+.75*rim)); return; }
 o=vec4(tone(fog(c,vW)),1.); }
//@track.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aT; layout(location=2) in vec4 aN; uniform mat4 uVP; out vec3 vW; out vec4 vT; out vec4 vN; void main(){ vW=aP; vT=aT; vN=aN; gl_Position=uVP*vec4(aP,1.); }
//@track.f
#use common
#use snow
in vec3 vW; in vec4 vT; in vec4 vN; out vec4 o;
void main(){ // vT: x across -1..1, y strength, z skid 0..1, w age ; vN: across dir xyz
 float x=vT.x; vec3 ac=normalize(vN.xyz); float a; vec3 n; vec4 nz=texture(uNoise,vW.xz*1.9); vec4 n2=texture(uNoise,vW.xz*.7);
 float skid=vT.z; float ex=x+(nz.x-.5)*.35*(.3+skid); float prof=smoothstep(1.,.55,abs(ex));
 float sl=(smoothstep(.0,.55,abs(ex))-smoothstep(.55,1.,abs(ex)))*sign(ex); n=normalize(vec3(0.,1.,0.)+ac*sl*(-.9)*(1.-.55*skid)+vec3(nz.y-.5,0.,nz.z-.5)*(.25+.55*skid));
 float s=shadow(vW,vec3(0.,1.,0.)); vec3 c=snowLit(n,n,vW,s,.84-.34*prof*(1.-skid),.42*prof*(1.-.35*skid),.4); a=prof*vT.y*(1.-.35*skid*(n2.x)); 
 float d=length(vW-uEye); a*=smoothstep(130.,50.,d);
 o=vec4(tone(fog(c,vW)),a); }
//@part.v
layout(location=0) in vec2 aP; layout(location=1) in vec4 aI; layout(location=2) in vec4 aJ; uniform mat4 uVP; uniform vec3 uCR; uniform vec3 uCU; out vec2 vP; out vec4 vJ; out vec3 vW; void main(){ vP=aP; vJ=aJ; float c=cos(aJ.w),s=sin(aJ.w); vec2 q=vec2(c*aP.x-s*aP.y,s*aP.x+c*aP.y); q.y*=1.+aJ.z; vec3 w=aI.xyz+(uCR*q.x+uCU*q.y)*aI.w; vW=w; gl_Position=uVP*vec4(w,1.); }
//@part.f
#use common
in vec2 vP; in vec4 vJ; in vec3 vW; out vec4 o; uniform sampler2D uNoise; void main(){ float r=length(vP); if(r>1.) discard; float q=texture(uNoise,vP*.12+vJ.w).x; float a=smoothstep(1.,.15,r+ (q-.5)*.9*vJ.y)*vJ.x; vec3 v=normalize(vW-uEye); float f=pow(max(dot(v,uSun),0.),3.)*(1.-uCloud); vec3 c=vec3(.93,.95,.98)*(uSunCol*(.42+.5*f)+ambient(vec3(0.,1.,0.))*.8); if(vJ.y<.5) c*=mix(1.,.62,uCloud); o=vec4(tone(fog(c,vW)),a); }
//@post.f
in vec2 vP; out vec4 o; uniform sampler2D uTex; uniform vec2 uPx; uniform float uBlur; uniform float uVig; uniform vec2 uC; uniform float uDim; uniform float uSoft;
void main(){ vec2 u=vP*.5+.5; vec3 c; if(uSoft>0.){ c=vec3(0.); float w=0.; for(int i=0;i<16;i++){ float a=float(i)*2.39996,r=sqrt(float(i)+.5)*uSoft; vec2 q=vec2(cos(a),sin(a))*r*uPx; c+=texture(uTex,u+q).rgb; w+=1.; } c/=w; } else c=texture(uTex,u).rgb;
 if(uBlur>.001){ vec2 d=(u-uC); float r=dot(d,d); vec3 s=c; float k=uBlur*smoothstep(.03,.35,r); for(int i=1;i<6;i++) s+=texture(uTex,u-d*k*float(i)*.2).rgb; c=mix(c,s/6.,smoothstep(.02,.12,r)); }
 vec2 q=vP*.72; c*=1.-uVig*smoothstep(.35,1.25,dot(q,q)); o=vec4(c*uDim,1.); }
//@ui.v
layout(location=0) in vec4 aP; layout(location=1) in vec4 aC; layout(location=2) in vec4 aQ; uniform vec2 uScr; out vec2 vU; out vec4 vC; out vec4 vQ; void main(){ vU=aP.zw; vC=aC; vQ=aQ; gl_Position=vec4(aP.x/uScr.x*2.-1.,1.-aP.y/uScr.y*2.,0.,1.); }
//@ui.f
in vec2 vU; in vec4 vC; in vec4 vQ; out vec4 o; uniform sampler2D uFont; // vQ: x mode, y/z half size or font spread, w radius
void main(){ float a; if(vQ.x<.5){ float d=(texture(uFont,vU).r*255.-128.)/127.*vQ.y; a=clamp(d+.5,0.,1.); } else if(vQ.x<1.5){ vec2 q=abs(vU)-vQ.yz+vQ.w; float d=length(max(q,0.))+min(max(q.x,q.y),0.)-vQ.w; a=clamp(.5-d,0.,1.); } else if(vQ.x<2.5){ vec2 q=abs(vU)-vQ.yz+vQ.w; float d=length(max(q,0.))+min(max(q.x,q.y),0.)-vQ.w; float t=(vQ.x-2.)*40.; a=clamp(.5-d,0.,1.)*clamp(d+t+.5,0.,1.); } else { a=clamp((1.-abs(vU.x))*vQ.y+.0,0.,1.); }
 o=vec4(vC.rgb,vC.a*a); }
