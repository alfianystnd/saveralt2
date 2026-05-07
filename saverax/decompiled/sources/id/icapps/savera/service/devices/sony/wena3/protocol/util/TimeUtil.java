package id.icapps.savera.service.devices.sony.wena3.protocol.util;

import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import java.util.Date;

/* loaded from: classes17.dex */
public class TimeUtil {
    public static int dateToWenaTime(Date date) {
        return (int) ((date.getTime() - SonyWena3Constants.EPOCH_START) / 1000);
    }

    public static Date wenaTimeToDate(int wenaTime) {
        return new Date((wenaTime * 1000) + SonyWena3Constants.EPOCH_START);
    }
}
