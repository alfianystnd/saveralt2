package p010j$.time.chrono;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.Comparator;
import p010j$.time.DateTimeException;
import p010j$.time.Instant;
import p010j$.time.LocalTime;
import p010j$.time.ZoneId;
import p010j$.time.ZoneOffset;
import p010j$.time.chrono.ChronoLocalDate;
import p010j$.time.format.DateTimeFormatter;
import p010j$.time.temporal.ChronoUnit;
import p010j$.time.temporal.Temporal;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalAdjuster;
import p010j$.time.temporal.TemporalAmount;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.TemporalQueries;
import p010j$.time.temporal.TemporalQuery;
import p010j$.time.temporal.TemporalUnit;
import p010j$.util.Objects;

/* loaded from: classes18.dex */
public interface ChronoLocalDateTime<D extends ChronoLocalDate> extends Temporal, TemporalAdjuster, Comparable<ChronoLocalDateTime<?>> {
    @Override // p010j$.time.temporal.TemporalAdjuster
    Temporal adjustInto(Temporal temporal);

    /* renamed from: atZone */
    ChronoZonedDateTime<D> atZone2(ZoneId zoneId);

    int compareTo(ChronoLocalDateTime<?> chronoLocalDateTime);

    boolean equals(Object obj);

    String format(DateTimeFormatter dateTimeFormatter);

    Chronology getChronology();

    int hashCode();

    boolean isAfter(ChronoLocalDateTime<?> chronoLocalDateTime);

    boolean isBefore(ChronoLocalDateTime<?> chronoLocalDateTime);

    boolean isEqual(ChronoLocalDateTime<?> chronoLocalDateTime);

    @Override // p010j$.time.temporal.TemporalAccessor
    boolean isSupported(TemporalField temporalField);

    @Override // p010j$.time.temporal.Temporal
    boolean isSupported(TemporalUnit temporalUnit);

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> minus(long j, TemporalUnit temporalUnit);

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> minus(TemporalAmount temporalAmount);

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> plus(long j, TemporalUnit temporalUnit);

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> plus(TemporalAmount temporalAmount);

    @Override // p010j$.time.temporal.TemporalAccessor
    <R> R query(TemporalQuery<R> temporalQuery);

    long toEpochSecond(ZoneOffset zoneOffset);

    Instant toInstant(ZoneOffset zoneOffset);

    D toLocalDate();

    LocalTime toLocalTime();

    String toString();

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> with(TemporalAdjuster temporalAdjuster);

    @Override // p010j$.time.temporal.Temporal
    ChronoLocalDateTime<D> with(TemporalField temporalField, long j);

    /* renamed from: j$.time.chrono.ChronoLocalDateTime$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Comparator<ChronoLocalDateTime<?>> timeLineOrder() {
            return new ChronoLocalDateTime$$ExternalSyntheticLambda0();
        }

        public static /* synthetic */ int lambda$timeLineOrder$b9959cb5$1(ChronoLocalDateTime dateTime1, ChronoLocalDateTime dateTime2) {
            int cmp = Long.compare(dateTime1.toLocalDate().toEpochDay(), dateTime2.toLocalDate().toEpochDay());
            if (cmp == 0) {
                return Long.compare(dateTime1.toLocalTime().toNanoOfDay(), dateTime2.toLocalTime().toNanoOfDay());
            }
            return cmp;
        }

        public static ChronoLocalDateTime<?> from(TemporalAccessor temporal) {
            if (temporal instanceof ChronoLocalDateTime) {
                return (ChronoLocalDateTime) temporal;
            }
            Objects.requireNonNull(temporal, "temporal");
            Chronology chrono = (Chronology) temporal.query(TemporalQueries.chronology());
            if (chrono == null) {
                throw new DateTimeException("Unable to obtain ChronoLocalDateTime from TemporalAccessor: " + temporal.getClass());
            }
            return chrono.localDateTime(temporal);
        }

