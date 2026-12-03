import com.fulllock.app.GeoXFeedback;

public final class GeoXFeedbackChecks {
 public static void main(String[] args){
  check(GeoXFeedback.result(100,false).equals("ตั้งพิกัดแล้ว"));
  check(GeoXFeedback.result(101,true).equals("โมดูลรับพิกัดแล้ว"));
  check(GeoXFeedback.result(402,false).contains("เข้าสู่ระบบ"));
  check(GeoXFeedback.result(403,false).contains("ต่ออายุ"));
  check(GeoXFeedback.result(409,true).contains("ใหม่กว่า"));
  check(GeoXFeedback.result(503,false).contains("แตะใหม่"));
  check(GeoXFeedback.result(401,false).contains("เชื่อมต่อ"));
  check(GeoXFeedback.result(412,true).contains("ตั้งพิกัดแล้ว"));
  check(GeoXFeedback.result(504,true).contains("ตั้งพิกัดแล้ว"));
  check(!GeoXFeedback.result(500,false).contains("ตั้งพิกัดแล้ว"));
  check(!GeoXFeedback.connectionFailed().contains("สิทธิ์"));
  for(int code:new int[]{100,101,400,401,402,403,409,412,500,503,504}){
   String text=GeoXFeedback.result(code,false);
   check(!text.contains("PHANToM")&&!text.contains("Activate"));
  }
  System.out.println("22 GeoX feedback/membership/transport checks passed");
 }
 private static void check(boolean value){if(!value)throw new AssertionError();}
}
