package id.icapps.savera.service.devices.garmin;

import p010j$.time.Instant;
import p010j$.time.ZoneId;

/* loaded from: classes13.dex */
public class GarminTimeUtils {
    public static final int GARMIN_TIME_EPOCH = 631065600;

    public static int unixTimeToGarminTimestamp(int unixTime) {
        return unixTime - GARMIN_TIME_EPOCH;
    }

    public static int javaMillisToGarminTimestamp(long millis) {
        return ((int) (millis / 1000)) - GARMIN_TIME_EPOCH;
    }

    public static long garminTimestampToJavaMillis(int timestamp) {
        return (GARMIN_TIME_EPOCH + timestamp) * 1000;
    }

    public static int garminTimestampToUnixTime(int timestamp) {
        return GARMIN_TIME_EPOCH + timestamp;
    }

    public static int unixTimeToGarminDayOfWeek(int unixTime) {
        return Instant.ofEpochSecond(unixTime).atZone(ZoneId.systemDefault()).getDayOfWeek().getValue() % 7;
    }
}
