package id.icapps.savera.util;

import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.os.PowerManager;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.cardview.C0327R;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.core.joran.action.Action;
import com.google.android.material.C1010R;
import com.google.android.material.color.DynamicColors;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class AndroidUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AndroidUtils.class);

    public static ParcelUuid[] toParcelUuids(Parcelable[] uuids) {
        if (uuids == null) {
            return null;
        }
        ParcelUuid[] uuids2 = new ParcelUuid[uuids.length];
        System.arraycopy(uuids, 0, uuids2, 0, uuids.length);
        return uuids2;
    }

    public static boolean safeUnregisterBroadcastReceiver(Context context, BroadcastReceiver receiver) {
        try {
            context.unregisterReceiver(receiver);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean safeUnregisterBroadcastReceiver(LocalBroadcastManager manager, BroadcastReceiver receiver) {
        try {
            manager.unregisterReceiver(receiver);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void setLanguage(Context context, Locale language) {
        Configuration config = new Configuration();
        config.setLocale(language);
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
        Locale.setDefault(language);
    }

    public static String getTextColorHex(Context context) {
        int color;
        Context dynamicColorContext;
        if (DynamicColors.isDynamicColorAvailable() && GBApplication.areDynamicColorsEnabled()) {
            if (GBApplication.isDarkThemeEnabled()) {
                dynamicColorContext = DynamicColors.wrapContextIfAvailable(context, C1661R.style.GadgetbridgeThemeDynamicDark);
            } else {
                dynamicColorContext = DynamicColors.wrapContextIfAvailable(context, C1661R.style.GadgetbridgeThemeDynamicLight);
            }
            int[] attrsToResolve = {C1010R.attr.colorOnSurface};
            TypedArray ta = dynamicColorContext.obtainStyledAttributes(attrsToResolve);
            color = ta.getColor(0, 0);
            ta.recycle();
        } else if (GBApplication.isDarkThemeEnabled()) {
            color = context.getResources().getColor(C1661R.color.primarytext_dark);
        } else {
            color = context.getResources().getColor(C1661R.color.primarytext_light);
        }
        return colorToHex(color);
    }

    public static String getBackgroundColorHex(Context context) {
        int color;
        Context dynamicColorContext;
        if (DynamicColors.isDynamicColorAvailable() && GBApplication.areDynamicColorsEnabled()) {
            if (GBApplication.isDarkThemeEnabled()) {
                dynamicColorContext = DynamicColors.wrapContextIfAvailable(context, C1661R.style.GadgetbridgeThemeDynamicDark);
            } else {
                dynamicColorContext = DynamicColors.wrapContextIfAvailable(context, C1661R.style.GadgetbridgeThemeDynamicLight);
            }
            int[] attrsToResolve = {C1010R.attr.colorSurface};
            TypedArray ta = dynamicColorContext.obtainStyledAttributes(attrsToResolve);
            color = ta.getColor(0, 0);
            ta.recycle();
        } else if (GBApplication.isDarkThemeEnabled()) {
            color = context.getResources().getColor(C0327R.color.cardview_dark_background);
        } else {
            color = context.getResources().getColor(C0327R.color.cardview_light_background);
        }
        return colorToHex(color);
    }

    public static int getBackgroundColor(Context context) {
        if (GBApplication.isDarkThemeEnabled()) {
            int color = context.getResources().getColor(C0327R.color.cardview_dark_background);
            return color;
        }
        int color2 = context.getResources().getColor(C0327R.color.cardview_light_background);
        return color2;
    }

    private static String colorToHex(int color) {
        return "#" + Integer.toHexString(Color.red(color)) + Integer.toHexString(Color.green(color)) + Integer.toHexString(Color.blue(color));
    }

    public static String getFilePath(Context context, Uri uri) throws IllegalArgumentException {
        try {
            String path = internalGetFilePath(context, uri);
            if (TextUtils.isEmpty(path)) {
                throw new IllegalArgumentException("Unable to decode the given uri to a file path: " + uri);
            }
            return path;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex2) {
            throw new IllegalArgumentException("Unable to decode the given uri to a file path: " + uri, ex2);
        }
    }

    private static String internalGetFilePath(Context context, Uri uri) throws URISyntaxException {
        String selection = null;
        String[] selectionArgs = null;
        if (DocumentsContract.isDocumentUri(context.getApplicationContext(), uri)) {
            if ("com.android.externalstorage.documents".equals(uri.getAuthority())) {
                String docId = DocumentsContract.getDocumentId(uri);
                return Environment.getExternalStorageDirectory() + "/" + docId.split(":")[1];
            }
            if ("com.android.providers.downloads.documents".equals(uri.getAuthority())) {
                String id2 = DocumentsContract.getDocumentId(uri);
                if (!TextUtils.isEmpty(id2)) {
                    if (id2.startsWith("raw:")) {
                        return id2.replaceFirst("raw:", "");
                    }
                    uri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.parseLong(id2));
                }
            } else if ("com.android.providers.media.documents".equals(uri.getAuthority())) {
                String docId2 = DocumentsContract.getDocumentId(uri);
                String[] split = docId2.split(":");
                String type = split[0];
                if ("image".equals(type)) {
                    uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                } else if ("video".equals(type)) {
                    uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                } else if ("audio".equals(type)) {
                    uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }
                selection = "_id=?";
                selectionArgs = new String[]{split[1]};
            }
        }
        if ("content".equalsIgnoreCase(uri.getScheme())) {
            String[] projection = {"_data"};
            Cursor cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            int column_index = cursor.getColumnIndexOrThrow("_data");
            if (cursor.moveToFirst()) {
                return cursor.getString(column_index);
            }
        } else if (Action.FILE_ATTRIBUTE.equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }
        throw new IllegalArgumentException("Unable to decode the given uri to a file path: " + uri);
    }

    public static void viewFile(String path, String mimeType, Context context) throws IOException {
        Intent intent = new Intent("android.intent.action.VIEW");
        File file = new File(path);
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", file);
        intent.setFlags(65);
        intent.setDataAndType(contentUri, mimeType);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_gpx, 1).show();
        }
    }

    public static void shareBytesAsFile(Context context, String name, byte[] bytes) throws IOException {
        File cacheDir = context.getCacheDir();
        File rawCacheDir = new File(cacheDir, "raw");
        rawCacheDir.mkdir();
        File file = new File(rawCacheDir, name);
        try {
            FileOutputStream outputStream = new FileOutputStream(file);
            try {
                outputStream.write(bytes);
                outputStream.close();
                shareFile(context, file);
            } finally {
            }
        } catch (IOException e) {
            LOG.error("Failed to write bytes to temporary file", (Throwable) e);
        }
    }

    public static void shareFile(Context context, File file) throws IOException {
        if (!file.exists()) {
            LOG.warn("File {} does not exist", file.getPath());
        } else {
            shareFile(context, file, "*/*");
        }
    }

    public static void shareFile(Context context, File file, String type) throws IOException {
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", file);
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType(type);
        intent.putExtra("android.intent.extra.STREAM", contentUri);
        intent.setFlags(1);
        try {
            context.startActivity(Intent.createChooser(intent, "Share file"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_share_failed, 1).show();
        }
    }

    public static void openWebsite(String url) {
        Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
        i.setFlags(268468224);
        GBApplication.getContext().startActivity(i);
    }

    public static void openApp(String packageName) throws ClassNotFoundException {
        Context context = GBApplication.getContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent == null) {
            throw new ClassNotFoundException("App " + packageName + " cannot be found");
        }
        GBApplication.getContext().startActivity(launchIntent);
    }

    public static PowerManager.WakeLock acquirePartialWakeLock(Context context, String tag, long timeout) {
        try {
            PowerManager powermanager = (PowerManager) context.getSystemService("power");
            PowerManager.WakeLock wl = powermanager.newWakeLock(1, "Gadgetbridge:" + tag);
            wl.acquire(timeout);
            return wl;
        } catch (Exception e) {
            LOG.error("Failed to take partial wake lock {}: ", tag, e);
            return null;
        }
    }
}
