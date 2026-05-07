package com.github.mikephil.charting.highlight;

/* loaded from: classes.dex */
public final class Range {
    public float from;

    /* renamed from: to */
    public float f204to;

    public Range(float from, float to) {
        this.from = from;
        this.f204to = to;
    }

    public boolean contains(float value) {
        if (value > this.from && value <= this.f204to) {
            return true;
        }
        return false;
    }

    public boolean isLarger(float value) {
        return value > this.f204to;
    }

    public boolean isSmaller(float value) {
        return value < this.from;
    }
}
