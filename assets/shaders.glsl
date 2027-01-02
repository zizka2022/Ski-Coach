//@common
uniform vec3 uEye; uniform vec3 uSun; uniform vec3 uSunCol; uniform vec3 uSkyTop; uniform vec3 uSkyLow; uniform vec3 uHaze; uniform float uFog; uniform float uTime; uniform float uCloud;
uniform sampler2DShadow uSh0; uniform sampler2DShadow uSh1; uniform mat4 uShM0; uniform mat4 uShM1; uniform float uShOn; uniform float uExp; uniform vec4 uMist; uniform sampler2D uShade; uniform vec4 uShadeR;
vec3 skyBase(vec3 d){ float h=clamp(d.y,-.12,1.); vec3 c=mix(uSkyLow,uSkyTop,pow(smoothstep(-.02,.75,h),.62)); c=mix(uHaze,c,smoothstep(-.03,.17,h)); return c; }
vec3 fogCol(vec3 d){ float s=max(dot(d,uSun),0.); return mix(uHaze,uSkyLow,.25)+uSunCol*(.10*pow(s,6.)+.03*s)*(1.-uCloud); }
// a cloud that lies on the tops, or fog that fills the valley. uMist: its edge, how many metres until it is thick, how thick, up 1 or down -1
float mistF(float y){ return y<=0.?0.:y<uMist.y?y*y/(2.*uMist.y):y-uMist.y*.5; }
float mist(vec3 p,float d){ if(uMist.z<=0.) return 0.; float a=(uEye.y-uMist.x)*uMist.w, b=(p.y-uMist.x+26.*sin(p.x*.013+p.z*.008+uTime*.02)*sin(p.z*.017-p.x*.006))*uMist.w, y=b-a; return d*uMist.z*(abs(y)<.5?clamp((a+b)*.5/uMist.y,0.,1.):(mistF(b)-mistF(a))/y); }
vec3 fog(vec3 c,vec3 p){ vec3 v=p-uEye; float d=length(v); vec3 r=v/d; float k=1.-exp(-pow(d*uFog+mist(p,d),1.5)); return mix(c,fogCol(r),clamp(k,0.,.985)); }
vec3 tone(vec3 x){ x*=uExp; vec3 y=(x*(2.51*x+.03))/(x*(2.43*x+.59)+.14); return pow(clamp(y,0.,1.),vec3(1./2.2)); }
float sh1(sampler2DShadow s,vec3 q,float r){ vec2 t=vec2(r/2048.); float a=texture(s,q)*2.; a+=texture(s,q+vec3(t.x,t.y,0.))+texture(s,q+vec3(-t.x,t.y,0.))+texture(s,q+vec3(t.x,-t.y,0.))+texture(s,q+vec3(-t.x,-t.y,0.)); a+=texture(s,q+vec3(1.6*t.x,0.,0.))+texture(s,q-vec3(1.6*t.x,0.,0.))+texture(s,q+vec3(0.,1.6*t.y,0.))+texture(s,q-vec3(0.,1.6*t.y,0.)); return a*.1; }
float shadow(vec3 p,vec3 n){ if(uShOn<.5) return 1.; float nl=max(dot(n,uSun),.05); vec3 pn=p+n*.02/nl*.4;
 vec3 a=(uShM0*vec4(pn,1.)).xyz*.5+.5; vec3 b=(uShM1*vec4(p+n*.12,1.)).xyz*.5+.5; float s=1.;
 float far=1.; if(uShadeR.z>0.){ vec2 u=(p.xz-uShadeR.xy)*uShadeR.zw; vec2 q=min(u,1.-u); if(min(q.x,q.y)>0.) far=texture(uShade,u).r; }
 vec2 e=abs(b.xy-.5)*2.; float m=max(e.x,e.y); if(m<1.&&b.z<1.) s=mix(sh1(uSh1,b-vec3(0.,0.,.0006),1.),far,smoothstep(.70,1.,m)); else s=far;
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
 float hv=max(dot(n,normalize(uSun+v)),0.); float dry=(1.-uCloud)*(1.-uCloud); c+=uSunCol*sh*dry*(.04*pow(hv,20.)); sparkle*=dry;
 float gd=length(uEye-p); if(sparkle>0.&&gd<17.){ vec2 q=p.xz*34.; vec2 i=floor(q),f=fract(q)-.5; vec3 h3=fract(sin(vec3(dot(i,vec2(127.1,311.7)),dot(i,vec2(269.5,183.3)),dot(i,vec2(419.2,371.9))))*43758.5); vec3 sn=normalize(vec3(h3.x-.5,.62,h3.y-.5)); float s=pow(max(dot(sn,normalize(uSun+v)),0.),260.)*step(.45,h3.z)*exp(-dot(f,f)*9.); c+=uSunCol*s*sh*3.2*sparkle*smoothstep(17.,3.,gd); }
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
 if(uNight>.4&&d.y>.02){ vec2 q=vec2(atan(d.x,d.z)*70.,d.y*110.); vec2 i=floor(q); vec3 r=fract(sin(vec3(dot(i,vec2(127.1,311.7)),dot(i,vec2(269.5,183.3)),dot(i,vec2(419.2,371.9))))*43758.5); vec2 f=fract(q)-.5-(r.yz-.5)*.8; float st=pow(smoothstep(.86,1.,r.x),2.5); c+=vec3(.75,.85,1.)*st*exp(-dot(f,f)*(110.+160.*r.y))*(uNight-.4)*1.5*clear*clear*smoothstep(.02,.25,d.y); }
 if(uMist.z>0.) c=mix(fogCol(d),c,exp(-mist(uEye+d*2500.,2500.)));
 o=vec4(tone(c),1.); }
