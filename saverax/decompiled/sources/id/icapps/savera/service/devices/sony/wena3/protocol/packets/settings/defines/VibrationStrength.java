package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines;

/* loaded from: classes14.dex */
public enum VibrationStrength {
    NORMAL(0),
    WEAK(1),
    STRONG(2);

    public final byte value;

    VibrationStrength(int val) {
        this.value = (byte) val;
    }
}
