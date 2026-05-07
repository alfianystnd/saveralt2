package p010j$.time.chrono;

import id.icapps.savera.devices.miband.MiBandConst;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import p010j$.time.Clock;
import p010j$.time.Clock$OffsetClock$$ExternalSyntheticBackport0;
import p010j$.time.DateTimeException;
import p010j$.time.DesugarLocalDate$$ExternalSyntheticBackport0;
import p010j$.time.Duration$$ExternalSyntheticBackport1;
import p010j$.time.Duration$DurationUnits$$ExternalSyntheticBackport0;
import p010j$.time.Instant;
import p010j$.time.Instant$$ExternalSyntheticBackport6;
import p010j$.time.LocalDate;
import p010j$.time.LocalDateTime;
import p010j$.time.Month;
import p010j$.time.Period;
import p010j$.time.Year;
import p010j$.time.ZoneId;
import p010j$.time.ZoneOffset;
import p010j$.time.ZonedDateTime;
import p010j$.time.format.ResolverStyle;
import p010j$.time.temporal.ChronoField;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.ValueRange;
import p010j$.util.Objects;

/* loaded from: classes18.dex */
public final class IsoChronology extends AbstractChronology implements Serializable {
    private static final long DAYS_0000_TO_1970 = 719528;
    public static final IsoChronology INSTANCE = new IsoChronology();
    private static final long serialVersionUID = -1440403870442975015L;

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public /* bridge */ /* synthetic */ ChronoLocalDate resolveDate(Map map, ResolverStyle resolverStyle) {
        return resolveDate((Map<TemporalField, Long>) map, resolverStyle);
    }

    @Override // p010j$.time.chrono.AbstractChronology
    /* bridge */ /* synthetic */ ChronoLocalDate resolveYMD(Map map, ResolverStyle resolverStyle) {
        return resolveYMD((Map<TemporalField, Long>) map, resolverStyle);
    }

    @Override // p010j$.time.chrono.AbstractChronology
    /* bridge */ /* synthetic */ ChronoLocalDate resolveYearOfEra(Map map, ResolverStyle resolverStyle) {
        return resolveYearOfEra((Map<TemporalField, Long>) map, resolverStyle);
    }

    private IsoChronology() {
    }

    @Override // p010j$.time.chrono.Chronology
    public String getId() {
        return "ISO";
    }

