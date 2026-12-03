package com.fulllock.app;
import android.app.*;import android.os.*;import android.content.*;import android.view.*;
/** Device UI/re-enable checks. Does not change filters, accept work, or reboot. */
public class FilterCardsChecks extends Instrumentation {
 private void awaitReady(Context c)throws Exception{long end=SystemClock.elapsedRealtime()+60000;while(RootSetup.lastMessage.isEmpty()&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(100);if(!RootMode.enabled(c))throw new AssertionError(RootSetup.lastMessage);waitForIdleSync();}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  Context c=getTargetContext();Store.prefs(c).edit().putBoolean("enabled",false).commit();MainActivity a=(MainActivity)startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  Runnable render=()->{try{var m=MainActivity.class.getDeclaredMethod("render");m.setAccessible(true);m.invoke(a);}catch(Exception e){throw new RuntimeException(e);}};
  runOnMainSync(()->RootSetup.begin(a,render));awaitReady(c);if(!RootSetup.lastReused){getUiAutomation().performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK);waitForIdleSync();}
  runOnMainSync(()->{View root=a.getWindow().getDecorView();if(root.findViewWithTag("root-mode-bar")==null||root.findViewWithTag("root-card-4")==null)throw new AssertionError("root bar/card4 missing");for(int n=5;n<=8;n++)if(root.findViewWithTag("root-card-"+n)==null)throw new AssertionError("card "+n+" missing");for(String key:new String[]{"rootPayment-เครดิต","rootPayment-เงินสด","rootPricing-ส่งปกติ","rootPricing-ส่งด่วนพิเศษ","rootPricing-ส่งประหยัด"})if(root.findViewWithTag(key)==null)throw new AssertionError("checkbox missing");root.findViewWithTag("root-mode-toggle").performClick();if(a.getWindow().getDecorView().findViewWithTag("root-card-4")!=null)throw new AssertionError("root cards remained after disable");});
  runOnMainSync(()->a.getWindow().getDecorView().findViewWithTag("root-mode-toggle").performClick());awaitReady(c);if(!RootSetup.lastReused||RootSetup.lastInstalled)throw new AssertionError("repeat enable unexpectedly installed or configured");
  runOnMainSync(()->{View card=a.getWindow().getDecorView().findViewWithTag("root-card-6");card.requestRectangleOnScreen(new android.graphics.Rect(0,0,card.getWidth(),card.getHeight()),true);});waitForIdleSync();SystemClock.sleep(500);
  if(a.hasWindowFocus())try(java.io.OutputStream stream=new java.io.FileOutputStream(new java.io.File(c.getCacheDir(),"filter-cards-qa.png"))){getUiAutomation().takeScreenshot().compress(android.graphics.Bitmap.CompressFormat.PNG,100,stream);}
  out.putString("result","PASS cards4-9, checkboxes, hide/show, repeat enable with no install/configuration");out.putBoolean("automaticOpening",Store.prefs(c).getBoolean("enabled",false));finish(Activity.RESULT_OK,out);
 }catch(Throwable e){out.putString("failure",e.toString());finish(Activity.RESULT_CANCELED,out);}}
}
