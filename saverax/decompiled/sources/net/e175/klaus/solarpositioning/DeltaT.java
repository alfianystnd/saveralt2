package net.e175.klaus.solarpositioning;

import p010j$.time.LocalDate;

/* loaded from: classes19.dex */
public final class DeltaT {
    private DeltaT() {
    }

    public static double estimate(final LocalDate forDate) {
        double year = decimalYear(forDate);
        return estimate(year);
    }

    public static double estimate(final double year) {
        if (year < -500.0d) {
            double u = (year - 1820.0d) / 100.0d;
            return MathUtil.polynomial(u, -20.0d, 0.0d, 32.0d);
        }
        if (year < 500.0d) {
            double u2 = year / 100.0d;
            return MathUtil.polynomial(u2, 10583.6d, -1014.41d, 33.78311d, -5.952053d, -0.1798452d, 0.022174192d, 0.0090316521d);
        }
        if (year < 1600.0d) {
            double u3 = (year - 1000.0d) / 100.0d;
            return MathUtil.polynomial(u3, 1574.2d, -556.01d, 71.23472d, 0.319781d, -0.8503463d, -0.005050998d, 0.0083572073d);
        }
        if (year < 1700.0d) {
            double t = year - 1600.0d;
            return MathUtil.polynomial(t, 120.0d, -0.9808d, -0.01532d, 1.4027212792818068E-4d);
        }
        if (year < 1800.0d) {
            double t2 = year - 1700.0d;
            double deltaT = MathUtil.polynomial(t2, 8.83d, 0.1603d, -0.0059285d, 1.3336E-4d, -8.517887563884157E-7d);
            return deltaT;
        }
        if (year < 1860.0d) {
            double t3 = year - 1800.0d;
            return MathUtil.polynomial(t3, 13.72d, -0.332447d, 0.0068612d, 0.0041116d, -3.7436E-4d, 1.21272E-5d, -1.699E-7d, 8.75E-10d);
        }
        if (year < 1900.0d) {
            double t4 = year - 1860.0d;
            return MathUtil.polynomial(t4, 7.62d, 0.5737d, -0.251754d, 0.01680668d, -4.473624E-4d, 4.288642816094419E-6d);
        }
        if (year < 1920.0d) {
            double t5 = year - 1900.0d;
            double deltaT2 = MathUtil.polynomial(t5, -2.79d, 1.494119d, -0.0598939d, 0.0061966d, -1.97E-4d);
            return deltaT2;
        }
        if (year < 1941.0d) {
            double t6 = year - 1920.0d;
            return MathUtil.polynomial(t6, 21.2d, 0.84493d, -0.0761d, 0.0020936d);
        }
        if (year < 1961.0d) {
            double t7 = year - 1950.0d;
            return MathUtil.polynomial(t7, 29.07d, 0.407d, -0.004291845493562232d, 3.9261876717707107E-4d);
        }
        if (year < 1986.0d) {
            double t8 = year - 1975.0d;
            return MathUtil.polynomial(t8, 45.45d, 1.067d, -0.0038461538461538464d, -0.001392757660167131d);
        }
        if (year < 2005.0d) {
            double t9 = year - 2000.0d;
            return MathUtil.polynomial(t9, 63.86d, 0.3345d, -0.060374d, 0.0017275d, 6.51814E-4d, 2.373599E-5d);
        }
        if (year < 2015.0d) {
            double t10 = year - 2005.0d;
            return MathUtil.polynomial(t10, 64.69d, 0.293d);
        }
        if (year <= 3000.0d) {
            double t11 = year - 2015.0d;
            return MathUtil.polynomial(t11, 67.62d, 0.3645d, 0.0039755d);
        }
        throw new IllegalArgumentException("no estimates possible for this time");
    }

    private static double decimalYear(LocalDate forDate) {
        return forDate.getYear() + ((forDate.getMonthValue() - 0.5d) / 12.0d);
    }
}
