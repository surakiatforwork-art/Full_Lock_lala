package com.fulllock.probe.diagnostics;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Local, bounded history for the Probe application's own diagnostics. */
public final class DiagnosticHistory {
    public static final int MAX_EVENTS = 200;
    public static final int MAX_PAYLOAD_CHARS = 8192;
    private static final int MAX_FILE_BYTES = 8 * 1024 * 1024;
    private static final Object LOCK = new Object();
    private final AtomicFile file;
    private final Context context;

    public DiagnosticHistory(Context context) {
        this.context = context.getApplicationContext();
        String owner = context.getPackageName();
        if (!owner.equals("com.fulllock.driverprobe")
                && !owner.equals("com.fulllock.driverprobe.qa")
                && !owner.equals("com.fulllock.driverprobe.lspatch")) {
            throw new IllegalArgumentException("Use the Probe application's context");
        }
        file = new AtomicFile(new File(context.getFilesDir(), "diagnostic-history.json"));
    }

    /** A strict display filter, not an attestation of the external process. */
    public static boolean fromLiveUiBridge(JSONObject event) {
        if (!"probe_local".equals(event.optString("origin"))) return false;
        String direction = event.optString("direction");
        if (!"raw".equals(direction) && !"outgoing".equals(direction)) return false;
        try {
            JSONObject payload = new JSONObject(event.getString("payload"));
            if ("outgoing".equals(direction) && com.fulllock.transport.UiDiagnosticPacket.isIpcPacket(payload)) return true;
            return !payload.optBoolean("sample")
                    && "visible_list_text_only".equals(payload.optString("scope"))
                    && "adb_logcat".equals(payload.optString("captureTransport"))
                    && "com.lalamove.global.driver.sea".equals(payload.optString("sourcePackage"))
                    && payload.optInt("sourcePid", 0) > 0
                    && payload.optString("traceId").matches("[a-f0-9]{1,32}")
                    && payload.optJSONArray("rows") != null;
        } catch (JSONException invalid) { return false; }
    }

    public JSONArray events() throws IOException, JSONException {
        synchronized (LOCK) { return read(); }
    }

    public void record(String direction, String payload) throws IOException, JSONException {
        append(event(direction, payload));
    }

    public void importLog(DiagnosticLogDocument document) throws IOException, JSONException {
        JSONObject entry = event("raw", document.text);
        entry.put("origin", "user_import").put("captureTransport", "document_picker")
                .put("capturedStage", "unverified").put("fileSha256", document.sha256);
        append(entry);
    }

    private void append(JSONObject entry) throws IOException, JSONException {
        synchronized (LOCK) {
            JSONArray current = read();
            JSONArray next = new JSONArray();
            for (int i = Math.max(0, current.length() - MAX_EVENTS + 1); i < current.length(); i++) {
                next.put(current.getJSONObject(i));
            }
            next.put(entry);
            write(next);
        }
    }

    /** Validates the complete import before changing any existing history. */
    public int importEvents(String document) throws IOException, JSONException {
        JSONArray input = new JSONArray(document);
        if (input.length() > MAX_EVENTS) throw new IOException("Import is limited to 200 events");
        JSONArray validated = new JSONArray();
        for (int i = 0; i < input.length(); i++) {
            JSONObject row = input.getJSONObject(i);
            Object direction = row.get("direction");
            Object payload = row.get("payload");
            if (!(direction instanceof String) || !(payload instanceof String)) {
                throw new JSONException("direction and payload must be strings");
            }
            JSONObject normalized = event((String) direction, (String) payload);
            normalized.put("origin", "user_import");
            normalized.put("importedTruncated", row.optBoolean("truncated", false));
            validated.put(normalized);
        }
        synchronized (LOCK) {
            JSONArray current = read();
            JSONArray next = new JSONArray();
            int keep = Math.max(0, MAX_EVENTS - validated.length());
            for (int i = Math.max(0, current.length() - keep); i < current.length(); i++) {
                next.put(current.getJSONObject(i));
            }
            for (int i = 0; i < validated.length(); i++) next.put(validated.getJSONObject(i));
            write(next);
        }
        return validated.length();
    }

    public void clear() { synchronized (LOCK) { file.delete(); changed(); } }

    private static JSONObject event(String direction, String payload) throws JSONException {
        if (!"raw".equals(direction) && !"outgoing".equals(direction)
                && !"error".equals(direction) && !"info".equals(direction)) {
            throw new JSONException("Unknown direction");
        }
        if (payload == null) throw new JSONException("Missing payload");
        int end = Math.min(payload.length(), MAX_PAYLOAD_CHARS);
        if (end > 0 && end < payload.length() && Character.isHighSurrogate(payload.charAt(end - 1))) end--;
        return new JSONObject().put("id", UUID.randomUUID().toString())
                .put("recordedAt", System.currentTimeMillis()).put("direction", direction)
                .put("origin", "probe_local").put("payload", payload.substring(0, end))
                .put("originalChars", payload.length()).put("truncated", end < payload.length());
    }

    private JSONArray read() throws IOException, JSONException {
        try (InputStream in = file.openRead(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) {
                if (bytes.size() + count > MAX_FILE_BYTES) throw new IOException("History is oversized");
                bytes.write(buffer, 0, count);
            }
            return new JSONArray(bytes.toString(StandardCharsets.UTF_8.name()));
        } catch (FileNotFoundException absent) { return new JSONArray(); }
    }

    private void changed() {
        try { context.getContentResolver().notifyChange(android.net.Uri.parse("content://" + context.getPackageName() + ".diagnostics/changed"), null); }
        catch (RuntimeException ignored) { /* Saving history does not depend on observers. */ }
    }
    private void write(JSONArray events) throws IOException {
        byte[] bytes = events.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("History is oversized");
        FileOutputStream out = null;
        try {
            out = file.startWrite();
            out.write(bytes);
            file.finishWrite(out);
            changed();
        } catch (IOException error) {
            if (out != null) file.failWrite(out);
            throw error;
        }
    }
}
