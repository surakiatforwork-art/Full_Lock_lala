package com.fulllock.transport;
import org.junit.Test;
import org.json.JSONArray;
import org.json.JSONObject;
import static org.junit.Assert.*;
public final class UiDiagnosticPacketTest {
    private JSONObject snapshot(JSONArray rows) throws Exception {
        return new JSONObject().put("source", "visible_view_tree").put("nodes", rows).put("observedElapsed", 123).put("distanceProbeVersion", 27);
    }
    private JSONObject node(String kind, String value) throws Exception {
        return new JSONObject().put("kind", kind).put("value", value).put("viewId", "visible_label");
    }
    @Test public void doesNotAcceptJobsOrDetailPackets() throws Exception {
        JSONObject input = snapshot(new JSONArray());
        assertNull(UiDiagnosticPacket.fromSnapshot(new JSONObject(input.toString()).put("source", "request_list"), 1, "abc"));
        assertNull(UiDiagnosticPacket.fromSnapshot(new JSONObject(input.toString()).put("detail", true), 1, "abc"));
    }
    @Test public void preservesActualClassifiedValueWithoutInventingRawText() throws Exception {
        JSONObject frame = UiDiagnosticPacket.fromSnapshot(snapshot(new JSONArray().put(node("pickupDistance", "5400.0"))), 10, "abc");
        assertEquals("after_classification", frame.getString("capturedStage"));
        assertFalse(frame.getBoolean("rawAvailable"));
        assertEquals("5400.0", frame.getJSONArray("rows").getJSONObject(0).getString("value"));
        assertFalse(frame.getJSONArray("rows").getJSONObject(0).has("text"));
        assertTrue(UiDiagnosticPacket.isIpcPacket(frame));
    }
    @Test public void neverForwardsModelsCoordinatesOrPrivateMetadata() throws Exception {
        JSONObject visible = node("price", "40.00").put("uuid", "PRIVATE-TEST-ID").put("latitude", 12.3).put("longitude", 45.6).put("nested", new JSONObject().put("secret", "DO-NOT-FORWARD"));
        JSONArray rows = new JSONArray().put(visible).put(node("routeDistance", "12345")).put(node("metadata", "PRIVATE-METADATA"));
        JSONObject frame = UiDiagnosticPacket.fromSnapshot(snapshot(rows), 10, "abc");
        assertEquals(1, frame.getJSONArray("rows").length());
        assertEquals(2, frame.getInt("excludedNodeCount"));
        for (String denied : new String[]{"PRIVATE", "DO-NOT-FORWARD", "latitude", "longitude", "uuid", "nested", "12345"}) assertFalse(frame.toString().contains(denied));
    }
    @Test public void boundsThePacketWithoutProducingBrokenStoredJson() throws Exception {
        JSONArray rows = new JSONArray(); String longId = "x".repeat(128); String longValue = "v".repeat(160);
        for (int i=0;i<60;i++) rows.put(node("price", longValue).put("viewId",longId));
        JSONObject frame = UiDiagnosticPacket.fromSnapshot(snapshot(rows), 10, "abc");
        assertTrue(frame.toString().length() <= 7800);
        assertTrue(frame.getJSONArray("rows").length() <= 24);
        assertEquals(60, frame.getJSONArray("rows").length()+frame.getInt("excludedNodeCount"));
        assertTrue(UiDiagnosticPacket.isIpcPacket(new JSONObject(frame.toString())));
    }
    @Test public void truncatesWithoutSplittingUnicode() throws Exception {
        JSONObject frame = UiDiagnosticPacket.fromSnapshot(snapshot(new JSONArray().put(node("origin", "x".repeat(159)+"\ud83d\ude00"))), 10, "abc");
        JSONObject row = frame.getJSONArray("rows").getJSONObject(0);
        assertEquals(159,row.getString("value").length());assertTrue(row.getBoolean("valueTruncated"));
    }
    @Test public void rejectsMislabelledOrSampleFrames() throws Exception {
        JSONObject frame = UiDiagnosticPacket.fromSnapshot(snapshot(new JSONArray()), 10, "abc");
        assertFalse(UiDiagnosticPacket.isIpcPacket(new JSONObject(frame.toString()).put("sample",true)));
        assertFalse(UiDiagnosticPacket.isIpcPacket(new JSONObject(frame.toString()).put("rawAvailable",true)));
        assertFalse(UiDiagnosticPacket.isIpcPacket(new JSONObject(frame.toString()).put("capturedStage","before_classification")));
        assertFalse(UiDiagnosticPacket.isIpcPacket(new JSONObject(frame.toString()).put("forwardedBy","untrusted.app")));
    }
}
