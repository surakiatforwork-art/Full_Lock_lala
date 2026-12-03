package com.fulllock.app;
import android.app.*;import android.content.*;import android.os.*;import java.util.UUID;import java.util.concurrent.*;
/** Owns only a live Driver notification action. No accept action or arbitrary component can be supplied. */
final class NotificationOpener {
 private static final Handler main=new Handler(Looper.getMainLooper());private static final NotificationOpenGuard guard=new NotificationOpenGuard();
 private static final ExecutorService rootWorker=Executors.newSingleThreadExecutor(r->new Thread(r,"FullLock-notification-open"));
 private static volatile PendingIntent action;private static volatile Context context;private static boolean rootRequired;private static volatile String expectedUuid="";
 private static volatile boolean boost,boostVisited;private static volatile long boostAt;
 static String burstToken(Context c){return boost&&rootRequired&&DriverBridge.viewsEnabled(c)&&permitted(c)&&SystemClock.elapsedRealtime()>=boostAt&&SystemClock.elapsedRealtime()-boostAt<20000?guard.token():"";}
 static void detailEvaluated(Context c,JobParser.Job job,String ref,boolean settled,String attempt){if(!boost||!guard.token().equals(attempt))return;boostVisited=true;if(!guard.targets(job,ref)||settled)boost=false;}
 static void detailLeft(){if(boostVisited)boost=false;}
 private static volatile String openingKey="";private static volatile long openingTime;
 static boolean protects(String key,long time){return waiting()&&openingKey.equals(key)&&openingTime==time;}
 static String protectedKey(){return waiting()?openingKey:"";}
 static long protectedTime(){return waiting()?openingTime:0;}
 static void send(Context c,PendingIntent intent)throws PendingIntent.CanceledException{
  if(!AppIntegrity.trusted(c)||Updates.blocked(c))throw new SecurityException("Official current Full Lock required");
  if(Build.VERSION.SDK_INT>=34){ActivityOptions options=ActivityOptions.makeBasic();options.setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);intent.send(c,0,null,null,null,null,options.toBundle());}else intent.send();
 }
 private static boolean permitted(Context c){return AppIntegrity.trusted(c)&&Store.prefs(c).getBoolean("enabled",false)&&!Updates.blocked(c)&&JobListener.connected;}
 static String pendingUuid(){var state=guard.state();return state==NotificationOpenGuard.State.REQUESTED||state==NotificationOpenGuard.State.DISPATCHED?expectedUuid:"";}
 static synchronized boolean waiting(){return guard.state()==NotificationOpenGuard.State.REQUESTED||guard.state()==NotificationOpenGuard.State.DISPATCHED;}
 static synchronized void open(Context source,PendingIntent intent,JobParser.Job job,String key,long postTime,String title,String text,String uuid){
  if(!permitted(source)||intent==null)return;cancel(source);Context c=source.getApplicationContext();context=c;
  if(!JobListener.DRIVER.equals(intent.getCreatorPackage())){Store.log(c,title,text,false,"เปิดงานนี้ไม่ได้",key,postTime);return;}
  String token=UUID.randomUUID().toString().replace("-","");expectedUuid=uuid==null||uuid.length()>128?"":uuid;guard.begin(token,job,JobReference.hash(expectedUuid),SystemClock.elapsedRealtime());rootRequired=DriverBridge.viewsEnabled(c);openingKey=key;openingTime=postTime;action=intent;Store.logOpening(c,title,text,key,postTime,token);
  boost=false;boostVisited=false;
  if(DriverBridge.viewsEnabled(c))DetailActions.arm(job,JobReference.hash(expectedUuid));
  main.postDelayed(()->timeout(c,token),20000);
  if(rootRequired){rootWorker.execute(()->launchOwnActivity(c,token));}else dispatch(c,token);
 }
 // Root starts a fixed, non-exported activity in our own package. The PendingIntent stays in this process.
 private static void launchOwnActivity(Context c,String token){
  if(!guard.awaiting(token,SystemClock.elapsedRealtime()))return;
  try{if(!"com.fulllock.app".equals(c.getPackageName())||!RootMode.enabled(c)||!AppIntegrity.trusted(c)||!permitted(c))throw new SecurityException("Opening disabled");
   String command="am start --user 0 -n com.fulllock.app/.NotificationOpenActivity --es openToken "+token+" --activity-no-animation";
   java.lang.Process process=new ProcessBuilder("su","-M","-c",command).redirectErrorStream(true).start();Thread drain=new Thread(()->{try(var in=process.getInputStream()){byte[] b=new byte[1024];while(in.read(b)!=-1){}}catch(Exception ignored){}},"notification-open-output");drain.setDaemon(true);drain.start();
   if(!process.waitFor(6,TimeUnit.SECONDS)){process.destroyForcibly();throw new java.io.IOException("Opening timeout");}if(process.exitValue()!=0)throw new java.io.IOException("Opening failed");
  }catch(Exception e){main.post(()->launchFailed(c,token,e));}
 }
 static synchronized void dispatch(Context c,String token){
  if(!permitted(c)||(rootRequired&&!DriverBridge.viewsEnabled(c))){cancel(c);return;}if(!guard.claim(token,SystemClock.elapsedRealtime()))return;PendingIntent intent=action;action=null;
  try{if(intent==null)throw new PendingIntent.CanceledException();send(c,intent);boost=rootRequired;boostAt=SystemClock.elapsedRealtime();Store.openingStatus(c,token,false,"ส่งคำสั่งเปิดแล้ว");}catch(PendingIntent.CanceledException|SecurityException error){if(guard.failDispatched(token)){DetailActions.cancel();Store.openingStatus(c,token,false,error instanceof PendingIntent.CanceledException?"งานหมดอายุแล้ว":"ระบบไม่อนุญาตให้เปิดงาน");}}
 }
 static void detailObserved(Context source,JobParser.Job job,String reference,long observedAt){Context c=source.getApplicationContext();main.post(()->confirm(c,job,reference,observedAt));}
 private static synchronized void confirm(Context c,JobParser.Job job,String reference,long observedAt){if(guard.confirm(job,reference,observedAt,SystemClock.elapsedRealtime()))Store.openingStatus(c,guard.token(),true,"เปิดหน้างานแล้ว");}
 private static synchronized void timeout(Context c,String token){if(guard.expire(token,SystemClock.elapsedRealtime())){boost=false;action=null;Store.openingStatus(c,token,false,"ยังยืนยันการเปิดไม่ได้");if(rootRequired)AppIssues.record(c,"OPEN_TIMEOUT",null,true);DetailActions.cancel();}}
 private static synchronized void launchFailed(Context c,String token,Throwable error){if(guard.failBeforeDispatch(token)){AppIssues.record(c,"OPEN_LAUNCH",error,true);action=null;DetailActions.cancel();Store.openingStatus(c,token,false,"ยังยืนยันการเปิดไม่ได้ · แตะแจ้งเตือนเพื่อเปิด");}}
 static synchronized void cancel(Context source){boost=false;boostVisited=false;if(guard.cancel()){action=null;Context c=context!=null?context:source.getApplicationContext();Store.openingStatus(c,guard.token(),false,"ยกเลิกการเปิดงาน");}DetailActions.cancel();}
}
