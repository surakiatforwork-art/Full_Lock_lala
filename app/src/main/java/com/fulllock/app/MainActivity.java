package com.fulllock.app;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.math.BigDecimal;
import org.json.*;

public class MainActivity extends Activity {
    static volatile boolean foreground;
    static volatile boolean historyForeground;
    private static java.lang.ref.WeakReference<MainActivity> activeActivity=new java.lang.ref.WeakReference<>(null);
    private enum Page { FILTERS, HISTORY, PERMISSIONS, THEME, PROFILES }
    private Page page=Page.FILTERS;
    private int accent,ink,muted;
    private LinearLayout root,body,priorityPanel;
    private ScrollView pageScroll,drawerScroll;private Page renderedPage;private int filterScrollY,drawerScrollY;private boolean restoringScroll,restoringDrawerScroll,rankDragging,repaintQueued,restoreDrawer;
    private record ScrollPosition(int y,String anchor,int offset){}
    private final java.util.EnumMap<Page,ScrollPosition> pagePositions=new java.util.EnumMap<>(Page.class);
    private final java.util.Set<String> expandedDrawer=new java.util.HashSet<>();
    private static final String[][] DRAWER_SECTIONS={{"card-overlay-options","card-overlay-expand"},{"auto-accept-options","auto-accept-expand"},{"transition-settings","transition-toggle"}};
    private FrameLayout frame;
    private View drawer;
    private SwipeBar swipeBar;
    private AlertDialog mandatoryUpdate;
    private PopupWindow profileDropdown;
    private boolean cancelStopGesture;
    private boolean unwantedExpanded;
    private int permissionAttempts;
    private boolean permissionQueued,introShowing;
    private EditText profileNameEditor;
    private String editingProfileId;
    private boolean profileDeleteMode;
    private final java.util.Set<String> selectedProfileIds=new java.util.LinkedHashSet<>();
    private TextView profileDeleteConfirm,profileDeleteCount;
    private String pendingExportId;
    private static final int IMPORT_PROFILE=201,EXPORT_PROFILE=202;
    private final android.content.SharedPreferences.OnSharedPreferenceChangeListener updates=(prefs,key)->{
        if((page==Page.HISTORY && "history".equals(key)) || "themeColor".equals(key) || "invertText".equals(key) || (key.startsWith("rootOverlay")&&!key.equals("rootOverlayPulseMs")))scheduleRender();
    };
    private android.content.SharedPreferences p(){return Store.prefs(this);}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);filterScrollY=p().getInt("filterScrollY",0);pagePositions.put(Page.FILTERS,new ScrollPosition(filterScrollY,"",0));
        if(state!=null){for(Page value:Page.values()){String key="scroll:"+value.name();if(state.containsKey(key))pagePositions.put(value,new ScrollPosition(state.getInt(key),state.getString(key+":anchor",""),state.getInt(key+":offset")));}drawerScrollY=state.getInt("drawerScrollY",0);restoreDrawer=state.getBoolean("drawerOpen",false);unwantedExpanded=state.getBoolean("unwantedExpanded",false);java.util.ArrayList<String> open=state.getStringArrayList("expandedDrawer");if(open!=null)expandedDrawer.addAll(open);}
        if(!AppIntegrity.trusted(this)){new AlertDialog.Builder(this).setTitle("เปิดแอปนี้ไม่ได้").setMessage("โปรดติดตั้ง Full Lock จากผู้พัฒนาอีกครั้ง").setCancelable(false).setPositiveButton("ปิด",(d,w)->finish()).show();return;}
        if(state!=null){pendingExportId=state.getString("pendingExportId");permissionAttempts=state.getInt("permissionAttempts",0);}
        if(state!=null){try{page=Page.valueOf(state.getString("page","FILTERS"));}catch(IllegalArgumentException ignored){}}
        else if(!p().getBoolean("permissionsReviewed",false))page=Page.PERMISSIONS;
        p().registerOnSharedPreferenceChangeListener(updates);render();
    }
    @Override protected void onSaveInstanceState(Bundle state){rememberPageScroll();rememberDrawer();for(var entry:pagePositions.entrySet()){String key="scroll:"+entry.getKey().name();state.putInt(key,entry.getValue().y());state.putString(key+":anchor",entry.getValue().anchor());state.putInt(key+":offset",entry.getValue().offset());}state.putInt("drawerScrollY",drawerScrollY);state.putBoolean("drawerOpen",drawer!=null);state.putBoolean("unwantedExpanded",unwantedExpanded);state.putStringArrayList("expandedDrawer",new java.util.ArrayList<>(expandedDrawer));state.putInt("permissionAttempts",permissionAttempts);state.putString("page",page.name());state.putString("pendingExportId",pendingExportId);super.onSaveInstanceState(state);}
    @Override protected void onStart(){super.onStart();foreground=true;historyForeground=page==Page.HISTORY;JobListener.restoreFloating();}
    @Override protected void onPause(){rememberPageScroll();if(profileNameEditor!=null)saveInlineProfileName(false);if(swipeBar!=null)swipeBar.cancelStop();cancelStopGesture=false;if(activeActivity.get()==this)activeActivity.clear();dismissProfiles();super.onPause();}
    @Override protected void onResume(){super.onResume();if(!AppIntegrity.trusted(this))return;activeActivity=new java.lang.ref.WeakReference<>(this);reconnect();JobListener.refreshFloating();render();refreshAccessDialog();RemoteAccess.check(this);Updates.check(this);if(!BuildConfig.LSPATCH_EDITION)frame.post(()->RootSetup.afterUpgrade(this,this::render));}
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused){if(!p().getBoolean("permissionsReviewed",false)&&!p().getBoolean("usageIntroSeen",false))usageGuide(true);else queuePermissionSetup();}}
    private void usageGuide(boolean first){
        if(introShowing||Updates.blocked(this))return;introShowing=true;
        AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle("เริ่มใช้ Full Lock").setMessage("1. เปิดสิทธิ์ตามคำแนะนำ แล้วกลับมาที่แอป\n\n2. เลือกราคา เส้นทาง และประเภทงานที่ต้องการ\n\n3. ปัดเพื่อเริ่มเปิดงานอัตโนมัติ แตะเพื่อหยุด\n\nFull Lock เปิดหน้างานให้ คุณปัดรับงานเอง\n\nเครื่องทั่วไปอ่านงานจากแจ้งเตือน ส่วนโหมดเครื่องรูทอ่านงานบนหน้า Driver เพิ่มได้").setPositiveButton(first?"เริ่มตั้งค่า":"เข้าใจแล้ว",(dialog,which)->p().edit().putBoolean("usageIntroSeen",true).apply()).setNeutralButton("ดูวิดีโอ",(dialog,which)->{p().edit().putBoolean("usageIntroSeen",true).apply();openExternal("https://youtu.be/9mETrKriXKQ");}));
        d.setOnDismissListener(dialog->{introShowing=false;if(first){p().edit().putBoolean("usageIntroSeen",true).apply();queuePermissionSetup();}});
    }
    private void queuePermissionSetup(){
        if(permissionQueued||page!=Page.PERMISSIONS||p().getBoolean("permissionsReviewed",false)||Updates.blocked(this))return;
        permissionQueued=true;
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            permissionQueued=false;
            if(isFinishing()||isDestroyed()||!hasWindowFocus()||page!=Page.PERMISSIONS||p().getBoolean("permissionsReviewed",false)||Updates.blocked(this))return;
            for(int step=0;step<PermissionSetup.TITLES.length;step++){
                if((permissionAttempts&(1<<step))!=0||PermissionSetup.ready(this,step))continue;
                permissionAttempts|=1<<step;
                Toast.makeText(this,"อนุญาต: "+PermissionSetup.TITLES[step]+" แล้วกลับมาที่ Full Lock",Toast.LENGTH_LONG).show();
                PermissionSetup.open(this,step);return;
            }
        },600);
    }
    @Override protected void onStop(){foreground=false;historyForeground=false;JobListener.refreshFloating();super.onStop();}
    @Override protected void onDestroy(){if(accessDialog!=null){accessDialog.dismiss();accessDialog=null;}if(mandatoryUpdate!=null)mandatoryUpdate.dismiss();p().unregisterOnSharedPreferenceChangeListener(updates);super.onDestroy();}
    @Override public void onBackPressed(){if(RemoteAccess.blocked()){finish();return;}if(Updates.updateRequired(this)){showUpdate(p().getString("updateAvailable",""));return;}if(profileNameEditor!=null){profileNameEditor=null;editingProfileId=null;render();return;}if(page==Page.PROFILES&&profileDeleteMode){profileDeleteMode=false;selectedProfileIds.clear();render();return;}if(profileDropdown!=null){dismissProfiles();return;}if(swipeBar!=null&&swipeBar.isConfirming()){swipeBar.cancelStop();return;}if(drawer!=null){closeDrawer();return;}if(page!=Page.FILTERS){page=Page.FILTERS;render();return;}super.onBackPressed();}
    private AlertDialog accessDialog;
    private TextView accessMessage;
    static void refreshAccessDialog() {
        MainActivity activity = activeActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!RemoteAccess.blocked()) {
            if (activity.accessDialog != null) {
                activity.accessDialog.dismiss();
                activity.accessDialog = null;
                activity.accessMessage = null;
                activity.render();
                Updates.check(activity);
                if (!BuildConfig.LSPATCH_EDITION) RootSetup.afterUpgrade(activity, activity::render);
            }
            return;
        }
        if (activity.accessDialog != null && activity.accessDialog.isShowing()) {
            activity.accessMessage.setText(RemoteAccess.message());
            return;
        }
        activity.showAccessDialog();
    }

    private void showAccessDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(12), dp(24), dp(8));
        accessMessage = new TextView(this);
        accessMessage.setText(RemoteAccess.message());
        accessMessage.setTextSize(16);
        accessMessage.setTextColor(AppTheme.ink(this));
        content.addView(accessMessage);

        Button copy = new Button(this);
        copy.setText("คัดลอกรหัสอุปกรณ์");
        copy.setAllCaps(false);
        copy.setTextColor(AppTheme.accent(this));
        content.addView(copy);
        TextView copyStatus = new TextView(this);
        copyStatus.setTextColor(AppTheme.ink(this));
        copyStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(copyStatus);
        copy.setOnClickListener(v -> {
            copyStatus.setText(copyDeviceCode()
                    ? "คัดลอกแล้ว · ส่งรหัสให้แอดมิน"
                    : "คัดลอกไม่สำเร็จ · แตะเพื่อลองใหม่");
            UiMotion.enter(copyStatus, false);
        });

        LinearLayout feedback = new LinearLayout(this);
        feedback.setGravity(Gravity.CENTER_VERTICAL);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
        progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(AppTheme.accent(this)));
        progress.setVisibility(View.INVISIBLE);
        LinearLayout.LayoutParams spinner = new LinearLayout.LayoutParams(dp(20), dp(20));
        spinner.setMarginEnd(dp(8));
        feedback.addView(progress, spinner);
        TextView status = new TextView(this);
        status.setTextColor(AppTheme.ink(this));
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.addView(status, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        content.addView(feedback);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("ตรวจสิทธิ์ Full Lock")
                .setView(content)
                .setCancelable(false)
                .setNegativeButton("ออก", (d, which) -> finish())
                .setPositiveButton("ตรวจอีกครั้ง", null)
                .create();
        accessDialog = dialog;
        dialog.show();
        AppTheme.styleDialog(this, dialog);
        UiMotion.enter(content, true);
        Button retry = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        retry.setOnClickListener(v -> {
            retry.setEnabled(false);
            retry.setText("กำลังตรวจ…");
            status.setText("กำลังตรวจสิทธิ์…");
            progress.setVisibility(View.VISIBLE);
            UiMotion.enter(feedback, true);
            RemoteAccess.check(this, success -> {
                if (accessDialog != dialog || !dialog.isShowing() || isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.INVISIBLE);
                status.setText(success ? "ตรวจแล้ว · ยังใช้งานไม่ได้" : "ตรวจไม่สำเร็จ · ลองอีกครั้ง");
                UiMotion.enter(feedback, false);
                retry.setText("ตรวจอีกครั้ง");
                retry.setEnabled(true);
            });
        });
    }

    private boolean copyDeviceCode() {
        try {
            String code = RemoteAccess.deviceCode(this);
            getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("รหัสอุปกรณ์", code));
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
    static boolean showUpdate(String version){
        MainActivity a=activeActivity.get();if(a==null||a.isFinishing()||a.isDestroyed()||RemoteAccess.blocked())return false;
        if(a.mandatoryUpdate!=null&&a.mandatoryUpdate.isShowing())return true;
        a.dismissProfiles();a.closeDrawer();if(a.swipeBar!=null)a.swipeBar.cancelStop();
        a.showUpdateDialog(version);
        return true;
    }

    private void showUpdateDialog(String version) {
        String description = "เวอร์ชัน " + version + Updates.releaseNotes(this, version);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("กรุณาอัปเดต Full Lock")
                .setMessage(description)
                .setCancelable(false)
                .setPositiveButton("ดาวน์โหลดและติดตั้ง", null)
                .setNeutralButton("เปิดเว็บ", null)
                .create();
        mandatoryUpdate = dialog;
        dialog.show();
        AppTheme.styleDialog(this, dialog);
        Button download = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button web = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        web.setOnClickListener(view -> openExternal(Updates.DOWNLOAD));
        download.setOnClickListener(view -> {
            if (RemoteAccess.blocked()) return;
            download.setEnabled(false);
            web.setEnabled(false);
            dialog.setMessage(description + "\n\nกำลังเตรียมดาวน์โหลด…");
            boolean started = Updates.download(this, version, percent -> {
                if (dialog.isShowing()) dialog.setMessage(description + "\n\nกำลังดาวน์โหลด " + percent + "%");
            }, (release, ready) -> {
                if (!dialog.isShowing() || isFinishing() || isDestroyed()) return;
                download.setEnabled(true);
                web.setEnabled(true);
                if (!ready) {
                    dialog.setMessage(description + "\n\nดาวน์โหลดหรือตรวจสอบไฟล์ไม่สำเร็จ · ลองอีกครั้งหรือเปิดเว็บ");
                    return;
                }
                String status = "เวอร์ชัน " + release + Updates.releaseNotes(this, release);
                dialog.setMessage(status + "\n\nพร้อมติดตั้ง");
                download.setText("ติดตั้งอัปเดต");
                download.setOnClickListener(button -> {
                    if (UpdateApkProvider.file(this).isFile()) openUpdateInstaller(dialog, status);
                    else {
                        dialog.dismiss();
                        showUpdateDialog(release);
                    }
                });
                if (activeActivity.get() == this) openUpdateInstaller(dialog, status);
            });
            if (!started) {
                dialog.setMessage(description + "\n\nกำลังเตรียมไฟล์จากรอบก่อน · แตะเพื่อลองอีกครั้ง");
                download.setEnabled(true);
                web.setEnabled(true);
            }
        });
    }

    private void openUpdateInstaller(AlertDialog dialog, String description) {
        if (RemoteAccess.blocked()) return;
        try {
            if (!getPackageManager().canRequestPackageInstalls()) {
                dialog.setMessage(description + "\n\nอนุญาตให้ Full Lock ติดตั้งแอปจากแหล่งนี้ แล้วกลับมาแตะติดตั้งอัปเดต");
                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            Uri apk = UpdateApkProvider.uri(this);
            Intent installer = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(apk, UpdateApkProvider.MIME)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(installer);
        } catch (ActivityNotFoundException | SecurityException error) {
            dialog.setMessage(description + "\n\nเปิดหน้าติดตั้งไม่ได้ · ดาวน์โหลดจากเว็บได้");
        }
    }
    static void cancelPendingStop(){MainActivity activity=activeActivity.get();if(activity!=null&&activity.swipeBar!=null)activity.swipeBar.cancelStop();}
    private final java.util.Set<String> touchedDrawerSections=new java.util.HashSet<>();private float drawerTouchX,drawerTouchY;private boolean drawerDragCollapsed;
    private boolean containsTouch(View view,float x,float y){if(view==null||view.getVisibility()!=View.VISIBLE)return false;android.graphics.Rect bounds=new android.graphics.Rect();return view.getGlobalVisibleRect(bounds)&&bounds.contains((int)x,(int)y);}
    private void collapseUnrelatedDrawerSections(){if(drawer==null)return;for(String[] section:DRAWER_SECTIONS){View content=drawer.findViewWithTag(section[0]);TextView heading=drawer.findViewWithTag(section[1]);if(content!=null&&content.getVisibility()==View.VISIBLE&&!touchedDrawerSections.contains(section[0])){UiMotion.visibility(content,false);expandedDrawer.remove(section[0]);if(heading!=null)heading.setText(heading.getText().toString().replace("▴","▾"));}}}
    @Override public boolean dispatchTouchEvent(MotionEvent event){
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN){touchedDrawerSections.clear();drawerTouchX=event.getRawX();drawerTouchY=event.getRawY();drawerDragCollapsed=false;if(drawer!=null)for(String[] section:DRAWER_SECTIONS)if(containsTouch(drawer.findViewWithTag(section[0]),drawerTouchX,drawerTouchY)||containsTouch(drawer.findViewWithTag(section[1]),drawerTouchX,drawerTouchY))touchedDrawerSections.add(section[0]);}
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN){cancelStopGesture=false;if(swipeBar!=null&&swipeBar.isConfirming()&&!swipeBar.confirmationContains(event.getRawX(),event.getRawY())){int[] at=new int[2];swipeBar.getLocationOnScreen(at);cancelStopGesture=event.getRawX()>=at[0]&&event.getRawX()<at[0]+swipeBar.getWidth()&&event.getRawY()>=at[1]&&event.getRawY()<at[1]+swipeBar.getHeight();swipeBar.cancelStop();}}
        if(cancelStopGesture){if(event.getActionMasked()==MotionEvent.ACTION_UP||event.getActionMasked()==MotionEvent.ACTION_CANCEL)cancelStopGesture=false;return true;}boolean handled=super.dispatchTouchEvent(event);int action=event.getActionMasked();boolean drag=action==MotionEvent.ACTION_MOVE&&!drawerDragCollapsed&&Math.hypot(event.getRawX()-drawerTouchX,event.getRawY()-drawerTouchY)>ViewConfiguration.get(this).getScaledTouchSlop();if(drag||action==MotionEvent.ACTION_UP){if(drag)drawerDragCollapsed=true;collapseUnrelatedDrawerSections();}return handled;
    }
    private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private void space(LinearLayout l,int h){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
    private void line(LinearLayout l){View v=new View(this);v.setBackgroundColor(AppTheme.divider(this));l.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    private void rememberPageScroll(){
        if(pageScroll==null||renderedPage==null||restoringScroll||!pageScroll.isLaidOut())return;
        int y=pageScroll.getScrollY();String anchor="";int offset=0;
        if(body!=null)for(int i=0;i<body.getChildCount();i++){View child=body.getChildAt(i);if(child.getBottom()>y&&child.getTag() instanceof String key){anchor=key;offset=child.getTop()-y;break;}}
        pagePositions.put(renderedPage,new ScrollPosition(y,anchor,offset));
        if(renderedPage==Page.FILTERS){filterScrollY=y;p().edit().putInt("filterScrollY",y).apply();}
    }
    private void rememberDrawer(){
        if(drawer==null)return;if(drawerScroll!=null&&!restoringDrawerScroll&&drawerScroll.isLaidOut())drawerScrollY=drawerScroll.getScrollY();
        for(String[] section:DRAWER_SECTIONS){View content=drawer.findViewWithTag(section[0]);if(content!=null){if(content.getVisibility()==View.VISIBLE)expandedDrawer.add(section[0]);else expandedDrawer.remove(section[0]);}}
    }
    private void scheduleRender(){if(repaintQueued)return;repaintQueued=true;new Handler(Looper.getMainLooper()).post(()->{repaintQueued=false;if(!isFinishing()&&!isDestroyed())render();});}
    private void restorePageScroll(ScrollView scroll,LinearLayout content,ScrollPosition position){
        scroll.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener(){public boolean onPreDraw(){
            if(pageScroll!=scroll){if(scroll.getViewTreeObserver().isAlive())scroll.getViewTreeObserver().removeOnPreDrawListener(this);return true;}
            if(!scroll.isLaidOut()||scroll.getHeight()==0||content.getHeight()==0)return true;
            scroll.getViewTreeObserver().removeOnPreDrawListener(this);int y=position.y();
            if(!position.anchor().isEmpty())for(int i=0;i<content.getChildCount();i++){View child=content.getChildAt(i);if(position.anchor().equals(child.getTag())){y=child.getTop()-position.offset();break;}}
            scroll.scrollTo(0,Math.max(0,Math.min(y,Math.max(0,content.getHeight()-scroll.getHeight()))));restoringScroll=false;
            if(renderedPage==Page.FILTERS)filterScrollY=scroll.getScrollY();return true;
        }});
    }
    private void navigate(Page destination){closeDrawer();page=destination;render();}
    private void render(){
        boolean changedPage=renderedPage!=null&&renderedPage!=page;rememberPageScroll();rememberDrawer();boolean keepDrawer=restoreDrawer||(drawer!=null&&renderedPage==page);restoreDrawer=false;priorityPanel=null;
        profileNameEditor=null;editingProfileId=null;profileDeleteConfirm=null;profileDeleteCount=null;
        if(swipeBar!=null)swipeBar.cancelStop();swipeBar=null;dismissProfiles();historyForeground=foreground&&page==Page.HISTORY;JobListener.refreshFloating();
        accent=AppTheme.accent(this);ink=AppTheme.ink(this);muted=AppTheme.muted(this);drawer=null;
        int systemFlags=AppTheme.inverted(this)?0:View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        getWindow().getDecorView().setSystemUiVisibility(systemFlags);getWindow().setStatusBarColor(AppTheme.page(this));getWindow().setNavigationBarColor(AppTheme.surface(this));
        frame=new FrameLayout(this);frame.setBackgroundColor(AppTheme.page(this));root=column();root.setBackgroundColor(AppTheme.page(this));frame.addView(root);
        frame.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
        LinearLayout header=column();header.setTag("app-header");header.setBackgroundColor(accent);header.setElevation(dp(7));header.setOutlineProvider(android.view.ViewOutlineProvider.BOUNDS);root.setClipChildren(false);root.setClipToPadding(false);pad(header,22,4,22,page==Page.FILTERS?10:20);root.addView(header);
        int on=AppTheme.onAccent(this);LinearLayout toolbar=row();TextView menu=label("☰",28,on,false);pad(menu,0,0,17,0);menu.setContentDescription("เปิดเมนู");menu.setTag("open-menu");menu.setOnClickListener(v->showDrawer());toolbar.addView(menu);
        TextView brand=label("FULL LOCK",17,on,true);brand.setGravity(Gravity.CENTER_VERTICAL);brand.setLetterSpacing(.10f);toolbar.addView(brand,new LinearLayout.LayoutParams(0,dp(48),1));
        String status=p().getBoolean("enabled",false)?"● อัตโนมัติ":"● อ่านงาน";toolbar.addView(label(status,12,on,false));header.addView(toolbar);space(header,page==Page.FILTERS?2:13);
        String title=page==Page.PROFILES?"จัดการโปรไฟล์":page==Page.HISTORY?"ประวัติงาน":page==Page.THEME?"ธีม":page==Page.PERMISSIONS?(p().getBoolean("permissionsReviewed",false)?"การอนุญาตสิทธิ์":"เตรียมใช้งาน"):"ตัวกรองงาน";
        header.addView(label(title,page==Page.FILTERS?22:27,on,true));space(header,page==Page.FILTERS?0:4);
        String subtitle=page==Page.PROFILES?"เพิ่ม นำเข้า และจัดโปรไฟล์ของคุณ":page==Page.HISTORY?"ดูงานที่เข้าและผลการเลือก":page==Page.THEME?"เลือกสีในแบบของคุณ":page==Page.PERMISSIONS?"เลือกสิ่งที่ต้องการให้แอปช่วย":"เลือกงานที่ใช่ แล้วปัดรับด้วยตัวคุณเอง";
        if(page!=Page.FILTERS)header.addView(label(subtitle,14,on,false));
        if(page==Page.FILTERS)profileHeader(header,on);
        ScrollView scroll=new ScrollView(this);pageScroll=scroll;renderedPage=page;scroll.setTag("page-scroll");scroll.setFillViewport(true);scroll.setFocusableInTouchMode(true);scroll.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);restoringScroll=true;scroll.setOnScrollChangeListener((View v,int x,int y,int oldX,int oldY)->{if(pageScroll==scroll&&renderedPage==Page.FILTERS&&!restoringScroll)filterScrollY=y;});root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=column();pad(body,16,14,16,16);scroll.addView(body);
        restorePageScroll(scroll,body,pagePositions.getOrDefault(page,new ScrollPosition(0,"",0)));
        switch(page){case PROFILES:profilesBody();break;case HISTORY:historyBody();break;case THEME:themeBody();break;case PERMISSIONS:permissionsBody();break;default:settingsBody();}
        if(page==Page.FILTERS||page==Page.HISTORY)footer();
        if(page==Page.PROFILES&&profileDeleteMode)profileDeleteFooter();
        setContentView(frame);scroll.requestFocus();if(changedPage)UiMotion.enter(body,true);if(keepDrawer)showDrawer(false);
    }
    private void footer(){
        LinearLayout footer=column();footer.setBackgroundColor(AppTheme.surface(this));pad(footer,16,10,16,12);View border=new View(this);border.setBackgroundColor(accent);footer.addView(border,new LinearLayout.LayoutParams(-1,dp(2)));space(footer,9);
        footer.addView(label("อ่านงานตลอด · คุณปัดรับงานเอง",14,ink,true));space(footer,3);
        footer.addView(label(p().getBoolean("enabled",false)?"เปิดงานที่ตรงเงื่อนไขให้อัตโนมัติ":"ยังไม่เปิดงานให้ · แตะงานในปุ่มลอยเพื่อเปิดเอง",11,muted,false));space(footer,9);
        SwipeBar swipe=new SwipeBar(this,p().getBoolean("enabled",false),()->{
            boolean current=p().getBoolean("enabled",false);
            if(!current&&!PermissionSetup.reading(this)){page=Page.PERMISSIONS;render();Toast.makeText(this,"อนุญาตอ่านแจ้งเตือนก่อน",Toast.LENGTH_SHORT).show();return false;}
            p().edit().putBoolean("enabled",!current).apply();reconnect();render();return true;
        });swipeBar=swipe;footer.addView(swipe,new LinearLayout.LayoutParams(-1,dp(54)));root.addView(footer);
    }
    private LinearLayout card(String number,String title){
        LinearLayout outer=column();outer.setTag("card:"+number+"|"+title);outer.setBackground(AppTheme.background(AppTheme.surface(this),dp(4)));outer.setClipToOutline(true);outer.setElevation(dp(2));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(14);body.addView(outer,lp);
        boolean band=page==Page.FILTERS&&title!=null;
        if(band){LinearLayout heading=column();pad(heading,17,10,17,10);heading.setBackgroundColor(accent);if(number!=null)heading.addView(label(number,11,AppTheme.onAccent(this),true));heading.addView(label(title,18,AppTheme.onAccent(this),true));outer.addView(heading);}
        LinearLayout content=column();pad(content,17,band?7:15,17,12);outer.addView(content);
        if(!band){if(number!=null){content.addView(label(number,11,accent,true));space(content,4);}if(title!=null){content.addView(label(title,19,ink,true));space(content,8);}}
        return content;
    }
    private void toggle(LinearLayout parent,String title,String subtitle,String key,boolean fallback){
        LinearLayout r=row();pad(r,0,9,0,9);LinearLayout texts=column();texts.addView(label(title,16,ink,true));if(subtitle!=null){space(texts,2);texts.addView(label(subtitle,12,muted,false));}r.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        UiMotion.feedback(r);Switch control=new BoldSwitch(this,switchScale(parent));control.setTag(key);control.setContentDescription(title);control.setChecked(p().getBoolean(key,fallback));
        final boolean[] testerConfirmed={false};control.setOnCheckedChangeListener((v,checked)->{if(key.equals("autoAccept")&&checked&&!testerConfirmed[0]){control.setChecked(false);dialog(new AlertDialog.Builder(this).setTitle("เปิดปัดรับงานอัตโนมัติ?").setMessage("Full Lock จะปัดรับงานบนหน้า Driver เมื่องานตรงเงื่อนไขและเริ่มทำงานไว้\n\nระบบอาจอ่านข้อมูลหรือตำแหน่งผิด และอาจรับงานที่คุณไม่ต้องการ หากรับสำเร็จ คุณต้องรับผิดชอบการส่งงานหรือการยกเลิกตามกติกาของ Driver\n\nเมื่อเปิดภาพจำลองด้วย ภาพนิ้วจะแสดงตามการปัดจริงโดยใช้ตำแหน่งและเวลาเดียวกัน ฟีเจอร์นี้ยังไม่ได้ทดสอบรับงานจริง โปรดตรวจเงื่อนไขก่อนเปิดใช้").setNegativeButton("ยกเลิก",null).setPositiveButton("ยืนยันเปิดใช้งาน",(d,w)->{testerConfirmed[0]=true;control.setChecked(true);testerConfirmed[0]=false;}));return;}if(key.equals("autoAccept"))AutoAcceptActions.cancel();var edit=p().edit().putBoolean(key,checked);if(key.equals("rootRepeatOn"))edit.putBoolean("rootNoRepeat",!checked);edit.apply();refreshPrioritySummary();if("floatingEnabled".equals(key)&&checked&&!Settings.canDrawOverlays(this)){page=Page.PERMISSIONS;render();}});r.addView(control);r.setOnClickListener(v->control.toggle());parent.addView(r);
    }
    private View item(LinearLayout parent,String title,String value,Runnable action){
        LinearLayout r=row();pad(r,0,13,0,13);r.addView(label(title,14,ink,false),new LinearLayout.LayoutParams(0,-2,1));TextView detail=label(value.isEmpty()?"›":value+"  ›",13,accent,false);detail.setGravity(Gravity.END);detail.setMaxWidth(dp(160));r.addView(detail);UiMotion.feedback(r);r.setOnClickListener(v->action.run());parent.addView(r);return r;
    }
    private void settingsBody(){
        LinearLayout c=card("01 / ราคา","฿ ช่วงราคาที่ต้องการ");toggle(c,"เลือกราคา","รับเฉพาะช่วงราคาที่ตั้งไว้","price",true);line(c);
        LinearLayout prices=row();priceBox(prices,"ต่ำสุด","min","100");priceBox(prices,"สูงสุด","max","2000");c.addView(prices);line(c);
        String[] formulas={"ราคางาน","ราคางาน + ทิป","หักค่าธรรมเนียม","หักค่าธรรมเนียม + ทิป"};
        item(c,"ราคาที่ใช้เทียบ",formulas[Math.max(0,Math.min(3,p().getInt("formula",0)))],()->choose("ราคาที่ใช้เทียบ","formula",formulas));item(c,"ค่าธรรมเนียม",p().getInt("fee",20)+"%",()->number("ค่าธรรมเนียม (%)","fee",20,0,100));
        c=card("02 / พื้นที่","⌾ เส้นทางที่ต้องการ");toggle(c,"เลือกต้นทาง",null,"originOn",false);areaTags(c,"○ ต้นทาง","origins","ต้นทาง");line(c);toggle(c,"เลือกปลายทาง",null,"destOn",false);areaTags(c,"● ปลายทาง","destinations","ปลายทาง");
        line(c);LinearLayout excluded=column();excluded.setTag("excluded-routes");c.addView(excluded);
        TextView expand=label((unwantedExpanded?"▴ ":"▾ ")+"เส้นทางที่ไม่ต้องการ",15,accent,true);expand.setTag("excluded-toggle");UiMotion.feedback(expand);pad(expand,0,13,0,13);excluded.addView(expand);
        LinearLayout blocked=column();blocked.setTag("excluded-settings");blocked.setVisibility(unwantedExpanded?View.VISIBLE:View.GONE);excluded.addView(blocked);expand.setOnClickListener(v->{unwantedExpanded=!unwantedExpanded;UiMotion.visibility(blocked,unwantedExpanded);expand.setText((unwantedExpanded?"▴ ":"▾ ")+"เส้นทางที่ไม่ต้องการ");});
        blocked.addView(label("ข้ามพื้นที่เหล่านี้ แม้ตรงเส้นทางที่ต้องการ",12,muted,false));toggle(blocked,"ไม่รับต้นทาง",null,"excludeOriginOn",false);areaTags(blocked,"○ ต้นทาง","excludedOrigins","ต้นทางที่ไม่ต้องการ");line(blocked);toggle(blocked,"ไม่รับปลายทาง",null,"excludeDestOn",false);areaTags(blocked,"● ปลายทาง","excludedDestinations","ปลายทางที่ไม่ต้องการ");
        c=card("03 / งาน","▣ ประเภทงาน");serviceChoice(c);line(c);jobChoices(c,"เวลา","type",new String[]{"ขนส่งทันที","งานล่วงหน้า"},true);

        if(RootMode.enabled(this))rootFilterCard();
        c=card(null,null);c.addView(label("ⓘ งานที่ตรงเงื่อนไขจะแสดง ✓",13,ink,true));space(c,5);c.addView(label("อ่านงานได้แม้ยังไม่เริ่มอัตโนมัติ\nค่าธรรมเนียมหักเฉพาะราคางาน ไม่หักทิป",12,muted,false));
    }
    private static final String[] SERVICE_OPTIONS={"ไม่มีบริการเสริม","COD","กล่องอาหาร","เอกสาร","ไป-กลับ","ช่วยยก","รถเข็น","ฝากส่ง","ความสูงพิเศษ","ความยาวพิเศษ","น้ำหนักพิเศษ","เหมารายชั่วโมง"};
    private void rootModeBar(LinearLayout nav){LinearLayout c=column();nav.addView(c);c.setTag("root-mode-bar");LinearLayout bar=row();TextView title=label("อ่านงานบนหน้า Driver (รูท)",16,ink,true);title.setGravity(Gravity.CENTER_VERTICAL);bar.addView(title,new LinearLayout.LayoutParams(0,dp(52),1));Switch control=new BoldSwitch(this,.82f);control.setTag("root-mode-toggle");control.setContentDescription("อ่านงานบนหน้า Driver (รูท)");control.setChecked(RootMode.enabled(this));bar.addView(control);c.addView(bar);bar.setOnClickListener(v->control.toggle());control.setOnCheckedChangeListener((button,on)->{if(!on){RootMode.setEnabled(this,false);JobListener.refreshFloating();scheduleRender();}else RootSetup.begin(this,this::scheduleRender);});}
    private void rootOpeningSettings(LinearLayout options){toggle(options,"เปิดงานซ้ำ","เปิดงานเดิมอีกครั้งหลังครบเวลา","rootRepeatOn",true);LinearLayout delay=column();delay.setTag("root-repeat-options");UiMotion.visibility(delay,p().getBoolean("rootRepeatOn",!p().getBoolean("rootNoRepeat",false)));options.addView(delay);space(delay,4);LinearLayout repeat=row();repeat.addView(label("เว้นเวลาก่อนเปิดซ้ำ",14,ink,true),new LinearLayout.LayoutParams(0,-2,1));TextView value=label("",13,accent,true);value.setTag("root-repeat-value");repeat.addView(value);delay.addView(repeat);SeekBar slider=new SeekBar(this);slider.setTag("root-repeat-slider");slider.setContentDescription("เว้นเวลาก่อนเปิดซ้ำ 0 ถึง 20 วินาที");slider.setMax(20);slider.setProgress(Math.max(0,Math.min(20,p().getInt("rootRepeatSeconds",0))));value.setText(slider.getProgress()==0?"0 วินาที · ทันที":slider.getProgress()+" วินาที");slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));delay.addView(slider,new LinearLayout.LayoutParams(-1,dp(34)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){value.setText(n==0?"0 วินาที · ทันที":n+" วินาที");if(user)p().edit().putInt("rootRepeatSeconds",n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});toggle(options,"ย้อนกลับอัตโนมัติ","เมื่องานจากแจ้งเตือนไม่ตรงเงื่อนไข","rootDetailReturnOn",true);LinearLayout back=column();back.setTag("root-return-options");UiMotion.visibility(back,p().getBoolean("rootDetailReturnOn",true));options.addView(back);secondsSlider(back,"หน่วงเวลาก่อนย้อนกลับ","rootDetailReturnSeconds",3);}


    private void secondsSlider(LinearLayout parent,String title,String key,int fallback){LinearLayout row=row();row.addView(label(title,14,ink,true),new LinearLayout.LayoutParams(0,-2,1));TextView value=label("",13,accent,true);row.addView(value);parent.addView(row);SeekBar slider=new SeekBar(this);slider.setTag(key+"-slider");slider.setContentDescription(title+" 0 ถึง 20 วินาที");slider.setMax(20);slider.setProgress(Math.max(0,Math.min(20,p().getInt(key,fallback))));value.setText(slider.getProgress()==0?"0 วินาที · ทันที":slider.getProgress()+" วินาที");slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));parent.addView(slider,new LinearLayout.LayoutParams(-1,dp(34)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int seconds,boolean user){value.setText(seconds==0?"0 วินาที · ทันที":seconds+" วินาที");if(user)p().edit().putInt(key,seconds).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});}
    private void rootFilterCard(){
        LinearLayout c;
        c=card("04 / การจ่าย","ประเภทการจ่าย");c.setTag("root-card-4");rootChecks(c,"rootPayment",new String[]{"เครดิต","เงินสด"});
        c=card("05 / รูปแบบ","รูปแบบงาน");c.setTag("root-card-5");rootChecks(c,"rootPricing",new String[]{"ส่งปกติ","ส่งด่วนพิเศษ","ส่งประหยัด"});
        c=card("06 / จุดรับ","ระยะห่างจากต้นทาง");c.setTag("root-pickup-card");rootSingleBound(c,"ใช้ระยะห่างจากต้นทาง (กม.)","rootPickup","ระยะห่างสูงสุด (กม.)","100",false);c.addView(label("ระยะจากคุณไปจุดรับ · รอข้อมูลก่อนเปิดงาน",12,muted,false));
        c=card("07 / ระยะทางและราคา","ราคาเฉลี่ย/กม.");c.setTag("root-card-6");rootSingleBound(c,"เลือกราคาเฉลี่ย/กม.","rootRate","ราคาเฉลี่ยขั้นต่ำ/กม.","0",true);c.addView(label("ใช้ค่าธรรมเนียมและวิธีคิดราคาเดียวกับการ์ด 1",12,muted,false));line(c);rootRangeBoxes(c,"เลือกระยะทางงาน (กม.)","rootDistance","100","");toggle(c,"รวมระยะห่างจากจุดรับ",null,"rootRateIncludePickup",false);
        c=card("08 / บริการ","บริการเสริม");c.setTag("root-card-7");toggle(c,"ใช้ตัวกรองบริการเสริม",null,"rootServicesOn",false);LinearLayout services=column();services.setTag("root-services-options");c.addView(services);UiMotion.visibility(services,p().getBoolean("rootServicesOn",false));rootChecks(services,"rootServices",SERVICE_OPTIONS);
        c=card("09 / ลำดับ","ลำดับความสำคัญ");c.setTag("root-card-8");toggle(c,"ใช้ลำดับความสำคัญ",null,"rootPriorityOn",false);priorityPanel=column();priorityPanel.setTag("root-priority-settings");c.addView(priorityPanel);drawPriorityPanel();
    }
    private void rootChecks(LinearLayout parent,String key,String[] names){parent.addView(label("เลือกได้มากกว่า 1 · ไม่เลือกคือไม่กรอง",12,muted,false));LinearLayout pair=null;for(int index=0;index<names.length;index++){String name=names[index];if(index%2==0){pair=row();parent.addView(pair,new LinearLayout.LayoutParams(-1,-2));}CheckBox box=new CheckBox(this);box.setTag(key+"-"+name);box.setText(name);if(key.equals("rootPayment")){android.text.SpannableString text=new android.text.SpannableString(name+"  \uFFFC");text.setSpan(new android.text.style.ScaleXSpan(3f),name.length(),text.length()-1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);text.setSpan(new android.text.style.ImageSpan(new PaymentSymbol(this,name.equals("เงินสด"),accent),android.text.style.ImageSpan.ALIGN_CENTER),text.length()-1,text.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);box.setText(text);}box.setTextColor(ink);box.setTextSize(15);box.setMinHeight(dp(46));box.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));box.setChecked(RootRules.list(p().getString(key,"")).contains(name));pair.addView(box,new LinearLayout.LayoutParams(0,-2,1));if(index==names.length-1&&index%2==0)pair.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));box.setOnCheckedChangeListener((button,on)->{java.util.Set<String> selected=new java.util.LinkedHashSet<>(RootRules.list(p().getString(key,"")));if(on)selected.add(name);else selected.remove(name);var edit=p().edit();if(key.equals("rootPayment")&&p().getBoolean("rootPriorityOn",false))edit.putString("rootPriority",String.join(",",PriorityOrder.mergeActive(RootRules.list(p().getString("rootPriority","")),RootRules.priorities(Store.ruleData(this)))));edit.putString(key,String.join(",",selected)).apply();refreshPrioritySummary();});}}
    private void rootSingleBound(LinearLayout parent,String title,String prefix,String caption,String fallback,boolean minimum){toggle(parent,title,null,prefix+"On",false);String key=prefix+(minimum?"Min":"Max");LinearLayout box=column();pad(box,8,14,8,14);box.addView(label(caption,12,muted,false));box.addView(label(p().getString(key,fallback),26,ink,true));parent.addView(box);box.setOnClickListener(v->{EditText field=input(p().getString(key,fallback),8194);AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle(caption).setView(field).setNegativeButton("ยกเลิก",null).setPositiveButton("บันทึก",null));d.getButton(-1).setOnClickListener(button->{String raw=field.getText().toString().trim();if(!raw.matches("[0-9]{1,6}(\\.[0-9]{1,2})?")){field.setError("กรอกตัวเลขตั้งแต่ 0 ขึ้นไป");return;}var edit=p().edit().putString(key,new BigDecimal(raw).toPlainString());if(!minimum)edit.putString(prefix+"Min","0");edit.apply();d.dismiss();render();});});}
    private void areaTags(LinearLayout parent,String title,String key,String editorTitle){item(parent,title,"แก้ไข",()->area(editorTitle,key));String raw=p().getString(key,"");if(raw.isBlank()){parent.addView(label("ยังไม่เลือก",13,muted,false));return;}ScrollView scroll=new ScrollView(this);scroll.setTag("area-tags-"+key);scroll.setNestedScrollingEnabled(true);scroll.setFillViewport(false);AreaTagLayout tags=new AreaTagLayout(this,raw,()->area(editorTitle,key));scroll.addView(tags,new ScrollView.LayoutParams(-1,-2));parent.addView(scroll,new LinearLayout.LayoutParams(-1,-2));tags.post(()->{if(tags.getHeight()>dp(76)){scroll.getLayoutParams().height=dp(76);scroll.requestLayout();}});scroll.setOnTouchListener((v,event)->{if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN)v.getParent().requestDisallowInterceptTouchEvent(true);if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP||event.getActionMasked()==android.view.MotionEvent.ACTION_CANCEL)v.getParent().requestDisallowInterceptTouchEvent(false);return false;});}
    private void rootRangeBoxes(LinearLayout parent,String title,String prefix,String max,String unit){toggle(parent,title,null,prefix+"On",false);LinearLayout values=row();rootBoundBox(values,"ต่ำสุด",prefix+"Min",prefix+"Max","0",max,unit);rootBoundBox(values,"สูงสุด",prefix+"Max",prefix+"Min",max,"0",unit);parent.addView(values);}
    private void rootBoundBox(LinearLayout parent,String title,String key,String other,String fallback,String otherDefault,String unit){LinearLayout box=column();pad(box,8,14,8,14);box.addView(label(title,12,muted,false));space(box,5);box.addView(label(unit+p().getString(key,fallback),26,ink,false));parent.addView(box,new LinearLayout.LayoutParams(0,-2,1));box.setOnClickListener(v->{EditText input=input(p().getString(key,fallback),8194);AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle(title).setView(input).setPositiveButton("บันทึก",null).setNegativeButton("ยกเลิก",null));d.getButton(-1).setOnClickListener(view->{try{String raw=input.getText().toString();if(!raw.matches("[0-9]{1,6}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException();BigDecimal n=new BigDecimal(raw),opposite=new BigDecimal(p().getString(other,otherDefault));if(key.endsWith("Min")?n.compareTo(opposite)>0:n.compareTo(opposite)<0)throw new IllegalArgumentException();p().edit().putString(key,n.toPlainString()).apply();d.dismiss();render();}catch(Exception error){input.setError("ตรวจช่วงค่าอีกครั้ง");}});});}
    private static final String[] PRIORITY_NAMES={"ราคา","ประเภทงาน","ระยะทางงาน","ราคาเฉลี่ย/กม.","ประเภทการจ่าย"};
    private void refreshPrioritySummary(){if(frame!=null){View back=frame.findViewWithTag("root-return-options");if(back!=null)UiMotion.visibility(back,p().getBoolean("rootDetailReturnOn",true));}if(frame!=null){View delay=frame.findViewWithTag("root-repeat-options");if(delay!=null)UiMotion.visibility(delay,p().getBoolean("rootRepeatOn",!p().getBoolean("rootNoRepeat",false)));}if(frame!=null){View services=frame.findViewWithTag("root-services-options");if(services!=null)UiMotion.visibility(services,p().getBoolean("rootServicesOn",false));}if(priorityPanel!=null)drawPriorityPanel();}
    private String priorityName(String key){int i=java.util.Arrays.asList(RootRules.PRIORITY_CRITERIA).indexOf(key);return i<0?key:PRIORITY_NAMES[i];}
    private String priorityDirection(String key,String direction){boolean desc=direction.equals("desc");return key.equals("timing")?(desc?"ล่วงหน้าก่อน":"ทันทีก่อน"):key.equals("payment")?(desc?"เครดิตก่อน":"เงินสดก่อน"):(desc?"มากก่อน":"น้อยก่อน");}
    private void drawPriorityPanel(){if(priorityPanel==null)return;priorityPanel.removeAllViews();boolean enabled=p().getBoolean("rootPriorityOn",false);UiMotion.visibility(priorityPanel,enabled);if(!enabled)return;priorityPanel.addView(label("กดค้าง 0.3 วินาที แล้วลากเพื่อจัดอันดับ\nแตะลำดับมาก–น้อยหรือประเภทที่ต้องการเพื่อสลับ",12,muted,false));java.util.List<String> order=RootRules.priorities(Store.ruleData(this));for(int i=0;i<order.size();i++){String[] parts=order.get(i).split(":");final String key=parts[0];LinearLayout row=row();row.setTag("priority-row-"+key);pad(row,8,8,8,8);row.setBackground(AppTheme.background(AppTheme.tint(this),dp(4)));TextView grip=label("≡",24,muted,true);pad(grip,0,0,10,0);row.addView(grip);row.addView(label((i+1)+". "+priorityName(key),14,ink,true),new LinearLayout.LayoutParams(0,dp(42),1));TextView direction=label(priorityDirection(key,parts[1])+" ⇅",12,accent,true);direction.setTag("priority-direction-"+key);pad(direction,8,10,4,10);row.addView(direction);direction.setOnClickListener(v->{java.util.List<String> current=RootRules.priorities(Store.ruleData(this));for(int n=0;n<current.size();n++)if(current.get(n).startsWith(key+":"))current.set(n,key+(parts[1].equals("desc")?":asc":":desc"));p().edit().putString("rootPriority",String.join(",",PriorityOrder.mergeActive(RootRules.list(p().getString("rootPriority","")),current))).apply();drawPriorityPanel();});
        Handler handler=new Handler(Looper.getMainLooper());float[] down=new float[2];Runnable hold=()->{if(!hasWindowFocus()||!row.isAttachedToWindow())return;rankDragging=true;row.getParent().requestDisallowInterceptTouchEvent(true);row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);if(row.startDragAndDrop(ClipData.newPlainText("อันดับ",key),new View.DragShadowBuilder(row),key,0))row.setAlpha(.45f);else rankDragging=false;};row.setClickable(true);row.setOnTouchListener((v,event)->{switch(event.getActionMasked()){case MotionEvent.ACTION_DOWN:down[0]=event.getX();down[1]=event.getY();handler.postDelayed(hold,300);break;case MotionEvent.ACTION_MOVE:if(Math.abs(event.getX()-down[0])+Math.abs(event.getY()-down[1])>ViewConfiguration.get(this).getScaledTouchSlop())handler.removeCallbacks(hold);break;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:handler.removeCallbacks(hold);break;}return false;});row.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){handler.removeCallbacks(hold);}});
        row.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;switch(event.getAction()){case DragEvent.ACTION_DRAG_STARTED:return rankDragging;case DragEvent.ACTION_DRAG_ENTERED:row.setBackground(AppTheme.background(AppTheme.blend(accent,AppTheme.surface(this),.82f),dp(4)));return true;case DragEvent.ACTION_DRAG_LOCATION:if(pageScroll!=null){int[] at=new int[2],sc=new int[2];row.getLocationOnScreen(at);pageScroll.getLocationOnScreen(sc);float y=at[1]+event.getY()-sc[1];if(y<dp(48))pageScroll.smoothScrollBy(0,-dp(20));else if(y>pageScroll.getHeight()-dp(48))pageScroll.smoothScrollBy(0,dp(20));}return true;case DragEvent.ACTION_DRAG_EXITED:row.setBackground(AppTheme.background(AppTheme.tint(this),dp(4)));return true;case DragEvent.ACTION_DROP:java.util.List<String> moved=PriorityOrder.move(RootRules.priorities(Store.ruleData(this)),(String)event.getLocalState(),key,event.getY()>row.getHeight()/2f);p().edit().putString("rootPriority",String.join(",",PriorityOrder.mergeActive(RootRules.list(p().getString("rootPriority","")),moved))).apply();rankDragging=false;priorityPanel.post(this::drawPriorityPanel);return true;case DragEvent.ACTION_DRAG_ENDED:rankDragging=false;row.setAlpha(1);row.setBackground(AppTheme.background(AppTheme.tint(this),dp(4)));if(row.getParent()!=null)row.getParent().requestDisallowInterceptTouchEvent(false);return true;}return true;});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(8);priorityPanel.addView(row,lp);}}
    private String areaValue(String key){String value=p().getString(key,"");return value.isBlank()?"ยังไม่เลือก":value;}
    private void priceBox(LinearLayout parent,String title,String key,String fallback){LinearLayout box=column();pad(box,8,14,8,14);box.addView(label(title,12,muted,false));space(box,4);box.addView(label("฿"+p().getString(key,fallback),26,ink,false));parent.addView(box,new LinearLayout.LayoutParams(0,-2,1));box.setOnClickListener(v->money(title,key,fallback));}
    private AlertDialog dialog(AlertDialog.Builder builder){AlertDialog d=builder.create();d.show();AppTheme.styleDialog(this,d);return d;}
    private EditText input(String value,int type){EditText e=new EditText(this);e.setText(value);e.setInputType(type);e.setSelectAllOnFocus(true);e.setTextColor(ink);pad(e,22,12,22,12);return e;}
    private void money(String title,String key,String fallback){
        EditText e=input(p().getString(key,fallback),8194);AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("บันทึก",null).setNegativeButton("ยกเลิก",null));
        d.getButton(-1).setOnClickListener(v->{try{BigDecimal n=new BigDecimal(e.getText().toString());BigDecimal other=new BigDecimal(p().getString(key.equals("min")?"max":"min",key.equals("min")?"2000":"100"));if(n.signum()<0||n.scale()>2||(key.equals("min")?n.compareTo(other)>0:n.compareTo(other)<0))throw new IllegalArgumentException();p().edit().putString(key,n.toPlainString()).apply();d.dismiss();render();}catch(Exception ex){e.setError("ตรวจช่วงราคาอีกครั้ง ใช้ทศนิยมได้ 2 ตำแหน่ง");}});
    }
    private void area(String title,String key){EditText e=input(p().getString(key,""),1);dialog(new AlertDialog.Builder(this).setTitle(title).setMessage("คั่นชื่อพื้นที่ด้วย , เช่น เสาธงหิน,บางพูด").setView(e).setPositiveButton("บันทึก",(d,w)->{p().edit().putString(key,e.getText().toString().trim()).apply();render();}).setNegativeButton("ยกเลิก",null));}
    private void number(String title,String key,int fallback,int min,int max){EditText e=input(""+p().getInt(key,fallback),2);AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("บันทึก",null).setNegativeButton("ยกเลิก",null));d.getButton(-1).setOnClickListener(v->{try{int n=Integer.parseInt(e.getText().toString());if(n<min||n>max)throw new IllegalArgumentException();p().edit().putInt(key,n).apply();d.dismiss();render();}catch(Exception ex){e.setError("เลือกค่า "+min+"–"+max);}});}
    private void serviceChoice(LinearLayout parent){
        space(parent,6);parent.addView(label("บริการ · เลือก 1 ประเภท",12,muted,false));RadioGroup group=new RadioGroup(this);group.setOrientation(RadioGroup.VERTICAL);
        String[] names={"ขนส่งสินค้า","รับ-ส่งผู้โดยสาร"};for(int i=0;i<2;i++){RadioButton button=new RadioButton(this);button.setId(i+1);button.setTag("serviceMask-"+(i+1));button.setText(names[i]);button.setTextColor(ink);button.setTextSize(14);button.setMinHeight(dp(44));button.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));group.addView(button,new RadioGroup.LayoutParams(-1,-2));}group.check(p().getInt("serviceMask",1)==2?2:1);group.setOnCheckedChangeListener((g,id)->{if(id==1||id==2)p().edit().putInt("serviceMask",id).apply();});parent.addView(group);
    }
    private void jobChoices(LinearLayout parent,String title,String key,String[] names,boolean legacyTime){
        space(parent,6);parent.addView(label(title+" · เลือกได้มากกว่า 1",12,muted,false));
        for(int i=0;i<names.length;i++){final int bit=1<<i;CheckBox option=new CheckBox(this);option.setTag(key+"-"+bit);option.setText(names[i]);option.setTextColor(ink);option.setTextSize(14);option.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));option.setMinHeight(dp(44));int value=p().getInt(key,legacyTime?0:1);int mask=legacyTime&&value==0?3:value;option.setChecked((mask&bit)!=0);parent.addView(option,new LinearLayout.LayoutParams(-1,-2));
            option.setOnClickListener(v->{int current=p().getInt(key,legacyTime?0:1);int selected=legacyTime&&current==0?3:current;int next=option.isChecked()?selected|bit:selected&~bit;if(next==0){option.setChecked(true);Toast.makeText(this,"เลือกอย่างน้อย 1 รายการ",Toast.LENGTH_SHORT).show();return;}var edit=p().edit();if(legacyTime&&p().getBoolean("rootPriorityOn",false))edit.putString("rootPriority",String.join(",",PriorityOrder.mergeActive(RootRules.list(p().getString("rootPriority","")),RootRules.priorities(Store.ruleData(this)))));edit.putInt(key,legacyTime&&next==3?0:next).apply();refreshPrioritySummary();});
        }
    }
    private void choose(String title,String key,String[] options){dialog(new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(options,p().getInt(key,0),(d,w)->{p().edit().putInt(key,w).apply();d.dismiss();render();}).setNegativeButton("ยกเลิก",null));}
    private void permissionsBody(){
        boolean first=!p().getBoolean("permissionsReviewed",false);LinearLayout intro=card(null,first?"เริ่มจากการอ่านงาน":"ตั้งค่าสิทธิ์");intro.addView(label("แอปจะพาไปอนุญาตทีละข้อ เมื่อเสร็จให้กลับมาที่ Full Lock\nหากยังไม่พร้อม กดย้อนกลับเพื่อข้ามข้อนั้นได้",13,muted,false));
        for(int i=0;i<PermissionSetup.TITLES.length;i++){
            final int step=i;LinearLayout c=card(String.format(java.util.Locale.ROOT,"%02d",i+1),PermissionSetup.TITLES[i]);c.addView(label(PermissionSetup.DETAILS[i],13,muted,false));space(c,7);
            item(c,PermissionSetup.ready(this,i)?"✓ พร้อมแล้ว":"ยังไม่เปิด",PermissionSetup.ready(this,i)?"จัดการ":"เปิดตั้งค่า",()->{permissionAttempts|=1<<step;PermissionSetup.open(this,step);});
        }
        LinearLayout c=card(null,null);TextView done=action(first?"เริ่มใช้งาน":"กลับไปตัวกรอง",()->{p().edit().putBoolean("permissionsReviewed",true).apply();page=Page.FILTERS;reconnect();render();});done.setTag("finish-permissions");c.addView(done,new LinearLayout.LayoutParams(-1,dp(48)));
        if(first){space(c,8);TextView skip=label("ไว้ภายหลัง",13,muted,false);skip.setGravity(Gravity.CENTER);pad(skip,0,10,0,10);skip.setOnClickListener(v->{p().edit().putBoolean("permissionsReviewed",true).apply();page=Page.FILTERS;render();});c.addView(skip);}
        LinearLayout trial=card(null,null);View sample=item(trial,"ลองตัวกรอง","",this::sample);sample.setTag("sample-filter");
    }
    private TextView action(String text,Runnable click){TextView t=label(text,15,AppTheme.onAccent(this),true);t.setGravity(Gravity.CENTER);t.setBackground(AppTheme.background(accent,dp(4)));UiMotion.feedback(t);t.setOnClickListener(v->click.run());return t;}
    private void closeDrawer(){rememberDrawer();if(drawer!=null){ViewGroup closing=(ViewGroup)drawer;View panel=drawerScroll;drawer=null;drawerScroll=null;UiMotion.dismissDrawer(closing,panel);}}
    private void showDrawer(){showDrawer(true);}
    private void showDrawer(boolean animated){
        if(drawer!=null)return;
        FrameLayout overlay=new FrameLayout(this);overlay.setBackgroundColor(0x88000000);frame.addView(overlay,new FrameLayout.LayoutParams(-1,-1));drawer=overlay;overlay.setOnClickListener(v->closeDrawer());
        ScrollView panel=new ScrollView(this);drawerScroll=panel;panel.setTag("drawer-scroll");panel.setFocusableInTouchMode(true);panel.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);panel.setBackgroundColor(AppTheme.surface(this));overlay.addView(panel,new FrameLayout.LayoutParams(Math.min(dp(320),getResources().getDisplayMetrics().widthPixels-dp(36)),-1,Gravity.START));panel.setOnClickListener(v->{});if(animated)UiMotion.drawer(panel);
        LinearLayout nav=column();pad(nav,22,25,22,22);nav.setTag("drawer-content");panel.addView(nav);nav.addView(label(BuildConfig.LSPATCH_EDITION?"FULL LOCK · LSPATCH LAB":"FULL LOCK",24,accent,true));space(nav,5);nav.addView(label("เลือกงานในแบบของคุณ",13,muted,false));space(nav,20);
        item(nav,"⌂ ตัวกรองงาน","",()->navigate(Page.FILTERS));item(nav,"◷ ประวัติงาน","",()->navigate(Page.HISTORY));line(nav);space(nav,8);
        toggle(nav,"ปุ่มลอย","ดูจำนวนงานและ 10 งานล่าสุด","floatingEnabled",true);transitionSettings(nav);space(nav,10);line(nav);space(nav,17);
        if(BuildConfig.LSPATCH_EDITION){nav.addView(label("LSPatch Edition · Experimental",15,accent,true));nav.addView(label("โหมดทดลองแบบไม่รูท: ยังไม่ได้เชื่อมต่อ LSPatch Hook / อ่านงานบนหน้า Driver ใช้ไม่ได้ในรุ่นนี้",12,muted,false));space(nav,12);}else rootModeBar(nav);if(RootMode.enabled(this)){LinearLayout features=column();features.setTag("root-feature-settings");pad(features,8,0,0,0);nav.addView(features);cardOverlaySettings(features);rootOpeningSettings(features);autoAcceptSettings(features);}

        nav.addView(label("การอนุญาตสิทธิ์",16,ink,true));space(nav,8);
        View permissionPage=item(nav,"Permission settings","",()->navigate(Page.PERMISSIONS));permissionPage.setTag("permission-settings-menu");
        space(nav,12);line(nav);space(nav,12);
        View theme=item(nav,"◐ ธีม","",()->navigate(Page.THEME));theme.setTag("theme-menu");
        item(nav,"วิธีใช้งาน","",()->usageGuide(false));
        item(nav,"ตรวจสอบระบบ","",this::diagnostics);
        View website=item(nav,"เว็บไซต์ Full Lock","↗",()->openExternal("https://lalamove-helper.vercel.app/"));website.setTag("website-menu");
        View support=item(nav,"เลี้ยงกาแฟ PHANToM","Ko-fi ↗",()->openExternal("https://ko-fi.com/lphantoml"));support.setTag("support-developer");
        item(nav, "รหัสอุปกรณ์", "", () -> {
            try {
                String code = RemoteAccess.deviceCode(this);
                dialog(new AlertDialog.Builder(this).setTitle("รหัสอุปกรณ์").setMessage(code)
                        .setNegativeButton("ปิด", null)
                        .setPositiveButton("คัดลอก", (d,w) -> getSystemService(android.content.ClipboardManager.class)
                                .setPrimaryClip(android.content.ClipData.newPlainText("รหัสอุปกรณ์", code))));
            } catch (Exception ignored) {
                android.widget.Toast.makeText(this, "อ่านรหัสอุปกรณ์ไม่สำเร็จ", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        space(nav,15);nav.addView(label("Full Lock "+version(),11,muted,false));space(nav,3);nav.addView(label("Dev by PHANToM",10,muted,false));
        for(String[] section:DRAWER_SECTIONS)if(expandedDrawer.contains(section[0])){View content=nav.findViewWithTag(section[0]);TextView heading=nav.findViewWithTag(section[1]);if(content!=null){content.setVisibility(View.VISIBLE);if(heading!=null)heading.setText(heading.getText().toString().replace("▾","▴"));}}
        restoringDrawerScroll=true;panel.requestFocus();panel.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener(){public boolean onPreDraw(){if(panel.getViewTreeObserver().isAlive())panel.getViewTreeObserver().removeOnPreDrawListener(this);if(drawerScroll==panel){panel.scrollTo(0,drawerScrollY);restoringDrawerScroll=false;}return true;}});


    }
    private void openExternal(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(ActivityNotFoundException e){Toast.makeText(this,"เปิดลิงก์ไม่ได้",Toast.LENGTH_SHORT).show();}}

    private void cardOverlaySettings(LinearLayout nav){toggle(nav,"ข้อมูลเสริมบนหน้างาน","แสดงข้อมูลบนการ์ด Driver","cardOverlayEnabled",true);TextView expand=label("▾ ตั้งค่าข้อมูลเสริม",13,muted,false);expand.setTag("card-overlay-expand");UiMotion.feedback(expand);pad(expand,0,8,0,8);nav.addView(expand);LinearLayout options=column();options.setTag("card-overlay-options");options.setVisibility(View.GONE);nav.addView(options);expand.setOnClickListener(v->{boolean open=options.getVisibility()!=View.VISIBLE;UiMotion.visibility(options,open);expand.setText((open?"▴ ":"▾ ")+"ตั้งค่าข้อมูลเสริม");});toggle(options,"รายได้สุทธิ",null,"cardShowNet",true);toggle(options,"ระยะทางงาน",null,"cardShowDistance",true);toggle(options,"ราคาเฉลี่ย/กม.",null,"cardShowRate",true);toggle(options,"ข้อมูลต้นทาง",PickupCopyAccess.available(this)?(p().getBoolean("pickupDirectSend",false)?"แตะเพื่อส่งไป GeoX":"แตะพิกัดเพื่อคัดลอก"):"แสดงพิกัดจุดรับ","cardShowPickup",false);space(nav,8);line(nav);space(nav,8);}
    private float switchScale(View parent){boolean drawerLevel=false,feature=false;for(View node=parent;node!=null;){Object tag=node.getTag();if(tag!=null){String name=tag.toString();if(java.util.Set.of("card-overlay-options","auto-accept-options","transition-settings").contains(name))return .56f;if(name.equals("root-feature-settings"))feature=true;if(name.equals("drawer-content"))drawerLevel=true;}var above=node.getParent();node=above instanceof View?(View)above:null;}return feature?.68f:drawerLevel?.82f:1f;}
    private void autoAcceptSettings(LinearLayout nav){toggle(nav,"ปัดรับงานอัตโนมัติ","เฉพาะงานที่ตรงเงื่อนไขเท่านั้น","autoAccept",false);TextView expand=label("▾ ตั้งค่าการปัดรับงานอัตโนมัติ",13,muted,false);expand.setTag("auto-accept-expand");UiMotion.feedback(expand);pad(expand,0,8,0,8);nav.addView(expand);LinearLayout options=column();options.setTag("auto-accept-options");options.setVisibility(View.GONE);nav.addView(options);expand.setOnClickListener(v->{boolean open=options.getVisibility()!=View.VISIBLE;UiMotion.visibility(options,open);expand.setText((open?"▴ ":"▾ ")+"ตั้งค่าการปัดรับงานอัตโนมัติ");});toggle(options,"จำลองการปัดรับงาน","แสดงตำแหน่งและความเร็วตามการปัดรับงานอัตโนมัติ","swipePreview",false);swipePreviewSlider(options);line(nav);}
    private void swipePreviewSlider(LinearLayout parent){parent.addView(label("ความเร็วการปัดรับงาน",14,ink,true));TextView value=label("",13,accent,true);parent.addView(value);SeekBar slider=new SeekBar(this);slider.setTag("swipe-preview-duration");slider.setMax(49);slider.setProgress((SwipePreviewTimeline.duration(p().getInt("swipePreviewMs",260))-10)/10);java.util.function.IntConsumer update=ms->value.setText(String.format(java.util.Locale.ROOT,"%.2f วินาที",ms/1000f));update.accept(10+slider.getProgress()*10);slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));parent.addView(slider,new LinearLayout.LayoutParams(-1,dp(34)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){int ms=10+n*10;update.accept(ms);if(user)p().edit().putInt("swipePreviewMs",ms).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});parent.addView(label("ค่าน้อย = เร็วขึ้น · ค่ามาก = ช้าลง",12,muted,false));}
    private void transitionSettings(LinearLayout nav){
        TextView expand=label("▾ ตั้งค่าปุ่มลอย",13,muted,false);expand.setTag("transition-toggle");UiMotion.feedback(expand);pad(expand,0,8,0,8);nav.addView(expand);
        LinearLayout controls=column();controls.setVisibility(View.GONE);controls.setTag("transition-settings");nav.addView(controls);expand.setOnClickListener(v->{boolean show=controls.getVisibility()!=View.VISIBLE;UiMotion.visibility(controls,show);expand.setText((show?"▴ ":"▾ ")+"ตั้งค่าปุ่มลอย");});
        toggle(controls,"แสดงรายการที่เปิดไม่ได้แล้ว",null,"showUnavailableFloating",true);line(controls);controls.addView(label("ความเร็วการกาง–หุบ",12,muted,false));
        int current=Math.max(0,Math.min(1000,p().getInt("transitionMs",200)));TextView value=label(String.format(java.util.Locale.US,"%.2f วินาที",current/1000f),12,ink,false);value.setTag("transition-value");controls.addView(value);
        SeekBar slider=new SeekBar(this);slider.setTag("transition-slider");slider.setContentDescription("เวลากางและหุบปุ่มลอย 0 ถึง 1 วินาที");slider.setMax(100);slider.setProgress(current/10);slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));controls.addView(slider,new LinearLayout.LayoutParams(-1,dp(34)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){value.setText(String.format(java.util.Locale.US,"%.2f วินาที",progress/100f));if(user)p().edit().putInt("transitionMs",progress*10).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});controls.addView(label("0.00 ทันที                         1.00 ช้า",10,muted,false));
    }
    private void showProfiles(){
        if(profileDropdown!=null){dismissProfiles();return;}View anchor=frame.findViewWithTag("profile-dropdown-anchor");if(anchor==null)return;
        LinearLayout content=column();content.setTag("profile-dropdown");pad(content,8,8,8,8);content.setBackground(AppTheme.background(AppTheme.surface(this),dp(4)));
        ScrollView scroll=new ScrollView(this);LinearLayout entries=column();scroll.addView(entries);JSONArray list=Profiles.entries();
        for(int i=0;i<list.length();i++){JSONObject entry=list.optJSONObject(i);String id=entry.optString("id");boolean active=id.equals(Profiles.active());LinearLayout choice=row();choice.setTag("profile-choice-"+id);TextView name=label(entry.optString("name"),15,active?accent:ink,active);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);choice.addView(name,new LinearLayout.LayoutParams(0,-2,1));if(active)choice.addView(label("✓",18,accent,true));pad(choice,12,12,12,12);if(active)choice.setBackground(AppTheme.background(AppTheme.tint(this),dp(4)));entries.addView(choice,new LinearLayout.LayoutParams(-1,-2));UiMotion.feedback(choice);choice.setOnClickListener(v->{dismissProfiles();requestProfile(id);});}
        content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(280),list.length()*dp(56))));
        profileDropdown=new PopupWindow(content,anchor.getWidth(),-2,true);profileDropdown.setBackgroundDrawable(AppTheme.background(AppTheme.surface(this),dp(4)));profileDropdown.setElevation(dp(12));profileDropdown.setOutsideTouchable(true);profileDropdown.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);profileDropdown.setOnDismissListener(()->profileDropdown=null);UiMotion.popup(profileDropdown);profileDropdown.showAsDropDown(anchor,0,dp(7));
    }
    private void dismissProfiles(){if(profileDropdown!=null){PopupWindow window=profileDropdown;profileDropdown=null;window.dismiss();}}
    private void requestProfile(String id){
        if(id.equals(Profiles.active()))return;
        Runnable select=()->{Profiles.select(id);unwantedExpanded=false;render();};
        if(p().getBoolean("enabled",false))dialog(new AlertDialog.Builder(this).setTitle("เปลี่ยนโปรไฟล์?").setMessage("กำลังเปิดงานอัตโนมัติ เปลี่ยนเป็น “"+Profiles.get(id).optString("name")+"” หรือไม่?\nเงื่อนไขใหม่จะใช้กับงานที่เข้าหลังเปลี่ยน").setPositiveButton("เปลี่ยน",(d,w)->select.run()).setNegativeButton("ยกเลิก",null));else select.run();
    }
    private void manageProfile(){dismissProfiles();page=Page.PROFILES;profileDeleteMode=false;selectedProfileIds.clear();render();}
    private void profileHeader(LinearLayout header,int on){
        space(header,5);LinearLayout bar=row();LinearLayout selection=row();selection.setTag("profile-dropdown-anchor");selection.setBackground(AppTheme.background(AppTheme.blend(accent,on,.12f),dp(4)));
        FrameLayout holder=new FrameLayout(this);holder.setTag("profile-name-holder");TextView name=label(Profiles.activeName(),14,on,true);name.setTag("profile-name-display");name.setContentDescription("เปลี่ยนชื่อโปรไฟล์ "+Profiles.activeName());name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);pad(name,10,10,0,10);holder.addView(name,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));name.setOnClickListener(v->editInlineProfileName(holder,on));selection.addView(holder,new LinearLayout.LayoutParams(0,dp(48),1));
        TextView choose=label("▾",22,on,true);choose.setTag("profile-selector");choose.setContentDescription("เลือกโปรไฟล์");choose.setGravity(Gravity.CENTER);choose.setOnClickListener(v->{if(saveInlineProfileName(true))showProfiles();});selection.addView(choose,new LinearLayout.LayoutParams(dp(44),dp(48)));bar.addView(selection,new LinearLayout.LayoutParams(0,-2,1));
        TextView manage=label("จัดการ",13,on,true);manage.setTag("manage-profiles");manage.setContentDescription("จัดการโปรไฟล์");manage.setGravity(Gravity.CENTER);manage.setBackground(AppTheme.background(AppTheme.blend(accent,on,.20f),dp(4)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(66),dp(48));lp.leftMargin=dp(8);bar.addView(manage,lp);manage.setOnClickListener(v->{if(saveInlineProfileName(true))manageProfile();});header.addView(bar);
    }
    private void editInlineProfileName(FrameLayout holder,int on){
        if(profileNameEditor!=null)return;dismissProfiles();editingProfileId=Profiles.active();LinearLayout edit=row();EditText name=new EditText(this);profileNameEditor=name;name.setTag("profile-rename-input");name.setSingleLine(true);name.setText(Profiles.activeName());name.setTextColor(on);name.setTextSize(14);name.setSelectAllOnFocus(true);name.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);name.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);name.setBackgroundTintList(android.content.res.ColorStateList.valueOf(on));pad(name,7,0,0,0);edit.addView(name,new LinearLayout.LayoutParams(0,dp(46),1));
        TextView save=label("✓",20,on,true);save.setTag("profile-rename-save");save.setContentDescription("บันทึกชื่อโปรไฟล์");save.setGravity(Gravity.CENTER);edit.addView(save,new LinearLayout.LayoutParams(dp(38),dp(46)));save.setOnClickListener(v->saveInlineProfileName(true));name.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_DONE){saveInlineProfileName(true);return true;}return false;});holder.removeAllViews();holder.addView(edit,new FrameLayout.LayoutParams(-1,-1));name.requestFocus();name.post(()->getSystemService(android.view.inputmethod.InputMethodManager.class).showSoftInput(name,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));
    }
    private boolean saveInlineProfileName(boolean repaint){
        if(profileNameEditor==null)return true;EditText editor=profileNameEditor;
        try{Profiles.rename(editingProfileId,editor.getText().toString());profileNameEditor=null;editingProfileId=null;getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(editor.getWindowToken(),0);if(repaint)render();return true;}
        catch(IllegalArgumentException error){if(repaint){editor.setError(error.getMessage());editor.requestFocus();}else{profileNameEditor=null;editingProfileId=null;}return false;}
    }
    private void profilesBody(){
        LinearLayout top=card(null,null);TextView back=label("‹ กลับตัวกรอง",14,accent,true);back.setTag("profile-manager-back");pad(back,0,4,0,12);back.setOnClickListener(v->{profileDeleteMode=false;selectedProfileIds.clear();page=Page.FILTERS;render();});top.addView(back);
        LinearLayout actions=row();String[] titles={"＋ เพิ่ม","นำเข้า .flp",profileDeleteMode?"ยกเลิก":"ลบโปรไฟล์"};String[] tags={"profile-add","profile-import","profile-delete-mode"};for(int i=0;i<titles.length;i++){final int action=i;TextView button=label(titles[i],13,i==2?ink:AppTheme.onAccent(this),true);button.setTag(tags[i]);button.setGravity(Gravity.CENTER);button.setBackground(AppTheme.background(i==2?AppTheme.tint(this):accent,dp(4)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(46),1);if(i>0)lp.leftMargin=dp(7);actions.addView(button,lp);button.setOnClickListener(v->{if(action==0)nameProfile(null,null);else if(action==1)importPicker();else{profileDeleteMode=!profileDeleteMode;selectedProfileIds.clear();render();}});}top.addView(actions);space(top,10);top.addView(label(profileDeleteMode?"เลือกโปรไฟล์ที่ต้องการลบได้หลายรายการ":"แตะชื่อบนหน้าตัวกรองเพื่อเปลี่ยนชื่อโปรไฟล์",12,muted,false));
        JSONArray list=Profiles.entries();java.util.Set<String> known=new java.util.HashSet<>();for(int i=0;i<list.length();i++)known.add(list.optJSONObject(i).optString("id"));selectedProfileIds.retainAll(known);
        for(int i=0;i<list.length();i++){JSONObject entry=list.optJSONObject(i);String id=entry.optString("id");LinearLayout card=card(null,null),heading=row();TextView name=label(entry.optString("name"),16,ink,true);heading.addView(name,new LinearLayout.LayoutParams(0,-2,1));if(id.equals(Profiles.active()))heading.addView(label("ใช้อยู่",11,accent,true));
            if(profileDeleteMode){CheckBox selected=new CheckBox(this);selected.setTag("delete-profile-"+id);selected.setContentDescription("เลือกเพื่อลบ "+entry.optString("name"));selected.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));selected.setChecked(selectedProfileIds.contains(id));heading.addView(selected);selected.setOnCheckedChangeListener((button,checked)->{if(checked)selectedProfileIds.add(id);else selectedProfileIds.remove(id);updateDeleteSelection();});card.setOnClickListener(v->selected.setChecked(!selected.isChecked()));}
            card.addView(heading);JSONObject values=entry.optJSONObject("values");if(values!=null){space(card,6);card.addView(label(values.optBoolean("price",true)?"฿"+values.optString("min","100")+" – ฿"+values.optString("max","2000"):"ทุกช่วงราคา",12,muted,false));}
            if(!profileDeleteMode){space(card,8);LinearLayout options=row();TextView copy=label("ทำสำเนา",12,accent,true);copy.setTag("profile-copy-"+id);pad(copy,0,10,20,8);copy.setOnClickListener(v->nameProfile(null,id));options.addView(copy);TextView export=label("ส่งออก .flp",12,accent,true);export.setTag("profile-export-"+id);pad(export,0,10,15,8);export.setOnClickListener(v->exportPicker(id));options.addView(export);card.addView(options);}
        }
    }
    private void profileDeleteFooter(){
        LinearLayout footer=column();footer.setBackgroundColor(AppTheme.surface(this));pad(footer,16,10,16,12);profileDeleteCount=label("",12,muted,false);footer.addView(profileDeleteCount);space(footer,7);profileDeleteConfirm=action("ยืนยันรายการที่เลือก",this::confirmBulkDelete);profileDeleteConfirm.setTag("profile-delete-confirm");footer.addView(profileDeleteConfirm,new LinearLayout.LayoutParams(-1,dp(48)));root.addView(footer);updateDeleteSelection();
    }
    private void updateDeleteSelection(){if(profileDeleteCount==null)return;int count=selectedProfileIds.size();profileDeleteCount.setText("เลือกแล้ว "+count+" รายการ · ต้องเหลืออย่างน้อย 1 โปรไฟล์");boolean allowed=count>0&&count<Profiles.entries().length();profileDeleteConfirm.setEnabled(allowed);profileDeleteConfirm.setAlpha(allowed?1f:.45f);}
    private void confirmBulkDelete(){
        if(selectedProfileIds.isEmpty())return;java.util.Set<String> chosen=new java.util.LinkedHashSet<>(selectedProfileIds);if(chosen.size()>=Profiles.entries().length()){Toast.makeText(this,"ต้องเหลืออย่างน้อย 1 โปรไฟล์",Toast.LENGTH_SHORT).show();return;}
        String message="โปรไฟล์ที่ลบจะนำกลับมาไม่ได้แล้ว\nต้องการลบ "+chosen.size()+" โปรไฟล์หรือไม่?";if(chosen.contains(Profiles.active()))message+="\nแอปจะเลือกโปรไฟล์อื่นแทน"+(p().getBoolean("enabled",false)?" และใช้เงื่อนไขใหม่กับงานที่เข้าหลังลบ":"");
        dialog(new AlertDialog.Builder(this).setTitle("ลบโปรไฟล์ที่เลือก?").setMessage(message).setPositiveButton("ยืนยันลบ",(d,w)->{try{Profiles.deleteMany(chosen);profileDeleteMode=false;selectedProfileIds.clear();render();Toast.makeText(this,"ลบโปรไฟล์แล้ว",Toast.LENGTH_SHORT).show();}catch(IllegalArgumentException error){Toast.makeText(this,error.getMessage(),Toast.LENGTH_SHORT).show();render();}}).setNegativeButton("ไม่ลบ",null));
    }
    private void nameProfile(String rename,String copy){
        String initial=rename!=null?Profiles.get(rename).optString("name"):copy!=null?Profiles.get(copy).optString("name")+" สำเนา":"";EditText name=input(initial,1);name.setHint("ชื่อโปรไฟล์");name.setTag("profile-name-input");
        AlertDialog d=dialog(new AlertDialog.Builder(this).setTitle(rename!=null?"เปลี่ยนชื่อโปรไฟล์":copy!=null?"ทำสำเนาโปรไฟล์":"เพิ่มโปรไฟล์").setView(name).setPositiveButton("บันทึก",null).setNegativeButton("ยกเลิก",null));
        d.getButton(-1).setOnClickListener(v->{try{if(rename!=null){Profiles.rename(rename,name.getText().toString());d.dismiss();render();}else{String id=Profiles.create(name.getText().toString(),copy);d.dismiss();render();requestProfile(id);}}catch(IllegalArgumentException e){name.setError(e.getMessage());}});
    }
    private void deleteProfile(String id){
        if(Profiles.entries().length()==1){Toast.makeText(this,"ต้องมีอย่างน้อย 1 โปรไฟล์",Toast.LENGTH_SHORT).show();return;}
        String message="ลบ “"+Profiles.get(id).optString("name")+"” หรือไม่?\nแอปจะเลือกโปรไฟล์อื่นให้โดยอัตโนมัติ"+(p().getBoolean("enabled",false)?"\nเงื่อนไขใหม่จะใช้กับงานที่เข้าหลังลบ":"");
        dialog(new AlertDialog.Builder(this).setTitle("ลบโปรไฟล์?").setMessage(message).setPositiveButton("ลบ",(d,w)->{Profiles.delete(id);render();}).setNegativeButton("ยกเลิก",null));
    }
    private void importPicker(){try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),IMPORT_PROFILE);}catch(ActivityNotFoundException e){Toast.makeText(this,"เปิดตัวเลือกไฟล์ไม่ได้",Toast.LENGTH_SHORT).show();}}
    private void exportPicker(String id){pendingExportId=id;String name=Profiles.get(id).optString("name").replaceAll("[^\\p{L}\\p{N}._ -]","_");try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE,name+".flp"),EXPORT_PROFILE);}catch(ActivityNotFoundException e){Toast.makeText(this,"เปิดตัวเลือกไฟล์ไม่ได้",Toast.LENGTH_SHORT).show();}}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();
        if(request==IMPORT_PROFILE)new Thread(()->{try(java.io.InputStream input=getContentResolver().openInputStream(uri)){if(input==null)throw new java.io.IOException();ProfileFile.Data imported=ProfileFile.decode(ProfileFile.read(input));runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())confirmImport(imported);});}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"นำเข้าไม่ได้ ไฟล์เสียหายหรือไม่รองรับ",Toast.LENGTH_LONG).show());}},"profile-import").start();
        if(request==EXPORT_PROFILE){JSONObject profile=Profiles.get(pendingExportId==null?Profiles.active():pendingExportId);pendingExportId=null;if(profile==null)return;ProfileFile.Data exported=Profiles.data(profile);new Thread(()->{try(java.io.OutputStream output=getContentResolver().openOutputStream(uri,"wt")){if(output==null)throw new java.io.IOException();output.write(ProfileFile.encode(exported));runOnUiThread(()->Toast.makeText(this,"ส่งออกโปรไฟล์แล้ว",Toast.LENGTH_SHORT).show());}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"ส่งออกโปรไฟล์ไม่ได้",Toast.LENGTH_LONG).show());}},"profile-export").start();}
    }
    private void confirmImport(ProfileFile.Data imported){
        boolean duplicate=Profiles.named(imported.name)!=null;String message=duplicate?"โปรไฟล์นี้มีอยู่แล้ว ต้องการติดตั้งทับหรือไม่?\n“"+imported.name+"”":"ติดตั้งโปรไฟล์ “"+imported.name+"” และเลือกใช้งานหรือไม่?\nช่วงราคา ฿"+imported.values.get("min")+"–฿"+imported.values.get("max");
        if(p().getBoolean("enabled",false))message+="\nกำลังเปิดงานอัตโนมัติ เงื่อนไขใหม่จะใช้กับงานที่เข้าหลังติดตั้ง";
        dialog(new AlertDialog.Builder(this).setTitle(duplicate?"โปรไฟล์ชื่อซ้ำ":"นำเข้าโปรไฟล์").setMessage(message).setPositiveButton(duplicate?"ติดตั้งทับ":"ติดตั้ง",(d,w)->{try{Profiles.install(imported,duplicate);unwantedExpanded=false;render();Toast.makeText(this,"เลือกโปรไฟล์แล้ว",Toast.LENGTH_SHORT).show();}catch(IllegalArgumentException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}}).setNegativeButton("ยกเลิก",null));
    }
    private void themeBody(){
        LinearLayout note=card(null,null);note.addView(label("ธีมของโปรไฟล์: "+Profiles.activeName(),13,ink,true));
        LinearLayout c=card(null,"สีของแอป");LinearLayout preview=column();pad(preview,16,14,16,14);preview.setBackground(AppTheme.background(accent,dp(4)));preview.addView(label("FULL LOCK",18,AppTheme.onAccent(this),true));space(preview,4);preview.addView(label("ตัวอย่างสีที่เลือก",13,AppTheme.onAccent(this),false));c.addView(preview);space(c,15);
        String[] names={"ส้ม","น้ำเงิน","เขียว","ม่วง","ชมพู","ฟ้า","แดง","เทา"};int[] colors={AppTheme.DEFAULT,0xFF2563EB,0xFF16845A,0xFF7C3AED,0xFFDB2777,0xFF0891B2,0xFFDC2626,0xFF52525B};
        for(int r=0;r<2;r++){LinearLayout palette=row();for(int j=0;j<4;j++){int index=r*4+j;TextView swatch=label(names[index],12,AppTheme.onAccent(this),true);swatch.setGravity(Gravity.CENTER);swatch.setBackground(AppTheme.background(colors[index],dp(7)));swatch.setTag("theme-preset-"+index);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));palette.addView(swatch,lp);swatch.setOnClickListener(v->p().edit().putInt("themeColor",colors[index]).apply());}c.addView(palette);}
        item(c,"เลือกสีเอง","",this::colorPicker);
        c=card(null,"สีข้อความ");toggle(c,"สลับขาว–ดำ","สลับสีข้อความทั้งแอปและปุ่มลอย","invertText",false);space(c,4);c.addView(label("เครื่องหมาย ✓ ยังคงเป็นสีเขียว",12,muted,false));
        c=card(null,"ป้ายตรงเงื่อนไขและกรอบรับงาน");item(c,"สีกรอบ","",()->colorPicker("rootOverlayBorder",0xFFF16623));item(c,"สีพื้นหลังป้าย","",()->colorPicker("rootOverlayBackground",0xFFFFFFFF));item(c,"สีข้อความป้าย","",()->colorPicker("rootOverlayText",0xFF20262E));toggle(c,"กระพริบเบา ๆ","ป้ายตรงเงื่อนไขและกรอบแถบรับงาน","rootOverlayPulse",true);toggle(c,"กรอบไล่สี RGB","ใช้กับกรอบรอบแถบปัดรับงาน","rootOverlayRgb",false);overlayPulseSlider(c);
        if(PickupCopyAccess.available(this))pickupTouchSettings(card(null,"พื้นที่แตะป้ายพิกัดต้นทาง"));
        c=card(null,null);item(c,"คืนค่าสีเดิม","",()->dialog(new AlertDialog.Builder(this).setMessage("กลับไปใช้สีส้มและข้อความเดิม?").setPositiveButton("คืนค่า",(d,w)->p().edit().remove("themeColor").remove("invertText").apply()).setNegativeButton("ยกเลิก",null)));
    }
    private void pickupTouchSettings(LinearLayout parent){
        toggle(parent,"ส่งพิกัดโดยตรง","เปิด: ส่งไป GeoX · ปิด: คัดลอกพิกัด","pickupDirectSend",false);
        parent.addView(label("ขยายเฉพาะพื้นที่แตะ · ขนาดป้ายเท่าเดิม",12,muted,false));
        int current=PickupTouchArea.percent(p().getInt("pickupTouchPercent",PickupTouchArea.DEFAULT));
        TextView value=label(current+"%",16,accent,true);parent.addView(value);
        PickupTouchPreview preview=new PickupTouchPreview(this,accent,ink);preview.percent(current);parent.addView(preview,new LinearLayout.LayoutParams(-1,dp(100)));
        SeekBar slider=new SeekBar(this);slider.setTag("pickup-touch-size");slider.setContentDescription("ขนาดพื้นที่แตะป้ายพิกัด 100 ถึง 300 เปอร์เซ็นต์");slider.setMax(200);slider.setProgress(current-100);slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));parent.addView(slider,new LinearLayout.LayoutParams(-1,dp(40)));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){int n=100+progress;value.setText(n+"%");preview.percent(n);if(user)p().edit().putInt("pickupTouchPercent",n).apply();}public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){ScreenActions.wake(MainActivity.this);}});
        parent.addView(label("100% เท่าป้าย · 300% กว้างและสูง 3 เท่า",12,muted,false));
    }
    private void overlayPulseSlider(LinearLayout parent){space(parent,10);LinearLayout header=row();header.addView(label("จังหวะกระพริบ",14,ink,true),new LinearLayout.LayoutParams(0,-2,1));TextView value=label("",13,accent,true);header.addView(value);parent.addView(header);SeekBar slider=new SeekBar(this);slider.setTag("overlay-pulse-speed");slider.setMax(45);slider.setProgress((Math.max(500,Math.min(5000,p().getInt("rootOverlayPulseMs",500)))-500)/100);java.util.function.IntConsumer update=ms->value.setText(String.format(java.util.Locale.ROOT,"%.1f วินาที/รอบ",ms/1000f));update.accept(500+slider.getProgress()*100);slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setContentDescription("จังหวะกระพริบ 0.5 ถึง 5 วินาทีต่อรอบ");parent.addView(slider,new LinearLayout.LayoutParams(-1,dp(34)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){int ms=500+progress*100;update.accept(ms);if(user)p().edit().putInt("rootOverlayPulseMs",ms).apply();}public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){}});parent.addView(label("ซ้ายเร็ว · ขวาช้า",12,muted,false));}
    private void colorPicker(){colorPicker("themeColor",accent);}
    private void colorPicker(String key,int fallback){
        LinearLayout content=column();pad(content,20,10,20,10);float[] hsv=new float[3];Color.colorToHSV(p().getInt(key,fallback),hsv);
        TextView preview=label("FULL LOCK",19,AppTheme.onAccent(this),true);preview.setGravity(Gravity.CENTER);content.addView(preview,new LinearLayout.LayoutParams(-1,dp(65)));space(content,10);
        Runnable update=()->{preview.setBackground(AppTheme.background(Color.HSVToColor(hsv),dp(4)));preview.setTextColor(AppTheme.onAccent(this));};update.run();String[] titles={"เฉดสี","ความสด","ความสว่าง"};
        for(int i=0;i<3;i++){final int index=i;content.addView(label(titles[i],13,ink,true));SeekBar slider=new SeekBar(this);slider.setMax(i==0?360:100);slider.setProgress(Math.round(hsv[i]*(i==0?1:100)));slider.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));slider.setContentDescription(titles[i]);content.addView(slider,new LinearLayout.LayoutParams(-1,dp(44)));slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int value,boolean user){hsv[index]=index==0?value:value/100f;update.run();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});}
        dialog(new AlertDialog.Builder(this).setTitle("เลือกสีเอง").setView(content).setPositiveButton("ใช้สีนี้",(d,w)->p().edit().putInt(key,Color.HSVToColor(hsv)).apply()).setNegativeButton("ยกเลิก",null));update.run();
    }
    private void sample(){dialog(new AlertDialog.Builder(this).setTitle("ลองงานตัวอย่าง").setItems(new String[]{"฿156.00 ไม่มีทิป","฿276.00 + ทิป ฿10.00","฿129.00 + ทิป ฿18.00"},(d,index)->{
        String[] routes={"[ขนส่งสินค้า] เสาธงหิน > วังใหม่","[ขนส่งสินค้า] บางคูรัด > หัวหมาก","[ขนส่งสินค้า] คลองพระอุดม > ปลายทางตัวอย่าง"};String[] amounts={"฿156.00","฿276.00 + ฿10.00","฿129.00 + ฿18.00"};JobParser.Job job=JobParser.parse(routes[index],"ขนส่งทันที "+amounts[index]+" รับงานขนส่ง!");String reason=Store.rejection(this,job);
        dialog(new AlertDialog.Builder(this).setTitle(reason==null?"✓ ตรงเงื่อนไข":"ไม่ตรงเงื่อนไข").setMessage(job.origin()+" → "+job.destination()+"\nราคางาน ฿"+job.fare()+" + ทิป ฿"+job.tip()+"\nใช้เทียบ ฿"+job.price(p().getInt("formula",0),p().getInt("fee",20))+(reason==null?"":"\n\n"+reason)+"\n\nเป็นตัวอย่าง ไม่เปิดงานจริง").setPositiveButton("ตกลง",null));
    }));}
    private String version(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){return "";}}
    private String state(boolean enabled){return enabled?"เปิด":"ปิด";}
    private void reconnect(){if(PermissionSetup.reading(this)&&!JobListener.connected)android.service.notification.NotificationListenerService.requestRebind(new ComponentName(this,JobListener.class));}
    private void diagnostics(){SystemDiagnostics.show(this);}

    private void historyBody(){
        try{JSONArray entries=new JSONArray(p().getString("history","[]"));if(entries.length()==0){LinearLayout c=card(null,"ยังไม่มีงานเข้า");c.addView(label("เมื่อมีงานใหม่ ผลการเลือกจะแสดงที่นี่",14,muted,false));}
            for(int i=0;i<entries.length();i++){JSONObject entry=entries.getJSONObject(i);LinearLayout c=card(java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.MEDIUM).format(new java.util.Date(entry.getLong("time"))),entry.getString("title"));c.addView(label(entry.getString("text"),14,ink,false));space(c,10);boolean known=entry.has("worked"),opened=entry.optBoolean("worked",false);String opening=entry.optString("openAttempt").isEmpty()?"":entry.optString("result");String status=(opening.equals("กำลังเปิดงาน")||opening.equals("ส่งคำสั่งเปิดแล้ว"))?"… กำลังเปิดงาน":opening.startsWith("ยังยืนยันการเปิดไม่ได้")?"… ยังยืนยันการเปิดไม่ได้":opening.equals("เปิดหน้างานแล้ว")?"✓ เปิดหน้างานแล้ว":known?(opened?"✓ เรียกเปิดงานแล้ว":"− ไม่ได้เปิดงาน"):"บันทึกเดิม";TextView badge=label(status,14,opened?0xFF28A35B:muted,true);pad(badge,9,7,9,7);badge.setBackground(AppTheme.background(AppTheme.tint(this),dp(5)));c.addView(badge);space(c,7);c.addView(label(Store.shortReason(entry.getString("result")),13,ink,false));c.setTag("history-entry-"+i);c.setOnClickListener(v->{if(!JobListener.openHistory(entry))JobFeedback.unavailable(this,c);});}
            if(entries.length()>0){LinearLayout c=card(null,null);item(c,"ล้างประวัติ","",()->dialog(new AlertDialog.Builder(this).setMessage("ล้างประวัติงานทั้งหมด?").setPositiveButton("ล้าง",(d,w)->{p().edit().remove("history").apply();render();}).setNegativeButton("ยกเลิก",null)));}
        }catch(JSONException ignored){}
    }
}