//@terrain.v
layout(location=0) in vec3 aP; uniform mat4 uVP; uniform sampler2D uHgt; uniform vec4 uChunk; uniform vec2 uOrg; out vec3 vW; out vec2 vT; out float vE;
void main(){ ivec2 q=ivec2(aP.xy*uChunk.z+.5); ivec2 g=ivec2(uChunk.xy+.5)+q; ivec2 mx=textureSize(uHgt,0)-1; ivec2 c=min(g,mx); q-=g-c; vec2 h=texelFetch(uHgt,c,0).rg; vec3 p=vec3(uOrg.x+float(q.x),h.x-aP.z*uChunk.w,uOrg.y-float(q.y)); vW=p; vT=vec2(c); vE=h.y; gl_Position=uVP*vec4(p,1.); }
//@terrain.f
#use common
#use snow
#use map
in vec3 vW; in vec2 vT; in float vE; out vec4 o; uniform sampler2D uLots; uniform vec4 uLotR; uniform sampler2D uNrm; uniform sampler2D uWear; uniform vec2 uSize; uniform float uFresh; uniform float uWorn; uniform float uWet;
void main(){ vec4 t=texture(uNrm,(vT+.5)/uSize); vec3 n; n.xz=t.xy*2.-1.; n.y=sqrt(max(.05,1.-dot(n.xz,n.xz))); float groom=t.z, ao=t.w;
 float d=length(vW-uEye); vec3 g=n; float e=vE; vec4 mp=vec4(0.); gTrod=0.; if(uReal>.5) mp=mapAt(vW.xz);
 vec4 a=texture(uNoise,vW.xz*.035), b=texture(uNoise,vW.xz*.21), c4=texture(uNoise,vW.xz*1.3), f4=texture(uNoise,vW.xz*.0085);
#ifdef LOTS
 // roads and car parks, cleared but not bare: x road, y car park, z metres across, w how clean
 vec4 lot=vec4(0.); { vec2 u=(vW.xz-uLotR.xy)*uLotR.z; vec2 q=min(u,1.-u); if(min(q.x,q.y)>0.){ lot=texture(uLots,u); float ro=(b.x-.5)*.16+(c4.x-.5)*.10*smoothstep(60.,10.,d); lot.xy=smoothstep(.40,.60,lot.xy+ro)*(1.-groom); lot.z=(lot.z*255.-128.)/16.; gTrod=max(gTrod*(1.-lot.x),lot.y*.95); } }
#endif
 // where people stand and walk by the lifts: footprints and lumps, in mild weather slush and grey ice
 float trod=0.,slush=0.,rim=0.,grit=0.; vec2 fd=vec2(0.); if(gTrod>.01){ trod=smoothstep(.25,.75,gTrod+(b.x-.5)*.5+(a.x-.5)*.5)*(1.-.7*uFresh); vec4 h1=texture(uNoise,vW.xz*vec2(.31,.47)+.13), h2=texture(uNoise,vec2(vW.x*.8-vW.z*.6,vW.x*.6+vW.z*.8)*1.15), h3=vec4(.5); if(d<45.) h3=texture(uNoise,vec2(vW.x*.6+vW.z*.8,-vW.x*.8+vW.z*.6)*2.9); fd=((h1.yz-.5)*.62*smoothstep(90.,25.,d)+(h2.yz-.5)*.75*smoothstep(40.,12.,d)+(h3.yz-.5)*.55*smoothstep(18.,5.,d))*trod; float low=h1.x*.28+h2.x*.27+h3.x*.27+b.x*.10+a.x*.08; float sf=.07+.06*smoothstep(10.,50.,d); rim=smoothstep(.06,.0,abs(low-.49))*smoothstep(45.,15.,d); if(d<26.){ vec4 h4=texture(uNoise,vW.xz*7.3+.2); grit=((h4.x-.5)*.6+(h3.x-.5)*.5+(h4.w-.5)*.35)*smoothstep(26.,5.,d); } slush=trod*uWet*smoothstep(.49+sf,.49-sf,low+grit*.10)*mix(1.,.45,smoothstep(20.,70.,d)); groom*=1.-trod; }
 // loose snow beside the run: wind-shaped lumps
 float loose=1.-groom; vec2 dn=(a.yz-.5)*.42*loose+(b.yz-.5)*.34*loose*smoothstep(120.,20.,d)+(c4.yz-.5)*(.05+.18*loose)*smoothstep(30.,4.,d);
 // machine-groomed ribs, lane seams
 float lane=e/5.2; float seam=abs(fract(lane)-.5)*2.; float sm=smoothstep(.955,1.,seam)*groom; dn.x+=(fract(lane)-.5>0.?-1.:1.)*sm*.13*smoothstep(160.,30.,d);
 // where people have skied: tracks at two sizes, never the same mix twice
 float worn=groom*smoothstep(.26,.56,f4.x*.55+a.x*.45)*(1.-.85*uFresh)+groom*.30*(1.-uFresh); worn*=uWorn;
 vec2 q1=vW.xz/22., q2=vec2(vW.x*.36-vW.z*.93,vW.x*.93+vW.z*.36)/57.; vec4 w1=texture(uWear,q1), w2=texture(uWear,q2);
 float sw=smoothstep(.35,.65,b.x*.5+f4.w*.0+a.y*.5); dn+=(w1.xy-.5)*(2.5*worn*mix(1.,.45,sw))+(w2.xy-.5)*1.7*worn*smoothstep(9.,38.,d); float ht=(w1.z-.5)*mix(1.,.45,sw)+(w2.z-.5)*.6*smoothstep(9.,38.,d);
 float ribF=e*19.; float fw=fwidth(ribF); float rib=sin(ribF*6.2832); float ribA=groom*smoothstep(.55,.08,fw)*(.75+.5*(b.x-.3))*(1.-.85*smoothstep(.10,.75,worn))*(1.-uFresh*.7)*smoothstep(.16,.02,abs(ht)); dn.x+=rib*.30*ribA;
 if(d<14.){ vec4 g6=texture(uNoise,vW.xz*4.1); dn+=(g6.yz-.5)*.26*smoothstep(14.,3.,d); }
 dn=dn*(1.-.8*slush)+fd*(1.-.75*slush); n=normalize(n+vec3(dn.x,0.,dn.y)); float tint=.10*sm+groom*.04*(1.-worn)+(a.x-.5)*.22*loose+.05*(fract(floor(lane)*.37)-.4)*groom*(1.-worn)-ht*.9*worn;
 float s=shadow(vW,g); vec3 c=snowLit(n,g,vW,s,ao*(1.+ht*.9*worn),clamp(tint,0.,1.),1.-.5*uCloud);
 c*=1.-(.10+.10*(1.-s))*ribA*(.5-.5*rib);
 if(d<22.){ float k=smoothstep(22.,4.,d); vec4 g7=texture(uNoise,vW.xz*5.3+.31); float cb=smoothstep(.60,.78,g7.x*.6+c4.x*.4)*(.35+.65*worn+.5*sm); c*=1.+k*((g7.x-.5)*.10+(c4.x-.5)*.07)+k*cb*.07; }
#ifdef LOTS
 if(uLotR.z>0.&&min(min(vW.x-uLotR.x,vW.z-uLotR.y),512.-max(vW.x-uLotR.x,vW.z-uLotR.y))>0.) mp.b=0.;
#endif
 if(uReal>.5){ c=mapTint(c,mp,1.-t.z,n); c*=1.-.78*smoothstep(.30,.72,mp.r)*(1.-t.z); }
 if(trod>0.){ vec3 v=normalize(uEye-vW); float bg=texture(uNoise,vW.xz*.09+.4).x; c*=mix(vec3(1.),mix(vec3(.80,.785,.76),vec3(.96,.955,.94),smoothstep(.3,.7,bg*.5+b.x*.5)),trod*(.35+.65*uWet)); c*=1.+trod*(clamp(dot(fd,normalize(uSun.xz+1e-4)),-.5,.5)*.75*(1.-slush)+grit*.30-.16*rim*uWet); vec3 ice=c*mix(vec3(.84,.825,.79),vec3(.56,.54,.50),smoothstep(.45,1.,slush)); vec3 m2=normalize(mix(g,n,.35)); float fr=.03+.75*pow(1.-max(dot(m2,v),0.),4.); ice+=skyBase(reflect(-v,m2))*fr*.55; c=mix(c,ice,slush); }
#ifdef LOTS
 if(lot.x+lot.y>.01){ float wheel=abs(abs(lot.z)-1.75); // tyres keep two strips a side clear, packed snow stays between them and at the edge
  float bare=lot.w*.62+.30*uWet-.55*uFresh, t1=smoothstep(1.45,.45,wheel+(a.x-.5)*.5+(b.x-.5)*.6), k=lot.x*clamp(bare+t1*.70-.20+(b.y-.5)*.8+(a.y-.5)*.6+(c4.x-.5)*.45*smoothstep(50.,10.,d),0.,1.); float p2=smoothstep(.50,.78,texture(uNoise,vW.xz*vec2(.053,.047)+.7).x*.6+b.x*.4+.10*uWet); k=max(k,lot.y*(1.-lot.x)*p2*(.34+.40*uWet)*(1.-uFresh));
  vec3 pack=c*mix(vec3(1.),mix(vec3(.74,.725,.70),vec3(.62,.60,.565),uWet),max(lot.x,lot.y*(.45+.7*b.x))*(1.-.8*uFresh)); float dn2=max(dot(g,uSun),0.); vec3 tar=mix(vec3(.115,.115,.12),vec3(.052,.054,.060),uWet)*(uSunCol*dn2*s+ambient(g)*.9)*(.85+.5*(c4.x-.5)); vec3 v3=normalize(uEye-vW); float fr2=.02+.60*pow(1.-max(dot(g,v3),0.),5.); tar+=skyBase(reflect(-v3,g))*fr2*uWet*.7; c=mix(pack,tar,smoothstep(.25,.75,k)*.94); }
#endif
 o=vec4(tone(fog(c,vW)),1.); }
//@map
uniform float uReal; uniform sampler2D uMap; uniform vec4 uMapR;
float gTrod; // how much people walk here
vec4 mapAt(vec2 p){ vec2 u=(p-uMapR.xy)*uMapR.zw; vec2 e=min(u,1.-u); float in_=smoothstep(0.,.02,min(e.x,e.y)); vec4 m=texture(uMap,u); gTrod=(1.-m.a)*in_; return vec4(m.rgb,in_); }
// frozen water and cleared roads under the snow colours
vec3 mapTint(vec3 c,vec4 m,float k,vec3 n){ float w=smoothstep(.35,.75,m.g)*m.a*k; c=mix(c,(uSkyLow*.30+uSunCol*.05)*vec3(.62,.80,.95)+c*.22,w*.75); float r=smoothstep(.25,.6,m.b)*m.a*k; return mix(c,vec3(.17,.165,.16)*(uSunCol*.5*max(dot(n,uSun),0.)+ambient(n)*.8),r*.72); }
//@far.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aN; uniform mat4 uVP; out vec3 vW; out vec4 vN; void main(){ vW=aP; vN=aN; gl_Position=uVP*vec4(aP,1.); }
//@far.f
#use common
#use map
in vec3 vW; in vec4 vN; out vec4 o; uniform sampler2D uNoise; uniform float uTreeY; uniform float uFresh;
void main(){ vec3 n0=normalize(vN.xyz); vec2 q=vW.xz; vec4 a=texture(uNoise,q*.0011), b=texture(uNoise,q*.0047), c4=texture(uNoise,q*.021), e4=texture(uNoise,vec2(q.x*.8-q.y*.6,q.x*.6+q.y*.8)*.0061), e5=texture(uNoise,vec2(q.x*.34+q.y*.94,-q.x*.94+q.y*.34)*.0197); float d=length(vW-uEye);
 vec3 n=normalize(n0+vec3((b.y-.5)*.55+(c4.y-.5)*.35,0.,(b.z-.5)*.55+(c4.z-.5)*.35));
 float nl=clamp(dot(n,uSun)*1.05+.05,0.,1.); 
 vec3 snow=vec3(.88,.92,.97)*(uSunCol*nl+ambient(n)*.62);
 float steep=1.-n.y; float rock=smoothstep(.40,.56,steep+(c4.x-.5)*.30+(b.x-.5)*.2); vec3 rk=mix(vec3(.14,.14,.16),vec3(.27,.25,.25),c4.x)*(uSunCol*nl*.8+ambient(n)*.8); 
 vec3 c=mix(snow,rk,rock*.86);
 float cr=e4.x*.45+e5.x*.55; // crowns: bright tops, dark gaps
 float f; if(uReal>.5){ vec4 mp=mapAt(q); float out_=smoothstep(1330.,1230.,vW.y+(b.x-.5)*160.)*smoothstep(.28,.40,b.x*.5+a.x*.5+.1); f=mix(out_*(1.-rock*.5),smoothstep(.20,.40,mp.r+(cr-.5)*.30),mp.a); c=mapTint(c,mp,1.,n); } else { float tl=uTreeY+(a.x-.5)*260.+(b.x-.5)*150.; f=smoothstep(40.,-60.,vW.y-tl)*smoothstep(.30,.48,b.x*.5+a.x*.5+.06)*(1.-rock*.7); }
 vec3 nt=normalize(n0*vec3(1.35,1.,1.35)+vec3((e4.y-.5)+(e5.y-.5)*1.1,.0,(e4.z-.5)+(e5.z-.5)*1.1)*1.5); float tl2=max(dot(nt,uSun),0.); float gap=smoothstep(.22,.62,cr);
 float lar=smoothstep(.56,.70,b.y*.6+a.z*.4+(e5.x-.5)*.25)*uReal; vec3 tr=mix(vec3(.0025,.0055,.0085),mix(vec3(.010,.0175,.0195),vec3(.034,.026,.021),lar*.75),gap)*(uSunCol*tl2*1.1+ambient(n)*(.18+.38*gap)); float frost=uReal>.5?mix(.02,.50,smoothstep(960.,1270.,vW.y)):.35; frost=clamp(frost+uFresh*.25,0.,1.); tr=mix(tr,vec3(.80,.85,.92)*(uSunCol*tl2+ambient(n)*.5),frost*smoothstep(.42,.80,cr+(b.x-.5)*.25)*.85);
 float nearF=uReal>.5?1.-smoothstep(450.,1250.,d):0.; c=mix(c,mix(tr,snow*(.13+.12*c4.x)+tr*.5,nearF*.93),f*.96);
 c=mix(c,c*.72+uHaze*.05,(1.-vN.w));
 o=vec4(tone(fog(c,vW)),1.); }
