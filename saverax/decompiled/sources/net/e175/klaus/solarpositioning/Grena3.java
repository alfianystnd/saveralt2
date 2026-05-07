package net.e175.klaus.solarpositioning;

import p010j$.time.ZoneId;
import p010j$.time.ZoneOffset;
import p010j$.time.ZonedDateTime;

/* loaded from: classes19.dex */
public final class Grena3 {
    private Grena3() {
    }

    public static AzimuthZenithAngle calculateSolarPosition(final ZonedDateTime date, final double latitude, final double longitude, final double deltaT) {
        return calculateSolarPosition(date, latitude, longitude, deltaT, Double.MIN_VALUE, Double.MIN_VALUE);
    }

    public static AzimuthZenithAngle calculateSolarPosition(final ZonedDateTime date, final double latitude, final double longitude, final double deltaT, final double pressure, final double temperature) {
        MathUtil.checkLatLonRange(latitude, longitude);
        double t = calcT(date);
        double tE = (1.1574E-5d * deltaT) + t;
        double omegaAtE = 0.0172019715d * tE;
        double lambda = ((0.01720279216d * tE) - 1.388803d) + (Math.sin(omegaAtE - 0.06172d) * 0.033366d) + (Math.sin((2.0d * omegaAtE) - 0.1163d) * 3.53E-4d);
        double epsilon = 0.4089567d - (6.19E-9d * tE);
        double sLambda = Math.sin(lambda);
        double cLambda = Math.cos(lambda);
        double sEpsilon = Math.sin(epsilon);
        double cEpsilon = Math.sqrt(1.0d - (sEpsilon * sEpsilon));
        double alpha = Math.atan2(sLambda * cEpsilon, cLambda);
        if (alpha < 0.0d) {
            alpha += 6.283185307179586d;
        }
        double delta = Math.asin(sLambda * sEpsilon);
        double H = ((((((6.300388099d * t) + 1.7528311d) + Math.toRadians(longitude)) - alpha) + 3.141592653589793d) % 6.283185307179586d) - 3.141592653589793d;
        if (H < -3.141592653589793d) {
            H += 6.283185307179586d;
        }
        double sPhi = Math.sin(Math.toRadians(latitude));
        double cPhi = Math.sqrt(1.0d - (sPhi * sPhi));
        double sDelta = Math.sin(delta);
        double cDelta = Math.sqrt(1.0d - (sDelta * sDelta));
        double sH = Math.sin(H);
        double cH = Math.cos(H);
        double sEpsilon0 = (sPhi * sDelta) + (cPhi * cDelta * cH);
        double eP = Math.asin(sEpsilon0) - (Math.sqrt(1.0d - (sEpsilon0 * sEpsilon0)) * 4.26E-5d);
        double gamma = Math.atan2(sH, (cH * sPhi) - ((sDelta * cPhi) / cDelta));
        double deltaRe = 0.0d;
        if (pressure > 0.0d && pressure < 3000.0d && temperature > -273.0d && temperature < 273.0d) {
            deltaRe = eP > 0.0d ? ((pressure / 1000.0d) * 0.08422d) / ((temperature + 273.0d) * Math.tan(eP + (0.003138d / (eP + 0.08919d)))) : 0.0d;
        }
        double z = (1.5707963267948966d - eP) - deltaRe;
        return new AzimuthZenithAngle(Math.toDegrees(gamma + 3.141592653589793d) % 360.0d, Math.toDegrees(z));
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [j$.time.ZonedDateTime] */
    private static double calcT(ZonedDateTime date) {
        ?? withZoneSameInstant2 = date.withZoneSameInstant2((ZoneId) ZoneOffset.UTC);
        int m = withZoneSameInstant2.getMonthValue();
        int y = withZoneSameInstant2.getYear();
        int d = withZoneSameInstant2.getDayOfMonth();
        double h = withZoneSameInstant2.getHour() + (withZoneSameInstant2.getMinute() / 60.0d) + (withZoneSameInstant2.getSecond() / 3600.0d);
        if (m <= 2) {
            m += 12;
            y--;
        }
        return ((((((int) ((y - 2000) * 365.25d)) + ((int) ((m + 1) * 30.6001d))) - ((int) (y * 0.01d))) + d) + (0.0416667d * h)) - 21958.0d;
    }
}
