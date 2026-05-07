package net.e175.klaus.solarpositioning;

import p010j$.time.LocalDateTime;
import p010j$.time.ZoneId;
import p010j$.time.ZoneOffset;
import p010j$.time.ZonedDateTime;

/* loaded from: classes19.dex */
public final class JulianDate {
    private final double deltaT;
    private final double julianDate;

    public JulianDate(final ZonedDateTime date) {
        this(date, 0.0d);
    }

    public JulianDate(final double fromJulianDate, final double deltaT) {
        this.julianDate = fromJulianDate;
        this.deltaT = deltaT;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v1, types: [j$.time.LocalDateTime] */
    public JulianDate(final ZonedDateTime date, final double deltaT) {
        this.julianDate = calcJulianDate(createUtcDateTime(date).withZoneSameInstant2((ZoneId) ZoneOffset.UTC).toLocalDateTime2());
        this.deltaT = deltaT;
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [j$.time.ZonedDateTime] */
    static ZonedDateTime createUtcDateTime(final ZonedDateTime fromDateTime) {
        return fromDateTime.withZoneSameInstant2((ZoneId) ZoneOffset.UTC);
    }

    private double calcJulianDate(LocalDateTime localDateTime) {
        int y = localDateTime.getYear();
        int m = localDateTime.getMonthValue();
        if (m < 3) {
            y--;
            m += 12;
        }
        double d = localDateTime.getDayOfMonth() + ((localDateTime.getHour() + ((localDateTime.getMinute() + (localDateTime.getSecond() / 60.0d)) / 60.0d)) / 24.0d);
        double jd = ((Math.floor((y + 4716.0d) * 365.25d) + Math.floor((m + 1) * 30.6001d)) + d) - 1524.5d;
        double a = Math.floor(y / 100.0d);
        double b = jd > 2299160.0d ? (2.0d - a) + Math.floor(a / 4.0d) : 0.0d;
        return jd + b;
    }

    public double getJulianDate() {
        return this.julianDate;
    }

    public double getJulianEphemerisDay() {
        return this.julianDate + (this.deltaT / 86400.0d);
    }

    public double getJulianCentury() {
        return (this.julianDate - 2451545.0d) / 36525.0d;
    }

    public double getJulianEphemerisCentury() {
        return (getJulianEphemerisDay() - 2451545.0d) / 36525.0d;
    }

    public double getJulianEphemerisMillennium() {
        return getJulianEphemerisCentury() / 10.0d;
    }

    public String toString() {
        return String.format("%.5f", Double.valueOf(this.julianDate));
    }
}
