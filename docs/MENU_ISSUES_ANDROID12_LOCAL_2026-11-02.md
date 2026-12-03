# Local menu / diagnostics / Android 12 preparation

Not published. No device installation and no Driver acceptance tests performed.

- Floating settings precede root reading. Root settings wrapper dropdown removed; overlay information, opening options, acceptance options grouped under root mode.
- Visual switch levels 1.00 / 0.82 / 0.68 / 0.56; native touch targets retained. All agreed Thai labels applied; VIP is a label only, existing tester gate retained.
- Probe asset copied via an 8192-byte read/write loop with empty/size/hash checks, no InputStream.transferTo dependency on API 33. Existing signing, installation and framework configuration retained.
- AppIssues records only allowlisted stage codes, environment flags, exception type and app-owned stack frames. Exception messages, notification bodies, account sessions, coordinates, file paths and tokens are excluded by construction. Atomic bounded latest report in no-backup storage, deduplicated 24h. No uploads or logcat collection.
- Uncaught Java exceptions are saved, then delegated to the Android crash handler; next foreground offers a themed copy/close dialog. Handled root setup failures expose copy log in existing dialog. System diagnostics includes latest issue details/copy.
- Notification opening failures and root detail confirmation timeouts recorded. A process-restart recovery changes unfinished history states to unconfirmed, without claiming success. Superseded attempts and non-root no-probe confirmation do not create timeout bug popups.
- 30 isolated emulator checks passed: menu order, switch sizes, option visibility, renamed controls, log privacy/copy, duplicate grouping and interrupted history recovery.
- 2 further checks passed following an intentional crash of the isolated QA process: crash report survives restart and excludes exception messages. No real app/account touched.
- Release assembly passes. Full lint still reports 2 pre-existing relay findings: root-process sendBroadcastAsUser permission and guarded pre-33 dynamic receiver flag. No NewApi errors for this change. These are not suppressed or silently changed in this task.
- Only Android 36.1 emulator was available. ADB-attached physical device reports Android 16; Android 12 Virtual Master installation/opening behavior still needs real guest logs and validation. The code fix is not evidence that Virtual Master is fully supported.
- Native crashes, ANRs, OS force kills/power loss cannot all be caught by the Java exception handler.

66 notification guard, confirmation, rejection, timeout, migration and detail-cache regression checks also passed.
