package id.icapps.savera.service.devices.sonyswr12.entities.time;

/* loaded from: classes8.dex */
public enum BandDaylightSavingTime {
    STANDARD_TIME(0, 0),
    HALF_AN_HOUR_DST(2, 30),
    DST(4, 60),
    DOUBLE_DST(8, 120);

    final int key;
    private final long saving;

    BandDaylightSavingTime(int key, int min) {
        this.key = key;
        this.saving = min * 60000;
    }

    public static BandDaylightSavingTime fromOffset(int dstSaving) {
        for (BandDaylightSavingTime dst : values()) {
            if (dst.saving == dstSaving) {
                return dst;
            }
        }
        throw new RuntimeException("wrong dst saving: " + dstSaving);
    }
}
