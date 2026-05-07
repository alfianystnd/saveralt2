package p010j$.time;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.MonthDay;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/* loaded from: classes18.dex */
public class TimeConversions {
    private TimeConversions() {
    }

    public static ZoneOffset convert(ZoneOffset zoneOffset) {
        if (zoneOffset == null) {
            return null;
        }
        return ZoneOffset.of(zoneOffset.getId());
    }

    public static ZoneOffset convert(ZoneOffset zoneOffset) {
        if (zoneOffset == null) {
            return null;
        }
        return ZoneOffset.m736of(zoneOffset.getId());
    }

    public static LocalDateTime convert(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), localDateTime.getHour(), localDateTime.getMinute(), localDateTime.getSecond(), localDateTime.getNano());
    }

    public static LocalDateTime convert(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return LocalDateTime.m691of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), localDateTime.getHour(), localDateTime.getMinute(), localDateTime.getSecond(), localDateTime.getNano());
    }

    public static Period convert(Period period) {
        if (period == null) {
            return null;
        }
        return Period.of(period.getYears(), period.getMonths(), period.getDays());
    }

    public static Period convert(Period period) {
        if (period == null) {
            return null;
        }
        return Period.m715of(period.getYears(), period.getMonths(), period.getDays());
    }

    public static LocalTime convert(LocalTime localTime) {
        if (localTime == null) {
            return null;
        }
        return LocalTime.ofNanoOfDay(localTime.toNanoOfDay());
    }

    public static LocalTime convert(LocalTime localTime) {
        if (localTime == null) {
            return null;
        }
        return LocalTime.ofNanoOfDay(localTime.toNanoOfDay());
    }

    public static ZonedDateTime convert(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) {
            return null;
        }
        return ZonedDateTime.of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(), zonedDateTime.getDayOfMonth(), zonedDateTime.getHour(), zonedDateTime.getMinute(), zonedDateTime.getSecond(), zonedDateTime.getNano(), convert(zonedDateTime.getZone()));
    }

    public static ZonedDateTime convert(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) {
            return null;
        }
        return ZonedDateTime.m737of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(), zonedDateTime.getDayOfMonth(), zonedDateTime.getHour(), zonedDateTime.getMinute(), zonedDateTime.getSecond(), zonedDateTime.getNano(), convert(zonedDateTime.getZone()));
    }

    public static ZoneId convert(ZoneId zoneId) {
        if (zoneId == null) {
            return null;
        }
        return ZoneId.of(zoneId.getId());
    }

    public static ZoneId convert(ZoneId zoneId) {
        if (zoneId == null) {
            return null;
        }
        return ZoneId.m731of(zoneId.getId());
    }

    public static MonthDay convert(MonthDay monthDay) {
        if (monthDay == null) {
            return null;
        }
        return MonthDay.of(monthDay.getMonthValue(), monthDay.getDayOfMonth());
    }

    public static MonthDay convert(MonthDay monthDay) {
        if (monthDay == null) {
            return null;
        }
        return MonthDay.m707of(monthDay.getMonthValue(), monthDay.getDayOfMonth());
    }

    public static Instant convert(Instant instant) {
        if (instant == null) {
            return null;
        }
        return Instant.ofEpochSecond(instant.getEpochSecond(), instant.getNano());
    }

    public static Instant convert(Instant instant) {
        if (instant == null) {
            return null;
        }
        return Instant.ofEpochSecond(instant.getEpochSecond(), instant.getNano());
    }

    public static LocalDate convert(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return LocalDate.of(localDate.getYear(), localDate.getMonthValue(), localDate.getDayOfMonth());
    }

    public static LocalDate convert(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return LocalDate.m678of(localDate.getYear(), localDate.getMonthValue(), localDate.getDayOfMonth());
    }

    public static Duration convert(Duration duration) {
        if (duration == null) {
            return null;
        }
        return Duration.ofSeconds(duration.getSeconds(), duration.getNano());
    }

    public static Duration convert(Duration duration) {
        if (duration == null) {
            return null;
        }
        return Duration.ofSeconds(duration.getSeconds(), duration.getNano());
    }
}
