package id.icapps.savera.service.devices.huami.zeppos.operations;

import android.location.Location;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.gpx.GpxParser;
import id.icapps.savera.util.gpx.model.GpxFile;
import id.icapps.savera.util.gpx.model.GpxTrackPoint;
import id.icapps.savera.util.gpx.model.GpxWaypoint;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ZeppOsGpxRouteFile {
    private static final double COORD_MULTIPLIER = 3000000.0d;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsGpxRouteFile.class);
    private final GpxFile gpxFile;
    private final long timestamp = System.currentTimeMillis() / 1000;
    private final byte[] xmlBytes;

    public ZeppOsGpxRouteFile(byte[] xmlBytes) {
        this.xmlBytes = xmlBytes;
        this.gpxFile = GpxParser.parseGpx(xmlBytes);
    }

    public boolean isValid() {
        return this.gpxFile != null;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public String getName() {
        if (this.gpxFile == null) {
            return "";
        }
        if (!StringUtils.isNullOrEmpty(this.gpxFile.getName())) {
            return this.gpxFile.getName();
        }
        return String.valueOf(getTimestamp());
    }

    public byte[] getEncodedBytes() {
        double totalDist;
        List<GpxTrackPoint> trackPoints;
        GPSCoordinate prevPoint;
        double maxAltitude;
        double maxAltitude2;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        if (this.gpxFile == null) {
            LOG.error("Failed to read gpx file - this should never happen");
            return null;
        }
        List<GpxTrackPoint> trackPoints2 = this.gpxFile.getPoints();
        List<GpxWaypoint> waypoints = this.gpxFile.getWaypoints();
        double minLatitude = 180.0d;
        double maxLatitude = -180.0d;
        double minLongitude = 180.0d;
        double maxLongitude = -180.0d;
        double minAltitude = 10000.0d;
        double maxAltitude3 = -10000.0d;
        for (Iterator<GpxTrackPoint> it = trackPoints2.iterator(); it.hasNext(); it = it) {
            GPSCoordinate coord = it.next();
            minLatitude = Math.min(minLatitude, coord.getLatitude());
            maxLatitude = Math.max(maxLatitude, coord.getLatitude());
            minLongitude = Math.min(minLongitude, coord.getLongitude());
            maxLongitude = Math.max(maxLongitude, coord.getLongitude());
            minAltitude = Math.min(minAltitude, coord.getAltitude());
            maxAltitude3 = Math.max(maxAltitude3, coord.getAltitude());
        }
        try {
            baos.write(BLETypeConversions.fromUint32(0));
            baos.write(BLETypeConversions.fromUint32(84));
            baos.write(BLETypeConversions.fromUint32(1));
            double maxAltitude4 = maxAltitude3;
            try {
                baos.write(BLETypeConversions.fromUint32((int) this.timestamp));
                baos.write(BLETypeConversions.fromUint32((int) (minLatitude * COORD_MULTIPLIER)));
                baos.write(BLETypeConversions.fromUint32((int) (maxLatitude * COORD_MULTIPLIER)));
                baos.write(BLETypeConversions.fromUint32((int) (minLongitude * COORD_MULTIPLIER)));
                baos.write(BLETypeConversions.fromUint32((int) (maxLongitude * COORD_MULTIPLIER)));
                baos.write(BLETypeConversions.fromUint32((int) minAltitude));
                maxAltitude3 = maxAltitude4;
                baos.write(BLETypeConversions.fromUint32((int) maxAltitude3));
                baos.write(truncatePadString(getName()));
                baos.write(BLETypeConversions.fromUint32(0));
                if (!waypoints.isEmpty()) {
                    try {
                        baos.write(BLETypeConversions.fromUint32(2));
                        baos.write(BLETypeConversions.fromUint32(waypoints.size() * 68));
                        for (GpxWaypoint waypoint : waypoints) {
                            baos.write(BLETypeConversions.fromUint32(26));
                            baos.write(BLETypeConversions.fromUint32((int) (waypoint.getLatitude() * COORD_MULTIPLIER)));
                            baos.write(BLETypeConversions.fromUint32((int) (waypoint.getLongitude() * COORD_MULTIPLIER)));
                            baos.write(BLETypeConversions.fromUint32((int) waypoint.getAltitude()));
                            baos.write(truncatePadString(waypoint.getName()));
                            baos.write(BLETypeConversions.fromUint32(0));
                        }
                    } catch (IOException e) {
                        e = e;
                        LOG.error("Failed to encode gpx file", (Throwable) e);
                        return null;
                    }
                }
                baos.write(BLETypeConversions.fromUint32(1));
                baos.write(BLETypeConversions.fromUint32(trackPoints2.size() * 14));
                if (trackPoints2.isEmpty()) {
                    totalDist = 0.0d;
                    trackPoints = trackPoints2;
                    prevPoint = null;
                } else {
                    totalDist = 0.0d;
                    trackPoints = trackPoints2;
                    try {
                        prevPoint = trackPoints.get(0);
                    } catch (IOException e2) {
                        e = e2;
                        LOG.error("Failed to encode gpx file", (Throwable) e);
                        return null;
                    }
                }
                for (GPSCoordinate point : trackPoints) {
                    List<GpxTrackPoint> trackPoints3 = trackPoints;
                    try {
                        maxAltitude = maxAltitude3;
                        maxAltitude2 = totalDist + distanceBetween(prevPoint, point);
                    } catch (IOException e3) {
                        e = e3;
                    }
                    try {
                        baos.write(BLETypeConversions.fromUint32((int) maxAltitude2));
                        double totalDist2 = point.getLatitude() * COORD_MULTIPLIER;
                        baos.write(BLETypeConversions.fromUint32((int) totalDist2));
                        baos.write(BLETypeConversions.fromUint32((int) (point.getLongitude() * COORD_MULTIPLIER)));
                        baos.write(BLETypeConversions.fromUint16((int) point.getAltitude()));
                        prevPoint = point;
                        trackPoints = trackPoints3;
                        totalDist = maxAltitude2;
                        maxAltitude3 = maxAltitude;
                    } catch (IOException e4) {
                        e = e4;
                        LOG.error("Failed to encode gpx file", (Throwable) e);
                        return null;
                    }
                }
                return baos.toByteArray();
            } catch (IOException e5) {
                e = e5;
            }
        } catch (IOException e6) {
            e = e6;
        }
    }

    public static double distanceBetween(GPSCoordinate a, GPSCoordinate b) {
        Location start = new Location("start");
        start.setLatitude(a.getLatitude());
        start.setLongitude(a.getLongitude());
        Location end = new Location("end");
        end.setLatitude(b.getLatitude());
        end.setLongitude(b.getLongitude());
        return end.distanceTo(start);
    }

    public static byte[] truncatePadString(String s) {
        ByteBuffer buf = ByteBuffer.allocate(48);
        buf.put(StringUtils.truncateToBytes(s, 47));
        return buf.array();
    }
}
