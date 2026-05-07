package id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp;

/* compiled from: MicroAppCommand.java */
/* loaded from: classes13.dex */
enum MovingSpeed {
    MAX((byte) 0),
    HALF((byte) 1),
    QUARTER((byte) 2),
    EIGHTH((byte) 3),
    SIXTEENTH((byte) 4);

    private byte value;

    MovingSpeed(byte value) {
        this.value = value;
    }

    public byte getValue() {
        return this.value;
    }
}
