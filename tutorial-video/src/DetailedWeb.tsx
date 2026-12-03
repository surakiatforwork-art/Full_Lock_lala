import React from 'react';
import {AbsoluteFill,Sequence,Loop,interpolate,staticFile,useCurrentFrame,useVideoConfig} from 'remotion';
import {Audio,Video} from '@remotion/media';
import {TeachingHand} from './TeachingHand';
import {PhantomIntro} from './PhantomIntro';
import timeline from './detailed-web-timeline.json';
type Chapter=typeof timeline.scenes[number];
const ChapterView:React.FC<{chapter:Chapter;index:number}>=({chapter,index})=>{
 const f=useCurrentFrame();const {fps}=useVideoConfig();const sec=f/fps;
 const gesture=chapter.gestures.find(g=>sec>=g.time-.7&&sec<=g.time+(g.kind==='swipe'?2:1.2)) as {kind:string;time:number;x:number;y:number;x2?:number;y2?:number;ms?:number}|undefined;
 const caption=chapter.captions.find(c=>sec*1000>=c.startMs&&sec*1000<c.endMs);
 const zoom=gesture?interpolate(sec,[gesture.time-.7,gesture.time-.2,gesture.time+.8,gesture.time+1.2],[1,1.12,1.12,1],{extrapolateLeft:'clamp',extrapolateRight:'clamp'}):1;
 let x=gesture?.x??375,y=gesture?.y??850;
 if(gesture?.kind==='swipe'&&gesture.x2!==undefined&&gesture.y2!==undefined&&gesture.ms!==undefined){const t=interpolate(sec,[gesture.time,gesture.time+gesture.ms/1000],[0,1],{extrapolateLeft:'clamp',extrapolateRight:'clamp'});x+=(gesture.x2-x)*t;y+=(gesture.y2-y)*t;}
 return <AbsoluteFill style={{background:'#100c1c',fontFamily:'NotoThai',color:'#fff'}}>
 <div style={{position:'absolute',left:70,right:70,top:62,fontSize:27,color:'#d6b7ff',display:'flex',justifyContent:'space-between'}}><b>PHANToM</b><span>สาธิตบนโทรศัพท์จริง</span></div>
 <div style={{position:'absolute',left:70,right:70,top:125,fontSize:58,lineHeight:1.3,fontWeight:800}}>{chapter.title}</div>
 <div style={{position:'absolute',left:225,top:250,width:630,height:1400,borderRadius:35,overflow:'hidden',border:'3px solid #77569b',boxShadow:'0 0 60px #7121be22'}}>
  <div style={{position:'absolute',left:0,top:0,width:750,height:1666,scale:zoom*.84,transformOrigin:'0 0',translate:`${-(zoom-1)*200}px ${-(zoom-1)*600}px`}}>
   <Video src={staticFile('detailed/'+chapter.id+'.mp4')} muted style={{width:750,height:1666}}/>
   <div style={{position:'absolute',left:0,right:0,top:0,height:75,background:'#111'}}/>
   {chapter.hideKeyboard&&((sec>1.4&&sec<6.4)||(sec>8.3&&sec<12.9))&&<div style={{position:'absolute',left:0,right:0,bottom:0,height:600,background:'#171320',display:'grid',placeItems:'center',fontSize:36,color:'#cab3e1'}}>พิมพ์ชื่อและตัวเลขตามที่ต้องการ</div>}
   {gesture&&<><div style={{position:'absolute',left:Math.max(8,x-95),top:Math.max(76,y-48),width:190,height:96,border:'5px solid #ffbf4c',borderRadius:24}}/><TeachingHand x={x} y={y} pressed={sec>=gesture.time&&sec<=gesture.time+.35}/></>}
  </div>
 </div>
 <div style={{position:'absolute',left:65,right:65,top:1680,minHeight:120,display:'grid',placeItems:'center',textAlign:'center',fontSize:43,lineHeight:1.5,fontWeight:650,color:'#fff'}}>{caption?.text}</div>
 <div style={{position:'absolute',left:70,right:70,bottom:40,fontSize:25,color:'#baa5ca',display:'flex',justifyContent:'space-between',gap:20}}><span>{chapter.tip}</span><span>{index+1}/8</span></div>
 </AbsoluteFill>;
};
/** Website chapter preview only; the full app walkthrough is captured separately. */
export const DetailedWeb:React.FC=()=> <AbsoluteFill>
 <Sequence name="อินโทร PHANToM" durationInFrames={240}><PhantomIntro/></Sequence>
 {timeline.scenes.map((chapter,index)=><Sequence key={chapter.id} name={chapter.title} from={chapter.start} durationInFrames={chapter.frames}><ChapterView chapter={chapter} index={index}/></Sequence>)}
 <Audio src={staticFile('detailed/web-narration.wav')}/>
 <Sequence from={240}><Loop durationInFrames={1071}><Audio src={staticFile('detailed/phantom-original-bed.wav')} volume={.14}/></Loop></Sequence>
 </AbsoluteFill>;
