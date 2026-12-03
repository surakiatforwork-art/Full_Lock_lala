from pathlib import Path
import subprocess,json,math,os
from PIL import Image,ImageDraw,ImageFont
import imageio_ffmpeg
ROOT=Path(__file__).resolve().parent
OUT=ROOT/'out'
FF=imageio_ffmpeg.get_ffmpeg_exe()
probe=ROOT/'node_modules'/'@remotion'/'compositor-win32-x64-msvc'/'ffprobe.exe'
def cmd(*args):
 print('RUN',str(args)[:180],flush=True)
 subprocess.run(list(map(str,args)),check=True)
def info(path):
 j=json.loads(subprocess.check_output([str(probe),'-v','error','-show_format','-show_streams','-of','json',str(path)]))
 return j
def duration(path):return float(info(path)['format']['duration'])
WEB=OUT/'PHANToM-website-demo-preview.mp4'
INTRO=OUT/'FullLock-complete-intro.mp4'
LESSONS=OUT/'FullLock-complete-web-chapter.mp4'
CARD=OUT/'FullLock-complete-endcard.mp4'
COVER=OUT/'FullLock-complete-endcard.png'
FINAL=OUT/'PHANToM-FullLock-complete-guide-TH.mp4'
# Create intro from the existing PHANToM branded animation.
if not INTRO.exists():
 cmd(FF,'-y','-v','error','-i',WEB,'-t','8','-c:v','libx264','-preset','veryfast','-crf','19','-c:a','aac','-b:a','160k','-movflags','+faststart',INTRO)
# Retain the exact 8-second separation from the website chapter, eliminating duplicate introduction.
if not LESSONS.exists():
 cmd(FF,'-y','-v','error','-ss','8','-i',WEB,'-c:v','libx264','-preset','veryfast','-crf','20','-c:a','aac','-b:a','160k','-ar','48000','-movflags','+faststart',LESSONS)
if not COVER.exists():
 im=Image.new('RGB',(1080,1920),'#0e0822')
 d=ImageDraw.Draw(im)
 font=ROOT/'public'/'fonts'/'NotoSansThai.ttf'
 f1=ImageFont.truetype(str(font),79)
 f2=ImageFont.truetype(str(font),56)
 f3=ImageFont.truetype(str(font),45)
 f4=ImageFont.truetype(str(font),37)
 d.rounded_rectangle((72,355,1008,1490),radius=70,fill='#231433',outline='#7244a3',width=6)
 d.ellipse((352,480,728,856),fill='#422061',outline='#b47be8',width=9)
 d.text((540,680),'PHANToM',font=f2,fill='#f0d5ff',anchor='mm')
 d.text((540,1020),'พร้อมเริ่มใช้งาน Full Lock',font=f1,fill='white',anchor='mm')
 d.text((540,1152),'แอปช่วยเปิดงาน • คุณตรวจและปัดรับเอง',font=f3,fill='#eee0ff',anchor='mm')
 d.rounded_rectangle((155,1260,925,1385),radius=52,fill='#f0833a')
 d.text((540,1320),'lalamove-helper.vercel.app',font=f4,fill='#251127',anchor='mm')
 d.text((540,1590),'ติดตั้งจากแหล่งที่เชื่อถือได้เท่านั้น',font=f3,fill='#e3c9fb',anchor='mm')
 d.text((540,1660),'หากมีการแจ้งเตือนความปลอดภัย ให้ตรวจสอบก่อน',font=f4,fill='#b3a0c8',anchor='mm')
 im.save(COVER)
if not CARD.exists():
 cmd(FF,'-y','-v','error','-loop','1','-framerate','30','-i',COVER,'-stream_loop','-1','-i',ROOT/'public'/'detailed'/'phantom-original-bed.wav',
 '-t','8','-c:v','libx264','-pix_fmt','yuv420p','-r','30','-crf','21','-preset','veryfast','-c:a','aac','-b:a','160k','-ar','48000',
 '-af','afade=t=out:st=6:d=2','-movflags','+faststart',CARD)
segments=[INTRO,OUT/'FullLock-app-core-th.mp4',OUT/'FullLock-floating-guide-th.mp4',LESSONS,OUT/'FullLock-app-import-th.mp4',CARD]
for p in segments:
 if not p.exists() or p.stat().st_size<10000:raise RuntimeError('Missing or empty '+str(p))
print('SEGMENTS',[(p.name,round(duration(p),2)) for p in segments],flush=True)
concat=OUT/'complete-segments.txt'
concat.write_text(''.join("file '"+p.as_posix().replace("'","''")+"'\n" for p in segments),encoding='utf8')
# All Remotion compositions share 1080x1920 H.264, AAC, and 30 fps.
# Re-mux without recompressing the sources so the full deliverable keeps their original quality.
# Normalize H.264 track time bases to 1/90000 before concatenation; direct copy here
# would silently produce an incorrect ~57-minute video due to mixed track timescales.
subprocess.run(['python',str(ROOT/'fix_timestamps.py')],check=True)
print('FINAL',FINAL,'SIZE',FINAL.stat().st_size,'DURATION',duration(FINAL),flush=True)
# Export chapter markers and editable timed subtitles.
parts=[]
for filename,start_shift,offset in [
 ('complete-core-timeline.json',0,duration(INTRO)),
 ('detailed-floating-timeline.json',0,duration(INTRO)+duration(segments[1])),
 ('detailed-web-timeline.json',240,duration(INTRO)+duration(segments[1])+duration(segments[2])),
 ('complete-import-timeline.json',0,duration(INTRO)+duration(segments[1])+duration(segments[2])+duration(segments[3]))
]:
 d=json.loads((ROOT/'src'/filename).read_text(encoding='utf8'))
 for sc in d['scenes']:
  chap=offset+(sc['start']-start_shift)/30
  parts.append(dict(title=sc['title'],start=round(chap,3),end=round(chap+sc['frames']/30,3)))
  for c in sc.get('captions',[]):
   if not str(c.get('text','')).strip():continue
   s=chap+c['startMs']/1000
   e=chap+c['endMs']/1000
   if e>s:parts.append(dict(subtitle=c['text'],start=s,end=e))
chapters=[p for p in parts if 'title' in p]
(OUT/'PHANToM-FullLock-complete-guide-chapters.json').write_text(json.dumps(chapters,ensure_ascii=False,indent=2),encoding='utf8')
def ts(t):
 t=max(0,int(t*1000));h,t=divmod(t,3600000);m,t=divmod(t,60000);s,ms=divmod(t,1000)
 return f'{h:02}:{m:02}:{s:02},{ms:03}'
sub=[p for p in parts if 'subtitle' in p]
sub.sort(key=lambda x:x['start'])
srt='\n\n'.join(f"{i+1}\n{ts(p['start'])} --> {ts(p['end'])}\n{p['subtitle']}" for i,p in enumerate(sub))+'\n'
(OUT/'PHANToM-FullLock-complete-guide-TH.srt').write_text(srt,encoding='utf8')
print('CHAPTERS',len(chapters),'SUBTITLES',len(sub),flush=True)
