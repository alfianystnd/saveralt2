package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class WorkMode {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f168id = 38;

    /* loaded from: classes17.dex */
    public static class SwitchStatusRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f169id = 2;
        public static final int setStatus = 1;

        public SwitchStatusRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean autoWorkMode) {
            super(paramsProvider);
            this.serviceId = (byte) 38;
            this.commandId = (byte) 2;
            this.tlv = new HuaweiTLV().put(1, autoWorkMode);
            this.complete = true;
        }
    }
}
