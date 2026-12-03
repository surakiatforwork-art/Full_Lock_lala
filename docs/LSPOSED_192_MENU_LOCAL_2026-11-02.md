# LSPosed 1.9.2 manual configuration compatibility

Not installed on a physical device, pushed or released in this turn.

Legacy 1.9.2 modules(mid,module_pkg_name,apk_path,enabled) and scope(mid,app_pkg_name,user_id) are recognized. Existing enabled module / canonical APK path / Driver scope for user 0 are checked read-only before CLI/configuration. Legacy database is never edited by the helper; incorrect configurations produce allowlisted reason codes and manual LSPosed guidance. Current modern modules_state schema remains supported with its existing transaction path. No broad schema guessing or writes to unknown databases.

Root log now includes Framework check status. Exact output-line parsing avoids accepting NOT_CONFIGURED. APK installation and signature checks retained.

Opening dropdown removed. Repeat opening and automatic return now use the same .68 visual size and visibility level as overlay information and auto acceptance. Individual duration sliders still follow their own toggles. Other nested settings remain .56.

15 synthetic legacy SQLite read-only/status checks plus 30 isolated QA menu/log checks passed on owned emulator. Release assembly passed. Real Virtual Master Android 12 / LSPosed 1.9.2 still needs validation; no Driver jobs opened or accepted.

Schema facts verified against official LSPosed v1.9.2 ConfigManager.java; no upstream implementation copied.
