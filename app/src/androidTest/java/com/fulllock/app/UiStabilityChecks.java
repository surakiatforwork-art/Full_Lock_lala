package com.fulllock.app;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;
/** Own QA process only. Never changes Driver state or opens a real notification. */
public final class UiStabilityChecks extends Instrumentation {
 private int n;private MainActivity activity;
 private void check(boolean ok,String message){n++;if(!ok)throw new AssertionError(message);}
 private View root(){return activity.getWindow().getDecorView();}
 private void settle(){waitForIdleSync();SystemClock.sleep(500);waitForIdleSync();}
 private void repaint(){try{var method=MainActivity.class.getDeclaredMethod("render");method.setAccessible(true);method.invoke(activity);}catch(Exception e){throw new RuntimeException(e);}}
 public void onCreate(Bundle args){super.onCreate(args);start();}
 public void onStart(){Bundle out=new Bundle();int status=Activity.RESULT_OK;try{
  Context c=getTargetContext();if(!c.getPackageName().endsWith(".qa"))throw new AssertionError("QA only");var prefs=Store.prefs(c);prefs.edit().putBoolean("permissionsReviewed",true).putBoolean("usageIntroSeen",true).putBoolean("enabled",false).putBoolean("rootPriorityOn",true).putBoolean("rootServicesOn",true).putInt("filterScrollY",0).commit();RootMode.setEnabled(c,true);
  activity=(MainActivity)startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));settle();int[] before={0};
  runOnMainSync(()->{prefs.edit().putString("origins","บางพูด,คลองสาม,คลองสามประเวศ,กรุงเทพมหานคร,มหาสวัสดิ์,บางกระสอ,สวนหลวง,ลาดพร้าว,ประชาธิปัตย์,ทุ่งสองห้อง").commit();repaint();});settle();
  runOnMainSync(()->{ScrollView tags=root().findViewWithTag("area-tags-origins");check(tags!=null,"area tags exist");check(tags.getChildAt(0).getHeight()>tags.getHeight(),"area names scroll inside bounded viewport");check(tags.getHeight()<=Math.round(76*activity.getResources().getDisplayMetrics().density),"area viewport limited");CheckBox credit=root().findViewWithTag("rootPayment-เครดิต");check(credit.getText() instanceof android.text.Spanned && ((android.text.Spanned)credit.getText()).getSpans(0,credit.length(),android.text.style.ImageSpan.class).length==1,"credit wallet icon");CheckBox cash=root().findViewWithTag("rootPayment-เงินสด");check(cash.getText() instanceof android.text.Spanned && ((android.text.Spanned)cash.getText()).getSpans(0,cash.length(),android.text.style.ImageSpan.class).length==1,"cash banknote icon");});

  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");scroll.scrollTo(0,850);before[0]=scroll.getScrollY();check(before[0]>0,"filter can scroll");repaint();});settle();
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");check(Math.abs(scroll.getScrollY()-before[0])<=4,"filter position after render: "+scroll.getScrollY()+" expected "+before[0]);prefs.edit().putBoolean("invertText",!prefs.getBoolean("invertText",false)).apply();});settle();
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");check(Math.abs(scroll.getScrollY()-before[0])<=4,"filter position after theme switch");root().findViewWithTag("open-menu").performClick();root().findViewWithTag("theme-menu").performClick();});settle();
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");scroll.scrollTo(0,500);before[0]=scroll.getScrollY();check(before[0]>0,"theme can scroll");((Switch)root().findViewWithTag("rootOverlayRgb")).toggle();});settle();
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");check(Math.abs(scroll.getScrollY()-before[0])<=4,"theme position after switch");root().findViewWithTag("open-menu").performClick();root().findViewWithTag("transition-toggle").performClick();root().findViewWithTag("auto-accept-expand").performClick();});settle();
  runOnMainSync(()->{ScrollView drawer=root().findViewWithTag("drawer-scroll");drawer.scrollTo(0,400);before[0]=drawer.getScrollY();check(before[0]>0,"drawer can scroll");prefs.edit().putInt("themeColor",0xFF16845A).apply();});settle();
  runOnMainSync(()->{ScrollView drawer=root().findViewWithTag("drawer-scroll");check(drawer!=null,"drawer retained after recolor");check(Math.abs(drawer.getScrollY()-before[0])<=4,"drawer scroll retained");check(root().findViewWithTag("transition-settings").getVisibility()==View.VISIBLE,"floating dropdown retained");check(root().findViewWithTag("auto-accept-options").getVisibility()==View.VISIBLE,"auto-accept dropdown retained");drawer.scrollTo(0,0);((Switch)root().findViewWithTag("root-mode-toggle")).setChecked(false);});settle();
  runOnMainSync(()->{check(root().findViewWithTag("drawer-scroll")!=null,"drawer must stay open after root off");check(!((Switch)root().findViewWithTag("root-mode-toggle")).isChecked(),"root off saved");activity.onBackPressed();});settle();
  runOnMainSync(()->{check(root().findViewWithTag("drawer-scroll")==null,"back removes drawer after exit transition");activity.onBackPressed();});settle();
  runOnMainSync(()->{RootMode.setEnabled(c,true);repaint();});settle();
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");scroll.scrollTo(0,700);before[0]=scroll.getScrollY();root().findViewWithTag("open-menu").performClick();root().findViewWithTag("root-read-expand").performClick();});settle();
  ActivityMonitor monitor=addMonitor(MainActivity.class.getName(),null,false);runOnMainSync(()->activity.recreate());Activity recreated=waitForMonitorWithTimeout(monitor,5000);check(recreated instanceof MainActivity,"activity recreation");activity=(MainActivity)recreated;settle();removeMonitor(monitor);
  runOnMainSync(()->{ScrollView scroll=root().findViewWithTag("page-scroll");check(Math.abs(scroll.getScrollY()-before[0])<=4,"filter position after recreation: "+scroll.getScrollY());check(root().findViewWithTag("drawer-scroll")!=null,"drawer retained after recreation");check(root().findViewWithTag("root-read-options").getVisibility()==View.VISIBLE,"root dropdown retained after recreation");activity.finish();});
  out.putString("result",n+" scroll/menu/theme/root/recreation checks passed");
 }catch(Throwable error){status=Activity.RESULT_CANCELED;out.putString("failure",error.toString());}finish(status,out);}
}
