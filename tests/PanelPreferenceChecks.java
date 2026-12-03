package com.fulllock.app;
import java.util.*;import org.json.*;
public class PanelPreferenceChecks {
 static int n;static void check(boolean v){n++;if(!v)throw new AssertionError("check "+n);}
 public static void main(String[] args)throws Exception{
  JSONObject p=new JSONObject().put("price",true).put("rootRateOn",true).put("rootDistanceOn",true).put("rootPayment","เครดิต,เงินสด").put("rootPriorityOn",false);
  check(RootRules.priorities(p).isEmpty());p.put("rootPriorityOn",true);var all=RootRules.priorities(p);check(all.size()==5);check(all.get(0).equals("price:desc"));var moved=PriorityOrder.move(all,"rate","price",false);check(moved.get(0).equals("rate:desc"));check(moved.size()==5);check(PriorityOrder.move(all,"price","price",true).equals(all));check(PriorityOrder.move(all,"unknown","price",true).equals(all));p.put("rootPriority",String.join(",",moved));check(RootRules.priorities(p).equals(moved));p.put("rootRateOn",false);check(RootRules.priorities(p).size()==4);
  var card=PriorityConfigChecks.card(100,0,"ขนส่งทันที","เครดิต",10);p.put("rootServices","COD").put("rootServicesOn",false);check(RootRules.rejection(p,card,10d)==null);p.put("rootServicesOn",true);check(RootRules.rejection(p,card,10d)!=null);
  Map<String,Object> values=new LinkedHashMap<>(ProfileFile.DEFAULTS);values.put("rootServicesOn",true);values.put("rootServices","COD");values.put("rootPriorityOn",true);values.put("rootPriority",String.join(",",moved));check(ProfileFile.decode(ProfileFile.encode(new ProfileFile.Data("ลากอันดับ",values))).values.equals(values));
  check(ProfileFile.DEFAULTS.get("rootRateMax").equals("30"));check(ProfileFile.DEFAULTS.get("rootDistanceMax").equals("100"));values.remove("rootServicesOn");values.remove("rootPriorityOn");var legacy=new ProfileFile.Data("เดิม",values);check(legacy.values.get("rootServicesOn").equals(true));check(legacy.values.get("rootPriorityOn").equals(true));
  p.put("rootRateOn",true).put("type",0);check(RootRules.priorities(p).stream().anyMatch(x->x.startsWith("timing:")));p.put("type",1);check(RootRules.priorities(p).stream().noneMatch(x->x.startsWith("timing:")));p.put("type",2);check(RootRules.priorities(p).stream().noneMatch(x->x.startsWith("timing:")));p.put("type",0);check(RootRules.priorities(p).stream().anyMatch(x->x.startsWith("timing:")));
  var hidden=List.of("price:desc","timing:desc","rate:asc");var merged=PriorityOrder.mergeActive(hidden,List.of("rate:asc","price:desc"));check(merged.equals(List.of("rate:asc","timing:desc","price:desc")));
  System.out.println(n+" toggle/default/drag-order/profile checks passed");
 }
}
