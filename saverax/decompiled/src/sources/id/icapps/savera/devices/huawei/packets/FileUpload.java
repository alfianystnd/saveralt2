package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class FileUpload {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f107id = 40;

    /* loaded from: classes17.dex */
    public static class FileUploadParams {
        public byte file_id = 0;
        public String protocolVersion = "";
        public short app_wait_time = 0;
        public byte bitmap_enable = 0;
        public short unit_size = 0;
        public int max_apply_data_size = 0;
        public short interval = 0;
        public int received_file_size = 0;
        public byte no_encrypt = 0;
    }

    /* loaded from: classes17.dex */
    public static class Filetype {
        public static final byte app = 6;
        public static final byte backgroundImage = 3;
        public static final byte firmware = 7;
        public static final byte music = 2;
        public static final byte watchface = 1;
    }

    /* loaded from: classes17.dex */
    public static class FileInfoSend {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f109id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, int fileSize, String fileName, byte fileType, String srcPackage, String dstPackage, String srcFingerprint, String dstFingerprint) {
                super(paramsProvider);
                this.serviceId = (byte) 40;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1, fileName).put(2, fileSize).put(3, fileType);
                if (fileType == 1) {
                    String watchfaceName = fileName.split("_")[0];
                    String watchfaceVersion = fileName.split("_")[1];
                    this.tlv.put(5, watchfaceName).put(6, watchfaceVersion);
                }
                if (srcPackage != null && dstPackage != null) {
                    this.tlv.put(8, srcPackage).put(9, dstPackage).put(10).put(11, srcFingerprint).put(12, dstFingerprint);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int result;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.result = 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.result = this.tlv.getInteger(127).intValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileHashSend {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f108id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] hash, byte fileId) {
                super(paramsProvider);
                this.serviceId = (byte) 40;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1, fileId).put(3, hash);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte fileId;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.fileId = (byte) 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.fileId = this.tlv.getByte(1).byteValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileUploadConsultAck {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f112id = 4;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte noEncryption, byte fileId) {
                super(paramsProvider);
                this.serviceId = (byte) 40;
                this.commandId = (byte) 4;
                this.tlv = new HuaweiTLV().put(127, 100000).put(1, fileId);
                if (noEncryption == 1) {
                    this.tlv.put(9, (byte) 1);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public FileUploadParams fileUploadParams;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.fileUploadParams = new FileUploadParams();
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.fileUploadParams.file_id = this.tlv.getByte(1).byteValue();
                this.fileUploadParams.protocolVersion = this.tlv.getString(2);
                this.fileUploadParams.app_wait_time = this.tlv.getShort(3).shortValue();
                this.fileUploadParams.bitmap_enable = this.tlv.getByte(4).byteValue();
                this.fileUploadParams.unit_size = this.tlv.getShort(5).shortValue();
                this.fileUploadParams.max_apply_data_size = this.tlv.getInteger(6).intValue();
                this.fileUploadParams.interval = this.tlv.getShort(7).shortValue();
                this.fileUploadParams.received_file_size = this.tlv.getInteger(8).intValue();
                if (this.tlv.contains(9)) {
                    this.fileUploadParams.no_encrypt = this.tlv.getByte(9).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileNextChunkParams extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f110id = 5;
        public int bytesUploaded;
        public int nextchunkSize;

        public FileNextChunkParams(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.bytesUploaded = 0;
            this.nextchunkSize = 0;
            this.serviceId = (byte) 40;
            this.commandId = (byte) 5;
            this.complete = true;
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.ParseException {
            this.bytesUploaded = this.tlv.getInteger(2).intValue();
            this.nextchunkSize = this.tlv.getInteger(3).intValue();
        }
    }

    /* loaded from: classes17.dex */
    public static class FileNextChunkSend extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f111id = 6;

        public FileNextChunkSend(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 40;
            this.commandId = (byte) 6;
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class FileUploadResult {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f113id = 7;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte fileId) {
                super(paramsProvider);
                this.serviceId = (byte) 40;
                this.commandId = (byte) 7;
                this.tlv = new HuaweiTLV().put(127, 100000).put(1, fileId);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            byte status;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.status = (byte) 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.status = this.tlv.getByte(2).byteValue();
            }
        }
    }
}
