package ch.qos.logback.core.android;

import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import java.io.File;
import java.lang.reflect.InvocationTargetException;

/* loaded from: classes.dex */
public class AndroidContextUtil {
    private ContextWrapper context;

    public AndroidContextUtil() {
        this(getContext());
    }

    public AndroidContextUtil(ContextWrapper contextWrapper) {
        this.context = contextWrapper;
    }

    private String absPath(File file) {
        return file != null ? file.getAbsolutePath() : "";
    }

    public static boolean containsProperties(String str) {
        return str.contains(CoreConstants.DATA_DIR_KEY) || str.contains(CoreConstants.EXT_DIR_KEY) || str.contains(CoreConstants.PACKAGE_NAME_KEY) || str.contains(CoreConstants.VERSION_CODE_KEY) || str.contains(CoreConstants.VERSION_NAME_KEY);
    }

    protected static ContextWrapper getContext() {
        try {
            Class<?> cls = Class.forName("android.app.AppGlobals");
            return (ContextWrapper) cls.getDeclaredMethod("getInitialApplication", new Class[0]).invoke(cls, new Object[0]);
        } catch (ClassNotFoundException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            return null;
        }
    }

    public String getCacheDirectoryPath() {
        return this.context != null ? absPath(this.context.getCacheDir()) : "";
    }

    public String getDatabaseDirectoryPath() {
        return (this.context == null || this.context.getDatabasePath("x") == null) ? "" : this.context.getDatabasePath("x").getParent();
    }

    public String getDatabasePath(String str) {
        return this.context != null ? absPath(this.context.getDatabasePath(str)) : "";
    }

    public String getExternalCacheDirectoryPath() {
        return this.context != null ? absPath(this.context.getExternalCacheDir()) : "";
    }

    public String getExternalFilesDirectoryPath() {
        return this.context != null ? absPath(this.context.getExternalFilesDir(null)) : "";
    }

    public String getExternalStorageDirectoryPath() {
        return Build.VERSION.SDK_INT >= 29 ? getExternalFilesDirectoryPath() : absPath(Environment.getExternalStorageDirectory());
    }

    public String getFilesDirectoryPath() {
        return this.context != null ? absPath(this.context.getFilesDir()) : "";
    }

    public String getMountedExternalStorageDirectoryPath() {
        String externalStorageState = Environment.getExternalStorageState();
        if ("mounted".equals(externalStorageState) || "mounted_ro".equals(externalStorageState)) {
            return getExternalStorageDirectoryPath();
        }
        return null;
    }

    public String getNoBackupFilesDirectoryPath() {
        return this.context != null ? absPath(this.context.getNoBackupFilesDir()) : "";
    }

    public String getPackageName() {
        return this.context != null ? this.context.getPackageName() : "";
    }

    public String getVersionCode() {
        if (this.context == null) {
            return "";
        }
        try {
            return "" + this.context.getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:5:0x001c  */
    /* JADX WARN: Removed duplicated region for block: B:8:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.lang.String getVersionName() {
        /*
            r4 = this;
            android.content.ContextWrapper r0 = r4.context
            java.lang.String r1 = ""
            if (r0 == 0) goto L19
            android.content.ContextWrapper r0 = r4.context     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L18
            android.content.pm.PackageManager r0 = r0.getPackageManager()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L18
            java.lang.String r2 = r4.getPackageName()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L18
            r3 = 0
            android.content.pm.PackageInfo r0 = r0.getPackageInfo(r2, r3)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L18
            java.lang.String r0 = r0.versionName     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L18
            goto L1a
        L18:
            r0 = move-exception
        L19:
            r0 = r1
        L1a:
            if (r0 == 0) goto L1d
            r1 = r0
        L1d:
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: ch.qos.logback.core.android.AndroidContextUtil.getVersionName():java.lang.String");
    }

    public void setupProperties(Context context) {
        context.putProperty(CoreConstants.DATA_DIR_KEY, getFilesDirectoryPath());
        String mountedExternalStorageDirectoryPath = getMountedExternalStorageDirectoryPath();
        if (mountedExternalStorageDirectoryPath != null) {
            context.putProperty(CoreConstants.EXT_DIR_KEY, mountedExternalStorageDirectoryPath);
        }
        context.putProperty(CoreConstants.PACKAGE_NAME_KEY, getPackageName());
        context.putProperty(CoreConstants.VERSION_CODE_KEY, getVersionCode());
        context.putProperty(CoreConstants.VERSION_NAME_KEY, getVersionName());
    }
}
