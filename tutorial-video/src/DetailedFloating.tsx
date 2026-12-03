import React from 'react';
import {AbsoluteFill,CanvasImage,Sequence,Loop,interpolate,staticFile,useCurrentFrame} from 'remotion';
import {Audio,Video} from '@remotion/media';
import {TeachingHand} from './TeachingHand';
import timeline from './detailed-floating-timeline.json';

type Chapter=typeof timeline.scenes[number];
const Scene:React.FC<{chapter:Chapter;index:number}>=({chapter,index})=>{
 const seconds=useCurrentFrame()/30;
 const gesture=chapter.gestures.find(g=>seconds>=g.time-.6&&seconds<=g.time+(g.kind==='swipe'?2.5:1.2)) as {kind:string;time:number;x:number;y:number;x2?:number;y2?:number;ms?:number}|undefined;
 let x=gesture?.x??0,y=gesture?.y??0;
 if(gesture?.kind==='swipe'){
  const t=interpolate(seconds,[gesture.time,gesture.time+(gesture.ms??1000)/1000],[0,1],{extrapolateLeft:'clamp',extrapolateRight:'clamp'});
  x+=((gesture.x2??x)-x)*t;y+=((gesture.y2??y)-y)*t;
 }
 const caption=chapter.captions.find(c=>seconds*1000>=c.startMs&&seconds*1000<c.endMs);
 const example=chapter.example;
 const note=chapter.id==='open'?'คุณตรวจงานและปัดรับเอง':chapter.id==='expired'?'เปิดงานไม่ได้แล้ว':chapter.id==='read'?'ราคางาน − ค่าธรรมเนียม + ทิป':chapter.id==='tick'?'✓ งานตรงกับตัวกรอง':chapter.id==='new'?'งานล่าสุดแสดงประมาณ 3 วินาที':chapter.id==='list'?'ใหม่สุดอยู่บน • เลื่อนได้ 10 รายการ':'';
 return <AbsoluteFill style={{background:'#100c1c',fontFamily:'NotoThai',color:'#fff'}}>
  <div style={{position:'absolute',left:70,right:70,top:65,fontSize:28,color:'#ceb0f6',display:'flex',justifyContent:'space-between'}}><b>PHANToM</b><span>คู่มือปุ่มลอย</span></div>
  <div style={{position:'absolute',left:70,right:70,top:135,fontSize:62,lineHeight:1.3,fontWeight:800}}>{chapter.title}</div>
  <div style={{position:'absolute',left:225,top:250,width:630,height:1400,borderRadius:38,overflow:'hidden',border:'3px solid #70508d',background:'#171320',boxShadow:'0 0 70px #6925a133'}}>
   {example?<>
    <CanvasImage src={staticFile('detailed/'+chapter.image)} style={{position:'absolute',width:750,left:-8,top:-110}}/>
    <div style={{position:'absolute',left:0,right:0,top:0,padding:'16px 20px',background:'#30223e',fontSize:27,color:'#ead2ff',fontWeight:700}}>ตัวอย่างรายการงาน • ภาพจากเครื่องจำลอง</div>
    <div style={{position:'absolute',left:0,right:0,top:880,bottom:0,background:'#171320',padding:30,fontSize:34,lineHeight:1.6}}>{note}<div style={{fontSize:25,color:'#bfa6d4',marginTop:20}}>ภาพประกอบคำอธิบาย ไม่ใช่งานที่รับจริง</div></div>
    {['read','tick','open'].includes(chapter.id)&&<div style={{position:'absolute',left:chapter.id==='tick'?560:150,top:chapter.id==='read'?147:147,width:chapter.id==='tick'?55:440,height:140,border:'5px solid #ffce69',borderRadius:25}}/>}
   </>:<div style={{position:'absolute',width:750,height:1666,transform:'scale(.84)',transformOrigin:'0 0'}}>
    <Video muted src={staticFile('detailed/'+chapter.video)} style={{width:750,height:1666}}/>
    <div style={{position:'absolute',left:0,right:0,top:0,height:91,background:'#171320'}}/>
    {gesture&&<TeachingHand x={x} y={y} pressed={seconds>=gesture.time&&seconds<=gesture.time+.4}/>}
   </div>}
  </div>
  <div style={{position:'absolute',left:70,right:70,top:1680,minHeight:130,display:'grid',placeItems:'center',textAlign:'center',fontSize:42,lineHeight:1.55,fontWeight:650}}>{caption?.text}</div>
  <div style={{position:'absolute',bottom:65,left:70,right:70,color:'#bda7ce',fontSize:27,display:'flex',justifyContent:'space-between'}}><span>ค่อย ๆ ดู แล้วลองทำตาม</span><span>{index+1} / {timeline.scenes.length}</span></div>
 </AbsoluteFill>;
};
export const DetailedFloating:React.FC=()=> <AbsoluteFill>
 {timeline.scenes.map((chapter,index)=><Sequence key={chapter.id} from={chapter.start} durationInFrames={chapter.frames} name={chapter.title}><Scene chapter={chapter} index={index}/></Sequence>)}
 <Audio src={staticFile('detailed/floating-narration.wav')}/>
 <Loop durationInFrames={1071}><Audio src={staticFile('detailed/phantom-original-bed.wav')} volume={.10}/></Loop>
</AbsoluteFill>;
