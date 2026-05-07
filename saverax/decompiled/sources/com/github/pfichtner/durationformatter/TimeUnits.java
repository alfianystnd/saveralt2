package com.github.pfichtner.durationformatter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import p010j$.util.DesugarCollections;

/* loaded from: classes.dex */
final class TimeUnits {
    public static final Map<TimeUnit, Long> maxValues;
    public static final List<TimeUnit> timeUnits;

    static {
        ArrayList arrayList = new ArrayList(Arrays.asList(TimeUnit.values()));
        Collections.sort(arrayList, Collections.reverseOrder());
        List<TimeUnit> unmodifiableList = DesugarCollections.unmodifiableList(arrayList);
        timeUnits = unmodifiableList;
        maxValues = DesugarCollections.unmodifiableMap(maxValuesFor(unmodifiableList));
    }

    private static Map<TimeUnit, Long> maxValuesFor(List<TimeUnit> list) {
        Map<TimeUnit, Long> maxValues2 = new HashMap<>(list.size());
        TimeUnit previous = null;
        for (TimeUnit timeUnit : list) {
            Long maxValue = Long.valueOf(previous == null ? Long.MAX_VALUE : timeUnit.convert(1L, previous));
            maxValues2.put(timeUnit, maxValue);
            previous = timeUnit;
        }
        return maxValues2;
    }
}
