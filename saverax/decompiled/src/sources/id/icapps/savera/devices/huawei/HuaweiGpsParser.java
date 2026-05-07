package id.icapps.savera.devices.huawei;

import ch.qos.logback.core.CoreConstants;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

/* loaded from: classes15.dex */
public class HuaweiGpsParser {

    /* loaded from: classes15.dex */
    public static class GpsPoint {
        public double altitude;
        public boolean altitudeSupported;
        public double latitude;
        public double longitude;
        public int timestamp;

        public String toString() {
            return "GpsPoint{timestamp=" + this.timestamp + ", longitude=" + this.longitude + ", latitude=" + this.latitude + ", altitudeSupported=" + this.altitudeSupported + ", altitude=" + this.altitude + CoreConstants.CURLY_RIGHT;
        }
    }

    public static GpsPoint[] parseHuaweiGps(byte[] data) {
        boolean alt_support;
        int timestamp;
        double lon_start;
        double lat_start;
        double alt_start;
        int data_size;
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(32);
        byte fileType = buffer.get();
        if ((fileType & 3) != 3) {
            alt_support = false;
            timestamp = buffer.getInt();
            lon_start = buffer.getDouble();
            lat_start = buffer.getDouble();
            alt_start = 0.0d;
            buffer.position(62);
        } else {
            alt_support = true;
            timestamp = buffer.getInt();
            lon_start = buffer.getDouble();
            lat_start = buffer.getDouble();
            alt_start = buffer.getDouble();
            buffer.position(70);
        }
        double lat_start2 = lat_start * 0.017453292519943d;
        double lon_start2 = lon_start * 0.017453292519943d;
        int time = timestamp;
        double lat = lat_start2;
        double lon = lon_start2;
        if (!alt_support) {
            data_size = 15;
        } else {
            int data_size2 = 15 + 4;
            data_size = data_size2;
        }
        ArrayList<GpsPoint> retv = new ArrayList<>(buffer.remaining() / data_size);
        while (buffer.remaining() > data_size) {
            short time_delta = buffer.getShort();
            buffer.getShort();
            int timestamp2 = timestamp;
            float lon_delta = buffer.getFloat();
            double alt_start2 = alt_start;
            float lat_delta = buffer.getFloat();
            buffer.get();
            buffer.get();
            buffer.get();
            time += time_delta;
            int data_size3 = data_size;
            lat += lat_delta;
            lon += lon_delta;
            GpsPoint point = new GpsPoint();
            point.timestamp = time;
            point.latitude = ((lat / 6383807.0d) + lat_start2) / 0.017453292519943d;
            point.longitude = (((lon / 6383807.0d) / Math.cos(lat_start2)) + lon_start2) / 0.017453292519943d;
            point.altitudeSupported = alt_support;
            if (alt_support) {
                double alt = buffer.getShort();
                buffer.getShort();
                point.altitude = alt;
            }
            retv.add(point);
            timestamp = timestamp2;
            alt_start = alt_start2;
            data_size = data_size3;
        }
        return (GpsPoint[]) retv.toArray(new GpsPoint[0]);
    }
}
