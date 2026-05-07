package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class FindPhone {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f114id = 11;

    /* loaded from: classes17.dex */
    public static class Response extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f115id = 1;
        public boolean start;

        public Response(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.start = false;
            this.serviceId = (byte) 11;
            this.commandId = (byte) 1;
            this.isEncrypted = false;
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.ParseException {
            if (this.tlv.contains(1)) {
                this.start = this.tlv.getBoolean(1).booleanValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class StopRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f116id = 2;

        public StopRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 11;
            this.commandId = (byte) 2;
            this.tlv = new HuaweiTLV().put(1, (byte) 2);
            this.complete = true;
        }
    }
}
