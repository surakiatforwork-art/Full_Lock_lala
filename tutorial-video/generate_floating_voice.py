import asyncio,json
from pathlib import Path
import edge_tts
from mutagen.mp3 import MP3
async def main():
 p=Path.cwd()
 for s in json.loads((p/'detailed-floating-script.json').read_text(encoding='utf-8')):
  out=p/'public/detailed'/('floating-'+s['id']+'.mp3');words=out.with_suffix('.words.json')
  if not out.exists():
   events=[]
   with out.open('wb') as f:
    async for e in edge_tts.Communicate(s['text'],voice='th-TH-NiwatNeural',rate='-8%',boundary='WordBoundary').stream():
     if e['type']=='audio':f.write(e['data'])
     elif e['type']=='WordBoundary':events.append(e)
   words.write_text(json.dumps(events,ensure_ascii=False),encoding='utf-8')
  print(s['id'],round(MP3(out).info.length,1),flush=True)
asyncio.run(main())
