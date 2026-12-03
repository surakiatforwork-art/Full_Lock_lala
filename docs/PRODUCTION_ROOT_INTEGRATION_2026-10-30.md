# นำฟีเจอร์อ่านงานเข้า Full Lock ตัวจริง — 2026-10-30

รวมจาก FullLock_Beta_Experiment ลงใน Full_lock โดยเลือกเฉพาะ source แอป โมดูล shared rules และ tests ที่เกี่ยวข้อง ไม่คัดลอก REA test, session, ข้อมูลบัญชี, raw recordings หรือ signing keys

## การรวม
- Full Lock 0.1.26 (27), package com.fulllock.app ใช้ signer เดิม ไม่มี suffix BETA
- อ่านงานบนหน้า Driver (รูท) ค่าเริ่มต้นปิด; เปิดฟีเจอร์นี้ใน release ด้วย
- โมดูล com.fulllock.driverprobe 0.0.23 เชื่อม bridge และ broadcast ของตัวจริง พร้อม caller UID restriction เดิม
- ฝัง Probe แยกตาม build variant; release app และ release Probe ลงนามด้วย identity ทางการเดียวกัน
- คงชื่อ RootFrameworkConfig/main หลัง R8 เพราะเรียกผ่าน app_process
- รวม root filters, ranking, native drawing/commission reduction, profile migration และ notification fallback ตามตัวทดลองล่าสุด
- เมนูวาดทับอยู่เหนือปุ่มลอยใน drawer เมื่อเปิดรูท; ปุ่มลอยซ่อนบน Driver; timing priority เฉพาะเมื่อเลือกทั้งทันทีและล่วงหน้า
- คง package, signing identity และ preference/profile store ของแอปจริงเพื่ออัปเดตทับ โดยไม่คัดลอกข้อมูลผู้ใช้จาก BETA
- ไฟล์ FLP จากเว็บเดิมยังนำเข้าได้; ไม่เปลี่ยนเว็บหรือไฟล์ดาวน์โหลดสาธารณะ

## การตรวจสอบ
Offline debug และ release (R8/resource shrinking/signing/lintVital) build ผ่าน
PanelPreference 21, PriorityConfig 23, RootRules 28, Commission 23, FilterRules 7, ScreenCardParser 12, ListClickGuard 7 ผ่าน
ProfileFile 37 และ 41 เมื่อรวม import จากเว็บ; web codec 18 ผ่าน
ตรวจ APK release: applicationId/version ถูกต้อง, embedded Probe ตรงกับไฟล์ release ทุกไบต์, ไม่มี beta bridge ใน DEX, Xposed entrypoint ครบ, signer app/Probe ตรงกัน

ยังไม่ได้ติดตั้งตัวจริงหรือทดสอบ runtime ของ release บนอุปกรณ์ในรอบนี้ ผลการกลับมาแสดง FAB บน Full Lock ยังต้องตรวจซ้ำบนอุปกรณ์ ตามข้อจำกัดที่พบใน instrumentation ตัวทดลอง
หากอุปกรณ์เคยติดตั้ง Probe ที่ลงนามด้วย debug key ต้องถอนเฉพาะ Probe เดิมก่อนติดตั้ง Probe ทางการ; ไม่ถอนแอป Full Lock หรือข้อมูลโปรไฟล์โดยอัตโนมัติ มีข้อความแนะนำเมื่อพบ signature conflict

ไม่มี push, tag, GitHub Release หรืออัปเดต APK บนเว็บ
APK local: app/build/outputs/apk/release/app-release.apk
