package id.icapps.savera.util.calendar;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.provider.ContactsContract;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.externalevents.opentracks.Track;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;
import p010j$.time.format.DateTimeFormatter;
import p010j$.time.format.DateTimeParseException;
import p010j$.util.Comparator;
import p010j$.util.List;

/* loaded from: classes10.dex */
public class CalendarManager {
    private final String deviceAddress;
    private final Context mContext;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CalendarManager.class);
    private static final String[] EVENT_INSTANCE_PROJECTION = {"_id", "begin", "end", "duration", ThemesContract.ThemesColumns.TITLE, Track.DESCRIPTION, "eventLocation", "organizer", "calendar_displayName", "account_name", "calendar_color", "allDay", "event_id", "account_type", "calendar_id", "rrule"};
    private static HashSet<String> calendars_blacklist = null;

    public CalendarManager(Context context, String deviceAddress) {
        this.mContext = context;
        this.deviceAddress = deviceAddress;
        loadCalendarsBlackList();
    }

    public List<CalendarEvent> getCalendarEventList() {
        loadCalendarsBlackList();
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceAddress);
        Prefs prefs = new Prefs(sharedPrefs);
        int lookaheadDays = Math.max(1, prefs.getInt(DeviceSettingsPreferenceConst.PREF_CALENDAR_LOOKAHEAD_DAYS, 7));
        List<CalendarEvent> calendarEventList = getCalendarEvents(lookaheadDays);
        if (sharedPrefs.getBoolean("sync_birthdays", false)) {
            calendarEventList.addAll(getBirthdays(lookaheadDays));
            List.EL.sort(calendarEventList, Comparator.CC.comparingInt(new ToIntFunction() { // from class: id.icapps.savera.util.calendar.CalendarManager$$ExternalSyntheticLambda0
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    return ((CalendarEvent) obj).getBeginSeconds();
                }
            }));
        }
        return calendarEventList;
    }

    /* JADX WARN: Removed duplicated region for block: B:52:0x020b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:60:? A[Catch: Exception -> 0x0222, SYNTHETIC, TryCatch #6 {Exception -> 0x0222, blocks: (B:9:0x021e, B:59:0x0214, B:58:0x0211, B:87:0x01fd, B:53:0x020b), top: B:5:0x003d, inners: #7 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<id.icapps.savera.util.calendar.CalendarEvent> getCalendarEvents(int r37) {
        /*
            Method dump skipped, instructions count: 564
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.util.calendar.CalendarManager.getCalendarEvents(int):java.util.List");
    }

    public java.util.List<CalendarEvent> getBirthdays(int lookaheadDays) {
        Cursor birthdayCursor;
        Throwable th;
        String str = "contact_id";
        String str2 = "data1";
        String str3 = "display_name";
        String[] projection = {"contact_id", "data1", "display_name"};
        String[] selectionArgs = {"vnd.android.cursor.item/contact_event", String.valueOf(3)};
        java.util.List<CalendarEvent> birthdays = new LinkedList<>();
        LocalDate maxDate = LocalDate.now().plusDays(lookaheadDays);
        try {
            birthdayCursor = this.mContext.getContentResolver().query(ContactsContract.Data.CONTENT_URI, projection, "mimetype = ? AND data2 = ?", selectionArgs, "data1 ASC");
            try {
            } catch (Exception e) {
                e = e;
                LOG.error("could not query birthdays, permission denied?", (Throwable) e);
                return birthdays;
            }
        } catch (Exception e2) {
            e = e2;
        }
        if (birthdayCursor != null) {
            try {
                if (birthdayCursor.getCount() != 0) {
                    while (birthdayCursor.moveToNext()) {
                        String contactId = birthdayCursor.getString(birthdayCursor.getColumnIndexOrThrow(str));
                        String birthdayStr = birthdayCursor.getString(birthdayCursor.getColumnIndexOrThrow(str2));
                        String displayName = birthdayCursor.getString(birthdayCursor.getColumnIndexOrThrow(str3));
                        LocalDate birthday = parseBirthday(birthdayStr);
                        if (birthday != null && !birthday.isAfter(maxDate)) {
                            String str4 = str;
                            String str5 = str2;
                            String str6 = str3;
                            String[] projection2 = projection;
                            try {
                                birthdays.add(new CalendarEvent(DateTimeUtils.dayStart(birthday).getTime(), (DateTimeUtils.dayStart(birthday).getTime() + 86400000) - 1, contactId.hashCode(), this.mContext.getString(C1661R.string.contact_birthday, displayName), null, null, this.mContext.getString(C1661R.string.birthdays), this.mContext.getString(C1661R.string.pref_contacts_title), 0, true, null, "LOCAL", null, null));
                                str = str4;
                                str2 = str5;
                                str3 = str6;
                                projection = projection2;
                            } catch (Throwable th2) {
                                th = th2;
                                if (birthdayCursor == null) {
                                    throw th;
                                }
                                try {
                                    birthdayCursor.close();
                                    throw th;
                                } catch (Throwable th3) {
                                    th.addSuppressed(th3);
                                    throw th;
                                }
                            }
                        }
                    }
                    if (birthdayCursor != null) {
                        birthdayCursor.close();
                    }
                    return birthdays;
                }
            } catch (Throwable th4) {
                th = th4;
            }
        }
        if (birthdayCursor != null) {
            birthdayCursor.close();
        }
        return birthdays;
    }

    private LocalDate parseBirthday(String birthdayStr) {
        LocalDate birthday;
        LocalDate now = LocalDate.now();
        try {
            if (birthdayStr.startsWith("--")) {
                String monthDay = birthdayStr.substring(2);
                birthday = LocalDate.parse(now.getYear() + "-" + monthDay, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } else {
                birthday = LocalDate.parse(birthdayStr, DateTimeFormatter.ISO_LOCAL_DATE).withYear(now.getYear());
            }
            if (birthday.isAfter(now) || birthday.isEqual(now)) {
                return birthday;
            }
            return birthday.plusYears(1L);
        } catch (DateTimeParseException e) {
            LOG.error("Failed to parse birthday {}", birthdayStr, e);
            return null;
        }
    }

    public boolean calendarIsBlacklisted(String calendarUniqueName) {
        if (calendars_blacklist == null) {
            LOG.warn("calendarIsBlacklisted: calendars_blacklist is null!");
        }
        return calendars_blacklist != null && calendars_blacklist.contains(calendarUniqueName);
    }

    public void setCalendarsBlackList(Set<String> calendarNames) {
        if (calendarNames == null) {
            LOG.info("Set null apps_notification_blacklist");
            calendars_blacklist = new HashSet<>();
        } else {
            calendars_blacklist = new HashSet<>(calendarNames);
        }
        LOG.info("New calendars_blacklist has {} entries", Integer.valueOf(calendars_blacklist.size()));
        saveCalendarsBlackList();
    }

    public void addCalendarToBlacklist(String calendarUniqueName) {
        if (calendars_blacklist.add(calendarUniqueName)) {
            LOG.info("Blacklisted calendar {}", calendarUniqueName);
            saveCalendarsBlackList();
        } else {
            LOG.warn("Calendar {} already blacklisted!", calendarUniqueName);
        }
    }

    public void removeFromCalendarBlacklist(String calendarUniqueName) {
        calendars_blacklist.remove(calendarUniqueName);
        LOG.info("Unblacklisted calendar {}", calendarUniqueName);
        saveCalendarsBlackList();
    }

    private void loadCalendarsBlackList() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceAddress);
        LOG.info("Loading calendars_blacklist");
        calendars_blacklist = (HashSet) sharedPrefs.getStringSet(GBPrefs.CALENDAR_BLACKLIST, null);
        if (calendars_blacklist == null) {
            calendars_blacklist = new HashSet<>();
        }
        LOG.info("Loaded calendars_blacklist has {} entries", Integer.valueOf(calendars_blacklist.size()));
    }

    private void saveCalendarsBlackList() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceAddress);
        LOG.info("Saving calendars_blacklist with {} entries", Integer.valueOf(calendars_blacklist.size()));
        SharedPreferences.Editor editor = sharedPrefs.edit();
        if (calendars_blacklist.isEmpty()) {
            editor.putStringSet(GBPrefs.CALENDAR_BLACKLIST, null);
        } else {
            Prefs.putStringSet(editor, GBPrefs.CALENDAR_BLACKLIST, calendars_blacklist);
        }
        editor.apply();
    }
}
