# Scheduled detail overlay correction, local only

Previous detail parser only recognized timing from text/titleWithDistance. Added shared timing recognition and header-scoped detection using text position above native orderDistance, with known alternate title/time IDs. Non-header remarks are not promoted to timing. Supports tomorrow with comma, today, dated Thai strings, weekday/time and immediate headers.

Render anchor recognizes the same timing text. Header panel now scales its typography/slot heights to available height (down to a 38dp compact panel), instead of silently omitting the panel below 54dp. Existing width and collision guards retained. No matching/acceptance logic changed.

Release build passed, app and Probe installed. 28 pickup/detail/profile checks, 12 card checks, 28 root/ranking checks passed. Includes regression fixture with an alternate scheduledHeaderLabel ID and explicit header role, tomorrow 08:00, route vs pickup distinction, plus rejection of arbitrary time in remarks.

Real scheduled-detail verification remains pending: device UI was being operated concurrently outside Driver, so stopped further interactions rather than continue blind gestures. No acceptance control intentionally operated. Temporary screenshot deleted. No push/release/website change.
