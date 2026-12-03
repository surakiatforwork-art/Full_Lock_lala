package com.fulllock.probe.diagnostics;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import com.fulllock.transport.UiDiagnosticPacket;
import org.json.JSONObject;

/** Same-signer Full Lock ingress, separate from the privileged ADB-only diagnostic endpoint. */
public final class TrustedDiagnosticIngress extends ContentProvider {
    @Override public boolean onCreate() { return true; }
    @Override public Bundle call(String method, String arg, Bundle extras) {
        getContext().enforceCallingPermission("com.fulllock.app.CONTROL_PROBE", "Official Full Lock required");
        try {
            int expected = getContext().getPackageManager().getApplicationInfo("com.fulllock.app", 0).uid;
            if (Binder.getCallingUid() != expected) throw new SecurityException("Full Lock UID required");
        } catch (android.content.pm.PackageManager.NameNotFoundException absent) { throw new SecurityException("Full Lock unavailable"); }
        long identity = Binder.clearCallingIdentity();
        try {
            Bundle result = new Bundle();
            if ("status".equals(method)) {
                result.putBoolean("enabled", false); // Module-only build has no diagnostic viewer.
                return result;
            }
            if (!"append_ui".equals(method) || arg == null || arg.length() > 16000) throw new IllegalArgumentException("Invalid UI diagnostic frame");
            JSONObject frame = new JSONObject(arg);
            if (!UiDiagnosticPacket.isIpcPacket(frame)) throw new IllegalArgumentException("Unsupported UI diagnostic source");
            new DiagnosticHistory(getContext()).record("outgoing", frame.toString());
            result.putBoolean("recorded", true); return result;
        } catch (org.json.JSONException | java.io.IOException invalid) { throw new IllegalArgumentException("Invalid UI diagnostic frame", invalid); }
        finally { Binder.restoreCallingIdentity(identity); }
    }
    @Override public Cursor query(Uri uri, String[] p, String s, String[] a, String o) { throw new UnsupportedOperationException(); }
    @Override public String getType(Uri uri) { return "application/json"; }
    @Override public Uri insert(Uri uri, ContentValues value) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues value, String s, String[] a) { throw new UnsupportedOperationException(); }
}
