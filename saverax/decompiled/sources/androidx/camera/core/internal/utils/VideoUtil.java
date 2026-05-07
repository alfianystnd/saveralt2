package androidx.camera.core.internal.utils;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import androidx.camera.core.Logger;
import androidx.core.util.Preconditions;

/* loaded from: classes.dex */
public final class VideoUtil {
    private static final String TAG = "VideoUtil";

    private VideoUtil() {
    }

    public static String getAbsolutePathFromUri(ContentResolver resolver, Uri contentUri) {
        Cursor cursor = null;
        try {
            try {
                String[] proj = {"_data"};
                cursor = (Cursor) Preconditions.checkNotNull(resolver.query(contentUri, proj, null, null, null));
                int columnIndex = cursor.getColumnIndexOrThrow("_data");
                cursor.moveToFirst();
                String string = cursor.getString(columnIndex);
                if (cursor != null) {
                    cursor.close();
                }
                return string;
            } catch (RuntimeException e) {
                Logger.m113e(TAG, String.format("Failed in getting absolute path for Uri %s with Exception %s", contentUri.toString(), e.toString()));
                if (cursor != null) {
                    cursor.close();
                }
                return "";
            }
        } catch (Throwable e2) {
            if (cursor != null) {
                cursor.close();
            }
            throw e2;
        }
    }
}
