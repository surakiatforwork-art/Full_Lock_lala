package com.fulllock.app;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import com.fulllock.transport.UiDiagnosticPacket;
import org.json.JSONObject;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

/** Forwards only the visible-row subset off the existing control/reader threads. */
final class ProbeUiDiagnostics {
    private static final Uri URI = Uri.parse("content://com.fulllock.driverprobe.diagnosticfeed");
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "FullLock-ProbeHistory"); t.setDaemon(true); return t; });
    private static final AtomicBoolean busy = new AtomicBoolean();
    private static volatile boolean enabled;
    private static volatile long attempted, checked;
    private static volatile String state = "not checked";
    private static volatile int sent;
    private static String lastRows = "";
    static String status() { return state + " enabled=" + enabled + " forwarded=" + sent; }
    static void offer(Context source, String snapshot) {
        long now = SystemClock.elapsedRealtime();
        if (snapshot.length() > 20000 || now - attempted < 1500 || !busy.compareAndSet(false, true)) return;
        attempted = now; Context context = source.getApplicationContext();
        worker.execute(() -> {
            try {
                long clock = SystemClock.elapsedRealtime();
                if (clock - checked >= 2000) {
                    checked = clock;
                    Bundle result = context.getContentResolver().call(URI, "status", null, null);
                    enabled = result != null && result.getBoolean("enabled");
                    state = enabled ? "connected" : "viewer closed";
                }
                if (!enabled) return;
                JSONObject frame = UiDiagnosticPacket.fromSnapshot(new JSONObject(snapshot), System.currentTimeMillis(), Long.toHexString(System.nanoTime()));
                if (frame == null) return;
                String rows = frame.getJSONArray("rows").toString();
                if (rows.equals(lastRows)) return;
                Bundle reply = context.getContentResolver().call(URI, "append_ui", frame.toString(), null);
                if (reply == null || !reply.getBoolean("recorded")) { state = "no acknowledgement"; return; }
                lastRows = rows; sent++; state = "connected";
            } catch (SecurityException denied) { enabled = false; state = "permission denied"; }
            catch (Exception error) { enabled = false; state = "unavailable: " + error.getClass().getSimpleName(); }
            finally { busy.set(false); }
        });
    }
    private ProbeUiDiagnostics() {}
}
