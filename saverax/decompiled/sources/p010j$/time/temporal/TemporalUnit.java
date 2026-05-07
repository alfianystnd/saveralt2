package p010j$.time.temporal;

import p010j$.time.Duration;
import p010j$.time.LocalTime;
import p010j$.time.chrono.ChronoLocalDate;
import p010j$.time.chrono.ChronoLocalDateTime;
import p010j$.time.chrono.ChronoZonedDateTime;

/* loaded from: classes18.dex */
public interface TemporalUnit {
    <R extends Temporal> R addTo(R r, long j);

    long between(Temporal temporal, Temporal temporal2);

    Duration getDuration();

    boolean isDateBased();

    boolean isDurationEstimated();

    boolean isSupportedBy(Temporal temporal);

    boolean isTimeBased();

    String toString();

    /* renamed from: j$.time.temporal.TemporalUnit$-CC, reason: invalid class name */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static boolean $default$isSupportedBy(TemporalUnit _this, Temporal temporal) {
            if (temporal instanceof LocalTime) {
                return _this.isTimeBased();
            }
            if (temporal instanceof ChronoLocalDate) {
                return _this.isDateBased();
            }
            if ((temporal instanceof ChronoLocalDateTime) || (temporal instanceof ChronoZonedDateTime)) {
                return true;
            }
            try {
                temporal.plus(1L, _this);
                return true;
            } catch (UnsupportedTemporalTypeException e) {
                return false;
            } catch (RuntimeException e2) {
                try {
                    temporal.plus(-1L, _this);
                    return true;
                } catch (RuntimeException e3) {
                    return false;
                }
            }
        }
    }
}
