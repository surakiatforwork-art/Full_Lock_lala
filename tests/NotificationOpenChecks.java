package com.fulllock.app;
import java.util.*;import org.json.*;
public final class NotificationOpenChecks {
 static int n;static void check(boolean ok){n++;if(!ok)throw new AssertionError("check "+n);}
 static JobParser.Job job(String destination){return JobParser.parse("[ขนส่งสินค้า] บางเขน > "+destination,"ขนส่งทันที ฿100 + ฿5");}
 public static void main(String[] args)throws Exception{
  var a=job("สีลม");var b=job("บางรัก");String first="a".repeat(32),second="b".repeat(32);var g=new NotificationOpenGuard();
  check(g.state()==NotificationOpenGuard.State.IDLE);g.begin(first,a,100);check(g.awaiting(first,100));check(!g.awaiting(second,100));check(!g.claim(first,99));check(!g.confirm(a,100,100));check(g.claim(first,110));check(!g.claim(first,111));check(g.state()==NotificationOpenGuard.State.DISPATCHED);
  check(!g.confirm(a,109,200));check(!g.confirm(a,201,200));check(!g.confirm(a,110,700));check(!g.confirm(b,200,200));check(g.confirm(a,200,200));check(!g.expire(first,20100));check(!g.cancel());
  g.begin(first,a,100);check(!g.claim(first,8101));check(!g.expire(second,20100));check(g.expire(first,20100));check(g.state()==NotificationOpenGuard.State.UNCONFIRMED);check(!g.confirm(a,20100,20100));
  g.begin(first,a,100);g.begin(second,b,200);check(!g.claim(first,201));check(g.claim(second,201));check(!g.failBeforeDispatch(second));check(g.failDispatched(second));check(!g.confirm(b,202,202));
  g.begin(first,a,100);check(g.failBeforeDispatch(first));check(!g.claim(first,101));g.begin(first,a,100);check(g.cancel());check(!g.claim(first,101));
  try{g.begin("invalid; command",a,100);throw new AssertionError("bad token accepted");}catch(IllegalArgumentException expected){n++;}
  var card=new ScreenCardParser.Card("a".repeat(24),"b".repeat(24),a,"",List.of(),List.of(),null);
  JSONObject p=new JSONObject().put("price",false).put("rootPayment","เงินสด").put("rootRateOn",true).put("rootServicesOn",true).put("rootServices","COD");
  check(RootRules.definiteRejection(p,card,false)==null);check(RootRules.definiteRejection(p,card,true).equals("บริการเสริมไม่ตรง"));
  p.put("price",true).put("min","200").put("max","500");check(RootRules.definiteRejection(p,card,false).equals("ราคาต่ำไป"));
  p.put("price",false).put("rootServicesOn",false).put("rootDistanceOn",true).put("rootDistanceMin","0").put("rootDistanceMax","10");var distanceCard=new ScreenCardParser.Card(card.token(),card.key(),a,"",List.of(),List.of(),20d);check(RootRules.definiteRejection(p,distanceCard,false).equals("ระยะทางไม่ตรง"));
  Map<String,Object> old=new LinkedHashMap<>(ProfileFile.DEFAULTS);old.remove("rootRepeatOn");old.put("rootNoRepeat",true);var migrated=new ProfileFile.Data("เดิม",old);check(migrated.values.get("rootRepeatOn").equals(false));old.put("rootNoRepeat",false);check(new ProfileFile.Data("เดิม",old).values.get("rootRepeatOn").equals(true));
  old.put("rootRepeatOn",false);old.put("rootDetailReturnOn",true);old.put("rootDetailReturnSeconds",0);var value=new ProfileFile.Data("ย้อนกลับ",old);check(ProfileFile.decode(ProfileFile.encode(value)).values.equals(value.values));check(value.values.get("rootNoRepeat").equals(true));old.put("rootDetailReturnSeconds",20);check(new ProfileFile.Data("สูงสุด",old).values.get("rootDetailReturnSeconds").equals(20));old.put("rootDetailReturnSeconds",21);try{new ProfileFile.Data("ผิด",old);throw new AssertionError("accepted 21");}catch(IllegalArgumentException expected){n++;}
  DetailReturnGuard back=new DetailReturnGuard();back.arm(a,0);check(back.evaluate(a,"same",true,true,true,100,0));back.consume();check(!back.evaluate(a,"same",true,true,true,101,0));back.arm(a,0);check(!back.evaluate(a,"same",false,true,true,100,0));check(!back.evaluate(a,"same",true,true,false,101,0));
  back.arm(a,0);check(!back.evaluate(a,"same",true,true,true,100,20000));check(!back.evaluate(a,"same",true,true,true,20099,20000));check(back.evaluate(a,"same",true,true,true,20100,20000));back.arm(a,0);check(!back.evaluate(a,"same",true,true,true,100,1000));check(!back.evaluate(a,"same",true,false,true,500,1000));check(!back.evaluate(a,"same",true,true,true,1000,1000));check(back.evaluate(a,"same",true,true,true,2000,1000));
  var cache=new DetailModelCache<Object>();Object model=new Object(),other=new Object();cache.put("requested",model,100);cache.put("other",other,200);check(cache.get("requested",300)==model);check(cache.get("missing",300)==null);check(cache.get("requested",120101)==null);cache.put("requested",model,200000);check(cache.get("requested",1)==null);cache.put("requested",model,100);cache.clear();check(cache.get("requested",101)==null);
  String ref=JobReference.hash("order-1"),wrongRef=JobReference.hash("order-2");check(ref.matches("[a-f0-9]{24}"));check(!ref.equals(wrongRef));check(JobReference.hash(null).isEmpty());check(JobReference.hash(" ").isEmpty());
  var changedPrice=JobParser.parse("[ขนส่งสินค้า] บางเขน > สีลม","ขนส่งทันที ฿119 + ฿5");g.begin(first,a,ref,100);check(g.claim(first,101));check(!g.confirm(a,wrongRef,102,102));check(!g.confirm(a,102,102));check(g.confirm(changedPrice,ref,103,103));
  back.arm(a,ref,100);check(!back.evaluate(a,"detail",true,true,true,101,0,wrongRef));check(back.evaluate(changedPrice,"detail",true,true,true,102,0,ref));
  System.out.println(n+" notification confirmation / rejection / delay / migration / detail-cache checks passed");
 }
}
