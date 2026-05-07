package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class P2P {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f151id = 52;

    /* loaded from: classes17.dex */
    public static class P2PCommand {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f152id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte cmdId, short sequenceId, String srcPackage, String dstPackage, String srcFingerprint, String dstFingerprint, byte[] sendData, int sendCode) {
                super(paramsProvider);
                this.serviceId = P2P.f151id;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(1, cmdId).put(2, sequenceId).put(3, srcPackage).put(4, dstPackage);
                if (cmdId == 2) {
                    this.tlv.put(5, srcFingerprint);
                    this.tlv.put(6, dstFingerprint);
                }
                if (sendData != null && sendData.length > 0) {
                    this.tlv.put(7, sendData);
                }
                if (cmdId == 3) {
                    this.tlv.put(8, sendCode);
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte cmdId;
            public String dstFingerprint;
            public String dstPackage;
            public int respCode;
            public byte[] respData;
            public short sequenceId;
            public String srcFingerprint;
            public String srcPackage;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.srcFingerprint = null;
                this.dstFingerprint = null;
                this.respData = null;
                this.respCode = 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.cmdId = this.tlv.getByte(1).byteValue();
                this.sequenceId = this.tlv.getShort(2).shortValue();
                this.srcPackage = this.tlv.getString(3);
                this.dstPackage = this.tlv.getString(4);
                if (this.tlv.contains(5)) {
                    this.srcFingerprint = this.tlv.getString(5);
                }
                if (this.tlv.contains(6)) {
                    this.dstFingerprint = this.tlv.getString(6);
                }
                if (this.tlv.contains(7)) {
                    this.respData = this.tlv.getBytes(7);
                }
                if (this.tlv.contains(8)) {
                    this.respCode = this.tlv.getByte(8).byteValue();
                }
            }
        }
    }
}
