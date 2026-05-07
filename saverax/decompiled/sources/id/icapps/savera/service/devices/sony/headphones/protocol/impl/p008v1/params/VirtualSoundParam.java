package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params;

/* loaded from: classes10.dex */
public enum VirtualSoundParam {
    SURROUND_MODE(1),
    SOUND_POSITION(2);

    private final byte code;

    VirtualSoundParam(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public static VirtualSoundParam fromCode(byte code) {
        for (VirtualSoundParam virtualSound : values()) {
            if (virtualSound.code == code) {
                return virtualSound;
            }
        }
        return null;
    }
}
