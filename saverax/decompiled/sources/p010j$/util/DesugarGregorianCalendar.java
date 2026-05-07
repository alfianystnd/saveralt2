package p010j$.util;

import java.util.Date;
import java.util.GregorianCalendar;
import p010j$.time.Clock$OffsetClock$$ExternalSyntheticBackport0;
import p010j$.time.Duration$$ExternalSyntheticBackport1;
import p010j$.time.Instant;
import p010j$.time.ZonedDateTime;
import p010j$.time.temporal.ChronoField;

/* loaded from: classes18.dex */
public final /* synthetic */ class DesugarGregorianCalendar {
    private DesugarGregorianCalendar() {
    }

    public static ZonedDateTime toZonedDateTime(GregorianCalendar gregorianCalendar) {
        return ZonedDateTime.ofInstant(Instant.ofEpochMilli(gregorianCalendar.getTimeInMillis()), TimeZoneRetargetClass.toZoneId(gregorianCalendar.getTimeZone()));
    }

    public static GregorianCalendar from(ZonedDateTime zdt) {
        long m656m;
        GregorianCalendar cal = new GregorianCalendar(DesugarTimeZone.getTimeZone(zdt.getZone()));
        cal.setGregorianChange(new Date(Long.MIN_VALUE));
        cal.setFirstDayOfWeek(2);
        cal.setMinimalDaysInFirstWeek(4);
        try {
            m656m = Duration$$ExternalSyntheticBackport1.m656m(zdt.toEpochSecond(), 1000);
            cal.setTimeInMillis(Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(m656m, zdt.get(ChronoField.MILLI_OF_SECOND)));
            return cal;
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(ex);
        }
    }
}
