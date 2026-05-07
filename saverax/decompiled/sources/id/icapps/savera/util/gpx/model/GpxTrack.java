package id.icapps.savera.util.gpx.model;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class GpxTrack {
    private final String name;
    private final List<GpxTrackSegment> trackSegments;
    private final String type;

    public GpxTrack(String name, String type, List<GpxTrackSegment> trackSegments) {
        this.name = name;
        this.type = type;
        this.trackSegments = trackSegments;
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public List<GpxTrackSegment> getTrackSegments() {
        return this.trackSegments;
    }

    public boolean isEmpty() {
        for (GpxTrackSegment trackSegment : this.trackSegments) {
            if (!trackSegment.getTrackPoints().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /* loaded from: classes9.dex */
    public static class Builder {
        private String name;
        private final List<GpxTrackSegment> trackSegments = new ArrayList();
        private String type;

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withType(String type) {
            this.type = type;
            return this;
        }

        public Builder withTrackSegment(GpxTrackSegment trackSegment) {
            this.trackSegments.add(trackSegment);
            return this;
        }

        public GpxTrack build() {
            return new GpxTrack(this.name, this.type, this.trackSegments);
        }
    }
}
