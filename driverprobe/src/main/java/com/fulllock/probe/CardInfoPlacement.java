package com.fulllock.probe;

import android.graphics.RectF;
import java.util.List;

/** Geometry only: reserves space without covering existing card content. */
final class CardInfoPlacement {
 static RectF row(List<RectF> used,float y,float w,float h,float width,float d){
  if(!Float.isFinite(y))return null;
  for(float x=12*d;x+w<=width-10*d;x+=6*d){
   RectF candidate=new RectF(x,y,x+w,y+h);
   if(reserve(used,candidate,d))return candidate;
  }
  return null;
 }
 static RectF across(List<RectF> used,float y,float w,float h,float width,float d){
  for(float top=y;top>=48*d;top-=6*d){RectF candidate=row(used,top,w,h,width,d);if(candidate!=null)return candidate;}
  return null;
 }
 static RectF single(List<RectF> used,float rowY,float floor,float w,float h,float width,float d){
  RectF candidate=Float.isFinite(rowY)&&rowY>=48*d&&rowY+h<=floor?row(used,rowY,w,h,width,d):null;
  return candidate!=null?candidate:across(used,floor-h-2*d,w,h,width,d);
 }
 private static boolean reserve(List<RectF> used,RectF candidate,float d){
  RectF clearance=new RectF(candidate);clearance.inset(-3*d,-2*d);
  for(RectF occupied:used)if(RectF.intersects(occupied,clearance))return false;
  used.add(candidate);return true;
 }
}
