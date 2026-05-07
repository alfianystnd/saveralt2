package p010j$.util;

import java.util.TimeZone;
import org.apache.commons.lang3.time.TimeZones;
import p010j$.time.ZoneId;

/* loaded from: classes18.dex */
public class DesugarTimeZone {
    private DesugarTimeZone() {
    }

    public static TimeZone getTimeZone(String ID) {
        return TimeZone.getTimeZone(ID);
    }

    public static TimeZone getTimeZone(ZoneId zoneId) {
        String tzid = zoneId.getId();
        char c = tzid.charAt(0);
        if (c == '+' || c == '-') {
            tzid = TimeZones.GMT_ID + tzid;
        } else if (c == 'Z' && tzid.length() == 1) {
            tzid = "UTC";
        }
        return TimeZone.getTimeZone(tzid);
    }

    public static ZoneId toZoneId(TimeZone zone) {
        String id2 = zone.getID();
        return ZoneId.m732of(id2, ZoneId.SHORT_IDS);
    }
}
