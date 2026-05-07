package p010j$.time;

import ch.qos.logback.core.CoreConstants;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import p010j$.time.chrono.ChronoLocalDate;
import p010j$.time.chrono.ChronoPeriod;
import p010j$.time.chrono.Chronology;
import p010j$.time.chrono.IsoChronology;
import p010j$.time.format.DateTimeParseException;
import p010j$.time.temporal.ChronoUnit;
import p010j$.time.temporal.Temporal;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalAmount;
import p010j$.time.temporal.TemporalQueries;
import p010j$.time.temporal.TemporalUnit;
import p010j$.time.temporal.UnsupportedTemporalTypeException;
import p010j$.util.Objects;

/* loaded from: classes18.dex */
public final class Period implements ChronoPeriod, Serializable {
    private static final List<TemporalUnit> SUPPORTED_UNITS;
    private static final long serialVersionUID = -3587258372562876L;
    private final int days;
    private final int months;
    private final int years;
    public static final Period ZERO = new Period(0, 0, 0);
    private static final Pattern PATTERN = Pattern.compile("([-+]?)P(?:([-+]?[0-9]+)Y)?(?:([-+]?[0-9]+)M)?(?:([-+]?[0-9]+)W)?(?:([-+]?[0-9]+)D)?", 2);

    static {
        List<TemporalUnit> m667m;
        m667m = Duration$DurationUnits$$ExternalSyntheticBackport0.m667m(new Object[]{ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.DAYS});
        SUPPORTED_UNITS = m667m;
    }

    public static Period ofYears(int years) {
        return create(years, 0, 0);
    }

    public static Period ofMonths(int months) {
        return create(0, months, 0);
    }

    public static Period ofWeeks(int weeks) {
        return create(0, 0, Period$$ExternalSyntheticBackport0.m716m(weeks, 7));
    }

    public static Period ofDays(int days) {
        return create(0, 0, days);
    }

    /* renamed from: of */
    public static Period m715of(int years, int months, int days) {
        return create(years, months, days);
    }

    public static Period from(TemporalAmount amount) {
        if (amount instanceof Period) {
            return (Period) amount;
        }
        if ((amount instanceof ChronoPeriod) && !IsoChronology.INSTANCE.equals(((ChronoPeriod) amount).getChronology())) {
            throw new DateTimeException("Period requires ISO chronology: " + amount);
        }
        Objects.requireNonNull(amount, "amount");
        int years = 0;
        int months = 0;
        int days = 0;
        for (TemporalUnit unit : amount.getUnits()) {
            long unitAmount = amount.get(unit);
            if (unit == ChronoUnit.YEARS) {
                years = LocalDate$$ExternalSyntheticBackport5.m685m(unitAmount);
            } else if (unit == ChronoUnit.MONTHS) {
                months = LocalDate$$ExternalSyntheticBackport5.m685m(unitAmount);
            } else if (unit == ChronoUnit.DAYS) {
                days = LocalDate$$ExternalSyntheticBackport5.m685m(unitAmount);
            } else {
                throw new DateTimeException("Unit must be Years, Months or Days, but was " + unit);
            }
        }
        return create(years, months, days);
    }

