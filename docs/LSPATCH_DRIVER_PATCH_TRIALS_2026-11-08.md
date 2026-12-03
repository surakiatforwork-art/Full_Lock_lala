# Lalamove Driver patch attempt and rollback — 2026-11-08

## Requested acceptance criterion
Install the patched Lalamove Driver on the non-root Infinix Android 16 device and verify that the patched Driver stays open.

## Actual result
**NOT MET.** Patching, installation and four real startup tests completed, but every patched build crashed with native SIGSEGV at startup. The original unpatched app was restored successfully and launches without the observed crash.

## Device
- ADB: 140712553K101646, Infinix X6856-OP, Android 16.
- Lalamove Driver: com.lalamove.global.driver.sea v118.1.1, versionCode 2126252, targetSdk 36.
- JingMatrix LSPatch 1.2 Canary 492 (manager installed).
- Source original APK pulled read-only and saved to .local-experiments/lspatch-patch-2026-11-08/installed-base.apk.
- Original APK signing SHA-256: 2407a2fa4b78f69fb10c0301c24e91b9a23ba131278a7f28cf39870804e216a4.

## Trials
1. Manager mode baseline, patched-manager/installed-base-492-lspatched.apk; APK created successfully; Android refused in-place install due to signing difference. After explicit user authorization, uninstalled original app (which erased app data) and installed patched version. App crashed at ~19:39:48 (SIGSEGV SEGV_ACCERR in anonymous executable memory).
2. Manager mode --injectdex; installed over previously patched version with same test signing cert; app crashed ~19:40:46 with same native crash type.
3. Manager mode --target-sdk 35; installed; app crashed ~19:41:45, same native crash type.
4. Integrated mode without any module; installed; app crashed ~19:42:32, same native crash type.

All test APKs and post492 crash logs remain in this local experiment directory.

## Diagnostic interpretation
- New 1.2 build no longer shows the old 0.6 null-string fault at liblspatch.so+0x924c.
- Instead native crash is SIGSEGV SEGV_ACCERR (fault address ending 0xfcc0) with a single anonymous executable memory frame; this is not sufficient to identify upstream cause.
- The original app's AppComponentFactory is `s.h.e.l.l.A`, suggesting app-protection/packing may complicate runtime injection. That is a hypothesis, not proof of an intentional anti-tamper response.
- Failures occur even with no Full Lock module embedded, so there is no evidence that Full Lock hook code caused startup crash.
- Changing patch loader layout and target SDK did not help; further runtime support or authorized target-vendor integration is needed. Avoid repeated installed app crashes.

## Recovery (completed)
- Uninstalled the crashed patched app.
- Reinstalled the backed-up original signed Driver APK.
- Launched original with adb monkey: process PID 4775; topResumedActivity com.lalamove.global.driver.sea/com.deliverysdk.driver.splash.MainActivity; no native crash observed in the 8-second smoke test.
- Original app installation and ability to open have been restored. **App data/login settings erased earlier during signature replacement and cannot be recovered from the saved APK.** User may need to log in again.
- Full Lock apps and LSPatch Manager remained installed; no git commit/push or production source changes made for these experiments.

## Recommended next direction
- Confirm longer normal-use startup of original app and sign-in manually if needed.
- Pursue official access, supported integration or a fully developer-controlled app experiment for LSPatch compatibility. Do not misrepresent patched startup as successful.
- A new target-app version might behave differently, but evidence on v118.1.1 / Android 16 currently rejects LSPatch 1.2 startup.
