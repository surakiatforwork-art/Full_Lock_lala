# PHANToM — Full Lock ฉบับสาธิตจริง

## รูปแบบ
แนวตั้ง 1080×1920, ใช้ screencast จากเครื่อง vivo V2408A (ADB serial e3b20843) พร้อมมือสาธิตทับภาพ กรอบจุดแตะ และ zoom keyframes ที่อิงพิกัดหน้าจอจริง
ไม่เผยแพร่ภาพหน้าจอส่วนตัวก่อนเริ่ม/หลังจบคลิป
ใช้โลโก้ PHANToM ที่ผู้ใช้แนบ ครอปเฉพาะแถบเวลา/ชื่อแชตด้านบนด้วยการจัดวางใน composition โดยไม่เขียนทับต้นฉบับ
เพลงอินโทรและ background แต่งเป็นลูปสั้นของโปรเจกต์เอง หรี่เสียงเมื่อมีเสียงพูด

## ลำดับละเอียด
1. อินโทร PHANToM + ขอบเขต Full Lock ช่วยเปิดงาน ผู้ใช้ปัดรับเอง
2. เปิดเว็บทางการ ดาวน์โหลด APK เปิดไฟล์ ติดตั้งและอนุญาตติดตั้งจากแหล่งนี้ตาม Android
3. เปิดครั้งแรก: อ่านแจ้งเตือน ปุ่มลอย ข้อมูลการใช้งาน แจ้งเตือน Full Lock แบตเตอรี่
4. โปรไฟล์เริ่มต้น สร้าง เลือก เปลี่ยนชื่อ
5. ช่วงราคา วิธีคิดราคา ค่าธรรมเนียม ตัวอย่างรายได้สุทธิ ราคา−ค่าธรรมเนียม+ทิป
6. ต้นทาง/ปลายทางที่ต้องการ เส้นทางที่ไม่ต้องการ ชื่อหลายพื้นที่
7. ประเภทบริการเลือกอย่างเดียว ประเภทเวลาเลือกได้ทั้งสองอย่าง
8. ปัดจนสุดแล้วปล่อยเริ่ม แตะและยืนยันหยุด แตะนอกเพื่อยกเลิก
9. ปุ่มลอย ตัวเลข รายการ เปิดงาน ประวัติ และงานหมดอายุ
10. เว็บ: หน้าหลักแยกจากตั้งค่าโปรไฟล์ ตั้งชื่อ ราคา ประเภทงาน
11. แผนที่: เลือกโซน จังหวัด/อำเภอ/ตำบล เลือกหลายพื้นที่ บันทึกลงสี่กลุ่ม
12. คำเตือนชื่อคล้ายกัน สีโปรไฟล์ ดาวน์โหลด .flp
13. กลับแอป นำเข้า เลือกไฟล์ เลือกโปรไฟล์ และชื่อซ้ำติดตั้งทับ/ยกเลิก
14. ปิดท้ายพร้อมลิงก์และเตือนข้อจำกัดเมื่อ Driver ไม่ส่งแจ้งเตือน

## เสียง
ผู้ชายไทย ประโยคเต็ม ไม่มีการแทรกช่องว่างกลางคำ จังหวะหยุดเฉพาะจบประโยคและช่วงให้ผู้ชมทำตาม
บันทึกบทกับเสียงแยกจากข้อความแสดงหน้าจอ ชื่อ .flp ออกเสียงเอฟแอลพี แต่แสดง .flp
รวมเสียงเป็น narration track เดียวหลังจัด timeline เพื่อลดการสะดุดที่รอยต่อคลิป
ผู้ใช้ต้องตรวจฟังคุณภาพการออกเสียงอีกครั้งก่อนเผยแพร่ ไม่อ้างว่าได้ตรวจความเป็นธรรมชาติจากการถอดรหัสไฟล์อย่างเดียว

## สถานะเริ่มต้น
พบเครื่องจริงเชื่อมต่อ Android 15 ขนาดหน้าจอ override 750×1667 ไม่พบ com.fulllock.app ติดตั้งอยู่ จึงไม่ได้ถอนแอปใด
การอัด screenrecord ทดสอบ 15 วินาทีผ่าน คำสั่งเปิดเว็บผ่าน ADB ถูกระบบอนุมัติปฏิเสธ กำลังรอผู้ใช้เปิดเว็บเองเพื่อเริ่มสาธิตการติดตั้ง

