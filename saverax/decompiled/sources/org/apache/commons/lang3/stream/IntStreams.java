package org.apache.commons.lang3.stream;

import p010j$.util.stream.IntStream;

/* loaded from: classes19.dex */
public class IntStreams {
    public static IntStream range(int endExclusive) {
        return IntStream.CC.range(0, endExclusive);
    }

    public static IntStream rangeClosed(int endInclusive) {
        return IntStream.CC.rangeClosed(0, endInclusive);
    }

    @Deprecated
    public IntStreams() {
    }
}
