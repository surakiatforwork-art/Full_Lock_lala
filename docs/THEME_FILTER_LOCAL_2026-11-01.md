# Local theme and single-bound filters — 2026-11-01
- Reference image solid RGB (241,102,35), #F16623, sampled with Pillow; used app/profile theme and default overlay border. Custom saved colors retained.
- Default pulse enabled, 500 ms. Badge background remains white; green check remains green.
- Pickup filter maximum only; rate filter minimum only. Shared rejection and definite rejection ignore retired bound fields. FLP pickup minimum normalizes to zero; wire fields retained for stable IDs and compatibility. Old rate ceiling retained as inert legacy data.
- Four route lists use wrapping gray chips and bounded nested scroll. Payment wallet/banknote vector drawables tinted by theme.
- Offline debug build passed. SingleBoundChecks passed including old-bound behavior and FLP roundtrip.
- Separate QA device package: 22 UI checks passed (chips viewport, payment icons, scroll, drawer, recreation). QA packages removed. Production app not replaced. No push/release/web artifact changes.
