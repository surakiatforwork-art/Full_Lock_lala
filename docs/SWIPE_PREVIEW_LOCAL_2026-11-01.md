# Swipe preview — local only, 2026-11-01
- Explicit default-off switch in hamburger > วาดทับหน้างาน > ตั้งค่าการวาดทับ: จำลองการปัดรับงาน.
- App-level duration slider 260–1000 ms, default260, step10. Does not affect actual input paths.
- Native HomeOrder canvas Drawable only on matched detail with full detected accept bar. Start approximates thumb center from left edge and bar height. End goes10dp beyond right edge, clamped14dp inside screen.
- Blue endpoint rings, touch/release labels, illustrated finger, dashed path and simulation caption. 350ms start hold + selected linear drag duration +450ms release hold +650ms rest. Stops painting on loss of focus; follows existing measured overlay bounds. System animation-off draws static start, no looping.
- No input swipe, dispatchTouchEvent, gesture, accept callback or touch target added. Existing manual acceptance unchanged.
- Relay control uses existing typed Bundle transport; duration/toggle included in redraw signature. Does not introduce API calls or extra scene readers.
- 17 timing/clamp checks passed. Offline debug and release builds passed. Not installed or published in this turn. Real Driver alignment remains to be visually checked without sending gestures.
