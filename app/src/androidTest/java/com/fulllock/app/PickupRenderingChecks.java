package com.fulllock.app;

import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Supplier;

/** Exercises only the existing drawable with a synthetic point and local views. No hooks or RPC. */
final class PickupRenderingChecks {
 static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
 static String run(Instrumentation test,Activity activity)throws Exception{
  java.io.File apk=new java.io.File(activity.getCodeCacheDir(),"pickup-renderer.apk");
  if(apk.exists())apk.delete();
  try(var in=activity.getAssets().open("driver-probe.apk");var out=new java.io.FileOutputStream(apk)){in.transferTo(out);}
  apk.setReadOnly();
  ClassLoader loader=new dalvik.system.DexClassLoader(apk.getPath(),activity.getCodeCacheDir().getPath(),null,PickupRenderingChecks.class.getClassLoader());
  Class<?> renderer=loader.loadClass("com.fulllock.probe.PickupTags"),target=loader.loadClass("com.fulllock.probe.PickupTags$Target");
  checkPlacement(loader);
  Constructor<?> ctor=renderer.getDeclaredConstructor(android.content.Context.class);ctor.setAccessible(true);
  Object tags=ctor.newInstance(activity);
  Constructor<?> targetCtor=target.getDeclaredConstructor(View.class,TextView.class,Supplier.class,Supplier.class,View.class);targetCtor.setAccessible(true);
  Method update=renderer.getDeclaredMethod("update",List.class),clear=renderer.getDeclaredMethod("clear"),diagnostics=renderer.getDeclaredMethod("diagnostics");update.setAccessible(true);clear.setAccessible(true);diagnostics.setAccessible(true);
  Field list=renderer.getDeclaredField("tags");list.setAccessible(true);
  FrameLayout[] root={null};TextView[] origin={null};ScrollView[] scroll={null};float[] floor={Float.NEGATIVE_INFINITY};
  test.runOnMainSync(()->{
   scroll[0]=new ScrollView(activity);root[0]=new FrameLayout(activity);root[0].setMinimumHeight(activity.getResources().getDisplayMetrics().heightPixels*4);float d=activity.getResources().getDisplayMetrics().density;
   scroll[0].addView(root[0],new ScrollView.LayoutParams(-1,activity.getResources().getDisplayMetrics().heightPixels*4));
   origin[0]=new TextView(activity);origin[0].setText("ต้นทางทดสอบ");origin[0].setTextSize(18);
   FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2);lp.leftMargin=(int)(20*d);lp.topMargin=(int)(160*d);root[0].addView(origin[0],lp);activity.setContentView(scroll[0]);
  });
  test.waitForIdleSync();android.os.SystemClock.sleep(250);
  String[] result={""};Throwable[] failure={null};RectF[] initial={null};Object[] targetRef={null},tagRef={null};Method[] screenRef={null};
  test.runOnMainSync(()->{try{
   Supplier<PickupCoordinates.Point> point=()->new PickupCoordinates.Point("13.8622","100.4450");
   Object t=targetCtor.newInstance(root[0],origin[0],point,(Supplier<Float>)()->floor[0],root[0]);
   update.invoke(tags,List.of(t));require(((List<?>)list.get(tags)).size()==1,"synthetic tag created");
   Object tag=((List<?>)list.get(tags)).get(0);Method screen=tag.getClass().getDeclaredMethod("screen",boolean.class);screen.setAccessible(true);
   RectF before=(RectF)screen.invoke(tag,false);require(before!=null,"visible origin has visible tag");
   String status=(String)diagnostics.invoke(tags);require(status.contains("missingPoint=0")&&status.contains("visible=1"),"visible diagnostics");require(!status.contains("13.8622")&&!status.contains("100.4450"),"diagnostics exclude coordinates");
   int[] xy=new int[2];origin[0].getLocationOnScreen(xy);require(before.centerY()>=xy[1]&&before.centerY()<=xy[1]+origin[0].getHeight(),"same line as origin");
   Bitmap image=Bitmap.createBitmap(root[0].getWidth(),800,Bitmap.Config.ARGB_8888);root[0].draw(new Canvas(image));image.recycle();
   initial[0]=before;targetRef[0]=t;tagRef[0]=tag;screenRef[0]=screen;scroll[0].scrollTo(0,40);
  }catch(Throwable error){failure[0]=error;}});
  test.waitForIdleSync();android.os.SystemClock.sleep(100);
  test.runOnMainSync(()->{try{
   if(failure[0]!=null)return;
   RectF after=(RectF)screenRef[0].invoke(tagRef[0],false);require(scroll[0].getScrollY()>0,"fixture actually scrolls");require(after!=null&&Math.abs((initial[0].top-after.top)-scroll[0].getScrollY())<2,"tag follows scroll after next frame: before="+initial[0]+" after="+after+" scroll="+scroll[0].getScrollY());
   floor[0]=Float.POSITIVE_INFINITY;require(screenRef[0].invoke(tagRef[0],false)==null,"tag hidden below header floor");require(((String)diagnostics.invoke(tags)).contains("hidden=1"),"clipped geometry distinguished from missing data");floor[0]=Float.NEGATIVE_INFINITY;
   update.invoke(tags,List.of(targetRef[0]));require(((List<?>)list.get(tags)).size()==1,"refresh does not duplicate tag");
   Object missing=targetCtor.newInstance(root[0],origin[0],(Supplier<PickupCoordinates.Point>)()->null,(Supplier<Float>)()->floor[0],root[0]);
   update.invoke(tags,List.of(missing));require(((String)diagnostics.invoke(tags)).contains("missingPoint=1"),"missing point classified");require(((List<?>)list.get(tags)).isEmpty(),"stale point removed when data disappears");
   update.invoke(tags,List.of(targetRef[0]));require(((List<?>)list.get(tags)).size()==1,"tag recovers after valid data returns");
   clear.invoke(tags);require(((List<?>)list.get(tags)).isEmpty(),"cleanup removes tag");
   require(((String)diagnostics.invoke(tags)).contains("requested=0,missingPoint=0,created=0"),"clear resets diagnostics");
   result[0]="PASS placement (48 assertions), synthetic drawing, scroll, clipping, diagnostics privacy, missing/recovered data and cleanup; scrollY="+scroll[0].getScrollY();
  }catch(Throwable error){failure[0]=error;}});
  if(failure[0]!=null)throw new AssertionError("Renderer check failed: "+failure[0],failure[0]);return result[0];
 }
 private static void checkPlacement(ClassLoader loader)throws Exception{
  Class<?> placement=loader.loadClass("com.fulllock.probe.CardInfoPlacement");
  Method single=placement.getDeclaredMethod("single",List.class,float.class,float.class,float.class,float.class,float.class,float.class);single.setAccessible(true);
  Method row=placement.getDeclaredMethod("row",List.class,float.class,float.class,float.class,float.class,float.class);row.setAccessible(true);
  for(float density:new float[]{1f,2f,3f})for(float width:new float[]{220f,360f})for(float labelWidth:new float[]{88f,94f}){
   List<RectF> used=new ArrayList<>();RectF blocked=new RectF(0,180*density,width*density,230*density);used.add(blocked);
   require(row.invoke(null,new ArrayList<>(used),180*density,labelWidth*density,38*density,width*density,density)==null,"crowded primary row fixture");
   RectF fallback=(RectF)single.invoke(null,used,180*density,260*density,labelWidth*density,38*density,width*density,density);
   require(fallback!=null&&!RectF.intersects(fallback,blocked)&&fallback.bottom<=260*density&&fallback.top>=48*density,"single label falls back inside card without overlap");
   List<RectF> full=new ArrayList<>(List.of(new RectF(0,0,width*density,300*density)));
   require(single.invoke(null,full,180*density,260*density,labelWidth*density,38*density,width*density,density)==null,"no space never covers content");
   List<RectF> free=new ArrayList<>();RectF first=(RectF)single.invoke(null,free,100*density,260*density,labelWidth*density,38*density,width*density,density);
   RectF second=(RectF)single.invoke(null,free,100*density,260*density,labelWidth*density,38*density,width*density,density);
   require(first!=null&&second!=null&&!RectF.intersects(first,second),"reservations keep labels separate");
  }
 }
}
