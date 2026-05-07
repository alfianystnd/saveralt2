package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class EphemerisFileUpload {

    /* renamed from: id, reason: collision with root package name */
    public static final int f87id = 28;

    /* loaded from: classes17.dex */
    public static class FileList {

        /* renamed from: id, reason: collision with root package name */
        public static final int f90id = 1;

        /* loaded from: classes17.dex */
        public static class FileListIncomingRequest extends HuaweiPacket {
            public byte fileType;
            public String productId;

            public FileListIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.productId = "";
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.fileType = this.tlv.getByte(2).byteValue();
                if (this.tlv.contains(3)) {
                    this.productId = this.tlv.getString(3);
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class FileListResponse extends HuaweiPacket {
            public FileListResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode, String files) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 1;
                if (responseCode == 0) {
                    this.tlv = new HuaweiTLV().put(1, files);
                } else {
                    this.tlv = new HuaweiTLV().put(127, responseCode);
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileConsult {

        /* renamed from: id, reason: collision with root package name */
        public static final int f89id = 2;

        /* loaded from: classes17.dex */
        public static class FileConsultIncomingRequest extends HuaweiPacket {
            public byte bitmapEnable;
            public byte fileType;
            public int maxDataSize;
            public String protocolVersion;
            public int responseCode;
            public short timeOut;
            public short transferSize;

            public FileConsultIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.responseCode = 0;
                this.protocolVersion = null;
                this.bitmapEnable = (byte) 0;
                this.transferSize = (short) 0;
                this.maxDataSize = 0;
                this.timeOut = (short) 0;
                this.fileType = (byte) 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(127)) {
                    this.responseCode = this.tlv.getInteger(127).intValue();
                }
                if (this.tlv.contains(1)) {
                    this.protocolVersion = this.tlv.getString(1);
                }
                if (this.tlv.contains(2)) {
                    this.bitmapEnable = this.tlv.getByte(2).byteValue();
                }
                if (this.tlv.contains(3)) {
                    this.transferSize = this.tlv.getShort(3).shortValue();
                }
                if (this.tlv.contains(4)) {
                    this.maxDataSize = this.tlv.getInteger(4).intValue();
                }
                if (this.tlv.contains(5)) {
                    this.timeOut = this.tlv.getShort(5).shortValue();
                }
                if (this.tlv.contains(6)) {
                    this.fileType = this.tlv.getByte(6).byteValue();
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class FileConsultResponse extends HuaweiPacket {
            public FileConsultResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(127, responseCode);
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class QuerySingleFileInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final int f91id = 3;

        /* loaded from: classes17.dex */
        public static class QuerySingleFileInfoIncomingRequest extends HuaweiPacket {
            public String fileName;
            public int responseCode;

            public QuerySingleFileInfoIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.responseCode = 0;
                this.fileName = null;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(127)) {
                    this.responseCode = this.tlv.getInteger(127).intValue();
                }
                if (this.tlv.contains(1)) {
                    this.fileName = this.tlv.getString(1);
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class QuerySingleFileInfoResponse extends HuaweiPacket {
            public QuerySingleFileInfoResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode, int fileSize, short crc) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 3;
                if (responseCode == 0) {
                    this.tlv = new HuaweiTLV().put(2, fileSize).put(3, crc);
                } else {
                    this.tlv = new HuaweiTLV().put(127, responseCode);
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class DataRequest {

        /* renamed from: id, reason: collision with root package name */
        public static final int f88id = 4;

        /* loaded from: classes17.dex */
        public static class DataRequestIncomingRequest extends HuaweiPacket {
            public byte bitmap;
            public String fileName;
            public int len;
            public int offset;
            public int responseCode;

            public DataRequestIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.responseCode = 0;
                this.fileName = null;
                this.offset = -1;
                this.len = -1;
                this.bitmap = (byte) -1;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(127)) {
                    this.responseCode = this.tlv.getInteger(127).intValue();
                }
                if (this.tlv.contains(1)) {
                    this.fileName = this.tlv.getString(1);
                }
                if (this.tlv.contains(2)) {
                    this.offset = this.tlv.getInteger(2).intValue();
                }
                if (this.tlv.contains(3)) {
                    this.len = this.tlv.getInteger(3).intValue();
                }
                if (this.tlv.contains(4)) {
                    this.bitmap = this.tlv.getByte(4).byteValue();
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class DataRequestResponse extends HuaweiPacket {
            public DataRequestResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode, String filename, int offset) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 4;
                this.tlv = new HuaweiTLV().put(127, responseCode);
                if (responseCode == 100000) {
                    this.tlv.put(2, filename).put(3, offset);
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class UploadData {

        /* renamed from: id, reason: collision with root package name */
        public static final int f92id = 5;

        /* loaded from: classes17.dex */
        public static class FileNextChunkSend extends HuaweiPacket {
            public FileNextChunkSend(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 5;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class UploadDataResponse extends HuaweiPacket {
            public int responseCode;

            public UploadDataResponse(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.responseCode = 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.tlv = new HuaweiTLV();
                this.tlv.parse(this.payload, 2, this.payload.length - 2);
                this.responseCode = this.tlv.getInteger(127).intValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class UploadDone {

        /* renamed from: id, reason: collision with root package name */
        public static final int f93id = 6;

        /* loaded from: classes17.dex */
        public static class UploadDoneIncomingRequest extends HuaweiPacket {
            public byte uploadResult;

            public UploadDoneIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.uploadResult = (byte) 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.uploadResult = this.tlv.getByte(1).byteValue();
            }
        }

        /* loaded from: classes17.dex */
        public static class UploadDoneResponse extends HuaweiPacket {
            public UploadDoneResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode) {
                super(paramsProvider);
                this.serviceId = (byte) 28;
                this.commandId = (byte) 6;
                this.tlv = new HuaweiTLV().put(127, responseCode);
                this.complete = true;
            }
        }
    }
}
