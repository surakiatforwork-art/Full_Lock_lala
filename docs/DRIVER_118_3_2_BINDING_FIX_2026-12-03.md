# แก้ป้ายพิกัด/ระยะงานหายหลัง Driver 118.3.2 — 2026-12-03 (local)

## สาเหตุที่ยืนยันบนอุปกรณ์

`DriverScreenProbe.bound()` แยก seed 2 ชุด: `exact` (ป้อน exactBindings → ป้ายพิกัด + exactItemMetres สำหรับการ์ดประหยัด) ใช้เฉพาะ adapter methods `getCurrentList`/`getData`/`getItem(position)` ส่วน `boundModels` (ป้อนระยะทางแบบเช็คราคา) เพิ่ม seed จาก `candidates(holder,2)` และ `List` fields ของ adapter ที่ index ด้วย position เดียวกัน

หลังอัปเดต 118.3.2 หลักฐานบนเครื่องจริง: `exact=0 bindings=7-8` → accessors ทั้งสามไม่เจองานแล้ว (driver เปลี่ยน adapter/ห่อ model) แต่ holder walk ยังเจอ → `seeds=a0h1f0` ยืนยัน a(accessors)=0, h(holder)=1, f(fields)=0

ผลที่ตามมา: `exactBindings` ว่าง → `pickupPoint` = no-current-binding (ป้ายพิกัดหายทั้งหมด) และ `exactItemMetres` ไม่ทำงาน → การ์ดประหยัดที่ราคา display ≠ getTotalPriceFen เสียระยะทาง/ราคา-กม. (missingRoute/missingRate) ส่วนการ์ดปกติรอดเพราะราคา display = fare ผ่านเช็ค `metres()`

## แก้ไข

- `bound()`: รวม seed ทั้งหมดเป็น union เดียว (accessors → holder → adapter List fields ลำดับนี้เพื่อให้สถิติ seed ซื่อสัตย์) ป้อนทั้ง `boundModels` และ `exactBindings` — ทุก seed เป็น position-scoped อยู่แล้ว (holder ของตำแหน่งนั้น / list.get(position))
- การตรวจสอบเดิมไม่ลด: contentKey fingerprint, district-name ต้องตรงข้อความบนจอ, ทุก model ต้อง uuid/ระยะ/พิกัดตรงกัน (ขัดแย้ง → null), maskedAddress ยังบังคับสำหรับพิกัด, exactItemMetres ยังยกเว้นเฉพาะเช็คราคา
- เพิ่ม `distanceSeeds` (รูปแบบ a{n}h{n}f{n}) ใน snapshot + `distance-status` ของ DriverBridge, `distanceProbeVersion` 27→30
- Probe 0.0.54 / versionCode 54; Full Lock 0.1.53 / versionCode 54 (ฝัง probe ใหม่)

## ผลตรวจบนเครื่อง (SM-N960F, Driver 118.3.2)

- `probe=30 exact=9 bindings=9 values=9 seeds=a0h1f0`
- `pickupTags[requested=3 missingPoint=0 created=3 visible=3 hidden=0]`
- `missingRoute=0 missingRate=0` ทุกตัวอย่างที่จับได้
- `economy=0/0` ในช่วงตรวจ — ยังไม่ได้เห็นการ์ดประหยัดจริงซ้ำหลังแก้; กลไก exactItemMetres กลับมาทำงานแล้วแต่รอการยืนยันภาพจริง

## ข้อควรระวัง

- `exact` กับ `boundModels` ตอนนี้มีเนื้อหาเหมือนกัน (union เดียวกัน) — ความเสี่ยงที่เพิ่มคือ model จาก holder/field อาจไม่ใช่ item ปัจจุบันในกรณี edge; ตัวกันคือ district+uuid+contentKey+maskedAddress checks เดิม (fail closed)
- ถ้า Driver เปลี่ยน package filter `com.deliverysdk.`/`com.lalamove.` อีก exact จะกลับเป็น 0 — ดู `seeds=` ใน distance-status
