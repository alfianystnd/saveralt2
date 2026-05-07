package com.github.pfichtner.durationformatter;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import com.github.pfichtner.durationformatter.TimeValues;
import com.google.android.material.timepicker.TimeModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.StringUtils;
import p010j$.util.DesugarCollections;

/* loaded from: classes.dex */
public interface DurationFormatter {
    public static final DurationFormatter DIGITS = Builder.DIGITS.build();
    public static final DurationFormatter SYMBOLS = Builder.SYMBOLS.build();

    /* loaded from: classes.dex */
    public interface Strategy {
        public static final Strategy NULL = new Strategy() { // from class: com.github.pfichtner.durationformatter.DurationFormatter.Strategy.1
            @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
            public final TimeValues apply(TimeValues values) {
                return values;
            }
        };

        TimeValues apply(TimeValues timeValues);
    }

    /* loaded from: classes.dex */
    public enum SuppressZeros {
        LEADING,
        TRAILING,
        MIDDLE
    }

    String format(long j, TimeUnit timeUnit);

    String formatMillis(long j);

    /* loaded from: classes.dex */
    public static class StrategyBuilder {
        private List<Strategy> strategies = new ArrayList();

        public StrategyBuilder add(Strategy strategy) {
            this.strategies.add(strategy);
            return this;
        }

        public Strategy build() {
            return new ComposedStrategy(this.strategies);
        }
    }

    /* loaded from: classes.dex */
    public static class ComposedStrategy implements Strategy {
        private List<Strategy> strategies;

        ComposedStrategy(List<Strategy> strategies) {
            this.strategies = strategies;
        }

        @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
        public TimeValues apply(TimeValues result) {
            Iterator i$ = this.strategies.iterator();
            while (i$.hasNext()) {
                result = i$.next().apply(result);
            }
            return result;
        }
    }

    /* loaded from: classes.dex */
    public static class Builder implements Cloneable {
        private static final Builder BASE;
        private static final EnumSet<SuppressZeros> DEFAULT_SUPPRESS_MODE = EnumSet.noneOf(SuppressZeros.class);
        public static final Builder DIGITS;
        public static final Builder SYMBOLS;
        private int maximumAmountOfUnitsToShow = Integer.MAX_VALUE;
        private String separator = ":";
        private String valueSymbolSeparator = "";
        private TimeUnit minimum = TimeUnit.MILLISECONDS;
        private TimeUnit maximum = TimeUnit.HOURS;
        private boolean round = true;
        private Set<SuppressZeros> suppressZeros = DEFAULT_SUPPRESS_MODE;
        private Map<TimeUnit, String> formats = new HashMap();
        private Map<TimeUnit, String> symbols = new HashMap();

