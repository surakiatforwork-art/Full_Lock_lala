package com.fulllock.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/** Fetches public metadata only. Job contents are never uploaded. */
final class Updates {
    static final String METADATA="https://lalamove-helper.vercel.app/web/downloads/version.json";
    static final String DOWNLOAD="https://lalamove-helper.vercel.app/download.html";
    static final int NOTIFICATION=42;
    private static final long INTERVAL=15*60*1000L;
    private static final AtomicBoolean checking=new AtomicBoolean();
    private static final AtomicBoolean downloading=new AtomicBoolean();
    private static final Handler main=new Handler(Looper.getMainLooper());
    static int compare(String left,String right){
        String[] a=parts(left),b=parts(right);for(int i=0;i<3;i++){int n=Integer.compare(Integer.parseInt(a[i]),Integer.parseInt(b[i]));if(n!=0)return n;}return 0;
    }
    private static String[] parts(String version){if(version==null||!version.matches("v?[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}"))throw new IllegalArgumentException("Invalid release version");return version.replaceFirst("^v","").split("\\.");}
    static String parse(String json)throws Exception{
        JSONObject data=new JSONObject(json);String version=data.getString("version");parts(version);
        if(!data.getString("sha256").matches("[a-fA-F0-9]{64}")||!(data.get("bytes") instanceof Number)||data.getLong("bytes")<=0||data.getLong("bytes")>100*1024*1024)throw new IllegalArgumentException("Invalid release metadata");
        return version.replaceFirst("^v","");
    }
    static void check(Context source){
        if(BuildConfig.DEBUG)return;
        Context c=source.getApplicationContext();announce(c);var prefs=Store.prefs(c);long now=System.currentTimeMillis(),last=prefs.getLong("updateLastCheck",0);
        if(now>=last&&now-last<INTERVAL||!checking.compareAndSet(false,true))return;
        prefs.edit().putLong("updateLastCheck",now).apply();
        new Thread(()->{String version=null;try{version=rememberMetadata(c);}catch(Exception ignored){}finally{String found=version;main.post(()->{finishCheck(c,found);});}},"FullLock-update").start();
    }
    private static final java.util.List<java.util.function.Consumer<String>> manualCallbacks=new java.util.ArrayList<>();
    static void checkNow(Context source,java.util.function.Consumer<String> result){Context c=source.getApplicationContext();main.post(()->{manualCallbacks.add(result);if(!checking.compareAndSet(false,true))return;Store.prefs(c).edit().putLong("updateLastCheck",System.currentTimeMillis()).apply();new Thread(()->{String version=null;try{version=rememberMetadata(c);}catch(Exception ignored){}String found=version;main.post(()->finishCheck(c,found));},"FullLock-manual-update").start();});}
    private static void finishCheck(Context c,String found){try{if(found!=null&&!BuildConfig.DEBUG)accept(c,found);}finally{checking.set(false);String status=found==null?"ตรวจอัปเดตไม่ได้ · ตรวจอินเทอร์เน็ตแล้วลองใหม่":compare(found,BuildConfig.VERSION_NAME)>0?"มีเวอร์ชันใหม่ "+found:"ใช้เวอร์ชันล่าสุดแล้ว";var callbacks=new java.util.ArrayList<>(manualCallbacks);manualCallbacks.clear();for(var callback:callbacks)callback.accept(status);}}
    private static String fetch()throws Exception{
        HttpURLConnection connection=(HttpURLConnection)new URL(METADATA).openConnection();connection.setConnectTimeout(4000);connection.setReadTimeout(4000);connection.setInstanceFollowRedirects(false);connection.setUseCaches(false);connection.setRequestProperty("Accept","application/json");connection.setRequestProperty("Cache-Control","no-cache");
        try{if(connection.getResponseCode()!=200)throw new IOException("Release unavailable");try(InputStream in=connection.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buffer=new byte[1024];int n;while((n=in.read(buffer))!=-1){if(out.size()+n>4096)throw new IOException("Metadata too large");out.write(buffer,0,n);}return out.toString(StandardCharsets.UTF_8.name());}}finally{connection.disconnect();}
    }
    private static String rememberMetadata(Context context) throws Exception {
        String raw = fetch();
        String version = parse(raw);
        Store.prefs(context).edit().putString("updateMetadata", raw).apply();
        return version;
    }

