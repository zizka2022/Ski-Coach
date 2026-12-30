"""Looks for anything musical in a sound: sound_check.py file.raw|file.wav [from to ...]. Reports the strongest steady line above its surroundings and the strongest regular beat."""
import numpy as np,sys,wave
f=sys.argv[1]; x=np.frombuffer(wave.open(f).readframes(10**9) if f.endswith('wav') else open(f,'rb').read(),'<i2').reshape(-1,2).mean(1)/32768; SR=44100
T=[float(a) for a in sys.argv[2:]] or [0,len(x)/SR]
for a,b in zip(T[::2],T[1::2]):
    y=x[int(a*SR):int(b*SR)]; N=8192; w=np.hanning(N); F=np.array([np.abs(np.fft.rfft(y[i:i+N]*w))**2 for i in range(0,len(y)-N,N//4)]); m=F.mean(0); fr=np.fft.rfftfreq(N,1/SR)
    lm=10*np.log10(m+1e-14); k=41; base=np.array([np.median(lm[max(0,i-k):i+k+1]) for i in range(len(lm))]); ok=(fr>60)&(fr<14000); d=np.where(ok,lm-base,-99); i=d.argmax()
    # lines that slide: longest-lived peak per frame, smoothed over 5 bins
    fl=np.exp(np.log(F[:,ok]+1e-14).mean(1))/F[:,ok].mean(1)
    env=np.abs(y); h=64; e=env[:len(env)//h*h].reshape(-1,h).mean(1); e=e-np.convolve(e,np.ones(400)/400,'same'); ac=np.correlate(e,e,'full')[len(e)-1:]; ac/=ac[0]+1e-12; er=SR/h; lo,hi=int(er/60),int(er/1.5); j=lo+ac[lo:hi].argmax()
    print(f'{a:5.1f}-{b:5.1f}s  level {20*np.log10(y.std()+1e-9):6.1f} dB  steady line {d[i]:4.1f} dB at {fr[i]:.0f} Hz  frame peak/median {np.median([10*np.log10(q.max()/np.median(q)) for q in F[:,(fr>300)&(fr<3000)]]):.1f} dB  beat {ac[j]:.2f} at {er/j:.1f} per s')
