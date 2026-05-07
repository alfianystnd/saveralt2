package id.icapps.savera.activities.charts;

/* loaded from: classes15.dex */
public class TimestampTranslation {
    private int tsOffset = -1;

    public int shorten(int timestamp) {
        if (this.tsOffset == -1) {
            this.tsOffset = timestamp;
            return 0;
        }
        return timestamp - this.tsOffset;
    }

    public int toOriginalValue(int timestamp) {
        if (this.tsOffset == -1) {
            return timestamp;
        }
        return this.tsOffset + timestamp;
    }

    public void reset() {
        this.tsOffset = -1;
    }
}
