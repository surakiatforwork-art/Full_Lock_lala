package com.fulllock.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.json.JSONObject;

final class RemoteAccess {
    private static long checkInterval() {
        return java.util.concurrent.ThreadLocalRandom.current().nextLong(720_000, 1_080_001);
    }
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final List<Consumer<Boolean>> checkListeners = new ArrayList<>();
    private static boolean checking;
    private static volatile String denial = "";
    private static Runnable checkTask;

    static boolean configured() {
        return !BuildConfig.CONTROL_URL.isEmpty();
    }

    static boolean blocked() {
        return configured() && !denial.isEmpty();
    }

    static String message() {
        return switch (denial) {
            case "global" -> "Full Lock ปิดให้บริการชั่วคราว";
            case "device" -> "เครื่องนี้ถูกระงับการใช้งาน";
            default -> "เชื่อมต่ออินเทอร์เน็ตเพื่อตรวจสิทธิ์ใช้งาน";
        };
    }

    static void start(Context context) {
        if (!configured() || checkTask != null) return;
        Context app = context.getApplicationContext();
        denial = Store.prefs(app).getString("remoteAccessDenial", "");
        checkTask = new Runnable() {
            @Override public void run() {
                check(app);
                long remaining = Store.prefs(app).getLong("remoteAccessNextCheck", 0)
                        - System.currentTimeMillis();
                MAIN.postDelayed(this, Math.max(1000, Math.min(1_080_000, remaining)));
            }
        };
        MAIN.post(checkTask);
    }

    static void check(Context context) {
        check(context, null);
    }

    // Checks and their listeners are managed on the main thread.
    static void check(Context context, Consumer<Boolean> onComplete) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> check(context, onComplete));
            return;
        }
        if (!configured()) {
            if (onComplete != null) onComplete.accept(false);
            return;
        }
        var prefs = Store.prefs(context);
        long now = System.currentTimeMillis();
        long next = prefs.getLong("remoteAccessNextCheck", 0);
        if (onComplete == null && !checking && next > now && next - now <= 1_080_000) return;
        if (onComplete != null) checkListeners.add(onComplete);
        if (checking) return;
        checking = true;
        prefs.edit().putLong("remoteAccessNextCheck", now + checkInterval()).apply();
        Context app = context.getApplicationContext();
        new Thread(() -> {
            String result = null;
            try {
                result = fetch(app);
            } catch (Exception ignored) {
                // Keep the last explicit decision when the service is unreachable.
            }
            String decision = result;
            MAIN.post(() -> {
                checking = false;
                var listeners = List.copyOf(checkListeners);
                checkListeners.clear();
                if (decision != null) {
                    denial = decision;
                    Store.prefs(app).edit().putString("remoteAccessDenial", decision).apply();
                } else {
                    Store.prefs(app).edit().putLong("remoteAccessNextCheck",
                            System.currentTimeMillis() + checkInterval()).apply();
                }
                reconcile(app);
                for (var listener : listeners) listener.accept(decision != null);
                if (checkTask != null) {
                    MAIN.removeCallbacks(checkTask);
                    long remaining = Store.prefs(app).getLong("remoteAccessNextCheck", 0)
                            - System.currentTimeMillis();
                    MAIN.postDelayed(checkTask, Math.max(1000, Math.min(1_080_000, remaining)));
                }
            });
        }, "FullLock-access").start();
    }

    private static void reconcile(Context app) {
        if (blocked()) {
            Store.prefs(app).edit().putBoolean("enabled", false).apply();
            NotificationOpener.cancel(app);
            ScreenActions.stopAutomatic();
            AutoAcceptActions.cancel();
            LocalRelayClient.stop();
        } else if (RootMode.enabled(app) && !RootSetup.updatePending) {
            LocalRelayClient.start(app);
        }
        JobListener.refreshFloating();
        MainActivity.refreshAccessDialog();
    }

    static String deviceCode(Context app) throws Exception {
        String id = Settings.Secure.getString(app.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (id == null || id.isBlank()) throw new IOException("Android ID unavailable");
        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(("Full Lock:" + id).getBytes(StandardCharsets.UTF_8));
        StringBuilder code = new StringBuilder();
        for (byte b : hash) code.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return code.toString();
    }

    private static String fetch(Context app) throws Exception {
        String code = deviceCode(app);
        var prefs = Store.prefs(app);
        String token = prefs.getString("controlDeviceToken", "");
        String mode = !RootMode.enabled(app) ? "normal"
                : DriverBridge.probeConnected() ? "root_connected" : "root_waiting";
        for (int attempt = 0; attempt < 2; attempt++) {
            boolean register = token.isEmpty();
            byte[] body = new JSONObject().put("type", register ? "register" : "checkin")
                    .put("deviceId", code).put("model", Build.MODEL)
                    .put("version", BuildConfig.VERSION_NAME).put("mode", mode)
                    .toString().getBytes(StandardCharsets.UTF_8);
            HttpURLConnection http = (HttpURLConnection) new URL(BuildConfig.CONTROL_URL).openConnection();
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(8000);
            http.setReadTimeout(8000);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("Content-Type", "application/json");
            http.setRequestProperty("Accept", "application/json");
            if (!register) http.setRequestProperty("Authorization", "Bearer " + token);
            http.setFixedLengthStreamingMode(body.length);
            try {
                try (var out = http.getOutputStream()) { out.write(body); }
                int status = http.getResponseCode();
                if (status == 401 && !register) {
                    token = "";
                    prefs.edit().remove("controlDeviceToken").apply();
                    continue;
                }
                if (status != 200) throw new IOException("Access server unavailable");
                try (var input = http.getInputStream(); var output = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[512];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (output.size() + read > 4096) throw new IOException("Response too large");
                        output.write(buffer, 0, read);
                    }
                    JSONObject reply = new JSONObject(output.toString("UTF-8"));
                    if (!Boolean.TRUE.equals(reply.opt("ok"))
                            || !(reply.opt("enabled") instanceof Boolean enabled)
                            || !(reply.opt("allowed") instanceof Boolean allowed)) {
                        throw new IOException("Invalid access response");
                    }
                    if (register) {
                        String issued = reply.optString("token");
                        if (!issued.matches("[a-f0-9]{64}")) throw new IOException("Invalid device token");
                        prefs.edit().putString("controlDeviceToken", issued).apply();
                    }
                    if (!enabled) return "global";
                    return allowed ? "" : "device";
                }
            } finally {
                http.disconnect();
            }
        }
        throw new IOException("Access response unavailable");
    }

    private RemoteAccess() {}
}
