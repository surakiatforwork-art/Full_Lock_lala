# Experimental pickup coordinate tags, local only

Production app installed locally with Probe31. No push/release/web update.

## UX

Drawer > overlay settings > ข้อมูลต้นทาง (default off). Enabling requires experimental warning confirmation then exact temporary tester code. Cancel, wrong code, dismiss never enables. Off is immediate; enabling again requires the gate again. This global app switch is not imported/exported via FLP. Password is a temporary local tester separator, not server authorization.

Compact gray lat,lng tag sits on the pickup-name line, just after the measured text. Does not show a long coordinate string; tap copies the full latitude,longitude pair and a short Thai toast. Hidden if insufficient inline space or validated coordinates unavailable.

## Data / input boundaries

- List: only current exact adapter binding with unchanged semantic card key and same UUID; districts match current first/last native text. Exact adapter item may differ from displayed fare (existing economy handling) but still requires that binding and route identity.
- Detail: native model or recent order_detail model associated with the same resumed detail Activity, compared with current origin, destination and fare. No stale coordinate cache, API/session calls or user-location substitution.
- Explicitly unmasked addresses only; explicit unique pickup preferred, first-stop fallback for legacy models. Latitude/longitude ranges, nonfinite/zero-pair and conflicting UUIDs/coordinates rejected.
- No coordinates added to history, profiles, Binder payloads or logs. Clipboard is written only after an explicit current-tag tap. No clipboard reading added.
- Activity dispatch hook consumes only gestures starting inside the tag. Revalidates on release; canceled/moved/multitouch does not copy or dispatch a card click. Other touch coordinates pass through. Manual-interaction guard pauses auto-card selection during a tag gesture.

## Tests / limitation

23 pure identity/mask/range/precision/temporary-code tests passed. 8 real device UI tests passed: warning cancel, wrong code, password cancel, correct code, off, re-enable gate. QA packages removed; release build and installation successful. Experimental switch left off. No job accepted.

Real lat/lng-tag copying on an actual Driver card/detail has not been visually verified in this run. Missing verified native model means no detail tag rather than a guessed coordinate. Legacy pickup-role fallback still depends on Driver's first stop being the pickup, as in existing native list models.
