package com.fulllock.app;
import android.content.Context;import android.os.*;import org.json.*;import java.util.*;
/** Detail return is authorized again against a fresh snapshot. */
final class DetailActions {
 private static final DetailReturnGuard guard=new DetailReturnGuard();private static String token="",nonce="",lastRules="";private static long seen;private static boolean ready;
 static synchronized void arm(JobParser.Job job){arm(job,"");}
 static synchronized void arm(JobParser.Job job,String reference){guard.arm(job,reference,SystemClock.elapsedRealtime());token="";nonce="";ready=false;}
 static synchronized void cancel(){AutoAcceptActions.cancel();guard.cancel();ready=false;nonce="";}
 static synchronized void left(){NotificationOpener.detailLeft();AutoAcceptActions.left();guard.left();ready=false;nonce="";}
 static synchronized Bundle snapshot(Context c,JSONObject s,long at)throws JSONException{
  Bundle out=ScreenActions.controls(c);if(at<seen||at-seen>500)guard.resetWait();var cards=ScreenCardParser.parse(s.getJSONArray("nodes"));ArrayList<String> matches=new ArrayList<>();ready=false;
  if(cards.size()!=1){AutoAcceptActions.cancel();guard.resetWait();out.putStringArrayList("matched",matches);return out;}
  var card=cards.get(0);if(BuildConfig.DEVICE_NOTIFICATION_CHECKS)try{Class.forName("com.fulllock.app.DeviceNotificationChecks").getMethod("capture",ScreenCardParser.Card.class,String.class,long.class).invoke(null,card,s.optString("detailJobRef"),at);}catch(Exception ignored){}NotificationOpener.detailObserved(c,card.job(),s.optString("detailJobRef"),at);JSONObject rules=Store.ruleData(c);String base=RootRules.baseRejection(rules,card),extra=RootRules.rejection(rules,card,card.routeKm());boolean complete=s.optBoolean("detailComplete");boolean rejected=RootRules.definiteRejection(rules,card,s.optBoolean("detailServicesKnown"))!=null;boolean match=complete&&base==null&&extra==null;
  NotificationOpener.detailEvaluated(c,card.job(),s.optString("detailJobRef"),complete||rejected,s.optString("detailBoostAttempt"));out.putString("detailReadBoost",NotificationOpener.burstToken(c));
  AutoAcceptActions.observe(c,card,match,at,out);if(match)matches.add(card.token());out.putStringArrayList("matched",matches);
  String currentRules=rules.toString();if(!lastRules.equals(currentRules)){guard.resetWait();lastRules=currentRules;}
  boolean enabled=out.getBoolean("auto")&&DriverBridge.viewsEnabled(c)&&rules.optBoolean("rootDetailReturnOn",true);
  ready=guard.evaluate(card.job(),card.token(),complete||rejected,rejected,enabled,SystemClock.elapsedRealtime(),Math.max(0,Math.min(20,rules.optInt("rootDetailReturnSeconds",3)))*1000L,s.optString("detailJobRef"));token=card.token();seen=at;
  if(ready){if(nonce.isEmpty())nonce=UUID.randomUUID().toString();out.putString("detailBackToken",token);out.putString("nonce",nonce);}else nonce="";
  return out;
 }
 static synchronized Bundle permit(Context c,Bundle b){Bundle out=new Bundle();long now=SystemClock.elapsedRealtime();if(ready&&token.equals(b.getString("token"))&&nonce.equals(b.getString("nonce"))&&now-seen<=300&&now>=seen&&lastRules.equals(Store.ruleData(c).toString())&&DriverBridge.viewsEnabled(c)&&Store.prefs(c).getBoolean("enabled",false)&&Store.prefs(c).getBoolean("rootDetailReturnOn",true)&&!Updates.blocked(c)){out.putBoolean("allow",true);guard.consume();ready=false;nonce="";}return out;}
}
