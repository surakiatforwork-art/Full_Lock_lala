"""Original, generated instrumental bed. No sampled or third-party recording."""
from pathlib import Path
import math,wave,array,random
SR=24000;BPM=88;BEAT=60/BPM;BARS=12;SECONDS=BARS*4*BEAT
sound=[0.0]*math.ceil((SECONDS+3)*SR)
def note(midi,start,length,gain,pad=False):
 freq=440*2**((midi-69)/12)
 for k in range(int(length*SR)):
  t=k/SR;idx=round(start*SR)+k
  if idx>=len(sound):break
  env=min(1,t/(.5 if pad else .012))*min(1,(length-t)/(.8 if pad else .16))
  if not pad:env*=math.exp(-t*3)
  value=math.sin(2*math.pi*freq*t)+.18*math.sin(2*math.pi*freq*2*t)
  sound[idx]+=gain*env*value
chords=[[57,60,64,71],[53,57,60,67],[48,55,60,64],[55,59,62,69]]
for bar in range(BARS):
 chord=chords[bar%4];start=bar*4*BEAT
 for n in chord:note(n,start,4*BEAT+.7,.022,True)
 for eighth in range(8):note(chord[[0,2,1,3,2,1,0,2][eighth]]+12,start+eighth*BEAT/2,.6,.038)
 note(chord[0]-12,start,1.2,.055)
 for beat in [0,2]:
  for k in range(int(.18*SR)):
   t=k/SR;idx=round((start+beat*BEAT)*SR)+k
   sound[idx]+=.034*math.sin(2*math.pi*(58*t+35*.02*(1-math.exp(-t/.02))))*math.exp(-t*22)
fade=2
for i in range(len(sound)):sound[i]*=min(1,i/SR/fade,(len(sound)-i)/SR/fade)
samples=array.array('h',(round(max(-.95,min(.95,x))*32767) for x in sound))
path=Path(__file__).parent/'public/detailed/phantom-original-bed.wav'
with wave.open(str(path),'wb') as f:f.setnchannels(1);f.setsampwidth(2);f.setframerate(SR);f.writeframes(samples.tobytes())
print(path,round(len(sound)/SR,2),'seconds')
