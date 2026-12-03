package com.fulllock.app;
import java.util.*;import org.json.*;
public class RepeatJobGuardChecks {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[] args)throws Exception{
  RepeatJobGuard g=new RepeatJobGuard();check(g.ready("A",0,20));g.opened("A",1000);check(!g.ready("A",1001,5));check(g.ready("B",1001,5));check(!g.ready("A",5999,5));check(g.ready("A",6000,5));check(g.ready("A",1001,0));
  g.opened("B",2000);check(!g.ready("A",3000,5));check(!g.ready("B",3000,5));check(g.ready("C",3000,20));check(g.ready("A",7000,5));check(!g.ready("A",7000,20));check(g.ready("A",21000,20));
  g.opened("A",25000);check(!g.ready("A",44999,20));check(g.ready("A",45000,20));g.opened("A",50000);check(g.ready("A",1,20));
  // Higher-ranked A is cooling down: B remains a candidate before ranking.
  g.opened("A",1000);List<String> candidates=new ArrayList<>(List.of("A","B"));candidates.removeIf(id->!g.ready(id,1001,10));check(candidates.equals(List.of("B")));
  JSONObject p=new JSONObject().put("rootPriorityOn",true).put("rootPayment","เครดิต,เงินสด").put("rootPriority","payment:desc,price:asc");check(RootRules.eligible(p,"payment"));p.put("rootPayment","เครดิต");check(!RootRules.eligible(p,"payment"));p.put("rootPayment","เงินสด");check(!RootRules.eligible(p,"payment"));p.put("rootPayment","");check(!RootRules.eligible(p,"payment"));p.put("rootPayment","เครดิต,เงินสด");check(RootRules.priorities(p).get(0).equals("payment:desc"));
  Map<String,Object> values=new LinkedHashMap<>(ProfileFile.DEFAULTS);check(values.get("rootRepeatSeconds").equals(0));values.put("rootRepeatSeconds",20);check(ProfileFile.decode(ProfileFile.encode(new ProfileFile.Data("หน่วงซ้ำ",values))).values.get("rootRepeatSeconds").equals(20));
  values.put("rootRepeatSeconds",21);try{new ProfileFile.Data("bad",values);throw new AssertionError("accepted 21");}catch(IllegalArgumentException expected){n++;}
  g.opened("D",1000);check(!g.ready("D",100000,0,true));check(g.ready("E",100000,0,true));check(g.ready("D",100000,0,false));
  System.out.println(n+" repeat-job/payment/profile checks passed");
 }
}
