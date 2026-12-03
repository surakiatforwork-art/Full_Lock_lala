import React from 'react';
import {AbsoluteFill,CanvasImage,Sequence,interpolate,staticFile,useCurrentFrame,useVideoConfig} from 'remotion';
import {Audio} from '@remotion/media';
export const PhantomIntro:React.FC=()=>{
 const f=useCurrentFrame();const {fps}=useVideoConfig();
 return <AbsoluteFill style={{background:'#0e0822',fontFamily:'NotoThai',overflow:'hidden'}}>
  <div style={{position:'absolute',inset:0,background:'radial-gradient(ellipse at 50% 40%, #60279888, transparent 70%)',opacity:interpolate(f,[0,fps,7*fps,8*fps],[0,1,1,0],{extrapolateRight:'clamp'})}}/>
  <div style={{position:'absolute',left:70,right:70,top:320,height:960,overflow:'hidden',borderRadius:65,boxShadow:'0 0 100px #b559ff66',opacity:interpolate(f,[0,.8*fps],[0,1],{extrapolateRight:'clamp'}),scale:interpolate(f,[0,8*fps],[1.1,1],{extrapolateRight:'clamp'})}}><CanvasImage src={staticFile('detailed/phantom-channel.png')} style={{width:1150,position:'absolute',left:-105,top:-94}}/></div>
  <div style={{position:'absolute',top:1420,left:80,right:80,textAlign:'center',color:'#fff',fontSize:58,fontWeight:800,letterSpacing:6,opacity:interpolate(f,[fps,1.8*fps],[0,1],{extrapolateLeft:'clamp',extrapolateRight:'clamp'})}}>PHANToM</div>
  <div style={{position:'absolute',top:1520,left:80,right:80,textAlign:'center',color:'#e2ccff',fontSize:40,fontWeight:600,opacity:interpolate(f,[1.5*fps,2.2*fps],[0,1],{extrapolateLeft:'clamp',extrapolateRight:'clamp'})}}>สอนใช้ Full Lock แบบทำตามได้จริง</div>
  <div style={{position:'absolute',left:220,right:220,top:1620,height:3,background:'linear-gradient(90deg,transparent,#b583f2,transparent)'}}/>
  <Sequence durationInFrames={8*fps}><Audio src={staticFile('detailed/phantom-original-bed.wav')} volume={(frame)=>interpolate(frame,[0,.5*fps,6*fps,8*fps],[0,.7,.7,0],{extrapolateRight:'clamp'})}/></Sequence>
 </AbsoluteFill>;
};
