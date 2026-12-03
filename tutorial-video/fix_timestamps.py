from pathlib import Path
import subprocess,json,os
import imageio_ffmpeg
root=Path(__file__).resolve().parent; out=root/'out'; ff=imageio_ffmpeg.get_ffmpeg_exe()
probe=root/'node_modules'/'@remotion'/'compositor-win32-x64-msvc'/'ffprobe.exe'
names=['FullLock-complete-intro.mp4','FullLock-app-core-th.mp4','FullLock-floating-guide-th.mp4','FullLock-complete-web-chapter.mp4','FullLock-app-import-th.mp4','FullLock-complete-endcard.mp4']
parts=out/'_normalized';parts.mkdir(exist_ok=True)
def duration(p):
 j=json.loads(subprocess.check_output([str(probe),'-v','error','-show_format','-show_streams','-of','json',str(p)]))
 return float(j['format']['duration']),[(s['codec_type'],s['time_base']) for s in j['streams']]
expected=0;normalized=[]
for i,n in enumerate(names):
 inp=out/n;d,_=duration(inp);expected+=d
 target=parts/f'{i:02d}-{n}'
 if not target.exists() or target.stat().st_size<10000 or target.stat().st_mtime < inp.stat().st_mtime:
  subprocess.run([ff,'-y','-v','error','-i',str(inp),'-map','0:v:0','-map','0:a:0','-c','copy','-video_track_timescale','90000','-movflags','+faststart',str(target)],check=True)
 di,streams=duration(target);print('NORMAL',n,di,streams,flush=True)
 normalized.append(target)
listing=parts/'concat.txt'
listing.write_text(''.join("file '"+p.as_posix()+"'\n" for p in normalized),encoding='utf8')
tmp=out/'PHANToM-FullLock-complete-guide-TH-fixed.mp4'
subprocess.run([ff,'-y','-v','error','-f','concat','-safe','0','-i',str(listing),'-c','copy','-movflags','+faststart',str(tmp)],check=True)
actual,streams=duration(tmp)
print('EXPECTED',expected,'ACTUAL',actual,'STREAMS',streams,'MB',round(tmp.stat().st_size/1048576,1),flush=True)
if abs(expected-actual)>1.5:raise RuntimeError('Timestamp mismatch: expected '+str(expected)+' actual '+str(actual))
os.replace(tmp,out/'PHANToM-FullLock-complete-guide-TH.mp4')
print('SUCCESS corrected MP4 delivered',flush=True)
