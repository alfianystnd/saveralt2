package id.icapps.savera.service.devices.huami;

/* loaded from: classes9.dex */
public enum HuamiPhoneGpsStatus {
    ACQUIRED(1),
    SEARCHING(2),
    DISABLED(4);

    private final byte code;

    HuamiPhoneGpsStatus(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public static HuamiPhoneGpsStatus fromCode(byte code) {
        for (HuamiPhoneGpsStatus type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
