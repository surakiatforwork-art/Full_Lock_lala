import React from 'react';
import {interpolate,useCurrentFrame,useVideoConfig} from 'remotion';
/** Finger tip is anchored at (18, 15), used as a touch coordinate. */
export const TeachingHand:React.FC<{x:number;y:number;pressed?:boolean}>=({x,y,pressed=false})=>{
 const f=useCurrentFrame();const {fps}=useVideoConfig();
 return <div style={{position:'absolute',left:x-18,top:y-15,width:220,height:295,filter:'drop-shadow(7px 14px 8px #0004)',scale:pressed? .93:1,transformOrigin:'18px 15px',rotate:y>1200?'180deg':'0deg',pointerEvents:'none'}}>
  {pressed&&<div style={{position:'absolute',left:-24,top:-27,width:84,height:84,borderRadius:'50%',border:'5px solid #ffbf4c',background:'#ffbf4c22',scale:interpolate(f%(fps/2),[0,fps/2],[.6,1.25])}}/>}
  <svg viewBox="0 0 220 295" width="220" height="295" aria-label="มือสาธิตแตะหน้าจอ"><defs><linearGradient id="handSkin" x1="0" x2="1"><stop stopColor="#f4bd91"/><stop offset=".48" stopColor="#ffe0bc"/><stop offset="1" stopColor="#dc966e"/></linearGradient></defs><path d="M73 285 C71 251 51 235 43 216 L8 157 C-1 142 7 128 18 132 L50 164 L10 35 C2 4 29 -7 39 20 L75 124 L69 85 C67 66 88 61 97 81 L109 114 L106 95 C105 76 127 76 134 96 L145 126 L145 112 C146 95 165 98 171 114 L198 191 C209 223 189 246 188 285 Z" fill="url(#handSkin)" stroke="#9e634b" strokeWidth="3" strokeLinejoin="round"/><path d="M16 21 Q24 11 32 22 L39 43 Q27 48 21 39Z" fill="#fff0de" opacity=".8"/><path d="M75 125 L83 148 M109 115 L115 143 M145 127 L151 150 M51 165 Q74 177 83 204 M79 228 Q119 216 160 235" fill="none" stroke="#bb7a57" strokeWidth="3" strokeLinecap="round" opacity=".65"/><path d="M74 271 L189 271 L189 294 L74 294Z" fill="#5a249a"/><path d="M74 271 L189 271" stroke="#ad77e7" strokeWidth="7"/></svg>
 </div>;
};