    public static Period parse(CharSequence text) {
        int i;
        Objects.requireNonNull(text, "text");
        Matcher matcher = PATTERN.matcher(text);
        if (matcher.matches()) {
            int negate = charMatch(text, matcher.start(1), matcher.end(1), CoreConstants.DASH_CHAR) ? -1 : 1;
            int yearStart = matcher.start(2);
            int yearEnd = matcher.end(2);
            int monthStart = matcher.start(3);
            int monthEnd = matcher.end(3);
            int weekStart = matcher.start(4);
            int weekEnd = matcher.end(4);
            int dayStart = matcher.start(5);
            int dayEnd = matcher.end(5);
            if (yearStart >= 0 || monthStart >= 0 || weekStart >= 0 || dayStart >= 0) {
                try {
                    int years = parseNumber(text, yearStart, yearEnd, negate);
                    int months = parseNumber(text, monthStart, monthEnd, negate);
                    int weeks = parseNumber(text, weekStart, weekEnd, negate);
                    int days = parseNumber(text, dayStart, dayEnd, negate);
                    try {
                        return create(years, months, Period$$ExternalSyntheticBackport3.m719m(days, Period$$ExternalSyntheticBackport0.m716m(weeks, 7)));
                    } catch (NumberFormatException e) {
                        ex = e;
                        throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0, ex);
                    }
                } catch (NumberFormatException e2) {
                    ex = e2;
                }
            } else {
                i = 0;
            }
        } else {
            i = 0;
        }
        throw new DateTimeParseException("Text cannot be parsed to a Period", text, i);
    }

    private static boolean charMatch(CharSequence text, int start, int end, char c) {
        return start >= 0 && end == start + 1 && text.charAt(start) == c;
    }

    private static int parseNumber(CharSequence text, int start, int end, int negate) {
        int val;
        if (start < 0 || end < 0) {
            return 0;
        }
        if (text.charAt(start) == '+') {
            start++;
        }
        val = Integer.parseInt(text.subSequence(start, end).toString(), 10);
        try {
            return Period$$ExternalSyntheticBackport0.m716m(val, negate);
        } catch (ArithmeticException ex) {
            throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0, ex);
        }
    }

    public static Period between(LocalDate startDateInclusive, LocalDate endDateExclusive) {
        return startDateInclusive.until((ChronoLocalDate) endDateExclusive);
    }

    private static Period create(int years, int months, int days) {
        if ((years | months | days) == 0) {
            return ZERO;
        }
        return new Period(years, months, days);
    }

    private Period(int years, int months, int days) {
        this.years = years;
        this.months = months;
        this.days = days;
    }

    @Override // p010j$.time.chrono.ChronoPeriod, p010j$.time.temporal.TemporalAmount
    public long get(TemporalUnit unit) {
        if (unit == ChronoUnit.YEARS) {
            return getYears();
        }
        if (unit == ChronoUnit.MONTHS) {
            return getMonths();
        }
        if (unit == ChronoUnit.DAYS) {
            return getDays();
        }
        throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
    }

    @Override // p010j$.time.chrono.ChronoPeriod, p010j$.time.temporal.TemporalAmount
    public List<TemporalUnit> getUnits() {
        return SUPPORTED_UNITS;
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public IsoChronology getChronology() {
        return IsoChronology.INSTANCE;
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public boolean isZero() {
        return this == ZERO;
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public boolean isNegative() {
        return this.years < 0 || this.months < 0 || this.days < 0;
    }

    public int getYears() {
        return this.years;
    }

    public int getMonths() {
        return this.months;
    }

    public int getDays() {
        return this.days;
    }

    public Period withYears(int years) {
        if (years == this.years) {
            return this;
        }
        return create(years, this.months, this.days);
    }

    public Period withMonths(int months) {
        if (months == this.months) {
            return this;
        }
        return create(this.years, months, this.days);
    }

    public Period withDays(int days) {
        if (days == this.days) {
            return this;
        }
        return create(this.years, this.months, days);
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public Period plus(TemporalAmount amountToAdd) {
        Period isoAmount = from(amountToAdd);
        return create(Period$$ExternalSyntheticBackport3.m719m(this.years, isoAmount.years), Period$$ExternalSyntheticBackport3.m719m(this.months, isoAmount.months), Period$$ExternalSyntheticBackport3.m719m(this.days, isoAmount.days));
    }

    public Period plusYears(long yearsToAdd) {
        if (yearsToAdd == 0) {
            return this;
        }
        return create(LocalDate$$ExternalSyntheticBackport5.m685m(Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(this.years, yearsToAdd)), this.months, this.days);
    }

    public Period plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0) {
            return this;
        }
        return create(this.years, LocalDate$$ExternalSyntheticBackport5.m685m(Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(this.months, monthsToAdd)), this.days);
    }

    public Period plusDays(long daysToAdd) {
        if (daysToAdd == 0) {
            return this;
        }
        return create(this.years, this.months, LocalDate$$ExternalSyntheticBackport5.m685m(Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(this.days, daysToAdd)));
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public Period minus(TemporalAmount amountToSubtract) {
        Period isoAmount = from(amountToSubtract);
        return create(Period$$ExternalSyntheticBackport1.m717m(this.years, isoAmount.years), Period$$ExternalSyntheticBackport1.m717m(this.months, isoAmount.months), Period$$ExternalSyntheticBackport1.m717m(this.days, isoAmount.days));
    }

    public Period minusYears(long yearsToSubtract) {
        return yearsToSubtract == Long.MIN_VALUE ? plusYears(Long.MAX_VALUE).plusYears(1L) : plusYears(-yearsToSubtract);
    }

    public Period minusMonths(long monthsToSubtract) {
        return monthsToSubtract == Long.MIN_VALUE ? plusMonths(Long.MAX_VALUE).plusMonths(1L) : plusMonths(-monthsToSubtract);
    }

    public Period minusDays(long daysToSubtract) {
        return daysToSubtract == Long.MIN_VALUE ? plusDays(Long.MAX_VALUE).plusDays(1L) : plusDays(-daysToSubtract);
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public Period multipliedBy(int scalar) {
        if (this == ZERO || scalar == 1) {
            return this;
        }
        return create(Period$$ExternalSyntheticBackport0.m716m(this.years, scalar), Period$$ExternalSyntheticBackport0.m716m(this.months, scalar), Period$$ExternalSyntheticBackport0.m716m(this.days, scalar));
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public Period negated() {
        return multipliedBy(-1);
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public Period normalized() {
        long totalMonths = toTotalMonths();
        long splitYears = totalMonths / 12;
        int splitMonths = (int) (totalMonths % 12);
        if (splitYears == this.years && splitMonths == this.months) {
            return this;
        }
        return create(LocalDate$$ExternalSyntheticBackport5.m685m(splitYears), splitMonths, this.days);
    }

    public long toTotalMonths() {
        return (this.years * 12) + this.months;
    }

    @Override // p010j$.time.chrono.ChronoPeriod, p010j$.time.temporal.TemporalAmount
    public Temporal addTo(Temporal temporal) {
        validateChrono(temporal);
        if (this.months == 0) {
            if (this.years != 0) {
                temporal = temporal.plus(this.years, ChronoUnit.YEARS);
            }
        } else {
            long totalMonths = toTotalMonths();
            if (totalMonths != 0) {
                temporal = temporal.plus(totalMonths, ChronoUnit.MONTHS);
            }
        }
        if (this.days != 0) {
            return temporal.plus(this.days, ChronoUnit.DAYS);
        }
        return temporal;
    }

    @Override // p010j$.time.chrono.ChronoPeriod, p010j$.time.temporal.TemporalAmount
    public Temporal subtractFrom(Temporal temporal) {
        validateChrono(temporal);
        if (this.months == 0) {
            if (this.years != 0) {
                temporal = temporal.minus(this.years, ChronoUnit.YEARS);
            }
        } else {
            long totalMonths = toTotalMonths();
            if (totalMonths != 0) {
                temporal = temporal.minus(totalMonths, ChronoUnit.MONTHS);
            }
        }
        if (this.days != 0) {
            return temporal.minus(this.days, ChronoUnit.DAYS);
        }
        return temporal;
    }

    private void validateChrono(TemporalAccessor temporal) {
        Objects.requireNonNull(temporal, "temporal");
        Chronology temporalChrono = (Chronology) temporal.query(TemporalQueries.chronology());
        if (temporalChrono != null && !IsoChronology.INSTANCE.equals(temporalChrono)) {
            throw new DateTimeException("Chronology mismatch, expected: ISO, actual: " + temporalChrono.getId());
        }
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Period)) {
            return false;
        }
        Period other = (Period) obj;
        return this.years == other.years && this.months == other.months && this.days == other.days;
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public int hashCode() {
        return this.years + Integer.rotateLeft(this.months, 8) + Integer.rotateLeft(this.days, 16);
    }

    @Override // p010j$.time.chrono.ChronoPeriod
    public String toString() {
        if (this == ZERO) {
            return "P0D";
        }
        StringBuilder buf = new StringBuilder();
        buf.append('P');
        if (this.years != 0) {
            buf.append(this.years).append('Y');
        }
        if (this.months != 0) {
            buf.append(this.months).append('M');
        }
        if (this.days != 0) {
            buf.append(this.days).append('D');
        }
        return buf.toString();
    }

    private Object writeReplace() {
        return new Ser((byte) 14, this);
    }

    private void readObject(ObjectInputStream s) {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void writeExternal(DataOutput out) {
        out.writeInt(this.years);
        out.writeInt(this.months);
        out.writeInt(this.days);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Period readExternal(DataInput in) {
        int years = in.readInt();
        int months = in.readInt();
        int days = in.readInt();
        return m715of(years, months, days);
    }
}
