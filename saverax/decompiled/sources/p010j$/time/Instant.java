package p010j$.time;

import id.icapps.savera.devices.miband.MiBandConst;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import kotlin.time.DurationKt;
import p010j$.time.format.DateTimeFormatter;
import p010j$.time.temporal.ChronoField;
import p010j$.time.temporal.ChronoUnit;
import p010j$.time.temporal.Temporal;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalAdjuster;
import p010j$.time.temporal.TemporalAmount;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.TemporalQueries;
import p010j$.time.temporal.TemporalQuery;
import p010j$.time.temporal.TemporalUnit;
import p010j$.time.temporal.UnsupportedTemporalTypeException;
import p010j$.time.temporal.ValueRange;
import p010j$.util.Objects;

/* loaded from: classes18.dex */
public final class Instant implements Temporal, TemporalAdjuster, Comparable<Instant>, Serializable {
    private static final long serialVersionUID = -665713676816604388L;
    private final int nanos;
    private final long seconds;
    public static final Instant EPOCH = new Instant(0, 0);
    private static final long MIN_SECOND = -31557014167219200L;
    public static final Instant MIN = ofEpochSecond(MIN_SECOND, 0);
    private static final long MAX_SECOND = 31556889864403199L;
    public static final Instant MAX = ofEpochSecond(MAX_SECOND, 999999999);

    public static Instant now() {
        return Clock.systemUTC().instant();
    }

    public static Instant now(Clock clock) {
        Objects.requireNonNull(clock, MiBandConst.PREF_MI2_DISPLAY_ITEM_CLOCK);
        return clock.instant();
    }

    public static Instant ofEpochSecond(long epochSecond) {
        return create(epochSecond, 0);
    }

    public static Instant ofEpochSecond(long epochSecond, long nanoAdjustment) {
        long secs = Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(epochSecond, DesugarLocalDate$$ExternalSyntheticBackport0.m651m(nanoAdjustment, 1000000000L));
        int nos = (int) Clock$TickClock$$ExternalSyntheticBackport0.m649m(nanoAdjustment, 1000000000L);
        return create(secs, nos);
    }

    public static Instant ofEpochMilli(long epochMilli) {
        long secs;
        secs = DesugarLocalDate$$ExternalSyntheticBackport0.m651m(epochMilli, 1000);
        int mos = Instant$$ExternalSyntheticBackport8.m677m(epochMilli, 1000);
        return create(secs, DurationKt.NANOS_IN_MILLIS * mos);
    }