//@obj.v
layout(location=0) in vec3 aP; layout(location=1) in vec3 aN; layout(location=2) in vec4 aC; layout(location=3) in vec4 aI; layout(location=4) in vec4 aJ; uniform mat4 uVP; uniform float uTime; uniform float uWind; out vec3 vW; out vec3 vN; out vec4 vC; flat out vec4 vJ;
void main(){ float c=cos(aJ.x),s=sin(aJ.x); vec3 p=aP*aI.w; p.y*=aJ.w; float k=uWind*aP.y*aP.y*.0009; p.x+=k*sin(uTime*1.3+aI.x*.7+aP.y*.3); p.z+=k*cos(uTime*1.1+aI.z*.5)*.7; 
 vW=vec3(c*p.x+s*p.z,p.y,-s*p.x+c*p.z)+aI.xyz; vN=vec3(c*aN.x+s*aN.z,aN.y,-s*aN.x+c*aN.z); vC=aC; vJ=aJ; gl_Position=uVP*vec4(vW,1.); }
//@obj.f
#use common
#use snow
in vec3 vW; in vec3 vN; in vec4 vC; flat in vec4 vJ; out vec4 o; uniform float uSnowy; uniform float uBlob;
const vec3 PAINT[8]=vec3[8](vec3(.80,.81,.82),vec3(.20,.21,.23),vec3(.55,.57,.60),vec3(.93,.93,.92),vec3(.38,.40,.43),vec3(.16,.26,.44),vec3(.55,.12,.12),vec3(.12,.12,.13));
void main(){ if(uBlob>.5){ o=vec4(0.,0.,0.,vC.a*vC.a*(1.-vJ.z)*.72); return; } vec3 n=normalize(vN); vec3 v=normalize(uEye-vW); if(uSnowy<.5&&dot(n,v)<0.) n=-n; float s=shadow(vW,n); float nl=max(dot(n,uSun),0.); vec3 alb=vC.rgb*vC.rgb; float coat=0.; if(uSnowy>.5) alb*=.8+.45*vJ.y; else if(vC.a<.5){ coat=1.; if(vC.a<.1){ vec3 q=PAINT[int(vJ.z+.5)&7]; alb*=q*q; } }
 vec3 c; float sn=uSnowy>.5?vC.a:0.;
 float back=max(dot(-n,uSun),0.)*.25*uSnowy; c=alb*(uSunCol*(nl+back)*s+ambient(n)*.95*(uSnowy>.5?(.45+.55*sn):1.)); 
 float gl=pow(max(dot(n,normalize(uSun+v)),0.),40.)*(1.-uSnowy)*.25; c+=uSunCol*gl*s; if(coat>0.){ float f=1.-max(dot(n,v),0.); c+=skyBase(reflect(-v,n))*(.05+.55*f*f*f*f); }
 if(uSnowy>.5){ float q=texture(uNoise,vW.xz*.23+vW.y*.11).x; float a=smoothstep(.40,.75,sn*.9+(q-.5)*.55+vJ.z*.22)*smoothstep(-.05,.35,n.y+.25); vec3 w=snowLit(normalize(n+vec3(0.,.5,0.)),n,vW,s,.72+.28*sn,.0,0.); c=mix(c,w,a); }
 o=vec4(tone(fog(c,vW)),1.); }
//@objd.f
out vec4 o; void main(){ o=vec4(1.); }
//@skin.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aN; layout(location=2) in vec4 aB; layout(location=3) in vec4 aW; layout(location=4) in vec4 aM; uniform mat4 uVP; uniform mat4 uB[20]; uniform vec2 uBend; out vec3 vW; out vec3 vN; out vec3 vL; out vec3 vX; flat out float vM; out float vA;
void main(){ vec3 p=aP; int b0=int(aB.x+.5); if(b0==16||b0==17){ p.y-=.006; float z=p.z+.02; float k=b0==16?uBend.x:uBend.y; p.y+=k*(z*z-.18)*smoothstep(1.3,.0,abs(z)); }
 mat4 m=uB[b0]*aW.x; if(aW.x<.999) m+=uB[int(aB.y+.5)]*aW.y+uB[int(aB.z+.5)]*aW.z+uB[int(aB.w+.5)]*aW.w; vec4 w=m*vec4(p,1.); vW=w.xyz; vN=mat3(m)*aN.xyz; float ax=smoothstep(.19,.24,abs(aP.x))*step(-.14,(abs(aP.x)-.185)*.788+(aP.y-1.455)*.616); vX=mat3(m)*vec3(sign(aP.x)*.616*ax,mix(1.,-.788,ax),0.); vL=aP; vM=aM.x; vA=aM.y/255.; gl_Position=uVP*w; }
