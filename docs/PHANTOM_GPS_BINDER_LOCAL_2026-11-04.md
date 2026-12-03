# Full Lock → PHANToM GPS: Binder integration (local)
วันที่ 2026-11-04

## พฤติกรรมล่าสุด
- มี io.github.phantom.gps: แตะป้ายพิกัดจุดรับที่ Main/รายละเอียด ส่งพิกัดผ่าน Binder เท่านั้น ไม่คัดลอกคลิบบอร์ด แม้ส่งล้มเหลว.
- ไม่มี GPS: ป้ายยังแสดงได้ แต่แตะส่ง/คัดลอกไม่ได้; การตั้งพื้นที่แตะในธีมคงซ่อนตามกติกาเดิม.
- ใช้พิกัดต้นฉบับเต็ม (double) ไม่ใช้ข้อความที่ปัดทศนิยมบนป้าย. ไม่เปลี่ยนขนาด/การวาด/พื้นที่แตะ.

## เส้นทางและ lifecycle
Full Lock bind FullLockRelayService → OPEN session ด้วย Full Lock UID/lifetime Binder → มอบ session ให้ root relay (GPS_CONFIG=5, owner UID only).
ตอนแตะ: Probe workerแยกจาก polling → GPS_SEND=6 (Driver UID only) → root relay clearCallingIdentity → GPS session SUBMIT → ResultReceiver กลับ Probe.
ไม่ส่งพิกัดผ่าน Full Lock process ในแต่ละ tap. ไม่ส่ง GPS capability ให้ Driver.
Full Lock KEEP_ALIVE5วินาที (GPS lease15วินาที); refresh session publication ขณะ root relay เชื่อมอยู่. ปิดroot/ปิดFull Lock/การเชื่อมต่อเสียให้close/rebind.
GPS session bootstrap/renew เป็นงานเบื้องหลัง ไม่บล็อก Driver UI. การแตะมี workerแยกและคิว8รายการ. ไม่ retry หรือ fallback คัดลอกเอง.
ไม่มี target_package ในคำขอรอบนี้: UI ยืนยันเพียง APPLIED ไม่อ้างว่า Driver/server อ่านพิกัดแล้ว.
คำขอเก่าที่มีผลตอบกลับช้าไม่ทับสถานะการแตะล่าสุด; watchdog6วินาทีรายงานยืนยันไม่ได้ ไม่สรุปว่าตั้งไม่สำเร็จแน่นอน.

## ไฟล์หลัก
- transport/.../GpsWire.java: numeric contract/validation/Parcel submit.
- transport/.../RelayEndpoint.java: owner config and Driver GPS send transactions.
- app/.../LocalRelayMain.java: ตรวจUID/controller heartbeat/ขนาดข้อมูล/session และส่งGPSด้วยidentityของroot.
- app/.../PhantomGpsConnection.java: bind/open/renew/publish/revoke/unbind.
- app/.../LocalRelayClient.java: lifecycle GPSตามroot session; ไม่ให้ข้อผิดพลาดGPSหยุดการอ่านงานปกติ.
- driverprobe/.../PickupGpsSender.java: request UUID/full precision/platform ResultReceiver/status; ไม่เขียนclipboard.
- driverprobe/.../PickupTags.java: gestureเดิม เปลี่ยนจากcopyเป็นsend; injectable senderสำหรับQA.
- ScreenActions/DriverScreenProbe/DetailScreenProbe: ใช้ capability keyใหม่ pickupGpsEnabled; Probeเก่าไม่รับkeycopyเดิม จึงไม่คัดลอกในช่วงอัปเดตไม่ครบ.
- MainActivity: คำอธิบาย “แตะเพื่อส่งไป PHANToM GPS”.
- Probeเพิ่มเป็น0.0.42/code42, RootSetup.REQUIRED_PROBE_CODE=42 เพื่อให้เปลี่ยนProbeจริงก่อนใช้งาน. ยังไม่ bump Full Lock release version.
- app/build.gradle/GpsBridgeChecks และ BadgeChecks: QA runner และการตรวจwire/precision/gesture/no clipboard service access.
- ปรับเอกสารฝั่งGPS BINDER_LOCATION_BRIDGE.md และ export reading kit ให้ตรงพฤติกรรมไม่คัดลอกล่าสุด.

## ผลตรวจ
- :app:assembleRelease --offline ผ่าน รวมR8/shrink/lintVital. ตรวจ embedded Probe bytes ตรงAPK Probe release.
- Android emulator API36.1: GpsBridgeChecks19 checksผ่าน (precision/validation/platform callback/unsupported endpoint).
- Android emulator: BadgeChecks63 checksผ่าน รวมtapส่งfullPoint1ครั้ง และไม่เรียกclipboard service.
- รอบแรกการอ่านclipboardในQAถูกAndroidปฏิเสธเพราะไม่มีforegroundfocus จึงเปลี่ยนเป็นspyContextตรวจว่าgestureไม่เรียกclipboard serviceแทน; ไม่เพิ่มสิทธิ์clipboardในแอปจริง.
- ชุดทดสอบGPSฝั่งก่อนหน้านี้28 JVM testsผ่าน; ไม่มีการแก้GPS runtime codeเพิ่มในรอบFull Lockนี้.

## ข้อจำกัด/สิ่งที่ต้องทดสอบจริง
ADBไม่พบอุปกรณ์จริงในรอบนี้ ทดสอบเฉพาะQAบนemulator; ไม่ติดตั้งproductionลงเครื่องจริง.
ยังไม่ยืนยัน end-to-endกับGPSAPKที่มีBinder/HMA/root UID/การหยุดและเปิดใหม่/ความเร็วจริง/สิทธิ์GPSหมดอายุ.
GPSที่ติดตั้งต้องมีFullLockRelayServiceจากซอร์สที่แก้ร่วมกัน รุ่นเก่าที่มีแค่Intentส่งไม่ได้และไม่fallbackclipboard.
ไม่มีการทดสอบ/เปิดการปัดรับงานหรือเปลี่ยนตำแหน่งจริงบนอุปกรณ์.
ตัวกลาง/GPSที่ถูกยึดครองด้วยrootอยู่นอกขอบเขตป้องกัน; packageUIDตามcontractเดิม ยังไม่มีcertpinข้ามสองแอป.
ไม่มีpush/release/อัปเดตเว็บ/เปลี่ยนweb APKหรือversion.json.
