package id.icapps.savera.service.devices.soundcore.liberty;

/* loaded from: classes4.dex */
enum TapAction {
    SINGLE_TAP((byte) 2),
    DOUBLE_TAP((byte) 0),
    TRIPLE_TAP((byte) 5),
    LONG_PRESS((byte) 1);

    private final byte code;

    TapAction(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return this.code;
    }
}