//@skin.f
#use common
in vec3 vW; in vec3 vN; in vec3 vL; in vec3 vX; flat in float vM; in float vA; out vec4 o; uniform vec4 uC[6]; uniform float uGhost; uniform vec3 uGhostC; uniform sampler2D uNoise;
void main(){ vec3 n=normalize(vN), v=normalize(uEye-vW); int m=int(vM+.5); vec3 a=vec3(.5); float gl=.10,ex=24.,fr=.04; vec3 c0=uC[0].rgb,c1=uC[1].rgb,c2=uC[2].rgb,c3=uC[3].rgb; vec4 nz=texture(uNoise,vL.xy*3.+vL.z*2.);
 if(m==0){ float ax=abs(vL.x); float yk=1.365+.03*ax; float arm=smoothstep(.19,.20,ax)*step(-.14,(ax-.185)*.788+(vL.y-1.455)*.616); float w=fwidth(vL.y)+.001; float t=smoothstep(yk-w,yk+w,vL.y); float al=(ax-.185)*.616+(1.455-vL.y)*.788; a=mix(c0,c1,t*max(1.-arm,1.-smoothstep(.10,.105,al))); float st=smoothstep(w,-w,abs(vL.y-yk)-.007); a=mix(a,c3,st*(1.-arm));
   float cu=smoothstep(.445,.45,al); a=mix(a,c1,arm*cu);  
   float zf=step(vL.z,-.02); float zp=smoothstep(.0052,.0042,ax)*zf; a=mix(a,vec3(.03),zp); float pk=smoothstep(.003,.0015,abs(abs(vL.x+ (1.02-vL.y)*.45*sign(vL.x))-.125+.0))*step(vL.y,1.05)*step(.955,vL.y)*zf; a=mix(a,vec3(.03),pk); gl=.07; ex=14.; }
 else if(m==2){ a=c2; float ax=abs(vL.x); float sd=smoothstep(.155,.165,ax+max(0.,.6-vL.y)*.03)*step(vL.y,.9); a=mix(a,c2*.55,sd); float kn=smoothstep(.006,.002,abs(abs(vL.y-.545)-.085)); a=mix(a,a*.6,kn*step(vL.z,.02)); gl=.05; ex=12.; }
 else if(m==3||m==4){ a=mix(vec3(.045,.05,.06),uC[4].rgb,m==4?.0:smoothstep(.055,.052,vL.y)*.0+.0); a=m==4?uC[4].rgb:mix(uC[4].rgb,vec3(.03),smoothstep(.06,.075,vL.y)*0.); gl=.5; ex=70.; }
 else if(m==5){ a=vec3(.62,.64,.68); gl=.9; ex=60.; } else if(m==6){ a=vec3(.03); } else if(m==7){ a=vec3(.035,.037,.045); gl=.10; ex=18.; }
 else if(m==8){ a=uC[5].rgb; float s=smoothstep(.003,.0,abs(vL.x)-.0-.016)*step(vL.z,.09)*step(1.72,vL.y); a=mix(a,c3,s); gl=.55; ex=80.; }
 else if(m==9){ vec3 r=reflect(-v,n); float t=smoothstep(-.2,.6,r.y); a=vec3(0.); vec3 k=mix(vec3(.10,.03,.05),vec3(.9,.42,.12),pow(1.-max(dot(n,v),0.),1.5)); vec3 c=skyBase(r)*(.35+.45*k)+k*.12; c=mix(c*.55,c,t); c+=uSunCol*pow(max(dot(r,uSun),0.),260.)*3.; o=vec4(tone(fog(c,vW)),1.); return; }
 else if(m==10){ a=vec3(.025); gl=.3; } else if(m==11){ a=vec3(.62,.40,.30); gl=.12; } else if(m==12){ a=c1*.8; gl=.03; }
 else if(m==13){ // top sheet: dark tip, slanted bars, plain dark plate under the boot, coloured tail with a pale edge line
   float z=vL.z,x=vL.x,ax=abs(x); float half_=z<-.55?mix(.0625,.052,smoothstep(-.83,-.55,z)):z<0.?mix(.052,.0375,smoothstep(-.55,-.05,z)):mix(.0375,.052,smoothstep(.05,.72,z)); float in_=half_-ax; float w=fwidth(x)+.0005;
   float sl=z+ax*1.1; a=mix(c1,c0,smoothstep(-.004,.004,sl+.52)); a=mix(a,c3,smoothstep(.003,-.003,abs(sl+.50)-.016)+smoothstep(.003,-.003,abs(sl+.445)-.007)); a=mix(a,vec3(.020,.022,.028),smoothstep(-.004,.004,z+ax*.8+.37)*smoothstep(.004,-.004,z-ax*.8-.33));
   a=mix(a,c3,smoothstep(.003,-.003,abs(z-ax*.8-.365)-.012)); a=mix(a,c1,smoothstep(-.004,.004,z-ax*1.4-.60)); a=mix(a,c3,smoothstep(.003,-.003,abs(z-ax*1.4-.585)-.006));
   float line=smoothstep(w,-w,abs(in_-.009)-.0014)*step(.05,abs(z)-.30); a=mix(a,c3,line*.8); a=mix(a,a*.45,smoothstep(.0045,.002,in_));
   float spine=smoothstep(w,-w,ax-.0016)*step(.40,abs(z)); a=mix(a,a*.6,spine); vec4 q=texture(uNoise,vL.xz*vec2(7.,3.)+c0.rg); vec4 q2=texture(uNoise,vL.xz*19.);
   float dust=smoothstep(.60,.76,q.x*.35+q2.x*.65+.10*smoothstep(.010,.0,in_)+.06*smoothstep(.5,.85,abs(z))); a=mix(a,vec3(.80,.84,.90),dust*.7); gl=.34*(1.-dust); ex=120.; n=normalize(n+vec3(q2.y-.5,0.,q2.z-.5)*.10*dust); }
 else if(m==14){ a=vec3(.05,.055,.07); a=mix(a,c0,step(-.55,vL.z)*step(vL.z,-.15)); gl=.6; ex=60.; } else if(m==15){ a=vec3(.7,.72,.75); gl=1.; ex=50.; } else if(m==16){ a=vec3(.05); gl=.3; } else if(m==17){ a=vec3(.06,.065,.075); gl=.4; ex=40.; }
 else if(m==18){ a=mix(vec3(.65,.67,.70),c0,step(-.55,vL.y)*step(vL.y,-.25)); gl=.8; ex=60.; } else if(m==19){ a=vec3(.04); gl=.2; }
 if(m==0||m==2||m==12){ float near=smoothstep(16.,5.,length(vW-uEye)); if(near>0.){ float ax=smoothstep(.19,.24,abs(vL.x))*step(-.14,(abs(vL.x)-.185)*.788+(vL.y-1.455)*.616); float al=mix(vL.y,(abs(vL.x)-.185)*.616+(1.455-vL.y)*.788,ax); float ar=vL.x*.8+vL.z; vec4 b=textureLod(uNoise,vec2(ar*1.3,al*1.3),2.5); float k=al*1.9+b.x*.30; vec2 q=vec2(ar*.45+b.y*.1,k); float e=.012; float g=(textureLod(uNoise,q+vec2(0.,e),2.2).y-textureLod(uNoise,q-vec2(0.,e),2.2).y)/(2.*e); float am=m==0?mix(.7,1.,ax):1.; if(m==2) am*=.7+.7*exp(-pow((vL.y-.5)/.12,2.))+.8*smoothstep(.32,.18,vL.y); n=normalize(n-normalize(vX)*g*.12*am*near); } }
 float fab=(m==0||m==2||m==12)?.86+.28*nz.x:1.; a*=fab;
 float s=shadow(vW,n); float nl=max(dot(n,uSun),0.); float wrap=clamp((dot(n,uSun)+.3)/1.3,0.,1.); vec3 amb=ambient(n)+vec3(.80,.86,.95)*(uSunCol*.20+uHaze*.10)*max(.0,.55-n.y*.6);
 vec3 c=a*(uSunCol*mix(nl,wrap,.25)*s+amb*vA); vec3 h=normalize(uSun+v); float F=fr+(1.-fr)*pow(1.-max(dot(n,v),0.),5.); c+=uSunCol*s*gl*pow(max(dot(n,h),0.),ex)*1.4*nl; c+=skyBase(reflect(-v,n))*F*gl*1.2*vA; c+=ambient(n)*pow(1.-max(dot(n,v),0.),3.)*.14*vA;
 if(uGhost>0.){ float rim=pow(1.-max(dot(n,v),0.),1.6); o=vec4(uGhostC*(.42+.34*max(n.y,0.)+.45*rim),uGhost*(.70+.30*rim)); return; }
 o=vec4(tone(fog(c,vW)),1.); }
//@track.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aT; layout(location=2) in vec4 aN; uniform mat4 uVP; out vec3 vW; out vec4 vT; out vec4 vN; void main(){ vW=aP; vT=aT; vN=aN; gl_Position=uVP*vec4(aP,1.); }
//@track.f
#use common
#use snow
in vec3 vW; in vec4 vT; in vec4 vN; out vec4 o;
// vT: metres across, half width, depth, brushed 0..1 ; vN: across direction x z, height of the pushed-out snow (sign: which side), metres along
float cutK=0., lump=1.;
/* height of the snow at u metres from the middle of the track */
float prof(float u){ float hw=vT.y, dp=vT.z, sd=vN.z<0.?-1.:1., rh=abs(vN.z), q=u*sd, t=(q+hw)/(2.*hw), w=.008/hw;
 float cut=smoothstep(-w,w,t)*clamp(1.-t,0.,1.); float flat_=smoothstep(-w*1.5,w*2.,t)*(1.-smoothstep(1.-w*2.,1.+w*1.5,t));
 float rw=.020+rh*1.9, z=(q-hw-rw*.75)/rw, y=(-q-hw-.012)/.014; return -dp*mix(flat_,cut,cutK)+rh*lump*(exp(-z*z)+cutK*.45*exp(-y*y)); }
void main(){ float u=vT.x, hw=vT.y, dp=vT.z, sk=vT.w, rh=abs(vN.z); vec3 ac=normalize(vec3(vN.x,0.,vN.y)); vec2 al=vec2(ac.z,-ac.x); vec3 v=uEye-vW; float d=length(v); v/=d; float px=fwidth(u);
 cutK=smoothstep(.009,.018,dp)*(1.-sk); vec4 n1=texture(uNoise,vW.xz*.9), n4=texture(uNoise,vW.xz*4.3), st=texture(uNoise,vec2(u*2.6,vN.w*.10)); lump=.35+1.3*smoothstep(.25,.75,n1.x*.45+n4.x*.55);
 // look into the groove: the far wall shows, the near one hides behind the rim
 float vu=clamp(dot(v,ac)/max(v.y,.12),-3.,3.); float h=prof(u); float u2=u+vu*h; h=prof(u2); u2=u+vu*h; h=prof(u2);
 float e=max(.0035,px*.6); float dh=(prof(u2+e)-prof(u2-e))/(2.*e); float edgeN=smoothstep(hw+.04+rh*3.4,hw+.01,abs(u2)), rim=smoothstep(.10,.6,clamp(h/max(rh,.002),0.,1.))*smoothstep(.0,.004,rh);
 vec2 cr=(n4.yz-.5)*(.30+.75*sk+1.1*rim)*smoothstep(26.,5.,d); float brush=(st.y-.5)*1.1*sk*smoothstep(22.,4.,d);
 vec3 n=normalize(vec3(-dh*ac.x+cr.x+brush*ac.x,1.,-dh*ac.z+cr.y+brush*ac.z));
 // the rim keeps the low sun out of the groove
 float su=dot(ac.xz,uSun.xz)/max(uSun.y,.06); float reach=clamp((dp+rh)*abs(su),0.,.22), dir=su<0.?-1.:1., bl=0.; for(int i=1;i<5;i++){ float q=reach*float(i)*.25; bl=max(bl,prof(u2+dir*q)-h-q/max(abs(su),.02)); } float self=1.-smoothstep(.0,mix(.0035,.009,sk)+px*.12,bl)*smoothstep(60.,20.,d);
 float s=shadow(vW,vec3(0.,1.,0.))*self; float in_=clamp(-h/max(dp,.004),0.,1.); float ao=1.-in_*(.62*dp/(dp+hw*.55)+.06)-.10*(.5-st.x)*sk;
 vec3 c=snowLit(n,n,vW,s,clamp(ao,0.,1.),clamp(.05*in_*(1.-sk)-.10*rim-.08*sk*(n4.x-.3),0.,1.),1.); c*=1.+(n4.x-.5)*.10*(rim+sk)+.05*sk*(1.-rim); // in the shade only the open sky lights the snow: grooves go darker, rims and brushed streaks lighter
 c*=1.+(1.-s)*(.10*rim-.22*in_*(1.-sk)-.10*in_*sk+.22*brush+.5*clamp(dh,-.4,.4)*sign(vN.z));
 float inside=smoothstep(1.06,.94,abs(u2)/hw); float crumbs=smoothstep(.12,.42,h/max(rh,.0015)*(.55+.9*n4.x))*smoothstep(.0015,.004,rh); float a=max(inside*mix(.82,1.,max(sk*(.80+.2*n1.x),cutK)),crumbs*edgeN);
 a*=smoothstep(130.,50.,d)*clamp(2.6*hw/(px+.0001),0.,1.);
 o=vec4(tone(fog(c,vW)),a); }
