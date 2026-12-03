# Local Binder relay experiment — 2026-10-31

Local-only experiment, installed on e3b20843. No push, GitHub Release or website APK update. App remains 0.1.27 for this device experiment; bundled Probe is 0.0.26-local-relay. This is not the public v0.1.27 APK.

## Implementation

The existing native reader keeps reading card views and bound models. A root-mode helper relays bounded primitive-only messages over Binder to the Full Lock process, where existing filtering, ranking, action permission and per-job delay still run. The experimental Probe uses this Binder route only, not the previous ContentProvider route.

The helper is launched by Full Lock with its existing root authorization. Bootstrap receivers require a privileged sender permission, and the endpoint verifies a per-handshake callback from UID 0. The helper restricts operations to the configured Full Lock and Driver UIDs and a fixed method allowlist. UID verification identifies the host process, not Probe independently from other code sharing Driver's process. This is not a claim of universal invisibility.

Messages preserve String, boolean, int, long and String-list types. Bounds apply to fields, frames and lists; duplicate keys and unsupported objects are rejected. No Java object deserialization, network listener, persisted job snapshots or HMA code is included. No HMA rules, SELinux policy, root framework scope beyond the existing module setup or screen-capture protection were changed.

One app-forwarding operation is allowed at a time, with a 250 ms deadline. Missing, stale or changed control sessions cannot return an action authorization. Root-mode off closes the session. The helper monitors controller heartbeat/death and the app reconnects while root reading is enabled.

## Verification

- Initial Unix socket experiment was rejected by the ROM's SELinux policy. That transport was removed rather than changing enforcement.
- Final Binder experiment: `appVisibleToDriver=false`, `relayActive=true`, fresh snapshots with 3 visible cards and resolved route distances. Net, distance, rate and markers visually confirmed.
- User manually switched root reading off: control session closed and native information/markers disappeared. Switching on restored operation without reinstall/reboot prompts.
- Driver process restart recovered communication while the package visibility check remained false.
- Deliberately paused only the Full Lock process, with guaranteed resume in a finally block: information/markers disappeared while Driver remained on its list. After resume, fresh snapshots recovered. No job was opened/accepted during these tests.
- Force-stop did not leave Full Lock stopped on this configured device; do not claim that experiment verified a sustained controller outage. The deliberate pause test is the meaningful outage check.
- Android instrumentation: 13 codec/bounds/type/duplicate/fake-peer checks passed in a separate QA package, then the QA packages were removed.
- Regression checks passed: repeat/payment/profile 24, priority 23, root rules 28, commission 23, bound distance 21, visible card parser 12.
- Release/R8 build passed and bundled Probe matched the locally built module. SELinux remained Enforcing. Private device screenshots were deleted after inspection.
- Final state: HMA configuration retained, root reading enabled again by the user, automatic job opening left off.

Only this ROM/root/framework combination has been tested. Additional ROM compatibility, prolonged background operation, latency/battery measurements and production packaging remain for a later release decision.

## Files

Local APK copies and hashes: `app/build/local-relay-experiment/`.
Application: `LocalRelayMain`, `LocalRelayClient`, shared `DriverBridge.localCall`.
Transport: `transport/src/main/java/com/fulllock/transport/`.
Probe: `BridgeTransport`.
