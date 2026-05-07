package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class Menstrual {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f138id = 50;

    /* loaded from: classes17.dex */
    public static class ModifyTime {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f140id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, int errorCode, long time) {
                super(paramsProvider);
                this.serviceId = (byte) 50;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV();
                if (errorCode == 0) {
                    this.tlv.put(1, Long.valueOf(time));
                } else {
                    this.tlv.put(127, 150001);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 50;
                this.commandId = (byte) 2;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class CapabilityRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f139id = 5;

        public CapabilityRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 50;
            this.commandId = (byte) 5;
            this.tlv = new HuaweiTLV().put(1, (byte) 2);
            this.complete = true;
        }
    }
}
