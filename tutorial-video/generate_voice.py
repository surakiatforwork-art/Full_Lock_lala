"""Generate Thai male narration, measured clip timing, JSON captions and SRT.
Only the public tutorial script is sent to the speech service.
Run: python generate_voice.py
"""
import asyncio, json, math
from pathlib import Path
import edge_tts
from mutagen.mp3 import MP3

ROOT=Path(__file__).parent
FPS=30
def stamp(ms):
    ms=round(ms); h,ms=divmod(ms,3600000);m,ms=divmod(ms,60000);s,ms=divmod(ms,1000)
    return f'{h:02}:{m:02}:{s:02},{ms:03}'

async def main():
    script=json.loads((ROOT/'script.json').read_text(encoding='utf-8'))
    timeline=[]; subtitles=[]; total=0
    for scene in script:
        offset=18; clips=[]; captions=[]
        for i,text in enumerate(scene['lines']):
            name=f"audio/{scene['id']}-{i}.mp3"; path=ROOT/'public'/name
            events_path=path.with_suffix('.words.json')
            if not path.exists() or not path.stat().st_size or not events_path.exists():
                events=[]
                with path.open('wb') as audio:
                    async for event in edge_tts.Communicate(text,voice='th-TH-NiwatNeural',rate='-5%',boundary='WordBoundary').stream():
                        if event['type']=='audio':audio.write(event['data'])
                        elif event['type']=='WordBoundary':events.append(event)
                events_path.write_text(json.dumps(events,ensure_ascii=False),encoding='utf-8')
            events=json.loads(events_path.read_text(encoding='utf-8'))
            frames=math.ceil(MP3(path).info.length*FPS)
            clips.append(dict(src=name,fromFrame=offset,frames=frames))
            # Group provider word boundaries, never estimate timing by text length.
            groups=[];group=[];size=0
            for event in events:
                if group and size+len(event['text'])>44:groups.append(group);group=[];size=0
                group.append(event);size+=len(event['text'])
            if group:groups.append(group)
            if not groups:raise RuntimeError('Speech provider returned no word timing')
            cursor=0
            for group in groups:
                a=text.find(group[0]['text'],cursor)
                if a<0:a=cursor
                b=a
                for event in group:
                    where=text.find(event['text'],b)
                    if where>=0:b=where+len(event['text'])
                caption_text=text[a:b].strip() or ''.join(e['text'] for e in group)
                cursor=b
                begin=offset/FPS*1000+group[0]['offset']/10000
                finish=offset/FPS*1000+(group[-1]['offset']+group[-1]['duration'])/10000
                cap=dict(text=caption_text,startMs=begin,endMs=finish,timestampMs=None,confidence=None)
                captions.append(cap)
                subtitles.append((len(subtitles)+1,stamp(total/FPS*1000+begin),stamp(total/FPS*1000+finish),caption_text))
            offset+=frames+9
        duration=offset+21
        timeline.append(dict(**scene,start=total,duration=duration,clips=clips,captions=captions))
        total+=duration
        print(scene['id'],round(duration/FPS,1),'sec',flush=True)
    (ROOT/'src/timeline.json').write_text(json.dumps(dict(fps=FPS,duration=total,scenes=timeline),ensure_ascii=False,indent=2),encoding='utf-8')
    (ROOT/'public/captions.json').write_text(json.dumps([dict(c, startMs=c['startMs']+s['start']/FPS*1000,endMs=c['endMs']+s['start']/FPS*1000) for s in timeline for c in s['captions']],ensure_ascii=False,indent=2),encoding='utf-8')
    (ROOT/'FullLock-tutorial-th.srt').write_text('\n\n'.join(f'{n}\n{start} --> {end}\n{text}' for n,start,end,text in subtitles)+'\n',encoding='utf-8')
    print('Total duration:',round(total/FPS,2),'seconds',flush=True)

asyncio.run(main())
