package com.fulllock.app;
import android.app.*;import android.os.*;import android.content.*;import android.widget.*;
/** Legacy runner name retained for local QA commands. */
public class PickupTesterChecks extends Instrumentation {
 private boolean render;
 public void onCreate(Bundle args){render=args!=null&&"true".equals(args.getString("render"));super.onCreate(args);start();}
 public void onStart(){Bundle result=new Bundle();int status=Activity.RESULT_OK;Activity activity=null;try{
  Context c=getTargetContext();if(!c.getPackageName().endsWith(".qa"))throw new AssertionError("QA only");
  Store.prefs(c).edit().putBoolean("permissionsReviewed",true).putBoolean("usageIntroSeen",true).putBoolean("enabled",false).putBoolean("cardShowPickup",false).commit();
  activity=startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();final MainActivity a=(MainActivity)activity;
  if(render){result.putString("result",PickupRenderingChecks.run(this,a));finish(status,result);return;}
  runOnMainSync(()->{try{LinearLayout layout=new LinearLayout(a);layout.setOrientation(1);a.setContentView(layout);var method=MainActivity.class.getDeclaredMethod("cardOverlaySettings",LinearLayout.class);method.setAccessible(true);method.invoke(a,layout);Switch control=layout.findViewWithTag("cardShowPickup");control.setChecked(true);if(!Store.prefs(c).getBoolean("cardShowPickup",false))throw new AssertionError("display still gated");if(ScreenActions.controls(c).getBoolean("pickupActionEnabled")!=PickupCopyAccess.available(c))throw new AssertionError("copy capability mismatch");control.setChecked(false);}catch(Exception e){throw new RuntimeException(e);}});
  result.putString("result","PASS display without password and companion copy capability");
 }catch(Throwable e){status=Activity.RESULT_CANCELED;result.putString("failure",e.toString());}finally{Activity a=activity;if(a!=null)runOnMainSync(a::finish);}finish(status,result);}
}
