package com.fulllock.app;
import java.util.*;import java.math.*;import org.json.*;
public class PriorityConfigChecks {
 static int count;static void check(boolean b){count++;if(!b)throw new AssertionError("check "+count);}
 static ScreenCardParser.Card card(int fare,int tip,String timing,String pay,double km){var job=JobParser.parse("[ขนส่งสินค้า] บางพูด > คลองสาม",timing+" ฿"+fare+" + ฿"+tip);return new ScreenCardParser.Card("a".repeat(24),"b".repeat(24),job,pay,List.of(),List.of("ส่งปกติ"),km);}
 public static void main(String[] args)throws Exception{
  var a=card(100,10,"ขนส่งทันที","เงินสด",10);var b=card(120,0,"งานล่วงหน้า","เครดิต",20);JSONObject p=new JSONObject().put("fee",20).put("rootRateOn",true).put("rootDistanceOn",true).put("rootPayment","เงินสด,เครดิต");
  for(int formula=0;formula<4;formula++){p.put("formula",formula);check(RootRules.rate(p,a,10d).compareTo(new BigDecimal(new String[]{"10","11","8","9"}[formula]))==0);}
  p.put("formula",3).put("rootPriority","price:desc,rate:desc,distance:asc");check(RootRules.compare(p,a,10d,b,20d)>0);p.put("rootPriority","rate:desc,price:desc");check(RootRules.compare(p,a,10d,b,20d)<0);
  p.put("rootRateOn",false).put("rootPriority","rate:desc,price:desc");check(RootRules.priorities(p).get(0).equals("price:desc")&&!RootRules.priorities(p).stream().anyMatch(x->x.startsWith("rate:")));check(RootRules.compare(p,a,10d,b,20d)>0);
  p.put("price",false);check(RootRules.priorities(p).stream().noneMatch(x->x.startsWith("price:")));p.put("rootPriorityOn",false);check(RootRules.compare(p,a,10d,b,20d)==0);p.put("rootPriorityOn",true);
  p.put("rootPriority","timing:asc");check(RootRules.compare(p,a,10d,b,20d)<0);p.put("rootPriority","timing:desc");check(RootRules.compare(p,a,10d,b,20d)>0);
  p.put("rootPriority","payment:asc");check(RootRules.compare(p,a,10d,b,20d)<0);p.put("rootPriority","payment:desc");check(RootRules.compare(p,a,10d,b,20d)>0);p.put("rootPayment","");check(RootRules.priorities(p).stream().noneMatch(x->x.startsWith("payment:")));
  p.put("rootPriority","distance:asc");check(RootRules.compare(p,a,10d,b,20d)<0);p.put("rootDistanceOn",false);check(RootRules.priorities(p).stream().noneMatch(x->x.startsWith("distance:")));
  p.put("rootPriority","pricing:asc,services:desc");check(RootRules.priorities(p).equals(List.of("timing:asc")));
  Map<String,Object> values=new LinkedHashMap<>(ProfileFile.DEFAULTS);values.put("rootPriority","timing:asc,payment:desc,rate:desc");values.put("rootPayment","เครดิต,เงินสด");values.put("rootRateOn",true);var imported=ProfileFile.decode(ProfileFile.encode(new ProfileFile.Data("ลำดับ",values)));check(imported.values.equals(values));check(ProfileFile.DEFAULTS.get("rootRateMax").equals("30"));check(!ProfileFile.DEFAULTS.containsKey("cardShowNet"));
  Map<String,Object> legacy=new LinkedHashMap<>(values);legacy.remove("rootPrioritySchema");legacy.put("rootPriority","payment:desc");legacy.put("rootPayOrder","เงินสด,เครดิต");check(new ProfileFile.Data("legacy",legacy).values.get("rootPriority").equals("payment:asc"));legacy.put("rootPayOrder","เครดิต,เงินสด");check(new ProfileFile.Data("legacy",legacy).values.get("rootPriority").equals("payment:desc"));
  System.out.println(count+" configured-priority / formula / profile checks passed");
 }
}
