package org.apache.commons.lang3.builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import p010j$.lang.Iterable;
import p010j$.util.Objects;
import p010j$.util.function.Consumer$CC;

/* loaded from: classes19.dex */
public class DiffBuilder<T> implements org.apache.commons.lang3.builder.Builder<DiffResult<T>> {
    static final String TO_STRING_FORMAT = "%s differs from %s";
    private final List<Diff<?>> diffs;
    private final boolean equals;
    private final T left;
    private final T right;
    private final ToStringStyle style;
    private final String toStringFormat;

    /* loaded from: classes19.dex */
    public static final class Builder<T> {
        private T left;
        private T right;
        private ToStringStyle style;
        private boolean testObjectsEquals = true;
        private String toStringFormat = DiffBuilder.TO_STRING_FORMAT;

        public DiffBuilder<T> build() {
            return new DiffBuilder<>(this.left, this.right, this.style, this.testObjectsEquals, this.toStringFormat);
        }

        public Builder<T> setLeft(T left) {
            this.left = left;
            return this;
        }

        public Builder<T> setRight(T right) {
            this.right = right;
            return this;
        }

        public Builder<T> setStyle(ToStringStyle style) {
            this.style = style != null ? style : ToStringStyle.DEFAULT_STYLE;
            return this;
        }

        public Builder<T> setTestObjectsEquals(boolean testObjectsEquals) {
            this.testObjectsEquals = testObjectsEquals;
            return this;
        }