## ความคืบหน้า
เก็บ raw/install.mp4, website-profile.mp4, website-map.mp4, website-areas.mp4 และ gesture logs แล้ว ไฟล์ raw ไม่รวมใน Git เพื่อไม่เผยแพร่ภาพก่อนตัดต่อ ส่วนเว็บไซต์มี composition FullLockDetailedWeb พร้อมอินโทร เพลงแต่งเอง พากย์และซับไทย มือ SVG และกรอบชี้จุดแตะ
ยังไม่ใช่คลิปฉบับครบทุกขั้นตอน: รอคำตอบผู้ใช้ก่อนเปิดสิทธิ์ติดตั้งจาก Chrome และสิทธิ์ Full Lock บนเครื่องจริง ไม่มีการเปิดสิทธิ์เหล่านี้ไปก่อน

เก็บ website-individual.mp4 เพิ่มแล้ว แสดงการเลือกรายตำบลสองรายการและกดบันทึกเป็นปลายทางที่ต้องการ ส่วน FullLockDetailedWeb ที่เรนเดอร์รอบแรกเป็นตัวอย่าง 8 ตอนก่อนเพิ่มภาพชุดนี้ ไม่ใช่ฉบับเต็ม

## ลำดับตามคำขอล่าสุด
ช่วงถัดไปเป็น ดาวน์โหลด → ติดตั้ง → สิทธิ์ → ภาพรวมแอป → ราคา → เส้นทาง → ประเภทงาน → เริ่ม/หยุด → เมนูและปุ่มลอย → ประวัติ → จัดการโปรไฟล์ → นำเข้า .flp เป็นขั้นตอนสุดท้ายของการแนะนำแอป → สรุป

เครื่องจริงอนุญาต Chrome ติดตั้ง APK แล้วตามคำยืนยันผู้ใช้ แต่ Google Play Protect บล็อก APK ก่อนติดตั้งสำเร็จ ยังไม่พบแพ็กเกจ com.fulllock.app บนเครื่อง ไม่ได้ปิด Play Protect หรือพยายามข้ามการบล็อก เก็บคลิป install-continue.mp4 และภาพ out/install-play-protect-block.png แล้ว กำลังรอเลือกใช้เครื่องจำลองหรือเครื่องทดสอบที่พร้อมติดตั้ง

## คลิปที่ผู้ใช้ส่งและการปิดข้อมูลส่วนตัว
ไฟล์ raw/58d3a9bb-fbcf-4a3d-856c-d88d001776d8.mp4 ยาว 57.28 วินาที เก็บต้นฉบับเดิมไว้ ทำสำเนา out/FullLock-install-clean.mp4 เฉพาะช่วง 34.4–50.2 วินาที ตัดหน้าบัญชี Google/Gmail หน้าโฮม QR การเปลี่ยนค่าระบบป้องกัน และแถบแจ้งเตือนที่มีตำแหน่งออกทั้งหมด ปิดทึบแถบสถานะกับส่วนดาวน์โหลดอื่นด้านล่าง ตรวจภาพทุก 0.25 วินาทีและถอดรหัสวิดีโอผ่าน ใช้ไฟล์สะอาดนี้ในการตัดต่อขั้นตอนติดตั้ง ไม่ใช้ต้นฉบับที่มีข้อมูลส่วนตัวเป็น public asset

## Physical app capture — 2026-10-24 09:55
- Installed app retained. Recorded first run and skipped permissions without granting while awaiting permission confirmation.
- Recorded filters, net-price mode, service choice, immediate/scheduled, floating preferences, theme, profile create/select, import Demo PHANToM.flp, and wanted/excluded routes.
- Created Tutorial demonstration profile; imported Demo PHANToM and selected it. Automatic opening remains OFF. Original default profile retained (price mode demonstrated net plus tip, scheduled disabled).
- Sanitized reusable footage in public/detailed/app-{overview,profiles,import,routes}-safe.mp4. Status bar hidden; file-picker accounts and unrelated files removed by cutting from import segment. Keyboard suggestion area covered in profile creation segment. Contact sheet checked at 13 timestamps; further final full-motion QA required.
- Raw source remains private/ignored. No permission toggles granted. Notification access restricted by Android; awaiting user approval for notification access, overlays, usage access, app notifications, background battery permission before setup/start/floating demonstrations.
- New 13 paragraph male Thai narration files generated successfully. Full detailed tutorial assembly/render still pending.

