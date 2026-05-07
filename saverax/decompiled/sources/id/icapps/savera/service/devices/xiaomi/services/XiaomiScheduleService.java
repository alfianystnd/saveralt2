package id.icapps.savera.service.devices.xiaomi.services;

import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;
import p010j$.util.Objects;

/* loaded from: classes6.dex */
public class XiaomiScheduleService extends AbstractXiaomiService {
    private static final int ALARM_NORMAL = 2;
    private static final int ALARM_SMART = 1;
    private static final int CMD_ALARMS_CREATE = 1;
    private static final int CMD_ALARMS_DELETE = 4;
    private static final int CMD_ALARMS_EDIT = 2;
    private static final int CMD_ALARMS_GET = 0;
    private static final int CMD_REMINDERS_CREATE = 15;
    private static final int CMD_REMINDERS_DELETE = 18;
    private static final int CMD_REMINDERS_EDIT = 17;
    private static final int CMD_REMINDERS_GET = 14;
    private static final int CMD_SLEEP_MODE_GET = 8;
    private static final int CMD_SLEEP_MODE_SET = 9;
    private static final int CMD_WORLD_CLOCKS_GET = 10;
    private static final int CMD_WORLD_CLOCKS_SET = 11;
    public static final int COMMAND_TYPE = 17;
    private static final String REMINDER_DB_PREFIX = "xiaomi_";
    private static final int REPETITION_DAILY = 1;
    private static final int REPETITION_MONTHLY = 7;
    private static final int REPETITION_ONCE = 0;
    private static final int REPETITION_WEEKLY = 5;
    private static final int REPETITION_YEARLY = 8;
    private int pendingAlarmAcks;
    private int pendingReminderAcks;
    private final Map<Integer, Alarm> watchAlarms;
    private final Map<String, Reminder> watchReminders;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiScheduleService.class);
    private static final Map<String, String> WORLD_CLOCK_CODES = new HashMap<String, String>() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiScheduleService.1
        {
            put("Europe/Lisbon", "C173");
            put("Australia/Sydney", "C151");
        }
    };

    public XiaomiScheduleService(XiaomiSupport support) {
        super(support);
        this.watchAlarms = new HashMap();
        this.watchReminders = new HashMap();
        this.pendingAlarmAcks = 0;
        this.pendingReminderAcks = 0;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        switch (cmd.getSubtype()) {
            case 0:
                handleAlarms(cmd.getSchedule().getAlarms());
                return;
            case 1:
                this.pendingAlarmAcks--;
                LOG.debug("Got alarms create ack, remaining {}", Integer.valueOf(this.pendingAlarmAcks));
                if (this.pendingAlarmAcks <= 0) {
                    LOG.debug("Requesting alarms after all acks");
                    requestAlarms();
                    return;
                }
                return;
            case 8:
                handleSleepModeConfig(cmd.getSchedule().getSleepMode());
                return;
            case 9:
                LOG.debug("Got sleep mode set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 10:
                handleWorldClocks(cmd.getSchedule().getWorldClocks());
                return;
            case 14:
                handleReminders(cmd.getSchedule().getReminders());
                return;
            case 15:
                this.pendingReminderAcks--;
                LOG.debug("Got alarms create ack, remaining {}", Integer.valueOf(this.pendingReminderAcks));
                if (this.pendingReminderAcks <= 0) {
                    LOG.debug("Requesting reminders after all acks");
                    requestReminders();
                    return;
                }
                return;
            default:
                LOG.warn("Unknown schedule command {}", Integer.valueOf(cmd.getSubtype()));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        if (getCoordinator().supportsAlarms()) {
            requestAlarms();
        }
        requestReminders();
        requestWorldClocks();
        getSupport().sendCommand("get sleep mode", 17, 8);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -2126182169:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_END)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -734255795:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_ENABLED)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1156477294:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_START)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
            case 1:
            case 2:
                setSleepModeConfig();
                return true;
            default:
                return false;
        }
    }

    public void requestReminders() {
        getSupport().sendCommand("request reminders", 17, 14);
    }

    public void handleReminders(XiaomiProto.Reminders reminders) {
        LOG.debug("Got {} reminders from the watch", Integer.valueOf(reminders.getReminderCount()));
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.PREF_REMINDER_SLOTS, Integer.valueOf(reminders.getMaxReminders()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
        this.watchReminders.clear();
        for (XiaomiProto.Reminder reminder : reminders.getReminderList()) {
            id.icapps.savera.entities.Reminder gbReminder = new id.icapps.savera.entities.Reminder();
            gbReminder.setReminderId(REMINDER_DB_PREFIX + reminder.getId());
            gbReminder.setMessage(reminder.getReminderDetails().getTitle());
            gbReminder.setDate(XiaomiPreferences.toDate(reminder.getReminderDetails().getDate(), reminder.getReminderDetails().getTime()));
            switch (reminder.getReminderDetails().getRepeatMode()) {
                case 0:
                    gbReminder.setRepetition(0);
                    break;
                case 1:
                    gbReminder.setRepetition(127);
                    break;
                case 5:
                    gbReminder.setRepetition(reminder.getReminderDetails().getRepeatFlags());
                    break;
            }
            this.watchReminders.put(gbReminder.getReminderId(), gbReminder);
        }
        List<id.icapps.savera.entities.Reminder> dbReminders = DBHelper.getReminders(getSupport().getDevice());
        Set<String> dbReminderIds = new HashSet<>();
        int numUpdatedReminders = 0;
        for (id.icapps.savera.entities.Reminder reminder2 : dbReminders) {
            if (!reminder2.getReminderId().startsWith(REMINDER_DB_PREFIX)) {
                LOG.debug("Deleting reminder {}", reminder2.getReminderId());
                DBHelper.delete(reminder2);
                numUpdatedReminders++;
            } else {
                dbReminderIds.add(reminder2.getReminderId());
            }
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                Device device = DBHelper.getDevice(getSupport().getDevice(), daoSession);
                User user = DBHelper.getUser(daoSession);
                for (Reminder watchReminder : this.watchReminders.values()) {
                    String reminderId = watchReminder.getReminderId();
                    if (!dbReminderIds.contains(reminderId)) {
                        LOG.info("Persisting reminder {}", reminderId);
                        id.icapps.savera.entities.Reminder reminder3 = new id.icapps.savera.entities.Reminder();
                        reminder3.setReminderId(watchReminder.getReminderId());
                        reminder3.setDate(watchReminder.getDate());
                        reminder3.setMessage(watchReminder.getMessage());
                        reminder3.setRepetition(watchReminder.getRepetition());
                        reminder3.setDeviceId(device.getId().longValue());
                        reminder3.setUserId(user.getId().longValue());
                        DBHelper.store(reminder3);
                        numUpdatedReminders++;
                    }
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error accessing database", (Throwable) e);
        }
        if (numUpdatedReminders > 0) {
            Intent intent = new Intent(DeviceService.ACTION_SAVE_REMINDERS);
            LocalBroadcastManager.getInstance(getSupport().getContext()).sendBroadcast(intent);
        }
    }

    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        boolean isCreateReminder;
        List<Integer> remindersToDelete = new ArrayList<>();
        int i = 0;
        this.pendingReminderAcks = 0;
        Set<String> newReminderIds = new HashSet<>();
        Iterator<? extends Reminder> it = reminders.iterator();
        while (it.hasNext()) {
            newReminderIds.add(it.next().getReminderId());
        }
        for (Reminder watchReminder : this.watchReminders.values()) {
            if (!newReminderIds.contains(watchReminder.getReminderId())) {
                Integer watchId = Integer.valueOf(Integer.parseInt(watchReminder.getReminderId().replace(REMINDER_DB_PREFIX, "")));
                remindersToDelete.add(watchId);
            }
        }
        for (Integer id2 : remindersToDelete) {
            this.watchReminders.remove(REMINDER_DB_PREFIX + id2);
        }
        Iterator<? extends Reminder> it2 = reminders.iterator();
        while (true) {
            if (it2.hasNext()) {
                Reminder reminder = it2.next();
                if (reminder.getReminderId().startsWith(REMINDER_DB_PREFIX) && this.watchReminders.containsKey(reminder.getReminderId())) {
                    Reminder watchReminder2 = this.watchReminders.get(reminder.getReminderId());
                    if (watchReminder2 != null && remindersEqual(reminder, watchReminder2)) {
                        LOG.debug("Reminder {} is already up-to-date on watch", watchReminder2.getReminderId());
                    } else {
                        isCreateReminder = watchReminder2 == null;
                    }
                } else {
                    isCreateReminder = true;
                }
                Calendar reminderTime = GregorianCalendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
                reminderTime.setTimeInMillis(reminder.getDate().getTime());
                XiaomiProto.ReminderDetails.Builder reminderDetails = XiaomiProto.ReminderDetails.newBuilder().setTime(XiaomiProto.Time.newBuilder().setHour(reminderTime.get(11)).setMinute(reminderTime.get(12)).setSecond(reminderTime.get(13)).setMillisecond(reminderTime.get(14)).build()).setDate(XiaomiProto.Date.newBuilder().setYear(reminderTime.get(1)).setMonth(reminderTime.get(2) + 1).setDay(reminderTime.get(5)).build()).setTitle(reminder.getMessage());
                switch (reminder.getRepetition()) {
                    case 0:
                        reminderDetails.setRepeatMode(i);
                        break;
                    case 127:
                        reminderDetails.setRepeatMode(1);
                        break;
                    default:
                        reminderDetails.setRepeatMode(5);
                        reminderDetails.setRepeatFlags(reminder.getRepetition());
                        break;
                }
                XiaomiProto.Schedule.Builder schedule = XiaomiProto.Schedule.newBuilder();
                if (!isCreateReminder) {
                    LOG.debug("Update reminder {}", reminder.getReminderId());
                    this.watchReminders.put(reminder.getReminderId(), reminder);
                    schedule.setEditReminder(XiaomiProto.Reminder.newBuilder().setId(Integer.parseInt(reminder.getReminderId().replace(REMINDER_DB_PREFIX, ""))).setReminderDetails(reminderDetails).build());
                } else {
                    LOG.debug("Create reminder {}", reminder.getReminderId());
                    this.pendingReminderAcks++;
                    schedule.setCreateReminder(reminderDetails);
                }
                getSupport().sendCommand((isCreateReminder ? "create" : "update") + " reminder " + reminder.getReminderId(), XiaomiProto.Command.newBuilder().setType(17).setSubtype(isCreateReminder ? 15 : 17).setSchedule(schedule).build());
                i = 0;
            } else {
                if (!remindersToDelete.isEmpty()) {
                    XiaomiProto.ReminderDelete reminderDelete = XiaomiProto.ReminderDelete.newBuilder().addAllId(remindersToDelete).build();
                    getSupport().sendCommand("delete " + remindersToDelete.size() + " reminders", XiaomiProto.Command.newBuilder().setType(17).setSubtype(18).setSchedule(XiaomiProto.Schedule.newBuilder().setDeleteReminder(reminderDelete).build()).build());
                    return;
                }
                return;
            }
        }
    }

    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        XiaomiProto.WorldClocks.Builder worldClocksBuilder = XiaomiProto.WorldClocks.newBuilder();
        Iterator<? extends WorldClock> it = clocks.iterator();
        while (it.hasNext()) {
            WorldClock clock = it.next();
            String clockCode = WORLD_CLOCK_CODES.get(clock.getTimeZoneId());
            if (clockCode != null) {
                worldClocksBuilder.addWorldClock(clockCode);
            } else {
                LOG.warn("Unknown timezone code for {}", clock.getTimeZoneId());
            }
        }
        XiaomiProto.Schedule schedule = XiaomiProto.Schedule.newBuilder().setWorldClocks(worldClocksBuilder.build()).build();
        getSupport().sendCommand("send world clocks", XiaomiProto.Command.newBuilder().setType(17).setSubtype(11).setSchedule(schedule).build());
    }

    public void requestWorldClocks() {
        getSupport().sendCommand("get world clocks", 17, 10);
    }

    public void handleWorldClocks(XiaomiProto.WorldClocks worldClocks) {
        LOG.info("Got {} world clocks: {}", Integer.valueOf(worldClocks.getWorldClockCount()), worldClocks.getWorldClockList());
    }

    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        List<Integer> alarmsToDelete = new ArrayList<>();
        this.pendingAlarmAcks = 0;
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            Alarm watchAlarm = this.watchAlarms.get(Integer.valueOf(alarm.getPosition()));
            if (!alarm.getUnused() || watchAlarm != null) {
                if (alarm.getUnused() && watchAlarm != null) {
                    alarmsToDelete.add(Integer.valueOf(watchAlarm.getPosition() + 1));
                    this.watchAlarms.remove(Integer.valueOf(alarm.getPosition()));
                    LOG.debug("Delete alarm {} from watch", Integer.valueOf(alarm.getPosition()));
                } else if (watchAlarm == null || !alarmsEqual(alarm, watchAlarm)) {
                    XiaomiProto.HourMinute hourMinute = XiaomiProto.HourMinute.newBuilder().setHour(alarm.getHour()).setMinute(alarm.getMinute()).build();
                    XiaomiProto.AlarmDetails.Builder alarmDetails = XiaomiProto.AlarmDetails.newBuilder().setTime(hourMinute).setEnabled(alarm.getEnabled()).setSmart(alarm.getSmartWakeup() ? 1 : 2);
                    switch (alarm.getRepetition()) {
                        case 0:
                            alarmDetails.setRepeatMode(0);
                            break;
                        case 127:
                            alarmDetails.setRepeatMode(1);
                            break;
                        default:
                            alarmDetails.setRepeatMode(5);
                            alarmDetails.setRepeatFlags(alarm.getRepetition());
                            break;
                    }
                    XiaomiProto.Schedule.Builder schedule = XiaomiProto.Schedule.newBuilder();
                    if (watchAlarm != null) {
                        LOG.debug("Update alarm {}", Integer.valueOf(alarm.getPosition()));
                        this.watchAlarms.put(Integer.valueOf(alarm.getPosition()), alarm);
                        schedule.setEditAlarm(XiaomiProto.Alarm.newBuilder().setId(alarm.getPosition() + 1).setAlarmDetails(alarmDetails).build());
                    } else {
                        LOG.debug("Create alarm {}", Integer.valueOf(alarm.getPosition()));
                        this.pendingAlarmAcks++;
                        schedule.setCreateAlarm(alarmDetails);
                    }
                    getSupport().sendCommand((watchAlarm == null ? "create" : "update") + " alarm " + alarm.getPosition(), XiaomiProto.Command.newBuilder().setType(17).setSubtype(watchAlarm != null ? 2 : 1).setSchedule(schedule).build());
                }
            }
        }
        if (!alarmsToDelete.isEmpty()) {
            XiaomiProto.AlarmDelete alarmDelete = XiaomiProto.AlarmDelete.newBuilder().addAllId(alarmsToDelete).build();
            getSupport().sendCommand("delete " + alarmsToDelete.size() + " unused alarms", XiaomiProto.Command.newBuilder().setType(17).setSubtype(4).setSchedule(XiaomiProto.Schedule.newBuilder().setDeleteAlarm(alarmDelete).build()).build());
        }
    }

    public void requestAlarms() {
        getSupport().sendCommand("get alarms", 17, 0);
    }

    public void handleAlarms(XiaomiProto.Alarms alarms) {
        boolean alarmNeedsUpdate;
        LOG.debug("Got {} alarms from the watch", Integer.valueOf(alarms.getAlarmCount()));
        GBDeviceEvent eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.PREF_ALARM_SLOTS, Integer.valueOf(alarms.getMaxAlarms()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
        this.watchAlarms.clear();
        Iterator<XiaomiProto.Alarm> it = alarms.getAlarmList().iterator();
        while (true) {
            if (it.hasNext()) {
                XiaomiProto.Alarm alarm = it.next();
                id.icapps.savera.entities.Alarm gbAlarm = new id.icapps.savera.entities.Alarm();
                gbAlarm.setUnused(false);
                gbAlarm.setPosition(alarm.getId() - 1);
                gbAlarm.setEnabled(alarm.getAlarmDetails().getEnabled());
                gbAlarm.setSmartWakeup(alarm.getAlarmDetails().getSmart() == 1);
                gbAlarm.setHour(alarm.getAlarmDetails().getTime().getHour());
                gbAlarm.setMinute(alarm.getAlarmDetails().getTime().getMinute());
                switch (alarm.getAlarmDetails().getRepeatMode()) {
                    case 0:
                        gbAlarm.setRepetition(0);
                        break;
                    case 1:
                        gbAlarm.setRepetition(127);
                        break;
                    case 5:
                        gbAlarm.setRepetition(alarm.getAlarmDetails().getRepeatFlags());
                        break;
                }
                this.watchAlarms.put(Integer.valueOf(gbAlarm.getPosition()), gbAlarm);
            } else {
                List<id.icapps.savera.entities.Alarm> dbAlarms = DBHelper.getAlarms(getSupport().getDevice());
                int numUpdatedAlarms = 0;
                for (id.icapps.savera.entities.Alarm alarm2 : dbAlarms) {
                    int pos = alarm2.getPosition();
                    Alarm updatedAlarm = this.watchAlarms.get(Integer.valueOf(pos));
                    if (updatedAlarm == null) {
                        alarmNeedsUpdate = !alarm2.getUnused();
                    } else {
                        boolean alarmNeedsUpdate2 = alarmsEqual(alarm2, updatedAlarm);
                        alarmNeedsUpdate = !alarmNeedsUpdate2;
                    }
                    if (alarmNeedsUpdate) {
                        numUpdatedAlarms++;
                        LOG.info("Updating alarm index={}, unused={}", Integer.valueOf(pos), Boolean.valueOf(updatedAlarm == null));
                        alarm2.setUnused(updatedAlarm == null);
                        if (updatedAlarm != null) {
                            alarm2.setEnabled(updatedAlarm.getEnabled());
                            alarm2.setSmartWakeup(updatedAlarm.getSmartWakeup());
                            alarm2.setHour(updatedAlarm.getHour());
                            alarm2.setMinute(updatedAlarm.getMinute());
                            alarm2.setRepetition(updatedAlarm.getRepetition());
                        }
                        DBHelper.store(alarm2);
                    }
                }
                if (numUpdatedAlarms > 0) {
                    Intent intent = new Intent(DeviceService.ACTION_SAVE_ALARMS);
                    LocalBroadcastManager.getInstance(getSupport().getContext()).sendBroadcast(intent);
                    return;
                }
                return;
            }
        }
    }

    private boolean alarmsEqual(Alarm alarm1, Alarm alarm2) {
        return alarm1.getUnused() == alarm2.getUnused() && alarm1.getEnabled() == alarm2.getEnabled() && alarm1.getSmartWakeup() == alarm2.getSmartWakeup() && alarm1.getHour() == alarm2.getHour() && alarm1.getMinute() == alarm2.getMinute() && alarm1.getRepetition() == alarm2.getRepetition();
    }

    private boolean remindersEqual(Reminder reminder1, Reminder reminder2) {
        return Objects.equals(reminder1.getMessage(), reminder2.getMessage()) && Objects.equals(reminder1.getDate(), reminder2.getDate()) && reminder1.getRepetition() == reminder2.getRepetition();
    }

    private void handleSleepModeConfig(XiaomiProto.SleepMode sleepMode) {
        LOG.debug("Got sleep mode config");
        String start = XiaomiPreferences.prefFromHourMin(sleepMode.getSchedule().getStart());
        String end = XiaomiPreferences.prefFromHourMin(sleepMode.getSchedule().getEnd());
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_SLEEP_MODE_SCHEDULE, true).withPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME, null).withPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_ENABLED, Boolean.valueOf(sleepMode.getEnabled())).withPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_START, start).withPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_END, end);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setSleepModeConfig() {
        LOG.debug("Set sleep mode config");
        Prefs prefs = getDevicePrefs();
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_ENABLED, false);
        Date start = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_START, "22:00");
        Date end = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_END, "06:00");
        XiaomiProto.SleepMode sleepMode = XiaomiProto.SleepMode.newBuilder().setEnabled(enabled).setSchedule(XiaomiProto.SleepModeSchedule.newBuilder().setUnknown3(0).setStart(XiaomiPreferences.prefToHourMin(start)).setEnd(XiaomiPreferences.prefToHourMin(end))).build();
        getSupport().sendCommand("set sleep mode", XiaomiProto.Command.newBuilder().setType(17).setSubtype(9).setSchedule(XiaomiProto.Schedule.newBuilder().setSleepMode(sleepMode)).build());
    }
}
