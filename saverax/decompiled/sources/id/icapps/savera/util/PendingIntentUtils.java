package id.icapps.savera.util;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.view.accessibility.AccessibilityEventCompat;

/* loaded from: classes3.dex */
public class PendingIntentUtils {
    public static PendingIntent getBroadcast(Context context, int requestCode, Intent intent, int flags, boolean makeMutable) {
        int flags2;
        if (Build.VERSION.SDK_INT >= 23) {
            if (makeMutable) {
                flags2 = flags | 33554432;
            } else {
                flags2 = flags | AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL;
            }
            return PendingIntent.getBroadcast(context, requestCode, intent, flags2);
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags);
    }

    public static PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags, boolean makeMutable) {
        int flags2;
        if (Build.VERSION.SDK_INT >= 23) {
            if (makeMutable) {
                flags2 = flags | 33554432;
            } else {
                flags2 = flags | AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL;
            }
            return PendingIntent.getActivity(context, requestCode, intent, flags2);
        }
        return PendingIntent.getActivity(context, requestCode, intent, flags);
    }

    public static PendingIntent getService(Context context, int requestCode, Intent intent, int flags, boolean makeMutable) {
        int flags2;
        if (Build.VERSION.SDK_INT >= 23) {
            if (makeMutable) {
                flags2 = flags | 33554432;
            } else {
                flags2 = flags | AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL;
            }
            return PendingIntent.getService(context, requestCode, intent, flags2);
        }
        return PendingIntent.getService(context, requestCode, intent, flags);
    }
}
