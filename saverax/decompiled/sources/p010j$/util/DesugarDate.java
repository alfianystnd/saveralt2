package p010j$.util;

import java.util.Date;
import p010j$.time.Instant;

/* loaded from: classes18.dex */
public final /* synthetic */ class DesugarDate {
    private DesugarDate() {
    }

    public static Date from(Instant instant) {
        try {
            return new Date(instant.toEpochMilli());
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(ex);
        }
    }

    public static Instant toInstant(Date date) {
        return Instant.ofEpochMilli(date.getTime());
    }
}
