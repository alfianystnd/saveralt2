package id.icapps.savera.util;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes3.dex */
public class AlarmUtils {
    public static Alarm createSingleShot(int index, boolean smartWakeup, boolean snooze, Calendar calendar) {
        return new id.icapps.savera.entities.Alarm(-1L, -1L, index, true, smartWakeup, null, snooze, 0, calendar.get(11), calendar.get(12), false, GBApplication.getContext().getString(C1661R.string.quick_alarm), GBApplication.getContext().getString(C1661R.string.quick_alarm_description));
    }

    public static id.icapps.savera.entities.Alarm createDefaultAlarm(GBDevice gbDevice, int position) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                id.icapps.savera.entities.Alarm createDefaultAlarm = createDefaultAlarm(daoSession, gbDevice, position);
                if (db != null) {
                    db.close();
                }
                return createDefaultAlarm;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.log("Error accessing database", 3, e);
            return null;
        }
    }

    public static id.icapps.savera.entities.Alarm createDefaultAlarm(DaoSession daoSession, GBDevice gbDevice, int position) {
        Device device = DBHelper.getDevice(gbDevice, daoSession);
        User user = DBHelper.getUser(daoSession);
        return new id.icapps.savera.entities.Alarm(device.getId().longValue(), user.getId().longValue(), position, false, false, null, false, 0, 6, 30, false, null, null);
    }

    public static Calendar toCalendar(Alarm alarm) {
        Calendar result = Calendar.getInstance();
        Calendar now = Calendar.getInstance();
        result.set(11, alarm.getHour());
        result.set(12, alarm.getMinute());
        if (now.after(result) && alarm.getRepetition() == 0) {
            result.add(5, 1);
        }
        return result;
    }

    public static int createRepetitionMask(boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6, boolean z7) {
        return (z7 ? 64 : 0) | (z2 ? 2 : 0) | (z ? 1 : 0) | (z3 ? 4 : 0) | (z4 ? 8 : 0) | (z5 ? 16 : 0) | (z6 ? 32 : 0);
    }

    public static List<id.icapps.savera.entities.Alarm> readAlarmsFromPrefs(GBDevice gbDevice) {
        Prefs prefs = GBApplication.getPrefs();
        Set<String> stringAlarms = prefs.getStringSet(MiBandConst.PREF_MIBAND_ALARMS, new HashSet<>());
        List<id.icapps.savera.entities.Alarm> alarms = new ArrayList<>(stringAlarms.size());
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                User user = DBHelper.getUser(daoSession);
                Device device = DBHelper.getDevice(gbDevice, daoSession);
                for (String stringAlarm : stringAlarms) {
                    alarms.add(createAlarmFromPreference(stringAlarm, device, user));
                }
                Collections.sort(alarms, createComparator());
                if (db != null) {
                    db.close();
                }
                return alarms;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.log("Error accessing database", 3, e);
            return Collections.emptyList();
        }
    }

    private static id.icapps.savera.entities.Alarm createAlarmFromPreference(String fromPreferences, Device device, User user) {
        String[] tokens = fromPreferences.split(",");
        int index = Integer.parseInt(tokens[0]);
        boolean enabled = Boolean.parseBoolean(tokens[1]);
        boolean smartWakeup = Boolean.parseBoolean(tokens[2]);
        int repetition = Integer.parseInt(tokens[3]);
        int hour = Integer.parseInt(tokens[4]);
        int minute = Integer.parseInt(tokens[5]);
        return new id.icapps.savera.entities.Alarm(device.getId().longValue(), user.getId().longValue(), index, enabled, smartWakeup, null, false, repetition, hour, minute, false, null, null);
    }

    private static Comparator<id.icapps.savera.entities.Alarm> createComparator() {
        return new Comparator<id.icapps.savera.entities.Alarm>() { // from class: id.icapps.savera.util.AlarmUtils.1
            @Override // java.util.Comparator
            public int compare(id.icapps.savera.entities.Alarm o1, id.icapps.savera.entities.Alarm o2) {
                int p1 = o1.getPosition();
                int p2 = o2.getPosition();
                return Integer.compare(p1, p2);
            }
        };
    }

    public static List<id.icapps.savera.entities.Alarm> mergeOneshotToDeviceAlarms(GBDevice gbDevice, id.icapps.savera.entities.Alarm oneshot, int position) {
        List<id.icapps.savera.entities.Alarm> all_alarms = new ArrayList<>();
        try {
            DBHandler db = GBApplication.acquireDB();
            DaoSession daoSession = db.getDaoSession();
            Device device = DBHelper.getDevice(gbDevice, daoSession);
            User user = DBHelper.getUser(daoSession);
            oneshot.setPosition(position);
            oneshot.setDeviceId(device.getId().longValue());
            oneshot.setUserId(user.getId().longValue());
            daoSession.insertOrReplace(oneshot);
            all_alarms = DBHelper.getAlarms(gbDevice);
            GBApplication.releaseDB();
            return all_alarms;
        } catch (Exception e) {
            C2505GB.log("error storing one shot quick alarm", 3, e);
            return all_alarms;
        }
    }
}
