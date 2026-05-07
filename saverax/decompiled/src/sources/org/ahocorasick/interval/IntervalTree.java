package org.ahocorasick.interval;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/* loaded from: classes19.dex */
public class IntervalTree {
    private final IntervalNode rootNode;

    public IntervalTree(List<Intervalable> intervals) {
        this.rootNode = new IntervalNode(intervals);
    }

    public List<Intervalable> removeOverlaps(List<Intervalable> intervals) {
        Collections.sort(intervals, new IntervalableComparatorBySize());
        Set<Intervalable> removeIntervals = new TreeSet<>();
        for (Intervalable interval : intervals) {
            if (!removeIntervals.contains(interval)) {
                removeIntervals.addAll(findOverlaps(interval));
            }
        }
        for (Intervalable removeInterval : removeIntervals) {
            intervals.remove(removeInterval);
        }
        Collections.sort(intervals, new IntervalableComparatorByPosition());
        return intervals;
    }

    public List<Intervalable> findOverlaps(Intervalable interval) {
        return this.rootNode.findOverlaps(interval);
    }
}
