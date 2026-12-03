# Full Lock / LSPatch native crash investigation — 2026-11-08

## Device and original runtime
- Connected device: Infinix X6856-OP, Android 16/API 36, arm64, ADB 140712553K101646.
- Lalamove Driver: com.lalamove.global.driver.sea 118.1.1 (2126252), target SDK 36.
- Installed upstream LSPatch Manager: org.lsposed.lspatch 0.6 (398). The official 0.6 was released in November 2023; upstream repo archived Dec 2023.
- No new Lalamove APK patch, force-launch, uninstall or integrity workaround was performed in this investigation.

## Reproducible historic native crash evidence
- 12:04:26, 12:04:28 and 19:16:13 local-time recorded by Android DropBox: data_app_native_crash, same Lalamove Driver process.
- All backtraces: SIGSEGV / SEGV_MAPERR fault address 0x0; libc __strlen_aarch64+16; liblspatch.so +0x924c.
- Two earlier traces locate liblspatch.so within the patched app APK; 19:16:13 locates liblspatch.so within LSPatch Manager APK. Thus evidence covers different loader packaging paths, **not** a clean proof of module-disabled A/B testing.
- Build ID reported by tombstone: e9a05a68880bdd7e5c3e2fd896260901438d7d58.
- Pulled installed LSPatch Manager APK read-only; extracted arm64 liblspatch.so SHA256 a70676788b7e41f9e92e1f114dc8054c5223700d95f7ac90b9f0c627a656e8a2. ELF Build ID matches tombstone exactly.
- NDK llvm-objdump disassembly at 0x9244..0x9250: mov x0,x1; mov x19,x1; **0x924c bl strlen@plt**. Null x0 in tombstone therefore NULL C-string was passed into native strlen. The native library is the immediate faulty caller; stripped binary cannot establish which higher-level source function passed the null.
- LSPatch source: JNI_OnLoad -> PatchLoader::Init, ConfigImpl::Init and PatchLoader::Load, which initializes symbols/ART hooks/DEX class loader. Exact failing source line remains unproven.
- No evidence that Full Lock Driver Probe was loaded before the crash. Signature integrity remains a separate compatibility concern, but not the explanation of this SIGSEGV from the recorded trace.

## Maintained upstream alternative evaluated but NOT installed
- Official JingMatrix/LSPatch GitHub releases queried 2026-11-08: canary-492, published 2026-10-23, LSPatch v1.2, release manager APK versionCode 492.
- Downloaded official release manager APK only to this local evidence folder. SHA256: a587e6f0bba43ff689a0afa40adffdc43c25d976111d1da26bbd5840a672c2fa.
- Original installed 0.6 signer SHA256: cba01d5fc4387b8c4c74bc05e4cce7d114c12f01688926b7ac0adbeb440a167c.
- JingMatrix 1.2 manager signer SHA256: b10b03393e1f7df49a6dcd97cdb6478fb19cb5efd2024841be1129fd807697ed.
- The package name is the same (org.lsposed.lspatch), but signing identities differ; an in-place update will not work. Do not uninstall original manager without explicit migration planning/backups. Merely upgrading manager does not rewrite already-patched target APK binaries.

## Small unrelated lab-controller crash fixed
- Previous controller had versionName 0.1.47-lspatch-lab, incompatible with numeric-only Updates.compare().
- Edited only the opt-in debug LSPatch app build suffix to keep numeric 0.1.47 while retaining distinct applicationId com.fulllock.app.lspatch and lab app label.
- Rebuilt :app:assembleDebug -PlspatchEdition=true offline: BUILD SUCCESSFUL.
- Reinstalled controller through adb install -r: Success; installed versionName confirmed 0.1.47.
- No production Root APK, no Driver APK, no LSPatch Manager replaced.

## Recommendation / next controlled experiment
1. Preserve current logs and compare against a developer-controlled simple APK patched without modules to assess Android 16 native runtime compatibility.
2. If that fails, abandon upstream LSPatch 0.6 on this device; test actively maintained JingMatrix version after separately managing package-signature migration, without affecting production app data.
3. Only after canary startup passes, test Legacy Xposed module load and read-only non-root transport on a controlled fixture.
4. The release's claimed Android 16 compatibility is not proof it supports this specific patched Driver APK, nor an assurance against its own integrity checks.
5. Avoid repeated crashes of the real Driver and do not automate job actions during framework testing.

Local evidence stored under .local-experiments/lspatch-crash-2026-11-08 (no private crash logs published).
