# Membership proposal — not implemented or published

## Registration and approval

- Website registration, proposed email/password with email verification and password reset.
- Choose a server-defined duration, create a pending request, arrange payment privately with admin. No payment gateway or slip handling.
- Admin approves/rejects. Server records grant and audit transaction once, preventing double approval. Proposed start at approval; renew from max(server time, current expiry).
- User cannot edit membership, expiry, admin role or device session documents directly.

## App access

- Basic notification mode remains available without login.
- Probe installation readiness is separate from paid access. Root reading, root filters, overlays and root automation require both active membership and current app session.
- Enforce at execution and Probe-controls boundaries as well as UI. Preserve settings on expiry.
- If root access expires during automation, pause automation; do not silently start opening jobs using reduced notification-only conditions. User may explicitly resume basic mode.
- Coordinate overlay additionally requires io.github.phantom.gps installed in the same Android environment. Prefer verifying its official signing certificate, to be provided before implementation. Package query only, no GPS application data read. Tester password is not an entitlement mechanism.

## One phone session

- Each app login atomically claims a fresh opaque active session ID. A different phone replaces it.
- Old online phone observes session change, stops paid/root actions and signs out with explanation. Website/admin login does not replace app session.
- Realtime session observation plus short server-issued lease/heartbeat for lost events.
- Offline phones cannot receive immediate logout. Proposed root access pause after a short lease, subject to agreeing an offline grace window. Do not promise immediate offline eviction.
- Authentication token revocation alone is insufficient; Firebase ID tokens normally last an hour.

## Interface

- Website: registration, login, duration selection, pending/active/expired/rejected status, renewal request and contact instructions.
- Admin: requests, approval/rejection, expiry extension/suspension, device session reset and audit trail. Privileged role assigned outside public registration, strong admin authentication.
- App: account, remaining duration/expiry, login/logout/renew. Countdown uses server time anchored to monotonic elapsed time, refreshed after reboot/network recovery.

## Proposed infrastructure

Firebase Authentication, Firestore and server functions; keep current Vercel/Netlify frontend. All grants, expiry and app-session claims server-controlled. No admin credentials in frontend or APK. Store account identity, requests, grants, sessions and admin audit only; no Driver account/session, jobs, coordinates or diagnostic logs uploaded.

## Decisions before implementation

Duration choices/pricing; approval vs first-use start; offline lease/grace duration; official GPS certificate; admin account; hosting budget. Use staging and tester accounts before enforcing membership on current users. Local feature checks remain patchable and cannot guarantee protection against every modified client.

References:
- https://firebase.google.com/docs/auth/admin/manage-sessions
- https://firebase.google.com/docs/firestore/manage-data/transactions
- https://firebase.google.com/docs/auth/admin/custom-claims