//@dye.f
#use common
in vec3 vW; in vec4 vT; in vec4 vN; out vec4 o; uniform sampler2D uNoise;
// dye sprayed on the snow. vT: metres across, half width, how strong, 0 blue 1 yellow; vN.w: metres along
void main(){ float d=length(uEye-vW), px=fwidth(vT.x); vec4 g=texture(uNoise,vW.xz*3.1), q=texture(uNoise,vW.xz*.55);
 if(vT.w>1.5){ // ice: the snow is scraped off, grey and hard, and the light slides over it. vT.x: 0 in the middle, 1 at the rim
  vec4 f=texture(uNoise,vW.xz*.16); float r=vT.x+(f.x-.5)*.30+(q.x-.5)*.22+(g.x-.5)*.10, a=smoothstep(1.02,.80,r); if(a<.01) discard; float s=shadow(vW,vec3(0.,1.,0.)); vec3 n=normalize(vec3((g.x-.5)*.10+(q.y-.5)*.14,1.,(g.y-.5)*.10+(q.z-.5)*.14)), v=normalize(uEye-vW); float fr=pow(1.-max(dot(n,v),0.),3.);
  vec4 k=texture(uNoise,vW.xz*vec2(.9,.11)+.3), k2=texture(uNoise,vW.xz*.34+.7); float vein=smoothstep(.035,.0,abs(k2.y-.5))*.5+smoothstep(.62,.80,k.x)*.30; /* clear blue ice with pale cracks and scratches, so that it can't be taken for a shadow */ vec3 b=mix(mix(vec3(.115,.195,.255),vec3(.285,.405,.475),smoothstep(.25,.75,q.w*.6+f.z*.5)),vec3(.70,.79,.84),vein)*.92*(uSunCol*max(uSun.y,0.)*s*1.05+ambient(n)*.95); b=mix(b,ambient(vec3(0.,1.,0.))*vec3(.92,1.,1.05),.05+.32*fr); float h=max(dot(n,normalize(uSun+v)),0.); b+=uSunCol*(pow(h,120.)*2.2+pow(h,14.)*.10)*s*(1.-uCloud); o=vec4(tone(fog(b,vW)),a*(.84+.14*q.w)); return; } float hw=vT.y*(.82+.36*q.x); float e=smoothstep(hw+.03+px,hw-.035-px,abs(vT.x)); float a=e*(.62+.5*(g.x-.35))*vT.z; a=clamp(a,0.,.9);
 float s=shadow(vW,vec3(0.,1.,0.)); vec3 c=mix(vec3(.03,.20,.62),vec3(.98,.66,.03),vT.w)*(uSunCol*max(uSun.y,.0)*s*1.15+ambient(vec3(0.,1.,0.))*1.05); o=vec4(tone(fog(c,vW)),a); }
//@part.v
#use common
layout(location=0) in vec2 aP; layout(location=1) in vec4 aI; layout(location=2) in vec4 aJ; uniform mat4 uVP; uniform vec3 uCR; uniform vec3 uCU; out vec2 vP; out vec4 vJ; out vec3 vW; flat out float vS; void main(){ vP=aP; vJ=aJ; if(aJ.y>3.5){ vec2 l=normalize(uSun.xz); vW=aI.xyz+vec3(l.x*aP.y*2.2-l.y*aP.x,0.,l.y*aP.y*2.2+l.x*aP.x)*aI.w; vS=shadow(aI.xyz,vec3(0.,1.,0.))*(1.-uCloud)*clamp(uSunCol.g,0.,1.); gl_Position=uVP*vec4(vW,1.); return; } float c=cos(aJ.w),s=sin(aJ.w); vec2 q=vec2(aP.x,aP.y*(1.+aJ.z)); q=vec2(c*q.x-s*q.y,s*q.x+c*q.y); vec3 w=aI.xyz+(uCR*q.x+uCU*q.y)*aI.w; vW=w; vS=aJ.y<.5&&uCloud>.8?1.:shadow(aI.xyz,vec3(0.,1.,0.)); gl_Position=uVP*vec4(w,1.); }
//@part.f
#use common
in vec2 vP; in vec4 vJ; in vec3 vW; flat in float vS; out vec4 o; uniform sampler2D uNoise; uniform vec3 uCR; uniform vec3 uCU;
// vJ: how solid, kind (0 grain, 1 powder, 2 lump), stretch, turn
void main(){ float r=length(vP); if(r>1.) discard; vec3 v=normalize(vW-uEye); float a; float f=pow(max(dot(v,uSun),0.),3.)*(1.-uCloud); vec3 c;
 if(vJ.y>3.5){ float q=texture(uNoise,vP*.16+vJ.w).w; a=vJ.x*vS*(1.-r*r)*smoothstep(.40,.72,q)*1.6; c=ambient(vec3(0.,1.,0.))*.58+uSunCol*.16; c=mix(c,vec3(dot(c,vec3(.3,.5,.2))),.4); } // the shadow of the spray on the snow
 else if(vJ.y>2.5){ // a handful of grains: single bright specks over a thin veil, lighter towards the sun
  vec2 q=vP*.12+vec2(vJ.w*.7,vJ.w*1.3); vec4 g=texture(uNoise,q), k=texture(uNoise,vP*.07+vJ.w); float veil=(1.-r*r)*smoothstep(.25,.75,k.x+.25*(1.-r)); float body=smoothstep(.12,.70,(1.-r)*1.1+(k.y-.5)*2.6+(k.x-.5)*1.4); float sp=smoothstep(.62,.86,g.w)*body; a=vJ.x*clamp(veil*body*.34+sp*(.25+.75*veil),0.,1.);
  // each speck is bright on the side of the sun and grey on the other: that makes white grains show on white snow
  vec3 sp3=normalize(uSun-v*dot(uSun,v)+1e-4); vec2 s2=vec2(dot(sp3,uCR),dot(sp3,uCU)); float br=vS*clamp(uSunCol.g*.8-.25,0.,1.)*(1.-.8*uCloud); float dk=smoothstep(.58,.80,texture(uNoise,q+s2*.010).w)*body*(1.-sp)*br; a=max(a,vJ.x*dk*(.50+.50*veil)*1.6);
  c=vec3(.95,.96,.98)*(uSunCol*mix(mix(.85,.40,br)+.18*dot(s2,vP)+.45*f+.85*sp,.10,dk)*vS+ambient(vec3(0.,1.,0.))*mix(mix(mix(.88,.66,br),1.02,sp),.44,dk)); c=mix(c,vec3(dot(c,vec3(.3,.5,.2)))*vec3(.98,1.,1.03),max(.7*br,.6*clamp(uSunCol.g-.4,0.,1.))); }
 else if(vJ.y>1.5){ vec4 q=texture(uNoise,vP*.16+vJ.w*.37); float r2=r+(q.x-.5)*.75; if(r2>.86) discard; vec3 n=normalize(uCR*(vP.x+(q.y-.5)*1.5)+uCU*(vP.y+(q.z-.5)*1.5)-v*sqrt(max(.05,1.-r*r))); float nl=max(dot(n,uSun),0.); c=vec3(.90,.93,.96)*(uSunCol*(nl*.92+.16)*vS+ambient(n)*(.50+.22*n.y)); a=vJ.x*smoothstep(.86,.70,r2); }
 else { if(vJ.y<.5) a=smoothstep(1.,.15,r)*vJ.x; else { vec4 q=texture(uNoise,vP*.10+vJ.w), g=texture(uNoise,vP*.33+vJ.w*1.7); float d=(1.-r*r)*(.55+.9*q.x)-(.55-q.y)*.9-(.5-g.x)*.7; a=smoothstep(.18,.95,d)*vJ.x*(.75+.5*smoothstep(.55,.75,g.y)); }
  c=vec3(.93,.95,.98)*(uSunCol*(.72+.5*f)*vS+ambient(vec3(0.,1.,0.))*.78); if(vJ.y<.5) c*=mix(1.12,1.22,uCloud); }
 o=vec4(tone(fog(c,vW)),a); }
//@post.f
in vec2 vP; out vec4 o; uniform sampler2D uTex; uniform vec2 uPx; uniform float uBlur; uniform float uVig; uniform vec2 uC; uniform float uDim; uniform float uSoft;
void main(){ vec2 u=vP*.5+.5; vec3 c; if(uSoft>0.){ c=vec3(0.); float w=0.; for(int i=0;i<16;i++){ float a=float(i)*2.39996,r=sqrt(float(i)+.5)*uSoft; vec2 q=vec2(cos(a),sin(a))*r*uPx; c+=texture(uTex,u+q).rgb; w+=1.; } c/=w; } else c=texture(uTex,u).rgb;
 if(uBlur>.001){ vec2 d=(u-uC); float r=dot(d,d); vec3 s=vec3(0.); float k=uBlur*smoothstep(.03,.35,r), j=fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715)))); for(int i=0;i<7;i++) s+=texture(uTex,u-d*k*(float(i)+j)*.143).rgb; c=mix(c,s/7.,smoothstep(.02,.12,r)); }
 vec2 q=vP*.72; c*=1.-uVig*smoothstep(.35,1.25,dot(q,q)); o=vec4(c*uDim,1.); }
