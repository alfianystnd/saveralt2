package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class AccountRelated {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f30id = 26;

    /* loaded from: classes17.dex */
    public static class SendAccountToDevice {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f31id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String account) {
                super(paramsProvider);
                this.serviceId = (byte) 26;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV();
                if (account.length() > 0) {
                    this.tlv.put(1, account);
                } else {
                    this.tlv.put(1);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SendExtendedAccountToDevice {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f32id = 5;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean accountPairingOptimization, String account) {
                super(paramsProvider);
                this.serviceId = (byte) 26;
                this.commandId = (byte) 5;
                this.tlv = new HuaweiTLV();
                if (account.length() > 0) {
                    this.tlv.put(1, account);
                } else {
                    this.tlv.put(1, (byte) 0);
                }
                if (accountPairingOptimization) {
                    this.tlv.put(3, (byte) 1);
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }
        }
    }
}
