# Visible edge card overlays

Local only; installed modified v0.1.29/Probe32. No push/release/web change.

The visible-only tree walk could omit identity fields on attached cards clipped by the screen edge. Their parsed card disappeared, and cleanup/rebinding removed its information drawing. Added bounded full-field collection for an attached partially visible card, strictly inside its RecyclerView item. Completely offscreen items and unrelated activity containers do not become visible cards. Exact duplicate partial rows are replaced when collecting the full card, avoiding pressure on the existing60-node budget.

Native UUID/distance rows can now be associated even when the origin child is clipped. Automatic action eligibility still requires origin, destination and price views individually visible; drawing completeness is separate. Identity and nonce permits remain required before click. Existing main-thread/IPC performance reductions retained.

27 device drawing/async worker/cache/viewport tests passed, including clipped-card recognition, full-offscreen exclusion, container exclusion, and action eligibility only with required fields visible. Live state after eight alternating list swipes: parsed=3, drawn=3, visible=3, nodes=33. Performance sample: 499 rendered frames,21 janky (4.21%), P95=11ms. Different live job contents vs earlier runs; not a universal performance guarantee. No job acceptance or automatic opening performed.