//@ui.v
layout(location=0) in vec4 aP; layout(location=1) in vec4 aC; layout(location=2) in vec4 aQ; uniform vec2 uScr; out vec2 vU; out vec4 vC; out vec4 vQ; void main(){ vU=aP.zw; vC=aC; vQ=aQ; gl_Position=vec4(aP.x/uScr.x*2.-1.,1.-aP.y/uScr.y*2.,0.,1.); }
//@ui.f
in vec2 vU; in vec4 vC; in vec4 vQ; out vec4 o; uniform sampler2D uFont; // vQ: x mode, y/z half size or font spread, w radius
void main(){ float a; if(vQ.x<.5){ float d=(texture(uFont,vU).r*255.-128.)/127.*vQ.y; a=clamp(d+.5,0.,1.); } else if(vQ.x<1.5){ vec2 q=abs(vU)-vQ.yz+vQ.w; float d=length(max(q,0.))+min(max(q.x,q.y),0.)-vQ.w; a=clamp(.5-d,0.,1.); } else if(vQ.x<2.5){ vec2 q=abs(vU)-vQ.yz+vQ.w; float d=length(max(q,0.))+min(max(q.x,q.y),0.)-vQ.w; float t=(vQ.x-2.)*40.; a=clamp(.5-d,0.,1.)*clamp(d+t+.5,0.,1.); } else { a=clamp((1.-abs(vU.x))*vQ.y+.0,0.,1.); }
 o=vec4(vC.rgb,vC.a*a); }

//@treelit
uniform vec2 uTreeSnow; // snow on the boughs in the valley and at the tops
float snowAt(float y){ return mix(uTreeSnow.x,uTreeSnow.y,clamp((y-760.)/420.,0.,1.)); }
// k: needle light and dark, g: how easily snow stays, n: rough direction the bough faces, ao: open sky, dn: how deep in the forest and how low on the tree
vec3 treeLit(float k,float g,vec3 n,float ao,float sn,float dn,float tint,float s,vec3 p){
 vec3 v=normalize(uEye-p); float ts=snowAt(p.y), up=clamp(n.y*.9+.35,0.,1.); float a=smoothstep(.98-ts,1.36-ts,(g*.80+.20*k)*(.42+.80*sn)*(.65+.5*up)*(.70+.40*ao))*smoothstep(.0,.2,ts); a=max(a,.22*ts*k*up); 
 vec3 alb=mix(vec3(.006,.012,.009),vec3(.066,.094,.050),k*k)*(.75+.5*tint); alb=mix(alb,alb*vec3(1.25,1.02,.62),fract(tint*7.3)*.35);
 float nl=clamp(dot(n,uSun)*.85+.15,0.,1.); float thr=pow(max(dot(-v,uSun),0.),4.)*.55*k; float occ=ao*(1.-.72*dn);
 vec3 amb=ambient(n); vec3 c=alb*(uSunCol*(nl+thr)*1.35*s+amb*occ*1.1);
 vec3 w=vec3(.88,.91,.95)*(.70+.30*g)*(uSunCol*clamp(dot(normalize(n+vec3(0.,.45,0.)),uSun)*.92+.08,0.,1.)*s+amb*(.30+.40*occ));
 return mix(c,w,a); }
//@tree.v
layout(location=0) in vec3 aP; layout(location=1) in vec3 aN; layout(location=2) in vec4 aC; layout(location=3) in vec4 aI; layout(location=4) in vec4 aJ; uniform mat4 uVP; uniform float uTime; uniform float uWind; out vec3 vW; out vec3 vN; out vec4 vC; out float vH; flat out vec4 vJ;
void main(){ float c=cos(aJ.x),s=sin(aJ.x); vec3 p=aP*aI.w; p.y*=aJ.w; float k=uWind*aP.y*aP.y*.0009; p.x+=k*sin(uTime*1.3+aI.x*.7+aP.y*.3); p.z+=k*cos(uTime*1.1+aI.z*.5)*.7;
 vW=vec3(c*p.x+s*p.z,p.y,-s*p.x+c*p.z)+aI.xyz; vN=vec3(c*aN.x+s*aN.z,aN.y,-s*aN.x+c*aN.z); vC=aC; vH=aP.y/9.2; vJ=aJ; gl_Position=uVP*vec4(vW,1.); }
//@tree.f
#use common
#use treelit
in vec3 vW; in vec3 vN; in vec4 vC; in float vH; flat in vec4 vJ; out vec4 o; uniform sampler2D uB;
void main(){ vec4 t=texture(uB,vC.xy); float ts=snowAt(vW.y); float a=max(t.a,smoothstep(1.05-ts,1.25-ts,t.g*(.5+.75*vC.a))*.9); float lod=max(length(dFdx(vC.xy)),length(dFdy(vC.xy)))*1024.; a*=1.+clamp(log2(max(lod,1.)),0.,4.)*.20; a=clamp((a-.42)/max(fwidth(a),.08)+.5,0.,1.); if(a<.12) discard;
 float bark=step(.75,vC.x)*step(.5,vC.y); vec3 n=normalize(vN); vec3 v=normalize(uEye-vW); n=normalize(n+(t.r-.5)*.5*vec3(v.x,.6,v.z)); float dn=floor(vJ.y)/15.*(1.-smoothstep(.35,.95,vH));
 float s=shadow(vW+uSun*1.1,n); vec3 c;
 if(bark>.5){ // scaly grey-brown bark, with snow blown onto the weather side and up around the foot
  vec3 d=normalize(vN); float hy=vH*9.2, an=atan(d.z,d.x); vec2 q=vec2(an*6.,hy*9.+vJ.x*7.); q.x+=.9*sin(q.y*.53+vJ.x)+.5*sin(q.y*1.31); q.y+=.8*sin(q.x*.71+vJ.x*3.); float sc=clamp(.55+.35*sin(q.x)*sin(q.y)+.30*sin(q.x*2.3+q.y*1.7)+.5*(t.r-.6),0.,1.);
  float pat=sin(hy*2.1+vJ.x*5.)+.7*sin(hy*5.3+an*2.+vJ.x)+.5*sin(hy*11.7-an*3.); float sn=smoothstep(.93,1.03,sin(an-vJ.x*.3-1.9)*.5+.5+.17*pat-.22*sc)*ts; sn=max(sn,smoothstep(.42+.3*sc,.08,hy)*.9); sn=min(sn,1.);
  c=mix(mix(vec3(.050,.040,.034),vec3(.235,.195,.165),sc),vec3(.86,.89,.94),sn)*(uSunCol*max(dot(n,uSun)*.85+.15,0.)*s+ambient(n)*(.55+.45*vC.z)*(1.-.35*dn)); } else c=treeLit(t.r,t.g,n,vC.z,vC.a+vJ.z*.4,dn,fract(vJ.y),s,vW);
 o=vec4(tone(fog(c,vW)),a); }
//@treebake.v
layout(location=0) in vec3 aP; layout(location=1) in vec3 aN; layout(location=2) in vec4 aC; uniform float uA; uniform vec2 uAt; uniform vec4 uBox; out vec3 vN; out vec4 vC;
void main(){ float c=cos(uA),s=sin(uA); vec3 q=vec3(c*aP.x+s*aP.z,aP.y,-s*aP.x+c*aP.z)*uBox.w+vec3(uAt.x,0.,uAt.y); vN=vec3(c*aN.x+s*aN.z,aN.y,-s*aN.x+c*aN.z); vC=aC; gl_Position=vec4(q.x/uBox.x,(q.y-uBox.y)/uBox.z*2.-1.,-q.z/12.,1.); }
//@treebake.f
in vec3 vN; in vec4 vC; out vec4 o; uniform sampler2D uB; uniform float uPass;
void main(){ vec4 t=texture(uB,vC.xy); if(max(t.a,step(.55,t.g)*.9)<.42) discard; float bark=step(.75,vC.x)*step(.5,vC.y); vec3 n=normalize(vN); n=normalize(n+vec3(0.,.3,.5)*(t.r-.5));
 o=uPass<.5?vec4(mix(t.r,.42,bark),t.g*(1.-bark),vC.z,1.):vec4(n*.5+.5,vC.a*(1.-bark)); }
//@flat.v
layout(location=0) in vec3 aP; layout(location=3) in vec4 aI; layout(location=4) in vec4 aJ; uniform mat4 uVP; uniform vec3 uEye; uniform vec4 uBox; out vec3 vW; out vec2 vT; out float vH; flat out vec4 vJ; flat out vec3 vR; flat out vec3 vF;
void main(){ vec3 f=vec3(uEye.x-aI.x,0.,uEye.z-aI.z); f=normalize(f+vec3(1e-4,0.,0.)); vec3 r=vec3(f.z,0.,-f.x); float an=atan(f.x,f.z)-aJ.x; // the side of the tree that faces the viewer
 float k=mod(floor(-an/6.2831853*8.+.5),8.); vH=aP.y; float kd=floor(aJ.z*.25+.5); float y=(uBox.y+aP.y*uBox.z)*aI.w*aJ.w; vW=aI.xyz+r*(aP.x*uBox.x*aI.w)+vec3(0.,y,0.); vT=vec2((k+.5+aP.x*.496)/8.,(kd+.004+aP.y*.992)/4.); vJ=aJ; vJ.z-=kd*4.; vR=r; vF=f; gl_Position=uVP*vec4(vW,1.); }
