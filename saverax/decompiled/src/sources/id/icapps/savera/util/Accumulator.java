package id.icapps.savera.util;

/* loaded from: classes3.dex */
public class Accumulator {
    private int count;
    private double min = Double.MAX_VALUE;
    private double max = -1.7976931348623157E308d;
    private double sum = 0.0d;

    public void add(double value) {
        this.sum += value;
        this.count++;
        if (value > this.max) {
            this.max = value;
        }
        if (value < this.min) {
            this.min = value;
        }
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public double getSum() {
        return this.sum;
    }

    public int getCount() {
        return this.count;
    }

    public double getAverage() {
        if (this.count > 0) {
            return this.sum / this.count;
        }
        return 0.0d;
    }
}
