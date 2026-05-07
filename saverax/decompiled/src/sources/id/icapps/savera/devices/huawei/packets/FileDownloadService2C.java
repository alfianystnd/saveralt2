package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FileDownloadService2C {

    /* renamed from: id, reason: collision with root package name */
    public static final int f101id = 44;

    /* loaded from: classes17.dex */
    public enum FileType {
        SLEEP_STATE,
        SLEEP_DATA,
        GPS,
        UNKNOWN;

        static byte fileTypeToByte(FileType fileType) {
            switch (fileType) {
                case SLEEP_STATE:
                    return (byte) 14;
                case SLEEP_DATA:
                    return (byte) 15;
                case GPS:
                    return (byte) 17;
                default:
                    throw new RuntimeException();
            }
        }

        static FileType byteToFileType(byte b) {
            switch (b) {
                case 14:
                    return SLEEP_STATE;
                case 15:
                    return SLEEP_DATA;
                case 16:
                default:
                    return UNKNOWN;
                case 17:
                    return GPS;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileDownloadInit {

        /* renamed from: id, reason: collision with root package name */
        public static final int f104id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String filename, FileType filetype, int startTime, int endTime) {
                super(paramsProvider);
                this.serviceId = (byte) 44;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(1, filename).put(2, FileType.fileTypeToByte(filetype)).put(5, startTime).put(6, endTime);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte fileId;
            public String fileName;
            public int fileSize;
            public FileType fileType;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.fileName = this.tlv.getString(1);
                this.fileType = FileType.byteToFileType(this.tlv.getByte(2).byteValue());
                this.fileId = this.tlv.getByte(3).byteValue();
                this.fileSize = this.tlv.getInteger(4).intValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final int f105id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte fileId) {
                super(paramsProvider);
                this.serviceId = (byte) 44;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1, fileId).put(2).put(3).put(4).put(5);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public short burstSize;
            public byte fileId;
            public int maxBlockSize;
            public boolean noEncrypt;
            public byte timeout;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.fileId = this.tlv.getByte(1).byteValue();
                this.timeout = this.tlv.getByte(2).byteValue();
                this.burstSize = this.tlv.getShort(3).shortValue();
                this.maxBlockSize = this.tlv.getInteger(4).intValue();
                this.noEncrypt = this.tlv.getBoolean(5).booleanValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class RequestBlock extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f106id = 4;

        public RequestBlock(HuaweiPacket.ParamsProvider paramsProvider, byte fileId, int offset, int size, boolean noEncrypt) {
            super(paramsProvider);
            this.serviceId = (byte) 44;
            this.commandId = (byte) 4;
            this.tlv = new HuaweiTLV().put(1, fileId).put(2, offset).put(3, size);
            this.complete = true;
            this.isEncrypted = !noEncrypt;
        }
    }

    /* loaded from: classes17.dex */
    public static class BlockResponse extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f102id = 5;
        public byte[] data;
        public byte fileId;
        public int offset;
        public byte unknown;

        public BlockResponse(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.ParseException {
            ByteBuffer byteBuffer;
            if (this.payload[2] == 124 && this.payload[3] == 1 && this.payload[4] == 1) {
                this.tlv = new HuaweiTLV();
                this.tlv.parse(this.payload, 2, this.payload.length - 2);
                try {
                    byteBuffer = ByteBuffer.wrap(this.tlv.decryptRaw(this.paramsProvider));
                    this.tlv = null;
                } catch (HuaweiCrypto.CryptoException e) {
                    throw new HuaweiPacket.CryptoException("File download decryption exception", e);
                }
            } else {
                byteBuffer = ByteBuffer.wrap(this.payload, 2, this.payload.length - 2);
            }
            this.fileId = byteBuffer.get();
            this.offset = byteBuffer.getInt();
            this.unknown = byteBuffer.get();
            this.data = new byte[byteBuffer.remaining()];
            System.arraycopy(byteBuffer.array(), byteBuffer.position(), this.data, 0, byteBuffer.remaining());
        }
    }

    /* loaded from: classes17.dex */
    public static class FileDownloadCompleteRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f103id = 6;

        public FileDownloadCompleteRequest(HuaweiPacket.ParamsProvider paramsProvider, byte fileId) {
            super(paramsProvider);
            this.serviceId = (byte) 44;
            this.commandId = (byte) 6;
            this.tlv = new HuaweiTLV().put(1, fileId).put(2, (byte) 1);
            this.complete = true;
        }
    }
}
