package id.icapps.savera.model;

/* loaded from: classes15.dex */
public class Measurement {
    private final long timestamp;
    private final int value;

    public Measurement(int value, long timestamp) {
        this.value = value;
        this.timestamp = timestamp;
    }

    public int getValue() {
        return this.value;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public int hashCode() {
        return (int) ((this.value ^ 71) ^ this.timestamp);
    }

    public boolean equals(Object o) {
        if (o instanceof Measurement) {
            Measurement m = (Measurement) o;
            return this.timestamp == m.timestamp && this.value == m.value;
        }
        return super.equals(o);
    }
}
