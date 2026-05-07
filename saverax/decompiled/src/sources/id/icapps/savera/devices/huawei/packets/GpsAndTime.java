package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.util.List;

/* loaded from: classes17.dex */
public class GpsAndTime {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f130id = 24;

    /* loaded from: classes17.dex */
    public static class GpsParameters {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f133id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 24;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(129);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte format;
            public byte locationsPerMessage;
            public byte supportBitmap;
            public boolean supportsAltitude;
            public boolean supportsDirection;
            public boolean supportsDistance;
            public boolean supportsLatLon;
            public boolean supportsMarsLatLon;
            public boolean supportsPrecision;
            public boolean supportsSpeed;
            public boolean supportsTotalDistance;
            public byte threshold;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.format = (byte) 0;
                this.locationsPerMessage = (byte) 0;
                this.threshold = (byte) 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV subTlv = this.tlv.getObject(129);
                this.supportBitmap = subTlv.getByte(2).byteValue();
                this.supportsSpeed = (this.supportBitmap & 1) != 0;
                this.supportsDistance = (2 & this.supportBitmap) != 0;
                this.supportsAltitude = (this.supportBitmap & 4) != 0;
                this.supportsTotalDistance = (this.supportBitmap & 8) != 0;
                this.supportsLatLon = (this.supportBitmap & 16) != 0;
                this.supportsMarsLatLon = (this.supportBitmap & 32) != 0;
                this.supportsDirection = (this.supportBitmap & 64) != 0;
                this.supportsPrecision = (this.supportBitmap & 128) != 0;
                if (subTlv.contains(3)) {
                    this.format = subTlv.getByte(3).byteValue();
                }
                if (subTlv.contains(4)) {
                    this.locationsPerMessage = subTlv.getByte(4).byteValue();
                }
                if (subTlv.contains(5)) {
                    this.threshold = subTlv.getByte(5).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class GpsStatus {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f134id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 24;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(127, 100000);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean enableGps;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.enableGps = this.tlv.getByte(1).byteValue() == 1;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class GpsData {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f132id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {

            /* loaded from: classes17.dex */
            public static class GpsDataContainer {
                public double accuracy;
                public short altitude;
                public double bearing;
                public int distance;
                public int endTime;
                public double lat;
                public double lon;
                public double marsLat;
                public double marsLon;
                public short speed;
                public int startTime;
                public int totalDistance;
                public boolean hasSpeed = false;
                public boolean hasDistance = false;
                public boolean hasAltitude = false;
                public boolean hasTotalDistance = false;
                public boolean hasStartTime = false;
                public boolean hasEndTime = false;
                public boolean hasLatLon = false;
                public boolean hasMarsLatLon = false;
                public boolean hasBearing = false;
                public boolean hasAccuracy = false;
            }

            public Request(HuaweiPacket.ParamsProvider paramsProvider, List<GpsDataContainer> gpsDataList) {
                super(paramsProvider);
                this.serviceId = (byte) 24;
                this.commandId = (byte) 3;
                HuaweiTLV subTlv = new HuaweiTLV();
                for (GpsDataContainer gpsData : gpsDataList) {
                    HuaweiTLV gpsTlv = new HuaweiTLV();
                    if (gpsData.hasSpeed) {
                        gpsTlv.put(3, gpsData.speed);
                    }
                    if (gpsData.hasDistance) {
                        gpsTlv.put(4, gpsData.distance);
                    }
                    if (gpsData.hasAltitude) {
                        gpsTlv.put(5, gpsData.altitude);
                    }
                    if (gpsData.hasTotalDistance) {
                        gpsTlv.put(6, gpsData.totalDistance);
                    }
                    if (gpsData.hasStartTime) {
                        gpsTlv.put(7, gpsData.startTime);
                    }
                    if (gpsData.hasEndTime) {
                        gpsTlv.put(8, gpsData.endTime);
                    }
                    if (gpsData.hasLatLon) {
                        gpsTlv.put(9, Double.valueOf(gpsData.lat));
                        gpsTlv.put(10, Double.valueOf(gpsData.lon));
                    }
                    if (gpsData.hasMarsLatLon) {
                        gpsTlv.put(11, Double.valueOf(gpsData.marsLat));
                        gpsTlv.put(12, Double.valueOf(gpsData.marsLon));
                    }
                    if (gpsData.hasBearing) {
                        gpsTlv.put(13, Double.valueOf(gpsData.bearing));
                    }
                    if (gpsData.hasAccuracy) {
                        gpsTlv.put(14, Double.valueOf(gpsData.accuracy));
                    }
                    subTlv.put(130, gpsTlv);
                }
                this.tlv = new HuaweiTLV().put(129, subTlv);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            boolean shouldStop;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.shouldStop = this.tlv.getInteger(127).intValue() != 100000;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class CurrentGPSRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f131id = 7;

        public CurrentGPSRequest(HuaweiPacket.ParamsProvider paramsProvider, int timestamp, double lat, double lon) {
            super(paramsProvider);
            this.serviceId = (byte) 24;
            this.commandId = (byte) 7;
            this.tlv = new HuaweiTLV().put(1, timestamp).put(2, Double.valueOf(lon)).put(3, Double.valueOf(lat));
            this.isEncrypted = true;
            this.complete = true;
        }
    }
}
