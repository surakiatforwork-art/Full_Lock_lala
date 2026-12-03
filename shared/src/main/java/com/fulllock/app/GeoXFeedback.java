package com.fulllock.app;

/** User-facing results; membership failures are distinct from transport failures. */
public final class GeoXFeedback {
 public static String result(int code,boolean applied){
  return switch(code){
   case 100 -> "ตั้งพิกัดแล้ว";
   case 101 -> "โมดูลรับพิกัดแล้ว";
   case 402 -> "เปิด GeoX เพื่อเข้าสู่ระบบหรือตรวจสิทธิ์";
   case 403 -> "เปิด GeoX เพื่อตรวจสิทธิ์หรือต่ออายุ";
   case 409 -> "มีคำสั่งพิกัดใหม่กว่า";
   case 503 -> "GeoX กำลังทำงาน กรุณาแตะใหม่";
   case 401 -> "เชื่อมต่อ GeoX ใหม่";
   default -> applied?"ตั้งพิกัดแล้ว · ยังยืนยันโมดูลไม่ได้":"ส่งพิกัดไป GeoX ไม่สำเร็จ";
  };
 }
 public static String connectionFailed(){return "เชื่อมต่อ GeoX ไม่สำเร็จ";}
 private GeoXFeedback(){}
}