    static String releaseNotes(Context context, String version) {
        try {
            String raw = Store.prefs(context).getString("updateMetadata", "");
            if (compare(parse(raw), version) != 0) return "";
            var changes = new JSONObject(raw).optJSONArray("changes");
            if (changes == null) return "";
            StringBuilder list = new StringBuilder();
            for (int i = 0; i < Math.min(12, changes.length()); i++) {
                Object value = changes.opt(i);
                if (value instanceof String line && !line.isBlank()) {
                    String note = line.trim();
                    list.append("\n• ").append(note, 0, Math.min(300, note.length()));
                }
            }
            return list.length() == 0 ? "" : "\n\nมีอะไรใหม่" + list;
        } catch (Exception ignored) { return ""; }
    }

    static boolean download(Context source, String required, java.util.function.IntConsumer progress,
                            java.util.function.BiConsumer<String, Boolean> done) {
        if (!downloading.compareAndSet(false, true)) return false;
        Context context = source.getApplicationContext();
        new Thread(() -> {
            String release = required;
            boolean success = false;
            File part = new File(context.getCacheDir(), "update-download-part.apk");
            try {
                release = rememberMetadata(context);
                if (compare(release, required) < 0 || compare(release, BuildConfig.VERSION_NAME) <= 0)
                    throw new IOException("Release is no longer available");
                JSONObject data = new JSONObject(Store.prefs(context).getString("updateMetadata", ""));
                if (compare(parse(data.toString()), release) != 0) throw new IOException("Release changed");
                String filename = "FullLock-v" + release + ".apk";
                if (!filename.equals(data.getString("filename"))) throw new IOException("Invalid filename");
                File verified = UpdateApkProvider.file(context);
                if (!matchesFile(verified, data)) {
                    downloadFile(filename, part, data.getLong("bytes"), progress);
                    if (!matchesFile(part, data)) throw new IOException("APK checksum mismatch");
                    verifyArchive(context, part, release);
                    android.system.Os.rename(part.getAbsolutePath(), verified.getAbsolutePath());
                } else {
                    verifyArchive(context, verified, release);
                }
                success = true;
            } catch (Exception ignored) {
                // The dialog offers retry and the existing web fallback.
            } finally {
                part.delete();
                String result = release;
                boolean ready = success;
                main.post(() -> {
                    downloading.set(false);
                    done.accept(result, ready);
                });
            }
        }, "FullLock-apk-download").start();
        return true;
    }

    private static void downloadFile(String filename, File file, long expected,
                                     java.util.function.IntConsumer progress) throws Exception {
        HttpURLConnection http = (HttpURLConnection) new URL(new URL(METADATA), filename).openConnection();
        http.setInstanceFollowRedirects(false);
        http.setConnectTimeout(10000);
        http.setReadTimeout(15000);
        try {
            if (http.getResponseCode() != 200) throw new IOException("APK unavailable");
            try (var in = http.getInputStream(); var out = new FileOutputStream(file)) {
                byte[] buffer = new byte[32768];
                long total = 0;
                int sent = -5;
                for (int n; (n = in.read(buffer)) != -1;) {
                    total += n;
                    if (total > expected) throw new IOException("APK too large");
                    out.write(buffer, 0, n);
                    int percent = (int)(total * 100 / expected);
                    if (percent >= sent + 5 || (percent == 100 && sent != 100)) {
                        sent = percent;
                        main.post(() -> progress.accept(percent));
                    }
                }
            }
        } finally { http.disconnect(); }
    }

    private static boolean matchesFile(File file, JSONObject data) throws Exception {
        if (!file.isFile() || file.length() != data.getLong("bytes")) return false;
        var digest = java.security.MessageDigest.getInstance("SHA-256");
        try (var input = new FileInputStream(file)) {
            byte[] buffer = new byte[32768];
            for (int n; (n = input.read(buffer)) != -1;) digest.update(buffer, 0, n);
        }
        StringBuilder hash = new StringBuilder();
        for (byte b : digest.digest()) hash.append(Character.forDigit((b & 255) >>> 4, 16))
                .append(Character.forDigit(b & 15, 16));
        return hash.toString().equalsIgnoreCase(data.getString("sha256"));
    }

