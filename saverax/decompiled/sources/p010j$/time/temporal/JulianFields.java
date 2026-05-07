package p010j$.time.temporal;

import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import p010j$.time.DateTimeException;
import p010j$.time.Instant$$ExternalSyntheticBackport6;
import p010j$.time.chrono.ChronoLocalDate;
import p010j$.time.chrono.Chronology;
import p010j$.time.format.ResolverStyle;
import p010j$.time.temporal.TemporalField;

/* loaded from: classes18.dex */
public final class JulianFields {
    private static final long JULIAN_DAY_OFFSET = 2440588;
    public static final TemporalField JULIAN_DAY = Field.JULIAN_DAY;
    public static final TemporalField MODIFIED_JULIAN_DAY = Field.MODIFIED_JULIAN_DAY;
    public static final TemporalField RATA_DIE = Field.RATA_DIE;

    private JulianFields() {
        throw new AssertionError("Not instantiable");
    }

    /* loaded from: classes18.dex */
    private enum Field implements TemporalField {
        JULIAN_DAY("JulianDay", ChronoUnit.DAYS, ChronoUnit.FOREVER, JulianFields.JULIAN_DAY_OFFSET),
        MODIFIED_JULIAN_DAY("ModifiedJulianDay", ChronoUnit.DAYS, ChronoUnit.FOREVER, 40587),
        RATA_DIE("RataDie", ChronoUnit.DAYS, ChronoUnit.FOREVER, 719163);

        private static final long serialVersionUID = -7501623920830201812L;
        private final transient TemporalUnit baseUnit;
        private final transient String name;
        private final transient long offset;
        private final transient ValueRange range;
        private final transient TemporalUnit rangeUnit;

        @Override // p010j$.time.temporal.TemporalField
        public /* synthetic */ String getDisplayName(Locale locale) {
            return TemporalField.CC.$default$getDisplayName(this, locale);
        }

        @Override // p010j$.time.temporal.TemporalField
        public /* bridge */ /* synthetic */ TemporalAccessor resolve(Map map, TemporalAccessor temporalAccessor, ResolverStyle resolverStyle) {
            return resolve((Map<TemporalField, Long>) map, temporalAccessor, resolverStyle);
        }

        Field(String name, TemporalUnit baseUnit, TemporalUnit rangeUnit, long offset) {
            this.name = name;
            this.baseUnit = baseUnit;
            this.rangeUnit = rangeUnit;
            this.range = ValueRange.m773of((-365243219162L) + offset, 365241780471L + offset);
            this.offset = offset;
        }

        @Override // p010j$.time.temporal.TemporalField
        public TemporalUnit getBaseUnit() {
            return this.baseUnit;
        }

        @Override // p010j$.time.temporal.TemporalField
        public TemporalUnit getRangeUnit() {
            return this.rangeUnit;
        }

        @Override // p010j$.time.temporal.TemporalField
        public boolean isDateBased() {
            return true;
        }

        @Override // p010j$.time.temporal.TemporalField
        public boolean isTimeBased() {
            return false;
        }

        @Override // p010j$.time.temporal.TemporalField
        public ValueRange range() {
            return this.range;
        }

        @Override // p010j$.time.temporal.TemporalField
        public boolean isSupportedBy(TemporalAccessor temporal) {
            return temporal.isSupported(ChronoField.EPOCH_DAY);
        }

        @Override // p010j$.time.temporal.TemporalField
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            if (!isSupportedBy(temporal)) {
                throw new DateTimeException("Unsupported field: " + this);
            }
            return range();
        }

        @Override // p010j$.time.temporal.TemporalField
        public long getFrom(TemporalAccessor temporal) {
            return temporal.getLong(ChronoField.EPOCH_DAY) + this.offset;
        }

        @Override // p010j$.time.temporal.TemporalField
        public <R extends Temporal> R adjustInto(R r, long j) {
            if (!range().isValidValue(j)) {
                throw new DateTimeException("Invalid value: " + this.name + StringUtils.SPACE + j);
            }
            return (R) r.with(ChronoField.EPOCH_DAY, Instant$$ExternalSyntheticBackport6.m675m(j, this.offset));
        }

        @Override // p010j$.time.temporal.TemporalField
        public ChronoLocalDate resolve(Map<TemporalField, Long> map, TemporalAccessor partialTemporal, ResolverStyle resolverStyle) {
            long value = map.remove(this).longValue();
            Chronology chrono = Chronology.CC.from(partialTemporal);
            if (resolverStyle == ResolverStyle.LENIENT) {
                return chrono.dateEpochDay(Instant$$ExternalSyntheticBackport6.m675m(value, this.offset));
            }
            range().checkValidValue(value, this);
            return chrono.dateEpochDay(value - this.offset);
        }

        @Override // java.lang.Enum, p010j$.time.temporal.TemporalField
        public String toString() {
            return this.name;
        }
    }
}
