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
public enum HijrahEra implements Era {
    AH;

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

    /* renamed from: of */
    public static HijrahEra m757of(int hijrahEra) {
        if (hijrahEra == 1) {
            return AH;
        }
        throw new DateTimeException("Invalid era: " + hijrahEra);
    }

    @Override // p010j$.time.chrono.Era
    public int getValue() {
        return 1;
    }

    @Override // p010j$.time.chrono.Era, p010j$.time.temporal.TemporalAccessor
    public ValueRange range(TemporalField field) {
        ValueRange $default$range;
        if (field == ChronoField.ERA) {
            return ValueRange.m773of(1L, 1L);
        }
        $default$range = TemporalAccessor.CC.$default$range(this, field);
        return $default$range;
    }

    @Override // p010j$.time.chrono.Era
    public String getDisplayName(TextStyle style, Locale locale) {
        return new DateTimeFormatterBuilder().appendText(ChronoField.ERA, style).toFormatter(locale).withChronology(HijrahChronology.INSTANCE).format(HijrahDate.now());
    }
}
