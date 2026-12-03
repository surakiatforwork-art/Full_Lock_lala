# Coordinate tag visibility correction

Switch was confirmed enabled on device. List cards select an inner visual root, whereas exact native adapter model bindings are attached to an outer itemView. Coordinate lookup previously required exactBindings.get(innerRoot), so it found no model despite distance reading working via an independent outer-root iteration.

Fixed lookup to walk ancestors, requiring shared origin-view identity plus unchanged outer semantic binding key. UUID/mask/route validation retained. Added support for coordinate objects exposing public latitude/longitude fields as well as getter methods.

For details opened from a known list card, a before-hook on that card's verified native click target prepares weak model references for a short-lived one-time handoff to the detail reader. Does not issue clicks itself. Current detail area and displayed fare still verified before showing coordinates. This covers repository data arriving before the detail Activity resumes without accepting arbitrary stale coordinate cache values.

Verification: release build and install succeeded; live list snapshot reported models=1 valid=true; real screenshot showed inline lat,lng tags on immediate and scheduled cards. 25 coordinate identity/mask/field/getter/precision/tester checks passed. No coordinate value logged. Device was being operated concurrently during subsequent detail test, so stopped further UI actions; updated detail handoff and actual clipboard copy remain unverified on a real detail in this session. Temporary screenshot removed. No push/release/web changes.