//@flat.f
#use common
#use treelit
in vec3 vW; in vec2 vT; in float vH; flat in vec4 vJ; flat in vec3 vR; flat in vec3 vF; out vec4 o; uniform sampler2D uB; uniform sampler2D uBN;
void main(){ vec4 t=texture(uB,vT); float lod=max(length(dFdx(vT)),length(dFdy(vT)))*2048.; float a=t.a*(1.+clamp(log2(max(lod,1.)),0.,5.)*.22); a*=step(vH,.955)*step(.012,vH); a=clamp((a-.42)/max(fwidth(a),.10)+.5,0.,1.); if(a<.12) discard;
 vec4 q4=texture(uBN,vT); vec3 q=q4.xyz*2.-1.; vec3 n=normalize(vR*q.x+vec3(0.,q.y,0.)+vF*q.z); float dn=floor(vJ.y)/15.*(1.-smoothstep(.35,.95,vH));
 float s=mix(1.,.25,dn); vec2 e=abs((uShM1*vec4(vW+uSun*1.6,1.)).xy); float m=max(e.x,e.y); if(uShOn>.5&&m<1.) s=min(s,mix(shadow(vW+uSun*1.6,n),1.,smoothstep(.7,1.,m)));
 vec3 c=treeLit(t.r,t.g,n,t.b,q4.a+vJ.z*.4,dn,fract(vJ.y),s,vW); o=vec4(tone(fog(c,vW)),a); }

//@house.v
layout(location=0) in vec3 aP; layout(location=1) in vec4 aN; layout(location=2) in vec4 aC; layout(location=3) in vec2 aU; uniform mat4 uVP; uniform vec3 uEye; out vec3 vW; out vec4 vN; out vec4 vC; out vec2 vU; void main(){ vW=aP; vN=aN; vC=aC; vU=aU; gl_Position=uVP*vec4(aP,1.); int mt=int(aC.a*255./16.+.5); if(mt==4||mt==6){ vec4 q=uVP*vec4(mix(aP,uEye,mt==6?.0025:.0008),1.); gl_Position.z=q.z/q.w*gl_Position.w; } }
//@house.f
#use common
in vec3 vW; in vec4 vN; in vec4 vC; in vec2 vU; out vec4 o; uniform sampler2D uNoise; uniform sampler2D uFont; uniform float uNight; uniform float uCut; uniform float uFresh;
float hash(vec2 p){ return fract(sin(dot(p,vec2(41.3,289.1)))*45758.5); }
vec3 glassy(vec3 n,vec3 v,vec2 cell,float lit){ vec3 r=reflect(-v,n); r.y=abs(r.y)*.8+.05; float F=.10+.90*pow(1.-max(dot(n,v),0.),4.); vec3 c=skyBase(normalize(r))*F*.9+vec3(.012,.016,.022)*(.6+hash(cell)); c+=uSunCol*pow(max(dot(normalize(r),uSun),0.),180.)*1.5; return c+vec3(1.,.60,.24)*lit; }
void main(){ float cov=1.; int t=int(vC.a*255./16.+.5); vec3 n=normalize(vN.xyz), v=normalize(uEye-vW); vec3 a=vC.rgb*vC.rgb; vec4 nz=texture(uNoise,vW.xz*.09+vW.y*.05); float d=length(uEye-vW); float sn=vN.w, gl=.05; float st=t==1?floor((vU.x+32.)/64.):0.; vec2 U_=vec2(vU.x-64.*st,vU.y); vec2 fw=fwidth(U_); vec2 f=fract(U_), id=floor(U_); bool shut=mod(st,2.)>.5, board=mod(floor(st*.5),2.)>.5, pair=mod(floor(st*.25),2.)>.5, framed=st>7.5; vec3 win=vec3(-1.); float wm=0.; float lit=step(.52,hash(id+floor(vC.rg*40.)))*clamp(uNight*1.8,0.,1.)*(1.7+2.2*hash(id.yx));
 if(t==6){ float q=(texture(uFont,vU).r*255.-128.)/127.; float w=fwidth(q); float k=clamp(q/max(w,.02)+.5,0.,1.); k=mix(k,k*.8,clamp(w-.7,0.,1.)); if(k<uCut) discard; cov=uCut<.4?k:1.; }
 if(pair){ f.x=fract(f.x*2.); fw.x*=2.; id.x=floor(U_.x*2.); }
 if(t==1||t==2||t==7){ if(board&&!framed){ float q=U_.y*15.; float w=fwidth(q); a*=mix(.82,(.55+.45*smoothstep(0.,.14,fract(q)))*(.80+.4*hash(vec2(floor(q),floor(U_.x*.6+hash(vec2(floor(q),4.))*5.)))),smoothstep(.7,.2,w)); }
   if(framed&&id.y>.5){ vec2 g=min(fract(U_*vec2(1.,1.)),1.-fract(U_)); float dg=abs(fract(U_.x)*1.-(mod(floor(U_.x)+floor(U_.y),2.)<.5?fract(U_.y):1.-fract(U_.y)))*.8; if(board){ float w4=mod(id.x,3.); dg=9.; g.x=w4<.5?fract(U_.x):w4>1.5?1.-fract(U_.x):9.; } float bm=max(max(1.-smoothstep(.045,.045+fw.x,g.x),1.-smoothstep(.05,.05+fw.y,g.y)),(1.-smoothstep(.035,.035+fw.x,dg))*step(fract(U_.y),.29)); a=mix(a,vec3(.045,.026,.017),bm); }
   if(shut&&!pair&&id.y>=0.){ float sx=abs(f.x-.5); float sh=smoothstep(.235,.235+fw.x,sx)*(1.-smoothstep(.36,.36+fw.x,sx))*smoothstep(.28-fw.y,.28,f.y)*(1.-smoothstep(.80,.80+fw.y,f.y)); a=mix(a,vec3(.075,.035,.02)*(.7+.5*step(.5,fract(f.y*22.))),sh); }
   float px=t==2?.10:.27, y0=t==2?.24:.30, y1=t==2?.78:.80; vec2 e=max(fw,vec2(.002)); float ix=smoothstep(px-e.x,px+e.x,f.x)*(1.-smoothstep(1.-px-e.x,1.-px+e.x,f.x)); float iy=smoothstep(y0-e.y,y0+e.y,f.y)*(1.-smoothstep(y1-e.y,y1+e.y,f.y)); wm=ix*iy*step(.0,id.y);
   float fr=max(smoothstep(.035+e.x,.0,abs(f.x-.5)),max(smoothstep(.05+e.x,.02,abs(f.x-px-.03)),smoothstep(.05+e.x,.02,abs(f.x-1.+px+.03)))); fr=max(fr,smoothstep(.05+e.y,.02,min(abs(f.y-y0-.03),abs(f.y-y1+.03)))); win=mix(glassy(n,v,id,lit),vec3(.80,.80,.78)*(ambient(n)*.8+uSunCol*max(dot(n,uSun),0.)*.6),fr*smoothstep(.35,.05,max(e.x,e.y)));
   if(t==2){ float bal=step(.02,f.y)*(1.-smoothstep(.16,.16+e.y,f.y)); a=mix(a,a*mix(vec3(.72,.80,.86),vec3(.92,.74,.55),step(.5,hash(floor(vC.rg*40.)))),bal*.8); }
   if(t==7){ float bal=1.-smoothstep(.13,.13+e.y,f.y); a=mix(a,vec3(.16,.085,.045),bal*step(1.,id.y)); }
   if(id.y<0.){ a*=.82; } a*=.90+.2*nz.x; }
 if(t==5){ float q=vU.y*6.; float l=smoothstep(.0,.12,fract(q))*(1.-smoothstep(.90,1.,fract(q))); a*=mix(1.,.55+.45*l,smoothstep(.6,.1,fwidth(q)))*(.82+.36*hash(vec2(floor(q),3.))); }
 if(t==10){ float k=vU.x*7.; float L=hash(vec2(floor(k),7.)); L*=L; float x=abs(fract(k)-.5)*2.; if((1.-vU.y)>L*(1.-x)+.04||fw.x*7.>.9) discard; gl=.6; }
 if(t==9){ float q=vU.x/1.25; float w=fwidth(q); float l=smoothstep(.0,.018+w,abs(fract(q)-.5)*2.>.5?1.-abs(fract(q)-.5)*2.:1.); float rb=.5+.5*sin(vU.x*31.4); a*=mix(1.,.62+.38*l,smoothstep(.5,.05,w)); a*=mix(1.,.92+.10*rb,smoothstep(.05,.01,fw.x)); float st=texture(uNoise,vec2(vU.x*.35,vU.y*.05)).x; a*=.80+.34*smoothstep(.25,.65,st); a*=.90+.2*hash(vec2(floor(q),floor(vU.y/2.4))); gl=.25; }
 if(t==11){ float q=vU.y*8.5; float w=fwidth(q); float l=smoothstep(.0,.16+w,fract(q))*(1.-smoothstep(.93-w,1.,fract(q))); float k=hash(vec2(floor(q),floor(vU.x/3.1+hash(vec2(floor(q),1.))*3.))); float g=texture(uNoise,vec2(vU.x*.05,floor(q)*.137)).x; vec3 grey=vec3(dot(a,vec3(.33)))*vec3(1.02,1.,.97); a=mix(a,grey,.25+.6*g)*(.70+.50*k)*(.86+.28*texture(uNoise,vec2(vU.x*.7,q*.11)).x); a*=mix(.80,.22+.78*l,smoothstep(.9,.25,w)); }
 if(t==12){ float q=vU.x/.55; float w=fwidth(q); float l=abs(fract(q)-.5)*2.; a*=mix(1.,1.-.45*smoothstep(1.-.10-w,1.,l),smoothstep(.6,.1,w))*(.90+.2*hash(vec2(floor(q),2.))); gl=.3; }
 if(t==14){ float q=vU.x/.18; float w=fwidth(q); a*=mix(.94,.80+.26*sin(q*6.283),smoothstep(.55,.15,w)); a*=.92+.16*texture(uNoise,vec2(vU.x*.3,vU.y*.04)).x; }
 if(t==15){ vec2 q=vU/vec2(.92,.46); q.x+=.5*mod(floor(q.y),2.); vec2 w=fwidth(q); vec2 e=min(fract(q),1.-fract(q))*vec2(.92,.46); float l=smoothstep(.0,.012,min(e.x,e.y)); a*=mix(1.,.72+.28*l,smoothstep(.5,.1,max(w.x,w.y)))*(.88+.2*hash(floor(q)))*(.9+.2*texture(uNoise,vU*.9).x); }
 if(t==0&&sn<.5){ a*=.86+.26*nz.x; }
 if(t==8){ vec2 q=vU*vec2(1.9,3.1); float ro=floor(q.y); q.x+=.5*mod(ro,2.)+.35*hash(vec2(ro,3.)); q+=(texture(uNoise,vU*.31).xy-.5)*.30; vec2 g=min(fract(q),1.-fract(q)); float w=max(fwidth(q.x),fwidth(q.y)); float l=smoothstep(.02,.11+w,min(g.x,g.y*.8)); float hh=hash(floor(q)); a*=mix(.80,(.42+.58*l)*(.62+.55*hh)*(.85+.3*texture(uNoise,vU*1.3).x),smoothstep(.9,.25,w)); a=mix(a,a*vec3(1.10,1.,.86),step(.6,fract(hh*7.))); }
 float s=shadow(vW,n); float nl=max(dot(n,uSun),0.);
 if(t==3){ float row=vU.y*2.8; a*=.75+.35*smoothstep(.0,.5,fract(row))*smoothstep(.7,.2,fwidth(row))+.15*nz.x; float q=texture(uNoise,vU*.035+vC.rg*3.).x*.65+texture(uNoise,vU*.13).x*.35; float cov=clamp(sn+uFresh*.4+smoothstep(900.,1150.,vW.y)*.4,0.,1.); q=mix(q,texture(uNoise,vU*vec2(.011,.017)+vC.rg*5.).x,.55); sn=smoothstep(.98-cov,1.22-cov,q+.16); }
 vec3 up=normalize(n+vec3(0.,.3,0.)); vec3 am=ambient(n); am=mix(am,vec3(dot(am,vec3(.33))),.38); vec3 c=a*(uSunCol*nl*s+am*.95+uSunCol*.13*max(.6-n.y,0.)); // light thrown back by the snow all around
 if(gl>.1) c+=uSunCol*s*gl*pow(max(dot(n,normalize(uSun+v)),0.),50.);
 float lamp0=t==6?sn:t==0&&vU.y>900.?1.:0.; if(lamp0>0.){ sn=0.; c+=a*lamp0*(.10+1.5*clamp(uNight*1.4,0.,1.)); }
 if(t==3||sn>.01){ vec3 w=vec3(.88,.92,.96)*(uSunCol*clamp(dot(up,uSun)*.95+.05,0.,1.)*s+ambient(n)*.66); c=mix(c,w,sn); }
 if(t==4){ vec2 e=max(fw,vec2(.002)); float fr=max(1.-smoothstep(.03,.03+e.x,min(f.x,1.-f.x)),1.-smoothstep(.02,.02+e.y,min(f.y,1.-f.y))); c=mix(glassy(n,v,id,lit*.8),a*(uSunCol*nl*s+ambient(n)),fr*smoothstep(.4,.05,max(e.x,e.y))*.8); }
 if(t==13){ // glass with a room behind it: look along the view into a box 4.2 m wide, 3 m high and 5.5 m deep
   vec3 T=normalize(cross(vec3(0.,1.,0.),n)), B=cross(n,T); vec3 r=vec3(dot(-v,T),dot(-v,B),max(dot(v,n),.02)); vec3 rs=vec3(4.2,3.,5.5); vec2 q=vU/rs.xy; vec2 rm=floor(q); vec3 p0=vec3(fract(q)*rs.xy,0.); vec3 tt=(step(vec3(0.),r)*rs-p0)/(r+vec3(1e-5)); float k=min(min(tt.x,tt.y),tt.z); vec3 h=p0+r*k; float hs=hash(rm+3.); vec3 w=vec3(.34,.20,.11)*(.7+.6*hs); if(k==tt.y) w=r.y>0.?vec3(.30,.18,.10):vec3(.13,.11,.10); else if(k==tt.z) w=mix(vec3(.42,.36,.28),vec3(.20,.12,.08),step(.45,hash(rm+7.)))*(.7+.5*step(.38,fract(h.x/1.05+hs))*step(h.y,2.1)); w*=.35+.65*smoothstep(5.5,0.,h.z)*(1.-.5*uNight);
   float lamp=k==tt.y&&r.y>0.?smoothstep(.16,.10,abs(fract(h.x/1.4)-.5)*1.4)*step(.25,fract(h.z/1.5)):0.; float on=.22+uNight*.9; vec3 in_=w*(ambient(vec3(0.,1.,0.))*.20+vec3(1.,.72,.42)*on)+vec3(1.,.78,.48)*lamp*(.5+uNight); vec3 rf=reflect(-v,n); float F=.05+.95*pow(1.-max(dot(n,v),0.),4.); float tr=smoothstep(-.02,.10,rf.y+.05*texture(uNoise,rf.xz*1.7).x); vec3 sky=mix(vec3(.05,.065,.06)*(.4+uSunCol.x*.3),skyBase(normalize(vec3(rf.x,abs(rf.y)*.8+.04,rf.z))),tr); float dim=step(vC.b,.09); in_*=1.-dim*.80*(1.-uNight); F*=1.-.45*dim; c=in_*(1.-F)*.8+sky*F*1.1+uSunCol*pow(max(dot(rf,uSun),0.),260.)*1.2; }
 if(wm>0.) c=mix(c,win*mix(1.,.45+.55*s,.5),wm);
 o=vec4(tone(fog(c,vW)),cov); }
