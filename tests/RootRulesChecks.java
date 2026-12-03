package com.fulllock.app;
import java.util.*;import org.json.*;
public class RootRulesChecks {
 static int checks;static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 static ScreenCardParser.Card card(int price,int tip,String pay,String service,Double km){JobParser.Job j=JobParser.parse("[ขนส่งสินค้า] บางพูด > คลองสาม","ขนส่งทันที ฿"+price+" + ฿"+tip);return new ScreenCardParser.Card("a".repeat(24),"b".repeat(24),j,pay,List.of(service),List.of("ส่งปกติ"),km);}
 public static void main(String[] args)throws Exception{
  var a=card(83,7,"เงินสด","เก็บเงินปลายทาง (COD)",10d);var b=card(100,0,"เครดิต","กล่องบรรจุอาหาร",20d);JSONObject p=new JSONObject().put("formula",3);
  check(RootRules.rejection(p,a,10d)==null);p.put("rootPayment","เครดิต");check(RootRules.rejection(p,a,10d)!=null);check(RootRules.rejection(p,b,20d)==null);p.put("rootPayment","");
  p.put("rootServices","COD");check(RootRules.rejection(p,a,10d)==null);check(RootRules.rejection(p,b,20d)!=null);p.put("rootServices","");
  p.put("rootDistanceOn",true).put("rootDistanceMin","5").put("rootDistanceMax","15");check(RootRules.rejection(p,a,null)!=null);check(RootRules.rejection(p,a,10d)==null);check(RootRules.rejection(p,b,20d)!=null);p.put("rootDistanceOn",false);
  p.put("rootRateOn",true).put("rootRateMin","7.34").put("rootRateMax","7.34").put("fee",20);check(RootRules.rejection(p,a,10d)==null);check(RootRules.rejection(p,a,null)!=null);p.put("rootRateOn",false);
  p.put("rootPriority","price:desc,rate:desc");check(RootRules.compare(p,a,10d,b,20d)>0);p.put("rootPriority","rate:desc,price:desc").put("rootRateOn",true);check(RootRules.compare(p,a,10d,b,20d)<0);check(RootRules.compare(p,a,null,b,20d)>0);
  p.put("rootPriority","distance:asc").put("rootDistanceOn",true);check(RootRules.compare(p,a,10d,b,20d)<0);check(RootRules.compare(p,a,null,b,20d)>0);
  p.put("rootPriority","payment:desc").put("rootPayment","เครดิต,เงินสด");check(RootRules.compare(p,a,10d,b,20d)>0);
  Map<String,Object> values=new LinkedHashMap<>(ProfileFile.DEFAULTS);values.put("rootServices","COD");values.put("rootPriority","rate:desc,price:desc");byte[] file=ProfileFile.encode(new ProfileFile.Data("รูท",values));check(file[8]==3);check(ProfileFile.decode(file).values.equals(values));
  check(ProfileFile.encode(new ProfileFile.Data("เดิม",ProfileFile.DEFAULTS))[8]==2);
  values.put("rootPriority","price:desc,price:asc");try{new ProfileFile.Data("bad",values);throw new AssertionError();}catch(IllegalArgumentException expected){checks++;}
  var notify=new FloatingJobs.Item("notification",1000,a.job().title(),a.job().text(),a.job(),true,true);var screen=new FloatingJobs.Item("screen:test",1100,a.job().title(),a.job().text(),a.job(),true,true,"เครดิต");FloatingJobs jobs=new FloatingJobs();jobs.put(notify,true);jobs.put(screen,true);check(jobs.items.size()==1);check(jobs.unread==1);check(jobs.items.get(0).notificationKey.equals("notification"));check(jobs.items.get(0).screenKey.equals("test"));
  jobs.put(new FloatingJobs.Item("notification",1000,a.job().title(),a.job().text(),a.job(),true,true),true);check(jobs.items.size()==1);check(jobs.items.get(0).screenKey.equals("test"));
  FloatingJobs ambiguous=new FloatingJobs();ambiguous.put(notify,true);ambiguous.put(new FloatingJobs.Item("second",1001,a.job().title(),a.job().text(),a.job(),true,true),true);ambiguous.put(new FloatingJobs.Item("screen:other",1100,a.job().title(),a.job().text(),a.job(),true,true),true);check(ambiguous.items.size()==3);
  FloatingJobs batch=new FloatingJobs();batch.put(notify,true);var uncertain=new FloatingJobs.Item("screen:uncertain",1100,a.job().title(),a.job().text(),a.job(),true,true);uncertain.allowMerge=false;batch.put(uncertain,true);check(batch.items.size()==2);
  JSONObject extra=new JSONObject().put("formula",3).put("fee",20).put("rootRateIncludePickup",true);
  var pickup=new ScreenCardParser.Card(a.token(),a.key(),a.job(),a.payment(),a.services(),a.labels(),10d,java.math.BigDecimal.ZERO,5d);
  check(RootRules.rate(extra,pickup,10d).compareTo(new java.math.BigDecimal("4.89333333"))==0);
  check(RootRules.rate(extra,a,10d)==null);
  extra.put("rootRateIncludePickup",false);check(RootRules.rate(extra,pickup,10d).compareTo(new java.math.BigDecimal("7.34"))==0);
  var plain=new ScreenCardParser.Card(a.token(),a.key(),a.job(),a.payment(),List.of(),a.labels(),10d);
  extra.put("rootServicesOn",true).put("rootServices","ไม่มีบริการเสริม");check(RootRules.rejection(extra,plain,10d)==null);check(RootRules.rejection(extra,a,10d)!=null);
  extra.put("rootServices","ไม่มีบริการเสริม,COD");check(RootRules.rejection(extra,a,10d)==null);check(RootRules.rejection(extra,b,20d)!=null);
  Map<String,Object> fresh=new LinkedHashMap<>(ProfileFile.DEFAULTS);fresh.put("rootRateIncludePickup",true);fresh.put("rootNoRepeat",true);fresh.put("rootRepeatOn",false);check(ProfileFile.decode(ProfileFile.encode(new ProfileFile.Data("ใหม่",fresh))).values.equals(fresh));
  System.out.println(checks+" root/filter/priority/profile/merge checks passed");
 }
}
