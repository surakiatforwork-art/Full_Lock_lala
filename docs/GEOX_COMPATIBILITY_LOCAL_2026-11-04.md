# GeoX compatibility — 2026-11-04

User-facing labels now use GeoX only; no rebranding explanation. Package/service/descriptors unchanged.
GeoXFeedback centralizes APPLIED/HOOK_LOADED, membership402/403, connection401, busy503, superseded409 and applied-but-unconfirmed results. PickupGpsSender uses the messages; failure does not write clipboard.
PhantomGpsConnection tracks sessionGateway and closes/reopens session when service Binder changes. Existing disconnect/binding death/rebind/lease renewal retained.
Probe version43/0.0.43 and REQUIRED_PROBE_CODE43; Full Lock47/0.1.46.
Pure Java GeoXFeedbackChecks22 checks passed; release R8/lint build and official signing/embeddedProbe verified.
No physical device end-to-end tests this round. No GPS runtime/backend/source modifications in this round; no copied GPL implementations.
