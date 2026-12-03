"""Assemble the captured website section. Does not claim the app section is done."""
import json,math,subprocess,wave,array
from pathlib import Path
from mutagen.mp3 import MP3
ROOT=Path(__file__).parent
PUBLIC=ROOT/'public/detailed';PUBLIC.mkdir(exist_ok=True)
import imageio_ffmpeg
FF=Path(imageio_ffmpeg.get_ffmpeg_exe())
scenes=json.loads((ROOT/'detailed-web-script.json').read_text(encoding='utf-8'))
fps=30;position=240;track=array.array('h',[0]*(8*24000))
for s in scenes:
 voice=PUBLIC/(s['id']+'.mp3');words=json.loads(voice.with_suffix('.words.json').read_text(encoding='utf-8'))
 duration=max(s['out']-s['in'],MP3(voice).info.length+4)
 frames=math.ceil(duration*fps);duration=frames/fps
 output=PUBLIC/(s['id']+'.mp4')
 subprocess.run([str(FF),'-v','error','-y','-ss',str(s['in']),'-i',str(ROOT/'raw'/(s['raw']+'.mp4')),'-t',str(duration),'-an','-vf',f'trim=duration={s["out"]-s["in"]},setpts=PTS-STARTPTS,fps=30,tpad=stop_mode=clone:stop_duration={duration},scale=750:1666','-c:v','libx264','-preset','fast','-crf','20',str(output)],check=True)
 pcm=subprocess.check_output([str(FF),'-v','error','-i',str(voice),'-ar','24000','-ac','1','-c:a','pcm_s16le','-f','s16le','-'])
 samples=array.array('h');samples.frombytes(pcm)
 lead=int(1.2*24000);n=round(duration*24000);track.extend(array.array('h',[0])*lead);track.extend(samples);track.extend(array.array('h',[0])*max(0,n-lead-len(samples)))
 events=json.loads((ROOT/'raw'/(s['raw']+'.json')).read_text())['events']
 s['gestures']=[dict(e,time=e['time']-s['in']) for i,e in enumerate(events) if i in s['events'] and s['in']<=e['time']<=s['out']]
 s['captions']=[];group=[];size=0
 def flush():
  global group,size
  if not group:return
  s['captions'].append(dict(text=''.join(e['text'] for e in group),startMs=1200+group[0]['offset']/10000,endMs=1200+(group[-1]['offset']+group[-1]['duration'])/10000,timestampMs=None,confidence=None));group=[];size=0
 for word in words:
  if size+len(word['text'])>37:flush()
  group.append(word);size+=len(word['text'])
 flush()
 s['start']=position;s['frames']=frames;position+=frames
 print(s['id'],frames,flush=True)
with wave.open(str(PUBLIC/'web-narration.wav'),'wb') as w:w.setnchannels(1);w.setsampwidth(2);w.setframerate(24000);w.writeframes(track.tobytes())
(ROOT/'src/detailed-web-timeline.json').write_text(json.dumps(dict(duration=position,scenes=scenes),ensure_ascii=False,indent=2),encoding='utf-8')
print('Website section duration',position/fps)