    @Override // p010j$.time.chrono.Chronology
    public String getCalendarType() {
        return "iso8601";
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate date(Era era, int yearOfEra, int month, int dayOfMonth) {
        return date(prolepticYear(era, yearOfEra), month, dayOfMonth);
    }

    @Override // p010j$.time.chrono.Chronology
    public LocalDate date(int prolepticYear, int month, int dayOfMonth) {
        return LocalDate.m678of(prolepticYear, month, dayOfMonth);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate dateYearDay(Era era, int yearOfEra, int dayOfYear) {
        return dateYearDay(prolepticYear(era, yearOfEra), dayOfYear);
    }

    @Override // p010j$.time.chrono.Chronology
    public LocalDate dateYearDay(int prolepticYear, int dayOfYear) {
        return LocalDate.ofYearDay(prolepticYear, dayOfYear);
    }

    @Override // p010j$.time.chrono.Chronology
    public LocalDate dateEpochDay(long epochDay) {
        return LocalDate.ofEpochDay(epochDay);
    }

    @Override // p010j$.time.chrono.Chronology
    public LocalDate date(TemporalAccessor temporal) {
        return LocalDate.from(temporal);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public long epochSecond(int prolepticYear, int month, int dayOfMonth, int hour, int minute, int second, ZoneOffset zoneOffset) {
        ChronoField.YEAR.checkValidValue(prolepticYear);
        ChronoField.MONTH_OF_YEAR.checkValidValue(month);
        ChronoField.DAY_OF_MONTH.checkValidValue(dayOfMonth);
        ChronoField.HOUR_OF_DAY.checkValidValue(hour);
        ChronoField.MINUTE_OF_HOUR.checkValidValue(minute);
        ChronoField.SECOND_OF_MINUTE.checkValidValue(second);
        Objects.requireNonNull(zoneOffset, "zoneOffset");
        if (dayOfMonth > 28) {
            int dom = numberOfDaysOfMonth(prolepticYear, month);
            if (dayOfMonth > dom) {
                if (dayOfMonth == 29) {
                    throw new DateTimeException("Invalid date 'February 29' as '" + prolepticYear + "' is not a leap year");
                }
                throw new DateTimeException("Invalid date '" + Month.m706of(month).name() + StringUtils.SPACE + dayOfMonth + "'");
            }
        }
        long totalDays = 0 + (prolepticYear * 365);
        long totalDays2 = (prolepticYear >= 0 ? totalDays + (((prolepticYear + 3) / 4) - ((prolepticYear + 99) / 100)) + ((prolepticYear + 399) / 400) : totalDays - (((prolepticYear / (-4)) - (prolepticYear / (-100))) + (prolepticYear / (-400)))) + (((month * 367) - 362) / 12) + (dayOfMonth - 1);
        if (month > 2) {
            totalDays2--;
            if (!INSTANCE.isLeapYear(prolepticYear)) {
                totalDays2--;
            }
        }
        int timeinSec = (((hour * 60) + minute) * 60) + second;
        return Clock$OffsetClock$$ExternalSyntheticBackport0.m648m(Duration$$ExternalSyntheticBackport1.m656m(totalDays2 - DAYS_0000_TO_1970, 86400L), timeinSec - zoneOffset.getTotalSeconds());
    }

    private int numberOfDaysOfMonth(int year, int month) {
        switch (month) {
            case 2:
                return INSTANCE.isLeapYear((long) year) ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDateTime localDateTime(TemporalAccessor temporal) {
        return LocalDateTime.from(temporal);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ZonedDateTime zonedDateTime(TemporalAccessor temporal) {
        return ZonedDateTime.from(temporal);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public ZonedDateTime zonedDateTime(Instant instant, ZoneId zone) {
        return ZonedDateTime.ofInstant(instant, zone);
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate dateNow() {
        return dateNow(Clock.systemDefaultZone());
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate dateNow(ZoneId zone) {
        return dateNow(Clock.system(zone));
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate dateNow(Clock clock) {
        Objects.requireNonNull(clock, MiBandConst.PREF_MI2_DISPLAY_ITEM_CLOCK);
        return date((TemporalAccessor) LocalDate.now(clock));
    }

    @Override // p010j$.time.chrono.Chronology
    public boolean isLeapYear(long prolepticYear) {
        return (3 & prolepticYear) == 0 && (prolepticYear % 100 != 0 || prolepticYear % 400 == 0);
    }

    @Override // p010j$.time.chrono.Chronology
    public int prolepticYear(Era era, int yearOfEra) {
        if (era instanceof IsoEra) {
            return era == IsoEra.CE ? yearOfEra : 1 - yearOfEra;
        }
        throw new ClassCastException("Era must be IsoEra");
    }

    @Override // p010j$.time.chrono.Chronology
    public IsoEra eraOf(int eraValue) {
        return IsoEra.m760of(eraValue);
    }

    @Override // p010j$.time.chrono.Chronology
    public List<Era> eras() {
        return Duration$DurationUnits$$ExternalSyntheticBackport0.m667m(IsoEra.values());
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public LocalDate resolveDate(Map<TemporalField, Long> map, ResolverStyle resolverStyle) {
        return (LocalDate) super.resolveDate(map, resolverStyle);
    }

    @Override // p010j$.time.chrono.AbstractChronology
    void resolveProlepticMonth(Map<TemporalField, Long> map, ResolverStyle resolverStyle) {
        long m651m;
        Long pMonth = map.remove(ChronoField.PROLEPTIC_MONTH);
        if (pMonth != null) {
            if (resolverStyle != ResolverStyle.LENIENT) {
                ChronoField.PROLEPTIC_MONTH.checkValidValue(pMonth.longValue());
            }
            addFieldValue(map, ChronoField.MONTH_OF_YEAR, IsoChronology$$ExternalSyntheticBackport0.m758m(pMonth.longValue(), 12) + 1);
            ChronoField chronoField = ChronoField.YEAR;
            m651m = DesugarLocalDate$$ExternalSyntheticBackport0.m651m(pMonth.longValue(), 12);
            addFieldValue(map, chronoField, m651m);
        }
    }

    @Override // p010j$.time.chrono.AbstractChronology
    LocalDate resolveYearOfEra(Map<TemporalField, Long> map, ResolverStyle resolverStyle) {
        Long yoeLong = map.remove(ChronoField.YEAR_OF_ERA);
        if (yoeLong != null) {
            if (resolverStyle != ResolverStyle.LENIENT) {
                ChronoField.YEAR_OF_ERA.checkValidValue(yoeLong.longValue());
            }
            Long era = map.remove(ChronoField.ERA);
            if (era != null) {
                if (era.longValue() == 1) {
                    addFieldValue(map, ChronoField.YEAR, yoeLong.longValue());
                    return null;
                }
                if (era.longValue() == 0) {
                    addFieldValue(map, ChronoField.YEAR, Instant$$ExternalSyntheticBackport6.m675m(1L, yoeLong.longValue()));
                    return null;
                }
                throw new DateTimeException("Invalid value for era: " + era);
            }
            Long year = map.get(ChronoField.YEAR);
            if (resolverStyle == ResolverStyle.STRICT) {
                if (year != null) {
                    ChronoField chronoField = ChronoField.YEAR;
                    long longValue = year.longValue();
                    long longValue2 = yoeLong.longValue();
                    if (longValue <= 0) {
                        longValue2 = Instant$$ExternalSyntheticBackport6.m675m(1L, longValue2);
                    }
                    addFieldValue(map, chronoField, longValue2);
                    return null;
                }
                map.put(ChronoField.YEAR_OF_ERA, yoeLong);
                return null;
            }
            addFieldValue(map, ChronoField.YEAR, (year == null || year.longValue() > 0) ? yoeLong.longValue() : Instant$$ExternalSyntheticBackport6.m675m(1L, yoeLong.longValue()));
            return null;
        }
        if (map.containsKey(ChronoField.ERA)) {
            ChronoField.ERA.checkValidValue(map.get(ChronoField.ERA).longValue());
            return null;
        }
        return null;
    }

    @Override // p010j$.time.chrono.AbstractChronology
    LocalDate resolveYMD(Map<TemporalField, Long> map, ResolverStyle resolverStyle) {
        int y = ChronoField.YEAR.checkValidIntValue(map.remove(ChronoField.YEAR).longValue());
        if (resolverStyle == ResolverStyle.LENIENT) {
            long months = Instant$$ExternalSyntheticBackport6.m675m(map.remove(ChronoField.MONTH_OF_YEAR).longValue(), 1L);
            long days = Instant$$ExternalSyntheticBackport6.m675m(map.remove(ChronoField.DAY_OF_MONTH).longValue(), 1L);
            return LocalDate.m678of(y, 1, 1).plusMonths(months).plusDays(days);
        }
        int moy = ChronoField.MONTH_OF_YEAR.checkValidIntValue(map.remove(ChronoField.MONTH_OF_YEAR).longValue());
        int dom = ChronoField.DAY_OF_MONTH.checkValidIntValue(map.remove(ChronoField.DAY_OF_MONTH).longValue());
        if (resolverStyle == ResolverStyle.SMART) {
            if (moy == 4 || moy == 6 || moy == 9 || moy == 11) {
                dom = Math.min(dom, 30);
            } else if (moy == 2) {
                dom = Math.min(dom, Month.FEBRUARY.length(Year.isLeap(y)));
            }
        }
        return LocalDate.m678of(y, moy, dom);
    }

    @Override // p010j$.time.chrono.Chronology
    public ValueRange range(ChronoField field) {
        return field.range();
    }

    @Override // p010j$.time.chrono.AbstractChronology, p010j$.time.chrono.Chronology
    public Period period(int years, int months, int days) {
        return Period.m715of(years, months, days);
    }

    @Override // p010j$.time.chrono.AbstractChronology
    Object writeReplace() {
        return super.writeReplace();
    }

    private void readObject(ObjectInputStream s) {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }
}
