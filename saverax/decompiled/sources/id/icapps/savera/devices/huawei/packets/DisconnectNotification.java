package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class DisconnectNotification {

    /* renamed from: id */
    public static final byte f462id = 11;

    /* loaded from: classes17.dex */
    public static class DisconnectNotificationSetting {

        /* renamed from: id */
        public static final byte f463id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean enable) {
                super(paramsProvider);
                this.serviceId = (byte) 11;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1, enable);
                this.complete = true;
            }
        }
    }
}
