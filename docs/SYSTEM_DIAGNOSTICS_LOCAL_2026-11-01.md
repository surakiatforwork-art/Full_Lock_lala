# System diagnostics — 2026-11-01
- Drawer menu renamed ตรวจสอบระบบ. Custom theme-matched popup shows green checks, red failures and neutral gray dashes for deliberate disabled states or unknown/waiting conditions.
- User action checks permissions; asks NLS rebind only if allowed/disconnected; refreshes existing floating/watcher service; checks su identity only if root mode already enabled; checks probe version/signature; requests idempotent local relay reconnect and reports fresh probe packets only when observed. No module install, reboot, Driver restart, input or filter mutation.
- Manual update checks bypass the15minute cooldown, reuse in-flight request and report failure as unknown. Existing forced-update policy remains. Public metadata only; no jobs uploaded.
- User-owned disabled switches stay disabled. Copy report retains readiness plus latest notification timestamp, not job contents.
- Common AppTheme alert styling from prior change applies, including root setup alerts/progress. Android permission dialogs remain OS-owned.
- Release build passed. QA-only instrumented popup/manual-update/no-action suite12 checks passed, QA packages removed.
- Before production installation: autoAccept absent(defaultfalse), enabled=false. Both signed production app and probe installed successfully with install-r. Official app cert SHA256 eb500eb3f5a9fb46441169df8e88f8d70e98844f7c43a93fdfaf52fe2ac63e73.
- No actual swipe, job acceptance, Driver launch or real accept testing performed. No push/release/web APK changes.
