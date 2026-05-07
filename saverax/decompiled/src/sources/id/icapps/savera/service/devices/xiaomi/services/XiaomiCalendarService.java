package id.icapps.savera.service.devices.xiaomi.services;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiCalendarService extends AbstractXiaomiService {
    private static final int CMD_CALENDAR_SET = 1;
    public static final int COMMAND_TYPE = 12;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiCalendarService.class);
    private static final int MAX_EVENTS = 50;
    private final Set<CalendarEvent> lastSync;

    public XiaomiCalendarService(XiaomiSupport support) {
        super(support);
        this.lastSync = new HashSet();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        LOG.warn("Unknown calendar command {}", Integer.valueOf(cmd.getSubtype()));
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        syncCalendar();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case 893571170:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                syncCalendar();
                return true;
            default:
                return false;
        }
    }

    public void onAddCalendarEvent(CalendarEventSpec ignoredCalendarEventSpec) {
        syncCalendar();
    }

    public void onDeleteCalendarEvent(byte ignoredType, long ignoredId) {
        syncCalendar();
    }

    public void syncCalendar() {
        CalendarManager upcomingEvents;
        boolean syncEnabled = GBApplication.getDeviceSpecificSharedPrefs(getSupport().getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false);
        XiaomiProto.CalendarSync.Builder calendarSync = XiaomiProto.CalendarSync.newBuilder();
        if (!syncEnabled) {
            LOG.debug("Calendar sync is disabled");
            this.lastSync.clear();
            calendarSync.setDisabled(true);
        } else {
            CalendarManager upcomingEvents2 = new CalendarManager(getSupport().getContext(), getSupport().getDevice().getAddress());
            List<CalendarEvent> calendarEvents = upcomingEvents2.getCalendarEventList();
            Set<CalendarEvent> thisSync = new HashSet<>();
            int notifyMinutesBefore = 0;
            Iterator<CalendarEvent> it = calendarEvents.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                CalendarEvent calendarEvent = it.next();
                int nEvents = notifyMinutesBefore + 1;
                if (notifyMinutesBefore > 50) {
                    LOG.warn("Syncing only first {} events of {}", (Object) 50, (Object) Integer.valueOf(calendarEvents.size()));
                    break;
                }
                thisSync.add(calendarEvent);
                int notifyMinutesBefore2 = 0;
                if (calendarEvent.getRemindersAbsoluteTs().isEmpty()) {
                    upcomingEvents = upcomingEvents2;
                } else {
                    upcomingEvents = upcomingEvents2;
                    notifyMinutesBefore2 = (int) (((calendarEvent.getBeginSeconds() * 1000) - calendarEvent.getRemindersAbsoluteTs().get(0).longValue()) / 60000);
                }
                XiaomiProto.CalendarEvent xiaomiCalendarEvent = XiaomiProto.CalendarEvent.newBuilder().setTitle(calendarEvent.getTitle()).setDescription(StringUtils.ensureNotNull(calendarEvent.getDescription())).setLocation(StringUtils.ensureNotNull(calendarEvent.getLocation())).setStart(calendarEvent.getBeginSeconds()).setEnd((int) (calendarEvent.getEnd() / 1000)).setAllDay(calendarEvent.isAllDay()).setNotifyMinutesBefore(notifyMinutesBefore2).build();
                calendarSync.addEvent(xiaomiCalendarEvent);
                notifyMinutesBefore = nEvents;
                upcomingEvents2 = upcomingEvents;
            }
            if (thisSync.equals(this.lastSync)) {
                LOG.debug("Already synced this set of events, won't send to device");
                return;
            } else {
                this.lastSync.clear();
                this.lastSync.addAll(thisSync);
            }
        }
        LOG.debug("Syncing {} calendar events", Integer.valueOf(this.lastSync.size()));
        getSupport().sendCommand("sync calendar", XiaomiProto.Command.newBuilder().setType(12).setSubtype(1).setCalendar(XiaomiProto.Calendar.newBuilder().setCalendarSync(calendarSync)).build());
    }
}
