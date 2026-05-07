package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;

/* loaded from: classes12.dex */
public abstract class AbstractXiaomiSppProtocol {
    public abstract byte[] encodePacket(XiaomiChannelHandler.Channel channel, byte[] bArr);

    public abstract int findNextPacketOffset(byte[] bArr);

    public abstract ParseResult processPacket(byte[] bArr);

    /* loaded from: classes12.dex */
    public static class ParseResult {
        int packetSize;
        final Status status;

        /* loaded from: classes12.dex */
        public enum Status {
            Invalid,
            Incomplete,
            Complete
        }

        public ParseResult(Status status) {
            this.status = status;
        }

        public ParseResult(Status status, int packetSize) {
            this(status);
            this.packetSize = packetSize;
        }
    }

    public boolean initializeSession() {
        return true;
    }
}