//@pos.v
layout(location=0) in vec3 aP; uniform mat4 uVP; void main(){ gl_Position=uVP*vec4(aP,1.); }

//@grove.v
layout(location=0) in vec3 aP; layout(location=3) in vec4 aI; layout(location=4) in vec4 aJ; uniform mat4 uVP; uniform vec3 uEye; uniform float uNearW; uniform vec4 uBox; out vec3 vW; out vec2 vT; out float vH; flat out vec4 vJ; flat out vec3 vR; flat out vec3 vF;
void main(){ vec3 f=vec3(uEye.x-aI.x,0.,uEye.z-aI.z); f=normalize(f+vec3(1e-4,0.,0.)); vec3 r=vec3(f.z,0.,-f.x); float kind=floor(aJ.w*.5); float k=kind>.5?3.+kind:floor(fract(aJ.x)*4.); float fl=fract(aJ.x*7.)<.5?-1.:1.; vH=aP.y; vW=aI.xyz+r*(aP.x*uBox.x*aI.w)+vec3(0.,(uBox.y+aP.y*uBox.z)*aI.w,0.); vT=vec2((k+.5+aP.x*fl*.496)/6.,.004+aP.y*.992); vJ=aJ; vR=r*fl; vF=f; gl_Position=uVP*vec4(vW,1.); if(mod(aJ.w,2.)<.5&&distance(aI.xz,uEye.xz)<uNearW) gl_Position=vec4(0.,0.,-9.,1.); }
//@grove.f
#use common
#use treelit
in vec3 vW; in vec2 vT; in float vH; flat in vec4 vJ; flat in vec3 vR; flat in vec3 vF; out vec4 o; uniform sampler2D uB; uniform sampler2D uBN;
void main(){ vec4 t=texture(uB,vT); float lod=max(length(dFdx(vT))*1536.,length(dFdy(vT))*512.); float a=t.a*(1.+clamp(log2(max(lod,1.)),0.,5.)*.25)*step(vH,.97); a=clamp((a-.42)/max(fwidth(a),.12)+.5,0.,1.); if(a<.12) discard;
 vec4 q=texture(uBN,vT); vec3 n=q.xyz*2.-1.; n=normalize(vR*n.x+vec3(0.,n.y,0.)+vF*n.z); float low=1.-smoothstep(.10,.60,vH+vJ.z*.2); vec3 c=treeLit(t.r,t.g,n,t.b,q.a+vJ.z*.6,low*.6,fract(vJ.y),mix(1.,.45,low),vW)*(.72+.56*fract(vJ.y*5.3)); if(vJ.w>3.5) c=c*vec3(2.1,1.35,1.5)+vec3(.010,.007,.006)*uSunCol; c*=mix(vec3(1.),vec3(.50,.55,.66),smoothstep(250.,1100.,length(vW-uEye))); o=vec4(tone(fog(c,vW)),a); }
