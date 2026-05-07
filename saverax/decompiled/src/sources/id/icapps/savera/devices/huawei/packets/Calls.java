package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;

/* loaded from: classes17.dex */
public class Calls {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f42id = 4;

    /* loaded from: classes17.dex */
    public static class AnswerCallResponse extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f43id = 1;
        public Action action;

        /* loaded from: classes17.dex */
        public enum Action {
            CALL_ACCEPT,
            CALL_REJECT,
            UNKNOWN
        }

        public AnswerCallResponse(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.action = Action.UNKNOWN;
            this.serviceId = (byte) 4;
            this.commandId = (byte) 1;
            this.isEncrypted = false;
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.MissingTagException {
            if (this.tlv.getByte(1).byteValue() == 1) {
                this.action = Action.CALL_REJECT;
            } else if (this.tlv.getByte(1).byteValue() == 2) {
                this.action = Action.CALL_ACCEPT;
            }
        }
    }
}
