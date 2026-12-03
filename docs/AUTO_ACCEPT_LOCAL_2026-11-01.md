# Auto accept — local, untested on Driver, 2026-11-01
User explicitly prohibited testing on the connected test device. No ADB calls, installs, live swipes or live accept tests were performed for this change.

## UI
- Default-off app-global autoAccept toggle after overlay settings. Every off-to-on asks confirmation describing actual job responsibility and untested/misread risk; cancellation leaves it off. Not imported/exported through profiles.
- Separate remembered auto-accept dropdown contains preview toggle and shared 10–500ms duration (default260). Preview has precedence: while enabled, real input is disabled.
- Drawer switches visually82% of filter controls; nested options68%. Native accessible hit height retained.
- Shared dialog theme covers app alerts/list dialogs and root setup progress/results. Android-owned permission/install dialogs remain system-controlled.

## Execution
- Full Lock alone executes fixed numeric `input touchscreen swipe` through its existing granted su path.
- Driver probe sends measured on-screen geometry through the existing authorized screen_permit transport; it never injects touch itself.
- Gate: trusted build, root reading, main automation enabled, explicit autoAccept true, preview false, no forced update, complete single matched detail, rules unchanged, <=300ms snapshot, exact one-time token/nonce and current detail Activity foreground.
- One attempted swipe per detail visit; no automatic retries on command failure. Leaving cancels queued state. Stop/root-off/update/stale rules prevent authorization. Geometry requires release strictly beyond bar.right, inside display, start within bar, horizontal path. Existing detected bar geometry/approximate thumb center remains unverified on live Driver.
- Root command checks top-resumed component before input. It records command sent/failed, never claims a job was accepted. This is not an atomic guarantee against every last-moment UI race; real acceptance behavior has NOT been verified.
- Overlay visibility can be disabled independently of actual accept authorization.

## Validation
- AutoAcceptChecks:20 pure state/expiry/one-shot/geometry checks pass; no command runner invoked.
- Offline release build passes. No device deployment, push, release or web APK updates.

## Reconnect diagnostic button
Only requests Android NotificationListenerService.requestRebind when notification access is granted and JobListener.connected is false. Does not reinstall/restart probe or Driver, request root, fetch API jobs or replay notifications. Toast now distinguishes missing permission/already-connected/rebind-requested; it does not assert successful reconnection.
