"""ADB recording helper scoped to the explicitly authorized test phone.
Captures only when requested, logs gesture coordinates for the hand overlay.
"""
import sys,json,time,subprocess
from pathlib import Path
ROOT=Path(__file__).parent
RAW=ROOT/'raw';RAW.mkdir(exist_ok=True)
STATE=RAW/'capture-state.json'
ADB=['adb','-s','e3b20843']
def run(*args):return subprocess.check_output(ADB+list(args))
def read():return json.loads(STATE.read_text())
def save(s):STATE.write_text(json.dumps(s,indent=2),encoding='utf-8')
def snap():
 (RAW/'current.png').write_bytes(run('exec-out','screencap','-p'))
def event(kind,**values):
 if STATE.exists():
  s=read();s['events'].append(dict(kind=kind,time=round(time.time()-s['started'],3),**values));save(s)
cmd=sys.argv[1]
if cmd=='start':
 name=sys.argv[2]
 if not name.replace('-','').isalnum():raise ValueError('Invalid clip name')
 remote='/sdcard/fulllock-tutorial-'+name+'.mp4'
 log=(RAW/(name+'.record.log')).open('wb')
 p=subprocess.Popen(ADB+['shell','screenrecord','--bit-rate','6000000','--time-limit','180',remote],stdout=log,stderr=log,creationflags=subprocess.CREATE_NO_WINDOW)
 save(dict(name=name,remote=remote,started=time.time(),events=[],hostPid=p.pid));time.sleep(1);snap();print('Recording',name)
elif cmd=='stop':
 s=read()
 try:pids=run('shell','pidof','screenrecord').decode().split()
 except subprocess.CalledProcessError:pids=[]
 stopped=[]
 for pid in pids:
  line=run('shell','cat','/proc/'+pid+'/cmdline').decode(errors='replace')
  if s['remote'] in line:run('shell','kill','-2',pid);stopped.append(pid)
 # The MP4 index is written on exit; pulling too early can produce an incomplete file.
 for attempt in range(20):
  remaining=subprocess.run(ADB+['shell','pidof','screenrecord'],capture_output=True).stdout.decode().split()
  if not any(pid in remaining for pid in stopped):break
  time.sleep(.5)
 time.sleep(2)
 run('pull',s['remote'],str(RAW/(s['name']+'.mp4')))
 s['duration']=round(time.time()-s['started']-2,3)
 (RAW/(s['name']+'.json')).write_text(json.dumps(s,indent=2),encoding='utf-8');STATE.unlink();print('Saved',s['name'])
elif cmd=='tap':
 x,y=map(int,sys.argv[2:4]);event('tap',x=x,y=y);run('shell','input','tap',str(x),str(y));time.sleep(1.5);snap()
elif cmd=='swipe':
 x,y,x2,y2,ms=map(int,sys.argv[2:7]);event('swipe',x=x,y=y,x2=x2,y2=y2,ms=ms);run('shell','input','swipe',str(x),str(y),str(x2),str(y2),str(ms));time.sleep(1.5);snap()
elif cmd=='key':
 event('key',key=sys.argv[2]);run('shell','input','keyevent',sys.argv[2]);time.sleep(1.5);snap()
elif cmd=='text':
 text=sys.argv[2]
 if not text.isascii():raise ValueError('ADB text supports ASCII for this capture helper')
 event('text',text=text)
 if '--replace' in sys.argv:
  run('shell','input','keyevent','KEYCODE_MOVE_END');run('shell','input','keyevent',*(['KEYCODE_DEL']*60))
 run('shell','input','text',text.replace(' ','%s'));time.sleep(1);snap()
elif cmd=='snap':snap()
