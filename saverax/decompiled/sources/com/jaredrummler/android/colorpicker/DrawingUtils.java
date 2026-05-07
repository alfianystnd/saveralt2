package com.jaredrummler.android.colorpicker;

import android.content.Context;
import android.util.DisplayMetrics;
import android.util.TypedValue;

/* loaded from: classes19.dex */
final class DrawingUtils {
    DrawingUtils() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int dpToPx(Context c, float dipValue) {
        DisplayMetrics metrics = c.getResources().getDisplayMetrics();
        float val = TypedValue.applyDimension(1, dipValue, metrics);
        int res = (int) (val + 0.5d);
        if (res != 0 || val <= 0.0f) {
            return res;
        }
        return 1;
    }
}
