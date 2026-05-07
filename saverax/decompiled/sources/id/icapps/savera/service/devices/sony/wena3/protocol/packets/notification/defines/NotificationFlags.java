package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

/* loaded from: classes13.dex */
public enum NotificationFlags {
    NONE(0),
    IS_TEST(1),
    IS_RETRANSMISSION(2),
    HAS_ACTION(4);

    public int value;

    NotificationFlags(int value) {
        this.value = 0;
        this.value = value;
    }
}
