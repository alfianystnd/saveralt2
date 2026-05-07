package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines;

/* loaded from: classes14.dex */
public enum StatusPageId {
    NONE(0),
    PEDOMETER(1),
    SLEEP(2),
    HEART_RATE(3),
    VO2MAX(4),
    STRESS(5),
    ENERGY(6),
    CALORIES(7);

    public final byte value;

    StatusPageId(int val) {
        this.value = (byte) val;
    }
}
