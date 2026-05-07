package p010j$.time.chrono;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import p010j$.time.Clock;
import p010j$.time.Duration$DurationUnits$$ExternalSyntheticBackport0;
import p010j$.time.Instant;
import p010j$.time.LocalDate;
import p010j$.time.ZoneId;
import p010j$.time.format.ResolverStyle;
import p010j$.time.temporal.ChronoField;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.ValueRange;

/* loaded from: classes18.dex */
public final class ThaiBuddhistChronology extends AbstractChronology implements Serializable {
    private static final String FALLBACK_LANGUAGE = "en";
    private static final String TARGET_LANGUAGE = "th";
    static final int YEARS_DIFFERENCE = 543;
    private static final long serialVersionUID = 2775954514031616474L;
    public static final ThaiBuddhistChronology INSTANCE = new ThaiBuddhistChronology();
    private static final HashMap<String, String[]> ERA_NARROW_NAMES = new HashMap<>();
    private static final HashMap<String, String[]> ERA_SHORT_NAMES = new HashMap<>();
    private static final HashMap<String, String[]> ERA_FULL_NAMES = new HashMap<>();

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public /* bridge */ /* synthetic */ ChronoLocalDate resolveDate(Map map, ResolverStyle resolverStyle) {
        return resolveDate((Map<TemporalField, Long>) map, resolverStyle);
    }

    static {
        ERA_NARROW_NAMES.put(FALLBACK_LANGUAGE, new String[]{"BB", "BE"});
        ERA_NARROW_NAMES.put(TARGET_LANGUAGE, new String[]{"BB", "BE"});
        ERA_SHORT_NAMES.put(FALLBACK_LANGUAGE, new String[]{"B.B.", "B.E."});
        ERA_SHORT_NAMES.put(TARGET_LANGUAGE, new String[]{"พ.ศ.", "ปีก่อนคริสต์กาลที่"});
        ERA_FULL_NAMES.put(FALLBACK_LANGUAGE, new String[]{"Before Buddhist", "Budhhist Era"});
        ERA_FULL_NAMES.put(TARGET_LANGUAGE, new String[]{"พุทธศักราช", "ปีก่อนคริสต์กาลที่"});
    }

    private ThaiBuddhistChronology() {
    }

    @Override // p010j$.time.chrono.Chronology
    public String getId() {
        return "ThaiBuddhist";
    }

    @Override // p010j$.time.chrono.Chronology
    public String getCalendarType() {
        return "buddhist";
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate date(Era era, int yearOfEra, int month, int dayOfMonth) {
        return date(prolepticYear(era, yearOfEra), month, dayOfMonth);
    }

    @Override // p010j$.time.chrono.Chronology
    public ThaiBuddhistDate date(int prolepticYear, int month, int dayOfMonth) {
        return new ThaiBuddhistDate(LocalDate.m678of(prolepticYear - 543, month, dayOfMonth));
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateYearDay(Era era, int yearOfEra, int dayOfYear) {
        return dateYearDay(prolepticYear(era, yearOfEra), dayOfYear);
    }

    @Override // p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateYearDay(int prolepticYear, int dayOfYear) {
        return new ThaiBuddhistDate(LocalDate.ofYearDay(prolepticYear - 543, dayOfYear));
    }

    @Override // p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateEpochDay(long epochDay) {
        return new ThaiBuddhistDate(LocalDate.ofEpochDay(epochDay));
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateNow() {
        return dateNow(Clock.systemDefaultZone());
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateNow(ZoneId zone) {
        return dateNow(Clock.system(zone));
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate dateNow(Clock clock) {
        return date((TemporalAccessor) LocalDate.now(clock));
    }

    @Override // p010j$.time.chrono.Chronology
    public ThaiBuddhistDate date(TemporalAccessor temporal) {
        if (temporal instanceof ThaiBuddhistDate) {
            return (ThaiBuddhistDate) temporal;
        }
        return new ThaiBuddhistDate(LocalDate.from(temporal));
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ChronoLocalDateTime<ThaiBuddhistDate> localDateTime(TemporalAccessor temporal) {
        return super.localDateTime(temporal);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ChronoZonedDateTime<ThaiBuddhistDate> zonedDateTime(TemporalAccessor temporal) {
        return super.zonedDateTime(temporal);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ChronoZonedDateTime<ThaiBuddhistDate> zonedDateTime(Instant instant, ZoneId zone) {
        return super.zonedDateTime(instant, zone);
    }

    @Override // p010j$.time.chrono.Chronology
    public boolean isLeapYear(long prolepticYear) {
        return IsoChronology.INSTANCE.isLeapYear(prolepticYear - 543);
    }

    @Override // p010j$.time.chrono.Chronology
    public int prolepticYear(Era era, int yearOfEra) {
        if (era instanceof ThaiBuddhistEra) {
            return era == ThaiBuddhistEra.BE ? yearOfEra : 1 - yearOfEra;
        }
        throw new ClassCastException("Era must be BuddhistEra");
    }

    @Override // p010j$.time.chrono.Chronology
    public ThaiBuddhistEra eraOf(int eraValue) {
        return ThaiBuddhistEra.m767of(eraValue);
    }

    @Override // p010j$.time.chrono.Chronology
    public List<Era> eras() {
        return Duration$DurationUnits$$ExternalSyntheticBackport0.m667m(ThaiBuddhistEra.values());
    }

    @Override // p010j$.time.chrono.Chronology
    public ValueRange range(ChronoField field) {
        switch (field) {
            case PROLEPTIC_MONTH:
                ValueRange range = ChronoField.PROLEPTIC_MONTH.range();
                return ValueRange.m773of(range.getMinimum() + 6516, range.getMaximum() + 6516);
            case YEAR_OF_ERA:
                ValueRange range2 = ChronoField.YEAR.range();
                return ValueRange.m774of(1L, (-(range2.getMinimum() + 543)) + 1, range2.getMaximum() + 543);
            case YEAR:
                ValueRange range3 = ChronoField.YEAR.range();
                return ValueRange.m773of(range3.getMinimum() + 543, range3.getMaximum() + 543);
            default:
                return field.range();
        }
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ThaiBuddhistDate resolveDate(Map<TemporalField, Long> map, ResolverStyle resolverStyle) {
        return (ThaiBuddhistDate) super.resolveDate(map, resolverStyle);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // p010j$.time.chrono.AbstractChronology
    public Object writeReplace() {
        return super.writeReplace();
    }

    private void readObject(ObjectInputStream s) {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }
}
