package org.apache.commons.lang3;

/* loaded from: classes19.dex */
public final class LongRange extends NumberRange<Long> {
    private static final long serialVersionUID = 1;

    /* renamed from: of */
    public static LongRange m905of(long fromInclusive, long toInclusive) {
        return m906of(Long.valueOf(fromInclusive), Long.valueOf(toInclusive));
    }

    /* renamed from: of */
    public static LongRange m906of(Long fromInclusive, Long toInclusive) {
        return new LongRange(fromInclusive, toInclusive);
    }

    private LongRange(Long number1, Long number2) {
        super(number1, number2, null);
    }
}
