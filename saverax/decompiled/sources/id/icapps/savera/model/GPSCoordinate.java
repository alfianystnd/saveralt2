package id.icapps.savera.model;

import android.location.Location;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;

/* loaded from: classes15.dex */
public class GPSCoordinate {
    public static final int GPS_DECIMAL_DEGREES_SCALE = 6;
    public static final double UNKNOWN_ALTITUDE = -20000.0d;
    private final double altitude;
    private final double latitude;
    private final double longitude;

    public GPSCoordinate(double longitude, double latitude, double altitude) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
    }

    public GPSCoordinate(double longitude, double latitude) {
        this(longitude, latitude, -20000.0d);
    }

    public double getLatitude() {
        return this.latitude;
    }

    public double getLongitude() {
        return this.longitude;
    }

    public double getAltitude() {
        return this.altitude;
    }

    public double getDistance(GPSCoordinate source) {
        Location end = new Location("end");
        end.setLatitude(getLatitude());
        end.setLongitude(getLongitude());
        Location start = new Location("start");
        start.setLatitude(source.getLatitude());
        start.setLongitude(source.getLongitude());
        return end.distanceTo(start);
    }

    public double getAltitudeDifference(GPSCoordinate source) {
        if (getAltitude() == -20000.0d || source.getAltitude() == -20000.0d) {
            return 0.0d;
        }
        return getAltitude() - source.getAltitude();
    }

    public double getAscent(GPSCoordinate source) {
        return Math.max(0.0d, getAltitudeDifference(source));
    }

    public double getDescent(GPSCoordinate source) {
        return Math.max(0.0d, -getAltitudeDifference(source));
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        GPSCoordinate that = (GPSCoordinate) o;
        return Double.compare(that.getLatitude(), getLatitude()) == 0 && Double.compare(that.getLongitude(), getLongitude()) == 0 && Double.compare(that.getAltitude(), getAltitude()) == 0;
    }

    public int hashCode() {
        long temp = Double.doubleToLongBits(getLatitude());
        int result = (int) ((temp >>> 32) ^ temp);
        long temp2 = Double.doubleToLongBits(getLongitude());
        int result2 = (result * 31) + ((int) ((temp2 >>> 32) ^ temp2));
        long temp3 = Double.doubleToLongBits(getAltitude());
        return (result2 * 31) + ((int) ((temp3 >>> 32) ^ temp3));
    }

    private String formatLocation(double value) {
        return new BigDecimal(value).setScale(8, RoundingMode.HALF_UP).toPlainString();
    }

    public String toString() {
        return "lon: " + formatLocation(this.longitude) + ", lat: " + formatLocation(this.latitude) + ", alt: " + formatLocation(this.altitude) + "m";
    }

    /* loaded from: classes15.dex */
    public static class compareLatitude implements Comparator<GPSCoordinate> {
        @Override // java.util.Comparator
        public int compare(GPSCoordinate trkPt1, GPSCoordinate trkPt2) {
            return Double.compare(trkPt1.getLatitude(), trkPt2.getLatitude());
        }
    }

    /* loaded from: classes15.dex */
    public static class compareLongitude implements Comparator<GPSCoordinate> {
        @Override // java.util.Comparator
        public int compare(GPSCoordinate trkPt1, GPSCoordinate trkPt2) {
            return Double.compare(trkPt1.getLongitude(), trkPt2.getLongitude());
        }
    }

    /* loaded from: classes15.dex */
    public static class compareElevation implements Comparator<GPSCoordinate> {
        @Override // java.util.Comparator
        public int compare(GPSCoordinate trkPt1, GPSCoordinate trkPt2) {
            return Double.compare(trkPt1.getAltitude(), trkPt2.getAltitude());
        }
    }
}
