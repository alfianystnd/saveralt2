package org.ahocorasick.interval;

import java.util.Comparator;

/* loaded from: classes19.dex */
public class IntervalableComparatorBySize implements Comparator<Intervalable> {
    @Override // java.util.Comparator
    public int compare(Intervalable intervalable, Intervalable intervalable2) {
        int comparison = intervalable2.size() - intervalable.size();
        if (comparison == 0) {
            return intervalable.getStart() - intervalable2.getStart();
        }
        return comparison;
    }
}
