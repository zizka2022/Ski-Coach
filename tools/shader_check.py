# Checks every shader pair with glslangValidator. Run from the project folder.
import re,subprocess
s=open('assets/shaders.glsl').read(); P={}
for p in s.split('//@')[1:]:
    k,b=p.split('\n',1); P[k.strip()]=b
H="#version 300 es\nprecision highp float;\nprecision highp int;\nprecision highp sampler2D;\nprecision highp sampler2DShadow;\n"
R=open('src/core/ski/R.java').read()+open('src/core/ski/Ui.java').read()+open('src/core/ski/Trails.java').read()+open('src/core/ski/Puffs.java').read()
for a,b in sorted(set(re.findall(r'new Sh\("([\w.]+)","([\w.]+)"\)',R))):
    fs=[]
    for n,e in((a,'vert'),(b,'frag')):
        t=H+''.join(P[l[5:].strip()] if l.startswith('#use ') else l+'\n' for l in P[n].split('\n')); f=f'/tmp/{a}_{b}.{e}'; open(f,'w').write(t); fs.append(f)
    r=subprocess.run(['glslangValidator','-l']+fs,capture_output=True,text=True); print(a,b,'OK' if r.returncode==0 else r.stdout)
