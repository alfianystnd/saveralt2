package id.icapps.savera.devices.test;

import java.util.Random;

/* loaded from: classes14.dex */
public class TestDeviceRand {
    public static final long BASE_TIMESTAMP = 1420499943000L;

    private TestDeviceRand() {
    }

    public static int randInt(long ts, int min, int max) {
        return new Random(ts - BASE_TIMESTAMP).nextInt((max - min) + 1) + min;
    }

    public static long randLong(long ts, long min, long max) {
        return (new Random(ts - BASE_TIMESTAMP).nextFloat() * ((float) (max - min))) + ((float) min);
    }

    public static float randFloat(long ts, float min, float max) {
        return (new Random(ts - BASE_TIMESTAMP).nextFloat() * (max - min)) + min;
    }

    public static boolean randBool(long ts, float pTrue) {
        return new Random(ts - BASE_TIMESTAMP).nextFloat() < pTrue;
    }
}
