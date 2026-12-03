from pathlib import Path
import json,math,subprocess,sys
from mutagen.mp3 import MP3
import imageio_ffmpeg
root=Path(__file__).resolve().parent
pub=root/'public'/'detailed'
out=root/'out'
ff=imageio_ffmpeg.get_ffmpeg_exe()
def clip(src,dst,start=0,duration=None,mask=True):
  if dst.exists() and dst.stat().st_size>10000: return
  args=[ff,'-y','-hide_banner','-loglevel','error','-ss',str(start),'-i',str(src)]
  if duration:args+=['-t',str(duration)]
  args+=['-an','-vf','drawbox=x=0:y=0:w=iw:h=85:color=#171320:t=fill' if mask else 'null','-c:v','libx264','-crf','24','-preset','veryfast','-pix_fmt','yuv420p','-movflags','+faststart',str(dst)]
  subprocess.run(args,check=True)
for name,src,start,seconds in [
 ('app-download-safe.mp4',root/'raw'/'install.mp4',0,12),
 ('app-install-replay-safe.mp4',out/'FullLock-install-clean.mp4',0,15),
 ('app-layout-scene.mp4',pub/'app-overview-safe.mp4',0,9),
 ('app-price-scene.mp4',pub/'app-overview-safe.mp4',8,12),
 ('app-types-scene.mp4',pub/'app-overview-safe.mp4',20,10),
 ('app-menu-scene.mp4',pub/'app-overview-safe.mp4',30,15),
 ('app-theme-scene.mp4',pub/'app-overview-safe.mp4',48,12),
 ('app-profile-scene.mp4',pub/'app-overview-safe.mp4',68,13),
 ('app-start-stop-safe.mp4',root/'raw'/'app-start-stop.mp4',0,13),
 ]:
  if src.exists():clip(src,pub/name,start,seconds)
  else:print('MISSING',src)
mapping={
 'download':['app-download-safe.mp4'],
 'install':['app-install-replay-safe.mp4'],
 'permissions':['restricted-permission-safe.mp4','permission-reading-safe.mp4','permission-overlay-safe.mp4','permission-notifications-safe.mp4','permission-background-safe.mp4'],
 'layout':['app-layout-scene.mp4'],
 'price':['app-price-scene.mp4'],
 'routes':['app-routes-safe.mp4'],
 'types':['app-types-scene.mp4'],
 'start-stop':['app-start-stop-safe.mp4'],
 'menu':['app-menu-scene.mp4'],
 'floating-history':['floating-scene-list.mp4'],
 'profiles':['app-profiles-safe.mp4','app-profile-scene.mp4'],
 'import-final':['app-import-safe.mp4'],
 'recap':['app-theme-scene.mp4']
}
data=json.loads((root/'detailed-app-script.json').read_text(encoding='utf8'))
scenes=[]
for entry in data:
 name=entry['id']
 audio=pub/('app-'+name+'.mp3')
 length=MP3(audio).info.length
 total=math.ceil((length+2.2)*30)
 marks=json.loads((pub/('app-'+name+'.words.json')).read_text(encoding='utf8'))
 speech=entry['speech']
 # Group original voice boundaries while preserving text spaces and the full Thai orthography.
 portions=[];pos=0
 for w in marks:
  token=w['text'];at=speech.find(token,pos)
  if at<0:
   at=pos;end=min(len(speech),pos+len(token))
  else:end=at+len(token)
  portions.append(dict(start=at,end=end,t0=w['offset']/10000,t1=(w['offset']+w['duration'])/10000))
  pos=end
 captions=[]
 if portions:
  a=0
  for i,q in enumerate(portions):
   n_chars=q['end']-portions[a]['start']
   elapsed=q['t1']-portions[a]['t0']
   if n_chars>35 or elapsed>2300 or i==len(portions)-1:
    last=i
    v=speech[portions[a]['start']:portions[last]['end']].strip(' .,')
    if v:
     captions.append(dict(text=v,startMs=600+portions[a]['t0'],endMs=600+portions[last]['t1']))
    a=i+1
 scenes.append(dict(id=name,title=entry['title'],speech=speech,frames=total,audio='app-'+name+'.mp3',videos=mapping[name],captions=captions))
groups=[
 ('core',['download','install','permissions','layout','price','routes','types','start-stop','menu','profiles','floating-history']),
 ('import',['import-final','recap'])
]
for key,ids in groups:
 start=0;items=[]
 for s in scenes:
  if s['id'] not in ids:continue
  z=dict(s);z['start']=start;items.append(z);start+=s['frames']
 (root/'src'/('complete-'+key+'-timeline.json')).write_text(json.dumps(dict(duration=start,scenes=items),ensure_ascii=False,indent=2),encoding='utf8')
 print(key,len(items),'durationSec',round(start/30,1))
