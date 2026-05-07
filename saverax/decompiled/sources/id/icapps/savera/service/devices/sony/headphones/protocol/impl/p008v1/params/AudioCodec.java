package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params;

/* loaded from: classes10.dex */
public enum AudioCodec {
    UNKNOWN(0),
    SBC(1),
    AAC(2),
    LDAC(16),
    APTX(32),
    APTX_HD(33);

    private final byte code;

    AudioCodec(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public static AudioCodec fromCode(byte code) {
        for (AudioCodec audioCodec : values()) {
            if (audioCodec.code == code) {
                return audioCodec;
            }
        }
        return null;
    }
}
