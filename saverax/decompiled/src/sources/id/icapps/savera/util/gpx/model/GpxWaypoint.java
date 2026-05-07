package id.icapps.savera.util.gpx.model;

import id.icapps.savera.model.GPSCoordinate;

/* loaded from: classes9.dex */
public class GpxWaypoint extends GPSCoordinate {
    private final String name;

    public GpxWaypoint(double longitude, double latitude, double altitude, String name) {
        super(longitude, latitude, altitude);
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    /* loaded from: classes9.dex */
    public static class Builder {
        private double altitude;
        private double latitude;
        private double longitude;
        private String name;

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

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public GpxWaypoint build() {
            return new GpxWaypoint(this.longitude, this.latitude, this.altitude, this.name);
        }
    }
}
