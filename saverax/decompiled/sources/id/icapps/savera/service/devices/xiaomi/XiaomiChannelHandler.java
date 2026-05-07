package id.icapps.savera.service.devices.xiaomi;

/* loaded from: classes12.dex */
public interface XiaomiChannelHandler {

    /* loaded from: classes12.dex */
    public enum Channel {
        Unknown,
        Version,
        ProtobufCommand,
        Activity,
        Data,
        Authentication
    }

    void handle(byte[] bArr);
}