## Permission tutorial capture — 2026-10-24 10:01
- User explicitly instructed to record permission setup and place the previously captured app tour AFTER permission instruction.
- Recorded permission page entry, notification access restriction, tapping disabled toggle to show restricted-access warning, then app info overflow > Allow restricted settings.
- App info overflow only appeared after attempting restricted toggle. Preserve this detail in instruction.
- System entered protected black capture screen after Allow restricted settings, likely identity verification. Stopped recording and requested user to authenticate directly; no credential entry attempted.
- Clips raw/permissions-setup.mp4 and raw/permissions-unrestrict.mp4 saved. No permission grants confirmed yet. These contain unrelated app inventory and require cropping/blur before publication.

## User-recorded restricted permission footage
- Source raw/อนุญาติสิทธิ์ที่จำกัด.mp4 (22.315 sec,432x960,no audio), original preserved.
- Clean clip out/FullLock-restricted-permission-clean.mp4 and public/detailed/restricted-permission-safe.mp4: keep 0–18.7 sec, remove entire trailing notification shade/location information; hide statusbar and initial launcher dock without covering More entry.
- Contains long press icon > app-info shortcut > launcher More > Android app info overflow > Allow restricted settings > protected authentication > success toast. Biometric interface is black in original; explanatory Thai card replaces 10.6–14.5 sec; do not claim recorded fingerprint UI itself.
- Sampled clean clip at 4fps for privacy review (75 frames); success toast retained. Use this before notification access enablement, followed by remaining permissions, then previously recorded app overview. Import .flp remains final app introduction topic.

## Permission and floating guide — 2026-10-24
- User authorized continuing permission grants and prioritizes clear, slow, nontechnical floating instructions.
- On physical phone enabled notification-listener access, overlays, usage access, and Full Lock notifications. Verified first four items show ready. Background settings already show Allow background usage ON, but app PowerManager readiness remains false; do not claim all permissions ready.
- Captured raw permissions-remaining.mp4, permissions-usage.mp4, floating-basics.mp4, floating-settings.mp4, app-start-stop.mp4. End state auto-open OFF, bubble ON, show unavailable ON, transition 0.19 sec after slider demo; Demo PHANToM selected. No live driver job notification received during capture.
- Some native special-access detail screens appear to be omitted/frozen in Android screenrecord even though snapshots show them. Do not use permission-usage-safe.mp4 as proof of the toggle sequence; original capture must be supplemented with explicit explanatory card or further user recording. No bypass attempted.
- Floating UI recording: tap empty bubble, tap outside, drag left/right, drag to bottom dismiss target, reopen Full Lock restores bubble; menu toggle and speed/expired-item preferences. Separate automatic-opening start and confirmed stop captured; final OFF verified by stop action.
- DetailedFloating composition FullLockFloatingGuide: 13 Thai male paragraph narration sections, -8% speech rate, 1 sec lead and at least 3 sec after speech; 219.1 sec. Voice files and boundary captions generated. Real phone footage for controls; labelled emulator screenshot for job examples. No actual job open or job acceptance demonstrated. Render target out/FullLock-floating-guide-th.mp4.
- Emulator-only existing OverlayChecks preview run produced screenshots but reported failure shown in Full Lock filters (possible installed build mismatch); no app code modified and no test success claimed. These are labelled illustrative samples only.
- Raw recordings remain private; removed statusbar in publishable clips and excluded unrelated app inventories where possible. Final rendered privacy QA still required.

## Live job supplement
- User prepared real driver notifications; recorded raw/floating-live-job.mp4 (about139sec). Bubble count grew, new-job previews appeared, tapping bubble opened latest list and reduced unread count to zero; list stayed open as jobs arrived. Tapped a job row and reached Driver detail page; no swipe acceptance performed.
- Driver detail screen was captured normally in this clip. Kept general area names; masked exact origin/destination address lines in public/detailed/floating-scene-open.mp4. Statusbar hidden throughout all publishable normalized clips.
- DetailedFloating updated to real phone footage for count/new/list/read/open sections. Labelled emulator illustrations remain only tick/expired. Re-render in progress. End phone left on Driver details, auto-open OFF.
- Caution: Android screenrecord MP4 may not finalize within2sec of SIGINT. Re-pulled floating-basics after detecting missing moov. capture_phone.py now waits for matching recording process exit before pulling.