    @SuppressWarnings("deprecation")
    private static void verifyArchive(Context context, File file, String release) throws Exception {
        var packages = context.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28
                ? android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                : android.content.pm.PackageManager.GET_SIGNATURES;
        var installed = packages.getPackageInfo(context.getPackageName(), flags);
        var archive = packages.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        if (archive == null || !installed.packageName.equals(archive.packageName)
                || compare(archive.versionName, release) != 0) throw new IOException("Wrong APK");
        long oldCode = Build.VERSION.SDK_INT >= 28 ? installed.getLongVersionCode() : installed.versionCode;
        long newCode = Build.VERSION.SDK_INT >= 28 ? archive.getLongVersionCode() : archive.versionCode;
        var oldSigners = Build.VERSION.SDK_INT >= 28 ? installed.signingInfo.getApkContentsSigners() : installed.signatures;
        var newSigners = Build.VERSION.SDK_INT >= 28 ? archive.signingInfo.getApkContentsSigners() : archive.signatures;
        if (newCode <= oldCode || oldSigners == null || oldSigners.length == 0 || newSigners == null
                || !new java.util.HashSet<>(java.util.Arrays.asList(oldSigners))
                .equals(new java.util.HashSet<>(java.util.Arrays.asList(newSigners)))) {
            throw new IOException("APK signature or version mismatch");
        }
    }
    static boolean blocked(Context c){return RemoteAccess.blocked()||updateRequired(c);}
    static boolean updateRequired(Context c){if(BuildConfig.DEBUG)return false;try{return compare(Store.prefs(c).getString("updateAvailable",""),BuildConfig.VERSION_NAME)>0;}catch(IllegalArgumentException ignored){return false;}}
    static void accept(Context c,String version){
        parts(version);if(compare(version,BuildConfig.VERSION_NAME)<=0)return;
        var prefs=Store.prefs(c);String cached=prefs.getString("updateAvailable","");try{if(compare(cached,version)>0)version=cached;}catch(IllegalArgumentException ignored){}
        prefs.edit().putString("updateAvailable",version).putBoolean("enabled",false).apply();JobListener.refreshFloating();announce(c);
    }
    private static void announce(Context c){
        var prefs=Store.prefs(c);String version=prefs.getString("updateAvailable","");try{if(compare(version,BuildConfig.VERSION_NAME)<=0){c.getSystemService(NotificationManager.class).cancel(NOTIFICATION);return;}}catch(IllegalArgumentException ignored){return;}
        c.getSystemService(NotificationManager.class).cancel(41);
        if(prefs.getBoolean("enabled",false))prefs.edit().putBoolean("enabled",false).apply();
        if(MainActivity.showUpdate(version))return;
        try{if(compare(version,prefs.getString("updateAnnounced",""))<=0)return;}catch(IllegalArgumentException ignored){}
        boolean shown=false;
        if(!shown){NotificationManager manager=c.getSystemService(NotificationManager.class);if(!manager.areNotificationsEnabled())return;manager.createNotificationChannel(new NotificationChannel("updates","อัปเดตแอป",NotificationManager.IMPORTANCE_DEFAULT));if(manager.getNotificationChannel("updates").getImportance()==NotificationManager.IMPORTANCE_NONE)return;
            PendingIntent download=PendingIntent.getActivity(c,NOTIFICATION,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            try{manager.notify(NOTIFICATION,new Notification.Builder(c,"updates").setSmallIcon(R.drawable.ic_lock).setContentTitle("มี Full Lock รุ่นใหม่ พร้อมอัปเดต").setContentText("เวอร์ชัน "+version+" · แตะเพื่อดาวน์โหลด").setContentIntent(download).addAction(new Notification.Action.Builder(null,"ดาวน์โหลด",download).build()).setAutoCancel(true).build());shown=true;}catch(SecurityException ignored){}
        }
        if(shown)prefs.edit().putString("updateAnnounced",version).apply();
    }
}
