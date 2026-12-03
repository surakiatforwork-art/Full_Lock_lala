# HMA compatibility — device experiment

Full Lock 0.1.27 / Probe 0.0.25, e3b20843.

User applied hiding of Full Lock from Driver, then manually removed that hiding on request. Investigator did not modify HMA rules. Automatic opening remained off. Only Driver application was launched/restarted; no job opened or accepted.

Hidden baseline:
- Root reading enabled and screenViews=true; drawing options use enabled defaults.
- LSPosed module scope validated CONFIGURED by read-only helper.
- Full Lock installed provider exists; no Driver connection in ActivityManager provider record.
- Driver list visible, no added net/distance/rate/marker drawing.
- Diagnostic snapshot remained stale: probe25/bindings8/values8/visible0.
- Installed and available versions both 0.1.27; mandatory-update block not implicated.

After user removed hiding and Driver was restarted:
- Direct connection from Driver to Full Lock DriverBridge visible in ActivityManager.
- Fresh snapshot probe25/exact6/bindings6/values6/visible3.
- Visual confirmation: net, distance, rate and matching marker restored.

Conclusion: reproducible configuration-dependent failure of the current cross-package bridge path, not a requirement for screen capture or Disable FLAG_SECURE. Exact HMA interception method/exception was not captured; do not claim a specific hook was proven. Need a separate design/test pass for compatibility transport and connection diagnostics. No claim of undetectability or universal HMA compatibility.

No source changes, installs, push or release during this investigation. Private device screenshots removed after inspection. HMA left in the state selected by the user (hiding removed).
