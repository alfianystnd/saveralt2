package com.github.pfichtner.durationformatter;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public final class TimeValues implements Iterable<Bucket> {
    private final Bucket[] buckets = initialize();
    private static final List<TimeUnit> timeUnits = TimeUnits.timeUnits;
    private static final Map<TimeUnit, Long> maxValues = TimeUnits.maxValues;

    /* loaded from: classes.dex */
    public static class Bucket {
        private final long maxValue;
        private final Bucket previous;
        private final TimeUnit timeUnit;
        private long value;
        private boolean visible = true;

        Bucket(Bucket previous, TimeUnit timeUnit, long maxValue) {
            this.previous = previous;
            this.timeUnit = timeUnit;
            this.maxValue = maxValue;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addToValue(long toadd) {
            Bucket bucket = this;
            while (true) {
                long newValue = bucket.value + toadd;
                bucket.value = newValue % bucket.maxValue;
                long j = newValue - bucket.value;
                if (j > 0 && bucket.previous != null) {
                    Bucket bucket2 = bucket.previous;
                    toadd = bucket.previous.timeUnit.convert(j, bucket.timeUnit);
                    bucket = bucket2;
                } else {
                    return;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public final void pushLeftRounded() {
            long half = this.maxValue / 2;
            if (this.value + half >= this.maxValue) {
                addToValue(half);
            } else {
                this.value = 0L;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public final void pollFromLeft() {
            if (this.previous != null) {
                this.previous.pollFromLeft();
                this.value += this.timeUnit.convert(this.previous.value, this.previous.timeUnit);
                this.previous.value = 0L;
            }
        }

        public final long getValue() {
            return this.value;
        }

        public final TimeUnit getTimeUnit() {
            return this.timeUnit;
        }

        public final boolean isVisible() {
            return this.visible;
        }

        public final void setVisible(boolean visible) {
            this.visible = visible;
        }

        public final String toString() {
            return "Bucket [timeUnit=" + this.timeUnit + ", value=" + this.value + ", visible=" + this.visible + "]";
        }
    }

    public TimeValues() {
    }

    public TimeValues(long value, TimeUnit timeUnit) {
        getBucket(timeUnit).addToValue(value);
    }

    public final Bucket getBucket(TimeUnit timeUnit) {
        return this.buckets[bucketIdx(timeUnit)];
    }

    private static int bucketIdx(TimeUnit timeUnit) {
        return timeUnits.indexOf(timeUnit);
    }

    private static Bucket[] initialize() {
        Bucket[] buckets = new Bucket[timeUnits.size()];
        Bucket previous = null;
        for (int i = 0; i < timeUnits.size(); i++) {
            TimeUnit timeUnit = timeUnits.get(i);
            buckets[i] = new Bucket(previous, timeUnit, maxValues.get(timeUnit).longValue());
            previous = buckets[i];
        }
        return buckets;
    }

    @Override // java.lang.Iterable
    public final Iterator<Bucket> iterator() {
        return Arrays.asList(this.buckets).iterator();
    }

    public final Iterable<Bucket> sequence(TimeUnit timeUnit1, TimeUnit timeUnit2) {
        int startIdx = bucketIdx(timeUnit1);
        int endIdx = bucketIdx(timeUnit2);
        return startIdx <= endIdx ? Arrays.asList(this.buckets).subList(startIdx, endIdx) : new ReverseIterable(Arrays.asList(this.buckets).subList(endIdx + 1, startIdx + 1));
    }

    public final Iterable<Bucket> sequenceInclude(TimeUnit timeUnit1, TimeUnit timeUnit2) {
        int startIdx = bucketIdx(timeUnit1);
        int endIdx = bucketIdx(timeUnit2);
        return startIdx <= endIdx ? Arrays.asList(this.buckets).subList(startIdx, endIdx + 1) : new ReverseIterable(Arrays.asList(this.buckets).subList(endIdx, startIdx + 1));
    }

    public final String toString() {
        return "Buckets [buckets=" + Arrays.toString(this.buckets) + "]";
    }
}
