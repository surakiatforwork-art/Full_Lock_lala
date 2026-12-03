# Local-only notification / detail experiment

Not published. Production APK remains locally version 0.1.28; bundled Probe is 28.
No website/download metadata, Git commit, push or release was performed.

## Implemented

- Notification matching stays active with root reading enabled. A fresh visible list defers opening to its own list selector; a stale foreground flag alone cannot suppress notification opening.
- An automatically sent notification PendingIntent arms a short-lived, semantic job identity guard. Canceled/denied opens cancel that guard.
- A dedicated HomeOrderDetailActivity reader uses bounded native model traversal, explicit intent-UUID correlation for repository fallback, current visible labels and displayed fare/tip. It never invokes acceptance controls or swipes.
- Separate detail snapshots cannot enqueue list-card clicks. Information drawing follows overlay settings irrespective of matching; the green badge additionally requires complete filter data and all conditions passing.
- Returning requires an automatically opened matching job, complete data, continuous rejection for 3 seconds, unchanged rules, a fresh snapshot, a one-use nonce, automatic mode still enabled, and the exact focused pre-accept activity. Leaving, stopping, unknown data, rules changes or broken continuity clears/cancels the wait. Uses Activity.onBackPressed only after a second app-side permit.
- Missing values remain unknown. Detail model/resource compatibility has not been verified on the real detail page yet; fail-closed behavior is intentional.

## Verification

- Release build passed and officially signed app + Probe installed on e3b20843.
- 24 pure Java detail return guard checks passed.
- 31 device instrumentation checks passed (relay authentication/codec/bounds, module upgrade, guard timing, forged back rejection, complete/incomplete/nonmatching detail evaluation, manual detail never returning).
- Existing suites: 12 parser, 28 root/ranking/profile, 23 commission, 21 bound-distance checks passed.
- Temporary QA packages uninstalled; diagnostic screenshot removed.
- Production automatic opening was false and remains false. No job accepted; no acceptance gesture implemented.

## Device blocker

Driver is at its face identity verification screen. Did not press Start, perform identity verification, bypass it or tap any acceptance control. Real detail drawing, native model discovery, notification-to-detail navigation and actual back navigation remain unverified. Driver was stopped after installing the final Probe so its next launch loads the updated module; Full Lock left installed and opened for the user.
