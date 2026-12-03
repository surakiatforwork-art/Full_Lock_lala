# Header following / outside frame refinement

Local only. App/Probe installed, no push/release/web update.

- Information slots now use fixed white background, pale green net background and dark text; custom palette applies to the match badge and slider frame only. Detail panel border fixed light gray.
- Frame uses a 5dp stroke centered 3dp outside the native slider bounds and excludes the entire native rounded slider interior with clipOutPath. Glow is also clipped out of the slider, preserving original orange button and touch interaction.
- New profile field rootOverlayPulseMs appended to FLP defaults, range 500–5000ms, default2400. Theme slider uses100ms steps with seconds-per-cycle display. No re-render of the entire theme page while dragging slider. Badge and frame share pulse timing; RGB sweep stays slow.
- Detail caches current text-view references and updates overlay geometry via OnPreDraw, independent of Binder/job scanning. Respects current text measurement, text gravity, scale and visible bounds; ignores nearly transparent anchors. Uses a compact attachment beside the title when chip row collapses. Removes the observer on pause/clear; rebuilding only replaces drawing, not the observer.

Verification: release build passed, 14 device bitmap tests including untouched slider interior and fixed information palette; 44 pure pickup/detail/profile/layout checks including collapsed/moving title attachment and pulse range/roundtrip; 37 profile tests. No acceptance action added or performed. Final real Driver scrolling was not visually verified during this refinement; geometry paths tested with synthetic bounds. Driver stopped after final install so next launch loads final module.
