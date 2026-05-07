package id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp;

/* compiled from: MicroAppCommand.java */
/* loaded from: classes13.dex */
enum MovingDirection {
    CLOCKWISE((byte) 0),
    COUNTER_CLOCKWISE((byte) 1),
    SHORTEST((byte) 2);

    private byte value;

    MovingDirection(byte value) {
        this.value = value;
    }

    public byte getValue() {
        return this.value;
    }
}
