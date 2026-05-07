package id.icapps.savera.service.devices.huami;

/* loaded from: classes9.dex */
public enum HuamiWorkoutStatus {
    Start(2),
    Pause(3),
    Resume(4),
    End(5);

    private final byte code;

    HuamiWorkoutStatus(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public static HuamiWorkoutStatus fromCode(byte code) {
        for (HuamiWorkoutStatus type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
