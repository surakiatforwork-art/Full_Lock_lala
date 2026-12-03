package com.fulllock.probe.diagnostics;

import android.content.Context;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Opt-in, bounded diagnostics of already-visible list text only. Never reads models. */
public final class VisibleTextDiagnostics {
    public static final String SETTING = "fulllock_probe_ui_diagnostics";
    public static final String TAG = "FullLockUiLog";
    private static final int MAX_ROWS = 16, MAX_TEXT = 160;
    private static long settingsAt, emittedAt;
    private static boolean enabled, collecting;
    private static String last = "", lastState = "";
    private static JSONArray raw;
    private static final Set<String> names = new HashSet<>();
    private static int observed;
    private VisibleTextDiagnostics() {}

    private static void state(String value) {
        if (!value.equals(lastState)) { lastState = value; Log.println(Log.INFO, TAG, "state|" + value); }
    }
    public static void begin(Context context, View root) {
        collecting = false; raw = null; names.clear(); observed = 0;
        try {
            long now = SystemClock.elapsedRealtime();
            if (now - settingsAt > 1000) {
                settingsAt = now;
                boolean nextEnabled = Settings.Global.getInt(context.getContentResolver(), SETTING, 0) == 1;
                if (nextEnabled && !enabled) { last = ""; emittedAt = 0; }
                enabled = nextEnabled;
            }
            if (!enabled) { state("switch_off"); return; }
            if (now - emittedAt < 3000) return;
            int listId = context.getResources().getIdentifier("homeOrderList", "id", context.getPackageName());
            View list = listId == 0 ? null : root.findViewById(listId);
            if (list == null || !list.isShown()) { state("home_list_not_visible"); return; }
            state("ready");
            collecting = true; raw = new JSONArray();
        } catch (Exception error) { collecting = false; state("setup_error_" + error.getClass().getSimpleName()); }
    }

    public static void text(View view, String original) {
        if (!collecting || view instanceof EditText) return;
        try {
            String name = view.getResources().getResourceEntryName(view.getId());
            if (name.matches("(?i).*(password|otp|secret|token|email|phone|account|bank).*")) return;
            observed++;
            if (raw.length() >= MAX_ROWS) return;
            android.graphics.Rect bounds = new android.graphics.Rect();
            if (!view.getGlobalVisibleRect(bounds)) return;
            int end = Math.min(original.length(), MAX_TEXT);
            if (end > 0 && end < original.length() && Character.isHighSurrogate(original.charAt(end - 1))) end--;
            raw.put(new JSONObject().put("viewId", name).put("text", original.substring(0, end))
                    .put("textTruncated", end < original.length()).put("originalChars", original.length())
                    .put("left", bounds.left).put("top", bounds.top).put("right", bounds.right).put("bottom", bounds.bottom));
            names.add(name);
        } catch (Exception ignored) { /* Unnamed and inaccessible views are omitted. */ }
    }

    public static void finish(JSONArray existingRows) {
        if (!collecting) return;
        collecting = false;
        try {
            JSONArray outgoing = new JSONArray();
            for (int i = 0; i < existingRows.length() && outgoing.length() < MAX_ROWS; i++) {
                JSONObject row = existingRows.optJSONObject(i);
                if (row == null || !names.contains(row.optString("viewId"))) continue;
                String kind = row.optString("kind");
                if (!kind.matches("price|pickupDistance|distance|visibleRouteDistance|label|origin|destination|timing|commissionReduction")) continue;
                outgoing.put(new JSONObject().put("viewId", row.optString("viewId")).put("kind", kind)
                        .put("value", row.optString("value")));
            }
            String signature = raw.toString() + outgoing.toString();
            if (signature.equals(last)) return;
            JSONObject frame = new JSONObject().put("schema", 1).put("scope", "visible_list_text_only")
                    .put("traceId", Long.toHexString(SystemClock.elapsedRealtimeNanos()))
                    .put("observedAt", System.currentTimeMillis()).put("observedTextViews", observed)
                    .put("sampleLimited", observed > raw.length()).put("raw", raw).put("outgoing", outgoing);
            byte[] bytes = frame.toString().getBytes(StandardCharsets.UTF_8);
            if (bytes.length > 48000) return;
            String encoded = Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            int parts = (encoded.length() + 2799) / 2800;
            String trace = frame.getString("traceId");
            for (int i = 0; i < parts; i++) {
                Log.println(Log.INFO, TAG, "v1|" + trace + "|" + i + "|" + parts + "|" + encoded.substring(i * 2800, Math.min(encoded.length(), (i + 1) * 2800)));
            }
            last = signature; emittedAt = SystemClock.elapsedRealtime();
        } catch (Exception ignored) { /* Diagnostics must never interrupt the existing reader. */ }
        finally { raw = null; names.clear(); }
    }
}
