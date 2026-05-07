package org.apache.commons.lang3.time;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import p010j$.time.LocalDateTime;
import p010j$.time.OffsetDateTime;
import p010j$.time.ZoneId;
import p010j$.time.ZonedDateTime;
import p010j$.util.DesugarCalendar;
import p010j$.util.Map;
import p010j$.util.Objects;
import p010j$.util.TimeZoneRetargetClass;
import p010j$.util.function.BiConsumer$CC;

/* loaded from: classes19.dex */
public class CalendarUtils {
    public static final CalendarUtils INSTANCE = getInstance();
    private final Calendar calendar;
    private final Locale locale;

    public static CalendarUtils getInstance() {
        return new CalendarUtils(Calendar.getInstance());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static CalendarUtils getInstance(Locale locale) {
        return new CalendarUtils(Calendar.getInstance(locale), locale);
    }

    public static LocalDateTime toLocalDateTime(Calendar calendar) {
        return LocalDateTime.ofInstant(DesugarCalendar.toInstant(calendar), toZoneId(calendar));
    }

    public static OffsetDateTime toOffsetDateTime(Calendar calendar) {
        return OffsetDateTime.ofInstant(DesugarCalendar.toInstant(calendar), toZoneId(calendar));
    }

    public static ZonedDateTime toZonedDateTime(Calendar calendar) {
        return ZonedDateTime.ofInstant(DesugarCalendar.toInstant(calendar), toZoneId(calendar));
    }

    private static ZoneId toZoneId(Calendar calendar) {
        return TimeZoneRetargetClass.toZoneId(calendar.getTimeZone());
    }

    public CalendarUtils(Calendar calendar) {
        this(calendar, Locale.getDefault());
    }

    CalendarUtils(Calendar calendar, Locale locale) {
        this.calendar = (Calendar) Objects.requireNonNull(calendar, "calendar");
        this.locale = (Locale) Objects.requireNonNull(locale, "locale");
    }

    public int getDayOfMonth() {
        return this.calendar.get(5);
    }

    public int getDayOfYear() {
        return this.calendar.get(6);
    }

    public int getMonth() {
        return this.calendar.get(2);
    }

    String[] getMonthDisplayNames(int style) {
        Map<String, Integer> displayNames = this.calendar.getDisplayNames(2, style, this.locale);
        if (displayNames == null) {
            return null;
        }
        final String[] monthNames = new String[displayNames.size()];
        Map.EL.forEach(displayNames, new BiConsumer() { // from class: org.apache.commons.lang3.time.CalendarUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                CalendarUtils.lambda$getMonthDisplayNames$0(monthNames, (String) obj, (Integer) obj2);
            }

            @Override // java.util.function.BiConsumer
            public /* synthetic */ BiConsumer andThen(BiConsumer biConsumer) {
                return BiConsumer$CC.$default$andThen(this, biConsumer);
            }
        });
        return monthNames;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$getMonthDisplayNames$0(String[] monthNames, String k, Integer v) {
        monthNames[v.intValue()] = k;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String[] getStandaloneLongMonthNames() {
        return getMonthDisplayNames(DesugarCalendar.LONG_STANDALONE);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String[] getStandaloneShortMonthNames() {
        return getMonthDisplayNames(DesugarCalendar.SHORT_STANDALONE);
    }

    public int getYear() {
        return this.calendar.get(1);
    }

    public LocalDateTime toLocalDateTime() {
        return toLocalDateTime(this.calendar);
    }

    public OffsetDateTime toOffsetDateTime() {
        return toOffsetDateTime(this.calendar);
    }

    public ZonedDateTime toZonedDateTime() {
        return toZonedDateTime(this.calendar);
    }
}
