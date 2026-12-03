package com.fulllock.transport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Set;

/** A deliberately limited projection of already-emitted, visible UI rows. */
public final class UiDiagnosticPacket {
    private static final Set<String> KINDS = Set.of("price", "pickupDistance", "distance", "visibleRouteDistance", "label", "origin", "destination", "timing", "commissionReduction");
    private UiDiagnosticPacket() {}
    public static JSONObject fromSnapshot(JSONObject snapshot, long receivedAt, String traceId) throws JSONException {
        if (!"visible_view_tree".equals(snapshot.optString("source")) || snapshot.optBoolean("detail")) return null;
        JSONArray nodes = snapshot.optJSONArray("nodes");
        if (nodes == null || !traceId.matches("[a-f0-9]{1,32}")) return null;
        JSONArray rows = new JSONArray(); int excluded = 0;
        for (int i = 0; i < nodes.length(); i++) {
            JSONObject node = nodes.optJSONObject(i);
            if (node == null || !KINDS.contains(node.optString("kind"))
                    || !(node.opt("value") instanceof String) || rows.length() >= 24) { excluded++; continue; }
            String id = node.optString("viewId");
            if (id.length() > 128 || id.matches("(?i).*(password|otp|secret|token|email|phone|account|bank).*")) { excluded++; continue; }
            String value = node.getString("value"); int end = Math.min(value.length(), 160);
            if (end > 0 && end < value.length() && Character.isHighSurrogate(value.charAt(end - 1))) end--;
            JSONObject row = new JSONObject().put("index", i).put("viewId", id).put("kind", node.getString("kind"))
                    .put("value", value.substring(0, end)).put("valueTruncated", end < value.length());
            for (String key : new String[]{"left", "top", "right", "bottom", "cardTop"}) if (node.opt(key) instanceof Number) row.put(key, node.get(key));
            rows.put(row);
        }
        JSONObject frame = new JSONObject().put("scope", "visible_list_text_only").put("captureTransport", "full_lock_ipc")
                .put("forwardedBy", "com.fulllock.app").put("sourcePackage", "com.lalamove.global.driver.sea")
                .put("capturedStage", "after_classification").put("rawAvailable", false)
                .put("receivedAt", receivedAt).put("sourceObservedElapsed", snapshot.optLong("observedElapsed"))
                .put("probePacketVersion", snapshot.optInt("distanceProbeVersion"))
                .put("traceId", traceId).put("originalNodeCount", nodes.length()).put("excludedNodeCount", excluded)
                .put("sampleLimited", excluded > 0).put("rows", rows);
        while (rows.length() > 0 && frame.toString().length() > 7800) {
            rows.remove(rows.length() - 1); excluded++;
            frame.put("excludedNodeCount", excluded).put("sampleLimited", true);
        }
        return frame;
    }
    public static boolean isIpcPacket(JSONObject packet) {
        return !packet.optBoolean("sample") && "visible_list_text_only".equals(packet.optString("scope"))
                && "full_lock_ipc".equals(packet.optString("captureTransport"))
                && "com.fulllock.app".equals(packet.optString("forwardedBy"))
                && "com.lalamove.global.driver.sea".equals(packet.optString("sourcePackage"))
                && "after_classification".equals(packet.optString("capturedStage"))
                && !packet.optBoolean("rawAvailable", true)
                && packet.optString("traceId").matches("[a-f0-9]{1,32}") && packet.optJSONArray("rows") != null;
    }
}
