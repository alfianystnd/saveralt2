package id.icapps.savera.util.gpx.model;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class GpxTrackSegment {
    private final List<GpxTrackPoint> trackPoints;

    public GpxTrackSegment(List<GpxTrackPoint> trackPoints) {
        this.trackPoints = trackPoints;
    }

    public List<GpxTrackPoint> getTrackPoints() {
        return this.trackPoints;
    }

    /* loaded from: classes9.dex */
    public static class Builder {
        private final List<GpxTrackPoint> trackPoints = new ArrayList();

        public Builder withTrackPoint(GpxTrackPoint trackPoint) {
            this.trackPoints.add(trackPoint);
            return this;
        }

        public boolean isEmpty() {
            return this.trackPoints.isEmpty();
        }

        public GpxTrackSegment build() {
            return new GpxTrackSegment(this.trackPoints);
        }
    }
}
