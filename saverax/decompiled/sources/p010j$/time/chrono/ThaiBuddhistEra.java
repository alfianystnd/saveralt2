package p010j$.time.chrono;

import java.util.Locale;
import p010j$.time.DateTimeException;
import p010j$.time.chrono.Era;
import p010j$.time.format.DateTimeFormatterBuilder;
import p010j$.time.format.TextStyle;
import p010j$.time.temporal.ChronoField;
import p010j$.time.temporal.Temporal;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.TemporalQuery;
import p010j$.time.temporal.ValueRange;

/* loaded from: classes18.dex */
public enum ThaiBuddhistEra implements Era {
    BEFORE_BE,
    BE;

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAdjuster
    public /* synthetic */ Temporal adjustInto(Temporal temporal) {
        Temporal with;
        with = temporal.with(ChronoField.ERA, getValue());
        return with;
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public /* synthetic */ int get(TemporalField temporalField) {
        return Era.CC.$default$get(this, temporalField);
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public /* synthetic */ long getLong(TemporalField temporalField) {
        return Era.CC.$default$getLong(this, temporalField);
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public /* synthetic */ boolean isSupported(TemporalField temporalField) {
        return Era.CC.$default$isSupported(this, temporalField);
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public /* synthetic */ Object query(TemporalQuery temporalQuery) {
        return Era.CC.$default$query(this, temporalQuery);
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public /* synthetic */ ValueRange range(TemporalField temporalField) {
        ValueRange $default$range;
        $default$range = TemporalAccessor.CC.$default$range(this, temporalField);
        return $default$range;
    }

    /* renamed from: of */
    public static ThaiBuddhistEra m767of(int thaiBuddhistEra) {
        switch (thaiBuddhistEra) {
            case 0:
                return BEFORE_BE;
            case 1:
                return BE;
            default:
                throw new DateTimeException("Invalid era: " + thaiBuddhistEra);
        }
    }

    @Override // p010j$.time.chrono.Era
    public int getValue() {
        return ordinal();
    }

    @Override // p010j$.time.chrono.Era
    public String getDisplayName(TextStyle style, Locale locale) {
        return new DateTimeFormatterBuilder().appendText(ChronoField.ERA, style).toFormatter(locale).withChronology(ThaiBuddhistChronology.INSTANCE).format(this == BE ? ThaiBuddhistDate.m766of(1, 1, 1) : ThaiBuddhistDate.m766of(0, 1, 1));
    }
}
