package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class Ephemeris {

    /* renamed from: id, reason: collision with root package name */
    public static final int f83id = 31;

    /* loaded from: classes17.dex */
    public static class OperatorData {

        /* renamed from: id, reason: collision with root package name */
        public static final int f85id = 1;

        /* loaded from: classes17.dex */
        public static class OperatorIncomingRequest extends HuaweiPacket {
            public byte operationInfo;
            public int operationTime;

            public OperatorIncomingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV subTlv = this.tlv.getObject(129);
                this.operationInfo = subTlv.getByte(2).byteValue();
                this.operationTime = subTlv.getInteger(3).intValue();
            }
        }

        /* loaded from: classes17.dex */
        public static class OperatorResponse extends HuaweiPacket {
            public OperatorResponse(HuaweiPacket.ParamsProvider paramsProvider, int responseCode) {
                super(paramsProvider);
                this.serviceId = (byte) 31;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(127, responseCode);
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ParameterConsult {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f86id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 31;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(129);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int consultDeviceTime;
            public String downloadTag;
            public byte downloadVersion;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV subTlv = this.tlv.getObject(129);
                this.consultDeviceTime = subTlv.getByte(4).byteValue() * 1000;
                this.downloadVersion = subTlv.getByte(5).byteValue();
                this.downloadTag = subTlv.getString(6);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FileStatus {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f84id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte status) {
                super(paramsProvider);
                this.serviceId = (byte) 31;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1, status);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int responseCode;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.responseCode = this.tlv.getInteger(127).intValue();
            }
        }
    }
}
