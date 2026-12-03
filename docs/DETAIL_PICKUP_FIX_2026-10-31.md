# Local detail drawing and pickup-distance filter

Not published. App remains local v0.1.28, bundled Probe 29. No web changes, commits, push or release.

## Observed and fixed

On the real HomeOrderDetailActivity, native model discovery returned no model and the previous model-only implementation emitted zero parsed jobs. Added a shared resource-specific native TextView parser using observed detail IDs: tv_new_station_address (area), priceValue, orderDistance (delivery distance), distance (distance from driver to pickup), text/titleWithDistance (timing), name (category/pricing) and description (payment). Long address lines are not mistaken for district names. No OCR, API or screenshot analysis in app runtime.

Actual device verification: opened a list card manually, detail snapshot changed from parsed=0 to parsed=1, complete=true; net, route distance, per-km and green match badge all rendered. Manual navigation never arms automatic return. Verified known matching detail 65 THB, net 52.00 with configured 20% fee, route 3.50 km, 14.86 per km, distinct pickup 7.9 km. No job accepted, no acceptance gesture performed. Colored drawing remains subject to the existing drawing switches.

Information renders independently of matching or navigation source. Green requires complete filter data and passing rules. Service filtering enabled with no selected service no longer prevents completeness; selected service filters with unknown service data remain incomplete. Overlay information is placed in a compact white panel at the right of the detail header; not a replacement for Driver controls.

## Pickup filter

New root-only card 06 immediately after job pricing type. Optional range 0–100 km initially, off by default. Later cards renumbered 07–09. New profile fields appended to the existing FLP field ordering (never inserted): rootPickupOn, rootPickupMin, rootPickupMax. Old imports receive disabled defaults; new enabled settings round-trip and ranges validate.

List reader classifies approximate header distance separately as pickupDistance in metres. Detail parser reads distance, while orderDistance remains the route distance. Shared Card stores pickupKm separately. Missing pickup distance rejects automatic selection while this filter is enabled; polling/layout updates reevaluate when Driver finishes calculating. No zero/default/pickup-vs-route substitution.

## Checks

- 19 pickup/detail/profile checks.
- 37 profile checks; 28 existing root/ranking checks; 12 card parsing; 23 commission; 21 bound-distance.
- 31 device instrumentation checks.
- Release build and app + Probe installation successful; temporary QA packages removed.
- Production automatic mode remained off. Driver stopped after final Probe install so next start loads current module. Full Lock opened for user. Temporary screen captures/UI dumps removed.

Automatic notification-to-detail return still has synthetic guard/device protocol coverage from the preceding change; this session's real-card checks used manual detail opening, not automatic notification launch or automatic return. Real delayed arrival was not force-generated; missing/late transition behavior covered by parser/rule checks.
