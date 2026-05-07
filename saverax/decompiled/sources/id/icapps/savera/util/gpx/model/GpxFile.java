package id.icapps.savera.util.gpx.model;

import id.icapps.savera.model.ActivityPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import p010j$.util.Collection;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Collectors;
import p010j$.util.stream.Stream;

/* loaded from: classes9.dex */
public class GpxFile {
    private final String author;
    private final String name;
    private final List<GpxTrack> tracks;
    private final List<GpxWaypoint> waypoints;

    public GpxFile(String name, String author, List<GpxTrack> tracks, List<GpxWaypoint> waypoints) {
        this.name = name;
        this.author = author;
        this.tracks = tracks;
        this.waypoints = waypoints;
    }

    public String getName() {
        return this.name;
    }

    public String getAuthor() {
        return this.author;
    }

    public List<GpxTrack> getTracks() {
        return this.tracks;
    }

    public List<GpxWaypoint> getWaypoints() {
        return this.waypoints;
    }

    public List<GpxTrackPoint> getPoints() {
        List<GpxTrackPoint> allPoints = new ArrayList<>();
        for (GpxTrack track : this.tracks) {
            for (GpxTrackSegment trackSegment : track.getTrackSegments()) {
                allPoints.addAll(trackSegment.getTrackPoints());
            }
        }
        return allPoints;
    }

    public List<ActivityPoint> getActivityPoints() {
        return (List) Collection.EL.stream(this.tracks).flatMap(new Function() { // from class: id.icapps.savera.util.gpx.model.GpxFile$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                Stream stream;
                stream = Collection.EL.stream(((GpxTrack) obj).getTrackSegments());
                return stream;
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).flatMap(new Function() { // from class: id.icapps.savera.util.gpx.model.GpxFile$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                Stream stream;
                stream = Collection.EL.stream(((GpxTrackSegment) obj).getTrackPoints());
                return stream;
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).map(new Function() { // from class: id.icapps.savera.util.gpx.model.GpxFile$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((GpxTrackPoint) obj).toActivityPoint();
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).collect(Collectors.toList());
    }

    /* loaded from: classes9.dex */
    public static class Builder {
        private String author;
        private String name;
        private List<GpxTrack> tracks = new ArrayList();
        private List<GpxWaypoint> waypoints = new ArrayList();

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withAuthor(String author) {
            this.author = author;
            return this;
        }

        public Builder withTrack(GpxTrack track) {
            this.tracks.add(track);
            return this;
        }

        public Builder withWaypoints(GpxWaypoint waypoint) {
            this.waypoints.add(waypoint);
            return this;
        }

        public GpxFile build() {
            return new GpxFile(this.name, this.author, this.tracks, this.waypoints);
        }
    }
}
