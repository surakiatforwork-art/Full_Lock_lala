package com.fulllock.app;
import android.app.*;import android.os.*;import android.content.*;
/** Read-only by default. Explicit mode=click/auto opens ONE detail page and never accepts work. */
public class ScreenReaderChecks extends Instrumentation {
 private String mode;public void onCreate(Bundle args){super.onCreate(args);mode=args==null?"read":args.getString("mode","read");start();}
 public void onStart(){Bundle out=new Bundle();int code=-1;var c=getTargetContext();try{
  Store.prefs(c).edit().putBoolean("enabled",false).commit();c.getSharedPreferences("root_research",0).edit().putBoolean("enabled",true).putBoolean("screenViews",true).commit();
  c.startActivity(new Intent().setComponent(new ComponentName(JobListener.DRIVER,"com.deliverysdk.driver.splash.MainActivity")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  long until=SystemClock.elapsedRealtime()+30000;while(ScreenActions.firstVisible().isEmpty()&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(100);
  if(ScreenActions.firstVisible().isEmpty())throw new AssertionError("No complete card observed");out.putString("screen",DriverBridge.screenSummary());
  String before=ScreenActions.metrics();int countBefore=ScreenActions.clickedCount();
  if(mode.equals("click")){if(!ScreenActions.request(c,ScreenActions.firstVisible()))throw new AssertionError("Manual request rejected");}
  else if(mode.equals("auto")||mode.equals("repeat"))Store.prefs(c).edit().putBoolean("enabled",true).commit();
  if(mode.equals("click")||mode.equals("auto")||mode.equals("repeat")){until=SystemClock.elapsedRealtime()+10000;while(ScreenActions.metrics().equals(before)&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(50);out.putString("latency",ScreenActions.metrics());if(ScreenActions.metrics().equals(before)&&mode.equals("auto")&&ScreenActions.firstMatching().isEmpty())out.putString("auto_skip","No card meets current profile: correctly did not click");else if(ScreenActions.metrics().equals(before)||!ScreenActions.metrics().contains("ส่งคลิกแล้ว"))throw new AssertionError("No successful direct click");}
  else {SystemClock.sleep(1200);if(!ScreenActions.metrics().equals(before))throw new AssertionError("Clicked while stopped");}
  if(mode.equals("repeat")){
   until=SystemClock.elapsedRealtime()+5000;while(!ScreenActions.firstVisible().isEmpty()&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(50);
   if(!ScreenActions.firstVisible().isEmpty())throw new AssertionError("Detail page not observed; do not press Back blindly");
   if(!getUiAutomation().performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))throw new AssertionError("Back failed");
   until=SystemClock.elapsedRealtime()+10000;while(ScreenActions.clickedCount()<countBefore+2&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(50);
   if(ScreenActions.clickedCount()<countBefore+2)throw new AssertionError("Did not reopen a matching visible card on return");out.putInt("detailOpens",ScreenActions.clickedCount()-countBefore);
  }
  out.putString("result","PASS "+mode+"; no accept/swipe action");
 }catch(Throwable e){code=0;out.putString("failure",e.toString());}finally{Store.prefs(c).edit().putBoolean("enabled",false).commit();}finish(code,out);}
}
