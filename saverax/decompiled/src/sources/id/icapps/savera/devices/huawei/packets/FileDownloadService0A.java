package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class FileDownloadService0A {

    /* renamed from: id, reason: collision with root package name */
    public static final int f94id = 10;

    /* loaded from: classes17.dex */
    public static class FileDownloadInit {

        /* renamed from: id, reason: collision with root package name */
        public static final int f97id = 1;

        /* loaded from: classes17.dex */
        public static class DebugFilesRequest extends HuaweiPacket {
            public DebugFilesRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV();
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class SleepFilesRequest extends HuaweiPacket {
            public SleepFilesRequest(HuaweiPacket.ParamsProvider paramsProvider, int startTime, int endTime) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(2, (byte) 1).put(131, new HuaweiTLV().put(4, startTime).put(5, endTime));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class GpsFileRequest extends HuaweiPacket {
            public GpsFileRequest(HuaweiPacket.ParamsProvider paramsProvider, short workoutId) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(2, (byte) 2).put(134, new HuaweiTLV().put(7, (byte) 1).put(SyslogConstants.LOG_LOCAL1, new HuaweiTLV().put(9, workoutId)));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public String[] fileNames;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                String possibleNames;
                if (this.tlv.contains(1)) {
                    possibleNames = this.tlv.getString(1);
                } else {
                    possibleNames = this.tlv.getObject(139).getObject(140).getString(13);
                }
                this.fileNames = possibleNames.split(";");
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileParameters {

        /* renamed from: id, reason: collision with root package name */
        public static final int f99id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean truSleep) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 2;
                if (!truSleep) {
                    this.tlv = new HuaweiTLV().put(6, (byte) 2).put(7, (byte) 3);
                } else {
                    this.tlv = new HuaweiTLV().put(6, (byte) 1);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public short maxBlockSize;
            public short packetSize;
            public short timeout;
            public boolean unknown;
            public String version;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.version = this.tlv.getString(1);
                this.unknown = this.tlv.getBoolean(2).booleanValue();
                this.packetSize = this.tlv.getShort(3).shortValue();
                this.maxBlockSize = this.tlv.getShort(4).shortValue();
                this.timeout = this.tlv.getShort(5).shortValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final int f98id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String fileName) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1, fileName);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int fileCreateTime;
            public int fileLength;
            public byte transferType;
            public byte unknown;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.transferType = (byte) -1;
                this.fileCreateTime = -1;
                this.unknown = (byte) -1;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(2)) {
                    this.fileLength = this.tlv.getInteger(2).intValue();
                }
                if (this.tlv.contains(4)) {
                    this.transferType = this.tlv.getByte(4).byteValue();
                }
                if (this.tlv.contains(5)) {
                    this.fileCreateTime = this.tlv.getInteger(5).intValue();
                }
                if (this.tlv.contains(6)) {
                    this.unknown = this.tlv.getByte(6).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class RequestBlock {

        /* renamed from: id, reason: collision with root package name */
        public static final int f100id = 4;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String fileName, int offset, int size) {
                super(paramsProvider);
                this.serviceId = (byte) 10;
                this.commandId = (byte) 4;
                this.tlv = new HuaweiTLV().put(1, fileName).put(2, offset).put(3, size);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public String filename;
            public boolean isOk;
            public int offset;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.isOk = this.tlv.getInteger(127).intValue() == 100000;
                if (this.isOk) {
                    if (this.tlv.contains(1)) {
                        this.filename = this.tlv.getString(1);
                    }
                    this.offset = this.tlv.getInteger(2).intValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class BlockResponse extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f95id = 5;
        public byte[] data;
        public byte number;

        public BlockResponse(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.ParseException {
            this.number = this.payload[2];
            this.data = new byte[this.payload.length - 3];
            System.arraycopy(this.payload, 3, this.data, 0, this.payload.length - 3);
        }
    }

    /* loaded from: classes17.dex */
    public static class FileDownloadCompleteRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f96id = 6;

        public FileDownloadCompleteRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 10;
            this.commandId = (byte) 6;
            this.tlv = new HuaweiTLV().put(6, true);
            this.complete = true;
        }
    }
}
