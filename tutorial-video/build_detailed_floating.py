import json,math,subprocess,wave,array
from pathlib import Path
from mutagen.mp3 import MP3
import imageio_ffmpeg
P=Path.cwd();D=P/'public/detailed';F=imageio_ffmpeg.get_ffmpeg_exe();scenes=json.loads((P/'detailed-floating-script.json').read_text(encoding='utf-8'));track=array.array('h');pos=0
mapping={'intro':('floating-basics',18,27),'count':('floating-live-job',80,88),'new':('floating-live-job',88,96),'list':('floating-live-job',97,114),'read':('floating-live-job',100,111),'open':('floating-live-job',123,136),'collapse':('floating-basics',39,56),'dismiss':('floating-basics',59,66),'return':('floating-basics',75,79),'settings':('floating-settings',15,37),'off':('floating-settings',8,15)}
for s in scenes:
 id=s['id'];voice=D/f'floating-{id}.mp3';frames=math.ceil((MP3(voice).info.length+4)*30);dur=frames/30;s.update(start=pos,frames=frames,example=id not in mapping,gestures=[])
 if id in mapping:
  raw,a,b=mapping[id];out=D/f'floating-scene-{id}.mp4'
  privacy=""
  if id=='open':privacy=",drawbox=x=80:y=485:w=650:h=90:color=0xf3f3f3:t=fill:enable='gte(t,3)',drawbox=x=80:y=630:w=650:h=90:color=0xf3f3f3:t=fill:enable='gte(t,3)'"
  subprocess.run([F,'-y','-v','error','-i',str(P/'raw'/f'{raw}.mp4'),'-t',str(dur),'-an','-vf',f'trim=start={a}:end={b},setpts=PTS-STARTPTS,fps=30,scale=750:1666,drawbox=x=0:y=0:w=iw:h=91:color=black:t=fill,tpad=stop_mode=clone:stop_duration={dur}{privacy}','-c:v','libx264','-preset','fast','-crf','20',str(out)],check=True)
  ev=json.loads((P/'raw'/f'{raw}.json').read_text())['events'];s['gestures']=[dict(e,time=e['time']-a) for e in ev if a<=e['time']<=b and e['kind'] in ['tap','swipe']];s['video']=out.name
 else:s['image']='floating-example-left.png'
 pcm=subprocess.check_output([F,'-v','error','-i',str(voice),'-ar','24000','-ac','1','-f','s16le','-']);samples=array.array('h');samples.frombytes(pcm);track.extend(array.array('h',[0])*24000);track.extend(samples);track.extend(array.array('h',[0])*max(0,round(dur*24000)-24000-len(samples)))
 words=json.loads(voice.with_suffix('.words.json').read_text(encoding='utf-8'));caps=[];group=[]
 for e in words:
  if group and sum(len(w['text']) for w in group)+len(e['text'])>35:
   caps.append(group);group=[]
  group.append(e)
 if group:caps.append(group)
 s['captions']=[dict(text=''.join(w['text'] for w in g),startMs=1000+g[0]['offset']/10000,endMs=1000+(g[-1]['offset']+g[-1]['duration'])/10000) for g in caps];pos+=frames
 print(id,frames,flush=True)
with wave.open(str(D/'floating-narration.wav'),'wb') as w:w.setnchannels(1);w.setsampwidth(2);w.setframerate(24000);w.writeframes(track.tobytes())
(P/'src/detailed-floating-timeline.json').write_text(json.dumps(dict(duration=pos,scenes=scenes),ensure_ascii=False,indent=2),encoding='utf-8')
