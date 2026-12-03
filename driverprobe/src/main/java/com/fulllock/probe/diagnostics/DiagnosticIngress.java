package com.fulllock.probe.diagnostics;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

/** Local ADB diagnostic ingress. call() explicitly checks the privileged caller permission. */
public final class DiagnosticIngress extends ContentProvider {
    @Override public boolean onCreate() { return true; }
    @Override public Bundle call(String method, String arg, Bundle extras) {
        getContext().enforceCallingPermission("android.permission.DUMP", "Diagnostic ingress requires ADB/system diagnostic permission");
        if (!"append".equals(method) || arg == null || arg.length() > 30000 || !arg.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid diagnostic frame");
        }
        try {
            JSONObject input = new JSONObject(new String(Base64.decode(arg, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP), StandardCharsets.UTF_8));
            if (!"visible_list_text_only".equals(input.getString("scope"))) throw new IllegalArgumentException("Unsupported diagnostic scope");
            String direction = input.getString("direction");
            if (!"raw".equals(direction) && !"outgoing".equals(direction)) throw new IllegalArgumentException("Unsupported diagnostic direction");
            Object payload = input.get("payload");
            if (!(payload instanceof String)) throw new IllegalArgumentException("Expected text payload");
            long identity = android.os.Binder.clearCallingIdentity();
            try { new DiagnosticHistory(getContext()).record(direction, (String) payload); }
            finally { android.os.Binder.restoreCallingIdentity(identity); }
            Bundle reply = new Bundle(); reply.putBoolean("recorded", true); return reply;
        } catch (org.json.JSONException | java.io.IOException error) {
            throw new IllegalArgumentException("Invalid diagnostic frame", error);
        }
    }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) { throw new UnsupportedOperationException(); }
    @Override public String getType(Uri uri) { return "application/json"; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { throw new UnsupportedOperationException(); }
}
