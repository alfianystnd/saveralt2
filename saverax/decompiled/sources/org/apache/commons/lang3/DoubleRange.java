package org.apache.commons.lang3;

/* loaded from: classes19.dex */
public final class DoubleRange extends NumberRange<Double> {
    private static final long serialVersionUID = 1;

    /* renamed from: of */
    public static DoubleRange m901of(double fromInclusive, double toInclusive) {
        return m902of(Double.valueOf(fromInclusive), Double.valueOf(toInclusive));
    }

    /* renamed from: of */
    public static DoubleRange m902of(Double fromInclusive, Double toInclusive) {
        return new DoubleRange(fromInclusive, toInclusive);
    }

    private DoubleRange(Double number1, Double number2) {
        super(number1, number2, null);
    }
}
