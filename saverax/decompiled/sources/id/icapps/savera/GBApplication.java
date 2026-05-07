package id.icapps.savera;

import android.app.AlarmManager;
import android.app.Application;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.preference.PreferenceManager;
import android.provider.ContactsContract;
import android.util.Log;
import android.util.TypedValue;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBOpenHelper;
import id.icapps.savera.database.PeriodicExporter;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.entities.DaoMaster;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.externalevents.BluetoothStateChangeReceiver;
import id.icapps.savera.externalevents.opentracks.OpenTracksContentObserver;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceService;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.Weather;
import id.icapps.savera.service.NotificationCollectorMonitorService;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class GBApplication extends Application {
    public static final String ACTION_LANGUAGE_CHANGE = "id.icapps.savera.gbapplication.action.language_change";
    public static final String ACTION_NEW_DATA = "id.icapps.savera.action.new_data";
    public static final String ACTION_QUIT = "id.icapps.savera.gbapplication.action.quit";
    public static final String ACTION_THEME_CHANGE = "id.icapps.savera.gbapplication.action.theme_change";
    private static final int CURRENT_PREFS_VERSION = 42;
    public static final String DATABASE_NAME = "Saverawatch";
    private static final String PREFS_VERSION = "shared_preferences_version";
    private static final String TAG = "GBApplication";
    private static GBApplication app;
    private static GBApplication context;
    private static DeviceService deviceService;
    private static Locale language;
    private static LockHandler lockHandler;
    private static NotificationManager notificationManager;
    private static GBPrefs prefs;
    private static SharedPreferences sharedPrefs;
    private BluetoothStateChangeReceiver bluetoothStateChangeReceiver;
    private DeviceManager deviceManager;
    private OpenTracksContentObserver openTracksObserver;
    private static final Lock dbLock = new ReentrantLock();
    private static final LimitedQueue<Integer, String> mIDSenderLookup = new LimitedQueue<>(16);
    private static final Logging logging = new Logging() { // from class: id.icapps.savera.GBApplication.1
        @Override // id.icapps.savera.Logging
        protected String createLogDirectory() throws IOException {
            if (GBEnvironment.env().isLocalTest()) {
                return System.getProperty(Logging.PROP_LOGFILES_DIR);
            }
            File dir = FileUtils.getExternalFilesDir();
            return dir.getAbsolutePath();
        }
    };
    private static HashSet<String> apps_notification_blacklist = null;
    private static HashSet<String> apps_pebblemsg_blacklist = null;
    private long lastAutoExportTimestamp = 0;
    private long autoExportScheduledTimestamp = 0;

    public static void quit() {
        C2505GB.log("Quitting Saverawatch...", 1, null);
        Intent quitIntent = new Intent(ACTION_QUIT);
        LocalBroadcastManager.getInstance(context).sendBroadcast(quitIntent);
        deviceService().quit();
        System.exit(0);
    }

    public static void restart() {
        C2505GB.log("Restarting Saverawatch...", 1, null);
        Intent quitIntent = new Intent(ACTION_QUIT);
        LocalBroadcastManager.getInstance(context).sendBroadcast(quitIntent);
        deviceService().quit();
        Intent startActivity = new Intent(context, (Class<?>) ControlCenterv2.class);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 1337, startActivity, 268435456, false);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService("alarm");
        alarmManager.set(1, System.currentTimeMillis() + 1500, pendingIntent);
        Runtime.getRuntime().exit(0);
    }

    public GBApplication() {
        context = this;
    }

    public static Logging getLogging() {
        return logging;
    }

    protected DeviceService createDeviceService() {
        return new GBDeviceService(this);
    }

    @Override // android.app.Application
    public void onCreate() {
        app = this;
        super.onCreate();
        if (lockHandler != null) {
            return;
        }
        sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        prefs = new GBPrefs(sharedPrefs);
        if (!GBEnvironment.isEnvironmentSetup()) {
            GBEnvironment.setupEnvironment(GBEnvironment.createDeviceEnvironment());
            setupDatabase();
        }
        setupLogging(isFileLoggingEnabled());
        if (getPrefsFileVersion() != 42) {
            migratePrefs(getPrefsFileVersion());
        }
        setupExceptionHandler(prefs.getBoolean("crash_notification", isDebug()));
        Weather.getInstance().setCacheFile(getCacheDir(), prefs.getBoolean("cache_weather", true));
        this.deviceManager = new DeviceManager(this);
        String language2 = prefs.getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "default");
        setLanguage(language2);
        deviceService = createDeviceService();
        loadAppsNotifBlackList();
        loadAppsPebbleBlackList();
        PeriodicExporter.enablePeriodicExport(context);
        if (isRunningMarshmallowOrLater()) {
            notificationManager = (NotificationManager) context.getSystemService("notification");
            if (isRunningOreoOrLater()) {
                this.bluetoothStateChangeReceiver = new BluetoothStateChangeReceiver();
                registerReceiver(this.bluetoothStateChangeReceiver, new IntentFilter("android.bluetooth.adapter.action.STATE_CHANGED"));
            }
            try {
                startService(new Intent(this, (Class<?>) NotificationCollectorMonitorService.class));
            } catch (IllegalStateException e) {
                String message = e.toString();
                if (message == null) {
                    message = getString(C1661R.string._unknown_);
                }
                C2505GB.notify(42, new NotificationCompat.Builder(this, C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setSmallIcon(C1661R.drawable.savera_img).setContentTitle(getString(C1661R.string.error_background_service)).setContentText(getString(C1661R.string.error_background_service_reason_truncated)).setStyle(new NotificationCompat.BigTextStyle().bigText(getString(C1661R.string.error_background_service_reason) + "\"" + message + "\"")).setPriority(0).build(), context);
            }
        }
    }

    @Override // android.app.Application, android.content.ComponentCallbacks2
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= 40 && !hasBusyDevice()) {
            DBHelper.clearSession();
        }
    }

    private boolean hasBusyDevice() {
        List<GBDevice> devices = getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device.isBusy()) {
                return true;
            }
        }
        return false;
    }

    public static void setupLogging(boolean enabled) {
        logging.setupLogging(enabled);
    }

    public static String getLogPath() {
        return logging.getLogPath();
    }

    private void setupExceptionHandler(boolean notifyOnCrash) {
        GBExceptionHandler handler = new GBExceptionHandler(Thread.getDefaultUncaughtExceptionHandler(), notifyOnCrash);
        Thread.setDefaultUncaughtExceptionHandler(handler);
    }

    public static boolean isFileLoggingEnabled() {
        return prefs.getBoolean("log_to_file", false);
    }

    public static boolean minimizeNotification() {
        return prefs.getBoolean("minimize_priority", false);
    }

    public void setupDatabase() {
        DaoMaster.OpenHelper helper;
        GBEnvironment env = GBEnvironment.env();
        if (env.isTest()) {
            helper = new DaoMaster.DevOpenHelper(this, null, null);
        } else {
            helper = new DBOpenHelper(this, DATABASE_NAME, null);
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        DaoMaster daoMaster = new DaoMaster(db);
        if (lockHandler == null) {
            lockHandler = new LockHandler();
        }
        lockHandler.init(daoMaster, helper);
    }

    public static Context getContext() {
        return context;
    }

    public static DeviceService deviceService() {
        return deviceService;
    }

    public static DeviceService deviceService(GBDevice device) {
        return deviceService.forDevice(device);
    }

    public static DBHandler acquireDB() throws GBException {
        try {
            if (dbLock.tryLock(30L, TimeUnit.SECONDS)) {
                return lockHandler;
            }
        } catch (InterruptedException e) {
            Log.i(TAG, "Interrupted while waiting for DB lock");
        }
        throw new GBException("Unable to access the database.");
    }

    public static void releaseDB() {
        dbLock.unlock();
    }

    public static boolean isRunningMarshmallowOrLater() {
        return Build.VERSION.SDK_INT >= 23;
    }

    public static boolean isRunningNougatOrLater() {
        return Build.VERSION.SDK_INT >= 24;
    }

    public static boolean isRunningOreoOrLater() {
        return Build.VERSION.SDK_INT >= 26;
    }

    public static boolean isRunningTenOrLater() {
        return Build.VERSION.SDK_INT >= 29;
    }

    public static boolean isRunningTwelveOrLater() {
        return Build.VERSION.SDK_INT >= 31;
    }

    public static boolean isRunningPieOrLater() {
        return Build.VERSION.SDK_INT >= 28;
    }

    private static boolean isPrioritySender(int prioritySenders, String number) {
        if (prioritySenders == 0) {
            return true;
        }
        Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number));
        String[] projection = {"_id", "starred"};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);
        boolean exists = false;
        int starred = 0;
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    exists = true;
                    starred = cursor.getInt(cursor.getColumnIndexOrThrow("starred"));
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        if (prioritySenders == 1 && exists) {
            return true;
        }
        if (prioritySenders == 2 && starred == 1) {
            return true;
        }
        return false;
    }

    public static boolean isPriorityNumber(int priorityType, String number) {
        NotificationManager.Policy notificationPolicy = notificationManager.getNotificationPolicy();
        if (priorityType == 4) {
            if ((notificationPolicy.priorityCategories & 4) == 4) {
                return isPrioritySender(notificationPolicy.priorityMessageSenders, number);
            }
            return false;
        }
        if (priorityType == 8 && (notificationPolicy.priorityCategories & 8) == 8) {
            return isPrioritySender(notificationPolicy.priorityCallSenders, number);
        }
        return false;
    }

    public static int getGrantedInterruptionFilter() {
        if (isRunningMarshmallowOrLater() && notificationManager.isNotificationPolicyAccessGranted()) {
            return notificationManager.getCurrentInterruptionFilter();
        }
        return 1;
    }

    public static boolean appIsNotifBlacklisted(String packageName) {
        if (apps_notification_blacklist == null) {
            C2505GB.log("appIsNotifBlacklisted: apps_notification_blacklist is null!", 1, null);
        }
        return apps_notification_blacklist != null && apps_notification_blacklist.contains(packageName);
    }

    public static void setAppsNotifBlackList(Set<String> packageNames) {
        setAppsNotifBlackList(packageNames, sharedPrefs.edit());
    }

    public static void setAppsNotifBlackList(Set<String> packageNames, SharedPreferences.Editor editor) {
        if (packageNames == null) {
            C2505GB.log("Set null apps_notification_blacklist", 1, null);
            apps_notification_blacklist = new HashSet<>();
        } else {
            apps_notification_blacklist = new HashSet<>(packageNames);
        }
        C2505GB.log("New apps_notification_blacklist has " + apps_notification_blacklist.size() + " entries", 1, null);
        saveAppsNotifBlackList(editor);
    }

    private static void loadAppsNotifBlackList() {
        C2505GB.log("Loading apps_notification_blacklist", 1, null);
        apps_notification_blacklist = (HashSet) sharedPrefs.getStringSet(GBPrefs.PACKAGE_BLACKLIST, null);
        if (apps_notification_blacklist == null) {
            apps_notification_blacklist = new HashSet<>();
        }
        C2505GB.log("Loaded apps_notification_blacklist has " + apps_notification_blacklist.size() + " entries", 1, null);
    }

    private static void saveAppsNotifBlackList() {
        saveAppsNotifBlackList(sharedPrefs.edit());
    }

    private static void saveAppsNotifBlackList(SharedPreferences.Editor editor) {
        C2505GB.log("Saving apps_notification_blacklist with " + apps_notification_blacklist.size() + " entries", 1, null);
        if (apps_notification_blacklist.isEmpty()) {
            editor.putStringSet(GBPrefs.PACKAGE_BLACKLIST, null);
        } else {
            Prefs.putStringSet(editor, GBPrefs.PACKAGE_BLACKLIST, apps_notification_blacklist);
        }
        editor.apply();
    }

    public static void addAppToNotifBlacklist(String packageName) {
        if (apps_notification_blacklist.add(packageName)) {
            saveAppsNotifBlackList();
        }
    }

    public static synchronized void removeFromAppsNotifBlacklist(String packageName) {
        synchronized (GBApplication.class) {
            C2505GB.log("Removing from apps_notification_blacklist: " + packageName, 1, null);
            apps_notification_blacklist.remove(packageName);
            saveAppsNotifBlackList();
        }
    }

    public static boolean appIsPebbleBlacklisted(String sender) {
        if (apps_pebblemsg_blacklist == null) {
            C2505GB.log("appIsPebbleBlacklisted: apps_pebblemsg_blacklist is null!", 1, null);
        }
        return apps_pebblemsg_blacklist != null && apps_pebblemsg_blacklist.contains(sender);
    }

    public static void setAppsPebbleBlackList(Set<String> packageNames) {
        setAppsPebbleBlackList(packageNames, sharedPrefs.edit());
    }

    public static void setAppsPebbleBlackList(Set<String> packageNames, SharedPreferences.Editor editor) {
        if (packageNames == null) {
            C2505GB.log("Set null apps_pebblemsg_blacklist", 1, null);
            apps_pebblemsg_blacklist = new HashSet<>();
        } else {
            apps_pebblemsg_blacklist = new HashSet<>(packageNames);
        }
        C2505GB.log("New apps_pebblemsg_blacklist has " + apps_pebblemsg_blacklist.size() + " entries", 1, null);
        saveAppsPebbleBlackList(editor);
    }

    private static void loadAppsPebbleBlackList() {
        C2505GB.log("Loading apps_pebblemsg_blacklist", 1, null);
        apps_pebblemsg_blacklist = (HashSet) sharedPrefs.getStringSet(GBPrefs.PACKAGE_PEBBLEMSG_BLACKLIST, null);
        if (apps_pebblemsg_blacklist == null) {
            apps_pebblemsg_blacklist = new HashSet<>();
        }
        C2505GB.log("Loaded apps_pebblemsg_blacklist has " + apps_pebblemsg_blacklist.size() + " entries", 1, null);
    }

    private static void saveAppsPebbleBlackList() {
        saveAppsPebbleBlackList(sharedPrefs.edit());
    }

    private static void saveAppsPebbleBlackList(SharedPreferences.Editor editor) {
        C2505GB.log("Saving apps_pebblemsg_blacklist with " + apps_pebblemsg_blacklist.size() + " entries", 1, null);
        if (apps_pebblemsg_blacklist.isEmpty()) {
            editor.putStringSet(GBPrefs.PACKAGE_PEBBLEMSG_BLACKLIST, null);
        } else {
            Prefs.putStringSet(editor, GBPrefs.PACKAGE_PEBBLEMSG_BLACKLIST, apps_pebblemsg_blacklist);
        }
        editor.apply();
    }

    public static void addAppToPebbleBlacklist(String packageName) {
        if (apps_pebblemsg_blacklist.add(packageNameToPebbleMsgSender(packageName))) {
            saveAppsPebbleBlackList();
        }
    }

    public static synchronized void removeFromAppsPebbleBlacklist(String packageName) {
        synchronized (GBApplication.class) {
            C2505GB.log("Removing from apps_pebblemsg_blacklist: " + packageName, 1, null);
            apps_pebblemsg_blacklist.remove(packageNameToPebbleMsgSender(packageName));
            saveAppsPebbleBlackList();
        }
    }

    public static String packageNameToPebbleMsgSender(String packageName) {
        if ("eu.siacs.conversations".equals(packageName)) {
            return "Conversations";
        }
        if ("net.osmand.plus".equals(packageName)) {
            return "OsmAnd";
        }
        return packageName;
    }

    public static synchronized boolean deleteActivityDatabase(Context context2) {
        boolean result;
        synchronized (GBApplication.class) {
            if (lockHandler != null) {
                lockHandler.closeDb();
            }
            boolean result2 = deleteOldActivityDatabase(context2);
            result = result2 & getContext().deleteDatabase(DATABASE_NAME);
        }
        return result;
    }

    public static synchronized boolean deleteOldActivityDatabase(Context context2) {
        boolean result;
        synchronized (GBApplication.class) {
            DBHelper dbHelper = new DBHelper(context2);
            result = true;
            if (dbHelper.existsDB("ActivityDatabase")) {
                result = getContext().deleteDatabase("ActivityDatabase");
            }
        }
        return result;
    }

    private int getPrefsFileVersion() {
        try {
            return Integer.parseInt(sharedPrefs.getString(PREFS_VERSION, "0"));
        } catch (Exception e) {
            return 1;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x00ae A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:36:? A[Catch: Exception -> 0x00b8, SYNTHETIC, TRY_LEAVE, TryCatch #4 {Exception -> 0x00b8, blocks: (B:35:0x00b7, B:34:0x00b4, B:46:0x00a0, B:28:0x00ae), top: B:5:0x0017, inners: #0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void migrateStringPrefToPerDevicePref(java.lang.String r17, java.lang.String r18, java.lang.String r19, java.util.ArrayList<id.icapps.savera.model.DeviceType> r20) {
        /*
            r16 = this;
            r1 = r17
            java.lang.String r2 = "GBApplication"
            android.content.SharedPreferences r0 = id.icapps.savera.GBApplication.sharedPrefs
            android.content.SharedPreferences$Editor r3 = r0.edit()
            id.icapps.savera.util.GBPrefs r0 = id.icapps.savera.GBApplication.prefs
            r4 = r18
            java.lang.String r5 = r0.getString(r1, r4)
            id.icapps.savera.database.DBHandler r0 = acquireDB()     // Catch: java.lang.Exception -> Lba
            r6 = r0
            id.icapps.savera.entities.DaoSession r0 = r6.getDaoSession()     // Catch: java.lang.Throwable -> La6
            java.util.List r7 = id.icapps.savera.database.DBHelper.getActiveDevices(r0)     // Catch: java.lang.Throwable -> La6
            java.util.Iterator r8 = r7.iterator()     // Catch: java.lang.Throwable -> La6
        L23:
            boolean r9 = r8.hasNext()     // Catch: java.lang.Throwable -> La6
            if (r9 == 0) goto L94
            java.lang.Object r9 = r8.next()     // Catch: java.lang.Throwable -> La6
            id.icapps.savera.entities.Device r9 = (id.icapps.savera.entities.Device) r9     // Catch: java.lang.Throwable -> La6
            java.lang.String r10 = r9.getIdentifier()     // Catch: java.lang.Throwable -> La6
            android.content.SharedPreferences r10 = getDeviceSpecificSharedPrefs(r10)     // Catch: java.lang.Throwable -> La6
            if (r10 == 0) goto L8f
            android.content.SharedPreferences$Editor r11 = r10.edit()     // Catch: java.lang.Throwable -> La6
            java.lang.String r12 = r9.getTypeName()     // Catch: java.lang.Throwable -> La6
            id.icapps.savera.model.DeviceType r12 = id.icapps.savera.model.DeviceType.fromName(r12)     // Catch: java.lang.Throwable -> La6
            r13 = r20
            boolean r14 = r13.contains(r12)     // Catch: java.lang.Throwable -> L8b
            if (r14 == 0) goto L85
            java.lang.StringBuilder r14 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L8b
            r14.<init>()     // Catch: java.lang.Throwable -> L8b
            java.lang.String r15 = "migrating global string preference "
            java.lang.StringBuilder r14 = r14.append(r15)     // Catch: java.lang.Throwable -> L8b
            java.lang.StringBuilder r14 = r14.append(r1)     // Catch: java.lang.Throwable -> L8b
            java.lang.String r15 = " for "
            java.lang.StringBuilder r14 = r14.append(r15)     // Catch: java.lang.Throwable -> L8b
            java.lang.String r15 = r12.name()     // Catch: java.lang.Throwable -> L8b
            java.lang.StringBuilder r14 = r14.append(r15)     // Catch: java.lang.Throwable -> L8b
            java.lang.String r15 = " "
            java.lang.StringBuilder r14 = r14.append(r15)     // Catch: java.lang.Throwable -> L8b
            java.lang.String r15 = r9.getIdentifier()     // Catch: java.lang.Throwable -> L8b
            java.lang.StringBuilder r14 = r14.append(r15)     // Catch: java.lang.Throwable -> L8b
            java.lang.String r14 = r14.toString()     // Catch: java.lang.Throwable -> L8b
            android.util.Log.i(r2, r14)     // Catch: java.lang.Throwable -> L8b
            r14 = r19
            r11.putString(r14, r5)     // Catch: java.lang.Throwable -> La4
            goto L87
        L85:
            r14 = r19
        L87:
            r11.apply()     // Catch: java.lang.Throwable -> La4
            goto L93
        L8b:
            r0 = move-exception
            r14 = r19
            goto Lab
        L8f:
            r14 = r19
            r13 = r20
        L93:
            goto L23
        L94:
            r14 = r19
            r13 = r20
            r3.remove(r1)     // Catch: java.lang.Throwable -> La4
            r3.apply()     // Catch: java.lang.Throwable -> La4
            if (r6 == 0) goto La3
            r6.close()     // Catch: java.lang.Exception -> Lb8
        La3:
            goto Lc4
        La4:
            r0 = move-exception
            goto Lab
        La6:
            r0 = move-exception
            r14 = r19
            r13 = r20
        Lab:
            r7 = r0
            if (r6 == 0) goto Lb7
            r6.close()     // Catch: java.lang.Throwable -> Lb2
            goto Lb7
        Lb2:
            r0 = move-exception
            r8 = r0
            r7.addSuppressed(r8)     // Catch: java.lang.Exception -> Lb8
        Lb7:
            throw r7     // Catch: java.lang.Exception -> Lb8
        Lb8:
            r0 = move-exception
            goto Lbf
        Lba:
            r0 = move-exception
            r14 = r19
            r13 = r20
        Lbf:
            java.lang.String r6 = "error acquiring DB lock"
            android.util.Log.w(r2, r6)
        Lc4:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.GBApplication.migrateStringPrefToPerDevicePref(java.lang.String, java.lang.String, java.lang.String, java.util.ArrayList):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x00b0 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:35:? A[Catch: Exception -> 0x00ba, SYNTHETIC, TRY_LEAVE, TryCatch #2 {Exception -> 0x00ba, blocks: (B:34:0x00b9, B:33:0x00b6, B:45:0x00a2, B:27:0x00b0), top: B:5:0x0019, inners: #0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void migrateBooleanPrefToPerDevicePref(java.lang.String r16, java.lang.Boolean r17, java.lang.String r18, java.util.ArrayList<id.icapps.savera.model.DeviceType> r19) {
        /*
            r15 = this;
            r1 = r16
            java.lang.String r2 = "GBApplication"
            android.content.SharedPreferences r0 = id.icapps.savera.GBApplication.sharedPrefs
            android.content.SharedPreferences$Editor r3 = r0.edit()
            id.icapps.savera.util.GBPrefs r0 = id.icapps.savera.GBApplication.prefs
            boolean r4 = r17.booleanValue()
            boolean r4 = r0.getBoolean(r1, r4)
            id.icapps.savera.database.DBHandler r0 = acquireDB()     // Catch: java.lang.Exception -> Lbc
            r5 = r0
            id.icapps.savera.entities.DaoSession r0 = r5.getDaoSession()     // Catch: java.lang.Throwable -> La8
            java.util.List r6 = id.icapps.savera.database.DBHelper.getActiveDevices(r0)     // Catch: java.lang.Throwable -> La8
            java.util.Iterator r7 = r6.iterator()     // Catch: java.lang.Throwable -> La8
        L25:
            boolean r8 = r7.hasNext()     // Catch: java.lang.Throwable -> La8
            if (r8 == 0) goto L96
            java.lang.Object r8 = r7.next()     // Catch: java.lang.Throwable -> La8
            id.icapps.savera.entities.Device r8 = (id.icapps.savera.entities.Device) r8     // Catch: java.lang.Throwable -> La8
            java.lang.String r9 = r8.getIdentifier()     // Catch: java.lang.Throwable -> La8
            android.content.SharedPreferences r9 = getDeviceSpecificSharedPrefs(r9)     // Catch: java.lang.Throwable -> La8
            if (r9 == 0) goto L91
            android.content.SharedPreferences$Editor r10 = r9.edit()     // Catch: java.lang.Throwable -> La8
            java.lang.String r11 = r8.getTypeName()     // Catch: java.lang.Throwable -> La8
            id.icapps.savera.model.DeviceType r11 = id.icapps.savera.model.DeviceType.fromName(r11)     // Catch: java.lang.Throwable -> La8
            r12 = r19
            boolean r13 = r12.contains(r11)     // Catch: java.lang.Throwable -> L8d
            if (r13 == 0) goto L87
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L8d
            r13.<init>()     // Catch: java.lang.Throwable -> L8d
            java.lang.String r14 = "migrating global boolean preference "
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch: java.lang.Throwable -> L8d
            java.lang.StringBuilder r13 = r13.append(r1)     // Catch: java.lang.Throwable -> L8d
            java.lang.String r14 = " for "
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch: java.lang.Throwable -> L8d
            java.lang.String r14 = r11.name()     // Catch: java.lang.Throwable -> L8d
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch: java.lang.Throwable -> L8d
            java.lang.String r14 = " "
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch: java.lang.Throwable -> L8d
            java.lang.String r14 = r8.getIdentifier()     // Catch: java.lang.Throwable -> L8d
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch: java.lang.Throwable -> L8d
            java.lang.String r13 = r13.toString()     // Catch: java.lang.Throwable -> L8d
            android.util.Log.i(r2, r13)     // Catch: java.lang.Throwable -> L8d
            r13 = r18
            r10.putBoolean(r13, r4)     // Catch: java.lang.Throwable -> La6
            goto L89
        L87:
            r13 = r18
        L89:
            r10.apply()     // Catch: java.lang.Throwable -> La6
            goto L95
        L8d:
            r0 = move-exception
            r13 = r18
            goto Lad
        L91:
            r13 = r18
            r12 = r19
        L95:
            goto L25
        L96:
            r13 = r18
            r12 = r19
            r3.remove(r1)     // Catch: java.lang.Throwable -> La6
            r3.apply()     // Catch: java.lang.Throwable -> La6
            if (r5 == 0) goto La5
            r5.close()     // Catch: java.lang.Exception -> Lba
        La5:
            goto Ld7
        La6:
            r0 = move-exception
            goto Lad
        La8:
            r0 = move-exception
            r13 = r18
            r12 = r19
        Lad:
            r6 = r0
            if (r5 == 0) goto Lb9
            r5.close()     // Catch: java.lang.Throwable -> Lb4
            goto Lb9
        Lb4:
            r0 = move-exception
            r7 = r0
            r6.addSuppressed(r7)     // Catch: java.lang.Exception -> Lba
        Lb9:
            throw r6     // Catch: java.lang.Exception -> Lba
        Lba:
            r0 = move-exception
            goto Lc1
        Lbc:
            r0 = move-exception
            r13 = r18
            r12 = r19
        Lc1:
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            java.lang.String r6 = "Failed to migrate "
            java.lang.StringBuilder r5 = r5.append(r6)
            java.lang.StringBuilder r5 = r5.append(r1)
            java.lang.String r5 = r5.toString()
            android.util.Log.e(r2, r5, r0)
        Ld7:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.GBApplication.migrateBooleanPrefToPerDevicePref(java.lang.String, java.lang.Boolean, java.lang.String, java.util.ArrayList):void");
    }

    private void migrateDeviceTypes() {
        try {
            DBHandler db = acquireDB();
            try {
                InputStream inputStream = getAssets().open("migrations/devicetype.json");
                byte[] buffer = new byte[inputStream.available()];
                inputStream.read(buffer);
                inputStream.close();
                JSONObject deviceMapping = new JSONObject(new String(buffer));
                JSONObject deviceIdNameMapping = deviceMapping.getJSONObject("by-id");
                DaoSession daoSession = db.getDaoSession();
                List<Device> activeDevices = DBHelper.getActiveDevices(daoSession);
                for (Device dbDevice : activeDevices) {
                    String deviceTypeName = dbDevice.getTypeName();
                    if (deviceTypeName.isEmpty() || deviceTypeName.equals(HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF)) {
                        dbDevice.setTypeName(deviceIdNameMapping.optString(String.valueOf(dbDevice.getType()), HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF));
                        daoSession.getDeviceDao().update(dbDevice);
                    }
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to migrate device types", e);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:1144:0x08d4, code lost:
    
        if (r22 == id.icapps.savera.model.DeviceType.LEFUN) goto L1261;
     */
    /* JADX WARN: Failed to find 'out' block for switch in B:1091:0x098a. Please report as an issue. */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:1022:0x0cc6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1030:? A[Catch: Exception -> 0x0cd0, SYNTHETIC, TRY_LEAVE, TryCatch #46 {Exception -> 0x0cd0, blocks: (B:1029:0x0ccf, B:1028:0x0ccc, B:1046:0x0cb2, B:1023:0x0cc6), top: B:992:0x0ba4, inners: #90 }] */
    /* JADX WARN: Removed duplicated region for block: B:1054:0x0827 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1071:0x089e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1081:0x08f3  */
    /* JADX WARN: Removed duplicated region for block: B:1088:0x0980  */
    /* JADX WARN: Removed duplicated region for block: B:1092:0x098d  */
    /* JADX WARN: Removed duplicated region for block: B:1095:0x0993 A[Catch: all -> 0x0978, TRY_ENTER, TryCatch #41 {all -> 0x0978, blocks: (B:1124:0x0923, B:1095:0x0993, B:1097:0x09a9), top: B:1123:0x0923 }] */
    /* JADX WARN: Removed duplicated region for block: B:1097:0x09a9 A[Catch: all -> 0x0978, TRY_LEAVE, TryCatch #41 {all -> 0x0978, blocks: (B:1124:0x0923, B:1095:0x0993, B:1097:0x09a9), top: B:1123:0x0923 }] */
    /* JADX WARN: Removed duplicated region for block: B:1100:0x09bf A[Catch: all -> 0x0a8e, TRY_ENTER, TRY_LEAVE, TryCatch #54 {all -> 0x0a8e, blocks: (B:1090:0x0982, B:1100:0x09bf), top: B:1089:0x0982 }] */
    /* JADX WARN: Removed duplicated region for block: B:1108:0x0b53 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1116:? A[Catch: Exception -> 0x0b5d, SYNTHETIC, TRY_LEAVE, TryCatch #77 {Exception -> 0x0b5d, blocks: (B:1115:0x0b5c, B:1114:0x0b59, B:1175:0x0b3c, B:1109:0x0b53), top: B:1054:0x0827, inners: #23 }] */
    /* JADX WARN: Removed duplicated region for block: B:1120:0x091a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1139:0x090e  */
    /* JADX WARN: Removed duplicated region for block: B:1142:0x08d2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1186:0x0789 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1217:0x073b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1247:0x0735  */
    /* JADX WARN: Removed duplicated region for block: B:1248:0x064b  */
    /* JADX WARN: Removed duplicated region for block: B:1249:0x0475 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1302:0x03f4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:134:0x0e90  */
    /* JADX WARN: Removed duplicated region for block: B:1360:0x01a2 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1366:0x01dd A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1372:0x021a A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1375:0x0250  */
    /* JADX WARN: Removed duplicated region for block: B:1378:0x031d A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1380:0x0324 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1384:0x0252 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1385:0x02a4 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1386:0x02dc A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1387:0x02e9 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1388:0x02f6 A[Catch: all -> 0x03c9, TryCatch #88 {all -> 0x03c9, blocks: (B:1399:0x0142, B:1350:0x014a, B:1352:0x015a, B:1354:0x015e, B:1358:0x019e, B:1360:0x01a2, B:1364:0x01d9, B:1366:0x01dd, B:1368:0x01e1, B:1370:0x0210, B:1372:0x021a, B:1373:0x0245, B:1374:0x024d, B:1378:0x031d, B:1380:0x0324, B:1381:0x0329, B:1384:0x0252, B:1385:0x02a4, B:1386:0x02dc, B:1387:0x02e9, B:1388:0x02f6, B:1389:0x01e5, B:1390:0x01ac, B:1391:0x016a, B:1393:0x0191, B:1395:0x0196, B:1424:0x0348), top: B:1398:0x0142 }] */
    /* JADX WARN: Removed duplicated region for block: B:1403:0x03d3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:1411:? A[Catch: Exception -> 0x03dd, SYNTHETIC, TRY_LEAVE, TryCatch #5 {Exception -> 0x03dd, blocks: (B:1410:0x03dc, B:1409:0x03d9, B:1426:0x03c5, B:1404:0x03d3), top: B:1333:0x00ac, inners: #101 }] */
    /* JADX WARN: Removed duplicated region for block: B:170:0x0f8e  */
    /* JADX WARN: Removed duplicated region for block: B:181:0x12bc  */
    /* JADX WARN: Removed duplicated region for block: B:184:0x139f  */
    /* JADX WARN: Removed duplicated region for block: B:197:0x17e6  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x1bbd  */
    /* JADX WARN: Removed duplicated region for block: B:205:0x1bc3  */
    /* JADX WARN: Removed duplicated region for block: B:214:0x1cde  */
    /* JADX WARN: Removed duplicated region for block: B:219:0x1d57  */
    /* JADX WARN: Removed duplicated region for block: B:226:0x1d8a  */
    /* JADX WARN: Removed duplicated region for block: B:231:0x1ce4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:268:0x1c53 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:318:0x1bfe A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:332:0x1bf8  */
    /* JADX WARN: Removed duplicated region for block: B:333:0x1a61 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:376:0x17ec A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:408:0x165e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:41:0x05cd  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0650  */
    /* JADX WARN: Removed duplicated region for block: B:457:0x15e2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0673  */
    /* JADX WARN: Removed duplicated region for block: B:496:0x155a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:535:0x14d2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:574:0x143c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:606:0x13a5 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:638:0x12c2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:688:0x11aa A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0783  */
    /* JADX WARN: Removed duplicated region for block: B:738:0x1122 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:76:0x0b71  */
    /* JADX WARN: Removed duplicated region for block: B:777:0x10a9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:79:0x0b7e  */
    /* JADX WARN: Removed duplicated region for block: B:814:0x1021 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0ce6  */
    /* JADX WARN: Removed duplicated region for block: B:853:0x0f99 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:892:0x0f16 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:89:0x0e03  */
    /* JADX WARN: Removed duplicated region for block: B:927:0x0d99 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:958:0x0cf6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:992:0x0ba4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r10v104, types: [id.icapps.savera.model.DeviceType] */
    /* JADX WARN: Type inference failed for: r10v105 */
    /* JADX WARN: Type inference failed for: r10v107, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r10v108 */
    /* JADX WARN: Type inference failed for: r10v109 */
    /* JADX WARN: Type inference failed for: r10v110 */
    /* JADX WARN: Type inference failed for: r10v111 */
    /* JADX WARN: Type inference failed for: r10v112 */
    /* JADX WARN: Type inference failed for: r10v113 */
    /* JADX WARN: Type inference failed for: r10v114, types: [android.content.SharedPreferences$Editor] */
    /* JADX WARN: Type inference failed for: r10v115 */
    /* JADX WARN: Type inference failed for: r10v120, types: [java.lang.Object[]] */
    /* JADX WARN: Type inference failed for: r10v131 */
    /* JADX WARN: Type inference failed for: r10v132 */
    /* JADX WARN: Type inference failed for: r10v134 */
    /* JADX WARN: Type inference failed for: r10v136, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r10v139 */
    /* JADX WARN: Type inference failed for: r10v141 */
    /* JADX WARN: Type inference failed for: r10v142 */
    /* JADX WARN: Type inference failed for: r10v143 */
    /* JADX WARN: Type inference failed for: r10v144, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r10v173 */
    /* JADX WARN: Type inference failed for: r10v174 */
    /* JADX WARN: Type inference failed for: r10v175 */
    /* JADX WARN: Type inference failed for: r10v176 */
    /* JADX WARN: Type inference failed for: r10v181 */
    /* JADX WARN: Type inference failed for: r10v182 */
    /* JADX WARN: Type inference failed for: r10v183 */
    /* JADX WARN: Type inference failed for: r10v184 */
    /* JADX WARN: Type inference failed for: r10v185 */
    /* JADX WARN: Type inference failed for: r10v186 */
    /* JADX WARN: Type inference failed for: r10v189 */
    /* JADX WARN: Type inference failed for: r10v190 */
    /* JADX WARN: Type inference failed for: r10v191 */
    /* JADX WARN: Type inference failed for: r10v192 */
    /* JADX WARN: Type inference failed for: r10v193 */
    /* JADX WARN: Type inference failed for: r10v211 */
    /* JADX WARN: Type inference failed for: r10v212 */
    /* JADX WARN: Type inference failed for: r10v213 */
    /* JADX WARN: Type inference failed for: r10v214 */
    /* JADX WARN: Type inference failed for: r10v219 */
    /* JADX WARN: Type inference failed for: r10v220 */
    /* JADX WARN: Type inference failed for: r10v221 */
    /* JADX WARN: Type inference failed for: r10v226 */
    /* JADX WARN: Type inference failed for: r10v227 */
    /* JADX WARN: Type inference failed for: r10v228 */
    /* JADX WARN: Type inference failed for: r10v229 */
    /* JADX WARN: Type inference failed for: r10v242 */
    /* JADX WARN: Type inference failed for: r10v243 */
    /* JADX WARN: Type inference failed for: r10v30 */
    /* JADX WARN: Type inference failed for: r10v31 */
    /* JADX WARN: Type inference failed for: r10v32 */
    /* JADX WARN: Type inference failed for: r10v33, types: [boolean] */
    /* JADX WARN: Type inference failed for: r10v35, types: [id.icapps.savera.entities.Device] */
    /* JADX WARN: Type inference failed for: r10v44 */
    /* JADX WARN: Type inference failed for: r10v45 */
    /* JADX WARN: Type inference failed for: r10v7, types: [id.icapps.savera.entities.Device] */
    /* JADX WARN: Type inference failed for: r10v70 */
    /* JADX WARN: Type inference failed for: r10v71 */
    /* JADX WARN: Type inference failed for: r10v72 */
    /* JADX WARN: Type inference failed for: r10v73, types: [boolean] */
    /* JADX WARN: Type inference failed for: r10v92, types: [java.lang.CharSequence] */
    /* JADX WARN: Type inference failed for: r10v93 */
    /* JADX WARN: Type inference failed for: r10v94 */
    /* JADX WARN: Type inference failed for: r10v95 */
    /* JADX WARN: Type inference failed for: r10v96 */
    /* JADX WARN: Type inference failed for: r10v97 */
    /* JADX WARN: Type inference failed for: r10v99, types: [id.icapps.savera.model.DeviceType] */
    /* JADX WARN: Type inference failed for: r11v20, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r11v21, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r11v24 */
    /* JADX WARN: Type inference failed for: r12v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r12v1 */
    /* JADX WARN: Type inference failed for: r12v10 */
    /* JADX WARN: Type inference failed for: r12v11 */
    /* JADX WARN: Type inference failed for: r12v15 */
    /* JADX WARN: Type inference failed for: r12v16, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r12v17 */
    /* JADX WARN: Type inference failed for: r12v18 */
    /* JADX WARN: Type inference failed for: r12v19 */
    /* JADX WARN: Type inference failed for: r12v2 */
    /* JADX WARN: Type inference failed for: r12v20 */
    /* JADX WARN: Type inference failed for: r12v23, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r12v3 */
    /* JADX WARN: Type inference failed for: r12v4 */
    /* JADX WARN: Type inference failed for: r12v5 */
    /* JADX WARN: Type inference failed for: r12v6 */
    /* JADX WARN: Type inference failed for: r12v7 */
    /* JADX WARN: Type inference failed for: r12v9 */
    /* JADX WARN: Type inference failed for: r15v27 */
    /* JADX WARN: Type inference failed for: r15v3, types: [android.content.SharedPreferences$Editor] */
    /* JADX WARN: Type inference failed for: r15v4, types: [android.content.SharedPreferences$Editor] */
    /* JADX WARN: Type inference failed for: r15v5 */
    /* JADX WARN: Type inference failed for: r16v3, types: [id.icapps.savera.model.DeviceType] */
    /* JADX WARN: Type inference failed for: r16v71, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r17v106 */
    /* JADX WARN: Type inference failed for: r17v107 */
    /* JADX WARN: Type inference failed for: r17v3 */
    /* JADX WARN: Type inference failed for: r17v5 */
    /* JADX WARN: Type inference failed for: r17v6, types: [boolean] */
    /* JADX WARN: Type inference failed for: r17v62, types: [java.lang.CharSequence, java.lang.String] */
    /* JADX WARN: Type inference failed for: r17v7 */
    /* JADX WARN: Type inference failed for: r17v74 */
    /* JADX WARN: Type inference failed for: r17v79 */
    /* JADX WARN: Type inference failed for: r17v80, types: [java.lang.Object, id.icapps.savera.model.DeviceType] */
    /* JADX WARN: Type inference failed for: r17v9, types: [id.icapps.savera.entities.Device] */
    /* JADX WARN: Type inference failed for: r17v92 */
    /* JADX WARN: Type inference failed for: r17v93 */
    /* JADX WARN: Type inference failed for: r21v33 */
    /* JADX WARN: Type inference failed for: r21v34 */
    /* JADX WARN: Type inference failed for: r21v35 */
    /* JADX WARN: Type inference failed for: r21v36 */
    /* JADX WARN: Type inference failed for: r21v38 */
    /* JADX WARN: Type inference failed for: r21v39, types: [boolean] */
    /* JADX WARN: Type inference failed for: r21v40 */
    /* JADX WARN: Type inference failed for: r21v42, types: [id.icapps.savera.entities.Device] */
    /* JADX WARN: Type inference failed for: r21v70 */
    /* JADX WARN: Type inference failed for: r21v71 */
    /* JADX WARN: Type inference failed for: r21v72 */
    /* JADX WARN: Type inference failed for: r21v73 */
    /* JADX WARN: Type inference failed for: r21v86 */
    /* JADX WARN: Type inference failed for: r21v87 */
    /* JADX WARN: Type inference failed for: r21v88 */
    /* JADX WARN: Type inference failed for: r21v89 */
    /* JADX WARN: Type inference failed for: r21v90 */
    /* JADX WARN: Type inference failed for: r21v91 */
    /* JADX WARN: Type inference failed for: r21v92 */
    /* JADX WARN: Type inference failed for: r21v93 */
    /* JADX WARN: Type inference failed for: r21v94 */
    /* JADX WARN: Type inference failed for: r22v27 */
    /* JADX WARN: Type inference failed for: r22v28 */
    /* JADX WARN: Type inference failed for: r22v29 */
    /* JADX WARN: Type inference failed for: r22v30 */
    /* JADX WARN: Type inference failed for: r22v33 */
    /* JADX WARN: Type inference failed for: r22v40, types: [id.icapps.savera.model.DeviceType] */
    /* JADX WARN: Type inference failed for: r22v72 */
    /* JADX WARN: Type inference failed for: r22v73 */
    /* JADX WARN: Type inference failed for: r22v74 */
    /* JADX WARN: Type inference failed for: r22v75 */
    /* JADX WARN: Type inference failed for: r22v80 */
    /* JADX WARN: Type inference failed for: r22v81 */
    /* JADX WARN: Type inference failed for: r22v82 */
    /* JADX WARN: Type inference failed for: r22v83 */
    /* JADX WARN: Type inference failed for: r22v84 */
    /* JADX WARN: Type inference failed for: r22v85 */
    /* JADX WARN: Type inference failed for: r22v86 */
    /* JADX WARN: Type inference failed for: r22v87 */
    /* JADX WARN: Type inference failed for: r22v88 */
    /* JADX WARN: Type inference failed for: r25v11 */
    /* JADX WARN: Type inference failed for: r25v12 */
    /* JADX WARN: Type inference failed for: r25v153 */
    /* JADX WARN: Type inference failed for: r25v154 */
    /* JADX WARN: Type inference failed for: r25v157 */
    /* JADX WARN: Type inference failed for: r25v158 */
    /* JADX WARN: Type inference failed for: r25v3 */
    /* JADX WARN: Type inference failed for: r25v5 */
    /* JADX WARN: Type inference failed for: r25v7 */
    /* JADX WARN: Type inference failed for: r25v8 */
    /* JADX WARN: Type inference failed for: r25v9, types: [long] */
    /* JADX WARN: Type inference failed for: r26v10 */
    /* JADX WARN: Type inference failed for: r26v3 */
    /* JADX WARN: Type inference failed for: r26v5 */
    /* JADX WARN: Type inference failed for: r26v67 */
    /* JADX WARN: Type inference failed for: r26v68 */
    /* JADX WARN: Type inference failed for: r26v7 */
    /* JADX WARN: Type inference failed for: r26v8 */
    /* JADX WARN: Type inference failed for: r26v9 */
    /* JADX WARN: Type inference failed for: r28v11 */
    /* JADX WARN: Type inference failed for: r28v12 */
    /* JADX WARN: Type inference failed for: r28v13 */
    /* JADX WARN: Type inference failed for: r28v5 */
    /* JADX WARN: Type inference failed for: r28v7 */
    /* JADX WARN: Type inference failed for: r28v8 */
    /* JADX WARN: Type inference failed for: r28v9, types: [long] */
    /* JADX WARN: Type inference failed for: r3v52, types: [id.icapps.savera.entities.DaoSession] */
    /* JADX WARN: Type inference failed for: r3v53 */
    /* JADX WARN: Type inference failed for: r3v61 */
    /* JADX WARN: Type inference failed for: r4v31, types: [java.util.List] */
    /* JADX WARN: Type inference failed for: r4v32 */
    /* JADX WARN: Type inference failed for: r4v33 */
    /* JADX WARN: Type inference failed for: r5v66, types: [id.icapps.savera.util.GBPrefs] */
    /* JADX WARN: Type inference failed for: r5v89, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r6v128, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r7v1 */
    /* JADX WARN: Type inference failed for: r7v17 */
    /* JADX WARN: Type inference failed for: r7v2 */
    /* JADX WARN: Type inference failed for: r7v24, types: [java.util.List] */
    /* JADX WARN: Type inference failed for: r7v25 */
    /* JADX WARN: Type inference failed for: r7v27 */
    /* JADX WARN: Type inference failed for: r7v274 */
    /* JADX WARN: Type inference failed for: r7v3 */
    /* JADX WARN: Type inference failed for: r7v4 */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r8v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r8v1 */
    /* JADX WARN: Type inference failed for: r8v10 */
    /* JADX WARN: Type inference failed for: r8v119 */
    /* JADX WARN: Type inference failed for: r8v123 */
    /* JADX WARN: Type inference failed for: r8v128 */
    /* JADX WARN: Type inference failed for: r8v129 */
    /* JADX WARN: Type inference failed for: r8v13 */
    /* JADX WARN: Type inference failed for: r8v130 */
    /* JADX WARN: Type inference failed for: r8v131 */
    /* JADX WARN: Type inference failed for: r8v132 */
    /* JADX WARN: Type inference failed for: r8v133 */
    /* JADX WARN: Type inference failed for: r8v134 */
    /* JADX WARN: Type inference failed for: r8v135 */
    /* JADX WARN: Type inference failed for: r8v136 */
    /* JADX WARN: Type inference failed for: r8v137 */
    /* JADX WARN: Type inference failed for: r8v138 */
    /* JADX WARN: Type inference failed for: r8v139 */
    /* JADX WARN: Type inference failed for: r8v14 */
    /* JADX WARN: Type inference failed for: r8v140 */
    /* JADX WARN: Type inference failed for: r8v15 */
    /* JADX WARN: Type inference failed for: r8v16 */
    /* JADX WARN: Type inference failed for: r8v18 */
    /* JADX WARN: Type inference failed for: r8v2 */
    /* JADX WARN: Type inference failed for: r8v20 */
    /* JADX WARN: Type inference failed for: r8v24, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r8v3 */
    /* JADX WARN: Type inference failed for: r8v5 */
    /* JADX WARN: Type inference failed for: r8v6 */
    /* JADX WARN: Type inference failed for: r8v7 */
    /* JADX WARN: Type inference failed for: r8v8 */
    /* JADX WARN: Type inference failed for: r8v9, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r9v19, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r9v20, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r9v21 */
    /* JADX WARN: Type inference failed for: r9v54, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r9v55, types: [java.util.Iterator] */
    /* JADX WARN: Type inference failed for: r9v56 */
    /* JADX WARN: Type inference failed for: r9v57 */
    /* JADX WARN: Type inference failed for: r9v63 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void migratePrefs(int r39) {
        /*
            Method dump skipped, instructions count: 7650
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.GBApplication.migratePrefs(int):void");
    }

    public static SharedPreferences getDeviceSpecificSharedPrefs(String deviceIdentifier) {
        if (deviceIdentifier == null || deviceIdentifier.isEmpty()) {
            return null;
        }
        return context.getSharedPreferences("devicesettings_" + deviceIdentifier, 0);
    }

    public static DevicePrefs getDevicePrefs(GBDevice gbDevice) {
        return new DevicePrefs(getDeviceSpecificSharedPrefs(gbDevice.getAddress()), gbDevice);
    }

    public static void deleteDeviceSpecificSharedPrefs(String deviceIdentifier) {
        if (deviceIdentifier == null || deviceIdentifier.isEmpty()) {
            return;
        }
        context.getSharedPreferences("devicesettings_" + deviceIdentifier, 0).edit().clear().apply();
    }

    public static void setLanguage(String lang) {
        if (lang.equals("default")) {
            language = Resources.getSystem().getConfiguration().locale;
        } else if (lang.length() == 2) {
            language = new Locale(lang);
        } else {
            String[] split = lang.split("_");
            if (split.length == 2) {
                language = new Locale(split[0], split[1]);
            } else {
                language = Resources.getSystem().getConfiguration().locale;
            }
        }
        updateLanguage(language);
    }

    public static void updateLanguage(Locale locale) {
        AndroidUtils.setLanguage(context, locale);
        Intent intent = new Intent();
        intent.setAction(ACTION_LANGUAGE_CHANGE);
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }

    public static LimitedQueue<Integer, String> getIDSenderLookup() {
        return mIDSenderLookup;
    }

    public static boolean isDarkThemeEnabled() {
        return false;
    }

    public static boolean isAmoledBlackEnabled() {
        return false;
    }

    public static boolean areDynamicColorsEnabled() {
        String selectedTheme = prefs.getString("pref_key_theme", context.getString(C1661R.string.pref_theme_value_system));
        return selectedTheme.equals(context.getString(C1661R.string.pref_theme_value_dynamic));
    }

    public static int getTextColor(Context context2) {
        if (isDarkThemeEnabled()) {
            return context2.getResources().getColor(C1661R.color.primarytext_dark);
        }
        return context2.getResources().getColor(C1661R.color.primarytext_light);
    }

    public static int getSecondaryTextColor(Context context2) {
        return context2.getResources().getColor(C1661R.color.secondarytext);
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateLanguage(getLanguage());
    }

    public static int getBackgroundColor(Context context2) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context2.getTheme();
        theme.resolveAttribute(android.R.attr.background, typedValue, true);
        return typedValue.data;
    }

    public static int getWindowBackgroundColor(Context context2) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context2.getTheme();
        theme.resolveAttribute(android.R.attr.windowBackground, typedValue, true);
        return typedValue.data;
    }

    public static GBPrefs getPrefs() {
        return prefs;
    }

    public DeviceManager getDeviceManager() {
        return this.deviceManager;
    }

    public static GBApplication app() {
        return app;
    }

    public static Locale getLanguage() {
        return language;
    }

    public static boolean isNightly() {
        return BuildConfig.APPLICATION_ID.contains("nightly");
    }

    public static boolean isDebug() {
        return BuildConfig.DEBUG;
    }

    public String getVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 128).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            C2505GB.log("Unable to determine Saverawatch's version", 2, e);
            return "0.0.0";
        }
    }

    public String getNameAndVersion() {
        try {
            ApplicationInfo appInfo = getPackageManager().getApplicationInfo(getContext().getPackageName(), 128);
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 128);
            return String.format("%s %s", appInfo.name, packageInfo.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            C2505GB.log("Unable to determine Saverawatch's name/version", 2, e);
            return DATABASE_NAME;
        }
    }

    public void setOpenTracksObserver(OpenTracksContentObserver openTracksObserver) {
        this.openTracksObserver = openTracksObserver;
    }

    public OpenTracksContentObserver getOpenTracksObserver() {
        return this.openTracksObserver;
    }

    public long getLastAutoExportTimestamp() {
        return this.lastAutoExportTimestamp;
    }

    public void setLastAutoExportTimestamp(long lastAutoExportTimestamp) {
        this.lastAutoExportTimestamp = lastAutoExportTimestamp;
    }

    public long getAutoExportScheduledTimestamp() {
        return this.autoExportScheduledTimestamp;
    }

    public void setAutoExportScheduledTimestamp(long autoExportScheduledTimestamp) {
        this.autoExportScheduledTimestamp = autoExportScheduledTimestamp;
    }
}
