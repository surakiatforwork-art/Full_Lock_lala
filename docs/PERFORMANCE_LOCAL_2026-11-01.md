# Local performance optimization

Local modified app stays v0.1.29, Probe32 installed. No commit/push/release/web changes.

## Changes

- One-in-flight asynchronous ProbeRpc worker; scan/config/update/permit/result IPC no longer waits on Driver's main thread. A second scan is dropped rather than queued. Replies return to main and are scoped to the current Activity, observation age, interaction state and current card fingerprint before click; app-side nonce permit remains required.
- Detail return permit is asynchronous too; generation/focus/activity checked again before Back. Lifecycle pause still uses the existing one-off synchronous stop notification.
- Detail view references cached; relevant anchors classified after observations. Pre-draw no longer parses rules, runs timing/commission regexes or computes net/rate. Invariant text cached until job/rules/distance changes.
- List parses cards once per observation. Cached header and overlay layout; avoids repeated number/space calculation for unchanged cards. Paint suppliers use current token membership rather than recursive view hashing per animation frame. Full identity checks retained before action.
- Coordinate tags reused when unchanged; formatted labels cached. Coordinate/model verification moved out of drawing to observation updates and explicit touch. Clipboard tap revalidation retained.
- RGB gradient/matrix/exclusion path reused. No per-frame shader/path allocation.
- Regex patterns cached; fixed-length hash hex encoder avoids Formatter per byte.
- Normal scans auto160ms / manual350ms; layout wakeups bounded80ms. While actively scrolling, full scans at most once per300ms; native overlays move with cards between scans. Rebinding explicitly removes old markers/info. Repository/data events schedule an immediate next scan after16ms, not the idle interval.

## Device observations

Automatic opening off, root on. Same eight alternating 550ms list swipes, checking MainActivity focus before each gesture; no acceptance gestures. Driver job contents/network/thermal conditions were not controlled, so these are approximate within-device comparisons.

| Sample | Rendered frames | Janky frames | P50 | P90 | P95 | P99 |
|---|---:|---:|---:|---:|---:|---:|
| Published implementation | 191 | 69 (36.13%) | 8ms | 69ms | 73ms | 85ms |
| First optimization | 348 | 67 (19.25%) | 7ms | 42ms | 46ms | 48ms |
| Scroll/hash optimization | 602 | 22 (3.65%) | 5ms | 7ms | 12ms | 44ms |

Final data-event wakeup was then adjusted to16ms for responsiveness; full swipe benchmark was not repeated after that small scheduling change. Raw gfxinfo in app/build/perf-{before,after,final}.txt (private generated diagnostics).

22 device drawing/worker/backpressure/callback-thread/tag-reuse checks passed, including a deliberately300ms worker operation returning without blocking main. Regression suites: 59 pickup/detail/profile/layout,24 detail return,25 coordinate validation,28 root rules,24 repeat/priority,12 parser,23 commission,21 bound-distance passed. Final build/installation and live relay verified; automatic opening remains off. No actual automatic opening/acceptance performed during this performance run.
