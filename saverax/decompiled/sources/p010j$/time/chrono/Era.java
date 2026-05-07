package p010j$.time.chrono;

import java.util.Locale;
import p010j$.time.format.TextStyle;
import p010j$.time.temporal.ChronoField;
import p010j$.time.temporal.ChronoUnit;
import p010j$.time.temporal.Temporal;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalAdjuster;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.TemporalQueries;
import p010j$.time.temporal.TemporalQuery;
import p010j$.time.temporal.UnsupportedTemporalTypeException;
import p010j$.time.temporal.ValueRange;

/* loaded from: classes18.dex */
public interface Era extends TemporalAccessor, TemporalAdjuster {
    @Override // p010j$.time.temporal.TemporalAdjuster
    Temporal adjustInto(Temporal temporal);

    @Override // p010j$.time.temporal.TemporalAccessor
    int get(TemporalField temporalField);

    String getDisplayName(TextStyle textStyle, Locale locale);

    @Override // p010j$.time.temporal.TemporalAccessor
    long getLong(TemporalField temporalField);

    int getValue();

    @Override // p010j$.time.temporal.TemporalAccessor
    boolean isSupported(TemporalField temporalField);

    @Override // p010j$.time.temporal.TemporalAccessor
    <R> R query(TemporalQuery<R> temporalQuery);

    @Override // p010j$.time.temporal.TemporalAccessor
    ValueRange range(TemporalField temporalField);

    /* renamed from: j$.time.chrono.Era$-CC, reason: invalid class name */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static boolean $default$isSupported(Era _this, TemporalField field) {
            return field instanceof ChronoField ? field == ChronoField.ERA : field != null && field.isSupportedBy(_this);
        }

        public static int $default$get(Era _this, TemporalField field) {
            if (field == ChronoField.ERA) {
                return _this.getValue();
            }
            return TemporalAccessor.CC.$default$get(_this, field);
        }

        public static long $default$getLong(Era _this, TemporalField field) {
            if (field == ChronoField.ERA) {
                return _this.getValue();
            }
            if (field instanceof ChronoField) {
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
            }
            return field.getFrom(_this);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.time.temporal.TemporalQuery != java.time.temporal.TemporalQuery<R> */
        public static Object $default$query(Era _this, TemporalQuery temporalQuery) {
            if (temporalQuery == TemporalQueries.precision()) {
                return ChronoUnit.ERAS;
            }
            return TemporalAccessor.CC.$default$query(_this, temporalQuery);
        }
    }
}
