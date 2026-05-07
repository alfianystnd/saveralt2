package id.icapps.savera.util;

import android.content.Context;
import android.text.format.DateUtils;
import com.github.pfichtner.durationformatter.DurationFormatter;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import java.text.FieldPosition;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import p010j$.time.LocalDate;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes3.dex */
public class DateTimeUtils {
    private static SimpleDateFormat DAY_STORAGE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static SimpleDateFormat HOURS_MINUTES_FORMAT = new SimpleDateFormat("HH:mm", Locale.US);
    public static SimpleDateFormat ISO_8601_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US) { // from class: id.icapps.savera.util.DateTimeUtils.1
        @Override // java.text.SimpleDateFormat, java.text.DateFormat
        public Date parse(String text, ParsePosition pos) {
            if (text.length() > 3) {
                text = text.substring(0, text.length() - 3) + text.substring(text.length() - 2);
            }
            return super.parse(text, pos);
        }

        @Override // java.text.SimpleDateFormat, java.text.DateFormat
        public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
            StringBuffer rfcFormat = super.format(date, toAppendTo, pos);
            if (getTimeZone().equals(DesugarTimeZone.getTimeZone("UTC"))) {
                rfcFormat.setLength(rfcFormat.length() - 5);
                return rfcFormat.append("Z");
            }
            return rfcFormat.insert(rfcFormat.length() - 2, ":");
        }
    };

    public static String formatDateTime(Date date) {
        return DateUtils.formatDateTime(GBApplication.getContext(), date.getTime(), 25);
    }

    public static String formatIso8601(Date date) {
        if (GBApplication.isRunningNougatOrLater()) {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(date);
        }
        ISO_8601_FORMAT.setTimeZone(TimeZone.getDefault());
        return ISO_8601_FORMAT.format(date);
    }

    public static String formatIso8601UTC(Date date) {
        if (GBApplication.isRunningNougatOrLater()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            sdf.setTimeZone(DesugarTimeZone.getTimeZone("UTC"));
            return sdf.format(date);
        }
        ISO_8601_FORMAT.setTimeZone(DesugarTimeZone.getTimeZone("UTC"));
        return ISO_8601_FORMAT.format(date);
    }

    public static String formatDate(Date date) {
        return DateUtils.formatDateTime(GBApplication.getContext(), date.getTime(), 524304);
    }

    public static String formatDate(Date date, int extraFlags) {
        return DateUtils.formatDateTime(GBApplication.getContext(), date.getTime(), 524304 | extraFlags);
    }

    public static String formatDurationHoursMinutes(long duration, TimeUnit unit) {
        DurationFormatter df = DurationFormatter.Builder.SYMBOLS.maximum(TimeUnit.DAYS).minimum(TimeUnit.SECONDS).suppressZeros(DurationFormatter.SuppressZeros.LEADING, DurationFormatter.SuppressZeros.TRAILING).maximumAmountOfUnitsToShow(2).build();
        return df.format(duration, unit);
    }

    public static String formatDateRange(Date from, Date to) {
        return DateUtils.formatDateRange(GBApplication.getContext(), from.getTime(), to.getTime(), 524304);
    }

    public static String formatDateRange(Date from, Date to, int extraFlags) {
        return DateUtils.formatDateRange(GBApplication.getContext(), from.getTime(), to.getTime(), 524304 | extraFlags);
    }

    public static Date shiftByDays(Date date, int offset) {
        Calendar cal = GregorianCalendar.getInstance();
        cal.setTime(date);
        cal.add(6, offset);
        Date newDate = cal.getTime();
        return newDate;
    }

    public static Date dayStart(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTime();
    }

    public static Calendar dayStart(Calendar calendar) {
        Calendar ret = (Calendar) calendar.clone();
        ret.set(11, 0);
        ret.set(12, 0);
        ret.set(13, 0);
        ret.set(14, 0);
        return ret;
    }

    public static Date dayStart(LocalDate date) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(1, date.getYear());
        calendar.set(2, date.getMonthValue() - 1);
        calendar.set(5, date.getDayOfMonth());
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTime();
    }

    public static Date dayEnd(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        return calendar.getTime();
    }

    public static Date parseTimeStamp(int timestamp) {
        GregorianCalendar cal = (GregorianCalendar) GregorianCalendar.getInstance();
        cal.setTimeInMillis(timestamp * 1000);
        return cal.getTime();
    }

    public static Date parseTimestampMillis(long timestamp) {
        GregorianCalendar cal = (GregorianCalendar) GregorianCalendar.getInstance();
        cal.setTimeInMillis(timestamp);
        return cal.getTime();
    }

    public static String dayToString(Date date) {
        return DAY_STORAGE_FORMAT.format(date);
    }

    public static Date dayFromString(String day) throws ParseException {
        return DAY_STORAGE_FORMAT.parse(day);
    }

    public static String timeToString(Date date) {
        return HOURS_MINUTES_FORMAT.format(date);
    }

    public static String formatTime(int hours, int minutes) {
        return String.format(Locale.US, TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(hours)) + ":" + String.format(Locale.US, TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(minutes));
    }

    public static Date todayUTC() {
        Calendar cal = getCalendarUTC();
        return cal.getTime();
    }

    public static Calendar getCalendarUTC() {
        return GregorianCalendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
    }

    public static String minutesToHHMM(int minutes) {
        return String.format(Locale.US, "%d:%02d", Integer.valueOf(minutes / 60), Integer.valueOf(minutes % 60));
    }

    public static boolean isYesterday(Date d) {
        return DateUtils.isToday(d.getTime() + 86400000);
    }

    public static int shiftMonths(int time, int month) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(time * 1000);
        day.add(2, month);
        return (int) (day.getTimeInMillis() / 1000);
    }

    public static int shiftDays(int time, int days) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(time * 1000);
        day.add(6, days);
        return (int) (day.getTimeInMillis() / 1000);
    }

    public static int getDaysBetweenTimes(int time1, int time2) {
        return (int) TimeUnit.MILLISECONDS.toDays((time2 - time1) * 1000);
    }

    public static boolean isSameDay(Calendar calendar1, Calendar calendar2) {
        return calendar1.get(1) == calendar2.get(1) && calendar1.get(2) == calendar2.get(2) && calendar1.get(5) == calendar2.get(5);
    }

    public static boolean isSameDay(Date date1, Date date2) {
        Calendar calendar1 = GregorianCalendar.getInstance();
        calendar1.setTime(date1);
        Calendar calendar2 = GregorianCalendar.getInstance();
        calendar2.setTime(date2);
        return isSameDay(calendar1, calendar2);
    }

    public static boolean isSameMonth(Calendar calendar1, Calendar calendar2) {
        return calendar1.get(1) == calendar2.get(1) && calendar1.get(2) == calendar2.get(2);
    }

    public static String formatDateRelative(Context context, Date date) {
        if (DateUtils.isToday(date.getTime())) {
            return context.getString(C1661R.string.activity_summary_today);
        }
        if (isYesterday(date)) {
            return context.getString(C1661R.string.activity_summary_yesterday);
        }
        return formatDate(date, 2);
    }

    public static String formatDateTimeRelative(Context context, Date date) {
        if (date != null) {
            String activityDay = formatDateRelative(context, date);
            String activityTime = formatTime(date.getHours(), date.getMinutes());
            return context.getString(C1661R.string.date_placeholders__date__time, activityDay, activityTime);
        }
        return context.getString(C1661R.string.unknown);
    }
}