        public Builder<T> setToStringFormat(String toStringFormat) {
            this.toStringFormat = toStringFormat != null ? toStringFormat : DiffBuilder.TO_STRING_FORMAT;
            return this;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes19.dex */
    public static final class SDiff<T> extends Diff<T> {
        private static final long serialVersionUID = 1;
        private final transient Supplier<T> leftSupplier;
        private final transient Supplier<T> rightSupplier;

        private SDiff(String fieldName, Supplier<T> leftSupplier, Supplier<T> rightSupplier, Class<T> type) {
            super(fieldName, type);
            this.leftSupplier = (Supplier) Objects.requireNonNull(leftSupplier);
            this.rightSupplier = (Supplier) Objects.requireNonNull(rightSupplier);
        }

        @Override // org.apache.commons.lang3.tuple.Pair
        public T getLeft() {
            return this.leftSupplier.get();
        }

        @Override // org.apache.commons.lang3.tuple.Pair
        public T getRight() {
            return this.rightSupplier.get();
        }
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    @Deprecated
    public DiffBuilder(T left, T right, ToStringStyle style) {
        this(left, right, style, true);
    }

    @Deprecated
    public DiffBuilder(T left, T right, ToStringStyle style, boolean testObjectsEquals) {
        this(left, right, style, testObjectsEquals, TO_STRING_FORMAT);
    }

    private DiffBuilder(T t, T t2, ToStringStyle toStringStyle, boolean z, String str) {
        this.left = (T) Objects.requireNonNull(t, "left");
        this.right = (T) Objects.requireNonNull(t2, "right");
        this.diffs = new ArrayList();
        this.toStringFormat = str;
        this.style = toStringStyle != null ? toStringStyle : ToStringStyle.DEFAULT_STYLE;
        this.equals = z && Objects.equals(t, t2);
    }

    private <F> DiffBuilder<T> add(String fieldName, Supplier<F> left, Supplier<F> right, Class<F> type) {
        this.diffs.add(new SDiff(fieldName, left, right, type));
        return this;
    }

    public DiffBuilder<T> append(String fieldName, final boolean lhs, final boolean rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda5
            @Override // java.util.function.Supplier
            public final Object get() {
                Boolean valueOf;
                valueOf = Boolean.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda6
            @Override // java.util.function.Supplier
            public final Object get() {
                Boolean valueOf;
                valueOf = Boolean.valueOf(rhs);
                return valueOf;
            }
        }, Boolean.class);
    }

    public DiffBuilder<T> append(String fieldName, final boolean[] lhs, final boolean[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda24
            @Override // java.util.function.Supplier
            public final Object get() {
                Boolean[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda25
            @Override // java.util.function.Supplier
            public final Object get() {
                Boolean[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Boolean[].class);
    }

    public DiffBuilder<T> append(String fieldName, final byte lhs, final byte rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda15
            @Override // java.util.function.Supplier
            public final Object get() {
                Byte valueOf;
                valueOf = Byte.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda16
            @Override // java.util.function.Supplier
            public final Object get() {
                Byte valueOf;
                valueOf = Byte.valueOf(rhs);
                return valueOf;
            }
        }, Byte.class);
    }

    public DiffBuilder<T> append(String fieldName, final byte[] lhs, final byte[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda12
            @Override // java.util.function.Supplier
            public final Object get() {
                Byte[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda13
            @Override // java.util.function.Supplier
            public final Object get() {
                Byte[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Byte[].class);
    }

    public DiffBuilder<T> append(String fieldName, final char lhs, final char rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda1
            @Override // java.util.function.Supplier
            public final Object get() {
                Character valueOf;
                valueOf = Character.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda2
            @Override // java.util.function.Supplier
            public final Object get() {
                Character valueOf;
                valueOf = Character.valueOf(rhs);
                return valueOf;
            }
        }, Character.class);
    }

    public DiffBuilder<T> append(String fieldName, final char[] lhs, final char[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda9
            @Override // java.util.function.Supplier
            public final Object get() {
                Character[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda10
            @Override // java.util.function.Supplier
            public final Object get() {
                Character[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Character[].class);
    }

    public DiffBuilder<T> append(final String fieldName, DiffResult<?> diffResult) {
        Objects.requireNonNull(diffResult, "diffResult");
        if (this.equals) {
            return this;
        }
        Iterable.EL.forEach(diffResult.getDiffs(), new Consumer() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda14
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                DiffBuilder.this.m2857lambda$append$12$orgapachecommonslang3builderDiffBuilder(fieldName, (Diff) obj);
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        });
        return this;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$append$12$org-apache-commons-lang3-builder-DiffBuilder, reason: not valid java name */
    public /* synthetic */ void m2857lambda$append$12$orgapachecommonslang3builderDiffBuilder(String fieldName, Diff diff) {
        append(fieldName + "." + diff.getFieldName(), diff.getLeft(), diff.getRight());
    }

    public DiffBuilder<T> append(String fieldName, final double lhs, final double rhs) {
        if (this.equals || Double.doubleToLongBits(lhs) == Double.doubleToLongBits(rhs)) {
            return this;
        }
        return add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda31
            @Override // java.util.function.Supplier
            public final Object get() {
                Double valueOf;
                valueOf = Double.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda32
            @Override // java.util.function.Supplier
            public final Object get() {
                Double valueOf;
                valueOf = Double.valueOf(rhs);
                return valueOf;
            }
        }, Double.class);
    }

    public DiffBuilder<T> append(String fieldName, final double[] lhs, final double[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda26
            @Override // java.util.function.Supplier
            public final Object get() {
                Double[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda27
            @Override // java.util.function.Supplier
            public final Object get() {
                Double[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Double[].class);
    }

    public DiffBuilder<T> append(String fieldName, final float lhs, final float rhs) {
        if (this.equals || Float.floatToIntBits(lhs) == Float.floatToIntBits(rhs)) {
            return this;
        }
        return add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda33
            @Override // java.util.function.Supplier
            public final Object get() {
                Float valueOf;
                valueOf = Float.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda34
            @Override // java.util.function.Supplier
            public final Object get() {
                Float valueOf;
                valueOf = Float.valueOf(rhs);
                return valueOf;
            }
        }, Float.class);
    }

    public DiffBuilder<T> append(String fieldName, final float[] lhs, final float[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda17
            @Override // java.util.function.Supplier
            public final Object get() {
                Float[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda18
            @Override // java.util.function.Supplier
            public final Object get() {
                Float[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Float[].class);
    }

    public DiffBuilder<T> append(String fieldName, final int lhs, final int rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda21
            @Override // java.util.function.Supplier
            public final Object get() {
                Integer valueOf;
                valueOf = Integer.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda23
            @Override // java.util.function.Supplier
            public final Object get() {
                Integer valueOf;
                valueOf = Integer.valueOf(rhs);
                return valueOf;
            }
        }, Integer.class);
    }

    public DiffBuilder<T> append(String fieldName, final int[] lhs, final int[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda28
            @Override // java.util.function.Supplier
            public final Object get() {
                Integer[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda29
            @Override // java.util.function.Supplier
            public final Object get() {
                Integer[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Integer[].class);
    }

    public DiffBuilder<T> append(String fieldName, final long lhs, final long rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda7
            @Override // java.util.function.Supplier
            public final Object get() {
                Long valueOf;
                valueOf = Long.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda8
            @Override // java.util.function.Supplier
            public final Object get() {
                Long valueOf;
                valueOf = Long.valueOf(rhs);
                return valueOf;
            }
        }, Long.class);
    }

    public DiffBuilder<T> append(String fieldName, final long[] lhs, final long[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda3
            @Override // java.util.function.Supplier
            public final Object get() {
                Long[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda4
            @Override // java.util.function.Supplier
            public final Object get() {
                Long[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Long[].class);
    }

    public DiffBuilder<T> append(String fieldName, final Object lhs, final Object rhs) {
        if (this.equals || lhs == rhs) {
            return this;
        }
        Object test = lhs != null ? lhs : rhs;
        if (!ObjectUtils.isArray(test)) {
            return Objects.equals(lhs, rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda19
                @Override // java.util.function.Supplier
                public final Object get() {
                    return DiffBuilder.lambda$append$29(lhs);
                }
            }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda20
                @Override // java.util.function.Supplier
                public final Object get() {
                    return DiffBuilder.lambda$append$30(rhs);
                }
            }, Object.class);
        }
        if (test instanceof boolean[]) {
            return append(fieldName, (boolean[]) lhs, (boolean[]) rhs);
        }
        if (test instanceof byte[]) {
            return append(fieldName, (byte[]) lhs, (byte[]) rhs);
        }
        if (test instanceof char[]) {
            return append(fieldName, (char[]) lhs, (char[]) rhs);
        }
        if (test instanceof double[]) {
            return append(fieldName, (double[]) lhs, (double[]) rhs);
        }
        if (test instanceof float[]) {
            return append(fieldName, (float[]) lhs, (float[]) rhs);
        }
        if (test instanceof int[]) {
            return append(fieldName, (int[]) lhs, (int[]) rhs);
        }
        if (test instanceof long[]) {
            return append(fieldName, (long[]) lhs, (long[]) rhs);
        }
        if (test instanceof short[]) {
            return append(fieldName, (short[]) lhs, (short[]) rhs);
        }
        return append(fieldName, (Object[]) lhs, (Object[]) rhs);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ Object lambda$append$29(Object lhs) {
        return lhs;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ Object lambda$append$30(Object rhs) {
        return rhs;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ Object[] lambda$append$31(Object[] lhs) {
        return lhs;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ Object[] lambda$append$32(Object[] rhs) {
        return rhs;
    }

    public DiffBuilder<T> append(String fieldName, final Object[] lhs, final Object[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                return DiffBuilder.lambda$append$31(lhs);
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda11
            @Override // java.util.function.Supplier
            public final Object get() {
                return DiffBuilder.lambda$append$32(rhs);
            }
        }, Object[].class);
    }

    public DiffBuilder<T> append(String fieldName, final short lhs, final short rhs) {
        return (this.equals || lhs == rhs) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda35
            @Override // java.util.function.Supplier
            public final Object get() {
                Short valueOf;
                valueOf = Short.valueOf(lhs);
                return valueOf;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda36
            @Override // java.util.function.Supplier
            public final Object get() {
                Short valueOf;
                valueOf = Short.valueOf(rhs);
                return valueOf;
            }
        }, Short.class);
    }

    public DiffBuilder<T> append(String fieldName, final short[] lhs, final short[] rhs) {
        return (this.equals || Arrays.equals(lhs, rhs)) ? this : add(fieldName, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda22
            @Override // java.util.function.Supplier
            public final Object get() {
                Short[] object;
                object = ArrayUtils.toObject(lhs);
                return object;
            }
        }, new Supplier() { // from class: org.apache.commons.lang3.builder.DiffBuilder$$ExternalSyntheticLambda30
            @Override // java.util.function.Supplier
            public final Object get() {
                Short[] object;
                object = ArrayUtils.toObject(rhs);
                return object;
            }
        }, Short[].class);
    }

    @Override // org.apache.commons.lang3.builder.Builder
    public DiffResult<T> build() {
        return new DiffResult<>(this.left, this.right, this.diffs, this.style, this.toStringFormat);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public T getLeft() {
        return this.left;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public T getRight() {
        return this.right;
    }
}