        static {
            Builder maximum = new Builder().minimum(TimeUnit.SECONDS).maximum(TimeUnit.HOURS);
            BASE = maximum;
            DIGITS = maximum;
            SYMBOLS = BASE.separator(StringUtils.SPACE).format(TimeModel.NUMBER_FORMAT).symbol(TimeUnit.NANOSECONDS, "ns").symbol(TimeUnit.MICROSECONDS, "μs").symbol(TimeUnit.MILLISECONDS, "ms").symbol(TimeUnit.SECONDS, "s").symbol(TimeUnit.MINUTES, "min").symbol(TimeUnit.HOURS, "h").symbol(TimeUnit.DAYS, DateTokenConverter.CONVERTER_KEY);
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: classes.dex */
        public static class DefaultDurationFormatter implements DurationFormatter {
            private final Map<TimeUnit, String> formats;
            private final String separator;
            private final Strategy strategy;
            private final Map<TimeUnit, String> symbols;
            private final String valueSymbolSeparator;

            /* loaded from: classes.dex */
            private static class SetUnusedTimeUnitsInvisibleStrategy implements Strategy {
                private final TimeUnit maximum;
                private final TimeUnit minimum;

                public SetUnusedTimeUnitsInvisibleStrategy(TimeUnit minimum, TimeUnit maximum) {
                    this.minimum = minimum;
                    this.maximum = maximum;
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    Iterator i$ = values.iterator();
                    while (i$.hasNext()) {
                        TimeValues.Bucket next = i$.next();
                        TimeUnit timeUnit = next.getTimeUnit();
                        boolean z = true;
                        boolean b1 = timeUnit.compareTo(this.minimum) >= 0;
                        boolean b2 = timeUnit.compareTo(this.maximum) <= 0;
                        if (!b1 || !b2) {
                            z = false;
                        }
                        next.setVisible(z);
                    }
                    return values;
                }
            }

            /* loaded from: classes.dex */
            private static abstract class RemoveZerosStrategy implements Strategy {
                private final TimeUnit maximum;
                private final TimeUnit minimum;

                public RemoveZerosStrategy(TimeUnit minimum, TimeUnit maximum) {
                    this.minimum = minimum;
                    this.maximum = maximum;
                }

                protected final TimeUnit getMinimum() {
                    return this.minimum;
                }

                protected final TimeUnit getMaximum() {
                    return this.maximum;
                }

                protected static TimeValues removeZeros(TimeValues values, Iterable<TimeValues.Bucket> buckets) {
                    for (TimeValues.Bucket bucket : buckets) {
                        if (bucket.isVisible() && bucket.getValue() != 0) {
                            break;
                        }
                        bucket.setVisible(false);
                    }
                    return values;
                }
            }

            /* loaded from: classes.dex */
            private static class RemoveLeadingZerosStrategy extends RemoveZerosStrategy {
                public RemoveLeadingZerosStrategy(TimeUnit minimum, TimeUnit maximum) {
                    super(minimum, maximum);
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    return removeZeros(values, values.sequence(getMaximum(), getMinimum()));
                }
            }

            /* loaded from: classes.dex */
            private static class RemoveTrailingZerosStrategy extends RemoveZerosStrategy {
                public RemoveTrailingZerosStrategy(TimeUnit minimum, TimeUnit maximum) {
                    super(minimum, maximum);
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    return removeZeros(values, values.sequence(getMinimum(), getMaximum()));
                }
            }

            /* loaded from: classes.dex */
            private static class RemoveMiddleZerosStrategy extends RemoveZerosStrategy {
                public RemoveMiddleZerosStrategy(TimeUnit minimum, TimeUnit maximum) {
                    super(minimum, maximum);
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    TimeUnit firstNonZero = findFirstVisibleNonZero(values.sequence(getMaximum(), getMinimum()));
                    TimeUnit lastNonZero = findFirstVisibleNonZero(values.sequence(getMinimum(), getMaximum()));
                    if (firstNonZero != null && lastNonZero != null) {
                        for (TimeValues.Bucket bucket : values.sequenceInclude(firstNonZero, lastNonZero)) {
                            if (bucket.isVisible() && bucket.getValue() == 0) {
                                bucket.setVisible(false);
                            }
                        }
                    }
                    return values;
                }

                private static TimeUnit findFirstVisibleNonZero(Iterable<TimeValues.Bucket> buckets) {
                    for (TimeValues.Bucket bucket : buckets) {
                        if (bucket.isVisible() && bucket.getValue() != 0) {
                            return bucket.getTimeUnit();
                        }
                    }
                    return null;
                }
            }

            /* loaded from: classes.dex */
            private static class LimitStrategy implements Strategy {
                private final int limit;

                public LimitStrategy(int limit) {
                    this.limit = limit;
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    int visibles = 0;
                    Iterator i$ = values.iterator();
                    while (i$.hasNext()) {
                        TimeValues.Bucket bucket = i$.next();
                        boolean z = bucket.isVisible() && visibles < this.limit;
                        boolean visible = z;
                        if (z) {
                            visibles++;
                        }
                        bucket.setVisible(visible);
                    }
                    return values;
                }
            }

            /* loaded from: classes.dex */
            private static class RoundingStrategy implements Strategy {
                private RoundingStrategy() {
                }

                /* synthetic */ RoundingStrategy(byte b) {
                    this();
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    boolean visibleFound = false;
                    Iterator i$ = values.iterator();
                    while (true) {
                        if (!i$.hasNext()) {
                            break;
                        }
                        TimeValues.Bucket bucket = i$.next();
                        boolean bucketIsVisible = bucket.isVisible();
                        if (!bucketIsVisible && visibleFound) {
                            bucket.pushLeftRounded();
                            break;
                        }
                        visibleFound |= bucketIsVisible;
                    }
                    return values;
                }
            }

            /* loaded from: classes.dex */
            private static class PullFromLeftStrategy implements Strategy {
                private PullFromLeftStrategy() {
                }

                /* synthetic */ PullFromLeftStrategy(byte b) {
                    this();
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    Iterator i$ = values.iterator();
                    while (true) {
                        if (!i$.hasNext()) {
                            break;
                        }
                        TimeValues.Bucket bucket = i$.next();
                        if (bucket.isVisible()) {
                            bucket.pollFromLeft();
                            break;
                        }
                    }
                    return values;
                }
            }

            /* loaded from: classes.dex */
            private static class SetAtLeastOneBucketVisibleStrategy implements Strategy {
                private final TimeUnit minimum;

                public SetAtLeastOneBucketVisibleStrategy(TimeUnit minimum) {
                    this.minimum = minimum;
                }

                @Override // com.github.pfichtner.durationformatter.DurationFormatter.Strategy
                public final TimeValues apply(TimeValues values) {
                    Iterator i$ = values.iterator();
                    while (i$.hasNext()) {
                        if (i$.next().isVisible()) {
                            return values;
                        }
                    }
                    values.getBucket(this.minimum).setVisible(true);
                    return values;
                }
            }

            public DefaultDurationFormatter(Builder builder) {
                byte b = 0;
                Builder.checkState(builder.minimum.compareTo(builder.maximum) <= 0, "maximum must not be smaller than minimum");
                int idxMin = Builder.indexOf(TimeUnits.timeUnits, builder.minimum);
                int idxMax = Builder.indexOf(TimeUnits.timeUnits, builder.maximum);
                Builder.checkState(idxMin > idxMax, "min must not be greater than max");
                this.separator = builder.separator;
                this.valueSymbolSeparator = builder.valueSymbolSeparator;
                StrategyBuilder add = new StrategyBuilder().add(new SetUnusedTimeUnitsInvisibleStrategy(builder.minimum, builder.maximum));
                add = builder.suppressZeros.contains(SuppressZeros.LEADING) ? add.add(new RemoveLeadingZerosStrategy(builder.minimum, builder.maximum)) : add;
                add = builder.suppressZeros.contains(SuppressZeros.TRAILING) ? add.add(new RemoveTrailingZerosStrategy(builder.minimum, builder.maximum)) : add;
                add = builder.suppressZeros.contains(SuppressZeros.MIDDLE) ? add.add(new RemoveMiddleZerosStrategy(builder.minimum, builder.maximum)) : add;
                add = builder.maximumAmountOfUnitsToShow > 0 ? add.add(new LimitStrategy(builder.maximumAmountOfUnitsToShow)) : add;
                this.strategy = (builder.round ? add.add(new RoundingStrategy(b)) : add).add(new PullFromLeftStrategy(b)).add(new SetAtLeastOneBucketVisibleStrategy(builder.minimum)).build();
                this.formats = DesugarCollections.unmodifiableMap(createFormats(builder, idxMin, idxMax));
                this.symbols = DesugarCollections.unmodifiableMap(new HashMap(builder.symbols));
            }

            private static Map<TimeUnit, String> createFormats(Builder builder, int idxMin, int idxMax) {
                Map<TimeUnit, String> formats = new HashMap<>((Map<? extends TimeUnit, ? extends String>) builder.formats);
                for (TimeUnit timeUnit : TimeUnits.timeUnits.subList(idxMax, idxMin + 1)) {
                    String format = (String) builder.formats.get(timeUnit);
                    if (format == null) {
                        format = Builder.formatFor(timeUnit);
                    }
                    formats.put(timeUnit, format);
                }
                return formats;
            }

            @Override // com.github.pfichtner.durationformatter.DurationFormatter
            public final String formatMillis(long value) {
                return format(value, TimeUnit.MILLISECONDS);
            }

            @Override // com.github.pfichtner.durationformatter.DurationFormatter
            public final String format(long longVal, TimeUnit timeUnit) {
                TimeValues apply = this.strategy.apply(new TimeValues(longVal, timeUnit));
                StringBuilder sb = new StringBuilder();
                Iterator<TimeValues.Bucket> it = apply.iterator();
                while (it.hasNext()) {
                    TimeValues.Bucket next = it.next();
                    if (next.isVisible()) {
                        long value = next.getValue();
                        TimeUnit timeUnit2 = next.getTimeUnit();
                        String str = this.formats.get(timeUnit2);
                        String str2 = this.symbols.get(timeUnit2);
                        String format = String.format(str, Long.valueOf(value));
                        if (str2 != null) {
                            format = format + this.valueSymbolSeparator + str2;
                        }
                        sb.append(format).append(this.separator);
                    }
                }
                int length = sb.length();
                return length == 0 ? "" : sb.delete(length - this.separator.length(), length).toString();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static String formatFor(TimeUnit timeUnit) {
            int i = timeUnit == TimeUnit.DAYS ? 2 : String.valueOf(TimeUnits.maxValues.get(timeUnit).longValue() - 1).length();
            return "%0" + i + DateTokenConverter.CONVERTER_KEY;
        }

        public DurationFormatter build() {
            return new DefaultDurationFormatter(this);
        }

        public Builder maximum(TimeUnit maximum) {
            Builder clone = m1088clone();
            clone.maximum = maximum;
            return clone;
        }

        public Builder minimum(TimeUnit minimum) {
            Builder clone = m1088clone();
            clone.minimum = minimum;
            return clone;
        }

        public Builder useOnly(TimeUnit timeUnit) {
            return minimum(timeUnit).maximum(timeUnit);
        }

        public Builder round(boolean round) {
            Builder clone = m1088clone();
            clone.round = round;
            return clone;
        }

        public Builder separator(String separator) {
            Builder clone = m1088clone();
            clone.separator = separator;
            return clone;
        }

        public Builder valueSymbolSeparator(String valueSymbolSeparator) {
            Builder clone = m1088clone();
            clone.valueSymbolSeparator = valueSymbolSeparator;
            return clone;
        }

        public Builder format(String format) {
            Builder clone = m1088clone();
            for (TimeUnit timeUnit : TimeUnits.timeUnits) {
                clone = clone.format(timeUnit, format);
            }
            return clone;
        }

        public Builder format(TimeUnit timeUnit, String format) {
            Builder clone = m1088clone();
            clone.formats.put(timeUnit, format);
            return clone;
        }

        public Builder symbol(TimeUnit timeUnit, String symbol) {
            Builder clone = m1088clone();
            clone.symbols.put(timeUnit, symbol);
            return clone;
        }

        public Builder suppressZeros(SuppressZeros suppressZeros) {
            return suppressZeros(suppressZeros == null ? DEFAULT_SUPPRESS_MODE : EnumSet.of(suppressZeros));
        }

        public Builder suppressZeros(SuppressZeros... suppressZeros) {
            return suppressZeros(Arrays.asList(suppressZeros));
        }

        public Builder suppressZeros(Collection<SuppressZeros> suppressZeros) {
            Builder clone = m1088clone();
            clone.suppressZeros = suppressZeros == null ? DEFAULT_SUPPRESS_MODE : EnumSet.copyOf((Collection) suppressZeros);
            return clone;
        }

        public Builder maximumAmountOfUnitsToShow(int maximumAmountOfUnitsToShow) {
            Builder clone = m1088clone();
            clone.maximumAmountOfUnitsToShow = maximumAmountOfUnitsToShow;
            return clone;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: clone, reason: merged with bridge method [inline-methods] */
        public Builder m1088clone() {
            try {
                Builder clone = (Builder) super.clone();
                clone.formats = new HashMap(this.formats);
                clone.symbols = new HashMap(this.symbols);
                return clone;
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException(e);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static void checkState(boolean state, String errorMessage) {
            if (!state) {
                throw new IllegalStateException(errorMessage);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T> int indexOf(List<T> ts, Object search) {
            int i = 0;
            for (T t : ts) {
                if (search.equals(t)) {
                    return i;
                }
                i++;
            }
            return -1;
        }
    }
}
