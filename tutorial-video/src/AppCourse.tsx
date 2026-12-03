import React from "react";
import {AbsoluteFill,Sequence,Loop,staticFile,useCurrentFrame,interpolate} from "remotion";
import {Audio,Video} from "@remotion/media";
import core from "./complete-core-timeline.json";
import imported from "./complete-import-timeline.json";

type SceneData=typeof core.scenes[number];
const Phone:React.FC<{videos:string[],frames:number}>=({videos,frames})=>{
 const slots=videos.length;
 return <div style={{position:"absolute",left:225,top:262,width:630,height:1400,borderRadius:40,overflow:"hidden",border:"3px solid #70508d",boxShadow:"0 0 70px #64279c44",background:"#1b132a"}}>
 {videos.map((file,i)=>{
   const start=Math.floor(frames*i/slots),end=Math.floor(frames*(i+1)/slots);
   return <Sequence key={file} from={start} durationInFrames={end-start} layout="none"><Video src={staticFile("detailed/"+file)} loop muted style={{width:630,height:1400,objectFit:"cover"}}/></Sequence>;
 })}
 <div style={{position:"absolute",left:0,right:0,top:0,height:45,background:"#171320"}}/>
 </div>;
};
const Page:React.FC<{scene:SceneData,index:number,total:number,group:string}>=({scene,index,total,group})=>{
 const sec=useCurrentFrame()/30;
 const caption=scene.captions.find(c=>sec*1000>=c.startMs && sec*1000<c.endMs);
 const t=interpolate(useCurrentFrame(),[0,12],[0,1],{extrapolateRight:"clamp"});
 return <AbsoluteFill style={{background:"#100c1c",fontFamily:"NotoThai",color:"white"}}>
  <div style={{position:"absolute",left:70,right:70,top:66,fontSize:27,color:"#d6b7ff",display:"flex",justifyContent:"space-between"}}><b>PHANToM</b><span>{group==="core"?"เริ่มใช้งาน Full Lock":"นำเข้าโปรไฟล์"}</span></div>
  <div style={{position:"absolute",left:70,right:70,top:132,fontWeight:800,fontSize:scene.title.length>26?47:58,lineHeight:1.35,opacity:t}}>{scene.title}</div>
  <Phone videos={scene.videos} frames={scene.frames}/>
  {scene.id==="permissions"&&<div style={{position:"absolute",left:235,right:235,top:1490,padding:13,background:"#33223c",borderRadius:16,textAlign:"center",fontSize:22}}>บางหน้าสิทธิ์ไม่สามารถบันทึกหน้าจอได้ • ขึ้นอยู่กับรุ่นมือถือ</div>}
  {scene.id==="install"&&<div style={{position:"absolute",left:235,right:235,top:1490,padding:13,background:"#432836",borderRadius:16,textAlign:"center",fontSize:22}}>หาก Play Protect แจ้งเตือน ให้หยุดและตรวจสอบแหล่งที่มา</div>}
  <div style={{position:"absolute",left:74,right:74,top:1680,minHeight:135,display:"grid",placeItems:"center",textAlign:"center",fontSize:40,lineHeight:1.55,fontWeight:650}}>{caption?.text||" "}</div>
  <div style={{position:"absolute",bottom:65,left:70,right:70,display:"flex",justifyContent:"space-between",color:"#baa5ca",fontSize:25}}><span>ภาพจากแอปจริง • โปรไฟล์สาธิต</span><span>{index+1} / {total}</span></div>
 </AbsoluteFill>;
};
export const AppCourse:React.FC<{group:"core"|"import"}>=({group})=>{
 const timeline=group==="core"?core:imported;
 return <AbsoluteFill>
  {timeline.scenes.map((scene,i)=><Sequence key={scene.id} name={scene.title} from={scene.start} durationInFrames={scene.frames}>
    <Page scene={scene} index={i} total={timeline.scenes.length} group={group}/>
    <Sequence from={18}><Audio src={staticFile("detailed/"+scene.audio)}/></Sequence>
  </Sequence>)}
  <Loop durationInFrames={1071}><Audio src={staticFile("detailed/phantom-original-bed.wav")} volume={0.095}/></Loop>
 </AbsoluteFill>;
};