    public static Instant from(TemporalAccessor temporal) {
        if (temporal instanceof Instant) {
            return (Instant) temporal;
        }
        Objects.requireNonNull(temporal, "temporal");
        try {
            long instantSecs = temporal.getLong(ChronoField.INSTANT_SECONDS);
            int nanoOfSecond = temporal.get(ChronoField.NANO_OF_SECOND);
            return ofEpochSecond(instantSecs, nanoOfSecond);
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain Instant from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName(), ex);
        }
    }

    public static Instant parse(CharSequence text) {
        return (Instant) DateTimeFormatter.ISO_INSTANT.parse(text, new TemporalQuery() { // from class: j$.time.Instant$$ExternalSyntheticLambda9
            @Override // p010j$.time.temporal.TemporalQuery
            public final Object queryFrom(TemporalAccessor temporalAccessor) {
                return Instant.from(temporalAccessor);
            }
        });
    }

    private static Instant create(long seconds, int nanoOfSecond) {
        if ((nanoOfSecond | seconds) == 0) {
            return EPOCH;
        }
        if (seconds < MIN_SECOND || seconds > MAX_SECOND) {
            throw new DateTimeException("Instant exceeds minimum or maximum instant");
        }
        return new Instant(seconds, nanoOfSecond);
    }

    private Instant(long epochSecond, int nanos) {
        this.seconds = epochSecond;
        this.nanos = nanos;
    }

    @Override // p010j$.time.temporal.TemporalAccessor
    public boolean isSupported(TemporalField field) {
        return field instanceof ChronoField ? field == ChronoField.INSTANT_SECONDS || field == ChronoField.NANO_OF_SECOND || field == ChronoField.MICRO_OF_SECOND || field == ChronoField.MILLI_OF_SECOND : field != null && field.isSupportedBy(this);
    }

    @Override // p010j$.time.temporal.Temporal
    public boolean isSupported(TemporalUnit unit) {
        return unit instanceof ChronoUnit ? unit.isTimeBased() || unit == ChronoUnit.DAYS : unit != null && unit.isSupportedBy(this);
    }

    @Override // p010j$.time.temporal.TemporalAccessor
    public ValueRange range(TemporalField field) {
        return TemporalAccessor.CC.$default$range(this, field);
    }

    @Override // p010j$.time.temporal.TemporalAccessor
    public int get(TemporalField field) {
        if (field instanceof ChronoField) {
            switch ((ChronoField) field) {
                case NANO_OF_SECOND:
                    return this.nanos;
                case MICRO_OF_SECOND:
                    return this.nanos / 1000;
                case MILLI_OF_SECOND:
                    return this.nanos / DurationKt.NANOS_IN_MILLIS;
                case INSTANT_SECONDS:
                    ChronoField.INSTANT_SECONDS.checkValidIntValue(this.seconds);
                    break;
            }
            throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
        }
        return range(field).checkValidIntValue(field.getFrom(this), field);
    }

    @Override // p010j$.time.temporal.TemporalAccessor
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField) {
            switch ((ChronoField) field) {
                case NANO_OF_SECOND:
                    return this.nanos;
                case MICRO_OF_SECOND:
                    return this.nanos / 1000;
                case MILLI_OF_SECOND:
                    return this.nanos / DurationKt.NANOS_IN_MILLIS;
                case INSTANT_SECONDS:
                    return this.seconds;
                default:
                    throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
            }
        }
        return field.getFrom(this);
    }

    public long getEpochSecond() {
        return this.seconds;
    }

    public int getNano() {
        return this.nanos;
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant with(TemporalAdjuster adjuster) {
        return (Instant) adjuster.adjustInto(this);
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant with(TemporalField field, long newValue) {
        if (field instanceof ChronoField) {
            ChronoField f = (ChronoField) field;
            f.checkValidValue(newValue);
            switch (f) {
                case NANO_OF_SECOND:
                    int nval = this.nanos;
                    return newValue != ((long) nval) ? create(this.seconds, (int) newValue) : this;
                case MICRO_OF_SECOND:
                    int nval2 = (int) newValue;
                    int nval3 = nval2 * 1000;
                    return nval3 != this.nanos ? create(this.seconds, nval3) : this;
                case MILLI_OF_SECOND:
                    int nval4 = ((int) newValue) * DurationKt.NANOS_IN_MILLIS;
                    return nval4 != this.nanos ? create(this.seconds, nval4) : this;
                case INSTANT_SECONDS:
                    return newValue != this.seconds ? create(newValue, this.nanos) : this;
                default:
                    throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
            }
        }
        return (Instant) field.adjustInto(this, newValue);
    }

    public Instant truncatedTo(TemporalUnit unit) {
        if (unit == ChronoUnit.NANOS) {
            return this;
        }
        Duration unitDur = unit.getDuration();
        if (unitDur.getSeconds() > 86400) {
            throw new UnsupportedTemporalTypeException("Unit is too large to be used for truncation");
        }
        long dur = unitDur.toNanos();
        if (86400000000000L % dur != 0) {
            throw new UnsupportedTemporalTypeException("Unit must divide into a standard day without remainder");
        }
        long nod = ((this.seconds % 86400) * 1000000000) + this.nanos;
        long result = DesugarLocalDate$$ExternalSyntheticBackport0.m651m(nod, dur) * dur;
        return plusNanos(result - nod);
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant plus(TemporalAmount amountToAdd) {
        return (Instant) amountToAdd.addTo(this);
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant plus(long amountToAdd, TemporalUnit unit) {
        long m656m;
        long m656m2;
        long m656m3;
        long m656m4;
        if (unit instanceof ChronoUnit) {
            switch ((ChronoUnit) unit) {
                case NANOS:
                    return plusNanos(amountToAdd);
                case MICROS:
                    return plus(amountToAdd / 1000000, (amountToAdd % 1000000) * 1000);
                case MILLIS:
                    return plusMillis(amountToAdd);
                case SECONDS:
                    return plusSeconds(amountToAdd);
                case MINUTES:
                    m656m = Duration$$ExternalSyntheticBackport1.m656m(amountToAdd, 60);
                    return plusSeconds(m656m);
                case HOURS:
                    m656m2 = Duration$$ExternalSyntheticBackport1.m656m(amountToAdd, 3600);
                    return plusSeconds(m656m2);
                case HALF_DAYS:
                    m656m3 = Duration$$ExternalSyntheticBackport1.m656m(amountToAdd, 43200);
                    return plusSeconds(m656m3);
                case DAYS:
                    m656m4 = Duration$$ExternalSyntheticBackport1.m656m(amountToAdd, 86400);
                    return plusSeconds(m656m4);
                default:
                    throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
            }
        }
        return (Instant) unit.addTo(this, amountToAdd);
    }

    public Instant plusSeconds(long secondsToAdd) {
        return plus(secondsToAdd, 0L);
    }

    public Instant plusMillis(long millisToAdd) {
        return plus(millisToAdd / 1000, (millisToAdd % 1000) * 1000000);
    }

    public Instant plusNanos(long nanosToAdd) {
        return plus(0L, nanosToAdd);
    }

    private Instant plus(long secondsToAdd, long nanosToAdd) {
        if ((secondsToAdd | nanosToAdd) == 0) {
            return this;
        }
        long epochSec = Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(this.seconds, secondsToAdd);
        long nanoAdjustment = this.nanos + (nanosToAdd % 1000000000);
        return ofEpochSecond(Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(epochSec, nanosToAdd / 1000000000), nanoAdjustment);
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant minus(TemporalAmount amountToSubtract) {
        return (Instant) amountToSubtract.subtractFrom(this);
    }

    @Override // p010j$.time.temporal.Temporal
    public Instant minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public Instant minusSeconds(long secondsToSubtract) {
        if (secondsToSubtract == Long.MIN_VALUE) {
            return plusSeconds(Long.MAX_VALUE).plusSeconds(1L);
        }
        return plusSeconds(-secondsToSubtract);
    }

    public Instant minusMillis(long millisToSubtract) {
        if (millisToSubtract == Long.MIN_VALUE) {
            return plusMillis(Long.MAX_VALUE).plusMillis(1L);
        }
        return plusMillis(-millisToSubtract);
    }

    public Instant minusNanos(long nanosToSubtract) {
        if (nanosToSubtract == Long.MIN_VALUE) {
            return plusNanos(Long.MAX_VALUE).plusNanos(1L);
        }
        return plusNanos(-nanosToSubtract);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.time.temporal.TemporalQuery != java.time.temporal.TemporalQuery<R> */
    @Override // p010j$.time.temporal.TemporalAccessor
    public <R> R query(TemporalQuery<R> temporalQuery) {
        if (temporalQuery == TemporalQueries.precision()) {
            return (R) ChronoUnit.NANOS;
        }
        if (temporalQuery == TemporalQueries.chronology() || temporalQuery == TemporalQueries.zoneId() || temporalQuery == TemporalQueries.zone() || temporalQuery == TemporalQueries.offset() || temporalQuery == TemporalQueries.localDate() || temporalQuery == TemporalQueries.localTime()) {
            return null;
        }
        return temporalQuery.queryFrom(this);
    }

    @Override // p010j$.time.temporal.TemporalAdjuster
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.INSTANT_SECONDS, this.seconds).with(ChronoField.NANO_OF_SECOND, this.nanos);
    }

    @Override // p010j$.time.temporal.Temporal
    public long until(Temporal endExclusive, TemporalUnit unit) {
        Instant end = from(endExclusive);
        if (unit instanceof ChronoUnit) {
            ChronoUnit f = (ChronoUnit) unit;
            switch (f) {
                case NANOS:
                    return nanosUntil(end);
                case MICROS:
                    return nanosUntil(end) / 1000;
                case MILLIS:
                    return Instant$$ExternalSyntheticBackport6.m675m(end.toEpochMilli(), toEpochMilli());
                case SECONDS:
                    return secondsUntil(end);
                case MINUTES:
                    return secondsUntil(end) / 60;
                case HOURS:
                    return secondsUntil(end) / 3600;
                case HALF_DAYS:
                    return secondsUntil(end) / 43200;
                case DAYS:
                    return secondsUntil(end) / 86400;
                default:
                    throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
            }
        }
        return unit.between(this, end);
    }

    private long nanosUntil(Instant end) {
        long secsDiff = Instant$$ExternalSyntheticBackport6.m675m(end.seconds, this.seconds);
        long totalNanos = Duration$$ExternalSyntheticBackport1.m656m(secsDiff, 1000000000L);
        return Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(totalNanos, end.nanos - this.nanos);
    }

    private long secondsUntil(Instant end) {
        long secsDiff = Instant$$ExternalSyntheticBackport6.m675m(end.seconds, this.seconds);
        long nanosDiff = end.nanos - this.nanos;
        if (secsDiff > 0 && nanosDiff < 0) {
            return secsDiff - 1;
        }
        if (secsDiff < 0 && nanosDiff > 0) {
            return secsDiff + 1;
        }
        return secsDiff;
    }

    public OffsetDateTime atOffset(ZoneOffset offset) {
        return OffsetDateTime.ofInstant(this, offset);
    }

    public ZonedDateTime atZone(ZoneId zone) {
        return ZonedDateTime.ofInstant(this, zone);
    }

    public long toEpochMilli() {
        long millis;
        long millis2;
        if (this.seconds < 0 && this.nanos > 0) {
            millis2 = Duration$$ExternalSyntheticBackport1.m656m(this.seconds + 1, 1000);
            long adjustment = (this.nanos / DurationKt.NANOS_IN_MILLIS) - 1000;
            return Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(millis2, adjustment);
        }
        long millis3 = this.seconds;
        millis = Duration$$ExternalSyntheticBackport1.m656m(millis3, 1000);
        return Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(millis, this.nanos / DurationKt.NANOS_IN_MILLIS);
    }

    @Override // java.lang.Comparable
    public int compareTo(Instant otherInstant) {
        int cmp = Long.compare(this.seconds, otherInstant.seconds);
        if (cmp != 0) {
            return cmp;
        }
        return this.nanos - otherInstant.nanos;
    }

    public boolean isAfter(Instant otherInstant) {
        return compareTo(otherInstant) > 0;
    }

    public boolean isBefore(Instant otherInstant) {
        return compareTo(otherInstant) < 0;
    }

    public boolean equals(Object otherInstant) {
        if (this == otherInstant) {
            return true;
        }
        if (!(otherInstant instanceof Instant)) {
            return false;
        }
        Instant other = (Instant) otherInstant;
        return this.seconds == other.seconds && this.nanos == other.nanos;
    }

    public int hashCode() {
        return ((int) (this.seconds ^ (this.seconds >>> 32))) + (this.nanos * 51);
    }

    public String toString() {
        return DateTimeFormatter.ISO_INSTANT.format(this);
    }

    private Object writeReplace() {
        return new Ser((byte) 2, this);
    }

    private void readObject(ObjectInputStream s) {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void writeExternal(DataOutput out) {
        out.writeLong(this.seconds);
        out.writeInt(this.nanos);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Instant readExternal(DataInput in) {
        long seconds = in.readLong();
        int nanos = in.readInt();
        return ofEpochSecond(seconds, nanos);
    }
}
