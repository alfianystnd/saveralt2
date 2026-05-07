package org.apache.commons.lang3;

/* loaded from: classes19.dex */
public final class IntegerRange extends NumberRange<Integer> {
    private static final long serialVersionUID = 1;

    /* renamed from: of */
    public static IntegerRange m903of(int fromInclusive, int toInclusive) {
        return m904of(Integer.valueOf(fromInclusive), Integer.valueOf(toInclusive));
    }

    /* renamed from: of */
    public static IntegerRange m904of(Integer fromInclusive, Integer toInclusive) {
        return new IntegerRange(fromInclusive, toInclusive);
    }

    private IntegerRange(Integer number1, Integer number2) {
        super(number1, number2, null);
    }
}
