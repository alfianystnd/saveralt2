package id.icapps.savera.service.devices.sonyswr12;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes4.dex */
public class SonySWR12Util {
    public static long secSince2013() {
        Calendar instance = Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
        instance.set(2013, 0, 1, 0, 0, 0);
        instance.set(14, 0);
        return instance.getTimeInMillis() / 1000;
    }

    public static String timeToString(long sec) {
        SimpleDateFormat format = new SimpleDateFormat("MM-dd HH:mm:ss");
        return format.format(new Date(1000 * sec));
    }
}
