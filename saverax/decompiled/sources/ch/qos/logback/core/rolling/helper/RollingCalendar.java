package ch.qos.logback.core.rolling.helper;

import androidx.appcompat.app.AppCompatDelegate;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;
import org.apache.commons.lang3.time.TimeZones;
import p010j$.time.TimeConversions;
import p010j$.time.ZonedDateTime;
import p010j$.util.DesugarGregorianCalendar;
import p010j$.util.DesugarTimeZone;
import p010j$.util.GregorianCalendarRetargetInterface;

/* loaded from: classes.dex */
public class RollingCalendar extends GregorianCalendar implements GregorianCalendarRetargetInterface {
    static final TimeZone GMT_TIMEZONE = DesugarTimeZone.getTimeZone(TimeZones.GMT_ID);
    private static final HashMap<Character, PeriodicityType> PATTERN_LETTER_TO_PERIODICITY = new LinkedHashMap();
    private static final long serialVersionUID = -5937537740925066161L;
    private String datePattern;
    private PeriodicityType periodicityType;

    static {
        PATTERN_LETTER_TO_PERIODICITY.put('S', PeriodicityType.TOP_OF_MILLISECOND);
        PATTERN_LETTER_TO_PERIODICITY.put('s', PeriodicityType.TOP_OF_SECOND);
        PATTERN_LETTER_TO_PERIODICITY.put('m', PeriodicityType.TOP_OF_MINUTE);
        PATTERN_LETTER_TO_PERIODICITY.put('h', PeriodicityType.TOP_OF_HOUR);
        PATTERN_LETTER_TO_PERIODICITY.put('K', PeriodicityType.TOP_OF_HOUR);
        PATTERN_LETTER_TO_PERIODICITY.put('k', PeriodicityType.TOP_OF_HOUR);
        PATTERN_LETTER_TO_PERIODICITY.put('H', PeriodicityType.TOP_OF_HOUR);
        PATTERN_LETTER_TO_PERIODICITY.put('a', PeriodicityType.HALF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('u', PeriodicityType.TOP_OF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('E', PeriodicityType.TOP_OF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('F', PeriodicityType.TOP_OF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('d', PeriodicityType.TOP_OF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('D', PeriodicityType.TOP_OF_DAY);
        PATTERN_LETTER_TO_PERIODICITY.put('W', PeriodicityType.TOP_OF_WEEK);
        PATTERN_LETTER_TO_PERIODICITY.put('w', PeriodicityType.TOP_OF_WEEK);
        PATTERN_LETTER_TO_PERIODICITY.put('M', PeriodicityType.TOP_OF_MONTH);
        PATTERN_LETTER_TO_PERIODICITY.put('Y', PeriodicityType.TOP_OF_WEEK);
    }

    public RollingCalendar(String str) {
        this.periodicityType = PeriodicityType.ERRONEOUS;
        this.datePattern = str;
        this.periodicityType = computePeriodicityType();
    }

    public RollingCalendar(String str, TimeZone timeZone, Locale locale) {
        super(timeZone, locale);
        this.periodicityType = PeriodicityType.ERRONEOUS;
        this.datePattern = str;
        this.periodicityType = computePeriodicityType();
    }

    private boolean collision(long j) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(this.datePattern, Locale.US);
        simpleDateFormat.setTimeZone(GMT_TIMEZONE);
        return simpleDateFormat.format(new Date(0L)).equals(simpleDateFormat.format(new Date(j)));
    }

    private void roundDownTime(Calendar calendar, String str) {
        if (str.indexOf(83) == -1) {
            calendar.roll(14, -calendar.get(14));
        }
        if (str.indexOf(115) == -1) {
            calendar.roll(13, -calendar.get(13));
        }
        if (str.indexOf(AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY) == -1) {
            calendar.roll(12, -calendar.get(12));
        }
        if (!Pattern.compile("[hKkH]").matcher(str).find()) {
            calendar.roll(11, -calendar.get(11));
        }
        if (!Pattern.compile("[uEFdD]").matcher(str).find()) {
            calendar.set(5, 1);
        }
        if (Pattern.compile("[MDw]").matcher(str).find()) {
            return;
        }
        calendar.set(2, 0);
    }

    public PeriodicityType computePeriodicityType() {
        if (this.datePattern != null) {
            for (Map.Entry<Character, PeriodicityType> entry : PATTERN_LETTER_TO_PERIODICITY.entrySet()) {
                if (this.datePattern.indexOf(entry.getKey().charValue()) > -1) {
                    return entry.getValue();
                }
            }
        }
        return PeriodicityType.ERRONEOUS;
    }

    public Date getEndOfNextNthPeriod(Date date, int i) {
        int i2;
        setTime(date);
        roundDownTime(this, this.datePattern);
        switch (this.periodicityType) {
            case TOP_OF_HOUR:
                i2 = 11;
                break;
            case TOP_OF_DAY:
                i2 = 5;
                break;
            case TOP_OF_WEEK:
                set(7, getFirstDayOfWeek());
                i2 = 3;
                break;
            case TOP_OF_MILLISECOND:
                i2 = 14;
                break;
            case TOP_OF_SECOND:
                i2 = 13;
                break;
            case TOP_OF_MINUTE:
                i2 = 12;
                break;
            case HALF_DAY:
            default:
                throw new IllegalStateException("Unknown periodicity type.");
            case TOP_OF_MONTH:
                i2 = 2;
                break;
        }
        add(i2, i);
        return getTime();
    }

    public Date getNextTriggeringDate(Date date) {
        return getEndOfNextNthPeriod(date, 1);
    }

    public PeriodicityType getPeriodicityType() {
        return this.periodicityType;
    }

    public boolean isCollisionFree() {
        switch (this.periodicityType) {
            case TOP_OF_HOUR:
                return !collision(43200000L);
            case TOP_OF_DAY:
                return (collision(CoreConstants.MILLIS_IN_ONE_WEEK) || collision(2678400000L) || collision(31536000000L)) ? false : true;
            case TOP_OF_WEEK:
                return (collision(2937600000L) || collision(31622400000L)) ? false : true;
            default:
                return true;
        }
    }

    public Date normalizeDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        roundDownTime(calendar, this.datePattern);
        return calendar.getTime();
    }

    public void printPeriodicity(ContextAwareBase contextAwareBase) {
        String str;
        switch (this.periodicityType) {
            case TOP_OF_HOUR:
                str = "Roll-over at the top of every hour.";
                break;
            case TOP_OF_DAY:
                str = "Roll-over at midnight.";
                break;
            case TOP_OF_WEEK:
                str = "Rollover at the start of week.";
                break;
            case TOP_OF_MILLISECOND:
                str = "Roll-over every millisecond.";
                break;
            case TOP_OF_SECOND:
                str = "Roll-over every second.";
                break;
            case TOP_OF_MINUTE:
                str = "Roll-over every minute.";
                break;
            case HALF_DAY:
                str = "Roll-over at midday and midnight.";
                break;
            case TOP_OF_MONTH:
                str = "Rollover at start of every month.";
                break;
            default:
                str = "Unknown periodicity.";
                break;
        }
        contextAwareBase.addInfo(str);
    }

    @Override // java.util.GregorianCalendar, p010j$.util.GregorianCalendarRetargetInterface
    public /* synthetic */ ZonedDateTime toZonedDateTime() {
        return DesugarGregorianCalendar.toZonedDateTime(this);
    }

    @Override // java.util.GregorianCalendar
    public /* synthetic */ java.time.ZonedDateTime toZonedDateTime() {
        return TimeConversions.convert(toZonedDateTime());
    }
}
