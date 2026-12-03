package com.fulllock.probe;
import com.fulllock.app.*;import org.json.*;import java.math.*;import java.util.*;
public class OverlayRateChecks {
 public static void main(String[] args)throws Exception{
  var job=JobParser.parse("[ขนส่งสินค้า] บางพูด > คลองสาม","ขนส่งทันที ฿100 + ฿10");
  var card=new ScreenCardParser.Card("a".repeat(24),"b".repeat(24),job,"เครดิต",List.of(),List.of(),10d,new BigDecimal("5"),10d);
  String[] expected={"฿10.00","฿11.00","฿8.50","฿9.50"},withPickup={"฿5.00","฿5.50","฿4.25","฿4.75"};int count=0;
  for(int f=0;f<4;f++){JSONObject p=new JSONObject().put("formula",f).put("fee",20);if(!OverlayRate.text(p,card).equals(expected[f]))throw new AssertionError("formula "+f);count++;p.put("rootRateIncludePickup",true);if(!OverlayRate.text(p,card).equals(withPickup[f]))throw new AssertionError("pickup "+f);count++;}
  var missing=new ScreenCardParser.Card(card.token(),card.key(),job,"เครดิต",List.of(),List.of(),10d);if(!OverlayRate.text(new JSONObject().put("rootRateIncludePickup",true),missing).equals("—"))throw new AssertionError("unknown pickup");count++;
  var scheduledJob=JobParser.parse("[ขนส่งสินค้า] บางพูด > คลองสาม","งานล่วงหน้า ฿100 + ฿10");
  if(scheduledJob==null)throw new AssertionError("scheduled fixture");
  for(Double pickup:new Double[]{null,0d,10d})for(int f=0;f<4;f++)for(boolean include:new boolean[]{false,true}){
   var scheduled=new ScreenCardParser.Card(card.token(),card.key(),scheduledJob,"เครดิต",List.of(),List.of(),10d,new BigDecimal("5"),pickup);
   JSONObject p=new JSONObject().put("formula",f).put("fee",20).put("rootRateIncludePickup",include);
   if(!OverlayRate.text(p,scheduled).equals(expected[f]))throw new AssertionError("scheduled ignores pickup");count++;
  }
  var noRoute=new ScreenCardParser.Card(card.token(),card.key(),scheduledJob,"เครดิต",List.of(),List.of(),null);
  if(!OverlayRate.text(new JSONObject().put("rootRateIncludePickup",true),noRoute).equals("—"))throw new AssertionError("unknown route");count++;
  System.out.println(count+" overlay rate checks passed");
 }
}