        public static boolean $default$isSupported(ChronoLocalDateTime _this, TemporalUnit unit) {
            return unit instanceof ChronoUnit ? unit != ChronoUnit.FOREVER : unit != null && unit.isSupportedBy(_this);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.temporal.TemporalQuery != java.time.temporal.TemporalQuery<R> */
        /* JADX WARN: Unknown type variable: R in type: java.time.temporal.TemporalQuery<R> */
        public static Object $default$query(ChronoLocalDateTime _this, TemporalQuery temporalQuery) {
            if (temporalQuery == TemporalQueries.zoneId() || temporalQuery == TemporalQueries.zone() || temporalQuery == TemporalQueries.offset()) {
                return null;
            }
            if (temporalQuery == TemporalQueries.localTime()) {
                return _this.toLocalTime();
            }
            if (temporalQuery == TemporalQueries.chronology()) {
                return _this.getChronology();
            }
            if (temporalQuery == TemporalQueries.precision()) {
                return ChronoUnit.NANOS;
            }
            return temporalQuery.queryFrom(_this);
        }

        public static String $default$format(ChronoLocalDateTime _this, DateTimeFormatter formatter) {
            Objects.requireNonNull(formatter, "formatter");
            return formatter.format(_this);
        }

        public static long $default$toEpochSecond(ChronoLocalDateTime _this, ZoneOffset offset) {
            Objects.requireNonNull(offset, TypedValues.CycleType.S_WAVE_OFFSET);
            long epochDay = _this.toLocalDate().toEpochDay();
            long secs = (86400 * epochDay) + _this.toLocalTime().toSecondOfDay();
            return secs - offset.getTotalSeconds();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.chrono.ChronoLocalDateTime != java.time.chrono.ChronoLocalDateTime<?> */
        public static int $default$compareTo(ChronoLocalDateTime _this, ChronoLocalDateTime chronoLocalDateTime) {
            int cmp = _this.toLocalDate().compareTo(chronoLocalDateTime.toLocalDate());
            if (cmp == 0) {
                int cmp2 = _this.toLocalTime().compareTo(chronoLocalDateTime.toLocalTime());
                if (cmp2 == 0) {
                    return _this.getChronology().compareTo(chronoLocalDateTime.getChronology());
                }
                return cmp2;
            }
            return cmp;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.chrono.ChronoLocalDateTime != java.time.chrono.ChronoLocalDateTime<?> */
        public static boolean $default$isAfter(ChronoLocalDateTime _this, ChronoLocalDateTime chronoLocalDateTime) {
            long thisEpDay = _this.toLocalDate().toEpochDay();
            long otherEpDay = chronoLocalDateTime.toLocalDate().toEpochDay();
            return thisEpDay > otherEpDay || (thisEpDay == otherEpDay && _this.toLocalTime().toNanoOfDay() > chronoLocalDateTime.toLocalTime().toNanoOfDay());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.chrono.ChronoLocalDateTime != java.time.chrono.ChronoLocalDateTime<?> */
        public static boolean $default$isBefore(ChronoLocalDateTime _this, ChronoLocalDateTime chronoLocalDateTime) {
            long thisEpDay = _this.toLocalDate().toEpochDay();
            long otherEpDay = chronoLocalDateTime.toLocalDate().toEpochDay();
            return thisEpDay < otherEpDay || (thisEpDay == otherEpDay && _this.toLocalTime().toNanoOfDay() < chronoLocalDateTime.toLocalTime().toNanoOfDay());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.chrono.ChronoLocalDateTime != java.time.chrono.ChronoLocalDateTime<?> */
        public static boolean $default$isEqual(ChronoLocalDateTime _this, ChronoLocalDateTime chronoLocalDateTime) {
            return _this.toLocalTime().toNanoOfDay() == chronoLocalDateTime.toLocalTime().toNanoOfDay() && _this.toLocalDate().toEpochDay() == chronoLocalDateTime.toLocalDate().toEpochDay();
        }
    }
}
