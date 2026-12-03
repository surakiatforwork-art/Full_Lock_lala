# PHANToM Full Lock — คู่มือวิดีโอฉบับสมบูรณ์ (24 ต.ค. 2569)

## ผลงานส่งมอบ
- MP4: out/PHANToM-FullLock-complete-guide-TH.mp4
- ซับไทย SRT: out/PHANToM-FullLock-complete-guide-TH.srt
- สารบัญบท: out/PHANToM-FullLock-complete-guide-chapters.json
- ภาพตรวจสอบตัวอย่าง: out/PHANToM-complete-QA-contact.png

## รายละเอียด
วิดีโอแนวตั้ง 1080 × 1920, 30 FPS, H.264/AAC, 592.53 วินาที (9 นาที 52.5 วินาที) ขนาดประมาณ 43 MB เสียงพากย์ผู้ชายไทย เพลงประกอบ และซับภาษาไทย

ลำดับเนื้อหา: Intro PHANToM → ดาวน์โหลดและติดตั้ง → อนุญาตสิทธิ์ → ตัวกรองราคา เส้นทาง ประเภทงาน → เริ่ม/หยุด → เมนู/โปรไฟล์/ประวัติ → ปุ่มลอยโดยละเอียด → เว็บ/แผนที่ → นำเข้า .flp → ปิดท้าย

## QA
- MP4 ผ่านการถอดรหัสวิดีโอและเสียงเต็มไฟล์ด้วย FFmpeg โดยไม่มี error
- ตรวจภาพตัวอย่างต้นแต่ละตอนรวม 36 จุด ไม่ใช่การตรวจข้อมูลส่วนตัวทุกเฟรมด้วยมนุษย์
- มีการใช้ footage จากเครื่องจริงและมือชี้จำลอง; รายการบางส่วนระบุชัดว่าเป็นตัวอย่างจำลอง
- ปิดบังที่อยู่ละเอียดในฉากเปิดงาน; ไม่มีการกดรับงาน
- Android บางหน้าสิทธิ์ไม่อนุญาตให้ screenrecord จึงมีภาพอธิบายทดแทน
- วิดีโอต้นฉบับ raw/ ถูก Git Ignore; ควรตรวจข้อมูลส่วนตัวอีกครั้งก่อนเผยแพร่
- งานนี้ยังไม่ได้ Push, ทำ Release หรือเผยแพร่ขึ้นเว็บไซต์

## Rebuild
จากโฟลเดอร์ tutorial-video:
1. python prepare_complete.py
2. npx remotion render src/index.ts FullLockAppCore out/FullLock-app-core-th.mp4 --codec=h264 --port=3111
3. npx remotion render src/index.ts FullLockAppImport out/FullLock-app-import-th.mp4 --codec=h264 --port=3110
4. หากมีการแก้ไขส่วนเว็บไซต์หรือปุ่มลอย ให้ render ต้นฉบับส่วนนั้นใหม่
5. python assemble_complete.py

หมายเหตุ: assemble_complete.py เรียก fix_timestamps.py เพื่อ normalize video track timescale เป็น 1/90000 ก่อนรวม หลีกเลี่ยงไฟล์ที่มีระยะเวลาไม่ถูกต้องจากการ concat โดยตรง
