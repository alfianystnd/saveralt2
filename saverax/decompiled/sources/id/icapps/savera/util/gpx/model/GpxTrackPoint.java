package id.icapps.savera.util.gpx.model;

import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.GPSCoordinate;
import java.util.Date;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class GpxTrackPoint extends GPSCoordinate {
    private final int heartRate;
    private final Date time;

    public GpxTrackPoint(double longitude, double latitude, double altitude, Date time) {
        this(longitude, latitude, altitude, time, -1);
    }

    public GpxTrackPoint(double longitude, double latitude, double altitude, Date time, int heartRate) {
        super(longitude, latitude, altitude);
        this.time = time;
        this.heartRate = heartRate;
    }

    public Date getTime() {
        return this.time;
    }

    public int getHeartRate() {
        return this.heartRate;
    }

    @Override // id.icapps.savera.model.GPSCoordinate
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GpxTrackPoint) || !super.equals(o)) {
            return false;
        }
        GpxTrackPoint that = (GpxTrackPoint) o;
        return Objects.equals(this.time, that.time) && Objects.equals(Integer.valueOf(this.heartRate), Integer.valueOf(that.heartRate));
    }

    @Override // id.icapps.savera.model.GPSCoordinate
    public int hashCode() {
        return Objects.hash(Integer.valueOf(super.hashCode()), this.time, Integer.valueOf(this.heartRate));
    }

    @Override // id.icapps.savera.model.GPSCoordinate
    public String toString() {
        return "ts: " + this.time.getTime() + ", " + super.toString() + ", heartRate: " + this.heartRate;
    }

    public ActivityPoint toActivityPoint() {
        ActivityPoint activityPoint = new ActivityPoint();
        activityPoint.setTime(this.time);
        activityPoint.setLocation(this);
        activityPoint.setHeartRate(this.heartRate);
        return activityPoint;
    }

    /* loaded from: classes9.dex */
    public static class Builder {
        private double altitude;
        private int heartRate = -1;
        private double latitude;
        private double longitude;
        private Date time;

        public Builder withLongitude(double longitude) {
            this.longitude = longitude;
            return this;
        }

        public Builder withLatitude(double latitude) {
            this.latitude = latitude;
            return this;
        }

        public Builder withAltitude(double altitude) {
            this.altitude = altitude;
            return this;
        }

        public Builder withTime(Date time) {
            this.time = time;
            return this;
        }

        public Builder withHeartRate(int heartRate) {
            this.heartRate = heartRate;
            return this;
        }

        public GpxTrackPoint build() {
            return new GpxTrackPoint(this.longitude, this.latitude, this.altitude, this.time, this.heartRate);
        }
    }
}
