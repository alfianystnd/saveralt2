package org.ahocorasick.interval;

/* loaded from: classes19.dex */
public class Interval implements Intervalable {
    private final int end;
    private final int start;

    public Interval(int start, int end) {
        this.start = start;
        this.end = end;
    }

    @Override // org.ahocorasick.interval.Intervalable
    public int getStart() {
        return this.start;
    }

    @Override // org.ahocorasick.interval.Intervalable
    public int getEnd() {
        return this.end;
    }

    @Override // org.ahocorasick.interval.Intervalable
    public int size() {
        return (this.end - this.start) + 1;
    }

    public boolean overlapsWith(Interval other) {
        return this.start <= other.getEnd() && this.end >= other.getStart();
    }

    public boolean overlapsWith(int point) {
        return this.start <= point && point <= this.end;
    }

    public boolean equals(Object o) {
        if (!(o instanceof Intervalable)) {
            return false;
        }
        Intervalable other = (Intervalable) o;
        return this.start == other.getStart() && this.end == other.getEnd();
    }

    public int hashCode() {
        return (this.start % 100) + (this.end % 100);
    }

    @Override // java.lang.Comparable
    public int compareTo(Object o) {
        if (!(o instanceof Intervalable)) {
            return -1;
        }
        Intervalable other = (Intervalable) o;
        int comparison = this.start - other.getStart();
        return comparison != 0 ? comparison : this.end - other.getEnd();
    }

    public String toString() {
        return this.start + ":" + this.end;
    }
}
