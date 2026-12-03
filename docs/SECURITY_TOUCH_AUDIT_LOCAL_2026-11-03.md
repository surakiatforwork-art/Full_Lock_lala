# Private security/touch audit v0.1.40

Touch regions expand 15% per horizontal side and 30% per vertical side, clipped to visible root/layer and header floor. Paint geometry unchanged. Existing slop prevents copying on drags; initial tag-down gestures still use existing consuming behavior.

App release already uses R8, resource shrinking, non-debuggable signing, no backup and no cleartext network. Probe previously shipped readable internals: now R8/minification/resource shrinking enabled; only Xposed entry and callback override contracts explicitly retained. Informational Log and XposedBridge string logs stripped from release. Entry smoke tested on emulator using QA-only Xposed stubs; no Driver hooks performed. Actual Driver hook compatibility remains a test limitation.

Added app signature/package/debuggable checks to notification sending and bridge entry. Signature verification cached 10 seconds to avoid per-RPC PackageManager work. Driver UID authorization and root Binder challenge enforcement remain. Re-signed owned release rejected at UI; shell bridge call denied; official release opens. APKs scanned for packaged signing keys/logs/mappings; both mapping files retained outside repo under private diagnostic symbols.

Limits: APK-only checks can be patched, root is an existing user trust boundary, UI strings remain readable, old public source remains public, tester password is not secure entitlement. No anti-root/emulator blocks or network telemetry/licensing added. No guarantee against REA or cloning.

Public release only APK/checksum/metadata/notes, private sources and this report not staged.
