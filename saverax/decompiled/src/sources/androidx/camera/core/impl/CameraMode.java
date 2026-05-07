package androidx.camera.core.impl;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes.dex */
public final class CameraMode {
    public static final int CONCURRENT_CAMERA = 1;
    public static final int DEFAULT = 0;
    public static final int ULTRA_HIGH_RESOLUTION_CAMERA = 2;

    @Retention(RetentionPolicy.SOURCE)
    /* loaded from: classes.dex */
    public @interface Mode {
    }

    public static String toLabelString(int mode) {
        switch (mode) {
            case 1:
                return "CONCURRENT_CAMERA";
            case 2:
                return "ULTRA_HIGH_RESOLUTION_CAMERA";
            default:
                return "DEFAULT";
        }
    }

    private CameraMode() {
    }
}
