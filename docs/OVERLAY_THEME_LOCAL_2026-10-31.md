# Local overlay appearance

App remains local v0.1.28; Probe 30 installed. No push/release/website update.

- Match badges breathe gently at 2.4 seconds, opacity 80–100%, rather than disappearing. The check glyph stays green.
- Matching detail pages get a paint-only frame around the verified native acceptance slider container. Border pulse is slow; optional RGB sweep rotates over eight seconds. No touch listener, View replacement, click, swipe, or acceptance action was added.
- The frame disappears with incomplete/nonmatching detail data, drawing disabled, loss of foreground focus or leaving the detail page. Position follows current native visible bounds; does not use a screen-wide coordinate guess.
- Profile theme settings: border, background, text colors, pulse toggle, RGB toggle. Existing HSV picker reused. App and in-process Probe exchange primitive palette values via the existing authenticated relay.
- Color fields appended after existing FLP fields; older profiles receive defaults. Alpha-invalid colors rejected. Rule/ranking logic is unchanged.
- Rendering honors Android's global animator-disabled setting. Repaint scheduling is about 30 fps only while an animated drawable is attached; detached overlays cannot keep the repaint loop going.

Verified 13 Android bitmap/canvas tests (paint-only center transparency, palette, RGB edge difference, false-current suppression, pulse-off scheduling), 20 pickup/detail/profile checks including theme round-trip/color validation, 37 profile tests and 28 existing root/ranking tests. Release build succeeded, app/Probe installed. QA packages removed.

Real device visual check showed the new match badge beside the bottom status row and the green frame aligned to the slider edges. No slider was swiped. Production automatic opening stayed disabled during testing. Theme page opening could not be reliably inspected while device UI changed externally, so no claim of completed theme-page visual QA. Temporary screenshots/UI dumps removed.
