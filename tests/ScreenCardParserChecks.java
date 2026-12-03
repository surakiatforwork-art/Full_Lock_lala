package com.fulllock.app;
import org.json.*;
public class ScreenCardParserChecks {
 static int checks;static final String A="aaaaaaaaaaaaaaaaaaaaaaaa",B="bbbbbbbbbbbbbbbbbbbbbbbb";
 static void check(boolean v,String why){if(!v)throw new AssertionError(why);checks++;}
 static void add(JSONArray a,String token,String kind,String value)throws Exception{a.put(new JSONObject().put("cardToken",token).put("kind",kind).put("value",value));}
 static JSONArray full(String token)throws Exception{JSONArray a=new JSONArray();add(a,token,"origin","บางเขน");add(a,token,"destination","ลาดยาว");add(a,token,"price","143.00 + 10.00");add(a,token,"timing","ขนส่งทันที");add(a,token,"label","ขนส่งสินค้า");add(a,token,"label","มอเตอร์ไซค์");return a;}
 public static void main(String[] args)throws Exception{
  JSONArray a=full(A);add(a,A,"service","เก็บเงินปลายทาง (COD)");add(a,A,"payment","เงินสด");var parsed=ScreenCardParser.parse(a);check(parsed.size()==1,"complete card");check(parsed.get(0).job().tip().toPlainString().equals("10.00"),"tip retained separately");check(parsed.get(0).services().contains("เก็บเงินปลายทาง (COD)"),"service retained");
  for(Object value:full(B))a.put(value);check(ScreenCardParser.parse(a).size()==2,"same route distinct targets remain separate");
  a=full(A);add(a,A,"price","199.00");check(ScreenCardParser.parse(a).isEmpty(),"conflicting prices block target");
  a=full(A);add(a,A,"label","รับ-ส่งผู้โดยสาร");check(ScreenCardParser.parse(a).isEmpty(),"conflicting categories block target");
  a=new JSONArray();add(a,A,"origin","บางเขน");add(a,A,"price","143.00");check(ScreenCardParser.parse(a).isEmpty(),"partial viewport cannot become target");
  a=full(A);a.remove(3);check(ScreenCardParser.parse(a).isEmpty(),"unknown timing cannot become target");
  a=full(A);add(a,A,"origin","บางเขน > ปลายทางอื่น");check(ScreenCardParser.parse(a).isEmpty(),"conflicting route blocked");
  a=full("not-a-live-token");check(ScreenCardParser.parse(a).isEmpty(),"invalid token blocked");
  a=full(A);add(a,A,"origin","บางเขน");check(ScreenCardParser.parse(a).size()==1,"duplicate identical node allowed");
  a=full(A);add(a,A,"payment","เงินสด");add(a,A,"payment","เครดิต");check(ScreenCardParser.parse(a).get(0).payment().equals("ไม่ระบุวิธีรับเงิน"),"conflicting payment is unknown");
  System.out.println("PASS "+checks+" visible-card checks");
 }
}
